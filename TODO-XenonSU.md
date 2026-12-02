# XenonSU TODO

完成一个就把 `[ ]` 改成 `[x]`。

- [x] 1. AI 回答卡底部加删除按钮（红色圆形、白图标、右边距对齐卡片右侧、点击弹 Modal 确认）
- [x] 2. AI 页首次进入的同意弹窗：前 5 秒我同意按钮与左侧按钮同色，5 秒后变强调色且可点
- [x] 3. AI 免责文本改为固定在页面内容下方（随内容滚动），不是固定在屏幕底部；无回答时不显示
- [x] 4. 修复第二次进入页面时底部「开始分析」按钮短暂闪现后消失
- [x] 5. 超级用户页回顶按钮：收回时先移动到屏幕边缘再缩回，不要原地缩；入场弹性加大
- [x] 6. 删除主题设置里的「英雄卡对勾旋转」选项及整条链路
- [x] 8. AI「思考个没完」：根因已由 #19 定位（shell 过滤器误拒），不再需要抓日志
- [x] 9. 重试按钮先重置旧回答再开始新回答
- [x] 10. AI 思考完就结束：JSON 误判为答案（acceptsAnswer 改为必须含 conflicts/score/summary/advice）
- [x] 11. 按钮按压色/禁用色未跟随强调色（补 press/hover/secondaryButton/disable/disabledOnPrimaryButton）
- [x] 12. 设置页备份项删掉副标题
- [x] 13. 超级用户 USER 标签改用 UMOUNT 样式
- [x] 14. 回顶按钮退场直接滑出，入场弹性加大
- [x] 15. 超级用户页回顶 FAB 抖两下：`visibleItemsInfo` 未布局时为空→读作 0→按钮先隐后显重播入场。改为 `snapshotFlow` 只在拿到真实布局后才更新状态
- [x] 16. 回弹幅度：`HighBouncy`+`StiffnessLow` → `MediumBouncy`+`StiffnessMediumLow`
- [x] 17. 新增 `ui/util/Motion.kt`：所有出入场统一 `FastOutSlowInEasing`，入场 280ms / 退场 200ms；按形状提供 vertical/horizontal/slideIn-End/slideIn-Top/pop/fade 选择器，13 个文件共 65 处已替换
- [x] 18. 模块卡片加「AI 翻译简介」按钮（Translate 图标，同款式 35dp 透明底）。三态：翻译中点击取消 / 已翻译点击清除 / 空闲点击开始。只译 description，专有名词（OpenAI/ColorOS/KernelSU 等）强制保留原文。语言跟随 APP，缓存键含语言所以切语言自动失效。通道实测：MyMemory 免费无 key 可用；Google translate 直连+代理均超时不可用；OpenRouter 内置 key 有效（free 模型 10 个）
- [x] 19. AI 冲突判断思考完就结束的**真正根因**：`SHELL_DENY` 用 `contains()` 子串匹配，模块 id `c17_performance` 里含 "rm"（perfORMance），整条路径被拒。模型的思考原文自己找到了这点（截图可证），然后耗尽轮次无答案。修复：只对 shell 元字符做子串匹配，词形命令改由首 token 白名单决定，另加 `-i`/`--in-place` 防写
- [x] 20. FAB 出场动画：`fadeIn` 拖慢了整体观感 → alpha 也走 spring；阻尼比从 0.75 降到 0.72、刚度 1500→2600（约 250ms 到位，单次过冲约 4%）。曲线由 spring 本身给出先快后慢，不再是 tween 的平直感

- [x] 20. FAB 出场动画：`fadeIn` 拖慢整体观感 → alpha 也走 spring；阻尼比 0.75→0.72、刚度 1500→2600（约 250ms 到位，单次过冲约 4%）。先快后慢由 spring 本身给出，不再是 tween 的平直感
- [x] 21. 仓库卡片翻译按钮改为 `Box` + `Alignment.TopEnd` 固定右上角，镜像左上角模块图标；内容列右侧留 32dp 避让，不再随标题长度漂移
- [x] 22. 仓库标签配色改回模块页原样：META/脚本/可更新用 `colorScheme.primary` + `labelOnColor`（无 alpha），已安装用 `secondaryContainer` + `labelPrimary`。之前是 secondaryContainer 60% 透明，在浅色卡上发灰
- [x] 23. 解释页布局与冲突页统一：同款 Card + 16dp 内边距 + labelPrimary/SecondaryVariant + 单个 TextButton，移除自定义的 ExplainHeaderCard
- [x] 24. 解释页下滑闪退根因：`GithubMarkdown` 是 WebView，自身无滚动，放进 LazyColumn 会被交给无界高度 → 一滚就崩。补 `heightIn(min=120, max=620)`，与冲突页一致

