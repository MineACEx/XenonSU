#include <linux/cred.h>
#include <linux/errno.h>
#include <linux/fcntl.h>
#include <linux/fs.h>
#include <linux/ktime.h>
#include <linux/magic.h>
#include <linux/mm.h>
#include <linux/mutex.h>
#include <linux/namei.h>
#include <linux/path.h>
#include <linux/printk.h>
#include <linux/rcupdate.h>
#include <linux/sched.h>
#include <linux/slab.h>
#include <linux/socket.h>
#include <linux/spinlock.h>
#include <linux/string.h>
#include <linux/uaccess.h>
#include <linux/un.h>
#include <linux/utsname.h>
#include <linux/version.h>

#include "arch.h"
#include "feature/stealth.h"
#include "hook/syscall_hook.h"
#include "hook/tp_marker.h"
#include "klog.h" // IWYU pragma: keep
#include "ksu.h"
#include "policy/allowlist.h"
#include "policy/feature.h"
#include "runtime/ksud_boot.h"
#include "uapi/stealth.h"
#include "util.h"

#define FIRST_APP_UID 10000U

#ifndef OVERLAYFS_SUPER_MAGIC
#define OVERLAYFS_SUPER_MAGIC 0x794c7630L
#endif
#ifndef TMPFS_MAGIC
#define TMPFS_MAGIC 0x01021994L
#endif
#ifndef EROFS_SUPER_MAGIC_V1
#define EROFS_SUPER_MAGIC_V1 0xE0F5E1E2L
#endif

#define PROP_DEV_PREFIX "/dev/__properties__/"
#define PROP_SHADOW_DIR "/data/adb/ksu/stealth_props/"

#define KSU_STEALTH_DEFAULT_FLAGS                                                                                      \
    (KSU_STEALTH_FLAG_BUILTIN_PATHS | KSU_STEALTH_FLAG_RADAR | KSU_STEALTH_FLAG_STATFS_SPOOF |                         \
     KSU_STEALTH_FLAG_SOCKET_HIDE | KSU_STEALTH_FLAG_HIDE_MANAGER)

#define KSU_STEALTH_ALL_FLAGS                                                                                          \
    (KSU_STEALTH_FLAG_BUILTIN_PATHS | KSU_STEALTH_FLAG_UNAME_SPOOF | KSU_STEALTH_FLAG_RADAR |                          \
     KSU_STEALTH_FLAG_STATFS_SPOOF | KSU_STEALTH_FLAG_SOCKET_HIDE | KSU_STEALTH_FLAG_HIDE_MANAGER |                    \
     KSU_STEALTH_FLAG_PROP_SHADOW)

struct ksu_stealth_config {
    struct rcu_head rcu;
    u32 flags;
    u32 uid_count;
    u32 uids[KSU_STEALTH_MAX_UIDS];
    u32 path_count;
    char paths[KSU_STEALTH_MAX_PATHS][KSU_STEALTH_PATH_MAX];
    char uname_release[KSU_STEALTH_UNAME_MAX];
};

static bool ksu_stealth_enabled __read_mostly = false;
static struct ksu_stealth_config __rcu *g_stealth_cfg;
static DEFINE_MUTEX(stealth_write_mutex);

/* Fixed-size circular radar buffer (no allocations on syscall hot path). */
static DEFINE_SPINLOCK(radar_lock);
static struct ksu_stealth_radar_event radar_ring[KSU_STEALTH_RADAR_CAP];
static u64 radar_next_seq = 1;
static u32 radar_head = 0;
static u32 radar_count = 0;
static u32 radar_total_blocked = 0;

/*
 * Built-in root/KSU/Magisk artifact paths hidden only from explicitly
 * targeted unprivileged app UIDs (>= 10000) when FLAG_BUILTIN_PATHS is set.
 */
static const char *const builtin_hidden_paths[] = {
    "/data/adb",
    "/dev/ksu",
    "/system/bin/su",
    "/system/xbin/su",
    "/vendor/bin/su",
    "/product/bin/su",
    "/odm/bin/su",
    "/sbin/su",
    "/su",
    "/data/local/tmp/ksud",
    "/data/local/tmp/magisk",
    "/debug_ramdisk/.magisk",
    "/sbin/.magisk",
    "/cache/magisk.log",
};

