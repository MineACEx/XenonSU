# 从源码构建

## 环境要求

- JDK 21
- Android SDK 37 与 NDK 29
- 带 `aarch64-linux-android` 目标的 Rust
- `cargo-ndk`

## 管理器

```bash
cd manager
./gradlew :app:assembleRelease
```

APK 输出在 `manager/app/build/outputs/apk/release/`。

管理器构建 **必须** 在 `app/src/main/jniLibs/arm64-v8a/` 里有一份 `libksud.so`。没有它，
构建会在打包阶段失败。

签名从 `manager/sign.properties` 读取。把 `sign.example.properties` 复制过去，填上你自己的
keystore 路径与口令。这两个文件都不进版本库。

## ksud

```bash
export LIBCLANG_PATH="$ANDROID_NDK_HOME/toolchains/llvm/prebuilt/<host>/bin"
export PATH="$LIBCLANG_PATH:$PATH"

cargo ndk -t arm64-v8a --platform 26 build --release   --manifest-path userspace/ksud/Cargo.toml

cp target/aarch64-linux-android/release/ksud    manager/app/src/main/jniLibs/arm64-v8a/libksud.so
```

## 打包 ksud 的两个坑

`ksud` 用 `rust-embed` 把八个预编译内核模块嵌进自己，下面两步都很容易错：

1. **模块必须在构建前就位。** `userspace/ksud/bin/.gitignore` 排除了 `**/*.ko`，所以刚
   clone 下来一个都没有。从 KernelSU 的 release 取来放进 `userspace/ksud/bin/aarch64/`，
   再构建。`rust-embed` 配置了 `compression`，所以加完文件必须 **从干净状态重建**——增量构建
   不会把它们收进去：

   ```bash
   cargo clean -p ksud --manifest-path userspace/ksud/Cargo.toml
   ```

2. **Gradle 会把它们又剥掉。** `stripReleaseDebugSymbols` 把嵌入的模块当成调试数据删掉，
   大约 1.4 MB。保住它们：

   ```kotlin
   packaging {
       jniLibs {
           keepDebugSymbols += "**/libksud.so"
       }
   }
   ```

## 验证

发布前必须确认模块真的进了包里：

```bash
ksud kernel supported-kmi   # 应该列出八个 KMI
```

如果什么都不打印，这个 APK 的每次 LKM 安装都会失败并报
`asset not found: <kmi>_kernelsu.ko`。