- [x] 20. FAB 出场动画：`fadeIn` 拖慢整体观感 → alpha 也走 spring；阻尼比 0.75→0.72、刚度 1500→2600（约 250ms 到位，单次过冲约 4%）。先快后慢由 spring 本身给出，不再是 tween 的平直感
- [x] 21. 仓库卡片翻译按钮改为 `Box` + `Alignment.TopEnd` 固定右上角，镜像左上角模块图标；内容列右侧留 32dp 避让，不再随标题长度漂移
- [x] 22. 仓库标签配色改回模块页原样：META/脚本/可更新用 `colorScheme.primary` + `labelOnColor`（无 alpha），已安装用 `secondaryContainer` + `labelPrimary`。之前是 secondaryContainer 60% 透明，在浅色卡上发灰
- [x] 23. 解释页布局与冲突页统一：同款 Card + 16dp 内边距 + labelPrimary/SecondaryVariant + 单个 TextButton，移除自定义 ExplainHeaderCard
- [x] 24. 解释页下滑闪退根因：`GithubMarkdown` 是 WebView，自身无滚动，放进 LazyColumn 会被交给无界高度 → 一滚就崩。补 `heightIn(min=120, max=620)`，与冲突页一致
- [x] 25. 设置页 GitHub 下载加速图标改为 `Icons.Rounded.FileDownload`，与其余 20+ 项的 `Icons.Rounded.*` 统一

- [x] 26. Motion 里删掉我自造的 damping/stiffness 数值与重复 KDoc，改回标准 `spring(DampingRatioLowBouncy, StiffnessMedium)`（过冲约 5%，约 300ms），只用于出场
- [x] 27. 模板页 FAB 的 `tween(350)` 平移改为同一个 spring（`animateDpAsState` + `spring<Dp>`），方向仍是竖直下滑，未改轴向
- [x] 28. AppProfile 模板页顶栏在导入/导出按钮左边加翻译按钮（同款裸 IconButton + labelPrimary）。一次翻全部外语描述、按描述哈希存盘永久保留，再点一次清空。串行请求避免免费额度 429
- [x] 29. 解释页模块列表：每项独立 Card 用 8dp 间距分隔（去掉 CardRowDivider），标题 `textAlign = Start` 左对齐 + 右侧箭头
- [x] 30. 解释页 picker→answer 用 `AnimatedContent` + `Motion.slideInFromEnd()/slideOutToEnd()`，与子页进入方向一致
- [x] 31. 「开始解释」按钮移到 `bottomBar`，完全照抄分析页（32dp 边距 / 48dp 高 / ButtonMaterial.Auto / pressScale / buttonColorsPrimary），有回答且空闲时隐藏
- [x] 32. GitHub 加速图标换成项目自带的 `R.drawable.ic_thanks_github`（真实 GitHub mark），labelPrimary 染色、6dp 尾距与其它项一致
- [x] 33. 仓库卡片翻译按钮未翻译态从 `labelSecondaryVariant` 改为 `labelPrimary`，与模块页 actionIconTint 一致

