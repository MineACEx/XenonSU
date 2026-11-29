<div align="center">

<img src="site/public/logo.svg" width="110" alt="XenonSU" />

# XenonSU

**基於 ColorOS 17 元件庫重寫的 KernelSU 管理器。**

[![Release](https://img.shields.io/github/v/release/MineACEx/XenonSU?style=flat-square&color=4FC3F7)](https://github.com/MineACEx/XenonSU/releases)
[![License](https://img.shields.io/badge/license-GPL--3.0-blue?style=flat-square)](LICENSE)
[![Platform](https://img.shields.io/badge/platform-Android%2013%2B-3DDC84?style=flat-square&logo=android&logoColor=white)](#環境要求)
[![Kernel](https://img.shields.io/badge/KMI-5.10%20%E2%80%93%206.18-8E8E93?style=flat-square)](#環境要求)

[English](README.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md)

[文件](https://mineacex.github.io/XenonSU/zh-TW/) · [下載](https://github.com/MineACEx/XenonSU/releases) · [社群](https://mineacex.github.io/XenonSU/zh-TW/community)

</div>

---

## 這是什麼

XenonSU 是一個驅動 KernelSU 類 root 的管理器，所有介面都用
[COUI](https://github.com/suqi8/coui) 繪製——那是 ColorOS 17 設計語言的 Compose Multiplatform
移植——不再使用原版那套 Material 元件。

`Xenon` 是希臘語裡「彩色」的意思，也是這個專案的核心：管理器該像是屬於一臺 ColorOS 裝置，
而不是一個碰巧能跑在上面的通用 Android 應用。

核心側一行沒動。同一套 `supercall` ABI，同一份 `ksud` 契約，同一種模組格式。變的只是你看到的介面。

<table>
<tr><td width="50%">

**核心級，不是外殼**

root 由核心模組授予，不靠改系統分割槽。磁碟上不留修改痕跡。

**整套 ColorOS 17**

卡片用 G2 連續曲率圓角，頂欄對滑過其下的內容做模糊，控制元件用系統自己的彈簧回應按壓。

</td><td width="50%">

**淺色、深色與莫奈**

支援系統、淺色、深色、AMOLED 純黑，以及從桌布取色的莫奈動態取色——還能指定主題色，
或讓強調色跟隨桌面圖示。

**五種語言**

英文、繁體中文、繁體中文、日文、俄文完整發布，每頁都有語言切換。

</td></tr>
</table>

## 介面

<p align="center">
  <img src="docs/screenshots/01-home.jpg" width="31%" alt="主頁" />
  &nbsp;
  <img src="docs/screenshots/02-settings.jpg" width="31%" alt="設定" />
  &nbsp;
  <img src="docs/screenshots/03-appearance.jpg" width="31%" alt="主題設定" />
</p>

<p align="center"><sub>主頁 · 設定 · 主題設定 —— 取自紅米 K90，HyperOS</sub></p>

## 環境要求

| | |
| :--- | :--- |
| Android | 管理器需 13+，核心側需 12+ |
| 架構 | arm64-v8a |
| 核心 | GKI `android12-5.10` 至 `android17-6.18` |
| Bootloader | 刷入補丁映象前必須解鎖 |

## 安裝

1. 從 [Releases](https://github.com/MineACEx/XenonSU/releases) 下載管理器 APK。
2. 備份當前的 `boot` 與 `init_boot`。
3. 開啟應用 → **安裝** → **選擇檔案並修補**，選中你的原廠映象。
4. 刷入修補後的檔案並重啟。

完整步驟——包括 LKM 的幾種失敗情形，以及主頁顯示「未安裝」時該怎麼辦——見
[文件](https://mineacex.github.io/XenonSU/zh-TW/guide/installation)。

## 從原始碼構建

```bash
# Gradle 打包前，管理器必須先拿到 libksud.so。
cargo ndk -t arm64-v8a --platform 26 build --release --manifest-path userspace/ksud/Cargo.toml
cp target/aarch64-linux-android/release/ksud manager/app/src/main/jniLibs/arm64-v8a/libksud.so

cd manager
./gradlew :app:assembleRelease
```

APK 輸出在 `manager/app/build/outputs/apk/release/`。

開工前有兩個坑值得先知道，[構建文件](https://mineacex.github.io/XenonSU/zh-TW/guide/build) 裡都有：

- `userspace/ksud/bin/.gitignore` 排除了 `**/*.ko`，所以剛 clone 下來時八個預編譯核心模組一個
  都沒有。要在 Rust 構建 **之前** 放進去，並且從乾淨狀態重建——`rust-embed` 用了壓縮，增量構建
  不會撿到新檔案。
- Gradle 的 `stripReleaseDebugSymbols` 會把嵌入的模組當成除錯資料刪掉約 1.4 MB。用
  `packaging { jniLibs { keepDebugSymbols += "**/libksud.so" } }` 保住它們。

釋出前驗證：`ksud kernel supported-kmi` 應該列出八個 KMI。

## 倉庫結構

```
kernel/      核心模組——與上游 KernelSU 相同的 supercall ABI
userspace/   ksud 守護程序，八個預編譯 .ko 就嵌在它裡面
manager/     Android 應用：Kotlin + Compose，介面全部由 COUI 繪製
uapi/        核心與使用者態的契約標頭檔案
site/        文件站（VitePress，五種語言）
```

## 參與貢獻

翻譯、模組相容性反饋和文件修正都歡迎。文件在 `site/` 裡；增加一種語言只需要放一個映象根目錄
佈局的資料夾，再往 `site/.vitepress/config.mjs` 加一條配置——不用改程式碼。

動核心或 Rust 使用者態之前請先讀 [AGENTS.md](AGENTS.md)，它記錄了必須在 `kernel/`、
`userspace/ksud` 與 `manager/` 之間保持一致的那些契約。

## 協議

GPL-3.0，與 [KernelSU](https://github.com/tiann/KernelSU) 同款。見 [LICENSE](LICENSE)。

管理器連結的是 KernelSU 的核心介面，屬於 GPL-3.0 專案的衍生作品，因此任何二進位制分發都必須
同時提供對應原始碼。

## 致謝

- [KernelSU](https://github.com/tiann/KernelSU) —— 本管理器驅動的 root 方案。
- [COUI](https://github.com/suqi8/coui) —— 整個介面所基於的 ColorOS 17 元件庫。
- [SukiSU Nova](https://github.com/SukiSU-Nova/SukiSU-Nova) —— 佈局與功能參考。
