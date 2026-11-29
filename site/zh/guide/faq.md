# 常见问题

## 这不就是换了个皮的 KernelSU 吗？

功能上是，而且这是刻意的。内核接口、`ksud` 契约、模块格式、应用配置语义都是上游 KernelSU
的。重建的是管理器应用，它跑在 COUI 上。想要上游的界面就用上游 KernelSU；想要这套界面但
root 行为完全一致，就用 XenonSU。

## 为什么没有「是否允许 root」的弹窗？

因为决定权在内核，不在用户态守护进程。Magisk 的请求会到一个能画弹窗的进程；KernelSU 的 `su`
调用直接在内核里查白名单，链路上根本没有能弹出对话框的位置。你在管理器里把应用加进名单，它
从那一刻起就有 root。详见 [超级用户](/zh/guide/superuser)。

## 能给 KernelSU 写的模块用吗？

能。模块就是一个带 `module.prop` 和脚本的 ZIP，这一点没有变。需要改 `/system` 的模块
仍然需要元模块，规则与上游一致。

## OTA 会把它弄没吗？

系统更新会替换 `init_boot`，所以在重新修补之前 root 会丢失。XenonSU 支持 OTA 后装到另一个
槽位——**安装到未使用槽位（OTA 后）** 就是干这个的。

## 主页卡片为什么显示「未安装」？

内核没有报告一个与它匹配的管理器。要么你刷的补丁镜像不是实际启动的那个，要么内核与管理器的
UAPI 版本不一致。查一下：

```bash
adb shell getprop ro.boot.slot_suffix
```

如果槽位是 `_b` 而你刷的是 `init_boot_a`，就是这个原因。

## 能和 SukiSU 的内核一起用吗？

只有内核报告了兼容的管理器才行。SukiSU 在 `/data/adb/ksu/.dynamic_managers` 里维护一份动态
管理器白名单；没有这份名单的内核永远不会置上管理器标志，于是管理器会正确地显示未安装。

## 刷完开不了机怎么办？

进 fastboot，刷回你最开始备份的 `init_boot`（或 `boot`）：

```bash
fastboot flash init_boot init_boot.img
fastboot reboot
```

这就是为什么 [安装](/zh/guide/installation) 第一步是备份。救砖细节见
[救砖](/zh/guide/faq)。

## 有遥测吗？

没有。唯一的网络请求是更新检查（打到本项目的 GitHub Releases），以及模块自己发起的东西。
管理器不上报任何使用数据。
