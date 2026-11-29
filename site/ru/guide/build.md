# Сборка из исходников

## Требования

- JDK 21
- Android SDK 37 и NDK 29
- Rust с целью `aarch64-linux-android`
- `cargo-ndk`

## Менеджер

```bash
cd manager
./gradlew :app:assembleRelease
```

APK появится в `manager/app/build/outputs/apk/release/`.

Для сборки менеджера **обязателен** `libksud.so` в `app/src/main/jniLibs/arm64-v8a/`. См. ниже.

## ksud

```bash
export LIBCLANG_PATH="$ANDROID_NDK_HOME/toolchains/llvm/prebuilt/<host>/bin"
export PATH="$LIBCLANG_PATH:$PATH"

cargo ndk -t arm64-v8a --platform 26 build --release   --manifest-path userspace/ksud/Cargo.toml

cp target/aarch64-linux-android/release/ksud    manager/app/src/main/jniLibs/arm64-v8a/libksud.so
```

## Две ловушки при упаковке ksud

`ksud` встраивает восемь предсобранных модулей ядра через `rust-embed`, и оба шага ниже легко
сделать неправильно:

1. **Модули должны существовать до сборки.** `userspace/ksud/bin/.gitignore` исключает `**/*.ko`,
   поэтому в свежем клоне их нет. Возьмите их из релиза KernelSU, положите в
   `userspace/ksud/bin/aarch64/` и только потом собирайте. `rust-embed` настроен с
   `compression`, поэтому после добавления файлов нужно **пересобрать с чистого состояния** —
   инкрементальная сборка их не подхватит.

2. **Gradle их снова вырежет.** `stripReleaseDebugSymbols` считает встроенные модули отладочными
   данными и удаляет около 1.4 MB. Сохраните их:

   ```kotlin
   packaging {
       jniLibs {
           keepDebugSymbols += "**/libksud.so"
       }
   }
   ```

Проверьте перед выпуском:

```bash
ksud kernel supported-kmi   # должен перечислить восемь KMI
```

Если он ничего не выводит, каждая установка через LKM из этого APK упадёт с
`asset not found: <kmi>_kernelsu.ko`.
