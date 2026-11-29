# 從原始碼構建

## 環境要求

- JDK 21
- Android SDK 37 與 NDK 29
- 帶 `aarch64-linux-android` 目標的 Rust
- `cargo-ndk`

## 管理器

```bash
cd manager
./gradlew :app:assembleRelease
```

APK 輸出在 `manager/app/build/outputs/apk/release/`。

管理器構建 **必須** 在 `app/src/main/jniLibs/arm64-v8a/` 裡有一份 `libksud.so`。沒有它，
構建會在打包階段失敗。

簽名從 `manager/sign.properties` 讀取。把 `sign.example.properties` 複製過去，填上你自己的
keystore 路徑與口令。這兩個檔案都不進版本庫。

## ksud

```bash
export LIBCLANG_PATH="$ANDROID_NDK_HOME/toolchains/llvm/prebuilt/<host>/bin"
export PATH="$LIBCLANG_PATH:$PATH"

cargo ndk -t arm64-v8a --platform 26 build --release   --manifest-path userspace/ksud/Cargo.toml

cp target/aarch64-linux-android/release/ksud    manager/app/src/main/jniLibs/arm64-v8a/libksud.so
```

## 打包 ksud 的兩個坑

`ksud` 用 `rust-embed` 把八個預編譯核心模組嵌進自己，下面兩步都很容易錯：

1. **模組必須在構建前就位。** `userspace/ksud/bin/.gitignore` 排除了 `**/*.ko`，所以剛
   clone 下來一個都沒有。從 KernelSU 的 release 取來放進 `userspace/ksud/bin/aarch64/`，
   再構建。`rust-embed` 配置了 `compression`，所以加完檔案必須 **從乾淨狀態重建**——增量構建
   不會把它們收進去：

   ```bash
   cargo clean -p ksud --manifest-path userspace/ksud/Cargo.toml
   ```

2. **Gradle 會把它們又剝掉。** `stripReleaseDebugSymbols` 把嵌入的模組當成除錯資料刪掉，
   大約 1.4 MB。保住它們：

   ```kotlin
   packaging {
       jniLibs {
           keepDebugSymbols += "**/libksud.so"
       }
   }
   ```

## 驗證

釋出前必須確認模組真的進了包裡：

```bash
ksud kernel supported-kmi   # 應該列出八個 KMI
```

如果什麼都不列印，這個 APK 的每次 LKM 安裝都會失敗並報
`asset not found: <kmi>_kernelsu.ko`。
