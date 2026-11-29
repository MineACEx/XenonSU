# LKM 模式

LKM（可加载内核模块）是 XenonSU **不替换内核**就能 root 设备的方式。修补过的 `init_boot` 正常启动，
`ksud` 在 late-load 阶段加载 `kernelsu.ko`。

## 模块是怎么被选中的

`ksud` 读取运行中内核的 KMI，挑出匹配的预编译模块：

```
android12-5.10   android13-5.10   android13-5.15   android14-5.15
android14-6.1    android15-6.6    android16-6.12   android17-6.18
```

这八个 `.ko` 在构建时被嵌进 `ksud` 二进制里。

## 报告「Failed to load ..._kernelsu.ko」

如果安装页停在这里：

```
Patch Error: Failed to load android15-6.6_kernelsu.ko
Caused by: asset not found: android15-6.6_kernelsu.ko
```

说明 APK 里的 `ksud` 没有嵌入模块。这发生在源码树 clone 下来却没有预编译 `.ko` 的时候
（`userspace/ksud/bin/.gitignore` 排除了 `**/*.ko`）。

官方构建的 APK 一定携带全部八个。如果你自己编译，务必在 `cargo build` **之前**把模块放进
`userspace/ksud/bin/aarch64/`，并且**从 clean 重新构建**——`rust-embed` 开了压缩，
增量构建不会拾取新增文件。

## 还有一个容易漏的资产：ksuinit

`.ko` 齐了也可能继续报错：

```
Patch Error: Failed to load ksuinit
Caused by: asset not found: ksuinit
```

`ksuinit` 是解包后引导内核模块的那段程序，同样被 `**/ksuinit` 排除在 git 之外，需要从上游
release 取 `ksuinit-aarch64` 放到同一目录。少了它，修补会在解包阶段失败。

## 为什么用模块而不是打内核补丁

LKM 让 `vendor_boot`、`dtbo` 以及启动链的其余部分保持原样，OTA 更不容易把设备留在半补状态。
代价是 LKM 需要与你 KMI 匹配的预编译模块；打内核补丁则不需要。
