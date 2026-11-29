# 下載

<div class="download-grid">

<div class="download-card">

## 最新版本

管理器 APK。版本號規則為 `v主.次.修`，版本程式碼是 `主 * 10000 + 次 * 100 + 修`，所以 `v1.0.0` 對應 `10000`。

<div class="pill-row">
<a class="pill VPButton brand" href="https://github.com/MineACEx/XenonSU/releases/latest/download/XenonSU-release.apk">下載 APK</a>
<a class="pill VPButton alt" href="https://github.com/MineACEx/XenonSU/releases">所有版本</a>
</div>

下面這個連結是固定的：它永遠指向最新版本，換版本也不用改。

### GitHub 慢或打不開

下面幾個鏡像指向同一個檔案，哪個能開啟就用哪個，都不需要代理。

<div class="pill-row">
<a class="pill VPButton alt" href="https://gh.catmak.name/https://github.com/MineACEx/XenonSU/releases/latest/download/XenonSU-release.apk">鏡像 1</a>
<a class="pill VPButton alt" href="https://gh-proxy.com/https://github.com/MineACEx/XenonSU/releases/latest/download/XenonSU-release.apk">鏡像 2</a>
<a class="pill VPButton alt" href="https://ghfast.top/https://github.com/MineACEx/XenonSU/releases/latest/download/XenonSU-release.apk">鏡像 3</a>
</div>
<a class="pill VPButton alt" href="https://github.com/MineACEx/XenonSU/releases">全部版本</a>
</div>

</div>

<div class="download-card">

## 你需要什麼

| | |
| :--- | :--- |
| Android | 管理器 13+，核心側 12+ |
| 架構 | arm64-v8a |
| 核心 | GKI `android12-5.10` … `android17-6.18` |
| 解鎖 Bootloader | 必需 |

</div>


## 刷入之前

先備份當前槽位的 `boot` 與 `init_boot`。能啟動的補丁映象不等於恢復方案。

```bash
adb shell "su -c 'dd if=/dev/block/by-name/init_boot$(getprop ro.boot.slot_suffix) of=/sdcard/init_boot.img'"
adb pull /sdcard/init_boot.img
```

## 該用哪個檔案

只有一個 APK。核心模組就在裡面——沒有別的東西要下，也不需要匹配另一個核心版本。

## 校驗下載

每個版本都附帶 `SHA256SUMS`：

```bash
sha256sum -c SHA256SUMS
```
