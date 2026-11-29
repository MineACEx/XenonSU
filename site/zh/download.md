# 下载

<div class="download-grid">

<div class="download-card">

## 最新版本

管理器 APK。版本号规则为 `v主.次.修`，版本代码是 `主 * 10000 + 次 * 100 + 修`，所以 `v1.0.0` 对应 `10000`。

<div class="pill-row">
<a class="pill VPButton brand" href="https://github.com/MineACEx/XenonSU/releases/latest/download/XenonSU-release.apk">下载 APK</a>
<a class="pill VPButton alt" href="https://github.com/MineACEx/XenonSU/releases">全部版本</a>
</div>

下面这个链接是固定的：它永远指向最新版本，换版本也不用改。

### GitHub 慢或者打不开

下面几个镜像指向同一个文件，哪个能打开用哪个，都不需要代理。

<div class="pill-row">
<a class="pill VPButton alt" href="https://gh.catmak.name/https://github.com/MineACEx/XenonSU/releases/latest/download/XenonSU-release.apk">镜像 1</a>
<a class="pill VPButton alt" href="https://gh-proxy.com/https://github.com/MineACEx/XenonSU/releases/latest/download/XenonSU-release.apk">镜像 2</a>
<a class="pill VPButton alt" href="https://ghfast.top/https://github.com/MineACEx/XenonSU/releases/latest/download/XenonSU-release.apk">镜像 3</a>
</div>

</div>

<div class="download-card">

## 你需要什么

| | |
| :--- | :--- |
| Android | 管理器 13+，内核侧 12+ |
| 架构 | arm64-v8a |
| 内核 | GKI `android12-5.10` … `android17-6.18` |
| 解锁 Bootloader | 必需 |

</div>

</div>

## 刷入之前

先备份当前槽位的 `boot` 与 `init_boot`。能启动的补丁镜像不等于恢复方案。

```bash
adb shell "su -c 'dd if=/dev/block/by-name/init_boot$(getprop ro.boot.slot_suffix) of=/sdcard/init_boot.img'"
adb pull /sdcard/init_boot.img
```

## 该用哪个文件

只有一个 APK。内核模块就在里面——没有别的东西要下，也不需要匹配另一个内核版本。

## 校验下载

每个版本都附带 `SHA256SUMS`：

```bash
sha256sum -c SHA256SUMS
```
