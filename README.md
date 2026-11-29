<div align="center">

<img src="site/public/logo.svg" width="110" alt="XenonSU" />

# XenonSU

**A KernelSU manager rebuilt on the ColorOS 17 component library.**

[![Release](https://img.shields.io/github/v/release/MineACEx/XenonSU?style=flat-square&color=4FC3F7)](https://github.com/MineACEx/XenonSU/releases)
[![License](https://img.shields.io/badge/license-GPL--3.0-blue?style=flat-square)](LICENSE)
[![Platform](https://img.shields.io/badge/platform-Android%2013%2B-3DDC84?style=flat-square&logo=android&logoColor=white)](#requirements)
[![Kernel](https://img.shields.io/badge/KMI-5.10%20%E2%80%93%206.18-8E8E93?style=flat-square)](#requirements)

[English](README.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md)

[Documentation](https://mineacex.github.io/XenonSU/) · [Download](https://github.com/MineACEx/XenonSU/releases) · [Community](https://mineacex.github.io/XenonSU/community)

</div>

---

## What this is

XenonSU is a manager for KernelSU-based root, rewritten so every screen is drawn with
[COUI](https://github.com/suqi8/coui) — the Compose Multiplatform port of the ColorOS 17 design
language — instead of the stock Material components.

`Xenon` is the Greek word for *colour*, which is the point: the manager should look like it belongs
on a ColorOS device rather than like a generic Android app that happens to run on one.

The kernel side is untouched. Same `supercall` ABI, same `ksud` contract, same module format. What
changed is the surface you look at.

<table>
<tr><td width="50%">

**Kernel-level, not a wrapper**

Root is granted by the kernel module, not by editing a system partition. Nothing is written to disk.

**ColorOS 17 throughout**

Cards use G2 continuous-curvature corners, bars frost what scrolls under them, controls answer a
press with the system's own spring.

</td><td width="50%">

**Light, dark, and Monet**

System, light, dark, AMOLED black, and a wallpaper-seeded Monet palette — plus a custom key colour,
and an option to let the accent follow your launcher icon.

**Five languages**

English, Simplified Chinese, Traditional Chinese, Japanese and Russian, complete, with a switcher
on every page.

</td></tr>
</table>

## Screens

<p align="center">
  <img src="docs/screenshots/01-home.jpg" width="31%" alt="Home" />
  &nbsp;
  <img src="docs/screenshots/02-settings.jpg" width="31%" alt="Settings" />
  &nbsp;
  <img src="docs/screenshots/03-appearance.jpg" width="31%" alt="Appearance" />
</p>

<p align="center"><sub>Home · Settings · Appearance — captured on a Redmi K90 running HyperOS</sub></p>

## Requirements

| | |
| :--- | :--- |
| Android | 13+ for the manager, 12+ for the kernel side |
| Architecture | arm64-v8a |
| Kernel | GKI `android12-5.10` through `android17-6.18` |
| Bootloader | must be unlocked to flash a patched image |

## Install

1. Download the manager APK from [Releases](https://github.com/MineACEx/XenonSU/releases).
2. Back up your current `boot` and `init_boot`.
3. Open the app → **Install** → **Select file and patch**, pick your stock image.
4. Flash the patched file and reboot.

Full instructions, including the LKM failure modes and what to do when the home card says *not
installed*, are in the [documentation](https://mineacex.github.io/XenonSU/guide/installation).

## Build from source

```bash
# The manager needs libksud.so before Gradle will package it.
cargo ndk -t arm64-v8a --platform 26 build --release --manifest-path userspace/ksud/Cargo.toml
cp target/aarch64-linux-android/release/ksud manager/app/src/main/jniLibs/arm64-v8a/libksud.so

cd manager
./gradlew :app:assembleRelease
```

The APK lands in `manager/app/build/outputs/apk/release/`.

Two traps worth knowing before you start, both covered in
[the build guide](https://mineacex.github.io/XenonSU/guide/build):

- `userspace/ksud/bin/.gitignore` excludes `**/*.ko`, so a fresh clone carries none of the eight
  prebuilt kernel modules. Add them **before** the Rust build, and rebuild from clean —
  `rust-embed` uses compression and will not pick up new files incrementally.
- Gradle's `stripReleaseDebugSymbols` treats the embedded modules as debug data and removes about
  1.4 MB. Keep them with `packaging { jniLibs { keepDebugSymbols += "**/libksud.so" } }`.

Verify before shipping: `ksud kernel supported-kmi` should list eight KMIs.

## Repository layout

```
kernel/      Kernel module — the same supercall ABI as upstream KernelSU
userspace/   ksud daemon, which embeds the eight prebuilt .ko files
manager/     The Android app: Kotlin + Compose, drawn entirely with COUI
uapi/        The kernel/userspace contract header
site/        Documentation site (VitePress, five locales)
```

## Contributing

Translations, module compatibility reports and documentation fixes are all welcome. The docs live
in `site/`; adding a language means dropping a folder that mirrors the root layout and adding one
entry to `site/.vitepress/config.mjs` — no code changes.

Read [AGENTS.md](AGENTS.md) before touching the kernel or the Rust userspace: it records the
contracts that must stay aligned across `kernel/`, `userspace/ksud` and `manager/`.

## Licensing

GPL-3.0, the same licence as [KernelSU](https://github.com/tiann/KernelSU). See [LICENSE](LICENSE).

The manager links against the KernelSU kernel interface and is a derived work of a GPL-3.0 project,
so any binary distribution must ship the corresponding source.

## Credits

- [KernelSU](https://github.com/tiann/KernelSU) — the root solution this manager drives.
- [COUI](https://github.com/suqi8/coui) — the ColorOS 17 component library the whole UI is built on.
- [SukiSU Nova](https://github.com/SukiSU-Nova/SukiSU-Nova) — layout and feature reference.
