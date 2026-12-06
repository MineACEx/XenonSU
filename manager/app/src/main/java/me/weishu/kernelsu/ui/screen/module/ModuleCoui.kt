package me.weishu.kernelsu.ui.screen.module

import android.annotation.SuppressLint
import android.app.Activity.RESULT_OK
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.graphics.graphicsLayer
import io.github.suqi8.coui.kmp.basic.TabRow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.weishu.kernelsu.data.plugin.PluginZipInspection
import me.weishu.kernelsu.data.plugin.XenonPluginStore
import me.weishu.kernelsu.ui.navigation3.LocalNavigator
import me.weishu.kernelsu.ui.navigation3.Route
import me.weishu.kernelsu.ui.screen.plugin.InstalledPluginsListContent
import me.weishu.kernelsu.ui.screen.plugin.PluginInstallConfirmDialog
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.FixedScale
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.coui.CardRowDivider
import me.weishu.kernelsu.data.model.Module
import me.weishu.kernelsu.data.model.ModuleUpdateInfo
import me.weishu.kernelsu.data.repository.isSoftRebootPreferred
import me.weishu.kernelsu.ui.component.ListPopupDefaults
import me.weishu.kernelsu.ui.component.ObserveAsEvents
import me.weishu.kernelsu.ui.component.ScrollToTopOnChange
import me.weishu.kernelsu.ui.component.SearchStatus
import me.weishu.kernelsu.ui.component.dialog.rememberConfirmDialog
import me.weishu.kernelsu.ui.component.dialog.rememberLoadingDialog
import me.weishu.kernelsu.ui.component.miuix.SearchBarInline
import me.weishu.kernelsu.ui.component.miuix.SearchBox
import me.weishu.kernelsu.ui.component.miuix.SearchPager
import me.weishu.kernelsu.ui.theme.LocalEnableBlur
import me.weishu.kernelsu.ui.theme.LocalModuleDescriptionMaxLines
import me.weishu.kernelsu.ui.theme.isInDarkTheme
import me.weishu.kernelsu.ui.util.BlurredBar
import me.weishu.kernelsu.ui.util.LocalCustomBgActive
import me.weishu.kernelsu.ui.util.getFileName
import me.weishu.kernelsu.ui.util.glassCardColors
import me.weishu.kernelsu.ui.util.glassCardModifier
import me.weishu.kernelsu.ui.util.pageContainerColor
import me.weishu.kernelsu.ui.util.reboot
import me.weishu.kernelsu.ui.util.rememberBlurBackdrop
import me.weishu.kernelsu.ui.util.ModuleTranslationState
import me.weishu.kernelsu.ui.util.ModuleTranslationStore
import io.github.suqi8.coui.kmp.basic.ButtonDefaults
import io.github.suqi8.coui.kmp.basic.Card
import io.github.suqi8.coui.kmp.basic.DropdownImpl
import io.github.suqi8.coui.kmp.basic.FloatingActionButton
import io.github.suqi8.coui.kmp.basic.FloatingActionButtonDefaults
import io.github.suqi8.coui.kmp.basic.DividerDefaults
import io.github.suqi8.coui.kmp.basic.HorizontalDivider
import io.github.suqi8.coui.kmp.basic.Icon
import io.github.suqi8.coui.kmp.basic.IconButton
import io.github.suqi8.coui.kmp.basic.ListPopupColumn
import io.github.suqi8.coui.kmp.basic.COUIScrollBehavior
import io.github.suqi8.coui.kmp.basic.PopupPositionProvider
import io.github.suqi8.coui.kmp.basic.PullToRefresh
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.SnackbarDuration
import io.github.suqi8.coui.kmp.basic.SnackbarHost
import io.github.suqi8.coui.kmp.basic.SnackbarHostState
import io.github.suqi8.coui.kmp.basic.SnackbarResult
import io.github.suqi8.coui.kmp.basic.Switch
import io.github.suqi8.coui.kmp.basic.Text
import io.github.suqi8.coui.kmp.theme.COUIRoundCorner
import io.github.suqi8.coui.kmp.squircle.SquircleShape
import io.github.suqi8.coui.kmp.basic.TagViewDefaults
import io.github.suqi8.coui.kmp.basic.TagView
import io.github.suqi8.coui.kmp.basic.TextButton
import io.github.suqi8.coui.kmp.basic.TextField
import io.github.suqi8.coui.kmp.basic.TopAppBar
import io.github.suqi8.coui.kmp.basic.rememberPullToRefreshState
import io.github.suqi8.coui.kmp.blur.layerBackdrop
import io.github.suqi8.coui.kmp.icon.COUIIcons
import io.github.suqi8.coui.kmp.icon.extended.Delete
import io.github.suqi8.coui.kmp.icon.extended.Translate
import io.github.suqi8.coui.kmp.basic.CircularProgressIndicator
import io.github.suqi8.coui.kmp.icon.extended.Download
import io.github.suqi8.coui.kmp.icon.extended.Sort
import io.github.suqi8.coui.kmp.icon.extended.Undo
import io.github.suqi8.coui.kmp.icon.extended.UploadCloud
import io.github.suqi8.coui.kmp.overlay.OverlayDialog
import io.github.suqi8.coui.kmp.overlay.OverlayListPopup
import io.github.suqi8.coui.kmp.theme.COUITheme.colorScheme
import io.github.suqi8.coui.kmp.utils.overScrollVertical
import io.github.suqi8.coui.kmp.utils.scrollEndHaptic

