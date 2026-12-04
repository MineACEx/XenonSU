package me.weishu.kernelsu.ui.screen.lab

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.add
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.ui.state.ToggleableState
import io.github.suqi8.coui.kmp.basic.Checkbox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.weishu.kernelsu.R
import io.github.suqi8.coui.kmp.basic.IconButton
import me.weishu.kernelsu.data.lab.FREE_MODEL_FLASH
import me.weishu.kernelsu.data.lab.FREE_MODEL_PRO
import me.weishu.kernelsu.data.lab.LabProtocol
import me.weishu.kernelsu.data.lab.LabProvider
import me.weishu.kernelsu.data.lab.LabThinking
import me.weishu.kernelsu.ui.component.coui.CardRowDivider
import me.weishu.kernelsu.ui.theme.LocalEnableBlur
import me.weishu.kernelsu.ui.util.BlurredBar
import me.weishu.kernelsu.ui.util.LocalCustomBgActive
import me.weishu.kernelsu.ui.util.pageContainerColor
import me.weishu.kernelsu.ui.util.glassCardColors
import me.weishu.kernelsu.ui.util.glassCardModifier
import me.weishu.kernelsu.ui.util.rememberBlurBackdrop
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.ButtonMaterial
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.FloatingNavigationBarDefaults
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Back
import io.github.suqi8.coui.kmp.preference.InputPreference
import io.github.suqi8.coui.kmp.preference.OverlayDropdownPreference
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme
import io.github.suqi8.coui.kmp.utils.overScrollVertical
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic

/**
 * Connection settings, one provider at a time.
 *
 * The provider list carries a mark, a name and — for the one in use — a tick in the accent colour.
 * The tick is not a state of the row: it is a single glyph that slides between rows, so switching
 * providers reads as one object moving rather than as one tick blinking out and another blinking on.
 *
 * A preset provider's endpoint is shown but not editable. It is part of what that provider is, and
 * a typo there produces an error message that blames the provider rather than the field.
 */
@Composable
fun LabSettingsScreenCoui(state: LabSettingsUiState, actions: LabSettingsActions) {
    val enableBlur = LocalEnableBlur.current
    val scrollBehavior = COUIScrollBehavior()
    val backdrop = rememberBlurBackdrop(enableBlur)
    val barColor = if (backdrop != null || LocalCustomBgActive.current) Color.Transparent else colorScheme.surface
    val isCustom = state.provider == LabProvider.Custom


    Scaffold(
        containerColor = pageContainerColor(),
        topBar = {
            BlurredBar(backdrop = backdrop, scrollBehavior = scrollBehavior) {
                TopAppBar(
                    color = barColor,
                    title = stringResource(R.string.lab_settings_title),
                    navigationIcon = {
                        IconButton(onClick = actions.onBack) {
                            val layoutDirection = LocalLayoutDirection.current
                            Icon(
                                modifier = Modifier.graphicsLayer {
                                    if (layoutDirection == LayoutDirection.Rtl) scaleX = -1f
                                },
                                imageVector = COUIIcons.Back,
                                contentDescription = null,
                                tint = colorScheme.labelPrimary,
                            )
                        }
                    },
                    scrollBehavior = scrollBehavior,
                    showDivider = false,
                )
            }
        },
        popupHost = { },
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Horizontal),
    ) { innerPadding ->
        Box(modifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxHeight()
                    .scrollEndHaptic()
                    .overScrollVertical()
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .padding(horizontal = 12.dp),
                contentPadding = innerPadding,
                overscrollEffect = null,
            ) {
                item {
                    Card(
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .fillMaxWidth().glassCardModifier(),
                        colors = glassCardColors(),
                    ) {
                        pickableProviders.forEachIndexed { index, provider ->
                            if (index > 0) CardRowDivider()
                            ProviderRow(
                                provider = provider,
                                selected = provider == state.provider,
                                onClick = { actions.onProviderChange(provider) },
                            )
                        }
                    }
                }

                // The chosen provider, named once, as loose text rather than inside a card.
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 4.dp),
                    ) {
                        Text(
                            text = stringResource(state.provider.labelRes),
                            fontSize = COUITheme.textStyles.headlineXS.fontSize,
                            fontWeight = FontWeight.Medium,
                            color = colorScheme.labelPrimary,
                        )
                    }
                }

                item {
                    Card(
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .fillMaxWidth().glassCardModifier(),
                        colors = glassCardColors(),
                    ) {
                        if (state.provider == LabProvider.Free) {
                            // The two free models are a choice between two options, so they get the
                            // same dropdown the reasoning level uses rather than a row of text
                            // buttons: one control shape for one kind of decision.
                            OverlayDropdownPreference(
                                title = stringResource(R.string.lab_free_tier),
                                items = listOf(
                                    stringResource(R.string.lab_free_tier_pro),
                                    stringResource(R.string.lab_free_tier_flash),
                                ),
                                selectedIndex = if (state.model == FREE_MODEL_FLASH) 1 else 0,
                                onSelectedIndexChange = {
                                    actions.onModelChange(
                                        if (it == 1) FREE_MODEL_FLASH else FREE_MODEL_PRO,
                                    )
                                },
                            )
                            CardRowDivider()
                        } else {
                            InputPreference(
                                value = state.baseUrl,
                                onValueChange = { if (isCustom) actions.onBaseUrlChange(it) },
                                title = stringResource(R.string.lab_endpoint),
                                readOnly = !isCustom,
                                enabled = isCustom,
                            )
                            CardRowDivider()
                            InputPreference(
                                value = state.apiKey,
                                onValueChange = actions.onApiKeyChange,
                                title = stringResource(R.string.lab_api_key),
                                showPasswordToggle = true,
                            )
                            CardRowDivider()
                            InputPreference(
                                value = state.model,
                                onValueChange = actions.onModelChange,
                                title = stringResource(R.string.lab_model),
                            )
                            CardRowDivider()
                        }
                        if (isCustom) {
                            OverlayDropdownPreference(
                                title = stringResource(R.string.lab_protocol),
                                items = LabProtocol.entries.map { stringResource(it.labelRes) },
                                selectedIndex = LabProtocol.entries.indexOf(state.protocol),
                                onSelectedIndexChange = {
                                    actions.onProtocolChange(LabProtocol.entries[it])
                                },
                            )
                            CardRowDivider()
                        }
                        OverlayDropdownPreference(
                            title = stringResource(R.string.lab_thinking),
                            items = LabThinking.entries.map { stringResource(it.labelRes) },
                            selectedIndex = LabThinking.entries.indexOf(state.thinking),
                            onSelectedIndexChange = {
                                actions.onThinkingChange(LabThinking.entries[it])
                            },
                        )
                    }
                }

                // The test button lives at the end of the list, not in the Scaffold's bottomBar
                // slot. A bottomBar is pinned to the window edge and content scrolls behind it,
                // which reads as the button floating over the cards it overlaps. This page is a
                // form, so the action belongs after the fields, where it can be scrolled to.
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 24.dp)
                            .padding(horizontal = 20.dp),
                    ) {
                        Button(
                            onClick = actions.onTest,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            enabled = !state.testing && state.configured,
                            minHeight = 0.dp,
                            insideMargin = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            // The floating action button's surface treatment, borrowed: COUI's
                            // material layer adds the frosted fill and the press scale, which is
                            // what makes a primary action feel like a physical control.
                            material = ButtonMaterial.Auto,
                            pressScaleEnabled = true,
                            colors = ButtonDefaults.buttonColorsPrimary(),
                        ) {
                            Text(stringResource(R.string.lab_test), fontSize = 16.sp)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = when (state.testOk) {
                                true -> stringResource(R.string.lab_test_ok, state.testMessage)
                                false -> stringResource(R.string.lab_test_failed, state.testMessage)
                                null -> stringResource(R.string.lab_key_storage_note)
                            },
                            fontSize = 12.sp,
                            color = when (state.testOk) {
                                true -> colorScheme.labelSecondary
                                false -> colorScheme.error
                                null -> colorScheme.labelTertiary
                            },
                        )
                    }
                }

                // Clear of the bottom bar and the gesture area.
                item {
                    Spacer(
                        Modifier.height(
                            24.dp + WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() +
                                WindowInsets.captionBar.asPaddingValues().calculateBottomPadding()
                        )
                    )
                }
            }
        }
    }
}

