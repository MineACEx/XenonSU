---
layout: home

hero:
  name: XenonSU
  text: 彩色，也是 root
  tagline: 一個基於 KernelSU 的 root 方案，整個管理器都用 ColorOS 17 元件庫繪製——同一套核心、同一種模組格式，介面屬於你的手機。
  image:
    src: /logo.svg
    alt: XenonSU
  actions:
    - theme: brand
      text: 開始使用
      link: /zh-TW/guide/what-is-xenonsu
    - theme: alt
      text: 下載
      link: /zh-TW/download
    - theme: alt
      text: GitHub
      link: https://github.com/MineACEx/XenonSU
---

<div class="feature-grid">

<div class="card feature-card">
<img class="feature-icon" src="/icons/kernel.svg" alt="" />
<h3>核心級，不是外殼</h3>
<p>XenonSU 使用與 KernelSU 完全相同的 supercall ABI 和模組格式。模組、應用配置、su 相容和授權列表的行為與上游一致——分歧只在視覺，不在行為。</p>
</div>

<div class="card feature-card">
<img class="feature-icon" src="/icons/theme.svg" alt="" />
<h3>整套 ColorOS 17</h3>
<p>每個介面都用 COUI 構建，那是 ColorOS 17 設計語言的 Compose Multiplatform 移植。卡片使用 G2 連續曲率圓角，欄體帶凝光視效——光是跟著滾動走的，不是一塊固定透明的色塊。控制元件用系統自己的彈簧回應按壓。</p>
</div>

<div class="card feature-card">
<img class="feature-icon" src="/icons/theme2.svg" alt="" />
<h3>淺色、深色與莫奈</h3>
<p>支援跟隨系統、淺色、深色與 AMOLED 純黑，以及從桌布取色的莫奈動態取色——想要自己的強調色時，還可以指定主題色。</p>
</div>

<div class="card feature-card">
<img class="feature-icon" src="/icons/module.svg" alt="" />
<h3>LKM 覆蓋 Android 12–17</h3>
<p>內建的 ksud 攜帶八個 KMI 的預編譯核心模組，從 <code>android12-5.10</code> 到 <code>android17-6.18</code>，因此不必改動系統分割槽就能修補 OTA 下來的核心映象。</p>
</div>

<div class="card feature-card">
<img class="feature-icon" src="/icons/lang.svg" alt="" />
<h3>不止一種語言</h3>
<p>英文與簡體中文完整發布，每頁都有語言切換。文案放在按語言劃分的檔案裡，增加一種語言是翻譯工作，不是改程式碼。</p>
</div>

<div class="card feature-card">
<img class="feature-icon" src="/icons/license.svg" alt="" />
<h3>GPL-3.0，與上游一致</h3>
<p>XenonSU 使用 GPL-3.0，與 KernelSU 完全相同。原始碼公開、構建可復現，任何二進位制分發都會附帶對應原始碼。</p>
</div>

</div>

## 為什麼還要一個管理器

KernelSU 的管理器本身很紮實，但它看起來像一個通用 Android 應用。在 ColorOS 裝置上，這種觀感顯得突兀：系統畫的是圓潤、帶霧面、柔光的面，旁邊卻是 Material 卡片。

XenonSU 不改核心側，只把管理器重建在 [COUI](https://github.com/suqi8/coui) 之上——那套元件庫把 ColorOS 17 的顏色、尺寸、動效曲線和按壓反饋搬進了 Compose Multiplatform。結果是管理器不再像貼上去的。

## 什麼沒變

root 的工作方式沒有任何改變：

- 核心介面是上游 KernelSU 的 `supercall` ABI；
- `ksud` 保持原有契約，模組照舊安裝到 `/data/adb/modules`；
- 應用配置、授權列表、`su` 相容與 SELinux 處理都未改動；
- 為 KernelSU 寫的模組無需修改即可執行。

在 KernelSU 上能用的模組，這裡也能用。不同的只是你看到的介面。
