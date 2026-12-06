package me.weishu.kernelsu.ui.screen.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector2D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Article
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.DragHandle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SettingsBackupRestore
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.Button
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.ButtonMaterial
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.CardDefaults
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.ScrollBehavior
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.basic.TopAppBarDefaults
import io.github.suqi8.coui.kmp.blur.LayerBackdrop
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Add
import io.github.suqi8.coui.kmp.icon.extended.Remove
import io.github.suqi8.coui.kmp.icon.extended.Reset
import io.github.suqi8.coui.kmp.overlay.OverlayDialog
import io.github.suqi8.coui.kmp.preference.ArrowPreference
import io.github.suqi8.coui.kmp.squircle.LocalSquircleEnabled
import io.github.suqi8.coui.kmp.squircle.SquircleShape
import io.github.suqi8.coui.kmp.theme.COUITheme
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme
import io.github.suqi8.coui.kmp.theme.COUITheme.isDynamicColor
import io.github.suqi8.coui.kmp.utils.PressFeedbackType
import io.github.suqi8.coui.kmp.utils.overScrollVertical
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import me.weishu.kernelsu.KernelVersion
import me.weishu.kernelsu.Natives
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.home.HomeCardEntry
import me.weishu.kernelsu.data.home.HomeCardLayout
import me.weishu.kernelsu.data.home.HomeCardSize
import me.weishu.kernelsu.data.home.HomeCardType
import me.weishu.kernelsu.data.home.HomeGridBlock
import me.weishu.kernelsu.data.home.HomeGridSolver
import me.weishu.kernelsu.ui.LocalMainPagerScrollLock
import me.weishu.kernelsu.ui.LocalMainPagerState
import me.weishu.kernelsu.ui.component.WarningLevel
import me.weishu.kernelsu.ui.component.coui.CardRowDivider
import me.weishu.kernelsu.ui.component.dialog.rememberConfirmDialog
import me.weishu.kernelsu.ui.component.miuix.WarningCard
import me.weishu.kernelsu.ui.component.rebootlistpopup.RebootListPopupCoui
import me.weishu.kernelsu.ui.component.statustag.StatusTag
import me.weishu.kernelsu.ui.theme.LocalEnableBlur
import me.weishu.kernelsu.ui.theme.accentColor
import me.weishu.kernelsu.ui.theme.isInDarkTheme
import me.weishu.kernelsu.ui.util.BlurredBar
import me.weishu.kernelsu.ui.util.LocalCustomBgActive
import me.weishu.kernelsu.ui.util.LocalCustomBgLivePreview
import me.weishu.kernelsu.ui.util.LocalHeroBgState
import me.weishu.kernelsu.ui.util.glassCardColors
import me.weishu.kernelsu.ui.util.glassCardModifier
import me.weishu.kernelsu.ui.util.glassHeroCardColor
import me.weishu.kernelsu.ui.util.module.LatestVersionInfo
import me.weishu.kernelsu.ui.util.pageContainerColor
import me.weishu.kernelsu.ui.util.rememberBlurBackdrop
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

private val BentoCompactSlotHeight = 104.dp
private val BentoTallHeroHeight = BentoCompactSlotHeight * 2 + 12.dp

/** Live state while dragging a card's bottom-right corner resize handle in 2D. */
private data class ResizeDragState(
    val card: HomeCardType,
    val originRect: Rect,
    val currentSize: HomeCardSize,
    val liveWidthPx: Float,
    val liveHeightPx: Float,
    val targetSize: HomeCardSize,
)

