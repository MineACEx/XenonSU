# XenonSU Plugin Specification (v1 · `.zip`)

XenonSU plugins are lightweight, **reboot-free** `.zip` packages that extend the XenonSU Manager across 6 native integration points:

1. **`home_widget`** — Live Bento Home dashboard cards with periodic shell telemetry and tap actions.
2. **`coui_page`** — Declarative JSON screens rendered with 100% native ColorOS 17 (COUI) components (`Switch`, `Slider`, `Dropdown`, `Metric`, `Button`).
3. **`webui`** — Isolated WebView apps with automatic XenonSU Monet CSS theme injection (`--xenon-*`) and a permission-gated `window.xenon` JS Bridge.
4. **`stealth_preset`** — One-tap Xenon Stealth v2 rule packs (custom hidden path prefixes & `uname -r` templates).
5. **`quick_action`** — One-tap maintenance shell actions with live terminal output dialogs.
6. **`theme_pack`** — Live UI & card styling presets (accent color, glass card opacity/blur, G2 border, bottom tab bar & dropdown menu frost, hero card dim).

---

## 1. Archive Structure

A valid plugin is a standard `.zip` file containing `xenon-plugin.json` at the archive root:

```text
my-plugin.zip
├── xenon-plugin.json      # Required manifest (schemaVersion = 1)
├── scripts/               # Optional helper shell scripts ($XENON_PLUGIN_DIR/scripts/...)
└── webui/                 # Optional WebUI entry & assets
    └── index.html
```

- Maximum uncompressed size: **20 MB**; maximum entries: **256**.
- Paths containing `..` or leading `/` are strictly rejected (Zip-Slip protection).

---

## 2. Manifest Schema (`xenon-plugin.json`)

```json
{
  "schemaVersion": 1,
  "id": "com.example.my_plugin",
  "name": "My Xenon Plugin",
  "version": "1.0.0",
  "versionCode": 1,
  "author": "YourName",
  "description": "Short summary shown in Plugin Center.",
  "minManagerVersion": 10200,
  "capabilities": ["home_widget", "coui_page", "webui", "stealth_preset", "quick_action", "theme_pack"],
  "permissions": ["shell.readonly", "shell.root", "stealth.write", "theme.write"],
  "homeWidget": {
    "title": "System Load",
    "subtitle": "1m avg",
    "size": "compact",
    "icon": "speed",
    "readCommand": "cut -d' ' -f1 /proc/loadavg",
    "unit": "",
    "refreshSeconds": 5,
    "tapAction": "open_page"
  },
  "themePack": {
    "accentColorHex": "#0A84FF",
    "cardOpacity": 0.58,
    "cardBlurRadius": 56.0,
    "cardBorderEnabled": true,
    "tabBarOpacity": 0.62,
    "tabBarBlurRadius": 48.0,
    "heroBgDim": 0.28
  }
}
```

### Permission Model
| Permission | Risk | Scope |
| :--- | :---: | :--- |
| `shell.readonly` | Normal | Non-root `sh -c` telemetry & inspection |
| `shell.root` | **High** | Root shell execution (highlighted in install dialog + AI Static Audit recommended) |
| `stealth.write` | **High** | Writes hidden paths / `uname` presets to Xenon Stealth v2 |
| `theme.write` | Normal | Applies `themePack` visual tokens to XenonSU UI |
| `network` | Normal | Network access declaration |

---

## 3. Online Store Index (`index.json`)

Default official catalog URL:
`https://raw.githubusercontent.com/MineACEx/XenonSU-Plugins/main/index.json`

