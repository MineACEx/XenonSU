# ダウンロード

<div class="download-grid">

<div class="download-card">

## 最新リリース

マネージャーの APK です。バージョンは `vMAJOR.MINOR.PATCH`、バージョンコードは
`major * 10000 + minor * 100 + patch` なので、`v1.0.0` は `10000` になります。

<div class="pill-row">
<a class="pill VPButton brand" href="https://github.com/MineACEx/XenonSU/releases/latest/download/XenonSU-release.apk">APK をダウンロード</a>
<a class="pill VPButton alt" href="https://github.com/MineACEx/XenonSU/releases">すべてのリリース</a>
</div>

下のリンクは固定です。常に最新版を指すので、バージョンが変わっても書き換える必要はありません。

### GitHub が遅い、または開けない場合

どれも同じファイルを指すミラーです。開けたものを使ってください。プロキシは不要です。

<div class="pill-row">
<a class="pill VPButton alt" href="https://gh.catmak.name/https://github.com/MineACEx/XenonSU/releases/latest/download/XenonSU-release.apk">ミラー 1</a>
<a class="pill VPButton alt" href="https://gh-proxy.com/https://github.com/MineACEx/XenonSU/releases/latest/download/XenonSU-release.apk">ミラー 2</a>
<a class="pill VPButton alt" href="https://ghfast.top/https://github.com/MineACEx/XenonSU/releases/latest/download/XenonSU-release.apk">ミラー 3</a>
</div>
<a class="pill VPButton alt" href="https://github.com/MineACEx/XenonSU/releases">すべてのリリース</a>
</div>

</div>

<div class="download-card">

## 必要なもの

| | |
| :--- | :--- |
| Android | マネージャーは 13 以上、カーネル側は 12 以上 |
| アーキテクチャ | arm64-v8a |
| カーネル | GKI `android12-5.10` … `android17-6.18` |
| ブートローダー解除 | 必須 |

</div>


## 書き込む前に

現在のスロットの `boot` と `init_boot` をバックアップしてください。起動するパッチ済みイメージは
復旧計画の代わりにはなりません。

```bash
adb shell "su -c 'dd if=/dev/block/by-name/init_boot$(getprop ro.boot.slot_suffix) of=/sdcard/init_boot.img'"
adb pull /sdcard/init_boot.img
```

## どのファイル？

マネージャーは APK ひとつだけです。カーネルモジュールはその中に入っているので、他にダウンロードする
ものはなく、合わせるカーネルビルドもありません。

## ダウンロードの検証

各リリースには `SHA256SUMS` が付きます。

```bash
sha256sum -c SHA256SUMS
```