/* Read-only system partitions whose OverlayFS/TmpFS magic is spoofed to EROFS. */
static const char *const spoofed_statfs_prefixes[] = {
    "/system",
    "/vendor",
    "/product",
    "/odm",
    "/system_ext",
};

/* Sensitive AF_UNIX abstract/path socket keywords blocked for target apps. */
static const char *const blocked_socket_tokens[] = {
    "magisk",
    "kernelsu",
    "ksud",
    "ksu_",
    "zygisk",
    "lsposed",
    "riru",
    "frida",
    "adbd",
    "su_daemon",
};

/*
 * Critical top-level directories that must never be added as custom hide
 * prefixes, preventing accidental self-breakage of user apps.
 */
static const char *const forbidden_custom_prefixes[] = {
    "/",
    "/system",
    "/system/bin",
    "/system/lib",
    "/system/lib64",
    "/vendor",
    "/product",
    "/apex",
    "/data",
    "/data/data",
    "/data/user",
    "/data/app",
    "/proc",
    "/dev",
    "/sys",
    "/etc",
    "/mnt",
    "/storage",
    "/sdcard",
};

static bool stealth_runtime_safe(void)
{
    if (!READ_ONCE(ksu_stealth_enabled))
        return false;
    if (unlikely(ksu_is_safe_mode()))
        return false;
    if (unlikely(!READ_ONCE(ksu_boot_completed) && !ksu_late_loaded))
        return false;
    return true;
}

static bool config_has_uid(const struct ksu_stealth_config *cfg, u32 uid)
{
    u32 i;

    if (!cfg)
        return false;
    for (i = 0; i < cfg->uid_count; i++) {
        if (cfg->uids[i] == uid)
            return true;
    }
    return false;
}

static bool path_matches_prefix(const char *path, const char *rule)
{
    size_t rlen = strlen(rule);

    if (rlen == 0)
        return false;
    if (strncmp(path, rule, rlen) != 0)
        return false;
    return path[rlen] == '\0' || path[rlen] == '/';
}

static bool is_valid_custom_path(const char *path)
{
    size_t len;
    size_t i;

    if (!path || path[0] != '/')
        return false;
    len = strnlen(path, KSU_STEALTH_PATH_MAX);
    if (len < 2 || len >= KSU_STEALTH_PATH_MAX)
        return false;
    if (path[len - 1] == '/')
        return false;
    for (i = 0; i < ARRAY_SIZE(forbidden_custom_prefixes); i++) {
        if (strcmp(path, forbidden_custom_prefixes[i]) == 0)
            return false;
    }
    return true;
}

static bool ascii_contains_icase(const char *haystack, const char *needle)
{
    size_t nlen = strlen(needle);
    size_t hlen = strlen(haystack);
    size_t i, j;

    if (nlen == 0 || hlen < nlen)
        return false;
    for (i = 0; i + nlen <= hlen; i++) {
        for (j = 0; j < nlen; j++) {
            char a = haystack[i + j];
            char b = needle[j];
            if (a >= 'A' && a <= 'Z')
                a = a - 'A' + 'a';
            if (b >= 'A' && b <= 'Z')
                b = b - 'A' + 'a';
            if (a != b)
                break;
        }
        if (j == nlen)
            return true;
    }
    return false;
}

static void radar_record(u32 uid, u32 syscall_nr, u32 action, const char *path)
{
    unsigned long flags;
    struct ksu_stealth_radar_event *ev;

    spin_lock_irqsave(&radar_lock, flags);
    ev = &radar_ring[radar_head];
    ev->seq = radar_next_seq++;
    ev->ts_ns = ktime_get_real_ns();
    ev->uid = uid;
    ev->pid = task_tgid_nr(current);
    ev->syscall_nr = syscall_nr;
    ev->action = action;
    get_task_comm(ev->comm, current);
    if (path) {
        strscpy(ev->path, path, sizeof(ev->path));
    } else {
        ev->path[0] = '\0';
    }
    radar_head = (radar_head + 1) % KSU_STEALTH_RADAR_CAP;
    if (radar_count < KSU_STEALTH_RADAR_CAP)
        radar_count++;
    radar_total_blocked++;
    spin_unlock_irqrestore(&radar_lock, flags);
}