- [x] 34. GitHub 图标换新做的实心版 `ic_github_solid.xml`（原 `ic_thanks_github` 是 Tabler 描边，fillColor 全透明）；并与「软重启」对调，GitHub 在上
- [x] 35. AppProfile 翻译只翻第一个：原循环遇失败静默跳过，免费额度 429 后剩下的全废。改为 `distinct()` 去重 + 每条失败等 3s 重试一次 + 继续遍历，结果并入已有 map
- [x] 36. FAB 进场太快：`StiffnessMedium`(1500, ~200ms)改 `StiffnessLow`(约 350ms)，LowBouncy 保留末尾回弹，形成缓入→滑行→回弹
- [x] 37. 模块解释改为真子页面：新增 `Route.LabExplainDetail(moduleId)` + `LabExplainDetailScreen.kt`，列表页 onSelect 走 navigator.push，Back 回到列表而不是实验室首页
- [x] 38. 冲突判断异常结束的**第二层根因**：路径校验把任何含 `/` 的参数当路径，`grep "/sys/"` 的模式被拒（截图里模型自己写「I cannot grep for /sys」）。改为：只对以 `/` 开头的参数做校验，且 grep/sed/awk 的第 2 个参数视为模式跳过
- [x] 39. 冲突页删除按钮 `colorScheme.error` → `primary`，图标白→`labelOnColor`；确认弹窗右侧按钮同步改强调色

- [x] 40. AppProfile 翻译未持久化：`LaunchedEffect(Unit)` 在模板列表为空时只跑一次且永不重跑 → 改为以 `templateList` 为 key，并合并而非覆盖
- [x] 41. 仓库 META/脚本标签紧贴标题：标题 `weight(fill=false)` 宽度等于文字宽 → 加 8dp Spacer
- [x] 41b. 解释页 Markdown 滑不动：WebView 在 ACTION_DOWN 抢走手势后，`requestDisallowInterceptTouchEvent(false)` 无法归还 → 垂直滑动时主动派发 synthesized ACTION_CANCEL 结束自身手势，父容器才能接管

- [x] 42. 解释页滚到底闪退：`GithubMarkdown` 是裸 WebView（WRAP_CONTENT、自身无滚动），放进 LazyColumn 的无界 item 会长到全文档高、滚到底崩。换 `MarkdownContent`（内部 `verticalScroll`）+ 外层 `Box.heightIn(min=120, max=420)`，与模块更新弹窗同款。注意 `MarkdownContent` **没有 modifier 参数**，限高只能放外层 Box。冲突页两版同步替换
- [x] 43. 解释页加操作行（share / 重试 / 删除），照抄冲突页：圆形 IconButton + `material=true`，删除用 `primary` + `labelOnColor`，配 OverlayDialog 确认；顶栏原来的导出/删除图标移除

## 2026-12-01 晚 · 第二批

- [x] 44. 配置备份页：导出改成和导入一样的 `ArrowPreference` 整行可点（原 `ButtonPreference` 右侧按钮已去掉）
- [x] 45. 设置页：卸载卡片从备份卡片之前挪到「关于」之后，页面最底部
- [x] 46. 分区备份页：新增 `Route.PartitionBackup` + `PartitionBackupScreen` + `PartitionBackupRepository`，boot/init_boot/vendor_boot/dtbo/vbmeta/persist 可勾选，A/B 槽位可选，`dd` 写 `/sdcard/Download`，写后校验字节数防截断
- [x] 47. 超级用户/模块/模块仓库三页搜索改 `SearchBarInline`（`InputField` 直接绑定 query，就地过滤主列表），不再跳全屏搜索页
- [x] 48. AI 正文泄漏 `<|DSML|...>` 工具标记：新增 `StreamMarkupFilter` 在 `LabClient` 三处 `StreamEvent.Text` 发射点做流式过滤，只丢 `<|`…`|>` 段，结束时 flush 放出缓冲

- [x] 49. 底部 Tab 栏对齐 KernelSU PR #4042：`BottomBarDestination` 增加 `iconUnselected`，选中画实心、未选画描边；悬浮胶囊加 `showDivider = true` 细描边。图标与布局位置保持不变（PR 用的 com.itos.coui 库我们没引入，只移植视觉行为）

## 2026-12-01 晚 · COUI-Kit 材质层

- [x] 50. 引入 COUI-Kit（`com.github.itoseo.coui-kit:coui-material3:0.0.1-alpha23`）作为材质层，不动 COUI 组件底座
- [x] 51. 底部 Tab 栏改用 COUI-Kit `NavigationBar` + `rememberCouiBackdrop()` + `CouiFloatingRenderer.standalone()`，保留原有图标/位置/双图标；API<34 或渲染器失败自动回退 COUI 胶囊
- [x] 52. 解决引入副作用：material3 被抬到 1.5.0 导致 `Slider(state=)` 消失 → Material 版两处改 `value/onValueChange`；AAR metadata 要求 compileSdk 37.1 → 装 `platforms;android-37.1` + `androidCompileSdkVersionMinor=1`
- [ ] 53. 真机确认 Tab 栏是否走了 COUI-Kit 分支（若退回 COUI 胶囊，查 logcat `BottomBarCouiKit`）

