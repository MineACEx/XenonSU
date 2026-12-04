<div align="center">

<img src="site/public/logo.svg" width="110" alt="XenonSU" />

# XenonSU

**A KernelSU-based root solution with a native ColorOS 17 (COUI) manager and LKM-native kernel stealth.**

[![Release](https://img.shields.io/github/v/release/MineACEx/XenonSU?style=flat-square&color=4FC3F7)](https://github.com/MineACEx/XenonSU/releases)
[![License](https://img.shields.io/badge/license-GPL--3.0-blue?style=flat-square)](LICENSE)
[![Platform](https://img.shields.io/badge/Android-13%2B-3DDC84?style=flat-square&logo=android&logoColor=white)](#requirements)
[![Kernel](https://img.shields.io/badge/KMI-5.10%20%E2%80%93%206.18-8E8E93?style=flat-square)](#requirements)
[![UAPI](https://img.shields.io/badge/UAPI-1%20%C2%B7%20v1.2.0-007AFF?style=flat-square)](#requirements)

**English** · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · [日本語](README.ja.md) · [Русский](README.ru.md)

[Documentation](https://xenonsu.cn/en/docs) · [Download](https://xenonsu.cn/en/download)

</div>

---

## Overview

**XenonSU** pairs a deeply extended KernelSU LKM kernel with an Android manager rebuilt from the ground up on [COUI](https://github.com/suqi8/coui) — the Compose Multiplatform implementation of the ColorOS 17 design language.

Built for modern GKI devices (`android12-5.10` through `android17-6.18`), XenonSU unifies the kernel module, `ksud` daemon, and Android manager under a single aligned contract (**`v1.2.0` / `10200` · `UAPI-1`**), shipping all eight `arm64-v8a` prebuilt LKM modules inside a single release APK.

## Key Features

<table>
<tr><td width="50%" valign="top">

### Xenon Stealth v2
LKM-native kernel cloaking built strictly on public syscall hooks and RCU — zero private struct offsets, full Linux 5.10–6.18 compatibility:
- **Path & manager cloaking** — hides Root traces, custom prefixes, and the manager package path (`-ENOENT`) per target app UID.
- **Per-app `/dev/__properties__` shadow** — sanitizes sensitive boot/USB/ADB properties for selected apps without disabling ADB on your device.
- **Filesystem & socket hardening** — spoofs OverlayFS/TmpFS `statfs` magic to `EROFS` and blocks abstract `AF_UNIX` probes (`@magisk`, `@ksu`, `@zygisk`, `@frida`, etc.).
- **`uname -r` spoofing & Probe Radar** — per-app kernel release spoofing plus a 64-entry zero-allocation live probe log.

</td><td width="50%" valign="top">

### Bento Home & Custom Card Studio
A modular, interactive home dashboard:
- **Freeform Bento grid** — drag to reorder and resize cards across `1×1`, `2×1`, `1×2`, and `2×2` layouts with damped spring physics and G2 continuous-curvature corners.
- **Custom Card Studio** — 4 persistent custom card slots with live WYSIWYG preview, 4 visual styles, 4 layouts, 12 icons, and customizable actions (run Root Shell commands with live output or jump to built-in tools).
- **Hero Card background** — set a custom photo for the status hero card with adaptive cropping and real-time scrim dimming.

</td></tr>
<tr><td width="50%" valign="top">

### ColorOS 17 (COUI) Experience
Native visual craft across every screen:
- **G2 squircle geometry & spring motion** — smooth corner continuity, unclipped press feedback, and consistent `24dp` dialog rhythm.
- **Live glass & wallpaper engine** — Light, Dark, AMOLED black, and wallpaper-seeded Monet palettes, plus real-time opacity and blur sliders synced across the floating bottom bar and dropdown menus.
- **Five built-in locales** — English, Simplified Chinese, Traditional Chinese, Japanese, and Russian.

</td><td width="50%" valign="top">

### AI Lab
On-demand diagnostics powered by streaming reasoning:
- **Module conflict analysis** — inspects installed modules for overlapping hooks and boot-loop risks.
- **Module explainer** — breaks down what an installed module modifies in plain language.
- **Read-only ZIP audit** — statically inspects flashable module ZIPs before installation, complete with collapsible reasoning and a Braille dot-matrix thinking indicator.

</td></tr>
</table>

## Screens

<div align="center">
  <video src="https://github.com/MineACEx/XenonSU/raw/main/docs/media/XenonSU_Promo_1080p30.mp4" controls width="100%"></video>
  <p><sub><a href="docs/media/XenonSU_Promo_1080p30.mp4">Watch / Download 1080p Promo Video</a></sub></p>
</div>

<p align="center">
  <img src="docs/screenshots/01-home-v120.jpg" width="30%" alt="Home" />
  &nbsp;
  <img src="docs/screenshots/02-home-edit.jpg" width="30%" alt="Home Edit Mode" />
  &nbsp;
  <img src="docs/screenshots/03-custom-card.jpg" width="30%" alt="Custom Card Studio" />
</p>
<p align="center">
  <img src="docs/screenshots/04-stealth.jpg" width="30%" alt="Xenon Stealth" />
  &nbsp;
  <img src="docs/screenshots/05-ai-lab.jpg" width="30%" alt="AI Lab" />
</p>

## Requirements

| Component | Requirement |
| :--- | :--- |
| **Android** | Android 13+ for the manager, Android 12+ for the kernel module |
| **Architecture** | `arm64-v8a` (`aarch64`) |
| **Kernel (GKI)** | `android12-5.10` through `android17-6.18` |
| **Version Contract** | Aligned across Manager, `ksud`, and `kernelsu.ko` (`v1.2.0-10200` · `UAPI-1`) |
| **Bootloader** | Unlocked bootloader required to flash a patched `init_boot` / `boot` image |

## Installation

1. Download the latest release APK from [GitHub Releases](https://github.com/MineACEx/XenonSU/releases).
2. Back up your stock `init_boot` and `boot` images before flashing.
3. Open **XenonSU** → **Install** → **Select file and patch**, then choose your stock image.
4. Flash the patched image via `fastboot` and reboot.

For LKM troubleshooting, late-load instructions, and recovery steps, see the [Installation Guide](https://xenonsu.cn/en/docs/guide/installation).

## Usage Guide

1. **Xenon Stealth v2**: Go to **Settings → Kernel Stealth**, enable the master switch, select target apps in **Protected Apps**, and toggle the protections you need (path/manager cloaking, per-app `/dev/__properties__` shadow without affecting ADB, `statfs` EROFS spoofing, abstract socket blocking, `uname -r` spoofing). Use the top-right refresh button to inspect live events in **Probe Radar**.
2. **Bento Home & Custom Cards**: Tap the **Edit** icon on the Home top bar to drag-reorder cards or resize them across `1×1 / 2×1 / 1×2 / 2×2`. Tap **+** to open **Custom Card Studio** and create cards that run Root Shell commands or jump directly to built-in pages.
3. **Theme & Hero Card Background**: Go to **Settings → Appearance** to set a custom Hero Card photo with live dim control, and adjust the bottom tab bar opacity & blur sliders (which also sync live with dropdown menus such as the Home reboot menu).
4. **AI Lab**: Open **AI Lab** to run module conflict analysis, module explanations, or read-only ZIP security audits before flashing.

## Build from Source

```bash
# 1. Place the 8 prebuilt aarch64 *_kernelsu.ko files under userspace/ksud/bin/aarch64/
# 2. Build ksud with the XenonSU package name and embed it into the manager
KSU_PACKAGE_NAME=com.spectrum.xenon \
  cargo ndk -t arm64-v8a --platform 28 build --release --manifest-path userspace/ksud/Cargo.toml
cp target/aarch64-linux-android/release/ksud manager/app/src/main/jniLibs/arm64-v8a/libksud.so

# 3. Build the release APK
cd manager
./gradlew :app:assembleRelease
```

The signed APK is output to `manager/app/build/outputs/apk/release/`.

**Important build notes** (covered in detail in the [Build Guide](https://xenonsu.cn/en/docs/guide/build)):
- **Embedded `.ko` modules**: `userspace/ksud/bin/.gitignore` ignores `**/*.ko`. Copy all eight `aarch64` `kernelsu.ko` files in **before** compiling `ksud`, and run a clean rebuild when updating them so `rust-embed` refreshes its compressed bundle. Verify with `ksud kernel supported-kmi`.
- **Signature alignment**: The manager APK's V2 signing certificate (`KSU_EXPECTED_SIZE` & `KSU_EXPECTED_HASH`) must match the values baked into `kernelsu.ko` (`kernel/Kbuild` and `.github/workflows/build-lkm.yml`), otherwise the kernel will reject the manager after reboot.
- **Native symbol stripping**: Keep `packaging { jniLibs { keepDebugSymbols += "**/libksud.so" } }` so Gradle does not strip the embedded `.ko` payload from `libksud.so`.

## Repository Layout

```text
kernel/      XenonSU kernel module (KernelSU core + Xenon Stealth v2)
uapi/        Shared kernel/userspace UAPI headers (KERNEL_SU_UAPI_VERSION = 1)
userspace/   ksud daemon (Rust) with embedded 5.10–6.18 LKM modules
manager/     Android manager app (Kotlin + Jetpack Compose + COUI)
site/        Documentation website (VitePress, five locales)
```

## Contributing

Translations, kernel/module compatibility reports, and documentation improvements are welcome. Documentation lives in `site/` (VitePress).

Before modifying `kernel/`, `uapi/`, or `userspace/ksud`, read [AGENTS.md](AGENTS.md) to keep the cross-layer UAPI and version contracts aligned.

## License

Licensed under **GPL-3.0**, consistent with [KernelSU](https://github.com/tiann/KernelSU). See [LICENSE](LICENSE) for details.

## Upstream & Credits

- **[KernelSU](https://github.com/tiann/KernelSU)** — Official upstream project providing the core kernel-based root architecture, LKM loader, `supercall` ABI, and `ksud` foundation.
- **[KernelSU-Next](https://github.com/KernelSU-Next/KernelSU-Next)** — Upstream fork and ecosystem reference for GKI compatibility and feature evolution.
- **[SukiSU Nova](https://github.com/SukiSU-Nova/SukiSU-Nova)** — Community fork (formerly SukiSU-Ultra) providing valuable manager layout, interaction, and feature design references.
- **[COUI](https://github.com/suqi8/coui)** — ColorOS 17 Compose Multiplatform component library powering XenonSU's native visual system, G2 corners, blur shaders, and spring animations.
- **[COUI-Kit](https://github.com/ItosEO/COUI-Kit)** — Floating-surface glass material, refraction, edge spotlight, and interactive touch motion powering the floating bottom navigation bar.