@SuppressLint("StringFormatInvalid", "LocalContextGetResourceValueCall")
@Composable
fun ModulePagerCoui(
    translations: Map<String, ModuleTranslationState>,
    uiState: ModuleUiState,
    confirmDialogState: ModuleConfirmDialogState?,
    moduleEvent: Flow<ModuleEffect>,
    actions: ModuleActions,
    bottomInnerPadding: Dp,
) {
    val modules = uiState.moduleList
    val navigator = LocalNavigator.current
    var activeExtTab by rememberSaveable { mutableIntStateOf(0) } // 0 = System Modules, 1 = Manager Plugins
    var pluginSortActionFirst by rememberSaveable { mutableStateOf(false) }
    var pluginSortEnabledFirst by rememberSaveable { mutableStateOf(true) }
    val showPluginSortPopup = remember { mutableStateOf(false) }
    val extTabs = listOf(
        stringResource(R.string.ext_tab_modules),
        stringResource(R.string.ext_tab_plugins),
    )
    var pendingPluginInspection by remember { mutableStateOf<PluginZipInspection?>(null) }
    // Inline filtering: the field narrows this list rather than opening the full-screen search.
    // The query lives here because the field sits above the list it acts on.
    var query by remember { mutableStateOf("") }
    val visibleModules = remember(modules, query) {
        val q = query.trim()
        if (q.isEmpty()) modules else modules.filter { module ->
            module.name.contains(q, ignoreCase = true) ||
                module.description.contains(q, ignoreCase = true) ||
                module.id.contains(q, ignoreCase = true)
        }
    }
    val searchStatus = uiState.searchStatus

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val density = LocalDensity.current
    val enableBlur = LocalEnableBlur.current

    val installPromptWithName = stringResource(R.string.module_install_prompt_with_name, "%s")
    val confirmDialog = rememberConfirmDialog(
        onConfirm = {
            when (val request = confirmDialogState?.request) {
                is ModuleConfirmRequest.Uninstall -> {
                    actions.onUninstallModule(request.module)
                }

                is ModuleConfirmRequest.Update -> {
                    actions.onConfirmUpdate(request)
                }

                null -> Unit
            }
        },
        onDismiss = actions.onDismissConfirmRequest,
    )

    val scrollBehavior = COUIScrollBehavior()
    val dynamicTopPadding by remember {
        derivedStateOf { 12.dp * (1f - scrollBehavior.state.collapsedFraction) }
    }

    val shortcutState = rememberModuleShortcutState(context)
    val showShortcutDialog = remember { mutableStateOf(false) }

    val pickShortcutIconLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        shortcutState.updateIconUri(uri?.toString())
    }

    val pluginScope = rememberCoroutineScope()
    val pluginZipPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            pluginScope.launch(Dispatchers.IO) {
                val staged = XenonPluginStore.copyUriToCache(context, uri)
                val inspected = staged.mapCatching { XenonPluginStore.inspectZipFile(it).getOrThrow() }
                withContext(Dispatchers.Main) {
                    inspected.onSuccess { pendingPluginInspection = it }
                        .onFailure { err ->
                            android.widget.Toast.makeText(
                                context,
                                err.message ?: "Invalid plugin ZIP",
                                android.widget.Toast.LENGTH_LONG,
                            ).show()
                        }
                }
            }
        }
    }

    LaunchedEffect(confirmDialogState) {
        confirmDialogState?.let {
            confirmDialog.showConfirm(
                title = it.title,
                content = it.content,
                markdown = it.markdown,
                html = it.html,
                confirm = it.confirm,
                dismiss = it.dismiss,
                restricted = it.restricted,
            )
        }
    }

    val scope = rememberCoroutineScope()
    val snackbarJob = remember { mutableStateOf<Job?>(null) }
    ObserveAsEvents(moduleEvent) { event ->
        when (event) {
            is ModuleEffect.Toast -> {
                Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
            }

            is ModuleEffect.SnackBar -> {
                // Cancel the previous reboot snackbar so a new one replaces it instead of queueing
                snackbarJob.value?.cancel()
                snackbarHostState.newestSnackbarData()?.dismiss()
                // Soft reboot keeps the jailbreak and still applies module changes
                val softReboot = isSoftRebootPreferred()
                snackbarJob.value = scope.launch {
                    val result = snackbarHostState.showSnackbar(
                        message = event.message,
                        actionLabel = context.getString(if (softReboot) R.string.reboot_soft else R.string.reboot),
                        duration = SnackbarDuration.Long,
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        reboot(if (softReboot) "soft_reboot" else "")
                    }
                }
            }
        }
    }

    fun onModuleAddShortcut(module: Module, type: ShortcutType) {
        shortcutState.bindModule(module)
        shortcutState.selectType(type)
        showShortcutDialog.value = true
    }

    val listState = rememberLazyListState()
    val refreshTick = remember { mutableIntStateOf(0) }

    val backdrop = rememberBlurBackdrop(enableBlur)
    val blurActive = backdrop != null
    val customBgActive = LocalCustomBgActive.current
    val barColor = if (blurActive || customBgActive) Color.Transparent else colorScheme.backgroundWithCard

    Scaffold(
        containerColor = pageContainerColor(),
        topBar = {
            BlurredBar(backdrop = backdrop, scrollBehavior = scrollBehavior) {
                searchStatus.TopAppBarAnim(backgroundColor = barColor) {
                    TopAppBar(
                        color = barColor,
                        title = stringResource(R.string.nav_extensions),
                        actions = {
                            if (activeExtTab == 0) {
                                IconButton(
                                    onClick = actions.onOpenRepo,
                                ) {
                                    Icon(
                                        imageVector = COUIIcons.Download,
                                        tint = colorScheme.labelPrimary,
                                        contentDescription = null
                                    )
                                }
                                Box {
                                    val showTopPopup = remember { mutableStateOf(false) }
                                    IconButton(
                                        onClick = { showTopPopup.value = true },
                                        holdDownState = showTopPopup.value
                                    ) {
                                        Icon(
                                            imageVector = COUIIcons.Sort,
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
                                            ListPopupColumn {
                                                DropdownImpl(
                                                    text = stringResource(R.string.module_sort_action_first),
                                                    optionSize = 2,
                                                    isSelected = uiState.sortActionFirst,
                                                    onSelectedIndexChange = {
                                                        actions.onToggleSortActionFirst()
                                                        showTopPopup.value = false
                                                    },
                                                    index = 0
                                                )
                                                DropdownImpl(
                                                    text = stringResource(R.string.module_sort_enabled_first),
                                                    optionSize = 2,
                                                    isSelected = uiState.sortEnabledFirst,
                                                    onSelectedIndexChange = {
                                                        actions.onToggleSortEnabledFirst()
                                                        showTopPopup.value = false
                                                    },
                                                    index = 1
                                                )
                                            }
                                        }
                                    )
                                }
                            } else {
                                IconButton(
                                    onClick = { navigator.push(Route.PluginStore) },
                                ) {
                                    Icon(
                                        imageVector = COUIIcons.Download,
                                        tint = colorScheme.labelPrimary,
                                        contentDescription = stringResource(R.string.plugin_tab_store),
                                    )
                                }
                                Box {
                                    IconButton(
                                        onClick = { showPluginSortPopup.value = true },
                                        holdDownState = showPluginSortPopup.value,
                                    ) {
                                        Icon(
                                            imageVector = COUIIcons.Sort,
                                            tint = colorScheme.labelPrimary,
                                            contentDescription = stringResource(R.string.module_sort_action_first),
                                        )
                                    }
                                    OverlayListPopup(
                                        show = showPluginSortPopup.value,
                                        popupPositionProvider = ListPopupDefaults.MenuPositionProvider,
                                        alignment = PopupPositionProvider.Align.TopEnd,
                                        onDismissRequest = {
                                            showPluginSortPopup.value = false
                                        },
                                        content = {
                                            ListPopupColumn {
                                                DropdownImpl(
                                                    text = stringResource(R.string.module_sort_action_first),
                                                    optionSize = 2,
                                                    isSelected = pluginSortActionFirst,
                                                    onSelectedIndexChange = {
                                                        pluginSortActionFirst = !pluginSortActionFirst
                                                        showPluginSortPopup.value = false
                                                    },
                                                    index = 0
                                                )
                                                DropdownImpl(
                                                    text = stringResource(R.string.module_sort_enabled_first),
                                                    optionSize = 2,
                                                    isSelected = pluginSortEnabledFirst,
                                                    onSelectedIndexChange = {
                                                        pluginSortEnabledFirst = !pluginSortEnabledFirst
                                                        showPluginSortPopup.value = false
                                                    },
                                                    index = 1
                                                )
                                            }
                                        }
                                    )
                                }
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
        floatingActionButton = {
            if (activeExtTab == 1) {
                FloatingActionButton(
                    modifier = Modifier.padding(bottom = bottomInnerPadding + 4.dp, end = 20.dp),
                    onClick = { pluginZipPicker.launch(arrayOf("application/zip", "*/*")) },
                ) {
                    Icon(
                        Icons.Rounded.Add,
                        stringResource(R.string.plugin_import_zip),
                    )
                }
            } else if (uiState.installButtonVisible) {
                val moduleInstall = stringResource(id = R.string.module_install)
                val confirmTitle = stringResource(R.string.module)
                var zipUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
                val confirmDialog = rememberConfirmDialog(
                    onConfirm = {
                        actions.onOpenFlash(zipUris)
                    }
                )
                val selectZipLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartActivityForResult()
                ) { activityResult ->
                    val uris = mutableListOf<Uri>()
                    if (activityResult.resultCode != RESULT_OK) {
                        return@rememberLauncherForActivityResult
                    }
                    val data = activityResult.data ?: return@rememberLauncherForActivityResult
                    val clipData = data.clipData

                    if (clipData != null) {
                        for (i in 0 until clipData.itemCount) {
                            clipData.getItemAt(i)?.uri?.let { uris.add(it) }
                        }
                    } else {
                        data.data?.let { uris.add(it) }
                    }

                    if (uris.size == 1) {
                        actions.onOpenFlash(listOf(uris.first()))
                    } else if (uris.size > 1) {
                        // multiple files selected
                        zipUris = uris
                        val moduleNames = uris.mapIndexed { index, uri -> "\n${index + 1}. ${uri.getFileName(context)}" }.joinToString("")
                        val confirmContent = installPromptWithName.format(moduleNames)
                        confirmDialog.showConfirm(
                            title = confirmTitle,
                            content = confirmContent
                        )
                    }
                }
                // COUI's own floating action button: it owns the squircle corner, the primary
                // fill, the press scale and the COUI 17 backdrop blur. The previous wrapper added
                // a hairline border and forced CircleShape, which turned it into the Miuix-era
                // blue disc and hid the COUI shape.
                FloatingActionButton(
                    // The extra 20dp above the content inset floated the button well above the bar; 4dp keeps it
                    // just clear of the capsule.
                    modifier = Modifier.padding(bottom = bottomInnerPadding + 4.dp, end = 20.dp),
                    onClick = {
                        // Select the zip files to install
                        val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                            type = "application/zip"
                            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                        }
                        selectZipLauncher.launch(intent)
                    },
                ) {
                    Icon(
                        Icons.Rounded.Add,
                        moduleInstall,
                    )
                }
            }
        },
        popupHost = {
            searchStatus.SearchPager(
                onSearchStatusChange = actions.onSearchStatusChange,
                defaultResult = {},
                searchBarTopPadding = dynamicTopPadding,
            ) {
                val imeBottomPadding = WindowInsets.ime.asPaddingValues().calculateBottomPadding()
                ModuleList(
                    modifier = Modifier
                        .fillMaxSize()
                        .overScrollVertical(),
                    translations = translations,
                    modules = uiState.searchResults,
                    updateInfoMap = uiState.updateInfo,
                    actions = actions,
                    onModuleAddShortcut = ::onModuleAddShortcut,
                    contentPadding = PaddingValues(
                        top = 6.dp,
                        start = 0.dp,
                        end = 0.dp,
                        bottom = maxOf(bottomInnerPadding, imeBottomPadding),
                    ),
                )
            }
        },
        snackbarHost = {
            SnackbarHost(
                state = snackbarHostState,
                modifier = if (uiState.installButtonVisible) {
                    Modifier
                } else {
                    // No FAB slot to stack above: keep the snackbar clear of the main bottom bar.
                    Modifier.padding(bottom = bottomInnerPadding + 20.dp)
                },
            )
        },
        contentWindowInsets = WindowInsets.systemBars.add(WindowInsets.displayCutout).only(WindowInsetsSides.Horizontal)
    ) { innerPadding ->
        if (uiState.magiskInstalled) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    stringResource(R.string.module_magisk_conflict),
                    textAlign = TextAlign.Center,
                )
            }
            return@Scaffold
        }
        val layoutDirection = LocalLayoutDirection.current
        val pluginListState = rememberLazyListState()
        val tabSlotHeight = 52.dp
        val topPadding = innerPadding.calculateTopPadding()
        val topPaddingPx = with(density) { topPadding.toPx() }
        val tabSlotHeightPx = with(density) { tabSlotHeight.toPx() }
        val offScreenOffsetPx = topPaddingPx + tabSlotHeightPx + with(density) { 64.dp.toPx() }
        val item0HeightsPx = remember { FloatArray(2) }
        // Track the active list's continuous scroll offset so the TabRow genuinely scrolls
        // smoothly all the way off the top of the screen with the page (never stuck inside
        // TopAppBar), while staying outside AnimatedContent so it never slides sideways.
        val activeScrollOffsetPx by remember(activeExtTab, listState, pluginListState, offScreenOffsetPx) {
            derivedStateOf {
                val st = if (activeExtTab == 1) pluginListState else listState
                val idx = st.firstVisibleItemIndex
                if (idx == 0) {
                    val h = st.layoutInfo.visibleItemsInfo.firstOrNull()?.size?.toFloat() ?: 0f
                    if (h > 0f) item0HeightsPx[activeExtTab] = h
                    st.firstVisibleItemScrollOffset.toFloat()
                } else if (idx == 1) {
                    val item0H = item0HeightsPx[activeExtTab]
                    if (item0H > 0f) (item0H + st.firstVisibleItemScrollOffset.toFloat()).coerceAtMost(offScreenOffsetPx)
                    else offScreenOffsetPx
                } else {
                    offScreenOffsetPx
                }
            }
        }
        val listTopPadding = topPadding + tabSlotHeight + 18.dp

        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier),
        ) {
            AnimatedContent(
                targetState = activeExtTab,
                modifier = Modifier.fillMaxSize(),
                transitionSpec = {
                    val forward = targetState > initialState
                    val slideSpec = spring<androidx.compose.ui.unit.IntOffset>(
                        dampingRatio = 0.88f,
                        stiffness = 380f,
                    )
                    (slideInHorizontally(slideSpec) { w -> if (forward) w / 4 else -w / 4 } +
                        fadeIn(tween(180))) togetherWith
                        (slideOutHorizontally(slideSpec) { w -> if (forward) -w / 4 else w / 4 } +
                            fadeOut(tween(140)))
                },
                label = "extensionsPageSwitch",
            ) { tab ->
                if (tab == 1) {
                    InstalledPluginsListContent(
                        query = query,
                        contentPadding = PaddingValues(
                            top = listTopPadding,
                            start = 12.dp + innerPadding.calculateStartPadding(layoutDirection),
                            end = 12.dp + innerPadding.calculateEndPadding(layoutDirection),
                            bottom = bottomInnerPadding + FloatingActionButtonDefaults.MinHeight + 20.dp + 12.dp,
                        ),
                        scrollBehavior = scrollBehavior,
                        onRequestImportZip = { pluginZipPicker.launch(arrayOf("application/zip", "*/*")) },
                        listState = pluginListState,
                        sortActionFirst = pluginSortActionFirst,
                        sortEnabledFirst = pluginSortEnabledFirst,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    searchStatus.SearchBox {
                        val pullToRefreshState = rememberPullToRefreshState()
                        val refreshTexts = listOf(
                            stringResource(R.string.refresh_pulling),
                            stringResource(R.string.refresh_release),
                            stringResource(R.string.refresh_refresh),
                            stringResource(R.string.refresh_complete),
                        )
                        val contentPadding = PaddingValues(
                            top = listTopPadding,
                            start = innerPadding.calculateStartPadding(layoutDirection),
                            end = innerPadding.calculateEndPadding(layoutDirection),
                            bottom = bottomInnerPadding + FloatingActionButtonDefaults.MinHeight + 20.dp + 12.dp,
                        )
                        PullToRefresh(
                            isRefreshing = uiState.isRefreshing,
                            pullToRefreshState = pullToRefreshState,
                            onRefresh = {
                                actions.onRefresh()
                                refreshTick.intValue++
                            },
                            refreshTexts = refreshTexts,
                            contentPadding = contentPadding,
                        ) {
                            if (modules.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(
                                            top = listTopPadding,
                                            start = innerPadding.calculateStartPadding(layoutDirection),
                                            end = innerPadding.calculateEndPadding(layoutDirection),
                                            bottom = bottomInnerPadding,
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (uiState.hasLoaded) {
                                        Text(
                                            stringResource(R.string.module_empty),
                                            textAlign = TextAlign.Center,
                                            color = Color.Gray,
                                        )
                                    }
                                }
                            } else {
                    val latestModules = rememberUpdatedState(modules)
                    val latestRefreshing = rememberUpdatedState(uiState.isRefreshing)
                    ScrollToTopOnChange(
                        listState,
                        uiState.sortEnabledFirst,
                        uiState.sortActionFirst,
                        refreshTick.intValue,
                        isBusy = { latestRefreshing.value },
                    ) { latestModules.value }
                    Box {
                        ModuleList(
                            modifier = Modifier
                                .fillMaxHeight()
                                .scrollEndHaptic()
                                .overScrollVertical()
                                .nestedScroll(scrollBehavior.nestedScrollConnection),
                            translations = translations,
                            modules = visibleModules,
                            updateInfoMap = uiState.updateInfo,
                            actions = actions,
                            onModuleAddShortcut = { module, type ->
                                onModuleAddShortcut(module, type)
                            },
                            contentPadding = contentPadding,
                            listState = listState,
                        )
                    }
                }
            }
            }
            }
            }
            // TabRow sits in the scrolling page coordinate space (translates up behind BlurredBar
            // as the list scrolls) while staying outside AnimatedContent so it never slides sideways.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = topPadding + 6.dp,
                        start = 12.dp,
                        end = 12.dp,
                    )
                    .graphicsLayer {
                        translationY = -activeScrollOffsetPx
                        alpha = if (activeScrollOffsetPx >= offScreenOffsetPx - 1f) 0f else 1f
                    },
            ) {
                TabRow(
                    tabs = extTabs,
                    selectedTabIndex = activeExtTab,
                    onTabSelected = { activeExtTab = it },
                )
            }
        }
    }
    ModuleShortcutDialog(
        show = showShortcutDialog.value,
        onDismissRequest = { showShortcutDialog.value = false },
        shortcutState = shortcutState,
        onPickShortcutIcon = { pickShortcutIconLauncher.launch("image/*") },
        onDeleteShortcut = {
            shortcutState.deleteShortcut(context)
            showShortcutDialog.value = false
        },
        onConfirmShortcut = {
            shortcutState.createShortcut(context)
            showShortcutDialog.value = false
        },
    )
    PluginInstallConfirmDialog(
        inspection = pendingPluginInspection,
        onDismiss = { pendingPluginInspection = null },
        onOpenAiAudit = {
            pendingPluginInspection = null
            navigator.push(Route.LabZipAudit)
        },
        onInstalled = { pendingPluginInspection = null },
    )
}

