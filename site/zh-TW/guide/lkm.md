# LKM 模式

LKM（可載入核心模組）是 XenonSU **不替換核心**就能 root 裝置的方式。修補過的 `init_boot` 正常啟動，
`ksud` 在 late-load 階段載入 `kernelsu.ko`。

## 模組是怎麼被選中的

`ksud` 讀取執行中核心的 KMI，挑出匹配的預編譯模組：

```
android12-5.10   android13-5.10   android13-5.15   android14-5.15
android14-6.1    android15-6.6    android16-6.12   android17-6.18
```

這八個 `.ko` 在構建時被嵌進 `ksud` 二進位制裡。

## 報告「Failed to load ..._kernelsu.ko」

如果安裝頁停在這裡：

```
Patch Error: Failed to load android15-6.6_kernelsu.ko
Caused by: asset not found: android15-6.6_kernelsu.ko
```

說明 APK 裡的 `ksud` 沒有嵌入模組。這發生在原始碼樹 clone 下來卻沒有預編譯 `.ko` 的時候
（`userspace/ksud/bin/.gitignore` 排除了 `**/*.ko`）。

官方構建的 APK 一定攜帶全部八個。如果你自己編譯，務必在 `cargo build` **之前**把模組放進
`userspace/ksud/bin/aarch64/`，並且**從 clean 重新構建**——`rust-embed` 開了壓縮，
增量構建不會拾取新增檔案。

## 還有一個容易漏的資產：ksuinit

`.ko` 齊了也可能繼續報錯：

```
Patch Error: Failed to load ksuinit
Caused by: asset not found: ksuinit
```

`ksuinit` 是解包後引導核心模組的那段程式，同樣被 `**/ksuinit` 排除在 git 之外，需要從上游
release 取 `ksuinit-aarch64` 放到同一目錄。少了它，修補會在解包階段失敗。

## 為什麼用模組而不是打核心補丁

LKM 讓 `vendor_boot`、`dtbo` 以及啟動鏈的其餘部分保持原樣，OTA 更不容易把裝置留在半補狀態。
代價是 LKM 需要與你 KMI 匹配的預編譯模組；打核心補丁則不需要。
