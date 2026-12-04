package me.weishu.kernelsu.ui.screen.colorpalette

import android.annotation.SuppressLint
import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuOpen
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.BlurCircular
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.BorderOuter
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Opacity
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.CallToAction
import androidx.compose.material.icons.rounded.Colorize
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DesignServices
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlin.math.roundToInt
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.rememberDynamicColorScheme
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.repository.LauncherIcon
import me.weishu.kernelsu.ui.component.bottombar.useNavigationRail
import me.weishu.kernelsu.ui.component.coui.CardRowDivider
import me.weishu.kernelsu.ui.component.miuix.ScaleDialog
import me.weishu.kernelsu.ui.theme.LocalEnableBlur
import me.weishu.kernelsu.ui.theme.keyColorOptions
import me.weishu.kernelsu.ui.util.BlurredBar
import me.weishu.kernelsu.ui.util.LocalCustomBgActive
import me.weishu.kernelsu.ui.util.LocalCustomBgLivePreview
import me.weishu.kernelsu.ui.util.glassCardColors
import me.weishu.kernelsu.ui.util.glassCardModifier
import me.weishu.kernelsu.ui.util.pageContainerColor
import me.weishu.kernelsu.ui.util.rememberBlurBackdrop
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.Slider
import io.github.suqi8.coui.kmp.basic.SliderDefaults
import io.github.suqi8.coui.kmp.basic.TabRow
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Back
import io.github.suqi8.coui.kmp.preference.ArrowPreference
import io.github.suqi8.coui.kmp.preference.OverlayDropdownPreference
import io.github.suqi8.coui.kmp.preference.SwitchPreference
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme
import io.github.suqi8.coui.kmp.utils.overScrollVertical
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic

