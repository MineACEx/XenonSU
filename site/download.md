# Download

<div class="download-grid">

<div class="download-card">

## Latest release

The manager APK. Version scheme is `vMAJOR.MINOR.PATCH`; the version code is
`major * 10000 + minor * 100 + patch`, so `v1.0.0` is `10000`.

The download link below is stable: it always resolves to the newest release, so it never has to
change between versions.

<div class="pill-row">
<a class="pill VPButton brand" href="https://github.com/MineACEx/XenonSU/releases/latest/download/XenonSU-release.apk">Download APK</a>
<a class="pill VPButton alt" href="https://github.com/MineACEx/XenonSU/releases">All releases</a>
</div>

### If GitHub is slow or blocked

These mirror the same file. Pick whichever loads for you — none of them need a proxy.

<div class="pill-row">
<a class="pill VPButton alt" href="https://gh.catmak.name/https://github.com/MineACEx/XenonSU/releases/latest/download/XenonSU-release.apk">Mirror 1</a>
<a class="pill VPButton alt" href="https://gh-proxy.com/https://github.com/MineACEx/XenonSU/releases/latest/download/XenonSU-release.apk">Mirror 2</a>
<a class="pill VPButton alt" href="https://ghfast.top/https://github.com/MineACEx/XenonSU/releases/latest/download/XenonSU-release.apk">Mirror 3</a>
</div>

</div>

<div class="download-card">

## What you need

| | |
| :--- | :--- |
| Android | 13+ for the manager, 12+ for the kernel side |
| Architecture | arm64-v8a |
| Kernel | GKI `android12-5.10` … `android17-6.18` |
| Unlocked bootloader | required |

</div>

</div>

## Before you flash

Back up `boot` and `init_boot` for your current slot. A patched image that boots is not a recovery
plan.

```bash
adb shell "su -c 'dd if=/dev/block/by-name/init_boot$(getprop ro.boot.slot_suffix) of=/sdcard/init_boot.img'"
adb pull /sdcard/init_boot.img
```

## Which file?

The manager ships one APK. The kernel modules are inside it — there is nothing else to download,
and no separate kernel build to match.

## Verify a download

Every release carries a `SHA256SUMS` file:

```bash
sha256sum -c SHA256SUMS
```
