package me.weishu.kernelsu.ui.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.ButtonMaterial
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextField
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Back
import io.github.suqi8.coui.kmp.squircle.SquircleShape
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme
import io.github.suqi8.coui.kmp.utils.PressFeedbackType
import io.github.suqi8.coui.kmp.utils.overScrollVertical
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.home.CustomCardAction
import me.weishu.kernelsu.data.home.CustomCardAlign
import me.weishu.kernelsu.data.home.CustomCardLayout
import me.weishu.kernelsu.data.home.CustomCardStyle
import me.weishu.kernelsu.data.home.CustomHomeCardSpec
import me.weishu.kernelsu.data.home.CustomHomeCardsCodec
import me.weishu.kernelsu.data.home.HomeCardLayout
import me.weishu.kernelsu.data.home.HomeCardSize
import me.weishu.kernelsu.data.home.HomeCardType
import me.weishu.kernelsu.data.repository.SettingsRepositoryImpl
import me.weishu.kernelsu.ui.navigation3.LocalNavigator
import me.weishu.kernelsu.ui.theme.LocalEnableBlur
import me.weishu.kernelsu.ui.theme.accentColor
import me.weishu.kernelsu.ui.util.BlurredBar
import me.weishu.kernelsu.ui.util.LocalCustomBgActive
import me.weishu.kernelsu.ui.util.glassCardColors
import me.weishu.kernelsu.ui.util.glassCardModifier
import me.weishu.kernelsu.ui.util.glassHeroCardColor
import me.weishu.kernelsu.ui.util.pageContainerColor
import me.weishu.kernelsu.ui.util.rememberBlurBackdrop

private val customIconOptions: List<Pair<String, ImageVector>> = listOf(
    "terminal" to Icons.Rounded.Terminal,
    "shield" to Icons.Rounded.Shield,
    "bolt" to Icons.Rounded.Bolt,
    "build" to Icons.Rounded.Build,
    "memory" to Icons.Rounded.Memory,
    "science" to Icons.Rounded.Science,
    "star" to Icons.Rounded.Star,
    "speed" to Icons.Rounded.Speed,
    "security" to Icons.Rounded.Security,
    "tune" to Icons.Rounded.Tune,
    "folder" to Icons.Rounded.Folder,
    "code" to Icons.Rounded.Code,
)

private val customAccentPresets: List<Long?> = listOf(
    null,          // Follow theme accent
    0xFF3B82F6L,   // Cobalt Blue
    0xFF10B981L,   // Emerald
    0xFFF59E0BL,   // Amber
    0xFFEF4444L,   // Crimson
    0xFF8B5CF6L,   // Violet
    0xFF64748BL,   // Slate
)

private fun resolveCustomIcon(id: String): ImageVector =
    customIconOptions.firstOrNull { it.first == id }?.second ?: Icons.Rounded.Terminal