static bool is_target_app_fast(u32 *out_uid, u32 *out_flags)
{
    u32 uid;
    const struct ksu_stealth_config *cfg;
    bool hit = false;

    if (likely(!stealth_runtime_safe()))
        return false;

    uid = current_uid().val;
    if (likely(uid < FIRST_APP_UID))
        return false;

    if (unlikely(ksu_is_allow_uid_for_current(uid)))
        return false;

    rcu_read_lock();
    cfg = rcu_dereference(g_stealth_cfg);
    if (cfg && config_has_uid(cfg, uid)) {
        hit = true;
        if (out_flags)
            *out_flags = cfg->flags;
    }
    rcu_read_unlock();

    if (hit && out_uid)
        *out_uid = uid;
    return hit;
}

static bool match_hidden_path_locked_rcu(u32 uid, const char *path, u32 *out_action, bool *out_log)
{
    const struct ksu_stealth_config *cfg;
    u32 i;
    bool matched = false;
    u32 action = KSU_STEALTH_ACTION_PATH_BLOCKED;
    bool log_radar = false;

    rcu_read_lock();
    cfg = rcu_dereference(g_stealth_cfg);
    if (cfg && config_has_uid(cfg, uid)) {
        if ((cfg->flags & KSU_STEALTH_FLAG_HIDE_MANAGER) && strstr(path, KSU_PACKAGE_NAME) != NULL) {
            matched = true;
            action = KSU_STEALTH_ACTION_MANAGER_BLOCKED;
        }
        if (!matched && (cfg->flags & KSU_STEALTH_FLAG_BUILTIN_PATHS)) {
            for (i = 0; i < ARRAY_SIZE(builtin_hidden_paths); i++) {
                if (path_matches_prefix(path, builtin_hidden_paths[i])) {
                    matched = true;
                    break;
                }
            }
        }
        if (!matched) {
            for (i = 0; i < cfg->path_count; i++) {
                if (path_matches_prefix(path, cfg->paths[i])) {
                    matched = true;
                    break;
                }
            }
        }
        log_radar = matched && ((cfg->flags & KSU_STEALTH_FLAG_RADAR) != 0);
    }
    rcu_read_unlock();

    if (matched) {
        if (out_action)
            *out_action = action;
        if (out_log)
            *out_log = log_radar;
    }
    return matched;
}

bool ksu_stealth_should_mark_uid(uid_t uid)
{
    const struct ksu_stealth_config *cfg;
    bool hit = false;

    if (likely(!READ_ONCE(ksu_stealth_enabled)))
        return false;
    if (likely(uid < FIRST_APP_UID))
        return false;

    rcu_read_lock();
    cfg = rcu_dereference(g_stealth_cfg);
    hit = config_has_uid(cfg, uid);
    rcu_read_unlock();
    return hit;
}

bool ksu_stealth_should_hide_path_at(int orig_nr, const struct pt_regs *regs)
{
    u32 uid = 0;
    const char __user *fn;
    char path[KSU_STEALTH_PATH_MAX];
    u32 action = KSU_STEALTH_ACTION_PATH_BLOCKED;
    bool log_radar = false;
    long n;

    if (!is_target_app_fast(&uid, NULL))
        return false;

    fn = (const char __user *)untagged_addr((unsigned long)PT_REGS_PARM2(regs));
    if (unlikely(!fn))
        return false;

    n = strncpy_from_user_nofault(path, fn, sizeof(path));
    if (n <= 0)
        return false;
    path[sizeof(path) - 1] = '\0';

    /* Only match absolute paths so relative dfd lookups cannot false-positive. */
    if (path[0] != '/')
        return false;

    if (unlikely(match_hidden_path_locked_rcu(uid, path, &action, &log_radar))) {
        if (log_radar)
            radar_record(uid, (u32)orig_nr, action, path);
        return true;
    }

    return false;
}