@Composable
private fun ModuleShortcutDialog(
    show: Boolean,
    onDismissRequest: () -> Unit,
    shortcutState: ModuleShortcutState,
    onPickShortcutIcon: () -> Unit,
    onDeleteShortcut: () -> Unit,
    onConfirmShortcut: () -> Unit,
) {
    val context = LocalContext.current
    val resources = LocalResources.current

    fun copyShortcutUrl() {
        val url = shortcutState.buildShortcutUrl() ?: return
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("KernelSU deep link", url))
        Toast.makeText(context, resources.getString(R.string.module_shortcut_scheme_copied), Toast.LENGTH_SHORT).show()
    }

    OverlayDialog(
        show = show,
        title = stringResource(R.string.module_shortcut_title),
        onDismissRequest = onDismissRequest,
        content = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .padding(vertical = 16.dp)
                        .size(100.dp)
                        .clip(RoundedCornerShape(25.dp))
                ) {
                    val preview = shortcutState.previewIcon
                    if (preview != null) {
                        Image(
                            bitmap = preview,
                            modifier = Modifier.size(100.dp),
                            contentDescription = null,
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(100.dp)
                                .background(Color.White)
                        )
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_foreground),
                            contentDescription = null,
                            contentScale = FixedScale(1.5f)
                        )
                    }
                }
                Row {
                    TextButton(
                        modifier = Modifier.weight(1f),
                        text = stringResource(id = R.string.module_shortcut_icon_pick),
                        onClick = onPickShortcutIcon,
                    )
                    AnimatedVisibility(
                        visible = shortcutState.iconUri != shortcutState.defaultShortcutIconUri,
                        enter = expandHorizontally() + slideInHorizontally(initialOffsetX = { it }),
                        exit = shrinkHorizontally() + slideOutHorizontally(targetOffsetX = { it }),
                        modifier = Modifier.align(Alignment.CenterVertically),
                    ) {
                        IconButton(
                            onClick = shortcutState::resetIconToDefault,
                            modifier = Modifier.padding(start = 12.dp)
                        ) {
                            Icon(
                                imageVector = COUIIcons.Undo,
                                contentDescription = null,
                                tint = colorScheme.labelPrimary,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                }
                TextField(
                    value = shortcutState.name,
                    onValueChange = shortcutState::updateName,
                    label = stringResource(id = R.string.module_shortcut_name_label)
                )
                if (shortcutState.hasExistingShortcut) {
                    TextButton(
                        text = stringResource(id = R.string.module_shortcut_delete),
                        onClick = onDeleteShortcut,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                TextButton(
                    text = stringResource(id = R.string.module_shortcut_copy_scheme),
                    onClick = ::copyShortcutUrl,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TextButton(
                        text = stringResource(id = android.R.string.cancel),
                        onClick = onDismissRequest,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(
                        text = if (shortcutState.hasExistingShortcut) {
                            stringResource(id = R.string.module_update)
                        } else {
                            stringResource(id = android.R.string.ok)
                        },
                        onClick = onConfirmShortcut,
                        colors = ButtonDefaults.textButtonColorsPrimary(),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    )
}

@Composable
private fun ModuleList(
    translations: Map<String, ModuleTranslationState>,
    modifier: Modifier = Modifier,
    modules: List<Module>,
    updateInfoMap: Map<String, ModuleUpdateInfo>,
    actions: ModuleActions,
    onModuleAddShortcut: (Module, ShortcutType) -> Unit,
    contentPadding: PaddingValues,
    listState: LazyListState = rememberLazyListState(),
    headerItem: (@Composable () -> Unit)? = null,
) {
    val loadingDialog = rememberLoadingDialog()
    val scope = rememberCoroutineScope()
    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxHeight(),
        contentPadding = contentPadding,
        overscrollEffect = null,
    ) {
        if (headerItem != null) {
            item(key = "ext_tab_header", contentType = "header") {
                headerItem()
            }
        }
        items(
            items = modules,
            key = { it.id },
            contentType = { "module" }
        ) { module ->
            val currentModuleState = rememberUpdatedState(module)
            val moduleUpdateInfo = updateInfoMap[module.id] ?: ModuleUpdateInfo.Empty
            val content: @Composable () -> Unit = {
                ModuleItem(
                    // Live state first, disk second. The map only carries what the user did in
                    // this visit - toggle() needs it that way, or the first tap would cancel a
                    // restored translation - so a translation saved on an earlier visit is read
                    // back here instead, where it only affects what is drawn.
                    module = module.copy(
                        translating = translations[module.id]?.running == true,
                        // A key present in the map is the whole answer, even when its text is
                        // null: that is the user having cleared the translation, and falling
                        // through to the disk copy would put it straight back on screen.
                        //
                        // Not wrapped in remember(): the key would not change when the entry is
                        // cleared, so the cached value would survive the clear and the card
                        // would keep showing the translation that was just removed.
                        translatedDescription = if (translations.containsKey(module.id)) {
                            translations[module.id]?.text
                        } else {
                            ModuleTranslationStore.cached(module.id, module.description)
                        },
                    ),
                    updateUrl = moduleUpdateInfo.downloadUrl,
                    onUninstall = {
                        actions.onRequestUninstallConfirmation(currentModuleState.value)
                    },
                    onUndoUninstall = {
                        scope.launch {
                            loadingDialog.withLoading { actions.onUndoUninstallModule(module) }
                        }
                    },
                    onCheckChanged = { _: Boolean ->
                        scope.launch {
                            loadingDialog.withLoading {
                                actions.onToggleModule(module)
                            }
                        }
                    },
                    onUpdate = {
                        scope.launch {
                            loadingDialog.withLoading {
                                actions.onRequestUpdateConfirmation(currentModuleState.value, moduleUpdateInfo)
                            }
                        }
                    },
                    onExecuteAction = {
                        actions.onExecuteModuleAction(currentModuleState.value)
                    },
                    onAddActionShortcut = { type: ShortcutType ->
                        onModuleAddShortcut(currentModuleState.value, type)
                    },
                    onOpenWebUi = {
                        if (module.hasWebUi) {
                            actions.onOpenWebUi(module)
                        }
                    },
                    onToggleTranslation = { actions.onToggleTranslation(module) },
                )
            }

            content()
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ModuleItem(
    module: Module,
    updateUrl: String,
    onUndoUninstall: () -> Unit,
    onUninstall: () -> Unit,
    onCheckChanged: (Boolean) -> Unit,
    onUpdate: () -> Unit,
    onExecuteAction: () -> Unit,
    onAddActionShortcut: (ShortcutType) -> Unit,
    onOpenWebUi: () -> Unit,
    onToggleTranslation: () -> Unit,
) {
    // The toolbar's IconButtons draw no plate of their own, so the row pills match them by being
    // transparent until pressed. Any container colour here read as a separate chip.
    val secondaryContainer = Color.Transparent
    // Match the toolbar icons: labelPrimary is the text/icon colour of the theme, so it reads as
    // near-black on a light card and near-white on a dark one, exactly like the top bar's actions.
    val actionIconTint = colorScheme.labelPrimary
    val updateBg = Color.Transparent
    val updateTint = colorScheme.labelPrimary
    val hasUpdate = updateUrl.isNotEmpty()
    val textDecoration = if (module.remove) TextDecoration.LineThrough else null
    val hasDescription = module.description.isNotBlank()
    val maxLinesLimit = LocalModuleDescriptionMaxLines.current
    var expanded by rememberSaveable(module.id) { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .padding(horizontal = 12.dp)
            .padding(bottom = 12.dp)
            .glassCardModifier(),
        colors = glassCardColors(),
        // SukiSU's AppCard carries no inside margin: the content pads itself, so the rule below
        // can run the full card width. With a 16dp inside margin the divider was inset on both
        // sides and read as a short line floating in the middle of the card.
        insideMargin = PaddingValues(0.dp),
        onClick = if (hasDescription) {
            { expanded = !expanded }
        } else null
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 4.dp)
            ) {
                val moduleVersion = stringResource(id = R.string.module_version)
                val moduleAuthor = stringResource(id = R.string.module_author)

                SubcomposeLayout { constraints ->
                    val spacingPx = 6.dp.roundToPx()
                    var nameTextLayout: TextLayoutResult? = null
                    val metaPlaceable = if (module.metamodule) {
                        subcompose("meta") {
                            // COUI TagView instead of a hand-drawn rounded box: it fills with the
                            // theme primary colour exactly like the switches, and the squircle
                            // shape gives it the same G2 corner as the other COUI surfaces.
                            TagView(
                                text = "META",
                                shape = SquircleShape(6.dp, COUIRoundCorner.UnspecifiedWeight),
                                colors = TagViewDefaults.tagViewColors(
                                    containerColor = colorScheme.primary,
                                    contentColor = colorScheme.labelOnColor,
                                ),
                                textSize = 11.dp,
                                insideMargin = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }.first().measure(Constraints(0, constraints.maxWidth, 0, constraints.maxHeight))
                    } else null

                    val reserved = (metaPlaceable?.width ?: 0) + if (metaPlaceable != null) spacingPx else 0
                    val nameMax = (constraints.maxWidth - reserved).coerceAtLeast(0)
                    val namePlaceable = subcompose("name") {
                        Text(
                            text = module.name,
                            fontSize = 17.sp,
                            fontWeight = FontWeight(550),
                            color = colorScheme.labelPrimary,
                            textDecoration = textDecoration,
                            onTextLayout = { nameTextLayout = it }
                        )
                    }.first().measure(Constraints(constraints.minWidth, nameMax, constraints.minHeight, constraints.maxHeight))

                    val width = (namePlaceable.width + reserved).coerceIn(constraints.minWidth, constraints.maxWidth)
                    val height = maxOf(namePlaceable.height, metaPlaceable?.height ?: 0)

                    layout(width, height) {
                        namePlaceable.placeRelative(0, 0)
                        val endX = nameTextLayout?.let { layoutRes ->
                            val last = (layoutRes.lineCount - 1).coerceAtLeast(0)
                            layoutRes.getLineRight(last).toInt()
                        } ?: namePlaceable.width
                        metaPlaceable?.placeRelative(endX + spacingPx, (height - (metaPlaceable.height)) / 2)
                    }
                }
                Text(
                    text = "$moduleVersion: ${module.version}",
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 2.dp),
                    fontWeight = FontWeight(550),
                    color = colorScheme.labelSecondaryVariant,
                    textDecoration = textDecoration
                )
                Text(
                    text = "$moduleAuthor: ${module.author}",
                    fontSize = 12.sp,
                    modifier = Modifier.padding(bottom = 1.dp),
                    fontWeight = FontWeight(550),
                    color = colorScheme.labelSecondaryVariant,
                    textDecoration = textDecoration
                )
                module.preinitWarning()?.let {
                    Text(
                        text = stringResource(it),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 1.dp),
                        fontWeight = FontWeight(550),
                        color = colorScheme.error
                    )
                }
            }
            Switch(
                enabled = !module.update,
                checked = module.enabled,
                onCheckedChange = {
                    if (it != module.enabled) onCheckChanged(it)
                }
            )
        }

        if (hasDescription) {
            ExpandableDescriptionText(
                text = module.translatedDescription ?: module.description,
                expanded = expanded,
                maxLinesLimit = maxLinesLimit,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                fontSize = 14.sp,
                color = colorScheme.labelSecondaryVariant,
                textDecoration = textDecoration
            )
        }

        // Same hairline as the settings cards: the COUI divider colour untouched and its 0.33dp
        // thickness. Nova tints the rule with outline at 50% and draws it 0.5dp, which reads
        // darker and heavier here. The full width and the 8dp breathing room stay Nova's.
        HorizontalDivider(
            modifier = Modifier.padding(vertical = 8.dp),
            thickness = DividerDefaults.Thickness,
            color = DividerDefaults.DividerColor,
        )

        Row {
            AnimatedVisibility(
                visible = module.enabled && !module.remove && !module.update,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (module.hasActionScript) {
                        // COUI IconButton instead of a hand-built clip(CircleShape) row: the library
                        // owns the squircle, the press feedback and the clickable area, and it
                        // already takes a long-press-free onClick, so the shortcut gesture moves
                        // onto the same component through onLongClick on its content.
                        IconButton(
                            onClick = onExecuteAction,
                            backgroundColor = secondaryContainer,
                            minHeight = 35.dp,
                            minWidth = 35.dp,
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = if (!module.hasWebUi && !hasUpdate) 10.dp else 6.dp,
                                ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    modifier = Modifier.size(22.dp),
                                    imageVector = Icons.Rounded.PlayArrow,
                                    tint = actionIconTint,
                                    contentDescription = stringResource(R.string.action)
                                )
                                if (!module.hasWebUi && !hasUpdate) {
                                    Text(
                                        text = stringResource(R.string.action),
                                        color = actionIconTint,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 15.sp,
                                    )
                                }
                            }
                        }
                    }
                    if (module.hasWebUi) {
                        IconButton(
                            onClick = onOpenWebUi,
                            backgroundColor = secondaryContainer,
                            minHeight = 35.dp,
                            minWidth = 35.dp,
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = if (!module.hasActionScript && !hasUpdate) 10.dp else 6.dp,
                                ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    modifier = Modifier.size(22.dp),
                                    imageVector = Icons.Rounded.Code,
                                    tint = actionIconTint,
                                    contentDescription = stringResource(R.string.open)
                                )
                                if (!module.hasActionScript && !hasUpdate) {
                                    Text(
                                        text = stringResource(R.string.open),
                                        color = actionIconTint,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 15.sp,
                                    )
                                }
                            }
                        }
                    }
                    // AI translation, inside the same Row as the action pills so it lines up with
                    // them and cannot collide with the update pill on the right.
                    //
                    // Shown for every module with a description, even one already in the interface
                    // language: deciding "this is already Chinese" is a guess, and a missing button
                    // on some modules would look like a bug. The model returns the text unchanged in
                    // that case, and tapping again clears it.
                    if (hasDescription) {
                        IconButton(
                            onClick = onToggleTranslation,
                            backgroundColor = secondaryContainer,
                            minHeight = 35.dp,
                            minWidth = 35.dp,
                        ) {
                            if (module.translating) {
                                CircularProgressIndicator(size = 18.dp, strokeWidth = 2.dp)
                            } else {
                                Icon(
                                    modifier = Modifier.size(20.dp),
                                    imageVector = COUIIcons.Translate,
                                    tint = if (module.translatedDescription != null) {
                                        colorScheme.primary
                                    } else {
                                        actionIconTint
                                    },
                                    contentDescription = stringResource(R.string.module_translate),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            AnimatedVisibility(
                visible = hasUpdate,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                IconButton(
                    modifier = Modifier.padding(end = 8.dp),
                    backgroundColor = updateBg,
                    enabled = !module.remove,
                    minHeight = 35.dp,
                    minWidth = 35.dp,
                    onClick = onUpdate,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Icon(
                            modifier = Modifier.size(20.dp),
                            imageVector = COUIIcons.UploadCloud,
                            tint = updateTint,
                            contentDescription = stringResource(R.string.module_update),
                        )
                        Text(
                            modifier = Modifier.padding(start = 4.dp, end = 3.dp),
                            text = stringResource(R.string.module_update),
                            color = updateTint,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp
                        )
                    }
                }
            }
            IconButton(
                minHeight = 35.dp,
                minWidth = 35.dp,
                onClick = if (module.remove) onUndoUninstall else onUninstall,
                // One fill for both states. The undo button used a 80% secondaryContainer, which
                // read as a washed-out twin of the uninstall button sitting in the same slot; the
                // two are the same control with a different action, so they must look identical.
                backgroundColor = secondaryContainer,
            ) {
                val animatedPadding by animateDpAsState(
                    targetValue = if (!hasUpdate) 10.dp else 0.dp,
                    animationSpec = tween(durationMillis = 300)
                )
                Row(
                    modifier = Modifier.padding(horizontal = animatedPadding),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        modifier = Modifier.size(20.dp),
                        imageVector = if (module.remove) {
                            COUIIcons.Undo
                        } else {
                            COUIIcons.Delete
                        },
                        tint = actionIconTint,
                        contentDescription = null
                    )
                    AnimatedVisibility(
                        visible = !hasUpdate,
                        enter = expandHorizontally(),
                        exit = shrinkHorizontally()
                    ) {
                        Text(
                            modifier = Modifier.padding(start = 4.dp, end = 3.dp),
                            text = stringResource(
                                if (module.remove) R.string.undo else R.string.uninstall
                            ),
                            color = actionIconTint,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }
        }
    }
}