@Composable
internal fun CustomHomeCardRenderer(
    spec: CustomHomeCardSpec,
    size: HomeCardSize,
    shellOutput: String?,
    actions: HomeActions,
    modifier: Modifier = Modifier,
    onOverrideClick: (() -> Unit)? = null,
) {
    val effectiveAccent = accentColor()
    val isHero = spec.style == CustomCardStyle.ACCENT_HERO
    val isMetric = spec.style == CustomCardStyle.METRIC
    val isMinimal = spec.style == CustomCardStyle.MINIMAL
    val isDefault = spec.style == CustomCardStyle.GLASS
    val isCompact = size == HomeCardSize.COMPACT
    val isTallOrLarge = size == HomeCardSize.TALL_SQUARE || size == HomeCardSize.LARGE

    val iconTint = if (isDefault) colorScheme.labelPrimary else effectiveAccent
    val iconBg = if (isDefault) {
        colorScheme.surface.copy(alpha = 0.72f)
    } else {
        effectiveAccent.copy(alpha = if (isHero) 0.18f else 0.12f)
    }
    val iconShape = remember { SquircleShape(10.dp) }

    val heightMod = when (size) {
        HomeCardSize.COMPACT -> Modifier.fillMaxHeight().heightIn(min = 104.dp)
        HomeCardSize.TALL_SQUARE -> Modifier.fillMaxHeight().heightIn(min = 220.dp)
        HomeCardSize.WIDE -> Modifier.heightIn(min = 96.dp)
        HomeCardSize.LARGE -> Modifier.height(220.dp)
    }

    val cardModifier = if (isHero) {
        modifier.fillMaxWidth().then(heightMod)
    } else {
        modifier.fillMaxWidth().then(heightMod).glassCardModifier()
    }

    val cardColors = if (isHero) {
        CardDefaults.defaultColors(color = glassHeroCardColor(effectiveAccent))
    } else {
        glassCardColors()
    }

    val onClick: (() -> Unit)? = onOverrideClick ?: when (spec.action) {
        CustomCardAction.NONE -> null
        CustomCardAction.RUN_SHELL -> ({ actions.onRunCustomShell(spec.slotId, spec.shellCommand) })
        CustomCardAction.OPEN_STEALTH -> actions.onOpenStealth
        CustomCardAction.OPEN_LAB -> actions.onOpenLab
        CustomCardAction.OPEN_BACKUP -> actions.onOpenPartitionBackup
        CustomCardAction.OPEN_SULOG -> actions.onOpenSulog
    }

    val primaryTextColor = if (isHero) effectiveAccent else colorScheme.labelPrimary
    val secondaryTextColor = if (isHero) effectiveAccent.copy(alpha = 0.78f) else colorScheme.labelSecondary
    val displaySub = when {
        !shellOutput.isNullOrBlank() -> shellOutput
        spec.subtitle.isNotBlank() -> spec.subtitle
        spec.action == CustomCardAction.RUN_SHELL -> stringResource(R.string.home_custom_tap_to_run)
        else -> ""
    }

    val hAlign = when (spec.align) {
        CustomCardAlign.START -> Alignment.Start
        CustomCardAlign.CENTER -> Alignment.CenterHorizontally
        CustomCardAlign.END -> Alignment.End
    }
    val textAlign = when (spec.align) {
        CustomCardAlign.START -> TextAlign.Start
        CustomCardAlign.CENTER -> TextAlign.Center
        CustomCardAlign.END -> TextAlign.End
    }

    Card(
        modifier = cardModifier,
        colors = cardColors,
        onClick = onClick,
        showIndication = onClick != null,
        pressFeedbackType = if (isHero) PressFeedbackType.Tilt else PressFeedbackType.Sink,
    ) {
        when (spec.layout) {
            CustomCardLayout.HORIZONTAL -> {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (!isMinimal) {
                        Box(
                            modifier = Modifier
                                .size(if (isCompact) 34.dp else 40.dp)
                                .clip(iconShape)
                                .background(iconBg),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = resolveCustomIcon(spec.iconId),
                                contentDescription = null,
                                tint = iconTint,
                                modifier = Modifier.size(if (isCompact) 18.dp else 20.dp),
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = hAlign,
                    ) {
                        CustomCardTextBlock(
                            title = spec.title,
                            subtitle = displaySub,
                            isMetric = isMetric,
                            isCompact = isCompact,
                            isTallOrLarge = isTallOrLarge,
                            isMonospaceSub = !shellOutput.isNullOrBlank(),
                            primaryTextColor = primaryTextColor,
                            secondaryTextColor = secondaryTextColor,
                            textAlign = textAlign,
                        )
                    }
                    if (spec.action == CustomCardAction.RUN_SHELL) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = secondaryTextColor,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            CustomCardLayout.CENTERED -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    if (!isMinimal) {
                        Box(
                            modifier = Modifier
                                .size(if (isCompact) 30.dp else 38.dp)
                                .clip(iconShape)
                                .background(iconBg),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = resolveCustomIcon(spec.iconId),
                                contentDescription = null,
                                tint = iconTint,
                                modifier = Modifier.size(if (isCompact) 16.dp else 20.dp),
                            )
                        }
                        Spacer(Modifier.height(if (isCompact) 5.dp else 8.dp))
                    }
                    CustomCardTextBlock(
                        title = spec.title,
                        subtitle = displaySub,
                        isMetric = isMetric,
                        isCompact = isCompact,
                        isTallOrLarge = isTallOrLarge,
                        isMonospaceSub = !shellOutput.isNullOrBlank(),
                        primaryTextColor = primaryTextColor,
                        secondaryTextColor = secondaryTextColor,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            CustomCardLayout.BADGE_CORNER -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                ) {
                    if (!isMinimal) {
                        Icon(
                            imageVector = resolveCustomIcon(spec.iconId),
                            contentDescription = null,
                            tint = effectiveAccent.copy(alpha = if (isHero) 0.24f else 0.16f),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(if (isTallOrLarge) 56.dp else 40.dp),
                        )
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopStart),
                        horizontalAlignment = hAlign,
                    ) {
                        CustomCardTextBlock(
                            title = spec.title,
                            subtitle = displaySub,
                            isMetric = isMetric,
                            isCompact = isCompact,
                            isTallOrLarge = isTallOrLarge,
                            isMonospaceSub = !shellOutput.isNullOrBlank(),
                            primaryTextColor = primaryTextColor,
                            secondaryTextColor = secondaryTextColor,
                            textAlign = textAlign,
                        )
                    }
                }
            }

            CustomCardLayout.VERTICAL -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            horizontal = if (isCompact) 14.dp else 16.dp,
                            vertical = if (isCompact) 11.dp else 14.dp,
                        ),
                    horizontalAlignment = hAlign,
                    verticalArrangement = if (isTallOrLarge || isMetric) Arrangement.SpaceBetween else Arrangement.Center,
                ) {
                    if (!isMinimal) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(if (isCompact) 28.dp else 34.dp)
                                    .clip(iconShape)
                                    .background(iconBg),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = resolveCustomIcon(spec.iconId),
                                    contentDescription = null,
                                    tint = iconTint,
                                    modifier = Modifier.size(if (isCompact) 16.dp else 18.dp),
                                )
                            }
                            if (spec.action == CustomCardAction.RUN_SHELL) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = secondaryTextColor,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        Spacer(Modifier.height(if (isCompact) 6.dp else 8.dp))
                    }
                    CustomCardTextBlock(
                        title = spec.title,
                        subtitle = displaySub,
                        isMetric = isMetric,
                        isCompact = isCompact,
                        isTallOrLarge = isTallOrLarge,
                        isMonospaceSub = !shellOutput.isNullOrBlank(),
                        primaryTextColor = primaryTextColor,
                        secondaryTextColor = secondaryTextColor,
                        textAlign = textAlign,
                    )
                }
            }
        }
    }
}