long ksu_stealth_handle_openat(int orig_nr, const struct pt_regs *regs)
{
    u32 uid = 0;
    u32 flags = 0;
    const char __user **filename_user;
    const char __user *fn;
    char path[KSU_STEALTH_PATH_MAX];
    u32 action = KSU_STEALTH_ACTION_PATH_BLOCKED;
    bool log_radar = false;
    long n;

    if (!is_target_app_fast(&uid, &flags))
        return ksu_syscall_table[orig_nr](regs);

    filename_user = (const char __user **)&PT_REGS_PARM2((struct pt_regs *)regs);
    fn = (const char __user *)untagged_addr((unsigned long)*filename_user);
    if (unlikely(!fn))
        return ksu_syscall_table[orig_nr](regs);

    n = strncpy_from_user_nofault(path, fn, sizeof(path));
    if (n <= 0)
        return ksu_syscall_table[orig_nr](regs);
    path[sizeof(path) - 1] = '\0';

    if (path[0] != '/')
        return ksu_syscall_table[orig_nr](regs);

    /* 1. Path & Manager Package Cloaking */
    if (unlikely(match_hidden_path_locked_rcu(uid, path, &action, &log_radar))) {
        if (log_radar)
            radar_record(uid, (u32)orig_nr, action, path);
        return -ENOENT;
    }

    /* 2. Per-App /dev/__properties__ Read-Only Shadow Redirection */
    if ((flags & KSU_STEALTH_FLAG_PROP_SHADOW) && strncmp(path, PROP_DEV_PREFIX, sizeof(PROP_DEV_PREFIX) - 1) == 0) {
        int open_flags = (int)PT_REGS_PARM3(regs);
        const char *leaf = path + (sizeof(PROP_DEV_PREFIX) - 1);

        if ((open_flags & O_ACCMODE) == O_RDONLY && leaf[0] != '\0' && strchr(leaf, '/') == NULL &&
            strstr(leaf, "..") == NULL) {
            char shadow_path[KSU_STEALTH_PATH_MAX + 32];
            struct path check_p;
            const struct cred *old_cred;
            int plen = scnprintf(shadow_path, sizeof(shadow_path), "%s%s", PROP_SHADOW_DIR, leaf);

            if (plen > 0 && plen < (int)sizeof(shadow_path) - 1) {
                old_cred = override_creds(ksu_cred);
                if (kern_path(shadow_path, 0, &check_p) == 0) {
                    path_put(&check_p);
                    char __user *user_shadow = userspace_stack_buffer(shadow_path, plen + 1);
                    if (user_shadow) {
                        const char __user *orig_fn = *filename_user;
                        long ret;
                        *filename_user = user_shadow;
                        ret = ksu_syscall_table[orig_nr](regs);
                        *filename_user = orig_fn;
                        revert_creds(old_cred);
                        if (ret >= 0 && (flags & KSU_STEALTH_FLAG_RADAR))
                            radar_record(uid, (u32)orig_nr, KSU_STEALTH_ACTION_PROP_SHADOWED, path);
                        return ret;
                    }
                }
                revert_creds(old_cred);
            }
        }
    }

    return ksu_syscall_table[orig_nr](regs);
}

long ksu_stealth_handle_uname(int orig_nr, const struct pt_regs *regs)
{
    long ret;
    u32 uid = 0;
    const struct ksu_stealth_config *cfg;
    char spoof[KSU_STEALTH_UNAME_MAX];
    bool do_spoof = false;
    bool log_radar = false;

    ret = ksu_syscall_table[orig_nr](regs);
    if (ret != 0)
        return ret;

    if (!is_target_app_fast(&uid, NULL))
        return ret;

    rcu_read_lock();
    cfg = rcu_dereference(g_stealth_cfg);
    if (cfg && (cfg->flags & KSU_STEALTH_FLAG_UNAME_SPOOF) && cfg->uname_release[0] != '\0' &&
        config_has_uid(cfg, uid)) {
        strscpy(spoof, cfg->uname_release, sizeof(spoof));
        do_spoof = true;
        log_radar = (cfg->flags & KSU_STEALTH_FLAG_RADAR) != 0;
    }
    rcu_read_unlock();

    if (unlikely(do_spoof)) {
        struct new_utsname __user *uts =
            (struct new_utsname __user *)untagged_addr((unsigned long)PT_REGS_SYSCALL_PARM1(regs));
        if (uts) {
            /* Zero-pad full release buffer so no trailing bytes of real kernel string leak. */
            char padded[sizeof(uts->release)];
            memset(padded, 0, sizeof(padded));
            strscpy(padded, spoof, sizeof(padded));
            if (copy_to_user(uts->release, padded, sizeof(padded)) == 0 && log_radar) {
                radar_record(uid, (u32)orig_nr, KSU_STEALTH_ACTION_UNAME_SPOOFED, spoof);
            }
        }
    }

    return ret;
}

