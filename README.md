# XenonSU

<p align="center">
  <b>A KernelSU manager rebuilt on the ColorOS 17 component library.</b>
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <a href="README.zh-CN.md">简体中文</a> ·
  <a href="README.zh-TW.md">繁體中文</a>
</p>

---

## What this is

XenonSU is a manager for KernelSU-based root, rewritten so that every screen is drawn with
[COUI](https://github.com/suqi8/coui) — the Compose Multiplatform port of the ColorOS 17 design
language — instead of the stock Material/Miuix components.

`Xenon` is the Greek word for *colour*, which is the point: the manager should look like it belongs
on a ColorOS device rather than like a generic Android app that happens to run on one.

> **Status: placeholder repository.** The project is under active development and this repository
> currently carries only the licence and the readmes. Source, releases and build instructions land
> with the first public build.

## Planned scope

| Area | Notes |
| :--- | :--- |
| Kernel integration | Unchanged from upstream KernelSU — the same `supercall` ABI, the same `ksud` contract. |
| Manager UI | Every screen ported to COUI: home, superuser, modules, settings, appearance, about. |
| Appearance | System / light / dark / Monet, plus a custom key colour. |
| Language | English and Simplified Chinese at launch; further locales as they are contributed. |

## Licensing

GPL-3.0, the same licence as [KernelSU](https://github.com/tiann/KernelSU). See [LICENSE](LICENSE).

Because the manager links against the KernelSU kernel interface and is distributed as a derived
work of a GPL-3.0 project, any binary distribution must ship the corresponding source.

## Credits

- [KernelSU](https://github.com/tiann/KernelSU) — the root solution this manager drives.
- [COUI](https://github.com/suqi8/coui) — the ColorOS 17 component library the whole UI is built on.
- [SukiSU Nova](https://github.com/SukiSU-Nova/SukiSU-Nova) — layout and feature reference.
