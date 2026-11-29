# LKM モード

LKM（ローダブルカーネルモジュール）は、**カーネルを置き換えずに** 端末を root 化する方法です。
パッチ済みの `init_boot` は普通に起動し、`ksud` が遅延ロードの段階で `kernelsu.ko` を読み込みます。

## モジュールの選ばれ方

`ksud` は動作中のカーネルの KMI を読み、一致するビルド済みモジュールを選びます。

```
android12-5.10   android13-5.10   android13-5.15   android14-5.15
android14-6.1    android15-6.6    android16-6.12   android17-6.18
```

これら 8 つの `.ko` はビルド時に `ksud` バイナリへ埋め込まれます。あるビルドが何を積んでいるかは
次のように確認できます。

```bash
ksud kernel supported-kmi
```

## 「Failed to load ..._kernelsu.ko」と出る

インストール画面が次のように止まる場合、

```
Patch Error: Failed to load android15-6.6_kernelsu.ko
Caused by: asset not found: android15-6.6_kernelsu.ko
```

APK 内の `ksud` がモジュールを埋め込まずにビルドされています。これは、ビルド済みの `.ko` が無い
ソースツリー（`userspace/ksud/bin/.gitignore` が `**/*.ko` を除外しています）を clone し、そのまま
バイナリを固めたときに起こります。次のように確認してください。

```bash
ksud kernel supported-kmi   # アセットが無いと何も出力しません
```

公式ビルドの APK は必ず 8 つすべてを積んでいます。ソースからビルドする場合は、`cargo build` の
**前に** モジュールを `userspace/ksud/bin/aarch64/` へ置き、クリーンから作り直してください。
`rust-embed` は `compression` 付きで構成されているため、増分ビルドでは新しく足したファイルを
拾いません。

## なぜカーネルパッチではなくモジュールなのか

LKM は `vendor_boot`、`dtbo` などブートチェーンの他の部分に触れません。そのため OTA 後に
半端なパッチ状態が残りにくくなります。代償は、LKM がその KMI に合うビルド済みモジュールを必要と
することです。カーネルパッチにはそれがありません。