long ksu_stealth_handle_statfs(int orig_nr, const struct pt_regs *regs, bool by_path)
{
    long ret;
    u32 uid = 0;
    u32 flags = 0;
    char path[KSU_STEALTH_PATH_MAX];
    bool should_spoof_path = !by_path;
    u32 i;

    ret = ksu_syscall_table[orig_nr](regs);
    if (ret != 0)
        return ret;

    if (!is_target_app_fast(&uid, &flags))
        return ret;

    if (!(flags & KSU_STEALTH_FLAG_STATFS_SPOOF))
        return ret;

    path[0] = '\0';
    if (by_path) {
        const char __user *fn = (const char __user *)untagged_addr((unsigned long)PT_REGS_SYSCALL_PARM1(regs));
        long n;
        if (!fn)
            return ret;
        n = strncpy_from_user_nofault(path, fn, sizeof(path));
        if (n <= 0)
            return ret;
        path[sizeof(path) - 1] = '\0';
        for (i = 0; i < ARRAY_SIZE(spoofed_statfs_prefixes); i++) {
            if (path_matches_prefix(path, spoofed_statfs_prefixes[i])) {
                should_spoof_path = true;
                break;
            }
        }
    }

    if (should_spoof_path) {
        long __user *f_type_user = (long __user *)untagged_addr((unsigned long)PT_REGS_PARM2(regs));
        long f_type = 0;
        if (f_type_user && copy_from_user(&f_type, f_type_user, sizeof(f_type)) == 0) {
            if (f_type == OVERLAYFS_SUPER_MAGIC || (by_path && f_type == TMPFS_MAGIC)) {
                long fake_type = EROFS_SUPER_MAGIC_V1;
                if (copy_to_user(f_type_user, &fake_type, sizeof(fake_type)) == 0 &&
                    (flags & KSU_STEALTH_FLAG_RADAR)) {
                    radar_record(uid, (u32)orig_nr, KSU_STEALTH_ACTION_STATFS_SPOOFED,
                                 path[0] ? path : "(fstatfs:overlay)");
                }
            }
        }
    }

    return ret;
}

long ksu_stealth_handle_connect(int orig_nr, const struct pt_regs *regs)
{
    u32 uid = 0;
    u32 flags = 0;
    int addrlen;
    const void __user *uaddr;
    struct sockaddr_un sun;
    char name[112];
    int copy_len;
    bool abstract_ns;
    u32 i;

    if (!is_target_app_fast(&uid, &flags))
        return ksu_syscall_table[orig_nr](regs);

    if (!(flags & KSU_STEALTH_FLAG_SOCKET_HIDE))
        return ksu_syscall_table[orig_nr](regs);

    addrlen = (int)PT_REGS_PARM3(regs);
    if (addrlen < 3 || addrlen > (int)sizeof(sun))
        return ksu_syscall_table[orig_nr](regs);

    uaddr = (const void __user *)untagged_addr((unsigned long)PT_REGS_PARM2(regs));
    if (unlikely(!uaddr))
        return ksu_syscall_table[orig_nr](regs);

    memset(&sun, 0, sizeof(sun));
    if (copy_from_user(&sun, uaddr, addrlen) != 0)
        return ksu_syscall_table[orig_nr](regs);

    if (sun.sun_family != AF_UNIX)
        return ksu_syscall_table[orig_nr](regs);

    abstract_ns = (sun.sun_path[0] == '\0');
    copy_len = addrlen - (int)offsetof(struct sockaddr_un, sun_path);
    if (abstract_ns) {
        if (copy_len <= 1)
            return ksu_syscall_table[orig_nr](regs);
        name[0] = '@';
        copy_len = min(copy_len - 1, (int)sizeof(name) - 2);
        memcpy(name + 1, sun.sun_path + 1, copy_len);
        name[1 + copy_len] = '\0';
    } else {
        copy_len = min(copy_len, (int)sizeof(name) - 1);
        memcpy(name, sun.sun_path, copy_len);
        name[copy_len] = '\0';
    }

    for (i = 0; i < ARRAY_SIZE(blocked_socket_tokens); i++) {
        if (ascii_contains_icase(name, blocked_socket_tokens[i])) {
            if (flags & KSU_STEALTH_FLAG_RADAR)
                radar_record(uid, (u32)orig_nr, KSU_STEALTH_ACTION_SOCKET_BLOCKED, name);
            return -ECONNREFUSED;
        }
    }

    return ksu_syscall_table[orig_nr](regs);
}

