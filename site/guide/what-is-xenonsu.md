# What is XenonSU

XenonSU is a root solution for Android built on [KernelSU](https://github.com/tiann/KernelSU).
The kernel side is KernelSU's; what XenonSU changes is the manager application, which is rebuilt on
[COUI](https://github.com/suqi8/coui) — the Compose Multiplatform port of the ColorOS 17 design
language.

The name is the Greek word for *colour*, which is the whole point: the manager should look like it
belongs on a ColorOS device rather than like a generic Android app that happens to run on one.

## What it is

- **A kernel-based root solution.** Root is granted by a kernel module, not by patching a system
  partition. Nothing is left modified on disk.
- **A module host.** Modules install into `/data/adb/modules` and are mounted by the kernel at
  boot, exactly as with KernelSU.
- **An allowlist manager.** Nothing gets root until you grant it; grants are per-UID and persist
  across updates.
- **A COUI application.** Every screen — home, superuser, modules, settings, appearance, about — is
  drawn with the ColorOS 17 component library.

## What it is not

- **Not a fork of the kernel.** The kernel patch is upstream KernelSU's. If you already run
  KernelSU, the kernel side is already what XenonSU expects.
- **Not a module format.** Module `module.prop`, `post-fs-data.sh`, `service.sh` and the rest
  are unchanged; a XenonSU module is a KernelSU module.
- **Not a subscription.** GPL-3.0, no account, no telemetry.

## Requirements

| | |
| :--- | :--- |
| Android | 12 or newer for LKM mode; the manager app itself installs on Android 13+ |
| Kernel | GKI `android12-5.10` through `android17-6.18` for LKM |
| Architecture | arm64-v8a |
| Unlocked bootloader | required to flash a patched image |

## Next

- [Installation](/guide/installation) — flashing the patched image.
- [LKM mode](/guide/lkm) — what it does and when it fails.
