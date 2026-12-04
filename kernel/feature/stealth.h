#ifndef __KSU_H_STEALTH
#define __KSU_H_STEALTH

#include <asm/ptrace.h>
#include <linux/types.h>

void ksu_stealth_init(void);
void ksu_stealth_exit(void);

/*
 * Fast predicate used by tp_marker and setuid_hook to keep SYSCALL_TRACEPOINT
 * enabled exclusively on explicitly targeted unprivileged app UIDs (>= 10000).
 */
bool ksu_stealth_should_mark_uid(uid_t uid);

/*
 * Syscall-path interceptor for path-based probes (newfstatat, faccessat,
 * faccessat2, statx, readlinkat). Returns true if the probe was intercepted
 * and caller should return -ENOENT immediately.
 */
bool ksu_stealth_should_hide_path_at(int orig_nr, const struct pt_regs *regs);

/*
 * openat() handler supporting both path cloaking (-ENOENT) and per-app
 * /dev/__properties__ read-only shadow redirection.
 */
long ksu_stealth_handle_openat(int orig_nr, const struct pt_regs *regs);

/*
 * Post-syscall uname() spoofing hook for explicitly targeted app UIDs.
 */
long ksu_stealth_handle_uname(int orig_nr, const struct pt_regs *regs);

/*
 * Post-syscall statfs() / fstatfs() filesystem magic spoofing (OverlayFS/TmpFS -> EROFS).
 */
long ksu_stealth_handle_statfs(int orig_nr, const struct pt_regs *regs, bool by_path);

/*
 * Pre-syscall connect() interceptor blocking abstract/path AF_UNIX probes
 * targeting Root/KSU/Magisk/Zygisk/LSPosed/ADB sockets.
 */
long ksu_stealth_handle_connect(int orig_nr, const struct pt_regs *regs);

/*
 * Supercall IOCTL dispatcher for KSU_IOCTL_STEALTH_CTL.
 */
int ksu_stealth_ioctl(void __user *arg);

#endif /* __KSU_H_STEALTH */