@Composable
fun HomePagerCoui(
    state: HomeUiState,
    actions: HomeActions,
    bottomInnerPadding: Dp,
    isCurrentPage: Boolean = true,
) {
    val scrollBehavior = COUIScrollBehavior()
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val enableBlur = LocalEnableBlur.current
    val backdrop = rememberBlurBackdrop(enableBlur)
    val blurActive = backdrop != null
    val customBgActive = LocalCustomBgActive.current
    val barColor = if (blurActive || customBgActive) Color.Transparent else colorScheme.backgroundWithCard
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val setPagerScrollLock = LocalMainPagerScrollLock.current

    var editing by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }
    var buttonInteracting by remember { mutableStateOf(false) }

    // Unified COUI confirmation Modal (same WindowDialog + DialogButtonBar style as Module Update).
    var pendingRebootReason by remember { mutableStateOf<String?>(null) }
    val rebootConfirmDialog = rememberConfirmDialog(
        onConfirm = {
            pendingRebootReason?.let(actions.onReboot)
            pendingRebootReason = null
        },
        onDismiss = { pendingRebootReason = null },
    )
    val rebootConfirmBody = stringResource(R.string.home_reboot_confirm_body)
    val confirmBtnText = stringResource(R.string.confirm)
    val cancelBtnText = stringResource(android.R.string.cancel)

    // Absolute-finger 2D drag-to-reorder + anti-ping-pong + per-card 2D spring placement state.
    var draggingCard by remember { mutableStateOf<HomeCardType?>(null) }
    var settlingCard by remember { mutableStateOf<HomeCardType?>(null) }
    var dragStartOrigin by remember { mutableStateOf(Offset.Zero) }
    var dragFingerDelta by remember { mutableStateOf(Offset.Zero) }
    var lastSwappedWith by remember { mutableStateOf<HomeCardType?>(null) }
    var lastSwapFingerDelta by remember { mutableStateOf(Offset.Zero) }
    var lastSwapMs by remember { mutableLongStateOf(0L) }
    val dragSettleAnim = remember { Animatable(Offset.Zero, Offset.VectorConverter) }
    val cardBounds = remember { mutableStateMapOf<HomeCardType, Rect>() }
    val pendingFromOrigins = remember { mutableMapOf<HomeCardType, Offset>() }
    val pendingSyncDeltas = remember { mutableStateMapOf<HomeCardType, Offset>() }
    val placementOffsets = remember { mutableMapOf<HomeCardType, Animatable<Offset, AnimationVector2D>>() }
    var containerRootOrigin by remember { mutableStateOf(Offset.Zero) }
    var resizeDrag by remember { mutableStateOf<ResizeDragState?>(null) }

    fun snapshotCardOrigins(exclude: HomeCardType? = null) {
        pendingFromOrigins.clear()
        for ((type, rect) in cardBounds) {
            if (type != exclude) {
                pendingFromOrigins[type] = rect.topLeft
            }
        }
    }

    fun currentDraggedVisualOffset(card: HomeCardType): Offset {
        val currentLayoutOrigin = cardBounds[card]?.topLeft ?: dragStartOrigin
        return (dragStartOrigin + dragFingerDelta) - currentLayoutOrigin
    }

    LaunchedEffect(editing) {
        setPagerScrollLock(editing)
    }
    DisposableEffect(Unit) {
        onDispose { setPagerScrollLock(false) }
    }

    val availableToAdd = remember(state.cards) { HomeCardLayout.availableToAdd(state.cards) }
    val nextFreeCustomSlot = remember(state.cards) { HomeCardLayout.nextFreeCustomSlot(state.cards) }
    val canAddAny = availableToAdd.isNotEmpty() || nextFreeCustomSlot != null
    val latestCards by rememberUpdatedState(state.cards)

    // Filter unreadable counter cards out of view mode (keep them visible in edit mode so user can move/delete).
    val displayCards = remember(state.cards, editing, state.superuserCount, state.moduleCount) {
        if (editing) {
            state.cards
        } else {
            state.cards.filter { entry ->
                when (entry.type) {
                    HomeCardType.SUPERUSER_COUNT -> state.superuserCount != null
                    HomeCardType.MODULE_COUNT -> state.moduleCount != null
                    else -> true
                }
            }
        }
    }
    val blocks = remember(displayCards) { HomeGridSolver.pack(displayCards) }

    LaunchedEffect(isCurrentPage) {
        if (!isCurrentPage && editing) {
            editing = false
            draggingCard = null
            settlingCard = null
            resizeDrag = null
            dragFingerDelta = Offset.Zero
            dragSettleAnim.snapTo(Offset.Zero)
            showAddDialog = false
        }
    }
    BackHandler(enabled = editing) {
        editing = false
        draggingCard = null
        settlingCard = null
        resizeDrag = null
        dragFingerDelta = Offset.Zero
        scope.launch { dragSettleAnim.snapTo(Offset.Zero) }
    }

    fun handle2DDrag(card: HomeCardType, delta: Offset) {
        if (draggingCard != card) return
        dragFingerDelta += delta

        val now = System.currentTimeMillis()
        if (now - lastSwapMs < 220L) return

        val selfRect = cardBounds[card] ?: return
        val liveTopLeft = dragStartOrigin + dragFingerDelta
        val liveCenter = liveTopLeft + Offset(selfRect.width * 0.5f, selfRect.height * 0.5f)
        val rearmDistPx = with(density) { 40.dp.toPx() }

        // Release anti-ping-pong lock once the finger moves away or leaves the last swapped card's core.
        val lockedOther = lastSwappedWith
        if (lockedOther != null) {
            val lockedRect = cardBounds[lockedOther]
            val movedEnough = (dragFingerDelta - lastSwapFingerDelta).getDistance() >= rearmDistPx
            if (lockedRect == null || !lockedRect.contains(liveCenter) || movedEnough) {
                lastSwappedWith = null
            }
        }

        val target = cardBounds.entries.firstOrNull { (otherType, rect) ->
            if (otherType == card || otherType == lastSwappedWith) return@firstOrNull false
            // Require entering the inner 65% core of the target card to avoid edge-grazing jitter.
            val insetX = rect.width * 0.175f
            val insetY = rect.height * 0.175f
            val core = Rect(
                left = rect.left + insetX,
                top = rect.top + insetY,
                right = rect.right - insetX,
                bottom = rect.bottom - insetY,
            )
            core.contains(liveCenter)
        }?.key ?: return

        val fromIdx = latestCards.indexOfFirst { it.type == card }
        val toIdx = latestCards.indexOfFirst { it.type == target }
        if (fromIdx < 0 || toIdx < 0 || fromIdx == toIdx) return

        lastSwapMs = now
        lastSwappedWith = target
        lastSwapFingerDelta = dragFingerDelta

        // Preserve scroll anchor when swapping with index 0 so LazyColumn never jumps down.
        val keepTopAnchor = (fromIdx == 0 || toIdx == 0) && listState.firstVisibleItemIndex <= 1
        snapshotCardOrigins(exclude = card)
        actions.onMoveCard(fromIdx, toIdx)
        if (keepTopAnchor) {
            scope.launch { listState.scrollToItem(0, 0) }
        }
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
    }

    fun finishDrag(card: HomeCardType) {
        if (draggingCard != card) return
        val startTrans = currentDraggedVisualOffset(card)
        draggingCard = null
        settlingCard = card
        lastSwappedWith = null
        dragFingerDelta = Offset.Zero
        scope.launch {
            dragSettleAnim.snapTo(startTrans)
            dragSettleAnim.animateTo(
                targetValue = Offset.Zero,
                animationSpec = spring(
                    dampingRatio = 0.86f,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
            if (settlingCard == card) {
                settlingCard = null
            }
        }
    }

    fun pickClosestSupportedSize(
        supported: List<HomeCardSize>,
        wantCols: Int,
        wantRows: Int,
    ): HomeCardSize = supported.minByOrNull { s ->
        abs(s.cols - wantCols) * 2 + abs(s.rows - wantRows)
    } ?: supported.first()

    fun startResizeDrag(entry: HomeCardEntry) {
        val rect = cardBounds[entry.type] ?: return
        resizeDrag = ResizeDragState(
            card = entry.type,
            originRect = rect,
            currentSize = entry.size,
            liveWidthPx = rect.width,
            liveHeightPx = rect.height,
            targetSize = entry.size,
        )
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    fun updateResizeDrag(entry: HomeCardEntry, delta: Offset) {
        val cur = resizeDrag ?: return
        if (cur.card != entry.type) return
        val supported = entry.type.supportedSizes
        val maxCols = supported.maxOf { it.cols }
        val minCols = supported.minOf { it.cols }
        val maxRows = supported.maxOf { it.rows }
        val minRows = supported.minOf { it.rows }

        val gapPx = with(density) { 12.dp.toPx() }
        val singleColW = if (cur.currentSize.cols == 2) {
            (cur.originRect.width - gapPx) / 2f
        } else {
            cur.originRect.width
        }.coerceAtLeast(120f)
        val singleRowH = if (cur.currentSize.rows == 2) {
            (cur.originRect.height - gapPx) / 2f
        } else {
            cur.originRect.height
        }.coerceAtLeast(120f)

        val minW = singleColW * (if (minCols == 2) 1.75f else 0.78f)
        val maxW = (singleColW * maxCols + gapPx * (maxCols - 1)) * 1.08f
        val minH = singleRowH * (if (minRows == 2) 1.75f else 0.78f)
        val maxH = (singleRowH * maxRows + gapPx * (maxRows - 1)) * 1.08f

        val nextW = (cur.liveWidthPx + delta.x).coerceIn(minW, maxW)
        val nextH = (cur.liveHeightPx + delta.y).coerceIn(minH, maxH)

        val wantCols = if (nextW > singleColW * 1.42f) 2 else 1
        val wantRows = if (nextH > singleRowH * 1.42f) 2 else 1
        val nextTarget = pickClosestSupportedSize(supported, wantCols, wantRows)
        if (nextTarget != cur.targetSize) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
        resizeDrag = cur.copy(
            liveWidthPx = nextW,
            liveHeightPx = nextH,
            targetSize = nextTarget,
        )
    }

    fun finishResizeDrag(entry: HomeCardEntry) {
        val cur = resizeDrag ?: return
        if (cur.card != entry.type) return
        resizeDrag = null
        if (cur.targetSize != entry.size) {
            snapshotCardOrigins()
            actions.onResizeCard(entry.type, cur.targetSize)
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
    }

    @Composable
    fun RenderEditableCard(
        entry: HomeCardEntry,
        cardIndex: Int,
        modifier: Modifier = Modifier,
        fillHeight: Boolean = false,
    ) {
        val isDragging = draggingCard == entry.type
        val isSettling = settlingCard == entry.type
        val isResizing = resizeDrag?.card == entry.type
        val placementAnim = remember(entry.type) {
            placementOffsets.getOrPut(entry.type) {
                Animatable(Offset.Zero, Offset.VectorConverter)
            }
        }
        val combinedOffset = when {
            isDragging -> currentDraggedVisualOffset(entry.type)
            isSettling -> dragSettleAnim.value
            else -> pendingSyncDeltas[entry.type] ?: placementAnim.value
        }
        EditableHomeCardWrapper(
            entry = entry,
            index = cardIndex,
            editing = editing,
            isDragging = isDragging || isSettling,
            isResizing = isResizing,
            dragOffset = combinedOffset,
            fillHeight = fillHeight,
            onBoundsChanged = { rect ->
                // Always keep layout rect synced (onGloballyPositioned sits before graphicsLayer
                // translation, so rect is always the card's true un-translated slot rect!).
                cardBounds[entry.type] = rect
                if (!isDragging && !isSettling && !isResizing) {
                    val prevOrigin = pendingFromOrigins.remove(entry.type)
                    if (prevOrigin != null) {
                        val delta = prevOrigin - rect.topLeft
                        if (delta.getDistance() > 2f) {
                            // Publish synchronously so Frame 0 draws at the old origin with zero 1-frame flash.
                            pendingSyncDeltas[entry.type] = delta
                            scope.launch {
                                placementAnim.snapTo(delta)
                                pendingSyncDeltas.remove(entry.type)
                                placementAnim.animateTo(
                                    targetValue = Offset.Zero,
                                    animationSpec = spring(
                                        dampingRatio = 0.86f,
                                        stiffness = Spring.StiffnessMediumLow,
                                    ),
                                )
                            }
                        }
                    }
                }
            },
            onRemove = {
                snapshotCardOrigins(exclude = entry.type)
                cardBounds.remove(entry.type)
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                actions.onRemoveCard(entry.type)
            },
            onDragStart = {
                draggingCard = entry.type
                settlingCard = null
                dragStartOrigin = cardBounds[entry.type]?.topLeft ?: Offset.Zero
                dragFingerDelta = Offset.Zero
                lastSwappedWith = null
                lastSwapMs = 0L
                scope.launch {
                    placementAnim.snapTo(Offset.Zero)
                    dragSettleAnim.snapTo(Offset.Zero)
                }
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            },
            onDragDelta = { delta -> handle2DDrag(entry.type, delta) },
            onDragEnd = { finishDrag(entry.type) },
            onResizeStart = { startResizeDrag(entry) },
            onResizeDelta = { delta -> updateResizeDrag(entry, delta) },
            onResizeEnd = { finishResizeDrag(entry) },
            onToggleSize = {
                snapshotCardOrigins()
                actions.onToggleCardSize(entry.type)
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            },
            modifier = modifier.zIndex(if (isDragging || isSettling) 20f else 0f),
        ) {
            val contentMod = if (fillHeight) {
                Modifier.fillMaxWidth().fillMaxHeight()
            } else {
                Modifier.fillMaxWidth()
            }
            when (entry.type) {
                HomeCardType.STATUS -> StatusCard(
                    state = state,
                    actions = actions,
                    size = entry.size,
                    modifier = contentMod,
                )
                HomeCardType.SUPERUSER_COUNT -> CounterTileCard(
                    count = state.superuserCount,
                    label = stringResource(R.string.superuser),
                    size = entry.size,
                    targetPage = 1,
                    modifier = contentMod,
                )
                HomeCardType.MODULE_COUNT -> CounterTileCard(
                    count = state.moduleCount,
                    label = stringResource(R.string.module),
                    size = entry.size,
                    targetPage = 2,
                    modifier = contentMod,
                )
                HomeCardType.DEVICE_INFO -> DeviceInfoCard(
                    systemInfo = state.systemInfo,
                    modifier = contentMod,
                )
                HomeCardType.SECURITY_INFO -> SecurityInfoCard(
                    systemInfo = state.systemInfo,
                    size = entry.size,
                    modifier = contentMod,
                )
                HomeCardType.SUPPORT_LINKS -> SupportLinks(
                    onOpenUrl = actions.onOpenUrl,
                    modifier = contentMod,
                )
                HomeCardType.QUICK_TOOLS -> QuickToolsCard(
                    actions = actions,
                    modifier = contentMod,
                )
                HomeCardType.KERNEL_FEATURES -> KernelFeaturesCard(
                    features = state.kernelFeatures,
                    isActive = state.isManager,
                    size = entry.size,
                    modifier = contentMod,
                )
                HomeCardType.STORAGE_MEMORY -> StorageMemoryCard(
                    metrics = state.deviceMetrics,
                    size = entry.size,
                    modifier = contentMod,
                )
                HomeCardType.BATTERY_THERMAL -> BatteryThermalCard(
                    metrics = state.deviceMetrics,
                    size = entry.size,
                    modifier = contentMod,
                )
                HomeCardType.MODULE_OVERVIEW -> ModuleOverviewCard(
                    summary = state.moduleSummary,
                    isActive = state.isManager,
                    onExecuteAction = actions.onExecuteModuleAction,
                    modifier = contentMod,
                )
                HomeCardType.BOOT_SLOT_INFO -> BootSlotInfoCard(
                    details = state.bootDetails,
                    size = entry.size,
                    modifier = contentMod,
                )
                HomeCardType.QUICK_REBOOT -> QuickRebootCard(
                    isRootAvailable = state.isRootAvailable,
                    onRequestReboot = { reason, labelRes ->
                        pendingRebootReason = reason
                        rebootConfirmDialog.showConfirm(
                            title = context.getString(labelRes),
                            content = rebootConfirmBody,
                            confirm = confirmBtnText,
                            dismiss = cancelBtnText,
                        )
                    },
                    modifier = contentMod,
                )
                HomeCardType.UPTIME_LOAD -> UptimeLoadCard(
                    details = state.bootDetails,
                    size = entry.size,
                    modifier = contentMod,
                )
                HomeCardType.NETWORK_STATUS -> NetworkStatusCard(
                    details = state.bootDetails,
                    size = entry.size,
                    modifier = contentMod,
                )
                HomeCardType.PROFILE_SHORTCUTS -> ProfileShortcutsCard(
                    actions = actions,
                    size = entry.size,
                    modifier = contentMod,
                )
                HomeCardType.SYSTEM_BUILD -> SystemBuildCard(
                    details = state.bootDetails,
                    modifier = contentMod,
                )
                HomeCardType.CUSTOM_1,
                HomeCardType.CUSTOM_2,
                HomeCardType.CUSTOM_3,
                HomeCardType.CUSTOM_4 -> {
                    val spec = state.customCards[entry.type.id] ?: me.weishu.kernelsu.data.home.CustomHomeCardSpec(
                        slotId = entry.type.id,
                        title = stringResource(R.string.home_card_custom),
                    )
                    CustomHomeCardRenderer(
                        spec = spec,
                        size = entry.size,
                        shellOutput = state.customShellOutputs[entry.type.id],
                        actions = actions,
                        modifier = contentMod,
                        onOverrideClick = if (editing) {
                            { actions.onOpenCustomCardEditor(entry.type.id) }
                        } else {
                            null
                        },
                    )
                }
            }
        }
    }

    Scaffold(
        containerColor = pageContainerColor(),
        topBar = {
            TopBar(
                scrollBehavior = scrollBehavior,
                backdrop = backdrop,
                barColor = barColor,
                editing = editing,
                canAdd = canAddAny,
                onStartEdit = {
                    editing = true
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                },
                onDoneEdit = {
                    editing = false
                    draggingCard = null
                    settlingCard = null
                    resizeDrag = null
                    dragFingerDelta = Offset.Zero
                    scope.launch { dragSettleAnim.snapTo(Offset.Zero) }
                },
                onOpenAdd = { showAddDialog = true },
                onReset = {
                    snapshotCardOrigins()
                    draggingCard = null
                    settlingCard = null
                    resizeDrag = null
                    dragFingerDelta = Offset.Zero
                    cardBounds.clear()
                    actions.onResetCards()
                    scope.launch {
                        dragSettleAnim.snapTo(Offset.Zero)
                        listState.animateScrollToItem(0)
                    }
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                },
            )
        },
        popupHost = {
            AddCardDialog(
                show = showAddDialog,
                available = availableToAdd,
                canCreateCustom = nextFreeCustomSlot != null,
                onCreateCustom = {
                    showAddDialog = false
                    nextFreeCustomSlot?.let { actions.onOpenCustomCardEditor(it.id) }
                },
                onAdd = { card ->
                    actions.onAddCard(card)
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    if (availableToAdd.size <= 1 && nextFreeCustomSlot == null) showAddDialog = false
                },
                onDismiss = { showAddDialog = false },
            )
        },
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout).only(WindowInsetsSides.Horizontal)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { coords ->
                    containerRootOrigin = coords.boundsInRoot().topLeft
                }
                .then(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier),
        ) {
            LazyColumn(
                state = listState,
                userScrollEnabled = draggingCard == null && resizeDrag == null && !buttonInteracting,
                modifier = Modifier
                    .fillMaxHeight()
                    .scrollEndHaptic()
                    .overScrollVertical()
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .padding(horizontal = 12.dp),
                // Keep item 0 ("edit_hint") permanently anchored at index 0 with 0.dp collapsed
                // height: spacedBy(12.dp) supplies the standard 12.dp top margin when collapsed,
                // and expanding it in edit mode NEVER shifts index 0 or scrolls/collapses the page!
                contentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding(),
                    bottom = innerPadding.calculateBottomPadding(),
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                overscrollEffect = null,
            ) {
                item(key = "edit_hint") {
                    AnimatedVisibility(
                        visible = editing,
                        enter = expandVertically(spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMediumLow)) + fadeIn(tween(180)),
                        exit = shrinkVertically(spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMedium)) + fadeOut(tween(120)),
                    ) {
                        Text(
                            text = stringResource(R.string.home_edit_hint),
                            fontSize = 12.sp,
                            color = colorScheme.labelTertiary,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 4.dp, end = 4.dp, top = 12.dp, bottom = 2.dp),
                        )
                    }
                }

                if (state.checkUpdateEnabled && state.hasUpdate) {
                    item(key = "banner_update") { UpdateCard(state = state, actions = actions) }
                }
                if (state.showManagerPrBuildWarning) {
                    item(key = "banner_pr_manager") {
                        WarningCard(stringResource(id = R.string.home_pr_build_warning), level = WarningLevel.Notice)
                    }
                } else if (state.showKernelPrBuildWarning) {
                    item(key = "banner_pr_kernel") {
                        WarningCard(stringResource(id = R.string.home_pr_kernel_warning), level = WarningLevel.Notice)
                    }
                }
                if (state.showGkiWarning) {
                    item(key = "banner_gki") {
                        WarningCard(stringResource(id = R.string.home_gki_warning), level = WarningLevel.Notice)
                    }
                }
                if (state.requiresNewKernel) {
                    item(key = "banner_new_kernel") {
                        WarningCard(
                            stringResource(
                                id = if (state.canInstallKernelUpdate) R.string.require_kernel_version else R.string.require_kernel_version_gki
                            ),
                            onClick = if (state.canInstallKernelUpdate) actions.onInstallClick else null
                        )
                    }
                }
                if (state.requiresNewManager) {
                    item(key = "banner_new_manager") {
                        WarningCard(stringResource(id = R.string.require_manager_version))
                    }
                }
                if (state.showLkmUpdate) {
                    item(key = "banner_lkm_update") {
                        WarningCard(
                            message = stringResource(R.string.home_lkm_update_available),
                            level = WarningLevel.Notice,
                            onClick = actions.onInstallClick,
                        )
                    }
                }
                if (state.showRootWarning) {
                    item(key = "banner_root_warning") {
                        WarningCard(stringResource(id = R.string.grant_root_failed))
                    }
                }

                items(
                    items = blocks,
                    key = { it.key },
                ) { block ->
                    val blockHasDrag = when (block) {
                        is HomeGridBlock.FullRow -> draggingCard == block.card.type
                        is HomeGridBlock.HalfRow -> draggingCard == block.left.type || draggingCard == block.right?.type
                        is HomeGridBlock.BentoTallLeft ->
                            draggingCard == block.tall.type ||
                                draggingCard == block.rightTop?.type ||
                                draggingCard == block.rightBottom?.type
                    }
                    val rowMod = Modifier
                        .fillMaxWidth()
                        .zIndex(if (blockHasDrag) 15f else 0f)

                    when (block) {
                        is HomeGridBlock.FullRow -> {
                            val idx = state.cards.indexOfFirst { it.type == block.card.type }.coerceAtLeast(0)
                            RenderEditableCard(
                                entry = block.card,
                                cardIndex = idx,
                                modifier = rowMod,
                            )
                        }

                        is HomeGridBlock.HalfRow -> {
                            val leftIdx = state.cards.indexOfFirst { it.type == block.left.type }.coerceAtLeast(0)
                            val rightIdx = block.right?.let { r ->
                                state.cards.indexOfFirst { it.type == r.type }.coerceAtLeast(0)
                            } ?: 0
                            Row(
                                modifier = rowMod.height(IntrinsicSize.Min),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                RenderEditableCard(
                                    entry = block.left,
                                    cardIndex = leftIdx,
                                    fillHeight = true,
                                    modifier = Modifier.weight(1f).fillMaxHeight(),
                                )
                                if (block.right != null) {
                                    RenderEditableCard(
                                        entry = block.right,
                                        cardIndex = rightIdx,
                                        fillHeight = true,
                                        modifier = Modifier.weight(1f).fillMaxHeight(),
                                    )
                                } else {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }

                        is HomeGridBlock.BentoTallLeft -> {
                            val tallIdx = state.cards.indexOfFirst { it.type == block.tall.type }.coerceAtLeast(0)
                            Row(
                                modifier = rowMod,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                RenderEditableCard(
                                    entry = block.tall,
                                    cardIndex = tallIdx,
                                    fillHeight = true,
                                    modifier = Modifier.weight(1f).height(BentoTallHeroHeight),
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    if (block.rightTop != null) {
                                        val topIdx = state.cards.indexOfFirst { it.type == block.rightTop.type }.coerceAtLeast(0)
                                        RenderEditableCard(
                                            entry = block.rightTop,
                                            cardIndex = topIdx,
                                            fillHeight = true,
                                            modifier = Modifier.fillMaxWidth().height(BentoCompactSlotHeight),
                                        )
                                    } else {
                                        Spacer(Modifier.height(BentoCompactSlotHeight))
                                    }
                                    if (block.rightBottom != null) {
                                        val botIdx = state.cards.indexOfFirst { it.type == block.rightBottom.type }.coerceAtLeast(0)
                                        RenderEditableCard(
                                            entry = block.rightBottom,
                                            cardIndex = botIdx,
                                            fillHeight = true,
                                            modifier = Modifier.fillMaxWidth().height(BentoCompactSlotHeight),
                                        )
                                    } else {
                                        Spacer(Modifier.height(BentoCompactSlotHeight))
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "plugin_widgets") {
                    me.weishu.kernelsu.ui.screen.plugin.HomePluginWidgetsSection()
                }

                if (state.cards.isEmpty()) {
                    item(key = "home_empty_cards") {
                        Card(
                            modifier = Modifier.fillMaxWidth().glassCardModifier(),
                            colors = glassCardColors(),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = stringResource(R.string.home_edit_empty_title),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colorScheme.labelPrimary,
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = stringResource(R.string.home_edit_empty_summary),
                                    fontSize = 13.sp,
                                    color = colorScheme.labelSecondary,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(Modifier.height(16.dp))
                                Button(
                                    onClick = { showAddDialog = true },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .pointerInput(Unit) {
                                            awaitEachGesture {
                                                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                                buttonInteracting = true
                                                try {
                                                    do {
                                                        val event = awaitPointerEvent(PointerEventPass.Initial)
                                                    } while (event.changes.any { it.pressed })
                                                } finally {
                                                    buttonInteracting = false
                                                }
                                            }
                                        },
                                    minHeight = 0.dp,
                                    insideMargin = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                    material = ButtonMaterial.Auto,
                                    pressScaleEnabled = true,
                                    colors = ButtonDefaults.buttonColorsPrimary(),
                                ) {
                                    Text(text = stringResource(R.string.home_edit_add_card), fontSize = 16.sp)
                                }
                            }
                        }
                    }
                }

                if (editing && canAddAny && state.cards.isNotEmpty()) {
                    item(key = "home_edit_add_footer") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 6.dp),
                        ) {
                            Button(
                                onClick = { showAddDialog = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .pointerInput(Unit) {
                                        awaitEachGesture {
                                            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                            buttonInteracting = true
                                            try {
                                                do {
                                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                                } while (event.changes.any { it.pressed })
                                            } finally {
                                                buttonInteracting = false
                                            }
                                        }
                                    },
                                minHeight = 0.dp,
                                insideMargin = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                material = ButtonMaterial.Auto,
                                pressScaleEnabled = true,
                                colors = ButtonDefaults.buttonColorsPrimary(),
                            ) {
                                Text(
                                    text = stringResource(R.string.home_edit_add_card),
                                    fontSize = 16.sp,
                                )
                            }
                        }
                    }
                }

                item(key = "home_bottom_spacer") {
                    Spacer(
                        Modifier.height(
                            bottomInnerPadding + if (!Natives.isFullFeatured())
                                WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() else 0.dp
                        )
                    )
                }
            }

            // Live 2D rubber-band Bento resize preview overlay with true G2 Squircle corners.
            val activeResize = resizeDrag
            if (activeResize != null) {
                val previewShape = remember { SquircleShape(CardDefaults.CornerRadius) }
                val relX = (activeResize.originRect.left - containerRootOrigin.x).roundToInt()
                val relY = (activeResize.originRect.top - containerRootOrigin.y).roundToInt()
                val previewW = with(density) { activeResize.liveWidthPx.toDp() }
                val previewH = with(density) { activeResize.liveHeightPx.toDp() }
                Box(
                    modifier = Modifier
                        .offset { IntOffset(relX, relY) }
                        .size(width = previewW, height = previewH)
                        .background(colorScheme.primary.copy(alpha = 0.14f), previewShape)
                        .border(2.dp, colorScheme.primary, previewShape)
                        .clip(previewShape)
                        .zIndex(30f),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(colorScheme.primary)
                            .padding(horizontal = 12.dp, vertical = 5.dp),
                    ) {
                        Text(
                            text = activeResize.targetSize.badgeLabel,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colorScheme.labelOnColor,
                        )
                    }
                }
            }
        }
    }
}

/**
 * Per-card iOS 18 style edit container:
 * - Out-of-phase subtle jiggle when editing
 * - Per-card rounded drag shadow (never leaks between adjacent cards)
 * - Top-start minus remove badge
 * - Top-end quick drag handle + long-press 2D drag anywhere on the card
 * - Bottom-right iOS 18 curved corner resize handle (drag left/right or tap to switch size!)
 */
@Composable
private fun EditableHomeCardWrapper(
    entry: HomeCardEntry,
    index: Int,
    editing: Boolean,
    isDragging: Boolean,
    isResizing: Boolean,
    dragOffset: Offset,
    fillHeight: Boolean,
    onBoundsChanged: (Rect) -> Unit,
    onRemove: () -> Unit,
    onDragStart: () -> Unit,
    onDragDelta: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onResizeStart: () -> Unit,
    onResizeDelta: (Offset) -> Unit,
    onResizeEnd: () -> Unit,
    onToggleSize: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val dark = isInDarkTheme()
    val squircleEnabled = LocalSquircleEnabled.current
    val scale by animateFloatAsState(
        targetValue = when {
            isDragging -> 1.025f
            isResizing -> 0.985f
            editing -> 0.965f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "homeCardScale",
    )
    val dragElevation by animateFloatAsState(
        targetValue = if (isDragging) 14f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium,
        ),
        label = "homeCardDragElevation",
    )
    val dragAlpha by animateFloatAsState(
        targetValue = when {
            isDragging -> 0.94f
            isResizing -> 0.65f
            else -> 1f
        },
        animationSpec = tween(durationMillis = 140),
        label = "homeCardDragAlpha",
    )
    val cardShape = remember(squircleEnabled) {
        if (squircleEnabled) SquircleShape(CardDefaults.CornerRadius) else RoundedCornerShape(CardDefaults.CornerRadius)
    }
    val ambientShadow = Color.Black.copy(alpha = if (dark) 0.28f else 0.10f)
    val spotShadow = Color.Black.copy(alpha = if (dark) 0.36f else 0.14f)

    val jiggleRotation = if (editing && !isDragging && !isResizing) {
        val transition = rememberInfiniteTransition(label = "jiggle_${entry.type.id}")
        val duration = 140 + (index % 3) * 18
        val startAngle = if (index % 2 == 0) -0.65f else 0.65f
        val angle by transition.animateFloat(
            initialValue = startAngle,
            targetValue = -startAngle,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = duration, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
                initialStartOffset = StartOffset((index * 47) % duration),
            ),
            label = "jiggleAngle",
        )
        angle
    } else {
        0f
    }

    val latestOnDragStart by rememberUpdatedState(onDragStart)
    val latestOnDragDelta by rememberUpdatedState(onDragDelta)
    val latestOnDragEnd by rememberUpdatedState(onDragEnd)
    val latestOnResizeStart by rememberUpdatedState(onResizeStart)
    val latestOnResizeDelta by rememberUpdatedState(onResizeDelta)
    val latestOnResizeEnd by rememberUpdatedState(onResizeEnd)
    val latestOnToggleSize by rememberUpdatedState(onToggleSize)

    Box(
        modifier = modifier
            .onGloballyPositioned { coords -> onBoundsChanged(coords.boundsInRoot()) }
            .graphicsLayer {
                translationX = dragOffset.x
                translationY = dragOffset.y
                scaleX = scale
                scaleY = scale
                rotationZ = jiggleRotation
                alpha = dragAlpha
            },
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (fillHeight) Modifier.fillMaxHeight() else Modifier)
                .padding(
                    top = if (editing) 6.dp else 0.dp,
                    start = if (editing) 5.dp else 0.dp,
                    end = if (editing && entry.type.isResizable) 10.dp else 0.dp,
                    bottom = if (editing && entry.type.isResizable) 10.dp else 0.dp,
                )
                .graphicsLayer {
                    shadowElevation = dragElevation
                    shape = cardShape
                    clip = false
                    ambientShadowColor = ambientShadow
                    spotShadowColor = spotShadow
                },
        ) {
            content()

            if (editing) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .pointerInput(entry.type) {
                            detectDragGesturesAfterLongPress(
                                onDragStart = { latestOnDragStart() },
                                onDragEnd = { latestOnDragEnd() },
                                onDragCancel = { latestOnDragEnd() },
                                onDrag = { change, amount ->
                                    change.consume()
                                    latestOnDragDelta(amount)
                                },
                            )
                        },
                )

                // Top-end direct 2D drag handle placed STRICTLY INSIDE the card with adaptive
                // high-contrast circular pill so it remains clearly visible even on pure white cards.
                val pillBg = if (dark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.08f)
                val pillBorder = if (dark) Color.White.copy(alpha = 0.20f) else Color.Black.copy(alpha = 0.12f)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(pillBg, CircleShape)
                        .border(0.75.dp, pillBorder, CircleShape)
                        .pointerInput(entry.type) {
                            detectDragGestures(
                                onDragStart = { latestOnDragStart() },
                                onDragEnd = { latestOnDragEnd() },
                                onDragCancel = { latestOnDragEnd() },
                                onDrag = { change, amount ->
                                    change.consume()
                                    latestOnDragDelta(amount)
                                },
                            )
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DragHandle,
                        contentDescription = stringResource(R.string.home_edit_reorder_card),
                        tint = colorScheme.labelPrimary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }

        // Top-start iOS minus badge (crisp bold horizontal minus bar).
        AnimatedVisibility(
            visible = editing && !isDragging,
            enter = scaleIn(spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium)) + fadeIn(),
            exit = scaleOut() + fadeOut(),
            modifier = Modifier.align(Alignment.TopStart),
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(colorScheme.error)
                    .clickable(onClick = onRemove),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Remove,
                    contentDescription = stringResource(R.string.home_edit_remove_card),
                    tint = Color.White,
                    modifier = Modifier.size(15.dp),
                )
            }
        }

        // Bottom-right iOS 18 curved corner resize handle positioned OUTSIDE the card's G2 corner:
        // scales up gently when touched/selected, drag freely in 2D or tap to cycle sizes.
        AnimatedVisibility(
            visible = editing && !isDragging && entry.type.isResizable,
            enter = scaleIn(spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium)) + fadeIn(),
            exit = scaleOut() + fadeOut(),
            modifier = Modifier.align(Alignment.BottomEnd),
        ) {
            var handlePressed by remember { mutableStateOf(false) }
            val handleActive = handlePressed || isResizing
            val handleScale by animateFloatAsState(
                targetValue = if (handleActive) 1.26f else 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
                label = "resizeHandleScale",
            )
            val handleColor = if (handleActive) {
                colorScheme.primary
            } else {
                colorScheme.primary.copy(alpha = 0.85f)
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clickable { latestOnToggleSize() }
                    .pointerInput(entry.type) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            handlePressed = true
                            try {
                                do {
                                    val event = awaitPointerEvent()
                                } while (event.changes.any { it.pressed })
                            } finally {
                                handlePressed = false
                            }
                        }
                    }
                    .pointerInput(entry.type) {
                        detectDragGestures(
                            onDragStart = {
                                handlePressed = true
                                latestOnResizeStart()
                            },
                            onDragEnd = {
                                handlePressed = false
                                latestOnResizeEnd()
                            },
                            onDragCancel = {
                                handlePressed = false
                                latestOnResizeEnd()
                            },
                            onDrag = { change, amount ->
                                change.consume()
                                latestOnResizeDelta(amount)
                            },
                        )
                    },
                contentAlignment = Alignment.BottomEnd,
            ) {
                Canvas(
                    modifier = Modifier
                        .size(28.dp)
                        .graphicsLayer {
                            scaleX = handleScale
                            scaleY = handleScale
                            transformOrigin = TransformOrigin(0.45f, 0.45f)
                            clip = false
                        },
                ) {
                    val strokePx = (if (handleActive) 3.8.dp else 3.1.dp).toPx()
                    val inset = 5.dp.toPx()
                    val spanW = (size.width - inset).coerceAtLeast(1f)
                    val spanH = (size.height - inset).coerceAtLeast(1f)
                    drawArc(
                        color = handleColor,
                        startAngle = 8f,
                        sweepAngle = 74f,
                        useCenter = false,
                        topLeft = Offset(-spanW * 0.36f, -spanH * 0.36f),
                        size = Size(spanW * 1.36f, spanH * 1.36f),
                        style = Stroke(width = strokePx, cap = StrokeCap.Round),
                    )
                }
            }
        }
    }
}

