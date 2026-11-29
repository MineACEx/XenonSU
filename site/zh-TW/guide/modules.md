# 模組

模組讓你在不改系統分割槽的前提下改動一個已 root 的系統：它是個 ZIP，把檔案裝進
`/data/adb/modules`，開機時再疊到真實路徑上。這套機制從 Magisk 時代沿用至今，
XenonSU 完全保持相容。

## 安裝

安裝 → **選擇檔案並修補** 同時接受核心映象和模組 ZIP，安裝介面按檔案型別自己選動作，
不需要你另外選一次。模組安裝完成後不需要重啟就會被記錄，但它掛載的檔案要重啟後才出現。

新裝模組預設是啟用的。如果開機後系統起不來，進 recovery 刪掉對應目錄即可——見
[救磚](/zh-TW/guide/faq)。

## 目錄結構

```
/data/adb/modules/<id>/
├── module.prop          # id、name、version、author、description
├── post-fs-data.sh      # 在 post-fs-data 階段執行，阻塞
├── service.sh           # 開機完成後較晚執行
├── system/              # 通過 overlay 疊加到 /system
└── disable              # 存在即停用該模組
```

`post-fs-data.sh` 在 `/data` 掛載後、系統服務啟動前執行，會阻塞開機流程，所以只能放
必須搶先完成的事。`service.sh` 在所有服務起來之後執行，絕大多數的初始化放這裡就夠了。

## 元模組

`module.prop` 裡帶 `metamodule=1` 的模組會接管所有其他模組的掛載。同一時間只能有一個元模組
生效，裝第二個會替換掉第一個。解除安裝元模組前 XenonSU 會警告——其他所有模組都依賴它。

需要改動 `/system` 的模組必須有元模組才能工作，因為 LKM 模式本身不提供 overlay 掛載。

## 模組 Web 介面

模組可以自帶 WebUI：管理器用 WebView 開啟 `webroot/index.html`。XenonSU 的 WebUI 走同一套
KSU JavaScript 橋，所以自帶 WebUI 的模組不用改就能用。

## 解除安裝

在模組頁裡解除安裝。檔案要到下次重啟才真正消失——在那之前模組仍在工作，因為掛載已經建立好了。
想立刻停用它，新建一個 `disable` 檔案然後重啟。
