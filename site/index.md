---
layout: home

hero:
  name: XenonSU
  text: Root, in ColorOS colours
  tagline: A KernelSU-based root solution whose entire manager is drawn with the ColorOS 17 component library — same kernel, same module format, a UI that belongs on your phone.
  image:
    src: /logo.svg
    alt: XenonSU
  actions:
    - theme: brand
      text: Get started
      link: /guide/what-is-xenonsu
    - theme: alt
      text: Download
      link: /download
    - theme: alt
      text: GitHub
      link: https://github.com/MineACEx/XenonSU
---

<div class="feature-grid">

<div class="card feature-card">
<img class="feature-icon" src="/icons/kernel.svg" alt="" />
<h3>Kernel-level, not a wrapper</h3>
<p>XenonSU drives the same supercall ABI and the same module format as KernelSU. Modules, App Profiles, su compat and the allowlist all behave exactly as they do upstream — the divergence is visual, not behavioural.</p>
</div>

<div class="card feature-card">
<img class="feature-icon" src="/icons/theme.svg" alt="" />
<h3>ColorOS 17 throughout</h3>
<p>Every screen is built with COUI, the Compose Multiplatform port of the ColorOS 17 design language. Cards use G2 continuous-curvature corners, and the bars carry radiance — light that follows the scroll instead of a fixed translucent slab. Controls answer a press with the system's own spring.</p>
</div>

<div class="card feature-card">
<img class="feature-icon" src="/icons/theme2.svg" alt="" />
<h3>Light, dark, and Monet</h3>
<p>System, light and dark schemes, AMOLED black, and Monet dynamic colour seeded from your wallpaper — plus a custom key colour when you want the accent to be yours.</p>
</div>

<div class="card feature-card">
<img class="feature-icon" src="/icons/module.svg" alt="" />
<h3>LKM across Android 12–17</h3>
<p>The bundled ksud carries prebuilt kernel modules for eight KMIs, from <code>android12-5.10</code> through <code>android17-6.18</code>, so an over-the-air kernel image can be patched without touching a system partition.</p>
</div>

<div class="card feature-card">
<img class="feature-icon" src="/icons/lang.svg" alt="" />
<h3>More than one language</h3>
<p>English and Simplified Chinese ship complete, with a language switcher on every page. Strings live in per-locale files, so adding another language is a translation task, not a code change.</p>
</div>

<div class="card feature-card">
<img class="feature-icon" src="/icons/license.svg" alt="" />
<h3>GPL-3.0, same as upstream</h3>
<p>XenonSU is GPL-3.0, exactly like KernelSU. The source is public, the build is reproducible, and any binary distribution carries its corresponding source.</p>
</div>

</div>

## Why another manager

KernelSU's manager is a solid piece of software, but it looks like a generic Android app. On a
ColorOS device that reads as a visitor: the system draws rounded, frosted, softly-lit surfaces, and
the manager draws Material cards next to them.

XenonSU keeps the kernel side untouched and rebuilds the manager on
[COUI](https://github.com/suqi8/coui) — the component library that ports ColorOS 17's colours,
metrics, motion curves and press feedback into Compose Multiplatform. The result is a manager that
does not look pasted in.

## What stays the same

Nothing about how root works changes:

- the kernel interface is upstream KernelSU's `supercall` ABI;
- `ksud` keeps its contract, and modules install into `/data/adb/modules` as always;
- App Profiles, the allowlist, `su` compat and SELinux handling are untouched;
- modules written for KernelSU run without modification.

If a module works on KernelSU, it works here. The difference is the surface you look at.