```json
{
  "schemaVersion": 1,
  "name": "XenonSU Official Plugins",
  "updatedAt": "2026-12-06",
  "plugins": [
    {
      "id": "com.example.my_plugin",
      "name": "My Xenon Plugin",
      "version": "1.0.0",
      "versionCode": 1,
      "author": "YourName",
      "description": "Short description",
      "category": "tools",
      "capabilities": ["home_widget", "coui_page"],
      "permissions": ["shell.readonly"],
      "downloadUrl": "https://github.com/MineACEx/XenonSU-Plugins/releases/download/v1.0.0/my-plugin.zip",
      "sha256": "<optional-64-char-hex>"
    }
  ]
}
```

---

## 4. Enhanced WebUI Bridge (`window.xenon`)

WebUI pages are served from the isolated origin `https://plugin.xenonsu.local/` and automatically receive live CSS theme variables:
- `--xenon-primary`
- `--xenon-surface`
- `--xenon-card`
- `--xenon-on-surface`
- `--xenon-on-surface-variant`

JavaScript API:
- `window.xenon.exec(command: string, requireRoot: boolean): string`
- `window.xenon.readFile(path: string, requireRoot: boolean): string`
- `window.xenon.writeFile(path: string, content: string, requireRoot: boolean): string`
- `window.xenon.getProp(key: string): string`
- `window.xenon.setProp(key: string, value: string): string`
- `window.xenon.listModules(): string`
- `window.xenon.applyUiOverride(json: string): boolean` (live-overrides global card border color/width, tint, and corner radius)
- `window.xenon.resetUiOverride(): boolean`
- `window.xenon.toast(message: string): void`
- `window.xenon.getPluginId(): string`

---

## 5. Lifecycle & One-Tap Restore (`lifecycle`)

```json
"lifecycle": {
  "onInstallCommand": "echo installed",
  "restoreCommand": "resetprop --delete persist.example.tweak",
  "uninstallCommand": "rm -rf /data/adb/example_cache",
  "requireRoot": true
}
```

- Tapping **Restore** (or uninstalling) runs `restoreCommand` / `uninstallCommand`, rolls back any added `stealthPreset` paths, and restores the pre-plugin `themePack` + global `PluginUiOverride` snapshot automatically.


---

## Plugin Engine v2 Capabilities (`schemaVersion: 2`)

XenonSU Plugin Engine v2 extends `.zip` plugins to full manager customization and dynamic bytecode execution:

1. **`icon_pack`** (`permissions: ["ui.inject"]`):
   ```json
   "iconPack": {
     "tintable": false,
     "icons": {
       "nav_home": "icons/nav_home.png",
       "nav_superuser": "icons/nav_superuser.png",
       "nav_extensions": "icons/nav_extensions.png",
       "nav_settings": "icons/nav_settings.png"
     }
   }
   ```
2. **`font_pack`** (`permissions: ["ui.inject"]`):
   ```json
   "fontPack": { "fontPath": "fonts/custom.ttf" }
   ```
3. **`string_pack`** (`permissions: ["ui.inject"]`):
   ```json
   "stringPack": {
     "overrides": { "nav_home": "控制台", "nav_extensions": "扩展中心" }
   }
   ```
4. **`ui_slots`** (`permissions: ["ui.inject"]`):
   Injects native COUI cards into `home.top`, `home.bottom`, `superuser.top`, `extensions.top`, `settings.top`, `settings.bottom`.
5. **`automation_hooks`**:
   Triggers shell commands or toasts on `on_app_start`, `on_plugin_enable`, `on_module_install`, `on_module_toggle`, `on_stealth_apply`.
6. **`dex_code`** (`permissions: ["code.dex"]`, high-risk):
   ```json
   "dexCode": {
     "dexPath": "code/classes.dex",
     "entryClass": "com.example.MyXenonPlugin",
     "routes": ["main"]
   }
   ```
   Implement `me.weishu.kernelsu.plugin.api.XenonCodePlugin` (kept un-obfuscated in Release builds via `proguard-rules.pro`). Android 14+ DCL read-only enforcement and a crash-safe circuit breaker (`xenon_dex_crash_guard`) automatically protect the manager from boot-loops.
