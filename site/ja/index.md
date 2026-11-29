---
layout: home

hero:
  name: XenonSU
  text: root を、ColorOS の色で
  tagline: ColorOS 17 のコンポーネントライブラリで描かれた KernelSU ベースの root ソリューション。同じカーネル、同じモジュール形式、あなたの端末に馴染む UI。
  image:
    src: /logo.svg
    alt: XenonSU
  actions:
    - theme: brand
      text: はじめる
      link: /ja/guide/what-is-xenonsu
    - theme: alt
      text: ダウンロード
      link: /ja/download
    - theme: alt
      text: GitHub
      link: https://github.com/MineACEx/XenonSU
---

<div class="feature-grid">

<div class="card feature-card">
<img class="feature-icon" src="/icons/kernel.svg" alt="" />
<h3>カーネルレベルであって、外殻ではない</h3>
<p>XenonSU は KernelSU とまったく同じ supercall ABI とモジュール形式を使います。モジュール、アプリプロファイル、su 互換、許可リストの挙動は上流と同一で、違いは見た目だけです。</p>
</div>

<div class="card feature-card">
<img class="feature-icon" src="/icons/theme.svg" alt="" />
<h3>全体が ColorOS 17</h3>
<p>すべての画面は COUI で構築されています。これは ColorOS 17 のデザイン言語を Compose Multiplatform へ移植したものです。カードは G2 連続曲率の角丸、バーは下を流れる内容をぼかし、コントロールはシステム自身のバネで押下に応えます。</p>
</div>

<div class="card feature-card">
<img class="feature-icon" src="/icons/theme2.svg" alt="" />
<h3>ライト・ダーク・Monet</h3>
<p>システム追従、ライト、ダーク、AMOLED の純黒、そして壁紙から色を取る Monet ダイナミックカラー。自分のアクセント色を使いたいときはキーカラーも指定できます。</p>
</div>

<div class="card feature-card">
<img class="feature-icon" src="/icons/module.svg" alt="" />
<h3>Android 12〜17 を LKM で</h3>
<p>同梱の ksud は 8 つの KMI 向けにビルド済みカーネルモジュールを内蔵しています（<code>android12-5.10</code> から <code>android17-6.18</code> まで）。OTA で落ちてきたカーネルイメージをシステムパーティションに触れずに書き換えられます。</p>
</div>

<div class="card feature-card">
<img class="feature-icon" src="/icons/lang.svg" alt="" />
<h3>ひとつではない言語</h3>
<p>英語、簡体中国語、繁体中国語、日本語、ロシア語を完全収録。どのページにも言語切替があります。文言は言語ごとのファイルに分かれているので、言語の追加は翻訳作業であってコード変更ではありません。</p>
</div>

<div class="card feature-card">
<img class="feature-icon" src="/icons/license.svg" alt="" />
<h3>GPL-3.0、上流と同じ</h3>
<p>XenonSU は KernelSU とまったく同じ GPL-3.0 です。ソースは公開され、ビルドは再現可能で、バイナリ配布には対応するソースが必ず付きます。</p>
</div>

</div>

## なぜもう一つのマネージャーなのか

KernelSU のマネージャーはよくできていますが、汎用の Android アプリに見えます。ColorOS の端末ではそれが浮きます。システムは丸く、すりガラスで、柔らかく光る面を描いているのに、その隣でマネージャーは Material のカードを描いているのです。

XenonSU はカーネル側に手を入れず、マネージャーだけを [COUI](https://github.com/suqi8/coui) の上に作り直しました。COUI は ColorOS 17 の色・寸法・モーションカーブ・押下フィードバックを Compose Multiplatform に移植したコンポーネントライブラリです。結果として、マネージャーは貼り付けたようには見えません。

## 変わらないもの

root の仕組みは何も変わりません。

- カーネルインターフェースは上流 KernelSU の `supercall` ABI です。
- `ksud` は従来の契約を保ち、モジュールはこれまで通り `/data/adb/modules` にインストールされます。
- アプリプロファイル、許可リスト、`su` 互換、SELinux の扱いは未変更です。
- KernelSU 向けに書かれたモジュールは無改変で動きます。

KernelSU で動くモジュールはここでも動きます。違うのは、あなたが見る表面だけです。
