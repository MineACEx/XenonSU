# 恢复进度（自动更新，每完成一项就改）

最后更新：2026-12-02 05:20

## 已全部完成 ✓（编译通过，全部已提交）

| # | 项目 | 状态 | 提交 |
|---|---|---|---|
| 1 | 翻译按钮-模块页左下角（两圆钮右侧，35dp 透明底） | ✓ | 00aecde |
| 2 | 翻译按钮-仓库页右上角（Box 绝对定位，镜像图标） | ✓ | 00aecde |
| 3 | 翻译按钮-模板页顶栏（导入导出左边） | ✓ | 00aecde |
| 4 | 路由入口：AI实验室(设置/冲突/解释/解释详情) | ✓ | 79ac778 |
| 5 | 路由入口：配置备份 + 分区备份 | ✓ | 79ac778 |
| 6 | 设置页入口：AI实验室 / 配置备份 / 分区备份 | ✓ | 79ac778 |
| 7 | GitHub 加速开关（软重启下方） | ✓ | 8a96bdd |
| 8 | mirrorOrOriginal 接入 Downloader（所有下载） | ✓ | 402d19d |
| 9 | 关于页 COUI-Kit 同卡片一行 + 官方三色图标 | ✓ | 之前 |
| 10 | 设置页分区备份副标题已删 | ✓ | 之前 |

## 技术要点（防止再犯）

- **CircularProgressIndicator 必须用 COUI 的**（`io.github.suqi8.coui.kmp.basic`），签名是 `progress: Float?, size: Dp`；material3 的没有 size 参数
- **COUI 图标在 `icon.extended` 包**：`import io.github.suqi8.coui.kmp.icon.extended.Translate` → `COUIIcons.Translate`
- **SettingsUiState 在 `ui/screen/settings/`**，Actions 叫 `SettingsScreenActions`，不是 SettingsActions
- **SettingsViewModel 在 `ui/viewmodel/`**，不在 settings 目录
- 仓库页卡片有**两处**结构（SearchPager 内 + 主列表），改一处必改另一处

## 待真机验证

- [ ] 三处翻译按钮点击是否真的翻译
- [ ] GitHub 加速开关切换后下载是否走镜像
- [ ] AI 实验室四个页面能否正常进出
- [ ] 配置备份 / 分区备份能否正常打开
- [ ] 分区备份 dd 是否真写出镜像到 /sdcard/Download

## 黄金 APK 备份（事故前最后可用版本）

`D:\DeepSeek_Wrok\ksu-coui\_apk_recover\XenonSU_v1.1.0_10100_GOLDEN_2026-12-02_0327.apk`
`D:\DeepSeek_Wrok\ksu-coui\_relassets\XenonSU_v1.1.0_10100_GOLDEN.apk`
（各 8,867,064 字节）

## commit 历史

- 402d19d feat: the GitHub mirror switch now applies to downloads
- 8a96bdd feat: GitHub mirror switch in settings
- 00aecde feat: all three translation buttons are back
- 79ac778 fix: compile clean after the rebase abort
- 1ff8413 wip: snapshot after the rebase abort
