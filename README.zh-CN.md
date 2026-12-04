<div align="center">

<img src="site/public/logo.svg" width="110" alt="XenonSU" />

# XenonSU

**基于 KernelSU 深度扩展，原生 ColorOS 17 (COUI) 管理器与 LKM 级内核隐身方案。**

[![Release](https://img.shields.io/github/v/release/MineACEx/XenonSU?style=flat-square&color=4FC3F7)](https://github.com/MineACEx/XenonSU/releases)
[![License](https://img.shields.io/badge/license-GPL--3.0-blue?style=flat-square)](LICENSE)
[![Platform](https://img.shields.io/badge/Android-13%2B-3DDC84?style=flat-square&logo=android&logoColor=white)](#环境要求)
[![Kernel](https://img.shields.io/badge/KMI-5.10%20%E2%80%93%206.18-8E8E93?style=flat-square)](#环境要求)
[![UAPI](https://img.shields.io/badge/UAPI-1%20%C2%B7%20v1.2.0-007AFF?style=flat-square)](#环境要求)

[English](README.md) · **简体中文** · [繁體中文](README.zh-TW.md) · [日本語](README.ja.md) · [Русский](README.ru.md)

[使用文档](https://xenonsu.cn/docs) · [下载发行版](https://xenonsu.cn/download)

</div>

---

## 项目简介

**XenonSU** 将深度扩展的 KernelSU LKM 内核模块与基于 [COUI](https://github.com/suqi8/coui)（ColorOS 17 设计语言的 Compose Multiplatform 实现）彻底重构的 Android 管理器融为一体。

面向现代 GKI 设备（`android12-5.10` 至 `android17-6.18`），XenonSU 将内核模块、`ksud` 守护进程与管理器统一对齐至同一版本与接口契约（**`v1.2.0` / `10200` · `UAPI-1`**），并在单个 Release APK 内完整内置 8 个 `arm64-v8a` 预编译 LKM 内核模块，开箱即用。

## 核心特性

<table>
<tr><td width="50%" valign="top">

### Xenon Stealth v2 内核隐身
完全基于公开稳定 Syscall Hook 与 RCU 无锁实现——零私有结构体偏移，原生兼容 Linux 5.10–6.18（LKM / Late-Load / GKI）：
- **路径与管理器包名隐身**：按目标应用 UID 拦截 Root 痕迹、自定义隐藏前缀与管理器包名路径探测（返回 `-ENOENT`）。
- **按应用 `/dev/__properties__` 属性分身**：仅对勾选应用提供洗白后的只读系统属性副本（`verifiedbootstate`、`flash.locked`、`adbd` 等），**不影响本机 USB 调试 / ADB**。
- **分区材质伪装与 Socket 拦截**：将 `statfs` 返回的 OverlayFS/TmpFS 伪装为原厂 `EROFS`，拦截 `@magisk`、`@ksu`、`@zygisk`、`@frida` 等抽象 Socket 探测。
- **`uname -r` 独立伪装与探针雷达**：按应用伪装内核版本字符串，内置 64 条零分配实时拦截雷达日志。

</td><td width="50%" valign="top">

### Bento 自由主页与自定义卡片工坊
高度可定制的模块化看板：
- **Bento 自由网格**：支持拖拽排序与 `1×1`、`2×1`、`1×2`、`2×2` 四种尺寸实时缩放，配备阻尼弹簧物理动效与 G2 连续曲率圆角。
- **自定义卡片工坊**：提供 4 个持久化自定义卡片槽位，支持实时所见即所得预览、4 套视觉样式、4 种内部布局、12 款图标，支持点击执行 Root Shell 命令（实时回显输出）或直达内置功能页。
- **英雄卡自定义背景**：支持自选英雄卡背景图，自适应全部卡片尺寸并支持实时遮罩暗度调节。

</td></tr>
<tr><td width="50%" valign="top">

### ColorOS 17 (COUI) 视觉体验
贯穿全站的原生级质感与细节：
- **G2 超椭圆与弹簧交互**：平滑圆角、无裁切按压阴影反馈、统一的 `24dp` 弹窗规范。
- **实时玻璃态与壁纸引擎**：支持浅色、深色、AMOLED 纯黑与莫奈取色，底部悬浮 TAB 栏的透明度与模糊半径调节与全局下拉菜单实时联动。
- **五种内置语言**：完整支持简体中文、繁體中文、English、日本語、Русский。

</td><td width="50%" valign="top">

### AI 实验室
流式推理驱动的模块分析与安全审计：
- **模块冲突检测**：自动扫描已安装模块，识别潜在挂载/Hook 冲突与卡米风险。
- **模块解读**：用通俗语言拆解模块脚本与系统改动。
- **刷机包只读安全审计**：刷入前静态分析 ZIP 模块包安全性，支持可折叠思考过程与盲文点阵思考动画。

</td></tr>
</table>

## 界面预览

<div align="center">
  <video src="https://github.com/MineACEx/XenonSU/raw/main/docs/media/XenonSU_Promo_1080p30.mp4" controls width="100%"></video>
  <p><sub><a href="docs/media/XenonSU_Promo_1080p30.mp4">观看 / 下载 1080p 宣传视频</a></sub></p>
</div>

<p align="center">
  <img src="docs/screenshots/01-home-v120.jpg" width="30%" alt="主页" />
  &nbsp;
  <img src="docs/screenshots/02-home-edit.jpg" width="30%" alt="主页编辑模式" />
  &nbsp;
  <img src="docs/screenshots/03-custom-card.jpg" width="30%" alt="自定义卡片工坊" />
</p>
<p align="center">
  <img src="docs/screenshots/04-stealth.jpg" width="30%" alt="内核隐身" />
  &nbsp;
  <img src="docs/screenshots/05-ai-lab.jpg" width="30%" alt="AI 实验室" />
</p>

## 环境要求

| 项目 | 要求 |
| :--- | :--- |
| **Android 版本** | 管理器需 Android 13+，内核模块支持 Android 12+ |
| **CPU 架构** | `arm64-v8a`（`aarch64`） |
| **内核版本（GKI）** | `android12-5.10` 至 `android17-6.18` |
| **版本契约** | 管理器、`ksud`、`kernelsu.ko` 三端对齐（`v1.2.0-10200` · `UAPI-1`） |
| **Bootloader** | 需已解锁 Bootloader 以刷入修补后的 `init_boot` / `boot` 镜像 |

## 安装步骤

1. 前往 [GitHub Releases](https://github.com/MineACEx/XenonSU/releases) 下载最新 Release APK。
2. 刷入前务必备份设备原厂 `init_boot` 与 `boot` 分区镜像。
3. 打开 **XenonSU** → **安装** → **选择并修补文件**，选取原厂镜像完成修补。
4. 使用 `fastboot` 刷入修补后的镜像并重启设备。

关于 LKM 故障排查、热加载与救砖说明，请参阅 [安装文档](https://xenonsu.cn/docs/guide/installation)。

## 使用教程

1. **Xenon Stealth v2 内核隐身**：进入 **设置 → 内核隐身**，打开总开关，在「受保护应用名单」中搜索并勾选目标应用，按需开启路径/包名隐身、`/dev/__properties__` 属性分身（不影响本机 ADB）、分区材质伪装、Socket 拦截与 `uname -r` 伪装；点击右上角刷新按钮可在底部「探针雷达」实时查看拦截日志。
2. **主页 Bento 看板与自定义卡片**：点击主页右上角编辑图标进入编辑模式，可自由拖拽排序或缩放卡片尺寸（`1×1 / 2×1 / 1×2 / 2×2`）；点击 `+` 进入「自定义卡片工坊」，自由定制样式、布局、图标及点击动作（执行 Root Shell 命令或直达内置页面）。
3. **主题与英雄卡背景自定义**：进入 **设置 → 外观**，开启英雄卡背景自定义即可选图并实时调节遮罩暗度；拖动底部 TAB 栏透明度与模糊度滑块，全局下拉菜单（如主页重启菜单）会同步联动生效。
4. **AI 实验室**：进入 **AI 实验室**，可一键进行模块冲突检测、模块解读，或在刷入前对 ZIP 模块包进行只读静态安全审计。

## 从源码构建

```bash
# 1. 将 8 份预编译的 aarch64 *_kernelsu.ko 放入 userspace/ksud/bin/aarch64/
# 2. 使用 XenonSU 包名编译 ksud 并嵌入管理器
KSU_PACKAGE_NAME=com.spectrum.xenon \
  cargo ndk -t arm64-v8a --platform 28 build --release --manifest-path userspace/ksud/Cargo.toml
cp target/aarch64-linux-android/release/ksud manager/app/src/main/jniLibs/arm64-v8a/libksud.so

# 3. 编译 Release APK
cd manager
./gradlew :app:assembleRelease
```

构建产物位于 `manager/app/build/outputs/apk/release/`。

**构建注意事项**（详见 [构建指南](https://xenonsu.cn/docs/guide/build)）：
- **预置 `.ko` 模块**：`userspace/ksud/bin/.gitignore` 默认忽略 `**/*.ko`。务必在编译 `ksud` **之前**放入 8 份 `aarch64` `.ko` 文件，更新 `.ko` 后需重新触发 Rust 编译以确保 `rust-embed` 打包最新模块；可通过 `ksud kernel supported-kmi` 校验。
- **管理器签名一致性**：APK 的 V2 签名证书（`KSU_EXPECTED_SIZE` 与 `KSU_EXPECTED_HASH`）必须与 `kernelsu.ko` 内置值一致（见 `kernel/Kbuild` 与 `.github/workflows/build-lkm.yml`），否则重启后内核将拒绝识别管理器。
- **保留内置载荷**：请保留 `packaging { jniLibs { keepDebugSymbols += "**/libksud.so" } }`，防止 Gradle 剥离 `libksud.so` 中嵌入的内核模块数据。

## 仓库结构

```text
kernel/      XenonSU 内核模块（KernelSU 核心 + Xenon Stealth v2）
uapi/        内核与用户态共享 UAPI 头文件（KERNEL_SU_UAPI_VERSION = 1）
userspace/   ksud 守护进程（Rust），内置 5.10–6.18 全矩阵 LKM 模块
manager/     Android 管理器应用（Kotlin + Jetpack Compose + COUI）
site/        官方文档站点（VitePress，五语支持）
```

## 参与贡献

欢迎提交多语言翻译、内核/模块兼容性反馈与文档改进。文档位于 `site/` 目录（VitePress）。

修改 `kernel/`、`uapi/` 或 `userspace/ksud` 前，请先阅读 [AGENTS.md](AGENTS.md) 以确保跨层 UAPI 与版本契约保持一致。

## 开源协议

本项目遵循 **GPL-3.0** 协议，与 [KernelSU](https://github.com/tiann/KernelSU) 保持一致，详见 [LICENSE](LICENSE)。

## 上游与致谢

- **[KernelSU](https://github.com/tiann/KernelSU)** — 官方上游项目，提供核心内核级 Root 架构、LKM 加载机制、`supercall` 通信协议与 `ksud` 基础框架。
- **[KernelSU-Next](https://github.com/KernelSU-Next/KernelSU-Next)** — 上游衍生分支，提供 GKI 兼容性与生态特性演进参考。
- **[SukiSU Nova](https://github.com/SukiSU-Nova/SukiSU-Nova)** — 社区分支（原 SukiSU-Ultra 继任项目），提供管理器界面布局、交互细节与功能设计参考。
- **[COUI](https://github.com/suqi8/coui)** — ColorOS 17 Compose Multiplatform 组件库，为 XenonSU 提供原生视觉体系、G2 连续曲率圆角、实时模糊着色器与弹簧动效。
- **[COUI-Kit](https://github.com/ItosEO/COUI-Kit)** — 提供悬浮液态玻璃材质、折射、边缘高光与物理触控动效，驱动底部悬浮导航栏。
