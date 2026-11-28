# XenonSU

<p align="center">
  <b>基於 ColorOS 17 元件庫重寫的 KernelSU 管理器。</b>
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <a href="README.zh-CN.md">简体中文</a> ·
  <a href="README.zh-TW.md">繁體中文</a>
</p>

---

## 這是什麼

XenonSU 是一個驅動 KernelSU 類 root 的管理器，所有介面都用
[COUI](https://github.com/suqi8/coui) 繪製——那是 ColorOS 17 設計語言的 Compose Multiplatform
移植——不再使用原版那套 Material / Miuix 元件。

`Xenon` 是希臘語裡「彩色」的意思，也是這個專案的核心：管理器該像是屬於一台 ColorOS 裝置，
而不是一個碰巧能跑在上面的通用 Android 應用。

> **狀態：佔位倉庫。** 專案正在開發中，這個倉庫目前只有授權條款和幾個 README。
> 原始碼、Release 與建置說明會隨第一個公開版本一起落地。

## 規劃範圍

| 部分 | 說明 |
| :--- | :--- |
| 核心接入 | 與上游 KernelSU 一致，不改動——同一套 `supercall` ABI，同一份 `ksud` 契約。 |
| 管理器介面 | 全部介面遷到 COUI：首頁、超級使用者、模組、設定、外觀、關於。 |
| 外觀 | 系統 / 淺色 / 深色 / 莫奈，另加自訂主題色。 |
| 語言 | 首發英文與簡體中文，其餘語言隨貢獻補充。 |

## 授權

GPL-3.0，與 [KernelSU](https://github.com/tiann/KernelSU) 同款。見 [LICENSE](LICENSE)。

管理器連結的是 KernelSU 的核心介面，屬於 GPL-3.0 專案的衍生作品，因此任何二進位散布都必須
同時提供對應原始碼。

## 致謝

- [KernelSU](https://github.com/tiann/KernelSU) —— 本管理器驅動的 root 方案。
- [COUI](https://github.com/suqi8/coui) —— 整個介面所基於的 ColorOS 17 元件庫。
- [SukiSU Nova](https://github.com/SukiSU-Nova/SukiSU-Nova) —— 版面與功能參考。
