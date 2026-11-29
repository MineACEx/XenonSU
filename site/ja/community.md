# コミュニティ

## 窓口

<div class="card-grid">

<div class="step-card">

### GitHub

Issue、プルリクエスト、リリース。バグ報告はマネージャーのバージョン、カーネルのバージョン、
KMI 文字列（`adb shell uname -r`）があると最も役に立ちます。

<a class="pill VPButton alt" href="https://github.com/MineACEx/XenonSU">MineACEx/XenonSU</a>

</div>

<div class="step-card">

### Telegram

リリース告知と雑談。

<a class="pill VPButton brand" href="https://t.me/XenonSU_Chat">t.me/XenonSU_Chat</a>

</div>

<div class="step-card">

### QQ チャンネル

Telegram に届かない方向け。

<a class="pill VPButton brand" href="https://pd.qq.com/s/evpofs2dgn?b=9">QQ 频道</a>

</div>

</div>

## コントリビュート

翻訳、モジュール互換性の報告、ドキュメントの修正はどれも歓迎します。マネージャーは GPL-3.0 です。
貢献した内容は同じ条件でライセンスされることに同意したものとみなします。

## バグ報告

次のものを含めてください。

1. マネージャーのバージョン（設定 → 情報）
2. カーネルのバージョン（`adb shell uname -r`）
3. マネージャーが検出した KMI 文字列
4. 期待した動作と実際の動作
5. 失敗の前後の `adb logcat`

`boot.img` や `logcat` の全量を issue に貼らないでください。どちらにも公開したくない識別情報が
含まれます。
