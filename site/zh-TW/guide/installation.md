# 安裝

安裝 XenonSU 有兩種方式，區別只在於你補哪個分割槽。

## 動手之前

先備份當前的 boot 映象。A/B 分割槽裝置上：

```bash
adb shell "su -c 'dd if=/dev/block/by-name/boot$(getprop ro.boot.slot_suffix) of=/sdcard/boot.img'"
adb shell "su -c 'dd if=/dev/block/by-name/init_boot$(getprop ro.boot.slot_suffix) of=/sdcard/init_boot.img'"
adb pull /sdcard/boot.img
adb pull /sdcard/init_boot.img
```

把這些檔案留著。能啟動的補丁映象不等於恢復方案。

## 方式一 —— 修補官方映象（推薦）

1. 下載與你**當前版本號完全一致**的官方韌體，解出 `init_boot.img`（Android 13+）或
   `boot.img`（Android 12）。
2. 拷到手機上。
3. 開啟 XenonSU → **安裝** → **選擇檔案並修補**。
4. 選擇該映象並讓它修補。
5. 取出修補後的檔案並刷入：

```bash
fastboot flash init_boot patched_init_boot.img
fastboot reboot
```

管理器按核心 KMI 決定補哪個分割槽：`android12-*` 補 `boot`，更新的補 `init_boot`。

## 方式二 —— 直接安裝

如果手機已經被其他 KernelSU 構建 root 過，**直接安裝**會修補當前活動的分割槽並重啟。這更快，
也是安裝頁在可用時推薦的方式。

## 刷入之後

開啟管理器。主頁卡片應顯示 **工作中** 而不是 **未安裝**。如果仍顯示未安裝，說明補丁映象沒生效——
確認你刷的是當前真正啟動的槽位：

```bash
adb shell getprop ro.boot.slot_suffix
```

## 解除安裝

用上面備份的檔案，走 **安裝 → 解除安裝 → 恢復官方映象**，或在 fastboot 裡刷回官方
`init_boot`/`boot`。