static struct ksu_stealth_config *stealth_clone_config_locked(void)
{
    struct ksu_stealth_config *cur;
    struct ksu_stealth_config *next;

    next = kzalloc(sizeof(*next), GFP_KERNEL);
    if (!next)
        return NULL;

    cur = rcu_dereference_protected(g_stealth_cfg, lockdep_is_held(&stealth_write_mutex));
    if (cur) {
        memcpy(next, cur, sizeof(*next));
    } else {
        next->flags = KSU_STEALTH_DEFAULT_FLAGS;
    }
    return next;
}

static void stealth_publish_config_locked(struct ksu_stealth_config *next)
{
    struct ksu_stealth_config *old =
        rcu_dereference_protected(g_stealth_cfg, lockdep_is_held(&stealth_write_mutex));
    rcu_assign_pointer(g_stealth_cfg, next);
    if (old)
        kfree_rcu(old, rcu);
}

static int stealth_feature_get(u64 *value)
{
    *value = READ_ONCE(ksu_stealth_enabled) ? 1 : 0;
    return 0;
}

static int stealth_feature_set(u64 value)
{
    bool enable = value != 0;

    WRITE_ONCE(ksu_stealth_enabled, enable);
    ksu_mark_running_process();
    pr_info("stealth: set to %d\n", enable);
    return 0;
}

static const struct ksu_feature_handler stealth_feature_handler = {
    .feature_id = KSU_FEATURE_STEALTH,
    .name = "stealth",
    .get_handler = stealth_feature_get,
    .set_handler = stealth_feature_set,
};

