# 翻译按钮原始设计（从 DSH 聊天记录 session-5f699f0e 恢复）

聊天记录位置：`C:\Users\Administrator\.dsh\sessions\--D-DeepSeek_Wrok--\<session>\session.v4.jsonl.zstd`
解压：`D:\AIDE_Trae\bin\zstd.exe -d -f <file> -o out.jsonl`

## 三处按钮

### 1. 模块页模块卡片 — 左下角，在另外两个圆形按钮右侧

- 几何完全复制 open/action 圆钮：`backgroundColor = secondaryContainer`(透明)、`minHeight/minWidth = 35.dp`、`tint = actionIconTint`(labelPrimary)
- 图标 `COUIIcons.Translate` 20dp；翻译中显示 `CircularProgressIndicator` 18dp/stroke 2dp
- 已有译文时图标染成 `colorScheme.primary`
- 条件 `if (hasDescription)`，即 module.description 非空就显示（不判断是否已是中文）
- 原注释：「shown for every module that has a description, even one already in the interface
  language: deciding "this is already Chinese" is a guess, and a missing button for some
  modules would look like a bug.」

### 2. 模块仓库页卡片 — 右上角，和模块图标同 Y 同大小

- 用 `Box` 包住 `Column`，按钮绝对定位在右上角
- `Column(modifier = Modifier.padding(end = if (module.summary.isNotEmpty()) 32.dp else 0.dp))`
- 原注释：「pinned to the card's top-right corner, mirroring the module icon at the top-left.
  Inline at the end of the title row it sat wherever the name happened to end, so it moved
  from card to card; out of the flow it is always in the same place, which is what makes it
  findable.」

### 3. AppProfile 页 — 右上角，和返回按钮同款

- 走顶栏按钮，样式同返回

## 状态管理

- `RepoTranslationStore` / `ModuleTranslationStore` 桥接 `ModuleTranslator` 的磁盘缓存
- 缓存 key = moduleId + 源文本，description 变了就当作未翻译
- 三态：running（转圈）、hasText（图标染 primary）、none（原色）
- 点击逻辑：运行中→取消；已有译文→清除；否则→翻译

## 文件

- `data/lab/ModuleTranslator.kt`（9363B，完好）
- `data/lab/TemplateTranslator.kt`（3434B，完好）
- `ui/util/RepoTranslation.kt`（1859B，完好）
- `ui/util/ModuleTranslation.kt`（新建，模块页用）