@Composable
fun ColorPaletteScreenCoui(
    state: ColorPaletteUiState,
    actions: ColorPaletteScreenActions,
) {
    val scrollBehavior = COUIScrollBehavior()
    val enableBlurState = LocalEnableBlur.current
    val backdrop = rememberBlurBackdrop(enableBlurState)
    val blurActive = backdrop != null
    val customBgActive = LocalCustomBgActive.current
    val barColor = if (blurActive || customBgActive) Color.Transparent else colorScheme.backgroundWithCard
    val uiState = state.uiState
    val currentColorMode = state.currentColorMode
    val isDark = currentColorMode.isDark || currentColorMode.isSystem && isSystemInDarkTheme()

    Scaffold(
        containerColor = pageContainerColor(),
        topBar = {
            // Same bar as the other pages: handing the scroll behaviour to BlurredBar is what makes
            // it fade and grow its light band as the content scrolls under it.
            BlurredBar(backdrop = backdrop, scrollBehavior = scrollBehavior) {
                TopAppBar(
                    color = barColor,
                    title = stringResource(R.string.settings_theme),
                    navigationIcon = {
                        IconButton(
                            onClick = actions.onBack
                        ) {
                            val layoutDirection = LocalLayoutDirection.current
                            Icon(
                                modifier = Modifier.graphicsLayer {
                                    if (layoutDirection == LayoutDirection.Rtl) scaleX = -1f
                                },
                                imageVector = COUIIcons.Back,
                                contentDescription = null,
                                tint = colorScheme.labelPrimary
                            )
                        }
                    },
                    scrollBehavior = scrollBehavior,
                    // No rule under the title, like every other page.
                    showDivider = false,
                )
            }
        },
        popupHost = { },
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout).only(WindowInsetsSides.Horizontal)
    ) { innerPadding ->
        val showScaleDialog = rememberSaveable { mutableStateOf(false) }
        val livePreview = LocalCustomBgLivePreview.current
        // While any slider is being dragged, lock vertical list scrolling so vertical jitter
        // never steals a horizontal thumb drag.
        var sliderActive by remember { mutableStateOf(false) }
        DisposableEffect(Unit) {
            onDispose {
                livePreview?.dimOverride = null
                livePreview?.cardOpacityOverride = null
                livePreview?.cardBlurRadiusOverride = null
                livePreview?.tabBarOpacityOverride = null
                livePreview?.tabBarBlurRadiusOverride = null
            }
        }

        Box(modifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxHeight()
                    .scrollEndHaptic()
                    .overScrollVertical()
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .padding(horizontal = 12.dp),
                contentPadding = innerPadding,
                userScrollEnabled = !sliderActive,
                overscrollEffect = null,
            ) {
                item {
                    Spacer(modifier = Modifier.height(32.dp))
                    ThemePreviewCardCoui(
                        keyColor = uiState.keyColor,
                        isDark = isDark,
                        miuixMonet = uiState.miuixMonet,
                        enableFloatingBottomBar = uiState.enableFloatingBottomBar,
                        enableFloatingBottomBarBlur = uiState.enableFloatingBottomBarBlur,
                        paletteStyle = state.currentPaletteStyle,
                        colorSpec = state.currentColorSpec,
                    )
                    Spacer(modifier = Modifier.height(72.dp))

                    val themeItems = listOf(
                        stringResource(id = R.string.settings_theme_mode_system),
                        stringResource(id = R.string.settings_theme_mode_light),
                        stringResource(id = R.string.settings_theme_mode_dark),
                    )
                    TabRow(
                        tabs = themeItems,
                        selectedTabIndex = (if (uiState.themeMode >= 3) uiState.themeMode - 3 else uiState.themeMode).coerceIn(0, 2),
                        onTabSelected = { index ->
                            actions.onSetThemeMode(index)
                        },
                    )

                    Card(
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .fillMaxWidth()
                            .glassCardModifier(),
                        colors = glassCardColors(),
                    ) {
                        SwitchPreference(
                            title = stringResource(id = R.string.settings_monet),
                            startAction = {
                                Icon(
                                    Icons.Rounded.Wallpaper,
                                    modifier = Modifier.padding(end = 6.dp),
                                    contentDescription = stringResource(id = R.string.settings_monet),
                                    tint = colorScheme.labelPrimary
                                )
                            },
                            checked = uiState.miuixMonet,
                            onCheckedChange = {
                                actions.onSetMiuixMonet(it)
                            }
                        )

                        // Rows inside a card are separated by the same hairline the settings page
                        // uses, so a card reads as one group of rows rather than a stack of blocks.
                        if (uiState.miuixMonet) {
                            CardRowDivider()
                        }

                        AnimatedVisibility(
                            visible = uiState.miuixMonet
                        ) {
                            Column {
                                val colorItems = listOf(
                                    stringResource(id = R.string.settings_key_color_default),
                                    stringResource(id = R.string.color_red),
                                    stringResource(id = R.string.color_pink),
                                    stringResource(id = R.string.color_purple),
                                    stringResource(id = R.string.color_deep_purple),
                                    stringResource(id = R.string.color_indigo),
                                    stringResource(id = R.string.color_blue),
                                    stringResource(id = R.string.color_cyan),
                                    stringResource(id = R.string.color_teal),
                                    stringResource(id = R.string.color_green),
                                    stringResource(id = R.string.color_yellow),
                                    stringResource(id = R.string.color_amber),
                                    stringResource(id = R.string.color_orange),
                                    stringResource(id = R.string.color_brown),
                                    stringResource(id = R.string.color_blue_grey),
                                    stringResource(id = R.string.color_sakura),
                                )
                                val colorValues = listOf(0) + keyColorOptions
                                OverlayDropdownPreference(
                                    title = stringResource(id = R.string.settings_key_color),
                                    items = colorItems,
                                    startAction = {
                                        Icon(
                                            Icons.Rounded.Colorize,
                                            modifier = Modifier.padding(end = 6.dp),
                                            contentDescription = stringResource(id = R.string.settings_key_color),
                                            tint = colorScheme.labelPrimary
                                        )
                                    },
                                    selectedIndex = colorValues.indexOf(uiState.keyColor).takeIf { it >= 0 } ?: 0,
                                    onSelectedIndexChange = { index ->
                                        actions.onSetKeyColor(colorValues[index])
                                    }
                                )

                                AnimatedVisibility(
                                    visible = uiState.keyColor != 0
                                ) {
                                    Column {
                                        val styles = PaletteStyle.entries
                                        OverlayDropdownPreference(
                                            title = stringResource(R.string.settings_color_style),
                                            startAction = {
                                                Icon(
                                                    Icons.Rounded.Style,
                                                    modifier = Modifier.padding(end = 6.dp),
                                                    contentDescription = stringResource(id = R.string.settings_color_style),
                                                    tint = colorScheme.labelPrimary
                                                )
                                            },
                                            items = styles.map { it.name },
                                            selectedIndex = styles.indexOfFirst { it.name == uiState.colorStyle }.coerceAtLeast(0),
                                            onSelectedIndexChange = { index ->
                                                actions.onSetColorStyle(styles[index].name)
                                            }
                                        )

                                        val specs = ColorSpec.SpecVersion.entries
                                        OverlayDropdownPreference(
                                            title = stringResource(R.string.settings_color_spec),
                                            startAction = {
                                                Icon(
                                                    Icons.Rounded.DesignServices,
                                                    modifier = Modifier.padding(end = 6.dp),
                                                    contentDescription = stringResource(id = R.string.settings_color_spec),
                                                    tint = colorScheme.labelPrimary
                                                )
                                            },
                                            items = specs.map { it.name },
                                            selectedIndex = specs.indexOfFirst { it.name == uiState.colorSpec }.coerceAtLeast(0),
                                            onSelectedIndexChange = { index ->
                                                actions.onSetColorSpec(specs[index].name)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Card(
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .fillMaxWidth()
                            .glassCardModifier(),
                        colors = glassCardColors(),
                    ) {
                        SwitchPreference(
                            title = stringResource(id = R.string.settings_custom_bg),
                            summary = stringResource(id = R.string.settings_custom_bg_summary),
                            startAction = {
                                Icon(
                                    Icons.Rounded.Image,
                                    modifier = Modifier.padding(end = 6.dp),
                                    contentDescription = stringResource(id = R.string.settings_custom_bg),
                                    tint = colorScheme.labelPrimary,
                                )
                            },
                            checked = uiState.customBackgroundEnabled,
                            onCheckedChange = actions.onSetCustomBackgroundEnabled,
                        )
                        AnimatedVisibility(visible = uiState.customBackgroundEnabled) {
                            Column {
                                CardRowDivider()
                                ArrowPreference(
                                    title = stringResource(id = R.string.settings_custom_bg_pick),
                                    summary = stringResource(
                                        id = if (uiState.hasCustomBackground) {
                                            R.string.settings_custom_bg_pick_selected
                                        } else {
                                            R.string.settings_custom_bg_pick_empty
                                        }
                                    ),
                                    startAction = {
                                        Icon(
                                            Icons.Rounded.PhotoLibrary,
                                            modifier = Modifier.padding(end = 6.dp),
                                            contentDescription = stringResource(id = R.string.settings_custom_bg_pick),
                                            tint = colorScheme.labelPrimary,
                                        )
                                    },
                                    onClick = actions.onPickCustomBackground,
                                )
                                if (uiState.hasCustomBackground) {
                                    CardRowDivider()
                                    var dimValue by remember { mutableFloatStateOf(uiState.customBackgroundDim) }
                                    var dimDragging by remember { mutableStateOf(false) }
                                    LaunchedEffect(uiState.customBackgroundDim) {
                                        if (!dimDragging) dimValue = uiState.customBackgroundDim
                                    }
                                    ArrowPreference(
                                        title = stringResource(id = R.string.settings_custom_bg_dim),
                                        summary = stringResource(id = R.string.settings_custom_bg_dim_summary),
                                        startAction = {
                                            Icon(
                                                Icons.Rounded.Brightness6,
                                                modifier = Modifier.padding(end = 6.dp),
                                                contentDescription = stringResource(id = R.string.settings_custom_bg_dim),
                                                tint = colorScheme.labelPrimary,
                                            )
                                        },
                                        endActions = {
                                            Text(
                                                text = "${(dimValue * 100).roundToInt()}%",
                                                color = colorScheme.labelSecondary,
                                            )
                                        },
                                        onClick = {},
                                        bottomAction = {
                                            Slider(
                                                modifier = Modifier.pointerInput(Unit) {
                                                    awaitEachGesture {
                                                        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                                        sliderActive = true
                                                        dimDragging = true
                                                        try {
                                                            do {
                                                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                                            } while (event.changes.any { it.pressed })
                                                        } finally {
                                                            sliderActive = false
                                                            dimDragging = false
                                                        }
                                                    }
                                                },
                                                value = dimValue,
                                                onValueChange = {
                                                    dimValue = it
                                                    livePreview?.dimOverride = it
                                                },
                                                onValueChangeFinished = {
                                                    livePreview?.dimOverride = null
                                                    actions.onSetCustomBackgroundDim(dimValue)
                                                },
                                                valueRange = 0f..0.75f,
                                                showKeyPoints = false,
                                                hapticEffect = SliderDefaults.SliderHapticEffect.None,
                                            )
                                        },
                                    )
                                    CardRowDivider()
                                    var cardOpacityValue by remember { mutableFloatStateOf(uiState.customBackgroundCardOpacity) }
                                    var cardOpacityDragging by remember { mutableStateOf(false) }
                                    LaunchedEffect(uiState.customBackgroundCardOpacity) {
                                        if (!cardOpacityDragging) cardOpacityValue = uiState.customBackgroundCardOpacity
                                    }
                                    ArrowPreference(
                                        title = stringResource(id = R.string.settings_custom_bg_card_opacity),
                                        summary = stringResource(id = R.string.settings_custom_bg_card_opacity_summary),
                                        startAction = {
                                            Icon(
                                                Icons.Rounded.Opacity,
                                                modifier = Modifier.padding(end = 6.dp),
                                                contentDescription = stringResource(id = R.string.settings_custom_bg_card_opacity),
                                                tint = colorScheme.labelPrimary,
                                            )
                                        },
                                        endActions = {
                                            Text(
                                                text = "${(cardOpacityValue * 100).roundToInt()}%",
                                                color = colorScheme.labelSecondary,
                                            )
                                        },
                                        onClick = {},
                                        bottomAction = {
                                            Slider(
                                                modifier = Modifier.pointerInput(Unit) {
                                                    awaitEachGesture {
                                                        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                                        sliderActive = true
                                                        cardOpacityDragging = true
                                                        try {
                                                            do {
                                                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                                            } while (event.changes.any { it.pressed })
                                                        } finally {
                                                            sliderActive = false
                                                            cardOpacityDragging = false
                                                        }
                                                    }
                                                },
                                                value = cardOpacityValue,
                                                onValueChange = {
                                                    cardOpacityValue = it
                                                    livePreview?.cardOpacityOverride = it
                                                },
                                                onValueChangeFinished = {
                                                    livePreview?.cardOpacityOverride = null
                                                    actions.onSetCustomBackgroundCardOpacity(cardOpacityValue)
                                                },
                                                valueRange = 0.10f..0.95f,
                                                showKeyPoints = false,
                                                hapticEffect = SliderDefaults.SliderHapticEffect.None,
                                            )
                                        },
                                    )
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        CardRowDivider()
                                        SwitchPreference(
                                            title = stringResource(id = R.string.settings_custom_bg_card_blur),
                                            summary = stringResource(id = R.string.settings_custom_bg_card_blur_summary),
                                            startAction = {
                                                Icon(
                                                    Icons.Rounded.BlurCircular,
                                                    modifier = Modifier.padding(end = 6.dp),
                                                    contentDescription = stringResource(id = R.string.settings_custom_bg_card_blur),
                                                    tint = colorScheme.labelPrimary,
                                                )
                                            },
                                            checked = uiState.customBackgroundCardBlur,
                                            onCheckedChange = actions.onSetCustomBackgroundCardBlur,
                                        )
                                        AnimatedVisibility(visible = uiState.customBackgroundCardBlur) {
                                            Column {
                                                CardRowDivider()
                                                var blurRadiusValue by remember {
                                                    mutableFloatStateOf(uiState.customBackgroundCardBlurRadius)
                                                }
                                                var blurRadiusDragging by remember { mutableStateOf(false) }
                                                LaunchedEffect(uiState.customBackgroundCardBlurRadius) {
                                                    if (!blurRadiusDragging) blurRadiusValue = uiState.customBackgroundCardBlurRadius
                                                }
                                                ArrowPreference(
                                                    title = stringResource(id = R.string.settings_custom_bg_card_blur_radius),
                                                    summary = stringResource(id = R.string.settings_custom_bg_card_blur_radius_summary),
                                                    startAction = {
                                                        Icon(
                                                            Icons.Rounded.BlurOn,
                                                            modifier = Modifier.padding(end = 6.dp),
                                                            contentDescription = stringResource(id = R.string.settings_custom_bg_card_blur_radius),
                                                            tint = colorScheme.labelPrimary,
                                                        )
                                                    },
                                                    endActions = {
                                                        Text(
                                                            text = "${blurRadiusValue.roundToInt()}",
                                                            color = colorScheme.labelSecondary,
                                                        )
                                                    },
                                                    onClick = {},
                                                    bottomAction = {
                                                        Slider(
                                                            modifier = Modifier.pointerInput(Unit) {
                                                                awaitEachGesture {
                                                                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                                                    sliderActive = true
                                                                    blurRadiusDragging = true
                                                                    try {
                                                                        do {
                                                                            val event = awaitPointerEvent(PointerEventPass.Initial)
                                                                        } while (event.changes.any { it.pressed })
                                                                    } finally {
                                                                        sliderActive = false
                                                                        blurRadiusDragging = false
                                                                    }
                                                                }
                                                            },
                                                            value = blurRadiusValue,
                                                            onValueChange = {
                                                                blurRadiusValue = it
                                                                livePreview?.cardBlurRadiusOverride = it
                                                            },
                                                            onValueChangeFinished = {
                                                                livePreview?.cardBlurRadiusOverride = null
                                                                actions.onSetCustomBackgroundCardBlurRadius(blurRadiusValue)
                                                            },
                                                            valueRange = 10f..90f,
                                                            showKeyPoints = false,
                                                            hapticEffect = SliderDefaults.SliderHapticEffect.None,
                                                        )
                                                    },
                                                )
                                            }
                                        }
                                    }
                                    CardRowDivider()
                                    SwitchPreference(
                                        title = stringResource(id = R.string.settings_custom_bg_card_border),
                                        summary = stringResource(id = R.string.settings_custom_bg_card_border_summary),
                                        startAction = {
                                            Icon(
                                                Icons.Rounded.BorderOuter,
                                                modifier = Modifier.padding(end = 6.dp),
                                                contentDescription = stringResource(id = R.string.settings_custom_bg_card_border),
                                                tint = colorScheme.labelPrimary,
                                            )
                                        },
                                        checked = uiState.customBackgroundCardBorder,
                                        onCheckedChange = actions.onSetCustomBackgroundCardBorder,
                                    )
                                    CardRowDivider()
                                    ArrowPreference(
                                        title = stringResource(id = R.string.settings_custom_bg_clear),
                                        startAction = {
                                            Icon(
                                                Icons.Rounded.DeleteOutline,
                                                modifier = Modifier.padding(end = 6.dp),
                                                contentDescription = stringResource(id = R.string.settings_custom_bg_clear),
                                                tint = colorScheme.error,
                                            )
                                        },
                                        onClick = actions.onClearCustomBackground,
                                    )
                                }
                            }
                        }
                    }

                    // Hero (Working) Card Custom Background
                    Card(
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .fillMaxWidth()
                            .glassCardModifier(),
                        colors = glassCardColors(),
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            SwitchPreference(
                                title = stringResource(id = R.string.settings_hero_bg),
                                summary = stringResource(id = R.string.settings_hero_bg_summary),
                                startAction = {
                                    Icon(
                                        Icons.Rounded.Image,
                                        modifier = Modifier.padding(end = 6.dp),
                                        contentDescription = stringResource(id = R.string.settings_hero_bg),
                                        tint = colorScheme.labelPrimary,
                                    )
                                },
                                checked = uiState.heroBgEnabled && uiState.hasHeroBg,
                                onCheckedChange = actions.onSetHeroBgEnabled,
                            )
                            if (uiState.hasHeroBg) {
                                CardRowDivider()
                                var heroDimSlider by remember(uiState.heroBgDim) { mutableFloatStateOf(uiState.heroBgDim) }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = stringResource(id = R.string.settings_hero_bg_dim),
                                            style = COUITheme.textStyles.bodyM,
                                            color = colorScheme.labelPrimary,
                                        )
                                        Text(
                                            text = "${(heroDimSlider * 100).roundToInt()}%",
                                            style = COUITheme.textStyles.bodyS,
                                            color = colorScheme.labelSecondary,
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Slider(
                                        value = heroDimSlider,
                                        onValueChange = { next ->
                                            heroDimSlider = next
                                            livePreview?.heroBgDimOverride = next
                                        },
                                        onValueChangeFinished = {
                                            livePreview?.heroBgDimOverride = null
                                            actions.onSetHeroBgDim(heroDimSlider)
                                        },
                                        valueRange = 0f..0.75f,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                                CardRowDivider()
                                ArrowPreference(
                                    title = stringResource(id = R.string.settings_hero_bg_clear),
                                    onClick = actions.onClearHeroBg,
                                )
                            }
                        }
                    }

                    Card(
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .fillMaxWidth()
                            .glassCardModifier(),
                        colors = glassCardColors(),
                    ) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            SwitchPreference(
                                title = stringResource(id = R.string.settings_enable_blur),
                                summary = stringResource(id = R.string.settings_enable_blur_summary),
                                startAction = {
                                    Icon(
                                        Icons.Rounded.BlurOn,
                                        modifier = Modifier.padding(end = 6.dp),
                                        contentDescription = stringResource(id = R.string.settings_enable_blur),
                                        tint = colorScheme.labelPrimary
                                    )
                                },
                                checked = uiState.enableBlur,
                                onCheckedChange = {
                                    actions.onSetEnableBlur(it)
                                }
                            )
                        }
                        CardRowDivider()
                        SwitchPreference(
                            title = stringResource(id = R.string.settings_navigation_badge),
                            summary = stringResource(id = R.string.settings_navigation_badge_summary),
                            startAction = {
                                Icon(
                                    Icons.Rounded.Pin,
                                    modifier = Modifier.padding(end = 6.dp),
                                    contentDescription = stringResource(id = R.string.settings_navigation_badge),
                                    tint = colorScheme.labelPrimary
                                )
                            },
                            checked = uiState.enableNavigationBadge,
                            onCheckedChange = {
                                actions.onSetEnableNavigationBadge(it)
                            }
                        )
                        CardRowDivider()
                        var tabOpacityValue by remember { mutableFloatStateOf(uiState.tabBarOpacity) }
                        var tabOpacityDragging by remember { mutableStateOf(false) }
                        LaunchedEffect(uiState.tabBarOpacity) {
                            if (!tabOpacityDragging) tabOpacityValue = uiState.tabBarOpacity
                        }
                        ArrowPreference(
                            title = stringResource(id = R.string.settings_tab_bar_opacity),
                            summary = stringResource(id = R.string.settings_tab_bar_opacity_summary),
                            startAction = {
                                Icon(
                                    Icons.Rounded.Opacity,
                                    modifier = Modifier.padding(end = 6.dp),
                                    contentDescription = stringResource(id = R.string.settings_tab_bar_opacity),
                                    tint = colorScheme.labelPrimary,
                                )
                            },
                            endActions = {
                                Text(
                                    text = "${(tabOpacityValue * 100).roundToInt()}%",
                                    color = colorScheme.labelSecondary,
                                )
                            },
                            onClick = {},
                            bottomAction = {
                                Slider(
                                    modifier = Modifier.pointerInput(Unit) {
                                        awaitEachGesture {
                                            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                            sliderActive = true
                                            tabOpacityDragging = true
                                            try {
                                                do {
                                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                                } while (event.changes.any { it.pressed })
                                            } finally {
                                                sliderActive = false
                                                tabOpacityDragging = false
                                            }
                                        }
                                    },
                                    value = tabOpacityValue,
                                    onValueChange = {
                                        tabOpacityValue = it
                                        livePreview?.tabBarOpacityOverride = it
                                    },
                                    onValueChangeFinished = {
                                        livePreview?.tabBarOpacityOverride = null
                                        actions.onSetTabBarOpacity(tabOpacityValue)
                                    },
                                    valueRange = 0.10f..1.0f,
                                    showKeyPoints = false,
                                    hapticEffect = SliderDefaults.SliderHapticEffect.None,
                                )
                            },
                        )
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            CardRowDivider()
                            var tabBlurValue by remember { mutableFloatStateOf(uiState.tabBarBlurRadius) }
                            var tabBlurDragging by remember { mutableStateOf(false) }
                            LaunchedEffect(uiState.tabBarBlurRadius) {
                                if (!tabBlurDragging) tabBlurValue = uiState.tabBarBlurRadius
                            }
                            ArrowPreference(
                                title = stringResource(id = R.string.settings_tab_bar_blur_radius),
                                summary = stringResource(id = R.string.settings_tab_bar_blur_radius_summary),
                                startAction = {
                                    Icon(
                                        Icons.Rounded.BlurCircular,
                                        modifier = Modifier.padding(end = 6.dp),
                                        contentDescription = stringResource(id = R.string.settings_tab_bar_blur_radius),
                                        tint = colorScheme.labelPrimary,
                                    )
                                },
                                endActions = {
                                    Text(
                                        text = "${tabBlurValue.roundToInt()}",
                                        color = colorScheme.labelSecondary,
                                    )
                                },
                                onClick = {},
                                bottomAction = {
                                    Slider(
                                        modifier = Modifier.pointerInput(Unit) {
                                            awaitEachGesture {
                                                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                                sliderActive = true
                                                tabBlurDragging = true
                                                try {
                                                    do {
                                                        val event = awaitPointerEvent(PointerEventPass.Initial)
                                                    } while (event.changes.any { it.pressed })
                                                } finally {
                                                    sliderActive = false
                                                    tabBlurDragging = false
                                                }
                                            }
                                        },
                                        value = tabBlurValue,
                                        onValueChange = {
                                            tabBlurValue = it
                                            livePreview?.tabBarBlurRadiusOverride = it
                                        },
                                        onValueChangeFinished = {
                                            livePreview?.tabBarBlurRadiusOverride = null
                                            actions.onSetTabBarBlurRadius(tabBlurValue)
                                        },
                                        valueRange = 0f..80f,
                                        showKeyPoints = false,
                                        hapticEffect = SliderDefaults.SliderHapticEffect.None,
                                    )
                                },
                            )
                        }
                    }

                    Card(
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .fillMaxWidth()
                            .glassCardModifier(),
                        colors = glassCardColors(),
                    ) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                            SwitchPreference(
                                title = stringResource(id = R.string.settings_enable_predictive_back),
                                summary = stringResource(id = R.string.settings_enable_predictive_back_summary),
                                startAction = {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.MenuOpen,
                                        modifier = Modifier.padding(end = 6.dp),
                                        contentDescription = stringResource(id = R.string.settings_enable_predictive_back),
                                        tint = colorScheme.labelPrimary
                                    )
                                },
                                checked = uiState.enablePredictiveBack,
                                onCheckedChange = {
                                    actions.onSetEnablePredictiveBack(it)
                                }
                            )
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                            CardRowDivider()
                        }
                        SwitchPreference(
                            title = stringResource(id = R.string.settings_enable_swipe_dismiss),
                            summary = stringResource(id = R.string.settings_enable_swipe_dismiss_summary),
                            startAction = {
                                Icon(
                                    Icons.Rounded.Swipe,
                                    modifier = Modifier.padding(end = 6.dp),
                                    contentDescription = stringResource(id = R.string.settings_enable_swipe_dismiss),
                                    tint = colorScheme.labelPrimary,
                                )
                            },
                            checked = uiState.enableSwipeDismiss,
                            onCheckedChange = actions.onSetEnableSwipeDismiss,
                        )
                        CardRowDivider()
                        OverlayDropdownPreference(
                            title = stringResource(id = R.string.settings_pager_gesture_mode),
                            items = listOf(
                                stringResource(id = R.string.settings_pager_gesture_native),
                                stringResource(id = R.string.settings_pager_gesture_cross_axis),
                                stringResource(id = R.string.settings_pager_gesture_ios_like),
                            ),
                            startAction = {
                                Icon(
                                    Icons.Rounded.ViewCarousel,
                                    modifier = Modifier.padding(end = 6.dp),
                                    contentDescription = stringResource(id = R.string.settings_pager_gesture_mode),
                                    tint = colorScheme.labelPrimary,
                                )
                            },
                            selectedIndex = uiState.pagerInterceptionMode.coerceIn(0, 2),
                            onSelectedIndexChange = actions.onSetPagerInterceptionMode,
                        )
                        CardRowDivider()

                        var sliderValue by remember(uiState.pageScale) { mutableFloatStateOf(uiState.pageScale) }
                        ArrowPreference(
                            title = stringResource(id = R.string.settings_page_scale),
                            summary = stringResource(id = R.string.settings_page_scale_summary),
                            startAction = {
                                Icon(
                                    Icons.Rounded.AspectRatio,
                                    modifier = Modifier.padding(end = 6.dp),
                                    contentDescription = stringResource(id = R.string.settings_page_scale),
                                    tint = colorScheme.labelPrimary
                                )
                            },
                            endActions = {
                                Text(
                                    text = "${(sliderValue * 100).toInt()}%",
                                    color = colorScheme.labelSecondary,
                                )
                            },
                            onClick = {
                                showScaleDialog.value = !showScaleDialog.value
                                sliderActive = showScaleDialog.value
                            },
                            holdDownState = showScaleDialog.value,
                            bottomAction = {
                                Slider(
                                    modifier = Modifier.pointerInput(Unit) {
                                        awaitEachGesture {
                                            // Lock the list on the DOWN, in the Initial pass so it lands
                                            // before the parent LazyColumn claims the gesture.
                                            //
                                            // Nothing is consumed here: consuming would starve the
                                            // Slider's own gesture detector, which is what made the thumb
                                            // impossible to drag. Disabling the scroll is enough on its
                                            // own, because userScrollEnabled is already keyed on
                                            // sliderActive.
                                            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                            sliderActive = true
                                            try {
                                                do {
                                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                                } while (event.changes.any { it.pressed })
                                            } finally {
                                                sliderActive = false
                                            }
                                        }
                                    },
                                    value = sliderValue,
                                    onValueChange = {
                                        sliderValue = it
                                        sliderActive = true
                                    },
                                    onValueChangeFinished = {
                                        actions.onSetPageScale(sliderValue)
                                        sliderActive = showScaleDialog.value
                                    },
                                    valueRange = 0.8f..1.1f,
                                    showKeyPoints = true,
                                    keyPoints = listOf(0.8f, 0.9f, 1f, 1.1f),
                                    magnetThreshold = 0.01f,
                                    hapticEffect = SliderDefaults.SliderHapticEffect.Step,
                                )
                            },
                        )
                        ScaleDialog(
                            show = showScaleDialog.value,
                            onDismissRequest = { showScaleDialog.value = false },
                            volumeState = { uiState.pageScale },
                            onVolumeChange = {
                                actions.onSetPageScale(it)
                            }
                        )
                        CardRowDivider()
                        // Sits directly under the page-scale row, per the request: the fingerprint
                        // mask is a display-privacy switch, not a gesture or theme choice.
                        SwitchPreference(
                            title = stringResource(id = R.string.settings_hide_fingerprint),
                            summary = stringResource(id = R.string.settings_hide_fingerprint_summary),
                            startAction = {
                                Icon(
                                    Icons.Rounded.VisibilityOff,
                                    modifier = Modifier.padding(end = 6.dp),
                                    contentDescription = stringResource(id = R.string.settings_hide_fingerprint),
                                    tint = colorScheme.labelPrimary
                                )
                            },
                            checked = uiState.hideFingerprint,
                            onCheckedChange = {
                                actions.onSetHideFingerprint(it)
                            }
                        )
                    }

                    Card(
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .fillMaxWidth()
                            .glassCardModifier(),
                        colors = glassCardColors(),
                    ) {
                        var linesValue by remember(uiState.moduleDescriptionMaxLines) { mutableIntStateOf(uiState.moduleDescriptionMaxLines) }
                        BasicComponent(
                            title = stringResource(id = R.string.settings_module_description_max_lines),
                            summary = stringResource(id = R.string.settings_module_description_max_lines_summary),
                            startAction = {
                                Icon(
                                    Icons.Rounded.Description,
                                    modifier = Modifier.padding(end = 6.dp),
                                    contentDescription = stringResource(id = R.string.settings_module_description_max_lines),
                                    tint = colorScheme.labelPrimary
                                )
                            },
                            endActions = {
                                Text(
                                    text = "$linesValue " + stringResource(R.string.unit_lines),
                                    color = colorScheme.labelSecondary,
                                )
                            },
                            bottomAction = {
                                Slider(
                                    modifier = Modifier.pointerInput(Unit) {
                                        awaitEachGesture {
                                            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                            sliderActive = true
                                            try {
                                                do {
                                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                                } while (event.changes.any { it.pressed })
                                            } finally {
                                                sliderActive = false
                                            }
                                        }
                                    },
                                    value = linesValue.toFloat(),
                                    onValueChange = {
                                        linesValue = it.roundToInt()
                                        sliderActive = true
                                    },
                                    onValueChangeFinished = {
                                        actions.onSetModuleDescriptionMaxLines(linesValue)
                                        sliderActive = false
                                    },
                                    valueRange = 1f..5f,
                                    showKeyPoints = true,
                                    keyPoints = listOf(1f, 2f, 3f, 4f, 5f),
                                    magnetThreshold = 0.25f,
                                    hapticEffect = SliderDefaults.SliderHapticEffect.Step,
                                )
                            },
                        )
                    }
                }
                item {
                    Spacer(
                        Modifier.height(
                            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
                                    WindowInsets.captionBar.asPaddingValues().calculateBottomPadding() +
                                    12.dp
                        )
                    )
                }
            }
        }
    }
}