@Composable
private fun CustomCardTextBlock(
    title: String,
    subtitle: String,
    isMetric: Boolean,
    isCompact: Boolean,
    isTallOrLarge: Boolean,
    isMonospaceSub: Boolean,
    primaryTextColor: Color,
    secondaryTextColor: Color,
    textAlign: TextAlign,
) {
    if (isMetric) {
        Text(
            text = subtitle.ifEmpty { title },
            fontSize = if (isCompact) 22.sp else 26.sp,
            fontWeight = FontWeight.Bold,
            color = primaryTextColor,
            textAlign = textAlign,
            maxLines = if (isTallOrLarge) 3 else 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = title,
            fontSize = 12.sp,
            color = secondaryTextColor,
            textAlign = textAlign,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    } else {
        Text(
            text = title,
            fontSize = if (isCompact) 15.sp else 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = primaryTextColor,
            textAlign = textAlign,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (subtitle.isNotEmpty()) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontFamily = if (isMonospaceSub) FontFamily.Monospace else FontFamily.Default,
                color = secondaryTextColor,
                textAlign = textAlign,
                maxLines = if (isCompact) 1 else if (isTallOrLarge) 4 else 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun CustomCardEditorScreen(slotId: String) {
    val navigator = LocalNavigator.current
    val repo = remember { SettingsRepositoryImpl() }
    val existingCards = remember(slotId) { HomeCardLayout.decode(repo.homeCardsLayout) }
    val existingSpecs = remember(slotId) { CustomHomeCardsCodec.decode(repo.homeCustomCardsJson) }
    val existingSpec = existingSpecs[slotId]
    val existingEntry = existingCards.firstOrNull { it.type.id == slotId }

    var title by remember(slotId) { mutableStateOf(existingSpec?.title ?: "") }
    var subtitle by remember(slotId) { mutableStateOf(existingSpec?.subtitle ?: "") }
    var style by remember(slotId) { mutableStateOf(existingSpec?.style ?: CustomCardStyle.GLASS) }
    var layout by remember(slotId) { mutableStateOf(existingSpec?.layout ?: CustomCardLayout.VERTICAL) }
    var align by remember(slotId) { mutableStateOf(existingSpec?.align ?: CustomCardAlign.START) }
    var iconId by remember(slotId) { mutableStateOf(existingSpec?.iconId ?: "terminal") }
    var accentArgb by remember(slotId) { mutableStateOf(existingSpec?.accentArgb) }
    var size by remember(slotId) { mutableStateOf(existingEntry?.size ?: HomeCardSize.COMPACT) }
    var insertAtTop by remember(slotId) { mutableStateOf(false) }
    var action by remember(slotId) { mutableStateOf(existingSpec?.action ?: CustomCardAction.NONE) }
    var shellCmd by remember(slotId) { mutableStateOf(existingSpec?.shellCommand ?: "") }

    val previewSpec = CustomHomeCardSpec(
        slotId = slotId,
        title = title.ifBlank { stringResource(R.string.home_card_custom) },
        subtitle = subtitle.ifBlank {
            if (action == CustomCardAction.RUN_SHELL) stringResource(R.string.home_custom_tap_to_run)
            else stringResource(R.string.home_card_custom_summary)
        },
        style = style,
        layout = layout,
        align = align,
        iconId = iconId,
        accentArgb = accentArgb,
        action = action,
        shellCommand = shellCmd,
    )

    val canSave = title.isNotBlank() && (action != CustomCardAction.RUN_SHELL || shellCmd.isNotBlank())

    fun saveAndClose() {
        val cardType = HomeCardType.fromId(slotId) ?: return
        val finalSpec = CustomHomeCardSpec(
            slotId = slotId,
            title = title.trim(),
            subtitle = subtitle.trim(),
            style = style,
            layout = layout,
            align = align,
            iconId = iconId,
            accentArgb = accentArgb,
            action = action,
            shellCommand = shellCmd.trim(),
        )
        val nextSpecs = existingSpecs.toMutableMap().apply { put(slotId, finalSpec) }
        repo.homeCustomCardsJson = CustomHomeCardsCodec.encode(nextSpecs)
        val nextCards = HomeCardLayout.addWithSize(existingCards, cardType, size, insertAtTop = insertAtTop)
        repo.homeCardsLayout = HomeCardLayout.encode(nextCards)
        navigator.pop()
    }

    val enableBlur = LocalEnableBlur.current
    val backdrop = rememberBlurBackdrop(enableBlur)
    val blurActive = backdrop != null
    val barColor = if (blurActive || LocalCustomBgActive.current) Color.Transparent else colorScheme.backgroundWithCard
    val scrollBehavior = COUIScrollBehavior()

    Scaffold(
        containerColor = pageContainerColor(),
        topBar = {
            BlurredBar(backdrop = backdrop, scrollBehavior = scrollBehavior) {
                TopAppBar(
                    color = barColor,
                    title = stringResource(
                        if (existingSpec != null) R.string.home_custom_edit_title
                        else R.string.home_custom_create_title
                    ),
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(
                                imageVector = COUIIcons.Back,
                                contentDescription = stringResource(android.R.string.cancel),
                                tint = colorScheme.labelPrimary,
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { if (canSave) saveAndClose() },
                            enabled = canSave,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = stringResource(R.string.confirm),
                                tint = if (canSave) colorScheme.primary else colorScheme.labelTertiary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    },
                    scrollBehavior = scrollBehavior,
                    showDivider = false,
                )
            }
        },
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout).only(WindowInsetsSides.Horizontal),
    ) { innerPadding ->
        val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        val contentMod = if (backdrop != null) {
            Modifier.fillMaxSize().layerBackdrop(backdrop)
        } else {
            Modifier.fillMaxSize()
        }

        LazyColumn(
            modifier = contentMod
                .scrollEndHaptic()
                .overScrollVertical()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = PaddingValues(
                start = 12.dp,
                end = 12.dp,
                top = innerPadding.calculateTopPadding() + 8.dp,
                bottom = navBottom + 28.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Live WYSIWYG Preview
            item(key = "preview") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    SectionLabel(stringResource(R.string.home_custom_preview))
                    Spacer(Modifier.height(8.dp))
                    val previewModifier = when (size) {
                        HomeCardSize.COMPACT -> Modifier.fillMaxWidth(0.5f).height(104.dp)
                        HomeCardSize.TALL_SQUARE -> Modifier.fillMaxWidth(0.5f).height(220.dp)
                        HomeCardSize.WIDE -> Modifier.fillMaxWidth().height(108.dp)
                        HomeCardSize.LARGE -> Modifier.fillMaxWidth().height(220.dp)
                    }
                    Box(modifier = previewModifier) {
                        CustomHomeCardRenderer(
                            spec = previewSpec,
                            size = size,
                            shellOutput = null,
                            actions = HomeActions(onInstallClick = {}, onOpenUrl = {}),
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }

            // Text Content
            item(key = "text_card") {
                Card(
                    modifier = Modifier.fillMaxWidth().glassCardModifier(),
                    colors = glassCardColors(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        TextField(
                            value = title,
                            onValueChange = { title = it },
                            label = stringResource(R.string.home_custom_field_title),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        TextField(
                            value = subtitle,
                            onValueChange = { subtitle = it },
                            label = stringResource(R.string.home_custom_field_subtitle),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            // Appearance: Style, Layout, Alignment, Color, Icon
            item(key = "appearance_card") {
                Card(
                    modifier = Modifier.fillMaxWidth().glassCardModifier(),
                    colors = glassCardColors(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SectionLabel(stringResource(R.string.home_custom_field_style))
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(
                                CustomCardStyle.GLASS to R.string.home_custom_style_glass,
                                CustomCardStyle.ACCENT_HERO to R.string.home_custom_style_hero,
                                CustomCardStyle.METRIC to R.string.home_custom_style_metric,
                                CustomCardStyle.MINIMAL to R.string.home_custom_style_minimal,
                            ).forEach { (item, res) ->
                                ChoiceChip(stringResource(res), style == item) { style = item }
                            }
                        }

                        SectionLabel(stringResource(R.string.home_custom_field_layout))
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(
                                CustomCardLayout.VERTICAL to R.string.home_custom_layout_vertical,
                                CustomCardLayout.HORIZONTAL to R.string.home_custom_layout_horizontal,
                                CustomCardLayout.CENTERED to R.string.home_custom_layout_centered,
                                CustomCardLayout.BADGE_CORNER to R.string.home_custom_layout_corner,
                            ).forEach { (item, res) ->
                                ChoiceChip(stringResource(res), layout == item) { layout = item }
                            }
                        }

                        SectionLabel(stringResource(R.string.home_custom_field_align))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(
                                CustomCardAlign.START to R.string.home_custom_align_start,
                                CustomCardAlign.CENTER to R.string.home_custom_align_center,
                                CustomCardAlign.END to R.string.home_custom_align_end,
                            ).forEach { (item, res) ->
                                ChoiceChip(stringResource(res), align == item) { align = item }
                            }
                        }

                        SectionLabel(stringResource(R.string.home_custom_field_icon))
                        val iconBoxShape = remember { SquircleShape(10.dp) }
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            customIconOptions.forEach { (id, vec) ->
                                val selected = iconId == id
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(
                                            if (selected) colorScheme.primary.copy(alpha = 0.18f)
                                            else colorScheme.surface,
                                            iconBoxShape,
                                        )
                                        .border(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) colorScheme.primary else colorScheme.divider,
                                            shape = iconBoxShape,
                                        )
                                        .clip(iconBoxShape)
                                        .clickable { iconId = id },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = vec,
                                        contentDescription = id,
                                        tint = if (selected) colorScheme.primary else colorScheme.labelSecondary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Size & Placement + Action
            item(key = "behavior_card") {
                Card(
                    modifier = Modifier.fillMaxWidth().glassCardModifier(),
                    colors = glassCardColors(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SectionLabel(stringResource(R.string.home_custom_field_size))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            HomeCardSize.entries.forEach { s ->
                                ChoiceChip(s.badgeLabel, size == s) { size = s }
                            }
                        }

                        if (existingEntry == null) {
                            SectionLabel(stringResource(R.string.home_custom_field_position))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                ChoiceChip(stringResource(R.string.home_custom_pos_bottom), !insertAtTop) {
                                    insertAtTop = false
                                }
                                ChoiceChip(stringResource(R.string.home_custom_pos_top), insertAtTop) {
                                    insertAtTop = true
                                }
                            }
                        }

                        SectionLabel(stringResource(R.string.home_custom_field_action))
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(
                                CustomCardAction.NONE to R.string.home_custom_action_none,
                                CustomCardAction.RUN_SHELL to R.string.home_custom_action_shell,
                                CustomCardAction.OPEN_STEALTH to R.string.stealth_title,
                                CustomCardAction.OPEN_LAB to R.string.lab_title,
                                CustomCardAction.OPEN_BACKUP to R.string.partition_backup_title,
                                CustomCardAction.OPEN_SULOG to R.string.settings_sulog,
                            ).forEach { (act, labelRes) ->
                                ChoiceChip(stringResource(labelRes), action == act) { action = act }
                            }
                        }

                        if (action == CustomCardAction.RUN_SHELL) {
                            TextField(
                                value = shellCmd,
                                onValueChange = { shellCmd = it },
                                label = stringResource(R.string.home_custom_field_shell),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            item(key = "save_button") {
                Button(
                    onClick = { if (canSave) saveAndClose() },
                    enabled = canSave,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    minHeight = 0.dp,
                    material = ButtonMaterial.Auto,
                    pressScaleEnabled = true,
                    colors = ButtonDefaults.buttonColorsPrimary(),
                ) {
                    Text(
                        text = stringResource(
                            if (existingSpec != null) R.string.home_custom_save_changes
                            else R.string.home_custom_add_to_home
                        ),
                        fontSize = 16.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = COUITheme.textStyles.bodyS,
        fontWeight = FontWeight.Medium,
        color = colorScheme.labelSecondary,
    )
}

@Composable
private fun ChoiceChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val chipShape = remember { SquircleShape(10.dp) }
    Box(
        modifier = Modifier
            .background(if (selected) colorScheme.primary.copy(alpha = 0.16f) else colorScheme.surface, chipShape)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) colorScheme.primary else colorScheme.divider,
                shape = chipShape,
            )
            .clip(chipShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
    ) {
        Text(
            text = text,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) colorScheme.primary else colorScheme.labelPrimary,
        )
    }
}
