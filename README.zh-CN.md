# XenonSU

<p align="center">
  <b>基于 ColorOS 17 组件库重写的 KernelSU 管理器。</b>
</p>

<p align="center">
  <a href="README.md">English</a> ·
  <a href="README.zh-CN.md">简体中文</a> ·
  <a href="README.zh-TW.md">繁體中文</a>
</p>

---

## 这是什么

XenonSU 是一个驱动 KernelSU 类 root 的管理器，所有界面都用
[COUI](https://github.com/suqi8/coui) 绘制——那是 ColorOS 17 设计语言的 Compose Multiplatform
移植——不再使用原版那套 Material / Miuix 组件。

`Xenon` 是希腊语里「彩色」的意思，也是这个项目的核心：管理器该像是属于一台 ColorOS 设备，
而不是一个碰巧能跑在上面的通用 Android 应用。

> **状态：占位仓库。** 项目正在开发中，这个仓库目前只有协议和几个 README。
> 源码、Release 与构建说明会随第一个公开版本一起落地。

## 规划范围

| 部分 | 说明 |
| :--- | :--- |
| 内核接入 | 与上游 KernelSU 一致，不改动——同一套 `supercall` ABI，同一份 `ksud` 契约。 |
| 管理器界面 | 全部界面迁到 COUI：主页、超级用户、模块、设置、外观、关于。 |
| 外观 | 系统 / 浅色 / 深色 / 莫奈，另加自定义主题色。 |
| 语言 | 首发英文与简体中文，其余语言随贡献补充。 |

## 协议

GPL-3.0，与 [KernelSU](https://github.com/tiann/KernelSU) 同款。见 [LICENSE](LICENSE)。

管理器链接的是 KernelSU 的内核接口，属于 GPL-3.0 项目的衍生作品，因此任何二进制分发都必须
同时提供对应源码。

## 致谢

- [KernelSU](https://github.com/tiann/KernelSU) —— 本管理器驱动的 root 方案。
- [COUI](https://github.com/suqi8/coui) —— 整个界面所基于的 ColorOS 17 组件库。
- [SukiSU Nova](https://github.com/SukiSU-Nova/SukiSU-Nova) —— 布局与功能参考。