@Composable
private fun AddCardDialog(
    show: Boolean,
    available: List<HomeCardType>,
    canCreateCustom: Boolean,
    onCreateCustom: () -> Unit,
    onAdd: (HomeCardType) -> Unit,
    onDismiss: () -> Unit,
) {
    OverlayDialog(
        show = show,
        title = stringResource(R.string.home_edit_add_card),
        onDismissRequest = onDismiss,
        insideMargin = DpSize(24.dp, 24.dp),
        content = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
            ) {
                if (canCreateCustom) {
                    Button(
                        onClick = onCreateCustom,
                        colors = ButtonDefaults.buttonColorsPrimary(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.home_custom_create_cta),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
                if (available.isEmpty() && !canCreateCustom) {
                    Text(
                        text = stringResource(R.string.home_edit_all_added),
                        fontSize = 14.sp,
                        color = colorScheme.labelSecondary,
                        modifier = Modifier.padding(vertical = 8.dp),
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 380.dp)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        available.forEachIndexed { idx, card ->
                            if (idx > 0) CardRowDivider()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onAdd(card) }
                                    .padding(vertical = 12.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = stringResource(card.titleRes),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = colorScheme.labelPrimary,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = stringResource(card.summaryRes),
                                        fontSize = 12.sp,
                                        color = colorScheme.labelSecondary,
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(colorScheme.primary.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = COUIIcons.Add,
                                        contentDescription = null,
                                        tint = colorScheme.primary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                TextButton(
                    text = stringResource(android.R.string.cancel),
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 24.dp),
                )
            }
        },
    )
}

@Composable
private fun RebootConfirmDialog(
    pending: Pair<String, Int>?,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    OverlayDialog(
        show = pending != null,
        title = pending?.second?.let { stringResource(it) } ?: "",
        onDismissRequest = onDismiss,
        content = {
            Text(
                text = stringResource(R.string.home_reboot_confirm_body),
                modifier = Modifier.padding(horizontal = 24.dp),
                fontSize = 14.sp,
                color = colorScheme.labelSecondary,
            )
            Spacer(Modifier.height(20.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 24.dp, bottom = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(
                    text = stringResource(android.R.string.cancel),
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(12.dp))
                TextButton(
                    text = stringResource(R.string.confirm),
                    onClick = { pending?.first?.let(onConfirm) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.textButtonColors(
                        color = colorScheme.primary,
                        textColor = colorScheme.labelOnColor,
                    ),
                )
            }
        },
    )
}

@Composable
private fun UpdateCard(
    state: HomeUiState,
    actions: HomeActions,
) {
    val newVersion = state.latestVersionInfo
    val title = stringResource(id = R.string.module_changelog)
    val updateText = stringResource(id = R.string.module_update)
    val updateDialog = rememberConfirmDialog(onConfirm = { actions.onOpenUrl(newVersion.downloadUrl) })

    AnimatedVisibility(
        visible = state.hasUpdate,
        enter = fadeIn() + expandVertically(),
        exit = shrinkVertically() + fadeOut()
    ) {
        WarningCard(
            message = stringResource(id = R.string.new_version_available, newVersion.versionCode),
            level = WarningLevel.Notice,
            onClick = {
                if (newVersion.changelog.isEmpty()) {
                    actions.onOpenUrl(newVersion.downloadUrl)
                } else {
                    updateDialog.showConfirm(
                        title = title,
                        content = newVersion.changelog,
                        markdown = true,
                        confirm = updateText
                    )
                }
            }
        )
    }
}

/**
 * Applies fade + scale + horizontal slide without clipping COUI IconButton's soft circular
 * shadow or press glow. When settled at identity it skips [graphicsLayer] entirely; while
 * animating, it expands the RenderNode bounds by [bleed] on all sides without altering
 * layout size or coordinates.
 */
private fun Modifier.unclippedTransitionLayer(
    alpha: Float,
    scale: Float,
    translationX: Float,
    bleed: Dp = 16.dp,
): Modifier {
    if (alpha >= 0.999f && abs(scale - 1f) < 0.001f && abs(translationX) < 0.5f) {
        return this
    }
    return this
        .layout { measurable, constraints ->
            val bleedPx = bleed.roundToPx()
            val loose = constraints.copy(
                minWidth = 0,
                minHeight = 0,
                maxWidth = if (constraints.hasBoundedWidth) {
                    constraints.maxWidth + bleedPx * 2
                } else {
                    Constraints.Infinity
                },
                maxHeight = if (constraints.hasBoundedHeight) {
                    constraints.maxHeight + bleedPx * 2
                } else {
                    Constraints.Infinity
                },
            )
            val placeable = measurable.measure(loose)
            val logicalW = (placeable.width - bleedPx * 2).coerceAtLeast(0)
            val logicalH = (placeable.height - bleedPx * 2).coerceAtLeast(0)
            layout(logicalW, logicalH) {
                placeable.place(-bleedPx, -bleedPx)
            }
        }
        .graphicsLayer {
            this.alpha = alpha
            this.scaleX = scale
            this.scaleY = scale
            this.translationX = translationX
            this.transformOrigin = TransformOrigin(1f, 0.5f)
            this.clip = false
        }
        .padding(bleed)
}

@Composable
private fun TopBar(
    scrollBehavior: ScrollBehavior,
    backdrop: LayerBackdrop?,
    barColor: Color,
    editing: Boolean,
    canAdd: Boolean,
    onStartEdit: () -> Unit,
    onDoneEdit: () -> Unit,
    onOpenAdd: () -> Unit,
    onReset: () -> Unit,
) {
    // Single spring-driven cross-dissolve inside one container:
    // - TopAppBar's native Row sees a single child, so spacedBy gaps never pop in/out.
    // - Symmetric 0.52/0.48 crossover ensures the old group fades out before the new group
    //   fades in, so 5 buttons never appear simultaneously.
    // - unclippedTransitionLayer preserves 16dp of RenderNode bleed during fades and removes
    //   graphicsLayer completely once settled, preventing any press-shadow clipping.
    val editProgress by animateFloatAsState(
        targetValue = if (editing) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.88f,
            stiffness = 380f,
        ),
        label = "homeTopBarEditProgress",
    )
    val shiftPx = with(LocalDensity.current) { 10.dp.toPx() }
    val normalAlpha = ((0.52f - editProgress) / 0.52f).coerceIn(0f, 1f)
    val editAlpha = ((editProgress - 0.48f) / 0.52f).coerceIn(0f, 1f)
    val normalScale = 0.88f + 0.12f * normalAlpha
    val editScale = 0.88f + 0.12f * editAlpha
    val normalShiftX = (1f - normalAlpha) * shiftPx
    val editShiftX = (1f - editAlpha) * shiftPx

    BlurredBar(backdrop = backdrop, scrollBehavior = scrollBehavior) {
        TopAppBar(
            color = barColor,
            title = stringResource(if (editing) R.string.home_edit_title else R.string.app_name),
            actions = {
                Box(contentAlignment = Alignment.CenterEnd) {
                    if (normalAlpha > 0.005f) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(TopAppBarDefaults.ActionItemSpacing),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.unclippedTransitionLayer(
                                alpha = 1f,
                                scale = normalScale,
                                translationX = normalShiftX,
                            ),
                        ) {
                            IconButton(
                                onClick = { if (!editing) onStartEdit() },
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = stringResource(R.string.home_edit_action),
                                    tint = colorScheme.labelPrimary,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            RebootListPopupCoui()
                        }
                    }
                    if (editAlpha > 0.005f) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(TopAppBarDefaults.ActionItemSpacing),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.unclippedTransitionLayer(
                                alpha = 1f,
                                scale = editScale,
                                translationX = editShiftX,
                            ),
                        ) {
                            if (canAdd) {
                                IconButton(
                                    onClick = { if (editing) onOpenAdd() },
                                ) {
                                    Icon(
                                        imageVector = COUIIcons.Add,
                                        contentDescription = stringResource(R.string.home_edit_add_card),
                                        tint = colorScheme.labelPrimary,
                                    )
                                }
                            }
                            IconButton(
                                onClick = { if (editing) onReset() },
                            ) {
                                Icon(
                                    imageVector = COUIIcons.Reset,
                                    contentDescription = stringResource(R.string.home_edit_reset),
                                    tint = colorScheme.labelPrimary,
                                )
                            }
                            // Optically centered 2dp checkmark (COUIIcons.Basic.Check is offset right by 2dp).
                            IconButton(
                                onClick = { if (editing) onDoneEdit() },
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = stringResource(R.string.home_edit_done),
                                    tint = colorScheme.primary,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
            },
            scrollBehavior = scrollBehavior,
            showDivider = false,
        )
    }
}

@Composable
private fun StatusCard(
    state: HomeUiState,
    actions: HomeActions,
    size: HomeCardSize = HomeCardSize.WIDE,
    modifier: Modifier = Modifier,
) {
    val accent = accentColor()
    val isCompact = size == HomeCardSize.COMPACT
    val isTall = size == HomeCardSize.TALL_SQUARE
    val isLarge = size == HomeCardSize.LARGE
    val heightMod = when (size) {
        HomeCardSize.COMPACT -> Modifier.fillMaxHeight().heightIn(min = BentoCompactSlotHeight)
        HomeCardSize.TALL_SQUARE -> Modifier.fillMaxHeight().heightIn(min = BentoTallHeroHeight)
        HomeCardSize.WIDE -> Modifier.height(126.dp)
        HomeCardSize.LARGE -> Modifier.height(BentoTallHeroHeight)
    }
    Column(modifier = modifier) {
        when {
            state.ksuVersion != null -> {
                val workingState = buildString {
                    if (state.isSafeMode) {
                        append(" [${stringResource(id = R.string.safe_mode)}]")
                    }
                    if (state.isLateLoadMode) {
                        append(" [${stringResource(id = R.string.jailbreak_mode)}]")
                    }
                }
                val workingMode = when (state.lkmMode) {
                    null -> null
                    true -> "LKM"
                    else -> "GKI"
                }
                val workingText = "${stringResource(id = R.string.home_working)}$workingState"
                val heroTint = glassHeroCardColor(accent)
                val heroBg = LocalHeroBgState.current
                val livePreview = LocalCustomBgLivePreview.current
                val hasHeroImg = heroBg.active && heroBg.bitmap != null
                val heroDim = (livePreview?.heroBgDimOverride ?: heroBg.dimAlpha).coerceIn(0f, 0.75f)
                val heroTitleColor = if (hasHeroImg) Color.White else Color.Unspecified
                val heroSubColor = if (hasHeroImg) Color.White.copy(alpha = 0.86f) else colorScheme.labelSecondary
                val heroModeColor = if (hasHeroImg) {
                    Color.White.copy(alpha = 0.92f)
                } else if (isCompact) {
                    colorScheme.labelSecondary
                } else {
                    colorScheme.labelPrimary
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(heightMod),
                    colors = CardDefaults.defaultColors(color = heroTint),
                    onClick = {
                        if (!state.isLateLoadMode) {
                            actions.onInstallClick()
                        }
                    },
                    showIndication = !state.isLateLoadMode,
                    pressFeedbackType = PressFeedbackType.Tilt
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (hasHeroImg && heroBg.bitmap != null) {
                            androidx.compose.foundation.Image(
                                bitmap = heroBg.bitmap,
                                contentDescription = null,
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        androidx.compose.ui.graphics.Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Black.copy(alpha = heroDim * 0.85f),
                                                Color.Black.copy(alpha = (heroDim * 1.15f).coerceAtMost(0.85f)),
                                            ),
                                        ),
                                    ),
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .offset(
                                    x = when (size) {
                                        HomeCardSize.COMPACT -> 14.dp
                                        HomeCardSize.TALL_SQUARE -> 20.dp
                                        HomeCardSize.WIDE -> 27.dp
                                        HomeCardSize.LARGE -> 28.dp
                                    },
                                    y = when (size) {
                                        HomeCardSize.COMPACT -> 16.dp
                                        HomeCardSize.TALL_SQUARE -> 22.dp
                                        HomeCardSize.WIDE -> 31.dp
                                        HomeCardSize.LARGE -> 30.dp
                                    },
                                ),
                            contentAlignment = Alignment.BottomEnd
                        ) {
                            Icon(
                                modifier = Modifier.size(
                                    when (size) {
                                        HomeCardSize.COMPACT -> 58.dp
                                        HomeCardSize.TALL_SQUARE -> 86.dp
                                        HomeCardSize.WIDE -> 110.dp
                                        HomeCardSize.LARGE -> 136.dp
                                    }
                                ),
                                imageVector = Icons.Rounded.CheckCircleOutline,
                                tint = if (hasHeroImg) {
                                    Color.White.copy(alpha = 0.34f)
                                } else {
                                    accent.copy(alpha = if (isCompact) 0.72f else if (isTall) 0.85f else 1f)
                                },
                                contentDescription = null
                            )
                        }
                        if (workingMode != null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(
                                        horizontal = if (isCompact) 14.dp else 16.dp,
                                        vertical = if (isCompact) 10.dp else 14.dp,
                                    ),
                                contentAlignment = Alignment.BottomStart,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = workingMode,
                                        fontSize = if (isCompact) 12.sp else 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = heroModeColor,
                                    )
                                    if (isLarge && state.systemInfo.selinuxStatus.isNotBlank()) {
                                        Text(
                                            text = "·  SELinux ${state.systemInfo.selinuxStatus}",
                                            fontSize = 13.sp,
                                            color = heroSubColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    horizontal = if (isCompact) 14.dp else 16.dp,
                                    vertical = if (isCompact) 12.dp else 14.dp,
                                ),
                            contentAlignment = Alignment.TopStart,
                        ) {
                            Column {
                                Text(
                                    text = workingText,
                                    fontSize = when (size) {
                                        HomeCardSize.COMPACT -> 16.sp
                                        HomeCardSize.TALL_SQUARE -> 20.sp
                                        HomeCardSize.WIDE -> 22.sp
                                        HomeCardSize.LARGE -> 26.sp
                                    },
                                    fontWeight = FontWeight.SemiBold,
                                    color = heroTitleColor,
                                    maxLines = if (isTall || isLarge) 2 else 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(if (isCompact) 2.dp else 4.dp))
                                Text(
                                    text = if (isCompact || isTall) {
                                        "${state.ksuVersion}-${state.kernelUAPIVersion}"
                                    } else {
                                        stringResource(
                                            R.string.home_working_version,
                                            "${state.ksuVersion}-${state.kernelUAPIVersion}"
                                        )
                                    },
                                    fontSize = when (size) {
                                        HomeCardSize.COMPACT -> 12.sp
                                        HomeCardSize.TALL_SQUARE -> 13.sp
                                        HomeCardSize.WIDE -> 15.sp
                                        HomeCardSize.LARGE -> 15.sp
                                    },
                                    color = heroSubColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (isLarge && state.systemInfo.kernelVersion.isNotBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = state.systemInfo.kernelVersion,
                                        fontSize = 12.sp,
                                        color = heroSubColor,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                if (state.showCustomLkmBadge && !isCompact) {
                                    Spacer(Modifier.height(6.dp))
                                    StatusTag(
                                        label = stringResource(R.string.home_lkm_custom),
                                        contentColor = if (isDynamicColor) {
                                            colorScheme.labelPrimary
                                        } else if (isInDarkTheme()) {
                                            Color(0xFFA9C6FF)
                                        } else {
                                            Color(0xFF0B2D6B)
                                        },
                                        backgroundColor = if (isDynamicColor) {
                                            colorScheme.secondaryContainer
                                        } else if (isInDarkTheme()) {
                                            Color(0xFF1E3A66)
                                        } else {
                                            Color(0xFFC7DBFF)
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            state.kernelVersion.isGKI() -> {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (isTall) Modifier.fillMaxHeight() else Modifier)
                        .glassCardModifier(),
                    colors = glassCardColors(),
                    onClick = {
                        if (!state.isLateLoadMode) {
                            actions.onInstallClick()
                        }
                    },
                    showIndication = !state.isLateLoadMode,
                    pressFeedbackType = PressFeedbackType.Tilt
                ) {
                    BasicComponent(
                        title = stringResource(R.string.home_not_installed),
                        summary = stringResource(R.string.home_click_to_install),
                        startAction = {
                            Icon(
                                Icons.Rounded.ErrorOutline,
                                stringResource(R.string.home_not_installed),
                                modifier = Modifier.padding(end = 6.dp),
                                tint = colorScheme.labelPrimary,
                            )
                        },
                        endActions = {
                            if (state.isSELinuxPermissive) {
                                TextButton(
                                    text = stringResource(R.string.home_jailbreak),
                                    onClick = actions.onJailbreakClick,
                                    colors = ButtonDefaults.textButtonColorsPrimary()
                                )
                            }
                        }
                    )
                }
            }

            else -> {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (isTall) Modifier.fillMaxHeight() else Modifier)
                        .glassCardModifier(),
                    colors = glassCardColors(),
                    onClick = {
                        if (!state.isLateLoadMode) {
                            actions.onInstallClick()
                        }
                    },
                    showIndication = !state.isLateLoadMode,
                    pressFeedbackType = PressFeedbackType.Tilt
                ) {
                    BasicComponent(
                        title = stringResource(R.string.home_unsupported),
                        summary = stringResource(R.string.home_unsupported_reason),
                        startAction = {
                            Icon(
                                Icons.Rounded.ErrorOutline,
                                stringResource(R.string.home_unsupported),
                                modifier = Modifier.padding(end = 16.dp),
                                tint = colorScheme.labelPrimary,
                            )
                        }
                    )
                }
            }
        }
    }
}

/** Independent Superuser or Module counter card — restores the exact original text-only StatsRow style. */
@Composable
private fun CounterTileCard(
    count: Int?,
    label: String,
    size: HomeCardSize,
    targetPage: Int,
    modifier: Modifier = Modifier,
) {
    val mainState = LocalMainPagerState.current
    val displayCount = count?.toString() ?: "—"
    val isCompact = size == HomeCardSize.COMPACT

    Card(
        modifier = modifier
            .then(if (isCompact) Modifier.heightIn(min = 88.dp) else Modifier)
            .glassCardModifier(),
        colors = glassCardColors(),
        onClick = { mainState.animateToPage(targetPage) },
        pressFeedbackType = PressFeedbackType.Sink,
    ) {
        if (isCompact) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = displayCount,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.labelPrimary,
                )
                Text(
                    text = label,
                    fontSize = COUITheme.textStyles.bodyS.fontSize,
                    color = colorScheme.labelPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = label,
                    fontSize = COUITheme.textStyles.bodyS.fontSize,
                    color = colorScheme.labelPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = displayCount,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.labelPrimary,
                )
            }
        }
    }
}

@Composable
private fun QuickToolsCard(
    actions: HomeActions,
    modifier: Modifier = Modifier,
) {
    val items = listOf(
        Triple(Icons.Rounded.Science, stringResource(R.string.settings_ai_lab), actions.onOpenLab),
        Triple(Icons.Rounded.Shield, stringResource(R.string.lab_feature_zip_audit), actions.onOpenZipAudit),
        Triple(Icons.AutoMirrored.Rounded.Article, stringResource(R.string.settings_sulog), actions.onOpenSulog),
        Triple(Icons.Rounded.Memory, stringResource(R.string.partition_backup_title), actions.onOpenPartitionBackup),
    )
    Card(
        modifier = modifier.glassCardModifier(),
        colors = glassCardColors(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.home_card_quick_tools),
                fontSize = COUITheme.textStyles.headlineXS.fontSize,
                fontWeight = FontWeight.Medium,
                color = colorScheme.labelPrimary,
                modifier = Modifier.padding(horizontal = 2.dp),
            )
            items.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowItems.forEach { (icon, label, onClick) ->
                        QuickActionTile(
                            icon = icon,
                            label = label,
                            onClick = onClick,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(colorScheme.surface.copy(alpha = 0.65f))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) colorScheme.primary else colorScheme.disabledNeutral,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = if (enabled) colorScheme.labelPrimary else colorScheme.labelTertiary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun KernelFeaturesCard(
    features: KernelFeatureSummary,
    isActive: Boolean,
    size: HomeCardSize,
    modifier: Modifier = Modifier,
) {
    val enabledText = stringResource(R.string.home_feature_on)
    val disabledText = stringResource(R.string.home_feature_off)
    val unsupportedText = stringResource(R.string.home_feature_unavailable)
    val isCompact = size == HomeCardSize.COMPACT

    val rows = listOf(
        stringResource(R.string.settings_sucompat) to features.suCompatEnabled,
        stringResource(R.string.settings_kernel_umount) to features.kernelUmountEnabled,
        stringResource(R.string.settings_selinux_hide) to features.selinuxHideEnabled,
        stringResource(R.string.settings_sulog) to features.sulogEnabled,
    )

    Card(
        modifier = modifier.glassCardModifier(),
        colors = glassCardColors(),
    ) {
        if (isCompact) {
            val activeCount = rows.count { it.second == true }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.home_card_kernel_features),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.labelPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(6.dp))
                if (!isActive) {
                    Text(
                        text = stringResource(R.string.home_not_installed),
                        fontSize = 12.sp,
                        color = colorScheme.labelTertiary,
                    )
                } else {
                    Text(
                        text = "$activeCount / ${rows.size}",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.primary,
                    )
                    Text(
                        text = enabledText,
                        fontSize = 11.sp,
                        color = colorScheme.labelSecondary,
                    )
                }
            }
        } else {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.home_card_kernel_features),
                    fontSize = COUITheme.textStyles.headlineXS.fontSize,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.labelPrimary,
                )
                Spacer(Modifier.height(10.dp))
                if (!isActive) {
                    Text(
                        text = stringResource(R.string.home_not_installed),
                        fontSize = 13.sp,
                        color = colorScheme.labelTertiary,
                    )
                } else {
                    rows.forEachIndexed { idx, (label, enabled) ->
                        if (idx > 0) {
                            Spacer(Modifier.height(8.dp))
                            CardRowDivider()
                            Spacer(Modifier.height(8.dp))
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = label,
                                fontSize = 14.sp,
                                color = colorScheme.labelPrimary,
                                modifier = Modifier.weight(1f),
                            )
                            val statusText = when (enabled) {
                                true -> enabledText
                                false -> disabledText
                                null -> unsupportedText
                            }
                            val statusColor = when (enabled) {
                                true -> colorScheme.primary
                                false -> colorScheme.labelSecondary
                                null -> colorScheme.labelTertiary
                            }
                            Text(
                                text = statusText,
                                fontSize = 13.sp,
                                fontWeight = if (enabled == true) FontWeight.Medium else FontWeight.Normal,
                                color = statusColor,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StorageMemoryCard(
    metrics: DeviceMetrics,
    size: HomeCardSize,
    modifier: Modifier = Modifier,
) {
    val isCompact = size == HomeCardSize.COMPACT
    Card(
        modifier = modifier.glassCardModifier(),
        colors = glassCardColors(),
    ) {
        if (isCompact) {
            val ramPct = percentOf(metrics.ramUsedBytes, metrics.ramTotalBytes)
            val stoPct = percentOf(metrics.storageUsedBytes, metrics.storageTotalBytes)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.home_card_storage_memory),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.labelPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                CompactBarLine("RAM", ramPct)
                CompactBarLine("/data", stoPct)
            }
        } else {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(R.string.home_card_storage_memory),
                    fontSize = COUITheme.textStyles.headlineXS.fontSize,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.labelPrimary,
                )
                MetricBarRow(
                    label = stringResource(R.string.home_metric_ram),
                    usedBytes = metrics.ramUsedBytes,
                    totalBytes = metrics.ramTotalBytes,
                )
                MetricBarRow(
                    label = stringResource(R.string.home_metric_storage),
                    usedBytes = metrics.storageUsedBytes,
                    totalBytes = metrics.storageTotalBytes,
                )
            }
        }
    }
}

@Composable
private fun CompactBarLine(label: String, pct: Int) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                fontSize = 11.sp,
                color = colorScheme.labelSecondary,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = if (pct >= 0) "$pct%" else "—",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = colorScheme.labelPrimary,
            )
        }
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(colorScheme.primary.copy(alpha = 0.14f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = (pct.coerceIn(0, 100)) / 100f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(999.dp))
                    .background(colorScheme.primary),
            )
        }
    }
}