/**
 * One provider row: mark, name, and a COUI radio-style checkbox at the end.
 *
 * The checkbox is COUI's own `Checkbox` driven by a ToggleableState, which is the component the
 * rest of the system uses for a single choice. Drawing a bare Check glyph here was the wrong idea:
 * it had to be animated by hand to look selected, and it did not carry the box, the fill or the
 * press animation that make a COUI selection read as one.
 */
@Composable
private fun ProviderRow(
    provider: LabProvider,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 20.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProviderLogo(provider)
            Spacer(Modifier.width(14.dp))
            Text(
                text = stringResource(provider.labelRes),
                fontSize = 15.sp,
                color = colorScheme.labelPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            // The row itself handles the tap, so the checkbox is display-only; a second click
            // target inside a clickable row would only create a dead zone next to the label.
            Checkbox(
                state = if (selected) ToggleableState.On else ToggleableState.Off,
                onClick = null,
            )
        }
    }
}

/**
 * Provider mark.
 *
 * Drawn as a tinted vector rather than in its brand colour: seven logos in seven palettes next to
 * each other read as a sticker sheet, not a settings list.
 */
@Composable
private fun ProviderLogo(provider: LabProvider) {
    val resId = providerLogoRes(provider)
    Box(
        modifier = Modifier.size(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(resId),
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = colorScheme.labelPrimary,
        )
    }
}

private fun providerLogoRes(provider: LabProvider): Int = when (provider) {
    LabProvider.OpenAi -> R.drawable.ic_provider_openai
    LabProvider.DeepSeek -> R.drawable.ic_provider_deepseek
    LabProvider.Glm -> R.drawable.ic_provider_glm
    LabProvider.Anthropic -> R.drawable.ic_provider_anthropic
    LabProvider.Kimi -> R.drawable.ic_provider_kimi
    LabProvider.Gemini -> R.drawable.ic_provider_gemini
    LabProvider.Free -> R.drawable.ic_provider_openrouter
    LabProvider.Custom -> R.drawable.ic_provider_custom
}
