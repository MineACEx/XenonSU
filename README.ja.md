<div align="center">

<img src="site/public/logo.svg" width="110" alt="XenonSU" />

# XenonSU

**ColorOS 17 (COUI) ネイティブマネージャーと LKM ネイティブ・カーネルステルスを備えた KernelSU ベースの Root ソリューション。**

[![Release](https://img.shields.io/github/v/release/MineACEx/XenonSU?style=flat-square&color=4FC3F7)](https://github.com/MineACEx/XenonSU/releases)
[![License](https://img.shields.io/badge/license-GPL--3.0-blue?style=flat-square)](LICENSE)
[![Platform](https://img.shields.io/badge/Android-13%2B-3DDC84?style=flat-square&logo=android&logoColor=white)](#動作要件)
[![Kernel](https://img.shields.io/badge/KMI-5.10%20%E2%80%93%206.18-8E8E93?style=flat-square)](#動作要件)
[![UAPI](https://img.shields.io/badge/UAPI-1%20%C2%B7%20v1.2.0-007AFF?style=flat-square)](#動作要件)

[English](README.md) · [简体中文](README.zh-CN.md) · [繁體中文](README.zh-TW.md) · **日本語** · [Русский](README.ru.md)

[ドキュメント](https://xenonsu.cn/ja/docs) · [ダウンロード](https://xenonsu.cn/ja/download)

</div>

---

## 概要

**XenonSU** は、大幅に拡張された KernelSU LKM カーネルモジュールと、ColorOS 17 デザイン言語の Compose Multiplatform 実装である [COUI](https://github.com/suqi8/coui) で一から再構築された Android マネージャーを統合した Root ソリューションです。

最新の GKI デバイス（`android12-5.10` ～ `android17-6.18`）向けに設計され、カーネルモジュール・`ksud` デーモン・マネージャーの三者を単一の契約（**`v1.2.0` / `10200` · `UAPI-1`**）で統一。8 種類の `arm64-v8a` ビルド済み LKM モジュールを 1 つの Release APK に同梱しています。

## 主な機能

<table>
<tr><td width="50%" valign="top">

### Xenon Stealth v2（カーネルステルス）
公開 Syscall Hook とロックフリー RCU のみで構築——非公開構造体オフセット不使用、Linux 5.10–6.18 完全対応：
- **パス＆マネージャー隠蔽**：対象アプリ UID ごとに Root 痕跡、カスタムパス、マネージャーのパッケージパス探索を `-ENOENT` で遮断。
- **アプリ別 `/dev/__properties__` シャドウ**：選択したアプリのみに浄化済みの読み取り専用システムプロパティを提供（端末の USB デバッグ / ADB には影響なし）。
- **ファイルシステム＆ソケット偽装**：`statfs` の OverlayFS/TmpFS を `EROFS` に偽装し、`@magisk`、`@ksu`、`@zygisk`、`@frida` などの抽象 `AF_UNIX` ソケット探索を遮断。
- **`uname -r` 偽装＆プローブレーダー**：アプリ別のカーネルバージョン偽装と、64 件のゼロアロケーション監視ログを搭載。

</td><td width="50%" valign="top">

### Bento ホーム＆カスタムカードスタジオ
自由度の高いモジュラーダッシュボード：
- **Bento フリーグリッド**：ドラッグ＆ドロップによる並び替えと `1×1` / `2×1` / `1×2` / `2×2` のリサイズに対応（スプリング物理アニメーション＆G2 連続曲率角丸）。
- **カスタムカードスタジオ**：4 つの永続カスタムカードスロットを用意。リアルタイムプレビュー、4 種のスタイル、4 種のレイアウト、12 種のアイコン、Root Shell コマンド実行（出力リアルタイム表示）やページショートカットを設定可能。
- **ヒーローカード背景**：ステータスカードに任意の写真を設定でき、サイズ自動適応と暗度スライダーに対応。

</td></tr>
<tr><td width="50%" valign="top">

### ColorOS 17 (COUI) エクスペリエンス
すべての画面に一貫したネイティブ質感：
- **G2 スクワークル＆スプリングモーション**：滑らかな角丸、見切れないタップシャドウ、統一された `24dp` ダイアログ余白。
- **リアルタイム・ガラス＆壁紙エンジン**：ライト / ダーク / AMOLED ブラック / Monet カラーに対応。フローティング下部バーの透明度・ブラー設定はドロップダウンメニューにも連動。
- **5 言語ネイティブ対応**：日本語・English・简体中文・繁體中文・Русский。

</td><td width="50%" valign="top">

### AI ラボ
ストリーミング推論によるモジュール診断＆監査：
- **モジュール競合分析**：導入済みモジュールのフック重複やブートループリスクを検出。
- **モジュール解説**：モジュールがシステムに行う変更をわかりやすく要約。
- **ZIP 読み取り専用セキュリティ監査**：導入前にフラッシュ用 ZIP を静的検査（折りたたみ可能な思考過程と点字スピナーアニメーション付き）。

</td></tr>
</table>

## スクリーンショット

<div align="center">
  <video src="https://github.com/MineACEx/XenonSU/raw/main/docs/media/XenonSU_Promo_1080p30.mp4" controls width="100%"></video>
  <p><sub><a href="docs/media/XenonSU_Promo_1080p30.mp4">1080p プロモーション動画を視聴 / ダウンロード</a></sub></p>
</div>

<p align="center">
  <img src="docs/screenshots/01-home-v120.jpg" width="30%" alt="ホーム" />
  &nbsp;
  <img src="docs/screenshots/02-home-edit.jpg" width="30%" alt="ホーム編集モード" />
  &nbsp;
  <img src="docs/screenshots/03-custom-card.jpg" width="30%" alt="カスタムカードスタジオ" />
</p>
<p align="center">
  <img src="docs/screenshots/04-stealth.jpg" width="30%" alt="Xenon Stealth" />
  &nbsp;
  <img src="docs/screenshots/05-ai-lab.jpg" width="30%" alt="AI ラボ" />
</p>

## 動作要件

| 項目 | 要件 |
| :--- | :--- |
| **Android** | マネージャーは Android 13+、カーネルモジュールは Android 12+ |
| **アーキテクチャ** | `arm64-v8a`（`aarch64`） |
| **カーネル（GKI）** | `android12-5.10` ～ `android17-6.18` |
| **バージョン契約** | マネージャー・`ksud`・`kernelsu.ko` で統一（`v1.2.0-10200` · `UAPI-1`） |
| **ブートローダー** | パッチ済み `init_boot` / `boot` の書き込みのためアンロック必須 |

## インストール

1. [GitHub Releases](https://github.com/MineACEx/XenonSU/releases) から最新の Release APK をダウンロードします。
2. 事前に純正の `init_boot` および `boot` イメージをバックアップしてください。
3. **XenonSU** → **インストール** → **ファイルを選択してパッチ** から純正イメージを選択します。
4. パッチ済みイメージを `fastboot` で書き込み、再起動します。

詳細は [インストールガイド](https://xenonsu.cn/ja/docs/guide/installation) を参照してください。

## 使い方ガイド

1. **Xenon Stealth v2（カーネルステルス）**：**設定 → カーネルステルス** でマスタースイッチを有効にし、「保護対象アプリ」からアプリを選択します。パス・パッケージ名隠蔽、`/dev/__properties__` シャドウ（ADB への影響なし）、`statfs` 偽装、抽象ソケット遮断、`uname -r` 偽装を必要に応じて有効化し、右上の更新ボタンで「プローブレーダー」のリアルタイムログを確認できます。
2. **Bento ホーム＆カスタムカード**：ホーム右上の編集アイコンからドラッグ並び替えや `1×1 / 2×1 / 1×2 / 2×2` のリサイズが可能。`+` ボタンから「カスタムカードスタジオ」を開き、Root Shell 実行やページショートカット用のカードを作成できます。
3. **テーマ＆ヒーローカード背景**：**設定 → 外観** でヒーローカードの背景写真と暗度を設定可能。下部バーの透明度・ブラー設定は、再起動メニューなどのドロップダウンにもリアルタイムで連動します。
4. **AI ラボ**：**AI ラボ** からモジュール競合分析、モジュール解説、ZIP の読み取り専用セキュリティ監査を実行できます。

## ソースからのビルド

```bash
# 1. 8 つのビルド済み aarch64 *_kernelsu.ko を userspace/ksud/bin/aarch64/ に配置
# 2. XenonSU パッケージ名で ksud をビルドしてマネージャーに組み込む
KSU_PACKAGE_NAME=com.spectrum.xenon \
  cargo ndk -t arm64-v8a --platform 28 build --release --manifest-path userspace/ksud/Cargo.toml
cp target/aarch64-linux-android/release/ksud manager/app/src/main/jniLibs/arm64-v8a/libksud.so

# 3. Release APK をビルド
cd manager
./gradlew :app:assembleRelease
```

APK は `manager/app/build/outputs/apk/release/` に出力されます。

**ビルド時の注意点**（詳細は [ビルドガイド](https://xenonsu.cn/ja/docs/guide/build)）：
- **`.ko` の同梱**：`userspace/ksud/bin/.gitignore` は `**/*.ko` を除外します。`ksud` のビルド**前**に 8 つの `.ko` を配置してください。確認は `ksud kernel supported-kmi` で行えます。
- **署名の一致**：APK の V2 署名証明書（`KSU_EXPECTED_SIZE` / `KSU_EXPECTED_HASH`）は `kernelsu.ko` に埋め込まれた値（`kernel/Kbuild` および `.github/workflows/build-lkm.yml`）と一致させる必要があります。
- **シンボル削除の防止**：`packaging { jniLibs { keepDebugSymbols += "**/libksud.so" } }` を維持してください。

## リポジトリ構成

```text
kernel/      XenonSU カーネルモジュール（KernelSU コア + Xenon Stealth v2）
uapi/        カーネル／ユーザー空間共有 UAPI ヘッダー（KERNEL_SU_UAPI_VERSION = 1）
userspace/   ksud デーモン（Rust、5.10–6.18 LKM モジュール同梱）
manager/     Android マネージャーアプリ（Kotlin + Jetpack Compose + COUI）
site/        ドキュメントサイト（VitePress、5 言語対応）
```

## コントリビューション

翻訳、カーネル・モジュール互換性レポート、ドキュメント改善を歓迎します。`kernel/`・`uapi/`・`userspace/ksud` を変更する際は、事前に [AGENTS.md](AGENTS.md) をご確認ください。

## ライセンス

[KernelSU](https://github.com/tiann/KernelSU) と同じく **GPL-3.0** ライセンスの下で公開されています。詳細は [LICENSE](LICENSE) を参照してください。

## アップストリーム＆クレジット

- **[KernelSU](https://github.com/tiann/KernelSU)** — コアとなるカーネルベース Root アーキテクチャ、LKM ローダー、`supercall` ABI、`ksud` 基盤を提供する公式アップストリームプロジェクト。
- **[KernelSU-Next](https://github.com/KernelSU-Next/KernelSU-Next)** — GKI 互換性とエコシステム機能発展の参考となるアップストリームフォーク。
- **[SukiSU Nova](https://github.com/SukiSU-Nova/SukiSU-Nova)** — コミュニティフォーク（旧 SukiSU-Ultra の後継プロジェクト）。マネージャーのレイアウト・操作性・機能設計の参考にしています。
- **[COUI](https://github.com/suqi8/coui)** — ColorOS 17 Compose Multiplatform コンポーネントライブラリ。XenonSU のネイティブ UI、G2 角丸、ブラーシェーダー、スプリングアニメーションを支えています。
- **[COUI-Kit](https://github.com/ItosEO/COUI-Kit)** — フローティング下部ナビゲーションバーを支える液状ガラスマテリアル、屈折、エッジスポットライト、タッチモーションライブラリ。
