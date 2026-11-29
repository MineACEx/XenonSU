# ソースからビルド

## 要件

- JDK 21
- Android SDK 37 と NDK 29
- `aarch64-linux-android` ターゲット付きの Rust
- `cargo-ndk`

## マネージャー

```bash
cd manager
./gradlew :app:assembleRelease
```

APK は `manager/app/build/outputs/apk/release/` に出力されます。

マネージャーのビルドには `app/src/main/jniLibs/arm64-v8a/` の `libksud.so` が **必須** です。
下記を参照してください。

## ksud

```bash
export LIBCLANG_PATH="$ANDROID_NDK_HOME/toolchains/llvm/prebuilt/<host>/bin"
export PATH="$LIBCLANG_PATH:$PATH"

cargo ndk -t arm64-v8a --platform 26 build --release   --manifest-path userspace/ksud/Cargo.toml

cp target/aarch64-linux-android/release/ksud    manager/app/src/main/jniLibs/arm64-v8a/libksud.so
```

## ksud を固めるときの 2 つの罠

`ksud` は 8 つのビルド済みカーネルモジュールを `rust-embed` で埋め込みます。下の 2 つはどちらも
間違えやすいところです。

1. **モジュールはビルド前に存在している必要があります。** `userspace/ksud/bin/.gitignore` が
   `**/*.ko` を除外しているので、clone 直後は 1 つもありません。KernelSU のリリースから取って
   `userspace/ksud/bin/aarch64/` に置いてからビルドします。`rust-embed` は `compression` 付きなので、
   ファイルを足したら **クリーンから作り直す** 必要があります。増分ビルドでは拾いません。

2. **Gradle がまた剥がします。** `stripReleaseDebugSymbols` は埋め込んだモジュールをデバッグデータと
   みなして約 1.4 MB 削除します。残すには次のようにします。

   ```kotlin
   packaging {
       jniLibs {
           keepDebugSymbols += "**/libksud.so"
       }
   }
   ```

出荷前に検証してください。

```bash
ksud kernel supported-kmi   # 8 つの KMI が並ぶはず
```

何も出力しない場合、その APK の LKM インストールはすべて
`asset not found: <kmi>_kernelsu.ko` で失敗します。
