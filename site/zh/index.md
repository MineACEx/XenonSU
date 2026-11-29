---
layout: home

hero:
  name: XenonSU
  text: 彩色，也是 root
  tagline: 一个基于 KernelSU 的 root 方案，整个管理器都用 ColorOS 17 组件库绘制——同一套内核、同一种模块格式，界面属于你的手机。
  image:
    src: /logo.svg
    alt: XenonSU
  actions:
    - theme: brand
      text: 开始使用
      link: /zh/guide/what-is-xenonsu
    - theme: alt
      text: 下载
      link: /zh/download
    - theme: alt
      text: GitHub
      link: https://github.com/MineACEx/XenonSU
---

<div class="feature-grid">

<div class="card feature-card">
<img class="feature-icon" src="/icons/kernel.svg" alt="" />
<h3>内核级，不是外壳</h3>
<p>XenonSU 使用与 KernelSU 完全相同的 supercall ABI 和模块格式。模块、应用配置、su 兼容和授权列表的行为与上游一致——分歧只在视觉，不在行为。</p>
</div>

<div class="card feature-card">
<img class="feature-icon" src="/icons/theme.svg" alt="" />
<h3>整套 ColorOS 17</h3>
<p>每个界面都用 COUI 构建，那是 ColorOS 17 设计语言的 Compose Multiplatform 移植。卡片使用 G2 连续曲率圆角，顶栏对滑过其下的内容做模糊，控件用系统自己的弹簧回应按压。</p>
</div>

<div class="card feature-card">
<img class="feature-icon" src="/icons/theme2.svg" alt="" />
<h3>浅色、深色与莫奈</h3>
<p>支持跟随系统、浅色、深色与 AMOLED 纯黑，以及从壁纸取色的莫奈动态取色——想要自己的强调色时，还可以指定主题色。</p>
</div>

<div class="card feature-card">
<img class="feature-icon" src="/icons/module.svg" alt="" />
<h3>LKM 覆盖 Android 12–17</h3>
<p>内置的 ksud 携带八个 KMI 的预编译内核模块，从 <code>android12-5.10</code> 到 <code>android17-6.18</code>，因此不必改动系统分区就能修补 OTA 下来的内核镜像。</p>
</div>

<div class="card feature-card">
<img class="feature-icon" src="/icons/lang.svg" alt="" />
<h3>不止一种语言</h3>
<p>英文与简体中文完整发布，每页都有语言切换。文案放在按语言划分的文件里，增加一种语言是翻译工作，不是改代码。</p>
</div>

<div class="card feature-card">
<img class="feature-icon" src="/icons/license.svg" alt="" />
<h3>GPL-3.0，与上游一致</h3>
<p>XenonSU 使用 GPL-3.0，与 KernelSU 完全相同。源码公开、构建可复现，任何二进制分发都会附带对应源码。</p>
</div>

</div>

## 为什么还要一个管理器

KernelSU 的管理器本身很扎实，但它看起来像一个通用 Android 应用。在 ColorOS 设备上，这种观感显得突兀：系统画的是圆润、带雾面、柔光的面，旁边却是 Material 卡片。

XenonSU 不改内核侧，只把管理器重建在 [COUI](https://github.com/suqi8/coui) 之上——那套组件库把 ColorOS 17 的颜色、尺寸、动效曲线和按压反馈搬进了 Compose Multiplatform。结果是管理器不再像贴上去的。

## 什么没变

root 的工作方式没有任何改变：

- 内核接口是上游 KernelSU 的 `supercall` ABI；
- `ksud` 保持原有契约，模块照旧安装到 `/data/adb/modules`；
- 应用配置、授权列表、`su` 兼容与 SELinux 处理都未改动；
- 为 KernelSU 写的模块无需修改即可运行。

在 KernelSU 上能用的模块，这里也能用。不同的只是你看到的界面。
