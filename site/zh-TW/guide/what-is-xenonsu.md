# XenonSU 是什麼

XenonSU 是一個基於 [KernelSU](https://github.com/tiann/KernelSU) 的 Android root 方案。核心側就是
KernelSU 的；XenonSU 改的是管理器應用，把它重建在 [COUI](https://github.com/suqi8/coui) 之上——那是
ColorOS 17 設計語言的 Compose Multiplatform 移植。

名字取自希臘語「彩色」，這正是重點：管理器該像是屬於一臺 ColorOS 裝置，而不是一個碰巧能跑在上面的
通用 Android 應用。

## 它是什麼

- **核心級 root 方案。** root 由核心模組授予，不靠改系統分割槽。磁碟上不留修改痕跡。
- **模組宿主。** 模組安裝到 `/data/adb/modules`，由核心在開機時掛載，與 KernelSU 完全一致。
- **授權管理器。** 你不授予，就沒有應用能拿到 root；授權按 UID 記錄，跨版本保留。
- **COUI 應用。** 主頁、超級使用者、模組、設定、外觀、關於，全部用 ColorOS 17 元件庫繪製。

## 它不是什麼

- **不是核心的 fork。** 核心補丁就是上游 KernelSU 的。你已經在跑 KernelSU 的話，核心側已經是
  XenonSU 期望的樣子。
- **不是新的模組格式。** `module.prop`、`post-fs-data.sh`、`service.sh` 等都沒有改動；
  XenonSU 模組就是 KernelSU 模組。
- **不是訂閱制。** GPL-3.0，無賬號，無遙測。

## 環境要求

| | |
| :--- | :--- |
| Android | LKM 模式需要 12 以上；管理器本身需 13+ |
| 核心 | LKM 需 GKI `android12-5.10` 至 `android17-6.18` |
| 架構 | arm64-v8a |
| 解鎖 Bootloader | 刷入補丁映象必需 |

## 下一步

- [安裝](/zh-TW/guide/installation) — 刷入補丁映象。
- [LKM 模式](/zh-TW/guide/lkm) — 它做什麼，以及什麼時候會失敗。
