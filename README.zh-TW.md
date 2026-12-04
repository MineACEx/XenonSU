<div align="center">

<img src="site/public/logo.svg" width="110" alt="XenonSU" />

# XenonSU

**基於 KernelSU 深度擴展，原生 ColorOS 17 (COUI) 管理器與 LKM 級核心隱身方案。**

[![Release](https://img.shields.io/github/v/release/MineACEx/XenonSU?style=flat-square&color=4FC3F7)](https://github.com/MineACEx/XenonSU/releases)
[![License](https://img.shields.io/badge/license-GPL--3.0-blue?style=flat-square)](LICENSE)
[![Platform](https://img.shields.io/badge/Android-13%2B-3DDC84?style=flat-square&logo=android&logoColor=white)](#環境需求)
[![Kernel](https://img.shields.io/badge/KMI-5.10%20%E2%80%93%206.18-8E8E93?style=flat-square)](#環境需求)
[![UAPI](https://img.shields.io/badge/UAPI-1%20%C2%B7%20v1.2.0-007AFF?style=flat-square)](#環境需求)

[English](README.md) · [简体中文](README.zh-CN.md) · **繁體中文** · [日本語](README.ja.md) · [Русский](README.ru.md)

[使用文件](https://xenonsu.cn/zh-TW/docs) · [下載發行版](https://xenonsu.cn/zh-TW/download)

</div>

---

## 專案簡介

**XenonSU** 將深度擴展的 KernelSU LKM 核心模組與基於 [COUI](https://github.com/suqi8/coui)（ColorOS 17 設計語言的 Compose Multiplatform 實作）徹底重構的 Android 管理器融為一體。

面向現代 GKI 裝置（`android12-5.10` 至 `android17-6.18`），XenonSU 將核心模組、`ksud` 守護進程與管理器統一對齊至同一版本與介面契約（**`v1.2.0` / `10200` · `UAPI-1`**），並在單一 Release APK 內完整內建 8 個 `arm64-v8a` 預編譯 LKM 核心模組，開箱即用。

## 核心特色

<table>
<tr><td width="50%" valign="top">

### Xenon Stealth v2 核心隱身
完全基於公開穩定 Syscall Hook 與 RCU 無鎖實作——零私有結構體偏移，原生相容 Linux 5.10–6.18（LKM / Late-Load / GKI）：
- **路徑與管理器套件名隱身**：依目標應用 UID 攔截 Root 痕跡、自訂隱藏前綴與管理器套件路徑探測（回傳 `-ENOENT`）。
- **依應用 `/dev/__properties__` 屬性分身**：僅對勾選應用提供淨化後的唯讀系統屬性副本（`verifiedbootstate`、`flash.locked`、`adbd` 等），**不影響本機 USB 偵錯 / ADB**。
- **分區材質偽裝與 Socket 攔截**：將 `statfs` 回傳的 OverlayFS/TmpFS 偽裝為原廠 `EROFS`，攔截 `@magisk`、`@ksu`、`@zygisk`、`@frida` 等抽象 Socket 探測。
- **`uname -r` 獨立偽裝與探針雷達**：依應用偽裝核心版本字串，內建 64 筆零配置即時攔截雷達日誌。

</td><td width="50%" valign="top">

### Bento 自由首頁與自訂卡片工坊
高度可客製化的模組化看板：
- **Bento 自由網格**：支援拖曳排序與 `1×1`、`2×1`、`1×2`、`2×2` 四種尺寸即時縮放，搭配阻尼彈簧物理動效與 G2 連續曲率圓角。
- **自訂卡片工坊**：提供 4 個持久化自訂卡片槽位，支援即時所見即所得預覽、4 套視覺樣式、4 種內部版面、12 款圖示，支援點擊執行 Root Shell 指令（即時回顯輸出）或直達內建功能頁。
- **英雄卡自訂背景**：支援自選英雄卡背景圖，自適應全部卡片尺寸並支援即時遮罩暗度調整。

</td></tr>
<tr><td width="50%" valign="top">

### ColorOS 17 (COUI) 視覺體驗
貫穿全站的原生級質感與細節：
- **G2 超橢圓與彈簧互動**：平滑圓角、無裁切按壓陰影回饋、統一的 `24dp` 彈窗規範。
- **即時玻璃態與桌布引擎**：支援淺色、深色、AMOLED 純黑與莫內取色，底部懸浮 TAB 列的透明度與模糊半徑調整與全域下拉選單即時聯動。
- **五種內建語言**：完整支援繁體中文、简体中文、English、日本語、Русский。

</td><td width="50%" valign="top">

### AI 實驗室
串流推理驅動的模組分析與安全稽核：
- **模組衝突偵測**：自動掃描已安裝模組，識別潛在掛載/Hook 衝突與開機異常風險。
- **模組解讀**：以淺顯語言拆解模組腳本與系統改動。
- **刷機包唯讀安全稽核**：刷入前靜態分析 ZIP 模組包安全性，支援可摺疊思考過程與盲文點陣思考動畫。

</td></tr>
</table>

## 介面預覽

<div align="center">
  <video src="https://github.com/MineACEx/XenonSU/raw/main/docs/media/XenonSU_Promo_1080p30.mp4" controls width="100%"></video>
  <p><sub><a href="docs/media/XenonSU_Promo_1080p30.mp4">觀看 / 下載 1080p 宣傳影片</a></sub></p>
</div>

<p align="center">
  <img src="docs/screenshots/01-home-v120.jpg" width="30%" alt="首頁" />
  &nbsp;
  <img src="docs/screenshots/02-home-edit.jpg" width="30%" alt="首頁編輯模式" />
  &nbsp;
  <img src="docs/screenshots/03-custom-card.jpg" width="30%" alt="自訂卡片工坊" />
</p>
<p align="center">
  <img src="docs/screenshots/04-stealth.jpg" width="30%" alt="核心隱身" />
  &nbsp;
  <img src="docs/screenshots/05-ai-lab.jpg" width="30%" alt="AI 實驗室" />
</p>

## 環境需求

| 項目 | 需求 |
| :--- | :--- |
| **Android 版本** | 管理器需 Android 13+，核心模組支援 Android 12+ |
| **CPU 架構** | `arm64-v8a`（`aarch64`） |
| **核心版本（GKI）** | `android12-5.10` 至 `android17-6.18` |
| **版本契約** | 管理器、`ksud`、`kernelsu.ko` 三端對齊（`v1.2.0-10200` · `UAPI-1`） |
| **Bootloader** | 需已解鎖 Bootloader 以刷入修補後的 `init_boot` / `boot` 映像 |

## 安裝步驟

1. 前往 [GitHub Releases](https://github.com/MineACEx/XenonSU/releases) 下載最新 Release APK。
2. 刷入前務必備份裝置原廠 `init_boot` 與 `boot` 分區映像。
3. 開啟 **XenonSU** → **安裝** → **選擇並修補檔案**，選取原廠映像完成修補。
4. 使用 `fastboot` 刷入修補後的映像並重新開機。

關於 LKM 故障排除、熱載入與救磚說明，請參閱 [安裝文件](https://xenonsu.cn/zh-TW/docs/guide/installation)。

## 使用教學

1. **Xenon Stealth v2 核心隱身**：進入 **設定 → 核心隱身**，開啟總開關，在「受保護應用名單」中搜尋並勾選目標應用，依需求開啟路徑/套件名隱身、`/dev/__properties__` 屬性分身（不影響本機 ADB）、分區材質偽裝、Socket 攔截與 `uname -r` 偽裝；點擊右上角重新整理按鈕可在底部「探針雷達」即時檢視攔截日誌。
2. **首頁 Bento 看板與自訂卡片**：點擊首頁右上角編輯圖示進入編輯模式，可自由拖曳排序或縮放卡片尺寸（`1×1 / 2×1 / 1×2 / 2×2`）；點擊 `+` 進入「自訂卡片工坊」，自由客製樣式、版面、圖示及點擊動作（執行 Root Shell 指令或直達內建頁面）。
3. **主題與英雄卡背景自訂**：進入 **設定 → 外觀**，開啟英雄卡背景自訂即可選圖並即時調整遮罩暗度；拖動底部 TAB 列透明度與模糊度滑塊，全域下拉選單（如首頁重啟選單）會同步聯動生效。
4. **AI 實驗室**：進入 **AI 實驗室**，可一鍵進行模組衝突偵測、模組解讀，或在刷入前對 ZIP 模組包進行唯讀靜態安全稽核。

## 從原始碼建置

```bash
# 1. 將 8 份預編譯的 aarch64 *_kernelsu.ko 放入 userspace/ksud/bin/aarch64/
# 2. 使用 XenonSU 套件名編譯 ksud 並嵌入管理器
KSU_PACKAGE_NAME=com.spectrum.xenon \
  cargo ndk -t arm64-v8a --platform 28 build --release --manifest-path userspace/ksud/Cargo.toml
cp target/aarch64-linux-android/release/ksud manager/app/src/main/jniLibs/arm64-v8a/libksud.so

# 3. 建置 Release APK
cd manager
./gradlew :app:assembleRelease
```

建置產物位於 `manager/app/build/outputs/apk/release/`。

**建置注意事項**（詳見 [建置指南](https://xenonsu.cn/zh-TW/docs/guide/build)）：
- **預置 `.ko` 模組**：`userspace/ksud/bin/.gitignore` 預設忽略 `**/*.ko`。務必在編譯 `ksud` **之前**放入 8 份 `aarch64` `.ko` 檔案，更新 `.ko` 後需重新觸發 Rust 編譯以確保 `rust-embed` 打包最新模組；可透過 `ksud kernel supported-kmi` 驗證。
- **管理器簽章一致性**：APK 的 V2 簽章憑證（`KSU_EXPECTED_SIZE` 與 `KSU_EXPECTED_HASH`）必須與 `kernelsu.ko` 內建值一致（見 `kernel/Kbuild` 與 `.github/workflows/build-lkm.yml`），否則重新開機後核心將拒絕識別管理器。
- **保留內建載荷**：請保留 `packaging { jniLibs { keepDebugSymbols += "**/libksud.so" } }`，避免 Gradle 剝離 `libksud.so` 中嵌入的核心模組資料。

## 儲存庫結構

```text
kernel/      XenonSU 核心模組（KernelSU 核心 + Xenon Stealth v2）
uapi/        核心與使用者態共享 UAPI 標頭檔（KERNEL_SU_UAPI_VERSION = 1）
userspace/   ksud 守護進程（Rust），內建 5.10–6.18 全矩陣 LKM 模組
manager/     Android 管理器應用（Kotlin + Jetpack Compose + COUI）
site/        官方文件網站（VitePress，五語支援）
```

## 參與貢獻

歡迎提交多語言翻譯、核心/模組相容性回報與文件改進。文件位於 `site/` 目錄（VitePress）。

修改 `kernel/`、`uapi/` 或 `userspace/ksud` 前，請先閱讀 [AGENTS.md](AGENTS.md) 以確保跨層 UAPI 與版本契約保持一致。

## 授權條款

本專案遵循 **GPL-3.0** 授權條款，與 [KernelSU](https://github.com/tiann/KernelSU) 保持一致，詳見 [LICENSE](LICENSE)。

## 上游與致謝

- **[KernelSU](https://github.com/tiann/KernelSU)** — 官方上游專案，提供核心級 Root 架構、LKM 載入機制、`supercall` 通訊協議與 `ksud` 基礎框架。
- **[KernelSU-Next](https://github.com/KernelSU-Next/KernelSU-Next)** — 上游衍生分支，提供 GKI 相容性與生態特性演進參考。
- **[SukiSU Nova](https://github.com/SukiSU-Nova/SukiSU-Nova)** — 社群分支（原 SukiSU-Ultra 繼任專案），提供管理器介面版面、互動細節與功能設計參考。
- **[COUI](https://github.com/suqi8/coui)** — ColorOS 17 Compose Multiplatform 元件庫，為 XenonSU 提供原生視覺體系、G2 連續曲率圓角、即時模糊著色器與彈簧動效。
- **[COUI-Kit](https://github.com/ItosEO/COUI-Kit)** — 提供懸浮液態玻璃材質、折射、邊緣高光與物理觸控動效，驅動底部懸浮導覽列。
