# インストール

XenonSU の入れ方は 2 通りあり、違いは何をパッチするかだけです。

## はじめる前に

現在のブートイメージをバックアップしてください。A/B スロットの端末では次のとおりです。

```bash
adb shell "su -c 'dd if=/dev/block/by-name/boot$(getprop ro.boot.slot_suffix) of=/sdcard/boot.img'"
adb shell "su -c 'dd if=/dev/block/by-name/init_boot$(getprop ro.boot.slot_suffix) of=/sdcard/init_boot.img'"
adb pull /sdcard/boot.img
adb pull /sdcard/init_boot.img
```

このファイルは消さないでください。起動するパッチ済みイメージは、復旧手段そのものではありません。

## 方法 1 — 純正イメージをパッチする（推奨）

1. お使いのビルド番号に一致する **純正ファームウェア** を入手し、`init_boot.img`（Android 13 以降）
   または `boot.img`（Android 12）を取り出します。
2. 端末にコピーします。
3. XenonSU を開き、**インストール** → **ファイルを選択してパッチ** を選びます。
4. イメージを選ぶとパッチが走ります。
5. 書き出されたファイルを取り出して書き込みます。

```bash
fastboot flash init_boot patched_init_boot.img
fastboot reboot
```

マネージャーはカーネルの KMI から `init_boot` か `boot` かを判断します。`android12-*` は `boot`、
それ以降は `init_boot` をパッチします。

## 方法 2 — 直接インストール

すでに別の KernelSU ビルドで root が取れている場合、**直接インストール** は現在のパーティションを
その場でパッチして再起動します。こちらの方が速く、使えるときはインストール画面もこちらを勧めます。

## 書き込み後

マネージャーを開いてください。ホームのカードが **未インストール** ではなく **動作中** になっていれば
成功です。未インストールのままなら、パッチ済みイメージが効いていません。実際に起動しているスロットに
書き込んだかを確認します。

```bash
adb shell getprop ro.boot.slot_suffix
```

## アンインストール

**インストール → アンインストール → 純正イメージを復元** で上で取ったバックアップを使うか、fastboot で
純正の `init_boot`/`boot` を書き込みます。
