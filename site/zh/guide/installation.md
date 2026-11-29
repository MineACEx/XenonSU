# 安装

安装 XenonSU 有两种方式，区别只在于你补哪个分区。

## 动手之前

先备份当前的 boot 镜像。A/B 分区设备上：

```bash
adb shell "su -c 'dd if=/dev/block/by-name/boot$(getprop ro.boot.slot_suffix) of=/sdcard/boot.img'"
adb shell "su -c 'dd if=/dev/block/by-name/init_boot$(getprop ro.boot.slot_suffix) of=/sdcard/init_boot.img'"
adb pull /sdcard/boot.img
adb pull /sdcard/init_boot.img
```

把这些文件留着。能启动的补丁镜像不等于恢复方案。

## 方式一 —— 修补官方镜像（推荐）

1. 下载与你**当前版本号完全一致**的官方固件，解出 `init_boot.img`（Android 13+）或
   `boot.img`（Android 12）。
2. 拷到手机上。
3. 打开 XenonSU → **安装** → **选择文件并修补**。
4. 选择该镜像并让它修补。
5. 取出修补后的文件并刷入：

```bash
fastboot flash init_boot patched_init_boot.img
fastboot reboot
```

管理器按内核 KMI 决定补哪个分区：`android12-*` 补 `boot`，更新的补 `init_boot`。

## 方式二 —— 直接安装

如果手机已经被其他 KernelSU 构建 root 过，**直接安装**会修补当前活动的分区并重启。这更快，
也是安装页在可用时推荐的方式。

## 刷入之后

打开管理器。主页卡片应显示 **工作中** 而不是 **未安装**。如果仍显示未安装，说明补丁镜像没生效——
确认你刷的是当前真正启动的槽位：

```bash
adb shell getprop ro.boot.slot_suffix
```

## 卸载

用上面备份的文件，走 **安装 → 卸载 → 恢复官方镜像**，或在 fastboot 里刷回官方
`init_boot`/`boot`。
