package me.weishu.kernelsu.ui.screen.superuser

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import me.weishu.kernelsu.R
import me.weishu.kernelsu.data.model.AppInfo
import me.weishu.kernelsu.ui.component.AppIconImage
import me.weishu.kernelsu.ui.component.ListPopupDefaults
import me.weishu.kernelsu.ui.component.ScrollToTopOnChange
import me.weishu.kernelsu.ui.component.SearchStatus
import me.weishu.kernelsu.ui.component.miuix.SearchBarInline
import me.weishu.kernelsu.ui.component.miuix.SearchBox
import me.weishu.kernelsu.ui.component.miuix.SearchPager
import me.weishu.kernelsu.ui.component.statustag.StatusTag
import me.weishu.kernelsu.ui.theme.LocalEnableBlur
import me.weishu.kernelsu.ui.theme.accentColor
import me.weishu.kernelsu.ui.theme.isInDarkTheme
import me.weishu.kernelsu.ui.util.BlurredBar
import me.weishu.kernelsu.ui.util.ownerNameForUid
import me.weishu.kernelsu.ui.util.rememberBlurBackdrop
import me.weishu.kernelsu.ui.viewmodel.AppSortType
import io.github.suqi8.coui.kmp.basic.BasicComponent
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.DropdownImpl
import io.github.suqi8.coui.kmp.basic.HorizontalDivider
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.InfiniteProgressIndicator
import io.github.suqi8.coui.kmp.basic.ListPopupColumn
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.PopupPositionProvider
import io.github.suqi8.coui.kmp.basic.PullToRefresh
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.basic.rememberPullToRefreshState
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.basic.ArrowRight
import io.github.suqi8.coui.kmp.icon.extended.MoreCircle
import io.github.suqi8.coui.kmp.icon.extended.Notes
import io.github.suqi8.coui.kmp.icon.extended.GridView
import io.github.suqi8.coui.kmp.icon.extended.Sort
import io.github.suqi8.coui.kmp.overlay.OverlayListPopup
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme
import io.github.suqi8.coui.kmp.utils.overScrollVertical
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import io.github.suqi8.coui.kmp.basic.FloatingActionButton
import androidx.compose.animation.core.animateFloatAsState
import me.weishu.kernelsu.ui.util.LocalCustomBgActive
import me.weishu.kernelsu.ui.util.glassCardColors
import me.weishu.kernelsu.ui.util.glassCardModifier
import me.weishu.kernelsu.ui.util.pageContainerColor

