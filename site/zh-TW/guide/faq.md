# 常見問題

## 這不就是換了個皮的 KernelSU 嗎？

功能上是，而且這是刻意的。核心介面、`ksud` 契約、模組格式、應用配置語義都是上游 KernelSU
的。重建的是管理器應用，它跑在 COUI 上。想要上游的介面就用上游 KernelSU；想要這套介面但
root 行為完全一致，就用 XenonSU。

## 為什麼沒有「是否允許 root」的彈窗？

因為決定權在核心，不在使用者態守護程序。Magisk 的請求會到一個能畫彈窗的程序；KernelSU 的 `su`
呼叫直接在核心裡查白名單，鏈路上根本沒有能彈出對話方塊的位置。你在管理器裡把應用加進名單，它
從那一刻起就有 root。詳見 [超級使用者](/zh-TW/guide/superuser)。

## 能給 KernelSU 寫的模組用嗎？

能。模組就是一個帶 `module.prop` 和指令碼的 ZIP，這一點沒有變。需要改 `/system` 的模組
仍然需要元模組，規則與上游一致。

## OTA 會把它弄沒嗎？

系統更新會替換 `init_boot`，所以在重新修補之前 root 會丟失。XenonSU 支援 OTA 後裝到另一個
槽位——**安裝到未使用槽位（OTA 後）** 就是幹這個的。

## 主頁卡片為什麼顯示「未安裝」？

核心沒有報告一個與它匹配的管理器。要麼你刷的補丁映象不是實際啟動的那個，要麼核心與管理器的
UAPI 版本不一致。查一下：

```bash
adb shell getprop ro.boot.slot_suffix
```

如果槽位是 `_b` 而你刷的是 `init_boot_a`，就是這個原因。

## 能和 SukiSU 的核心一起用嗎？

只有核心報告了相容的管理器才行。SukiSU 在 `/data/adb/ksu/.dynamic_managers` 裡維護一份動態
管理器白名單；沒有這份名單的核心永遠不會置上管理器標誌，於是管理器會正確地顯示未安裝。

## 刷完開不了機怎麼辦？

進 fastboot，刷回你最開始備份的 `init_boot`（或 `boot`）：

```bash
fastboot flash init_boot init_boot.img
fastboot reboot
```

這就是為什麼 [安裝](/zh-TW/guide/installation) 第一步是備份。救磚細節見
[救磚](/zh-TW/guide/faq)。

## 有遙測嗎？

沒有。唯一的網路請求是更新檢查（打到本專案的 GitHub Releases），以及模組自己發起的東西。
管理器不上報任何使用資料。
