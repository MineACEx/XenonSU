# ダウンロード

<div class="download-grid">

<div class="download-card">

## 最新リリース

マネージャーの APK です。バージョンは `vMAJOR.MINOR.PATCH`、バージョンコードは
`major * 10000 + minor * 100 + patch` なので、`v1.0.0` は `10000` になります。

<div class="pill-row">
<a class="pill VPButton brand" href="https://github.com/MineACEx/XenonSU/releases/latest">最新の APK を入手</a>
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