@Composable
fun SuperUserPagerCoui(
    uiState: SuperUserUiState,
    actions: SuperUserActions,
    bottomInnerPadding: Dp,
) {
    val searchStatus = uiState.searchStatus
    // Inline filtering: the field narrows this page instead of pushing the full-screen search.
    // A group survives when any of its packages matches, and it is kept whole - the row is the
    // app the user recognises, not one of its package names.
    var query by remember { mutableStateOf("") }
    val visibleGroups = remember(uiState.groupedApps, query) {
        val q = query.trim()
        if (q.isEmpty()) uiState.groupedApps else uiState.groupedApps.filter { group ->
            group.apps.any { app ->
                app.label.contains(q, ignoreCase = true) ||
                    app.packageName.contains(q, ignoreCase = true)
            }
        }
    }
    val enableBlur = LocalEnableBlur.current
    val density = LocalDensity.current

    val scrollBehavior = COUIScrollBehavior()
    val dynamicTopPadding by remember {
        derivedStateOf { 12.dp * (1f - scrollBehavior.state.collapsedFraction) }
    }

    val backdrop = rememberBlurBackdrop(enableBlur)
    val blurActive = backdrop != null
    val customBgActive = LocalCustomBgActive.current
    val barColor = if (blurActive || customBgActive) Color.Transparent else colorScheme.backgroundWithCard

    // Hoisted above the Scaffold: the floating button lives in its own slot, outside the
    // content lambda, and needs the same list state the list is scrolled with.
    val lazyListState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = pageContainerColor(),
        topBar = {
            BlurredBar(backdrop = backdrop, scrollBehavior = scrollBehavior) {
                searchStatus.TopAppBarAnim(backgroundColor = barColor) {
                    TopAppBar(
                        color = barColor,
                        title = stringResource(R.string.superuser),
                        actions = {
                            // Moved out of navigationIcon: COUI reserves the bar's left side for
                            // the back button, so this action sits with the other toolbar icons.
                            // Lets the user hide apps from this list entirely, so an app someone
                            // does not want seen never shows up here at all.
                            IconButton(
                                onClick = actions.onOpenHiddenApps,
                            ) {
                                Icon(
                                    imageVector = COUIIcons.GridView,
                                    tint = colorScheme.labelPrimary,
                                    contentDescription = stringResource(R.string.hidden_apps_title)
                                )
                            }
                            IconButton(
                                onClick = actions.onOpenSulog,
                            ) {
                                Icon(
                                    imageVector = COUIIcons.Notes,
                                    tint = colorScheme.labelPrimary,
                                    contentDescription = stringResource(R.string.settings_sulog)
                                )
                            }
                            Box {
                                val showSortPopup = remember { mutableStateOf(false) }
                                // The trigger comes first, the overlay second — the same order the
                                // module page uses. COUI's OverlayListPopup anchors to the sibling
                                // laid out before it; with the popup declared first the anchor was
                                // unresolved while it opened, and the bar re-measured, which is what
                                // pushed the button sideways.
                                IconButton(
                                    onClick = { showSortPopup.value = true },
                                    holdDownState = showSortPopup.value,
                                ) {
                                    Icon(
                                        imageVector = COUIIcons.Sort,
                                        tint = colorScheme.labelPrimary,
                                        contentDescription = stringResource(R.string.menu_sort)
                                    )
                                }
                                OverlayListPopup(
                                    show = showSortPopup.value,
                                    popupPositionProvider = ListPopupDefaults.MenuPositionProvider,
                                    alignment = PopupPositionProvider.Align.TopEnd,
                                    onDismissRequest = { showSortPopup.value = false },
                                    content = {
                                        ListPopupColumn {
                                            val sortEntries = listOf(
                                                AppSortType.NAME to R.string.sort_by_name,
                                                AppSortType.PACKAGE_NAME to R.string.sort_by_package_name,
                                                AppSortType.INSTALL_TIME to R.string.sort_by_install_time,
                                                AppSortType.UPDATE_TIME to R.string.sort_by_update_time,
                                            )
                                            val sortConfig = uiState.sortConfig
                                            val sortGroupSize = sortEntries.size + 1

                                            sortEntries.forEachIndexed { index, (type, resId) ->
                                                DropdownImpl(
                                                    text = stringResource(resId),
                                                    optionSize = sortGroupSize,
                                                    isSelected = sortConfig.sortType == type,
                                                    index = index,
                                                    onSelectedIndexChange = {
                                                        actions.onUpdateSortConfig(sortConfig.withType(type))
                                                        showSortPopup.value = false
                                                    }
                                                )
                                            }

                                            HorizontalDivider(
                                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                                                thickness = 1.5.dp,
                                            )

                                            DropdownImpl(
                                                text = stringResource(R.string.sort_reverse),
                                                optionSize = sortGroupSize,
                                                isSelected = sortConfig.reversed,
                                                index = sortEntries.size,
                                                onSelectedIndexChange = {
                                                    actions.onUpdateSortConfig(sortConfig.toggleReversed())
                                                    showSortPopup.value = false
                                                }
                                            )
                                        }
                                    }
                                )
                            }

                            Box {
                                val showTopPopup = remember { mutableStateOf(false) }
                                // Same order as the sort box: trigger first, overlay second.
                                IconButton(
                                    onClick = { showTopPopup.value = true },
                                    holdDownState = showTopPopup.value,
                                ) {
                                    Icon(
                                        imageVector = COUIIcons.MoreCircle,
                                        tint = colorScheme.labelPrimary,
                                        contentDescription = null
                                    )
                                }
                                OverlayListPopup(
                                    show = showTopPopup.value,
                                    popupPositionProvider = ListPopupDefaults.MenuPositionProvider,
                                    alignment = PopupPositionProvider.Align.TopEnd,
                                    onDismissRequest = {
                                        showTopPopup.value = false
                                    },
                                    content = {
                                        val isMultiUser = uiState.userIds.size > 1
                                        val size = if (isMultiUser) 2 else 1
                                        ListPopupColumn {
                                            DropdownImpl(
                                                text = stringResource(R.string.show_system_apps),
                                                isSelected = uiState.showSystemApps,
                                                optionSize = size,
                                                onSelectedIndexChange = {
                                                    actions.onToggleShowSystemApps()
                                                    showTopPopup.value = false
                                                },
                                                index = 0
                                            )
                                            if (isMultiUser) {
                                                DropdownImpl(
                                                    text = stringResource(R.string.show_only_primary_user_apps),
                                                    isSelected = uiState.showOnlyPrimaryUserApps,
                                                    optionSize = size,
                                                    onSelectedIndexChange = {
                                                        actions.onToggleShowOnlyPrimaryUserApps()
                                                        showTopPopup.value = false
                                                    },
                                                    index = 1
                                                )
                                            }
                                        }
                                    }
                                )
                            }
                        },
                        scrollBehavior = scrollBehavior,
                        bottomContent = {
                            Box(
                                modifier = Modifier
                                    .alpha(if (searchStatus.isCollapsed()) 1f else 0f)
                                    .onGloballyPositioned { coordinates ->
                                        with(density) {
                                            val newOffsetY = coordinates.positionInWindow().y.toDp()
                                            if (searchStatus.offsetY != newOffsetY) {
                                                actions.onSearchStatusChange(searchStatus.copy(offsetY = newOffsetY))
                                            }
                                        }
                                    }
                                    .then(
                                        if (searchStatus.isCollapsed()) {
                                            Modifier.pointerInput(Unit) {
                                                detectTapGestures {
                                                    actions.onSearchStatusChange(searchStatus.copy(current = SearchStatus.Status.EXPANDING))
                                                }
                                            }
                                        } else Modifier,
                                    ),
                            ) {
                                SearchBarInline(query, { query = it }, searchBarTopPadding = dynamicTopPadding)
                            }
                        },
                        showDivider = false,
                    )
                }
            }
        },
        popupHost = {
            val expandedSearchUids = remember { mutableStateOf(setOf<Int>()) }
            LaunchedEffect(uiState.searchResults) {
                expandedSearchUids.value = uiState.searchResults
                    .filter { it.apps.size > 1 }
                    .map { it.uid }
                    .toSet()
            }
            searchStatus.SearchPager(
                onSearchStatusChange = actions.onSearchStatusChange,
                defaultResult = {
                    val imeBottomPadding = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
                    if (uiState.recentlyInstalledResults.isNotEmpty()) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .overScrollVertical(),
                        ) {
                            item {
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = stringResource(R.string.recently_installed),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colorScheme.labelSecondaryVariant,
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                                )
                            }
                            items(uiState.recentlyInstalledResults, key = { it.uid }, contentType = { "recent-group" }) { group ->
                                Column {
                                    GroupItem(
                                        group = group,
                                        onToggleExpand = {},
                                    ) {
                                        actions.onOpenProfile(group)
                                    }
                                    AnimatedVisibility(
                                        visible = group.apps.size > 1,
                                        enter = expandVertically() + fadeIn(),
                                        exit = shrinkVertically() + fadeOut()
                                    ) {
                                        Column {
                                            group.apps.forEach { app ->
                                                SimpleAppItem(app = app)
                                            }
                                            Spacer(Modifier.height(6.dp))
                                        }
                                    }
                                }
                            }
                            item {
                                Spacer(Modifier.height(maxOf(bottomInnerPadding, imeBottomPadding)))
                            }
                        }
                    }
                },
                searchBarTopPadding = dynamicTopPadding,
            ) {
                val imeBottomPadding = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .overScrollVertical(),
                ) {
                    item {
                        Spacer(Modifier.height(6.dp))
                    }
                    items(uiState.searchResults, key = { it.uid }, contentType = { "group" }) { group ->
                        val expanded = expandedSearchUids.value.contains(group.uid)
                        AnimatedVisibility(
                            visible = uiState.searchResults.isNotEmpty(),
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Column {
                                GroupItem(
                                    group = group,
                                    onToggleExpand = {
                                        if (group.apps.size > 1) {
                                            expandedSearchUids.value =
                                                if (expanded) expandedSearchUids.value - group.uid else expandedSearchUids.value + group.uid
                                        }
                                    },
                                ) {
                                    actions.onOpenProfile(group)
                                }
                                AnimatedVisibility(
                                    visible = expanded && group.apps.size > 1,
                                    enter = expandVertically() + fadeIn(),
                                    exit = shrinkVertically() + fadeOut()
                                ) {
                                    Column {
                                        group.apps.forEach { app ->
                                            SimpleAppItem(
                                                app = app,
                                                matched = group.matchedIdentifiers.contains(app.displayIdentifier),
                                            )
                                        }
                                        Spacer(Modifier.height(6.dp))
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Spacer(Modifier.height(maxOf(bottomInnerPadding, imeBottomPadding)))
                    }
                }
            }
        },
        floatingActionButton = {
            // Same look and place as the module page's install button: COUI's own
            // FloatingActionButton, which brings the squircle corner, the primary fill, the press
            // scale and the COUI 17 backdrop blur. Only shown once the list is long enough that
            // scrolling back by hand would be tedious.
            val visible by remember {
                derivedStateOf {
                    val info = lazyListState.layoutInfo
                    val first = info.visibleItemsInfo.firstOrNull()?.index ?: 0
                    first >= ScrollToTopThreshold
                }
            }
            // Displacement, not layout animation.
            //
            // AnimatedVisibility's slideIn/slideOut moves the button by changing its layout
            // offset, and this slot measures its child: the button is clipped the moment it
            // travels past its own width, which is exactly what the entering spring does when it
            // overshoots. Translating in graphicsLayer keeps the measured size fixed, so the
            // whole travel - overshoot included - stays on screen.
            val slide by animateFloatAsState(
                targetValue = if (visible) 0f else 1f,
                animationSpec = if (visible) {
                    // Loose, so it overshoots and settles like something thrown in.
                    spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessLow)
                } else {
                    // Straight out, no bounce: leaving should not draw attention.
                    tween(durationMillis = 220, easing = FastOutLinearInEasing)
                },
                label = "scrollToTopSlide",
            )
            if (slide < 1f) {
                FloatingActionButton(
                    modifier = Modifier
                        .padding(bottom = bottomInnerPadding + 4.dp, end = 20.dp)
                        .graphicsLayer { translationX = size.width * slide },
                    onClick = {
                        scope.launch { lazyListState.animateScrollToItem(0) }
                    },
                ) {
                    Icon(
                        Icons.Rounded.KeyboardArrowUp,
                        stringResource(R.string.scroll_to_top),
                    )
                }
            }
        },
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout).only(WindowInsetsSides.Horizontal)
    ) { innerPadding ->
        val layoutDirection = LocalLayoutDirection.current
        searchStatus.SearchBox {
            val refreshTick = remember { mutableIntStateOf(0) }
            val latestGroupedApps = rememberUpdatedState(uiState.groupedApps)
            val latestRefreshing = rememberUpdatedState(uiState.isRefreshing)
            ScrollToTopOnChange(
                lazyListState,
                uiState.sortConfig,
                uiState.showSystemApps,
                uiState.showOnlyPrimaryUserApps,
                refreshTick.intValue,
                isBusy = { latestRefreshing.value },
            ) { latestGroupedApps.value }
            val pullToRefreshState = rememberPullToRefreshState()
            val refreshTexts = listOf(
                stringResource(R.string.refresh_pulling),
                stringResource(R.string.refresh_release),
                stringResource(R.string.refresh_refresh),
                stringResource(R.string.refresh_complete),
            )

            val expandedUids = remember { mutableStateOf(setOf<Int>()) }
            PullToRefresh(
                isRefreshing = uiState.isRefreshing,
                pullToRefreshState = pullToRefreshState,
                onRefresh = {
                    actions.onRefresh()
                    refreshTick.intValue++
                },
                refreshTexts = refreshTexts,
                contentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding() + 6.dp,
                    start = innerPadding.calculateStartPadding(layoutDirection),
                    end = innerPadding.calculateEndPadding(layoutDirection)
                ),
            ) {
                Box(modifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier) {
                    LazyColumn(
                        state = lazyListState,
                        modifier = Modifier
                            .fillMaxHeight()
                            .scrollEndHaptic()
                            .overScrollVertical()
                            .nestedScroll(scrollBehavior.nestedScrollConnection),
                        contentPadding = PaddingValues(
                            top = innerPadding.calculateTopPadding() + 6.dp,
                            start = innerPadding.calculateStartPadding(layoutDirection),
                            end = innerPadding.calculateEndPadding(layoutDirection)
                        ),
                        overscrollEffect = null,
                    ) {
                        if (visibleGroups.isEmpty() && !uiState.hasLoaded) {
                            // The first scan happens after the screen appears, and COUI's pull-to-
                            // refresh indicator only reacts to a gesture and to the END of a refresh,
                            // so without this the page was simply blank until the list arrived.
                            item(key = "loading", contentType = "loading") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 48.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    InfiniteProgressIndicator(color = colorScheme.primary)
                                }
                            }
                        }
                        items(visibleGroups, key = { it.uid }, contentType = { "group" }) { group ->
                            val expanded = expandedUids.value.contains(group.uid)
                            Column {
                                GroupItem(
                                    group = group,
                                    onToggleExpand = {
                                        if (group.apps.size > 1) {
                                            expandedUids.value =
                                                if (expanded) expandedUids.value - group.uid else expandedUids.value + group.uid
                                        }
                                    }
                                ) {
                                    actions.onOpenProfile(group)
                                }
                                AnimatedVisibility(
                                    visible = expanded && group.apps.size > 1,
                                    enter = expandVertically() + fadeIn(),
                                    exit = shrinkVertically() + fadeOut()
                                ) {
                                    Column {
                                        group.apps.forEach { app ->
                                            SimpleAppItem(app = app)
                                        }
                                        Spacer(Modifier.height(6.dp))
                                    }
                                }
                            }
                        }
                        item {
                            Spacer(Modifier.height(bottomInnerPadding))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SimpleAppItem(
    app: AppInfo,
    matched: Boolean = false,
) {
    Row {
        Box(
            modifier = Modifier
                .padding(start = 12.dp)
                .width(6.dp)
                .height(24.dp)
                .align(Alignment.CenterVertically)
                .clip(RoundedCornerShape(16.dp))
                .background(if (matched) colorScheme.primary else colorScheme.containerTheme)
        )
        Card(
            modifier = Modifier
                .padding(start = 6.dp, end = 12.dp, bottom = 6.dp)
                .glassCardModifier(),
            colors = glassCardColors(),
        ) {
            BasicComponent(
                title = app.label,
                summary = app.displayIdentifier,
                startAction = {
                    AppIconImage(
                        packageInfo = app.packageInfo,
                        label = app.label,
                        modifier = Modifier
                            .padding(end = 2.dp)
                            .size(40.dp)
                    )
                },
                insideMargin = PaddingValues(horizontal = 9.dp)
            )
        }
    }
}

@Composable
private fun GroupItem(
    group: GroupedApps,
    onToggleExpand: () -> Unit,
    onClickPrimary: () -> Unit,
) {
    // ROOT is the one state that grants elevation, so it carries the accent fill exactly like the
    // module "META" tag. The rest stay secondary tints. accentColor() is the theme primary unless
    // "follow the icon" is on, in which case the tag takes the launcher mark's colour.
    val accent = accentColor()
    val rootBg = accent
    val rootFg = colorScheme.labelOnColor
    // UMOUNT: a flat light grey with white text. It used to be a 55% secondaryContainer, which read
    // as another grey chip next to the accent one and carried no meaning of its own.
    val unmountBg = if (isInDarkTheme()) Color.White.copy(alpha = 0.22f) else Color(0xFFBDBDBD)
    val unmountFg = Color.White
    val customBg = accent.copy(alpha = 0.18f)
    val customFg = colorScheme.labelPrimary

    val userId = group.uid / 100000
    val tags = remember(group.anyAllowSu, group.shouldUmount, group.anyCustom, userId, accent, unmountBg) {
        buildList {
            if (group.anyAllowSu) add(StatusMeta("ROOT", rootBg, rootFg))
            if (group.shouldUmount) add(StatusMeta("UMOUNT", unmountBg, unmountFg))
            if (group.anyCustom) add(StatusMeta("CUSTOM", customBg, customFg))
            // USER shares UMOUNT's flat grey: both are plain facts about the row rather than
            // states the user granted, so they must not compete with the accent ROOT chip.
            if (userId != 0) add(StatusMeta("USER $userId", unmountBg, unmountFg))
        }
    }
    Card(
        modifier = Modifier
            .padding(horizontal = 12.dp)
            .padding(bottom = 12.dp)
            .glassCardModifier(),
        colors = glassCardColors(),
        onClick = onClickPrimary,
        onLongPress = if (group.apps.size > 1) onToggleExpand else null,
        showIndication = true,
        insideMargin = PaddingValues(start = 10.dp, end = 16.dp, top = 8.dp, bottom = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppIconImage(
                packageInfo = group.primary.packageInfo,
                label = group.primary.label,
                modifier = Modifier
                    .padding(end = 10.dp)
                    .size(48.dp)
            )
            Column(
                modifier = Modifier
                    .weight(1f),
            ) {
                Text(
                    text = if (group.apps.size > 1) ownerNameForUid(group.uid) else group.primary.label,
                    modifier = Modifier.basicMarquee(),
                    fontWeight = FontWeight(550),
                    color = colorScheme.labelPrimary,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = if (group.apps.size > 1) {
                        stringResource(R.string.group_contains_apps, group.apps.size)
                    } else {
                        group.primary.displayIdentifier
                    },
                    modifier = Modifier
                        .basicMarquee(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight(550),
                    color = colorScheme.labelSecondaryVariant,
                    maxLines = 1,
                    softWrap = false
                )
            }
            if (tags.isNotEmpty()) {
                Column(
                    modifier = Modifier.padding(start = 16.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    tags.forEach { tag ->
                        StatusTag(
                            label = tag.label,
                            backgroundColor = tag.bg,
                            contentColor = tag.fg
                        )
                    }
                }
            }
            val layoutDirection = LocalLayoutDirection.current
            Image(
                modifier = Modifier
                    .graphicsLayer {
                        if (layoutDirection == LayoutDirection.Rtl) scaleX = -1f
                    }
                    .padding(start = 8.dp)
                    .size(width = 10.dp, height = 16.dp),
                imageVector = COUIIcons.Basic.ArrowRight,
                contentDescription = null,
                colorFilter = ColorFilter.tint(colorScheme.labelTertiary),
            )
        }
    }
}

/**
 * How many rows the list must have scrolled past before the jump-to-top button appears.
 *
 * Counted in items, not pixels: the rows are one fixed height, and "fifteen apps" is what was
 * asked for. A pixel threshold would mean something different on every density.
 */
private const val ScrollToTopThreshold = 15
