<div align="center">

<img src="site/public/logo.svg" width="110" alt="XenonSU" />

# XenonSU

**基于 ColorOS 17 组件库重写的 KernelSU 管理器。**

[![Release](https://img.shields.io/github/v/release/MineACEx/XenonSU?style=flat-square&color=4FC3F7)](https://github.com/MineACEx/XenonSU/releases)
[![License](https://img.shields.io/badge/license-GPL--3.0-blue?style=flat-square)](LICENSE)
[![Platform](https://img.shields.io/badge/platform-Android%2013%2B-3DDC84?style=flat-square&logo=android&logoColor=white)](#环境要求)
[![Kernel](https://img.shields.io/badge/KMI-5.10%20%E2%80%93%206.18-8E8E93?style=flat-square)](#环境要求)

[English](README.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md)

[文档](https://mineacex.github.io/XenonSU/zh/) · [下载](https://github.com/MineACEx/XenonSU/releases) · [社区](https://mineacex.github.io/XenonSU/zh/community)

</div>

---

## 这是什么

XenonSU 是一个驱动 KernelSU 类 root 的管理器，所有界面都用
[COUI](https://github.com/suqi8/coui) 绘制——那是 ColorOS 17 设计语言的 Compose Multiplatform
移植——不再使用原版那套 Material 组件。

`Xenon` 是希腊语里「彩色」的意思，也是这个项目的核心：管理器该像是属于一台 ColorOS 设备，
而不是一个碰巧能跑在上面的通用 Android 应用。

内核侧一行没动。同一套 `supercall` ABI，同一份 `ksud` 契约，同一种模块格式。变的只是你看到的界面。

<table>
<tr><td width="50%">

**内核级，不是外壳**

root 由内核模块授予，不靠改系统分区。磁盘上不留修改痕迹。

**整套 ColorOS 17**

卡片用 G2 连续曲率圆角，顶栏对滑过其下的内容做模糊，控件用系统自己的弹簧回应按压。

</td><td width="50%">

**浅色、深色与莫奈**

支持系统、浅色、深色、AMOLED 纯黑，以及从壁纸取色的莫奈动态取色——还能指定主题色，
或让强调色跟随桌面图标。

**五种语言**

英文、简体中文、繁体中文、日文、俄文完整发布，每页都有语言切换。

</td></tr>
</table>

## 界面

<p align="center">
  <img src="docs/screenshots/01-home.jpg" width="31%" alt="主页" />
  &nbsp;
  <img src="docs/screenshots/02-settings.jpg" width="31%" alt="设置" />
  &nbsp;
  <img src="docs/screenshots/03-appearance.jpg" width="31%" alt="主题设置" />
</p>

<p align="center"><sub>主页 · 设置 · 主题设置 —— 取自红米 K90，HyperOS</sub></p>

## 环境要求

| | |
| :--- | :--- |
| Android | 管理器需 13+，内核侧需 12+ |
| 架构 | arm64-v8a |
| 内核 | GKI `android12-5.10` 至 `android17-6.18` |
| Bootloader | 刷入补丁镜像前必须解锁 |

## 安装

1. 从 [Releases](https://github.com/MineACEx/XenonSU/releases) 下载管理器 APK。
2. 备份当前的 `boot` 与 `init_boot`。
3. 打开应用 → **安装** → **选择文件并修补**，选中你的原厂镜像。
4. 刷入修补后的文件并重启。

完整步骤——包括 LKM 的几种失败情形，以及主页显示「未安装」时该怎么办——见
[文档](https://mineacex.github.io/XenonSU/zh/guide/installation)。

## 从源码构建

```bash
# Gradle 打包前，管理器必须先拿到 libksud.so。
cargo ndk -t arm64-v8a --platform 26 build --release --manifest-path userspace/ksud/Cargo.toml
cp target/aarch64-linux-android/release/ksud manager/app/src/main/jniLibs/arm64-v8a/libksud.so

cd manager
./gradlew :app:assembleRelease
```

APK 输出在 `manager/app/build/outputs/apk/release/`。

开工前有两个坑值得先知道，[构建文档](https://mineacex.github.io/XenonSU/zh/guide/build) 里都有：

- `userspace/ksud/bin/.gitignore` 排除了 `**/*.ko`，所以刚 clone 下来时八个预编译内核模块一个
  都没有。要在 Rust 构建 **之前** 放进去，并且从干净状态重建——`rust-embed` 用了压缩，增量构建
  不会捡到新文件。
- Gradle 的 `stripReleaseDebugSymbols` 会把嵌入的模块当成调试数据删掉约 1.4 MB。用
  `packaging { jniLibs { keepDebugSymbols += "**/libksud.so" } }` 保住它们。

发布前验证：`ksud kernel supported-kmi` 应该列出八个 KMI。

## 仓库结构

```
kernel/      内核模块——与上游 KernelSU 相同的 supercall ABI
userspace/   ksud 守护进程，八个预编译 .ko 就嵌在它里面
manager/     Android 应用：Kotlin + Compose，界面全部由 COUI 绘制
uapi/        内核与用户态的契约头文件
site/        文档站（VitePress，五种语言）
```

## 参与贡献

翻译、模块兼容性反馈和文档修正都欢迎。文档在 `site/` 里；增加一种语言只需要放一个镜像根目录
布局的文件夹，再往 `site/.vitepress/config.mjs` 加一条配置——不用改代码。

动内核或 Rust 用户态之前请先读 [AGENTS.md](AGENTS.md)，它记录了必须在 `kernel/`、
`userspace/ksud` 与 `manager/` 之间保持一致的那些契约。

## 协议

GPL-3.0，与 [KernelSU](https://github.com/tiann/KernelSU) 同款。见 [LICENSE](LICENSE)。

管理器链接的是 KernelSU 的内核接口，属于 GPL-3.0 项目的衍生作品，因此任何二进制分发都必须
同时提供对应源码。

## 致谢

- [KernelSU](https://github.com/tiann/KernelSU) —— 本管理器驱动的 root 方案。
- [COUI](https://github.com/suqi8/coui) —— 整个界面所基于的 ColorOS 17 组件库。
- [SukiSU Nova](https://github.com/SukiSU-Nova/SukiSU-Nova) —— 布局与功能参考。