@SuppressLint("ConfigurationScreenWidthHeight")
@Composable
private fun ThemePreviewCardCoui(
    keyColor: Int,
    isDark: Boolean,
    miuixMonet: Boolean,
    enableFloatingBottomBar: Boolean = false,
    enableFloatingBottomBarBlur: Boolean = false,
    paletteStyle: PaletteStyle = PaletteStyle.TonalSpot,
    colorSpec: ColorSpec.SpecVersion = ColorSpec.SpecVersion.SPEC_2021,
) {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.toFloat()
    val screenHeight = configuration.screenHeightDp.toFloat()
    val screenRatio = screenWidth / screenHeight
    val useRail = useNavigationRail(enableFloatingBottomBar)

    val seedColor = if (keyColor == 0) colorScheme.primary else Color(keyColor)
    val effectiveStyle = if (keyColor == 0) PaletteStyle.TonalSpot else paletteStyle
    val effectiveSpec = if (keyColor == 0) ColorSpec.SpecVersion.Default else colorSpec
    val dynamicCs = rememberDynamicColorScheme(
        seedColor = seedColor,
        isDark = isDark,
        style = effectiveStyle,
        specVersion = effectiveSpec,
    )

    val bgColor = if (miuixMonet) dynamicCs.background else colorScheme.backgroundWithCard
    val textColor = if (miuixMonet) dynamicCs.onSurface else colorScheme.labelPrimary
    val accentCardColor = when {
        miuixMonet -> dynamicCs.secondaryContainer
        isDark -> Color(0xFF1A3825)
        else -> Color(0xFFDFFAE4)
    }
    val cardColor = if (miuixMonet) dynamicCs.surfaceContainerHighest else colorScheme.card
    val navBarColor = if (miuixMonet) dynamicCs.surfaceContainer else colorScheme.backgroundWithCard
    val iconColor = if (miuixMonet) dynamicCs.primary else colorScheme.primary
    val navSelectedColor = colorScheme.labelPrimary
    val navUnselectedColor = colorScheme.labelPrimary.copy(alpha = 0.5f)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.4f)
                .aspectRatio(screenRatio)
                .clip(RoundedCornerShape(20.dp))
                .background(bgColor)
                .border(1.dp, colorScheme.outline, RoundedCornerShape(20.dp))
        ) {
            val content = @Composable {
                Column {
                    Row(
                        modifier = Modifier
                            .height(if (useRail) 36.dp else 48.dp)
                            .fillMaxWidth()
                            .padding(start = 12.dp, top = if (useRail) 12.dp else 24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(id = R.string.app_name),
                            fontSize = 12.sp,
                            color = textColor
                        )
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(45.dp)
                            .padding(horizontal = 8.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(accentCardColor)
                    )

                    BoxWithConstraints(modifier = Modifier.weight(1f)) {
                        val smallCardHeight = 12.dp
                        val smallCardCount = when {
                            maxHeight >= 96.dp -> 2
                            maxHeight >= 72.dp -> 1
                            else -> 0
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(cardColor)
                            )
                            repeat(smallCardCount) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(smallCardHeight)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(cardColor)
                                )
                            }
                        }
                    }
                }
            }

            if (useRail) {
                Row {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(30.dp)
                            .background(navBarColor),
                        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        repeat(4) {
                            Box(
                                modifier = Modifier
                                    .size(13.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(if (it == 0) navSelectedColor else navUnselectedColor)
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(0.5.dp)
                            .background(textColor.copy(alpha = 0.1f))
                    )
                    Box(modifier = Modifier.weight(1f)) { content() }
                }
            } else {
                content()
            }

            if (!useRail && enableFloatingBottomBar) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .height(28.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (enableFloatingBottomBarBlur) navBarColor.copy(alpha = 0.5f)
                                else navBarColor
                            )
                            .border(0.5.dp, textColor.copy(alpha = 0.1f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(4) {
                            Box(
                                modifier = Modifier
                                    .size(13.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(if (it == 0) iconColor else textColor)
                            )
                        }
                    }
                }
            } else if (!useRail) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(0.5.dp)
                            .background(textColor.copy(alpha = 0.1f))
                    )
                    Row(
                        modifier = Modifier
                            .height(36.dp)
                            .fillMaxWidth()
                            .background(navBarColor)
                            .padding(top = 2.dp, bottom = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(4) {
                            Box(
                                modifier = Modifier
                                    .size(15.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(if (it == 0) navSelectedColor else navUnselectedColor)
                            )
                        }
                    }
                }
            }
        }
    }
}