int ksu_stealth_ioctl(void __user *arg)
{
    struct ksu_stealth_ctl_cmd cmd;
    struct ksu_stealth_config *cur;
    struct ksu_stealth_config *next;
    int err = 0;
    u32 i;

    if (copy_from_user(&cmd, arg, sizeof(cmd)))
        return -EFAULT;

    cmd.text[sizeof(cmd.text) - 1] = '\0';

    switch (cmd.op) {
    case KSU_STEALTH_OP_GET_STATUS: {
        unsigned long irq_flags;

        rcu_read_lock();
        cur = rcu_dereference(g_stealth_cfg);
        cmd.flags = cur ? cur->flags : 0;
        cmd.uid = READ_ONCE(ksu_stealth_enabled) ? 1 : 0;
        cmd.count = cur ? cur->uid_count : 0;
        cmd.extra = cur ? cur->path_count : 0;
        if (cur)
            strscpy(cmd.text, cur->uname_release, sizeof(cmd.text));
        else
            cmd.text[0] = '\0';
        rcu_read_unlock();

        spin_lock_irqsave(&radar_lock, irq_flags);
        cmd.total = radar_total_blocked;
        spin_unlock_irqrestore(&radar_lock, irq_flags);

        if (copy_to_user(arg, &cmd, sizeof(cmd)))
            return -EFAULT;
        return 0;
    }

    case KSU_STEALTH_OP_SET_FLAGS: {
        mutex_lock(&stealth_write_mutex);
        next = stealth_clone_config_locked();
        if (!next) {
            mutex_unlock(&stealth_write_mutex);
            return -ENOMEM;
        }
        next->flags = cmd.flags & KSU_STEALTH_ALL_FLAGS;
        stealth_publish_config_locked(next);
        mutex_unlock(&stealth_write_mutex);
        return 0;
    }

    case KSU_STEALTH_OP_ADD_UID: {
        if (cmd.uid < FIRST_APP_UID)
            return -EINVAL;

        mutex_lock(&stealth_write_mutex);
        next = stealth_clone_config_locked();
        if (!next) {
            mutex_unlock(&stealth_write_mutex);
            return -ENOMEM;
        }
        if (!config_has_uid(next, cmd.uid)) {
            if (next->uid_count >= KSU_STEALTH_MAX_UIDS) {
                kfree(next);
                mutex_unlock(&stealth_write_mutex);
                return -ENOSPC;
            }
            next->uids[next->uid_count++] = cmd.uid;
            stealth_publish_config_locked(next);
        } else {
            kfree(next);
        }
        mutex_unlock(&stealth_write_mutex);
        ksu_mark_running_process();
        return 0;
    }

    case KSU_STEALTH_OP_DEL_UID: {
        bool removed = false;

        mutex_lock(&stealth_write_mutex);
        next = stealth_clone_config_locked();
        if (!next) {
            mutex_unlock(&stealth_write_mutex);
            return -ENOMEM;
        }
        for (i = 0; i < next->uid_count; i++) {
            if (next->uids[i] == cmd.uid) {
                next->uids[i] = next->uids[next->uid_count - 1];
                next->uid_count--;
                removed = true;
                break;
            }
        }
        if (removed)
            stealth_publish_config_locked(next);
        else
            kfree(next);
        mutex_unlock(&stealth_write_mutex);
        if (removed)
            ksu_mark_running_process();
        return 0;
    }

    case KSU_STEALTH_OP_CLEAR_UIDS: {
        mutex_lock(&stealth_write_mutex);
        next = stealth_clone_config_locked();
        if (!next) {
            mutex_unlock(&stealth_write_mutex);
            return -ENOMEM;
        }
        next->uid_count = 0;
        stealth_publish_config_locked(next);
        mutex_unlock(&stealth_write_mutex);
        ksu_mark_running_process();
        return 0;
    }

    case KSU_STEALTH_OP_LIST_UIDS: {
        u32 tmp[KSU_STEALTH_MAX_UIDS];
        u32 total = 0;
        u32 to_copy;

        rcu_read_lock();
        cur = rcu_dereference(g_stealth_cfg);
        if (cur) {
            total = cur->uid_count;
            memcpy(tmp, cur->uids, sizeof(u32) * total);
        }
        rcu_read_unlock();

        to_copy = min(cmd.count, total);
        if (to_copy > 0 && cmd.data) {
            if (copy_to_user((void __user *)(unsigned long)cmd.data, tmp, sizeof(u32) * to_copy))
                return -EFAULT;
        }
        cmd.count = to_copy;
        cmd.total = total;
        if (copy_to_user(arg, &cmd, sizeof(cmd)))
            return -EFAULT;
        return 0;
    }

    case KSU_STEALTH_OP_ADD_PATH: {
        bool exists = false;

        if (!is_valid_custom_path(cmd.text))
            return -EINVAL;

        mutex_lock(&stealth_write_mutex);
        next = stealth_clone_config_locked();
        if (!next) {
            mutex_unlock(&stealth_write_mutex);
            return -ENOMEM;
        }
        for (i = 0; i < next->path_count; i++) {
            if (strcmp(next->paths[i], cmd.text) == 0) {
                exists = true;
                break;
            }
        }
        if (!exists) {
            if (next->path_count >= KSU_STEALTH_MAX_PATHS) {
                kfree(next);
                mutex_unlock(&stealth_write_mutex);
                return -ENOSPC;
            }
            strscpy(next->paths[next->path_count], cmd.text, KSU_STEALTH_PATH_MAX);
            next->path_count++;
            stealth_publish_config_locked(next);
        } else {
            kfree(next);
        }
        mutex_unlock(&stealth_write_mutex);
        return 0;
    }

    case KSU_STEALTH_OP_DEL_PATH: {
        bool removed = false;

        mutex_lock(&stealth_write_mutex);
        next = stealth_clone_config_locked();
        if (!next) {
            mutex_unlock(&stealth_write_mutex);
            return -ENOMEM;
        }
        for (i = 0; i < next->path_count; i++) {
            if (strcmp(next->paths[i], cmd.text) == 0) {
                if (i != next->path_count - 1)
                    strscpy(next->paths[i], next->paths[next->path_count - 1], KSU_STEALTH_PATH_MAX);
                next->path_count--;
                removed = true;
                break;
            }
        }
        if (removed)
            stealth_publish_config_locked(next);
        else
            kfree(next);
        mutex_unlock(&stealth_write_mutex);
        return 0;
    }

    case KSU_STEALTH_OP_CLEAR_PATHS: {
        mutex_lock(&stealth_write_mutex);
        next = stealth_clone_config_locked();
        if (!next) {
            mutex_unlock(&stealth_write_mutex);
            return -ENOMEM;
        }
        next->path_count = 0;
        stealth_publish_config_locked(next);
        mutex_unlock(&stealth_write_mutex);
        return 0;
    }

    case KSU_STEALTH_OP_LIST_PATHS: {
        char (*tmp)[KSU_STEALTH_PATH_MAX];
        u32 total = 0;
        u32 to_copy;

        tmp = kmalloc_array(KSU_STEALTH_MAX_PATHS, KSU_STEALTH_PATH_MAX, GFP_KERNEL);
        if (!tmp)
            return -ENOMEM;

        rcu_read_lock();
        cur = rcu_dereference(g_stealth_cfg);
        if (cur) {
            total = cur->path_count;
            memcpy(tmp, cur->paths, (size_t)total * KSU_STEALTH_PATH_MAX);
        }
        rcu_read_unlock();

        to_copy = min(cmd.count, total);
        if (to_copy > 0 && cmd.data) {
            if (copy_to_user((void __user *)(unsigned long)cmd.data, tmp, (size_t)to_copy * KSU_STEALTH_PATH_MAX))
                err = -EFAULT;
        }
        kfree(tmp);
        if (err)
            return err;

        cmd.count = to_copy;
        cmd.total = total;
        if (copy_to_user(arg, &cmd, sizeof(cmd)))
            return -EFAULT;
        return 0;
    }

    case KSU_STEALTH_OP_SET_UNAME: {
        mutex_lock(&stealth_write_mutex);
        next = stealth_clone_config_locked();
        if (!next) {
            mutex_unlock(&stealth_write_mutex);
            return -ENOMEM;
        }
        strscpy(next->uname_release, cmd.text, sizeof(next->uname_release));
        stealth_publish_config_locked(next);
        mutex_unlock(&stealth_write_mutex);
        return 0;
    }

    case KSU_STEALTH_OP_READ_RADAR: {
        struct ksu_stealth_radar_event *tmp;
        unsigned long irq_flags;
        u32 avail;
        u32 to_copy;
        u32 idx;

        tmp = kmalloc_array(KSU_STEALTH_RADAR_CAP, sizeof(*tmp), GFP_KERNEL);
        if (!tmp)
            return -ENOMEM;

        spin_lock_irqsave(&radar_lock, irq_flags);
        avail = radar_count;
        to_copy = min(cmd.count, avail);
        /* Return newest events first for immediate UI rendering. */
        for (i = 0; i < to_copy; i++) {
            idx = (radar_head + KSU_STEALTH_RADAR_CAP - 1 - i) % KSU_STEALTH_RADAR_CAP;
            tmp[i] = radar_ring[idx];
        }
        cmd.total = radar_total_blocked;
        spin_unlock_irqrestore(&radar_lock, irq_flags);

        if (to_copy > 0 && cmd.data) {
            if (copy_to_user((void __user *)(unsigned long)cmd.data, tmp, sizeof(*tmp) * to_copy))
                err = -EFAULT;
        }
        kfree(tmp);
        if (err)
            return err;

        cmd.count = to_copy;
        if (copy_to_user(arg, &cmd, sizeof(cmd)))
            return -EFAULT;
        return 0;
    }

    case KSU_STEALTH_OP_CLEAR_RADAR: {
        unsigned long irq_flags;

        spin_lock_irqsave(&radar_lock, irq_flags);
        radar_head = 0;
        radar_count = 0;
        radar_total_blocked = 0;
        spin_unlock_irqrestore(&radar_lock, irq_flags);
        return 0;
    }

    default:
        return -EINVAL;
    }
}

void __init ksu_stealth_init(void)
{
    struct ksu_stealth_config *init_cfg;

    init_cfg = kzalloc(sizeof(*init_cfg), GFP_KERNEL);
    if (init_cfg) {
        init_cfg->flags = KSU_STEALTH_DEFAULT_FLAGS;
        rcu_assign_pointer(g_stealth_cfg, init_cfg);
    }

    if (ksu_register_feature_handler(&stealth_feature_handler)) {
        pr_err("stealth: failed to register feature handler\n");
    }
}

void __exit ksu_stealth_exit(void)
{
    struct ksu_stealth_config *old;

    WRITE_ONCE(ksu_stealth_enabled, false);
    ksu_unregister_feature_handler(KSU_FEATURE_STEALTH);

    mutex_lock(&stealth_write_mutex);
    old = rcu_dereference_protected(g_stealth_cfg, lockdep_is_held(&stealth_write_mutex));
    rcu_assign_pointer(g_stealth_cfg, NULL);
    mutex_unlock(&stealth_write_mutex);
    if (old)
        kfree(old);
}
