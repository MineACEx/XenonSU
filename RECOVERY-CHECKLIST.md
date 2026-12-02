# XenonSU 恢复清单（依据 DSH 聊天记录 336 条需求整理）

原始需求全文：`D:\DeepSeek_Wrok\ksu-coui\_scratch\REQUIREMENTS-RAW.txt`
聊天记录：`C:\Users\Administrator\.dsh\sessions\--D-DeepSeek_Wrok--\<session>\session.v4.jsonl.zstd`
解压：`D:\AIDE_Trae\bin\zstd.exe -d -f <file> -o out.jsonl`

## 状态：已完成 ✓ / 待验证 ? / 丢失 ✗

### 一、翻译按钮（三项，用户原话 47680）

- [x] 模块页卡片**左下角**，在两个圆钮右侧，样式一致 — 已恢复（透明底 35dp，COUIIcons.Translate 20dp，转圈 18dp，译文染 primary）
- [ ] 模块仓库卡片**右上角**，与模块图标同 Y 同大小 — ✗ 待做（Box + Column(padding end=32dp)，按钮绝对定位）
- [ ] AppProfile 页**右上角**，与返回按钮样式相同，在导入导出按钮左边 — ✗ 待做

### 二、AI 实验室（Lab）

- [x] 设置页入口 — 已恢复
- [x] 冲突分析页 / 模块解释页 / 解释详情页 路由 — 已恢复
- [x] 解释页可滚动、加分享/重试/保存/删除 — 代码在（LabConflictScreen.kt 9872B 含 onDelete/restoring）
- [x] 回答持久化 — LabExplainStore
- [?] Markdown 卡片高度：不能 heightIn(max)（会裁剪），只给 min

### 三、配置备份（两项）

- [x] 配置备份页（导入/导出 JSON）— 路由已恢复
- [x] 分区备份页（A/B 槽位，dd 写 /sdcard/Download）— 路由已恢复
- [x] 设置页副标题已删（"写入Download目录"那行）
- [?] dd 是否真写出镜像 — 从未真机验证

### 四、GitHub 加速

- [x] `SettingsRepository.githubMirror` + `MirrorHosts.mirrorOrOriginal`
- [ ] 设置页开关（在"软重启"下方）— ✗ 待做
- [ ] 各下载点接入 `mirrorOrOriginal` — ✗ 待做

### 五、外观 / 动画（历史需求，需验证）

- [ ] FAB 回弹：Spring Animation **只加出场**，先快后慢
- [ ] AppProfile 模板页蓝色 FAB 出场曲线同超级用户页，方向不改
- [ ] 模板页入场/退场动画（不要自己加）
- [ ] 底部 TAB 栏 COUI-Kit 样式 + 深色模式适配
- [ ] 关于页：COUI-Kit 在"致谢"**同一卡片内加一行**（不是单独卡片），图标用官方三色 logo 加白底
- [ ] 顶栏按钮恢复 COUI 原版
- [ ] 7 个下拉菜单恢复 COUI 原版（CouiKitMenu 已删）

### 六、待验证的崩溃

- [ ] 解释页滚动到底闪退
- [ ] 隐藏应用页点击闪退
- [ ] 关于页进入闪退

## 铁律

1. 工作区有未提交改动时，禁用 `git rebase/checkout/reset`；先 commit 或 stash
2. 打 release 包前先备份 APK 到 `_apk_recover`
3. 改可复制结构前先 grep 全部命中点
4. 每改 2-3 处就编译一次
