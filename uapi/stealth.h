#ifndef __KSU_UAPI_STEALTH_H
#define __KSU_UAPI_STEALTH_H

#include <linux/types.h>

/*
 * Xenon Stealth UAPI — LKM-safe, 5.10–6.18 kernel-level environment cloaking
 * and real-time anti-detection probe radar.
 *
 * All operations strictly apply only to explicitly targeted unprivileged app
 * UIDs (>= 10000, non-allowlisted) after boot completion and outside safe mode.
 */

#define KSU_STEALTH_MAX_UIDS 256
#define KSU_STEALTH_MAX_PATHS 64
#define KSU_STEALTH_PATH_MAX 128
#define KSU_STEALTH_UNAME_MAX 65
#define KSU_STEALTH_RADAR_CAP 64

/* Feature flags bitmask */
static const __u32 KSU_STEALTH_FLAG_BUILTIN_PATHS = (1U << 0);
static const __u32 KSU_STEALTH_FLAG_UNAME_SPOOF = (1U << 1);
static const __u32 KSU_STEALTH_FLAG_RADAR = (1U << 2);
static const __u32 KSU_STEALTH_FLAG_STATFS_SPOOF = (1U << 3);
static const __u32 KSU_STEALTH_FLAG_SOCKET_HIDE = (1U << 4);
static const __u32 KSU_STEALTH_FLAG_HIDE_MANAGER = (1U << 5);
static const __u32 KSU_STEALTH_FLAG_PROP_SHADOW = (1U << 6);

/* Control operations for KSU_IOCTL_STEALTH_CTL */
static const __u32 KSU_STEALTH_OP_GET_STATUS = 0;
static const __u32 KSU_STEALTH_OP_SET_FLAGS = 1;
static const __u32 KSU_STEALTH_OP_ADD_UID = 2;
static const __u32 KSU_STEALTH_OP_DEL_UID = 3;
static const __u32 KSU_STEALTH_OP_CLEAR_UIDS = 4;
static const __u32 KSU_STEALTH_OP_LIST_UIDS = 5;
static const __u32 KSU_STEALTH_OP_ADD_PATH = 6;
static const __u32 KSU_STEALTH_OP_DEL_PATH = 7;
static const __u32 KSU_STEALTH_OP_CLEAR_PATHS = 8;
static const __u32 KSU_STEALTH_OP_LIST_PATHS = 9;
static const __u32 KSU_STEALTH_OP_SET_UNAME = 10;
static const __u32 KSU_STEALTH_OP_READ_RADAR = 11;
static const __u32 KSU_STEALTH_OP_CLEAR_RADAR = 12;

/* Radar event action codes */
static const __u32 KSU_STEALTH_ACTION_PATH_BLOCKED = 1;
static const __u32 KSU_STEALTH_ACTION_UNAME_SPOOFED = 2;
static const __u32 KSU_STEALTH_ACTION_STATFS_SPOOFED = 3;
static const __u32 KSU_STEALTH_ACTION_SOCKET_BLOCKED = 4;
static const __u32 KSU_STEALTH_ACTION_MANAGER_BLOCKED = 5;
static const __u32 KSU_STEALTH_ACTION_PROP_SHADOWED = 6;

struct ksu_stealth_radar_event {
    __u64 seq;
    __u64 ts_ns;
    __u32 uid;
    __u32 pid;
    __u32 syscall_nr;
    __u32 action;
    char comm[16];
    char path[KSU_STEALTH_PATH_MAX];
};

struct ksu_stealth_ctl_cmd {
    __u32 op;
    __u32 flags;
    __u32 uid;
    __u32 count; /* Input: user buffer capacity; Output: written/current count */
    __u32 total; /* Output: total items or cumulative blocked count */
    __u32 extra; /* Output: secondary count (e.g. custom path count in GET_STATUS) */
    __aligned_u64 data; /* Optional user pointer for LIST_UIDS / LIST_PATHS / READ_RADAR */
    char text[KSU_STEALTH_PATH_MAX]; /* Path prefix or uname release string */
};

#endif