- [x] 54. 顶栏圆形按钮全站换 COUI-Kit 材质：封装 `CouiKitToolbarButton`，脚本替换 21 个 COUI 文件共 54 处；`TopAppBarButton` 因需 `TopAppBarSurface` 作用域不可用，改手绘 40dp 圆盘 + `couiButtonFeedback` 按压聚光
- [x] 55. 分区备份：槽位选择由 Row 内嵌两个 CheckboxPreference（标题被挤成竖排）改为每个槽位独占一行；入口从配置备份页移到设置页，紧跟配置备份之下
- [x] 56. Tab 栏左右边距与底部统一（都加 bottomMargin）
- [ ] 57. 待验证：顶栏按钮的按压聚光、Tab 栏黑块是否消除、分区备份 dd 是否真写出镜像

---

## 2026-12-02 事故恢复进度（接手指南）

事故经过见 `INCIDENT-2026-12-02.md`。`rebase --abort` 回滚了未提交的工作区。

### 已恢复（勿重复劳动）

- `strings.xml` 535 条 —— 从 APK 用 `aapt2 dump resources` 提取，原表在 `_apk_recover/values.xml`
- `Routes.kt` 的 6 个路由：LabSettings / LabConflict / LabExplain / LabExplainDetail / Backup / PartitionBackup
- `SettingsRepository` + `Impl` 的 `githubMirror`
- COUI-Kit 依赖（`libs.versions.toml` 的 `coui-kit = "0.0.1-alpha23"` + `app/build.gradle.kts`）
- `manager/build.gradle.kts` 的 `androidCompileSdkVersionMinor = 1`
- `MiuixTheme.kt` 的 `LocalAppDarkTheme`（含 provide）
- `BottomBarCoui.kt` 枚举的 `iconUnselected` + Outlined 图标
- `ColorPaletteScreenMaterial.kt` 两处 `Slider(state=)` → `value/onValueChange`
- COUI fork 已重新 publish（`SearchBarMetaballShader` 确认为 public，access_flags=0x41）

### 尚未确认

- `ToolbarNeck.kt` 引用 `SearchBarMetaballShader`：aar 已是 public，需 `--refresh-dependencies` 破 Gradle 缓存
- 除上述之外的 UI 细节是否完整 —— 需编译通过后逐页真机比对 APK 成品

### 成品参考

`XenonSU_v1.1.0_10100-release.apk`（8,867,064B, 12/2 03:27:18）是事故前最后一个可运行版本，
任何恢复工作都以它的实际表现为准。

---

## 版本号同步（2026-12-02 修好）

**三处必须一致，都是 10100 / v1.1.0：**

| 位置 | 变量 | 当前值 |
|---|---|---|
| `manager/build.gradle.kts` | `getVersionCode()` / `getVersionName()` | 10100 / v1.1.0 |
| `kernel/Kbuild` | `KSU_VERSION_OVERRIDE ?=` | 10100 |
| `userspace/ksud/build.rs` | `get_pinned_version()` 默认值 | 10100 / v1.1.0 |

**UAPI 版本** 是另一回事，不需要动：`uapi/supercall.h` 的 `KERNEL_SU_UAPI_VERSION = 6`。
管理器界面显示的 `10100-6` 就是「managerVersionCode - managerUAPIVersion」，
LKM 英雄卡显示的 `10100-6` 是「KSU_VERSION - KERNEL_SU_UAPI_VERSION」。两者一致就正常。

**★关键：`userspace/ksud/bin/aarch64/*.ko` 是 CI 预编译产物，改 Kbuild 不会更新它们。**
那 8 个 .ko 是 11/29 编的，里面写死 `welcome to KernelSU version 10000`。
要让内核版本真的变成 10100，必须推代码让 CI 重跑 `ksud-extra.yml` / `ddk-lkm.yml`，
由 CI 用新的 Kbuild 重编 8 个 KMI 的 .ko 再拷进来。本地没有 DDK 环境（docker 不可用）。