@Composable
private fun MetricBarRow(
    label: String,
    usedBytes: Long,
    totalBytes: Long,
) {
    val ratio = if (totalBytes > 0L) (usedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                fontSize = 13.sp,
                color = colorScheme.labelPrimary,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = if (totalBytes > 0L) {
                    "${formatGb(usedBytes)} / ${formatGb(totalBytes)}"
                } else {
                    "—"
                },
                fontSize = 12.sp,
                color = colorScheme.labelSecondary,
            )
        }
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(colorScheme.primary.copy(alpha = 0.14f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = ratio)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(999.dp))
                    .background(colorScheme.primary),
            )
        }
    }
}

@Composable
private fun BatteryThermalCard(
    metrics: DeviceMetrics,
    size: HomeCardSize,
    modifier: Modifier = Modifier,
) {
    val isCompact = size == HomeCardSize.COMPACT
    Card(
        modifier = modifier.glassCardModifier(),
        colors = glassCardColors(),
    ) {
        if (isCompact) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (metrics.batteryLevel >= 0) "${metrics.batteryLevel}%" else "—",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.labelPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = if (metrics.batteryCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                val tempText = metrics.batteryTempC?.let { String.format(Locale.US, "%.1f°C", it) } ?: "—"
                Text(
                    text = if (metrics.batteryCharging) {
                        "${stringResource(R.string.home_battery_charging)} · $tempText"
                    } else {
                        "${stringResource(R.string.home_card_battery_thermal)} · $tempText"
                    },
                    fontSize = 11.sp,
                    color = colorScheme.labelSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        } else {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (metrics.batteryCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.home_card_battery_thermal),
                        fontSize = COUITheme.textStyles.headlineXS.fontSize,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.labelPrimary,
                        modifier = Modifier.weight(1f),
                    )
                    if (metrics.batteryCharging) {
                        Text(
                            text = stringResource(R.string.home_battery_charging),
                            fontSize = 12.sp,
                            color = colorScheme.primary,
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MetricCell(
                        value = if (metrics.batteryLevel >= 0) "${metrics.batteryLevel}%" else "—",
                        label = stringResource(R.string.home_battery_level),
                        modifier = Modifier.weight(1f),
                    )
                    MetricCell(
                        value = metrics.batteryTempC?.let { String.format(Locale.US, "%.1f°C", it) } ?: "—",
                        label = stringResource(R.string.home_battery_temp),
                        modifier = Modifier.weight(1f),
                    )
                    MetricCell(
                        value = if (metrics.batteryVoltageMv > 0) "${metrics.batteryVoltageMv} mV" else "—",
                        label = stringResource(R.string.home_battery_voltage),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricCell(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(colorScheme.surface.copy(alpha = 0.60f))
            .padding(horizontal = 10.dp, vertical = 10.dp),
    ) {
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = colorScheme.labelPrimary,
            maxLines = 1,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            color = colorScheme.labelSecondary,
            maxLines = 1,
        )
    }
}

@Composable
private fun ModuleOverviewCard(
    summary: ModuleQuickSummary,
    isActive: Boolean,
    onExecuteAction: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.glassCardModifier(),
        colors = glassCardColors(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.home_card_module_overview),
                fontSize = COUITheme.textStyles.headlineXS.fontSize,
                fontWeight = FontWeight.Medium,
                color = colorScheme.labelPrimary,
            )
            Spacer(Modifier.height(6.dp))
            if (!isActive) {
                Text(
                    text = stringResource(R.string.home_not_installed),
                    fontSize = 13.sp,
                    color = colorScheme.labelTertiary,
                )
            } else {
                Text(
                    text = stringResource(
                        R.string.home_module_overview_counts,
                        summary.total,
                        summary.enabled,
                        summary.disabled,
                    ),
                    fontSize = 13.sp,
                    color = colorScheme.labelSecondary,
                )
                if (summary.actionModules.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    summary.actionModules.forEachIndexed { idx, mod ->
                        if (idx > 0) {
                            Spacer(Modifier.height(6.dp))
                            CardRowDivider()
                            Spacer(Modifier.height(6.dp))
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onExecuteAction(mod.id) }
                                .padding(vertical = 4.dp, horizontal = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = mod.name,
                                fontSize = 14.sp,
                                color = colorScheme.labelPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = stringResource(R.string.action),
                                tint = colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BootSlotInfoCard(
    details: BootSystemDetails,
    size: HomeCardSize,
    modifier: Modifier = Modifier,
) {
    val isCompact = size == HomeCardSize.COMPACT
    val slotLabel = when (details.slotSuffix.lowercase()) {
        "_a", "a" -> "A"
        "_b", "b" -> "B"
        else -> stringResource(R.string.home_boot_slot_single)
    }
    Card(
        modifier = modifier.glassCardModifier(),
        colors = glassCardColors(),
    ) {
        if (isCompact) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.home_boot_slot),
                    fontSize = 12.sp,
                    color = colorScheme.labelSecondary,
                )
                Text(
                    text = if (slotLabel.length == 1) "Slot $slotLabel" else slotLabel,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.labelPrimary,
                )
                Text(
                    text = "${formatUptime(details.uptimeMs)} · Android ${details.androidRelease.ifBlank { "—" }}",
                    fontSize = 11.sp,
                    color = colorScheme.labelSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        } else {
            val rows = listOf(
                stringResource(R.string.home_boot_slot) to slotLabel,
                stringResource(R.string.home_boot_uptime) to formatUptime(details.uptimeMs),
                stringResource(R.string.home_boot_android) to details.androidRelease.ifBlank { "—" },
                stringResource(R.string.home_boot_patch) to details.securityPatch.ifBlank { "—" },
                stringResource(R.string.home_boot_verified) to details.verifiedBootState.ifBlank { "—" },
            )
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.home_card_boot_slot_info),
                    fontSize = COUITheme.textStyles.headlineXS.fontSize,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.labelPrimary,
                )
                Spacer(Modifier.height(10.dp))
                rows.forEachIndexed { idx, (label, value) ->
                    if (idx > 0) {
                        Spacer(Modifier.height(8.dp))
                        CardRowDivider()
                        Spacer(Modifier.height(8.dp))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = label,
                            fontSize = 14.sp,
                            color = colorScheme.labelPrimary,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = value,
                            fontSize = 13.sp,
                            color = colorScheme.labelSecondary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickRebootCard(
    isRootAvailable: Boolean,
    onRequestReboot: (reason: String, labelRes: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val entries = listOf(
        Triple(Icons.Rounded.RestartAlt, R.string.reboot_soft, "soft_reboot"),
        Triple(Icons.Rounded.PowerSettingsNew, R.string.reboot, ""),
        Triple(Icons.Rounded.SettingsBackupRestore, R.string.reboot_recovery, "recovery"),
        Triple(Icons.Rounded.Build, R.string.reboot_bootloader, "bootloader"),
    )
    Card(
        modifier = modifier.glassCardModifier(),
        colors = glassCardColors(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.home_card_quick_reboot),
                fontSize = COUITheme.textStyles.headlineXS.fontSize,
                fontWeight = FontWeight.Medium,
                color = colorScheme.labelPrimary,
                modifier = Modifier.padding(horizontal = 2.dp),
            )
            entries.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowItems.forEach { (icon, labelRes, reason) ->
                        QuickActionTile(
                            icon = icon,
                            label = stringResource(labelRes),
                            enabled = isRootAvailable,
                            onClick = { onRequestReboot(reason, labelRes) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

/** Uptime & CPU load Bento card: 1x1 bold hero uptime tile OR 2x1 dual-metric split card. */
@Composable
private fun UptimeLoadCard(
    details: BootSystemDetails,
    size: HomeCardSize = HomeCardSize.COMPACT,
    modifier: Modifier = Modifier,
) {
    val uptimeText = formatUptime(details.uptimeMs)
    val loadText = details.loadAvg1m.ifBlank { "—" }
    val coresText = if (details.cpuCores > 0) "${details.cpuCores}C" else "—"
    val isCompact = size == HomeCardSize.COMPACT

    Card(
        modifier = modifier
            .then(if (isCompact) Modifier.heightIn(min = BentoCompactSlotHeight) else Modifier)
            .glassCardModifier(),
        colors = glassCardColors(),
    ) {
        if (isCompact) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.home_uptime_label),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.labelSecondary,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        imageVector = Icons.Rounded.Speed,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(
                    text = uptimeText,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.labelPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "$coresText · ${stringResource(R.string.home_load_label)} $loadText",
                    fontSize = 11.sp,
                    color = colorScheme.labelSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.home_uptime_label),
                        fontSize = 12.sp,
                        color = colorScheme.labelSecondary,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = uptimeText,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.labelPrimary,
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.End,
                ) {
                    Text(
                        text = "CPU $coresText · ${stringResource(R.string.home_load_label)}",
                        fontSize = 12.sp,
                        color = colorScheme.labelSecondary,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = loadText,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.primary,
                    )
                }
            }
        }
    }
}

/** Active network transport & local IPv4 Bento card: 1x1 compact badge OR 2x1 wide strip. */
@Composable
private fun NetworkStatusCard(
    details: BootSystemDetails,
    size: HomeCardSize = HomeCardSize.COMPACT,
    modifier: Modifier = Modifier,
) {
    val (icon, labelRes, online) = when (details.networkTransport) {
        "wifi" -> Triple(Icons.Rounded.Wifi, R.string.home_network_wifi, true)
        "cellular" -> Triple(Icons.Rounded.SignalCellularAlt, R.string.home_network_cellular, true)
        "ethernet" -> Triple(Icons.Rounded.Wifi, R.string.home_network_ethernet, true)
        else -> Triple(Icons.Rounded.WifiOff, R.string.home_network_offline, false)
    }
    val ipText = details.localIp.ifBlank { "—" }
    val ifaceText = details.networkInterface.ifBlank { "—" }
    val isCompact = size == HomeCardSize.COMPACT

    Card(
        modifier = modifier
            .then(if (isCompact) Modifier.heightIn(min = BentoCompactSlotHeight) else Modifier)
            .glassCardModifier(),
        colors = glassCardColors(),
    ) {
        if (isCompact) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.home_card_network_status),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = colorScheme.labelSecondary,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (online) colorScheme.primary else colorScheme.labelTertiary,
                        modifier = Modifier.size(16.dp),
                    )
                }
                Text(
                    text = stringResource(labelRes),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.labelPrimary,
                    maxLines = 1,
                )
                Text(
                    text = ipText,
                    fontSize = 11.sp,
                    color = colorScheme.labelSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (online) colorScheme.primary else colorScheme.labelTertiary,
                    modifier = Modifier.size(24.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(labelRes),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.labelPrimary,
                    )
                    Text(
                        text = "$ifaceText · $ipText",
                        fontSize = 12.sp,
                        color = colorScheme.labelSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/** Direct shortcut card for App Profile Templates and Hidden Apps (1x1 or 2x1). */
@Composable
private fun ProfileShortcutsCard(
    actions: HomeActions,
    size: HomeCardSize = HomeCardSize.COMPACT,
    modifier: Modifier = Modifier,
) {
    val isCompact = size == HomeCardSize.COMPACT
    Card(
        modifier = modifier
            .then(if (isCompact) Modifier.heightIn(min = BentoCompactSlotHeight) else Modifier)
            .glassCardModifier(),
        colors = glassCardColors(),
        onClick = if (isCompact) actions.onOpenTemplates else null,
        pressFeedbackType = if (isCompact) PressFeedbackType.Sink else PressFeedbackType.None,
    ) {
        if (isCompact) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Column {
                    Text(
                        text = stringResource(R.string.settings_profile_template),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.labelPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.hidden_apps_title),
                        fontSize = 11.sp,
                        color = colorScheme.labelSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QuickActionTile(
                    icon = Icons.Rounded.Tune,
                    label = stringResource(R.string.settings_profile_template),
                    onClick = actions.onOpenTemplates,
                    modifier = Modifier.weight(1f),
                )
                QuickActionTile(
                    icon = Icons.Rounded.VisibilityOff,
                    label = stringResource(R.string.hidden_apps_title),
                    onClick = actions.onOpenHiddenApps,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/** 2x2 info chip grid displaying Android release, API level, security patch, and primary ABI. */
@Composable
private fun SystemBuildCard(
    details: BootSystemDetails,
    modifier: Modifier = Modifier,
) {
    val chips = listOf(
        stringResource(R.string.home_build_android) to details.androidRelease.ifBlank { "—" },
        stringResource(R.string.home_build_sdk) to if (details.sdkInt > 0) "API ${details.sdkInt}" else "—",
        stringResource(R.string.home_build_patch) to details.securityPatch.ifBlank { "—" },
        stringResource(R.string.home_build_abi) to details.abi.ifBlank { "—" },
    )
    Card(
        modifier = modifier.glassCardModifier(),
        colors = glassCardColors(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.home_card_system_build),
                fontSize = COUITheme.textStyles.headlineXS.fontSize,
                fontWeight = FontWeight.Medium,
                color = colorScheme.labelPrimary,
                modifier = Modifier.padding(horizontal = 2.dp),
            )
            chips.chunked(2).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    row.forEach { (label, value) ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colorScheme.surface.copy(alpha = 0.55f))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                color = colorScheme.labelSecondary,
                                maxLines = 1,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = value,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colorScheme.labelPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SupportLinks(
    onOpenUrl: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val learnMoreUrl = stringResource(R.string.home_learn_kernelsu_url)

    Card(
        modifier = modifier.glassCardModifier(),
        colors = glassCardColors(),
    ) {
        ArrowPreference(
            title = stringResource(R.string.home_support_title),
            summary = stringResource(R.string.home_support_content),
            onClick = { onOpenUrl("https://ifdian.net/a/XenonSU") },
        )
        ArrowPreference(
            title = stringResource(R.string.home_learn_kernelsu),
            summary = stringResource(R.string.home_click_to_learn_kernelsu),
            onClick = { onOpenUrl(learnMoreUrl) },
        )
    }
}

@Composable
private fun InfoTextRow(
    title: String,
    content: String,
    bottomPadding: Dp = 24.dp,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = bottomPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text(
                text = title,
                fontSize = COUITheme.textStyles.headlineXS.fontSize,
                fontWeight = FontWeight.Medium,
                color = colorScheme.labelPrimary,
            )
            Text(
                text = content,
                fontSize = COUITheme.textStyles.bodyM.fontSize,
                color = colorScheme.labelSecondaryVariant,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}

@Composable
private fun DeviceInfoCard(
    systemInfo: SystemInfo,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.glassCardModifier(),
        colors = glassCardColors(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            InfoTextRow(
                title = stringResource(R.string.home_manager_version),
                content = systemInfo.managerVersion,
            )
            InfoTextRow(
                title = stringResource(R.string.home_kernel),
                content = systemInfo.kernelVersion,
            )
            InfoTextRow(
                title = stringResource(R.string.home_device_model),
                content = systemInfo.deviceModel,
            )
            val hideFingerprint = me.weishu.kernelsu.data.repository.SettingsRepositoryImpl().hideFingerprint
            var fingerprintRevealed by remember { mutableStateOf(false) }
            if (fingerprintRevealed) {
                LaunchedEffect(Unit) {
                    delay(5_000)
                    fingerprintRevealed = false
                }
            }
            val fingerprintText = if (!hideFingerprint || fingerprintRevealed) {
                systemInfo.fingerprint
            } else {
                maskFingerprintMiddle(systemInfo.fingerprint)
            }
            InfoTextRow(
                title = stringResource(R.string.home_fingerprint),
                content = fingerprintText,
                bottomPadding = 0.dp,
                modifier = if (hideFingerprint) {
                    Modifier.pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val start = down.uptimeMillis
                            var heldMs = 0L
                            while (true) {
                                val event = awaitPointerEvent()
                                val stillDown = event.changes.any { it.pressed }
                                heldMs = (event.changes.firstOrNull()?.uptimeMillis ?: start) - start
                                if (!stillDown) break
                            }
                            if (heldMs >= 3_000L) {
                                fingerprintRevealed = true
                            }
                        }
                    }
                } else {
                    Modifier
                },
            )
        }
    }
}

@Composable
private fun SecurityInfoCard(
    systemInfo: SystemInfo,
    size: HomeCardSize = HomeCardSize.WIDE,
    modifier: Modifier = Modifier,
) {
    val isCompact = size == HomeCardSize.COMPACT
    val selinuxDisplay = when (systemInfo.selinuxStatus) {
        "Enforcing" -> stringResource(R.string.selinux_status_enforcing)
        "Permissive" -> stringResource(R.string.selinux_status_permissive)
        "Disabled" -> stringResource(R.string.selinux_status_disabled)
        else -> stringResource(R.string.selinux_status_unknown)
    }
    val seccompDisplay = when (systemInfo.seccompStatus) {
        -1 -> stringResource(R.string.seccomp_status_not_supported)
        0 -> stringResource(R.string.seccomp_status_disabled)
        1 -> stringResource(R.string.seccomp_status_strict)
        2 -> stringResource(R.string.seccomp_status_filter)
        else -> stringResource(R.string.seccomp_status_unknown)
    }

    Card(
        modifier = modifier.glassCardModifier(),
        colors = glassCardColors(),
    ) {
        if (isCompact) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "SELinux",
                    fontSize = 12.sp,
                    color = colorScheme.labelSecondary,
                )
                Text(
                    text = selinuxDisplay,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (systemInfo.selinuxStatus == "Permissive") colorScheme.error else colorScheme.labelPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "Seccomp · $seccompDisplay",
                    fontSize = 11.sp,
                    color = colorScheme.labelSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        } else {
            Column(modifier = Modifier.padding(16.dp)) {
                InfoTextRow(
                    title = stringResource(R.string.home_selinux_status),
                    content = selinuxDisplay,
                )
                InfoTextRow(
                    title = stringResource(R.string.home_seccomp_status),
                    content = seccompDisplay,
                    bottomPadding = 0.dp,
                )
            }
        }
    }
}

private fun percentOf(used: Long, total: Long): Int =
    if (total > 0L) ((used * 100L) / total).toInt().coerceIn(0, 100) else -1

private fun formatGb(bytes: Long): String {
    val gb = bytes.toDouble() / (1024.0 * 1024.0 * 1024.0)
    return String.format(Locale.US, "%.1f GB", gb)
}

private fun formatUptime(uptimeMs: Long): String {
    val totalMinutes = (uptimeMs / 60_000L).coerceAtLeast(0L)
    val days = totalMinutes / (60L * 24L)
    val hours = (totalMinutes % (60L * 24L)) / 60L
    val minutes = totalMinutes % 60L
    return when {
        days > 0 -> "${days}d ${hours}h"
        hours > 0 -> "${hours}h ${minutes}m"
        else -> "${minutes}m"
    }
}

@Preview(name = "Activated")
@Composable
private fun StatusCardActivatedPreview() {
    StatusCard(
        state = previewHomeScreenState(ksuVersion = 12345, lkmMode = true),
        actions = HomeActions({}, {})
    )
}

@Preview(name = "Not Activated")
@Composable
private fun StatusCardNotActivatedPreview() {
    StatusCard(state = previewHomeScreenState(ksuVersion = null, lkmMode = null), actions = HomeActions({}, {}))
}

@Preview(name = "Permissive")
@Composable
private fun StatusCardPermissivePreview() {
    StatusCard(
        state = previewHomeScreenState(ksuVersion = null, lkmMode = null, selinuxStatus = "Permissive"),
        actions = HomeActions({}, {})
    )
}

@Preview(name = "Jailbreak")
@Composable
private fun StatusCardJailbreakPreview() {
    StatusCard(
        state = previewHomeScreenState(ksuVersion = 12345, lkmMode = true, isLateLoadMode = true),
        actions = HomeActions({}, {})
    )
}

private val previewSystemInfo = SystemInfo(
    kernelVersion = "6.12.23-android16-5-g123456789000-abogki123456789-4k",
    managerVersion = "3.0.0 (30000)",
    deviceModel = "Xiaomi 17 Pro Max",
    fingerprint = "Xiaomi/popsicle/popsicle:16/BQ2A.250705.001-BP2A.250605.031.A3/OS3.0.313.0.WPBCNXM:user/release-keys",
    selinuxStatus = "Enforcing",
    seccompStatus = 2
)

private val previewUriHandler = object : UriHandler {
    override fun openUri(uri: String) {}
}

@Composable
private fun HomeScreenPreviewContent(
    ksuVersion: Int?,
    lkmMode: Boolean?,
    isSafeMode: Boolean = false,
    isLateLoadMode: Boolean = false,
    selinuxStatus: String = "Enforcing",
) {
    CompositionLocalProvider(LocalUriHandler provides previewUriHandler) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val actions = HomeActions({}, {})
            StatusCard(
                state = previewHomeScreenState(
                    ksuVersion = ksuVersion,
                    lkmMode = lkmMode,
                    isSafeMode = isSafeMode,
                    isLateLoadMode = isLateLoadMode,
                    selinuxStatus = selinuxStatus,
                ),
                actions = actions
            )
            DeviceInfoCard(
                systemInfo = previewSystemInfo.copy(selinuxStatus = selinuxStatus),
                modifier = Modifier.fillMaxWidth(),
            )
            SecurityInfoCard(
                systemInfo = previewSystemInfo.copy(selinuxStatus = selinuxStatus),
                modifier = Modifier.fillMaxWidth(),
            )
            SupportLinks(
                onOpenUrl = {},
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Preview(name = "Home Activated", showBackground = true)
@Composable
private fun HomeScreenActivatedPreview() {
    HomeScreenPreviewContent(ksuVersion = 12345, lkmMode = true)
}

@Preview(name = "Home Not Activated", showBackground = true)
@Composable
private fun HomeScreenNotActivatedPreview() {
    HomeScreenPreviewContent(ksuVersion = null, lkmMode = null)
}

@Preview(name = "Home Permissive", showBackground = true)
@Composable
private fun HomeScreenPermissivePreview() {
    HomeScreenPreviewContent(ksuVersion = null, lkmMode = null, selinuxStatus = "Permissive")
}

@Preview(name = "Home Jailbreak", showBackground = true)
@Composable
private fun HomeScreenJailbreakPreview() {
    HomeScreenPreviewContent(ksuVersion = 12345, lkmMode = true, isLateLoadMode = true)
}

private fun previewHomeScreenState(
    ksuVersion: Int?,
    lkmMode: Boolean?,
    isSafeMode: Boolean = false,
    isLateLoadMode: Boolean = false,
    selinuxStatus: String = "Enforcing",
) = HomeUiState(
    kernelVersion = KernelVersion(6, 1, 0),
    ksuVersion = ksuVersion,
    lkmMode = lkmMode,
    isLkmBundled = lkmMode == true,
    isManager = true,
    isManagerPrBuild = false,
    isKernelPrBuild = false,
    requiresNewKernel = false,
    requiresNewManager = false,
    isRootAvailable = ksuVersion != null,
    isSafeMode = isSafeMode,
    isLateLoadMode = isLateLoadMode,
    checkUpdateEnabled = false,
    latestVersionInfo = LatestVersionInfo(),
    currentManagerVersionCode = 10000,
    systemInfo = previewSystemInfo.copy(selinuxStatus = selinuxStatus),
    kernelUAPIVersion = 1,
    managerUAPIVersion = 1,
)

private fun maskFingerprintMiddle(fingerprint: String): String {
    if (fingerprint.length <= 10) return "*".repeat(fingerprint.length)
    return fingerprint.take(6) + "********" + fingerprint.takeLast(4)
}
