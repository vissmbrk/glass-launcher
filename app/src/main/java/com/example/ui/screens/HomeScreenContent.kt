package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.ui.zIndex
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppCatalogRepository
import com.example.model.HomePageModel
import com.example.model.HomeSlotItem
import com.example.model.IconStyleMode
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import com.example.model.InstalledApp
import com.example.model.ItemBoundsDp
import com.example.model.LauncherUiState
import com.example.model.WidgetType
import com.example.ui.glass.GlassTone
import com.example.ui.glass.LauncherAppIconTile
import com.example.ui.glass.LiquidGlassSurface
import com.example.ui.icons.SfSymbolImage
import com.example.ui.icons.SfSymbols
import androidx.compose.foundation.layout.asPaddingValues
import com.example.ui.theme.CalendarTextPrimary
import com.example.ui.theme.PdfGrid
import com.example.ui.theme.rememberPdfUnit
import android.appwidget.AppWidgetHost
import com.example.ui.widgets.AlarmWidgetCard
import com.example.ui.widgets.AppWidgetHostCell
import com.example.ui.widgets.BatteryWidgetCard
import com.example.ui.widgets.CalendarWidgetCard
import com.example.ui.widgets.NowPlayingWidgetCard
import com.example.ui.widgets.PhotosWidgetCard
import com.example.ui.widgets.SunriseWidgetCard
import com.example.ui.widgets.WorldClockWidgetCard
import com.example.ui.widgets.StorageWidgetCard
import com.example.ui.widgets.SuggestionsWidgetCard
import com.example.ui.widgets.WeatherWidgetCard
import com.example.ui.widgets.WidgetContainerFrame

sealed interface HomeGridRow {
    val key: String

    data class FullWidgetRow(val item: HomeSlotItem.WidgetCard) : HomeGridRow {
        override val key: String = "row_${item.id}"
    }

    data class HalfWidgetRow(
        val left: HomeSlotItem.WidgetCard,
        val right: HomeSlotItem.WidgetCard?
    ) : HomeGridRow {
        override val key: String = "row_${left.id}_${right?.id ?: "empty"}"
    }

    data class AppIconsRow(
        val rowIndex: Int,
        val apps: List<HomeSlotItem.AppShortcut>
    ) : HomeGridRow {
        override val key: String = "apps_${rowIndex}_${apps.joinToString("_") { it.id }}"
    }
}

fun packPageItemsIntoRows(items: List<HomeSlotItem>): List<HomeGridRow> {
    val rows = mutableListOf<HomeGridRow>()
    val pendingHalfWidgets = mutableListOf<HomeSlotItem.WidgetCard>()
    val pendingApps = mutableListOf<HomeSlotItem.AppShortcut>()
    var appRowCounter = 0

    fun flushApps() {
        if (pendingApps.isNotEmpty()) {
            pendingApps.chunked(4).forEach { chunk ->
                rows += HomeGridRow.AppIconsRow(appRowCounter++, chunk)
            }
            pendingApps.clear()
        }
    }

    fun flushHalfWidgets() {
        while (pendingHalfWidgets.size >= 2) {
            val first = pendingHalfWidgets.removeAt(0)
            val second = pendingHalfWidgets.removeAt(0)
            rows += HomeGridRow.HalfWidgetRow(first, second)
        }
        if (pendingHalfWidgets.isNotEmpty()) {
            rows += HomeGridRow.HalfWidgetRow(pendingHalfWidgets.removeAt(0), null)
        }
    }

    for (item in items) {
        when (item) {
            is HomeSlotItem.AppShortcut -> {
                flushHalfWidgets()
                pendingApps += item
                if (pendingApps.size == 4) flushApps()
            }
            is HomeSlotItem.WidgetCard -> {
                flushApps()
                if (item.spanColumns >= 4) {
                    flushHalfWidgets()
                    rows += HomeGridRow.FullWidgetRow(item)
                } else {
                    pendingHalfWidgets += item
                    if (pendingHalfWidgets.size == 2) {
                        flushHalfWidgets()
                    }
                }
            }
            is HomeSlotItem.AppWidgetItem -> {
                flushApps()
                flushHalfWidgets()
            }
        }
    }
    flushApps()
    flushHalfWidgets()
    return rows
}

data class PlacedHomeItem(
    val item: HomeSlotItem,
    val column: Int,
    val row: Int,
    val spanColumns: Int,
    val spanRows: Int
)

/**
 * True 4-column grid placement (PDF Pages 5/11): items are laid out in order,
 * each taking the first free rectangle, so a 2x2 widget can sit beside single
 * icons instead of forcing its own band. E.g. Suggestions(4x2), Foto, Lite,
 * Battery(2x2), Home, Google, Storage(2x2) renders exactly like the PDF.
 */
fun placeItemsIntoGrid(items: List<HomeSlotItem>, columns: Int = 4, maxRows: Int = Int.MAX_VALUE): List<PlacedHomeItem> {
    val occupied = mutableSetOf<Pair<Int, Int>>()
    val placed = mutableListOf<PlacedHomeItem>()

    fun fits(row: Int, col: Int, spanCols: Int, spanRows: Int): Boolean {
        if (col + spanCols > columns) return false
        for (r in row until row + spanRows) {
            for (c in col until col + spanCols) {
                if (occupied.contains(r to c)) return false
            }
        }
        return true
    }

    for (item in items) {
        val spanCols = item.spanColumns.coerceIn(1, columns)
        val spanRows = item.spanRows.coerceAtLeast(1)
        var row = 0
        var found: PlacedHomeItem? = null
        while (found == null && row + spanRows <= maxRows) {
            for (col in 0..(columns - spanCols)) {
                if (fits(row, col, spanCols, spanRows)) {
                    found = PlacedHomeItem(item, col, row, spanCols, spanRows)
                    break
                }
            }
            if (found == null) row++
        }
        if (found == null) continue // exceeds the configured max rows: not placed
        val spot = found
        for (r in spot.row until spot.row + spanRows) {
            for (c in spot.column until spot.column + spanCols) {
                occupied += r to c
            }
        }
        placed += spot
    }
    return placed
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomePagerWorkspace(
    uiState: LauncherUiState,
    pagerState: PagerState,
    appCatalogRepository: AppCatalogRepository,
    onAppClick: (InstalledApp) -> Unit,
    onItemLongPress: (String?) -> Unit,
    onSelectItemInEditMode: (String) -> Unit,
    onRemoveHomeItem: (String, String) -> Unit,
    onRemoveDockApp: (String) -> Unit,
    onDockAppClick: (InstalledApp) -> Unit,
    onToggleEditMenu: (Boolean) -> Unit,
    onExitEditMode: () -> Unit,
    onOpenSpotlight: () -> Unit,
    onOpenAppLibraryPage: () -> Unit,
    onOpenAppLibrarySearch: () -> Unit,
    onOpenAddWidgets: () -> Unit,
    onOpenEditPages: () -> Unit,
    onOpenCustomize: () -> Unit,
    onOpenWallpaper: () -> Unit,
    onOpenSettings: () -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onRequestCalendarPermission: () -> Unit,
    onRefreshWeather: () -> Unit,
    onOpenFolder: (com.example.model.AppLibraryFolder) -> Unit,
    onJumpToPage: (Int) -> Unit,
    appWidgetHost: AppWidgetHost,
    onNowPlayingPlayPause: () -> Unit,
    onNowPlayingNext: () -> Unit,
    onNowPlayingPrevious: () -> Unit,
    onOpenAlarms: () -> Unit,
    onAppLongPress: (String, String, Boolean, ItemBoundsDp?) -> Unit,
    modifier: Modifier = Modifier
) {
    val dockBounds = remember { mutableMapOf<String, ItemBoundsDp>() }
    var dockDragKey by remember { mutableStateOf<String?>(null) }
    var dockDragOffsetPx by remember { mutableStateOf(0f) }
    val currentDockKeys by rememberUpdatedState(uiState.dockAppKeys)
    val currentSelectDock by rememberUpdatedState(onSelectItemInEditMode)
    LaunchedEffect(uiState.isEditMode) {
        if (!uiState.isEditMode) {
            dockDragKey = null
            dockDragOffsetPx = 0f
        }
    }
    val density = LocalDensity.current
    val tintColor = Color(uiState.tintColorArgb)
    val u = rememberPdfUnit() // PDF unit: 1/705 of screen width (PdfMetrics)
    val totalPagerPages = uiState.pages.size + 1 // +1 rightmost page = App Library
    val isOnAppLibraryPage = pagerState.currentPage == uiState.pages.size

    // Swipe-left photo page (Suggestions + Weather only, like the uploaded photo):
    // the Search pill and Dock are hidden there, exactly as in the photo.
    val isOnPhotoPage = pagerState.currentPage == 1 &&
        uiState.pages.getOrNull(1)?.items?.let { items ->
            items.size == 2 &&
                items.filterIsInstance<HomeSlotItem.WidgetCard>()
                    .map { it.widgetType }
                    .toSet() == setOf(WidgetType.SUGGESTIONS, WidgetType.WEATHER)
        } == true

    Box(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {

            // Horizontal Pager: Home Pages + Rightmost App Library (PDF Pages 1, 3, 11)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                HorizontalPager(
                    state = pagerState,
                    beyondViewportPageCount = 1,
                    modifier = Modifier.fillMaxSize()
                ) { pageIdx ->
                    if (pageIdx < uiState.pages.size) {
                        val page = uiState.pages[pageIdx]
                        HomeScreenSinglePage(
                            page = page,
                            uiState = uiState,
                            tintColor = tintColor,
                            appCatalogRepository = appCatalogRepository,
                            onAppClick = onAppClick,
                            onItemLongPress = onItemLongPress,
                            onSelectItemInEditMode = onSelectItemInEditMode,
                            onRemoveHomeItem = { itemId -> onRemoveHomeItem(page.id, itemId) },
                            onSwipeDownSpotlight = onOpenSpotlight,
                            onOpenAppLibraryPage = onOpenAppLibraryPage,
                            onRequestCalendarPermission = onRequestCalendarPermission,
                            onRefreshWeather = onRefreshWeather,
                            appWidgetHost = appWidgetHost,
                            onNowPlayingPlayPause = onNowPlayingPlayPause,
                            onNowPlayingNext = onNowPlayingNext,
                            onNowPlayingPrevious = onNowPlayingPrevious,
                            onOpenAlarms = onOpenAlarms,
                            onAppLongPress = onAppLongPress
                        )
                    } else {
                        AppLibraryPageContent(
                            uiState = uiState,
                            appCatalogRepository = appCatalogRepository,
                            onAppClick = onAppClick,
                            onOpenFolder = onOpenFolder,
                            onActivateSearch = onOpenAppLibrarySearch
                        )
                    }
                }
            }

            // Bottom Chrome: Page Indicator Dots + Search Pill + 4-Icon Liquid Glass Dock
            // (hidden on the App Library page and on the Suggestions+Weather photo page)
            AnimatedVisibility(
                visible = !isOnAppLibraryPage && !isOnPhotoPage,
                enter = fadeIn() + slideInVertically { it / 3 },
                exit = fadeOut() + slideOutVertically { it / 3 }
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                ) {
                    // Dynamic iOS Pill above Dock: "Search" when idle, Page Dots when swiping or in Edit Mode
                    var hasSwipedOnce by remember { mutableStateOf(false) }
                    var showDotsTemporarily by remember { mutableStateOf(false) }

                    LaunchedEffect(pagerState.isScrollInProgress, pagerState.currentPage) {
                        if (pagerState.isScrollInProgress) {
                            hasSwipedOnce = true
                            showDotsTemporarily = true
                        } else if (hasSwipedOnce) {
                            showDotsTemporarily = true
                            delay(1200)
                            showDotsTemporarily = false
                        }
                    }

                    val showPageDots = uiState.isEditMode || pagerState.isScrollInProgress || showDotsTemporarily

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.height(36.dp)
                    ) {
                        AnimatedContent(
                            targetState = showPageDots,
                            transitionSpec = {
                                (fadeIn(spring(stiffness = Spring.StiffnessMedium)) +
                                    scaleIn(initialScale = 0.88f, animationSpec = spring(stiffness = Spring.StiffnessMedium))) togetherWith
                                    (fadeOut(spring(stiffness = Spring.StiffnessMedium)) +
                                        scaleOut(targetScale = 0.88f, animationSpec = spring(stiffness = Spring.StiffnessMedium))) using
                                    SizeTransform(clip = false)
                            },
                            label = "dock_above_pill_morph"
                        ) { showDots ->
                            if (showDots) {
                                LiquidGlassSurface(
                                    shape = CircleShape,
                                    cornerRadiusHint = 16.dp,
                                    tone = GlassTone.FROST_DARK,
                                    elevation = 2.dp,
                                    modifier = Modifier
                                        .height(30.dp)
                                        .testTag("home_page_dots_pill")
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    ) {
                                        for (i in 0 until totalPagerPages) {
                                            val isSelected = pagerState.currentPage == i
                                            if (i == uiState.pages.size) {
                                                SfSymbolImage(
                                                    resId = R.drawable.sf_square_grid_2x2_fill,
                                                    contentDescription = "App Library",
                                                    tint = if (isSelected) Color.White else Color.White.copy(alpha = 0.55f),
                                                    modifier = Modifier
                                                        .size(11.dp)
                                                        .clickable { onJumpToPage(i) }
                                                )
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .size(if (isSelected) 7.5.dp else 6.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (isSelected) Color.White
                                                            else Color.White.copy(alpha = 0.42f)
                                                        )
                                                        .clickable { onJumpToPage(i) }
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
                                LiquidGlassSurface(
                                    shape = CircleShape,
                                    cornerRadiusHint = 20.dp,
                                    tone = GlassTone.CLEAR_DARK,
                                    tintColor = if (uiState.iconStyleMode == IconStyleMode.TINTED) tintColor else null,
                                    modifier = Modifier
                                        .height(u * PdfGrid.PILL_H)
                                        .clickable(role = Role.Button, onClick = onOpenSpotlight)
                                        .semantics { contentDescription = "Search apps" }
                                        .testTag("home_search_pill")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    ) {
                                        SfSymbolImage(
                                            resId = R.drawable.sf_magnifyingglass,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.search_placeholder),
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Medium
                                            ),
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(u * PdfGrid.PILL_DOCK_GAP))

                    // Floating 4-Icon Liquid Glass Dock (PDF Page 5 & Page 11)
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(u * PdfGrid.DOCK_RADIUS),
                        cornerRadiusHint = u * PdfGrid.DOCK_RADIUS,
                        tone = if (uiState.iconStyleMode == IconStyleMode.DARK) GlassTone.FROST_DARK else GlassTone.CLEAR_DARK,
                        tintColor = if (uiState.iconStyleMode == IconStyleMode.TINTED) tintColor else null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = u * PdfGrid.MARGIN_X)
                            .height(u * PdfGrid.DOCK_HEIGHT)
                            .testTag("home_dock")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            uiState.dockAppKeys.take(4).forEach { appKey ->
                                val app = uiState.appMap[appKey]
                                if (app != null) {
                                  Box(
                                    modifier = Modifier
                                        .then(
                                            if (uiState.isEditMode) {
                                                Modifier.pointerInput(appKey, uiState.isEditMode) {
                                                    detectDragGesturesAfterLongPress(
                                                        onDragStart = {
                                                            dockDragKey = appKey
                                                            dockDragOffsetPx = 0f
                                                        },
                                                        onDrag = { change, amount ->
                                                            change.consume()
                                                            dockDragOffsetPx += amount.x
                                                        },
                                                        onDragEnd = {
                                                            val key = dockDragKey
                                                            val totalX = dockDragOffsetPx
                                                            dockDragKey = null
                                                            dockDragOffsetPx = 0f
                                                            if (key != null && totalX != 0f) {
                                                                val stepPx = (size.width / 4f).coerceAtLeast(1f)
                                                                var steps = (totalX / stepPx).roundToInt().coerceIn(-3, 3)
                                                                val keys = currentDockKeys.toMutableList()
                                                                while (steps != 0) {
                                                                    val idx = keys.indexOf(key)
                                                                    if (idx == -1) break
                                                                    val swapIdx = if (steps > 0) idx + 1 else idx - 1
                                                                    if (swapIdx !in keys.indices) break
                                                                    currentSelectDock("dock_" + keys[idx])
                                                                    currentSelectDock("dock_" + keys[swapIdx])
                                                                    val tmp = keys[idx]
                                                                    keys[idx] = keys[swapIdx]
                                                                    keys[swapIdx] = tmp
                                                                    steps += if (steps > 0) -1 else 1
                                                                }
                                                            }
                                                        },
                                                        onDragCancel = {
                                                            dockDragKey = null
                                                            dockDragOffsetPx = 0f
                                                        }
                                                    )
                                                }
                                            } else Modifier
                                        )
                                        .then(
                                            if (dockDragKey == appKey) {
                                                Modifier.offset(x = with(density) { dockDragOffsetPx.toDp() })
                                            } else Modifier
                                        )
                                        .onGloballyPositioned { coords ->
                                        val pos = coords.positionInWindow()
                                        dockBounds[appKey] = ItemBoundsDp(
                                            left = with(density) { pos.x.toDp().value },
                                            top = with(density) { pos.y.toDp().value },
                                            width = with(density) { coords.size.width.toDp().value },
                                            height = with(density) { coords.size.height.toDp().value }
                                        )
                                    }
                                  ) {
                                    LauncherAppIconTile(
                                        app = app,
                                        appCatalogRepository = appCatalogRepository,
                                        iconStyleMode = uiState.iconStyleMode,
                                        tintColor = tintColor,
                                        isLargeIcons = uiState.isLargeIcons,
                                        showLabel = false,
                                        isEditMode = uiState.isEditMode,
                                        isSelectedForMove = uiState.selectedHomeItemForMoveId == "dock_$appKey",
                                        iconSize = u * PdfGrid.ICON,
                                        onClick = {
                                            if (uiState.isEditMode) {
                                                onSelectItemInEditMode("dock_$appKey")
                                            } else {
                                                onDockAppClick(app)
                                            }
                                        },
                                        onLongClick = { onAppLongPress("dock_$appKey", appKey, true, dockBounds[appKey]) },
                                        canRemove = appKey !in uiState.lockedAppKeys,
                                        isLocked = appKey in uiState.lockedAppKeys,
                                        onRemoveClick = { onRemoveDockApp(appKey) }
                                    )
                                  }
                                }
                            }
                        }
                    }
                }
            }
        }

            // Top Edit Mode Bar (PDF Page 5 & 6)
            AnimatedVisibility(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 6.dp),
                visible = uiState.isEditMode && !isOnAppLibraryPage,
                enter = fadeIn() + slideInVertically { -it / 2 },
                exit = fadeOut() + slideOutVertically { -it / 2 }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidGlassSurface(
                        shape = CircleShape,
                        cornerRadiusHint = 24.dp,
                        tone = GlassTone.FROST_LIGHT,
                        modifier = Modifier
                            .width(u * PdfGrid.EDIT_BAR_W)
                            .height(u * PdfGrid.EDIT_BAR_H)
                            .clickable(role = Role.Button) {
                                onToggleEditMenu(!uiState.showEditMenu)
                            }
                            .semantics { contentDescription = "Open edit menu" }
                            .testTag("edit_mode_menu_button")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            SfSymbolImage(
                                resId = R.drawable.sf_paintbrush_fill,
                                contentDescription = "Edit",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    val doneLabel = stringResource(R.string.done)
                    LiquidGlassSurface(
                        shape = CircleShape,
                        cornerRadiusHint = 24.dp,
                        tone = GlassTone.FROST_LIGHT,
                        modifier = Modifier
                            .width(u * PdfGrid.EDIT_BAR_W)
                            .height(u * PdfGrid.EDIT_BAR_H)
                            .clickable(role = Role.Button, onClick = onExitEditMode)
                            .semantics { contentDescription = doneLabel }
                            .testTag("edit_mode_done_button")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            SfSymbolImage(
                                resId = R.drawable.sf_checkmark,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

        // Top-Left Edit Mode Popover Context Menu (PDF Page 6)
        AnimatedVisibility(
            visible = uiState.isEditMode && uiState.showEditMenu && !isOnAppLibraryPage,
            enter = scaleIn(
                initialScale = 0.85f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
            ) + fadeIn(),
            exit = scaleOut(targetScale = 0.88f) + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 18.dp, top = 62.dp)
        ) {
            LiquidGlassSurface(
                shape = RoundedCornerShape(28.dp),
                cornerRadiusHint = 28.dp,
                tone = GlassTone.MENU_POPOVER,
                elevation = 16.dp,
                modifier = Modifier
                    .width(250.dp)
                    .testTag("edit_context_menu")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    EditMenuRow(
                        label = stringResource(R.string.add_widgets),
                        iconRes = R.drawable.sf_square_on_square,
                        testTag = "menu_add_widgets",
                        onClick = onOpenAddWidgets
                    )
                    EditMenuRow(
                        label = stringResource(R.string.edit_pages),
                        iconRes = R.drawable.sf_rectangle_stack_fill,
                        testTag = "menu_edit_pages",
                        onClick = onOpenEditPages
                    )
                    EditMenuRow(
                        label = stringResource(R.string.customize_title),
                        iconRes = R.drawable.sf_paintbrush_fill,
                        testTag = "menu_customize",
                        onClick = onOpenCustomize
                    )
                    EditMenuRow(
                        label = stringResource(R.string.wallpaper),
                        iconRes = R.drawable.sf_photo_fill,
                        testTag = "menu_wallpaper",
                        onClick = onOpenWallpaper
                    )
                    EditMenuRow(
                        label = stringResource(R.string.settings_title),
                        iconRes = 0,
                        iconVector = SfSymbols.GearshapeFill,
                        testTag = "menu_settings",
                        onClick = onOpenSettings
                    )
                    if (!uiState.isDefaultHomeLauncher) {

                    }
                }
            }
        }
    }
}

@Composable
private fun EditMenuRow(
    label: String,
    iconRes: Int,
    iconVector: ImageVector? = null,
    testTag: String,
    onClick: () -> Unit
) {
    // PDF Page 6: leading icon, then label — no trailing icon, no dividers.
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 18.dp)
            .testTag(testTag)
    ) {
        if (iconVector != null) {
            Icon(
                imageVector = iconVector,
                contentDescription = null,
                tint = CalendarTextPrimary.copy(alpha = 0.9f),
                modifier = Modifier.size(22.dp)
            )
        } else {
            SfSymbolImage(
                resId = iconRes,
                contentDescription = null,
                tint = CalendarTextPrimary.copy(alpha = 0.9f),
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal
            ),
            color = CalendarTextPrimary
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeScreenSinglePage(
    page: HomePageModel,
    uiState: LauncherUiState,
    tintColor: Color,
    appCatalogRepository: AppCatalogRepository,
    onAppClick: (InstalledApp) -> Unit,
    onItemLongPress: (String?) -> Unit,
    onSelectItemInEditMode: (String) -> Unit,
    onRemoveHomeItem: (String) -> Unit,
    onSwipeDownSpotlight: () -> Unit,
    onOpenAppLibraryPage: () -> Unit,
    onRequestCalendarPermission: () -> Unit,
    onRefreshWeather: () -> Unit,
    appWidgetHost: AppWidgetHost,
    onNowPlayingPlayPause: () -> Unit,
    onNowPlayingNext: () -> Unit,
    onNowPlayingPrevious: () -> Unit,
    onOpenAlarms: () -> Unit,
    onAppLongPress: (String, String, Boolean, ItemBoundsDp?) -> Unit
) {
    val placedItems = remember(page.items, uiState.maxGridRows) { placeItemsIntoGrid(page.items, maxRows = uiState.maxGridRows) }
    val itemBounds = remember { mutableMapOf<String, ItemBoundsDp>() }
    val density = LocalDensity.current

    // Drag & drop in edit mode: hold an item, drag it over the target cell, release to swap.
    var dragItemId by remember { mutableStateOf<String?>(null) }
    var dragOffsetPx by remember { mutableStateOf(Offset.Zero) }
    val currentPlaced by rememberUpdatedState(placedItems)
    val currentSelect by rememberUpdatedState(onSelectItemInEditMode)
    LaunchedEffect(uiState.isEditMode) {
        if (!uiState.isEditMode) {
            dragItemId = null
            dragOffsetPx = Offset.Zero
        }
    }

    // Swipe down at the very top of the page (overscroll the inner scrollable
    // cannot consume) opens Spotlight — reliable even over widgets/icons.
    val scrollState = rememberScrollState()
    val swipeAccum = remember { mutableFloatStateOf(0f) }
    val swipeThresholdPx by rememberUpdatedState(with(density) { 70.dp.toPx() })
    val currentSpotlightSwipe by rememberUpdatedState(onSwipeDownSpotlight)
    val currentIsEditMode by rememberUpdatedState(uiState.isEditMode)
    val swipeDownConnection = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (!currentIsEditMode) {
                    if (available.y > 0f) {
                        swipeAccum.floatValue += available.y
                        if (swipeAccum.floatValue > swipeThresholdPx) {
                            swipeAccum.floatValue = 0f
                            currentSpotlightSwipe()
                        }
                    }
                }
                return Offset.Zero
            }
        }
    }
    LaunchedEffect(scrollState.value) {
        if (scrollState.value > 0) swipeAccum.floatValue = 0f
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    if (uiState.showEditMenu) {
                        onItemLongPress(null)
                    }
                },
                onLongClick = { onItemLongPress(null) }
            )
    ) {
        // 4-column grid (PDF Pages 5/11): widgets and icons share rows.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(swipeDownConnection)
                .verticalScroll(scrollState)
                .padding(
                    top = (rememberPdfUnit() * PdfGrid.GRID_TOP - WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
                        .coerceAtLeast(20.dp), // PDF grid top; same in edit mode (no layout shift)
                    bottom = 14.dp
                )
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                // PDF-proportional grid: 1 unit = 1/705 of screen width (PdfMetrics).
                val u = rememberPdfUnit()
                val sidePadding = u * PdfGrid.MARGIN_X
                val gap = 0.dp // columns are adjacent in the PDF; widget insets create the spacing
                val cellWidth = u * PdfGrid.CELL_W
                val cellHeight = u * PdfGrid.CELL_H * if (uiState.isLargeIcons) 1.06f else 1f
                val totalRows = placedItems.maxOfOrNull { it.row + it.spanRows } ?: 0
                val gridHeight = if (totalRows == 0) 1.dp else cellHeight * totalRows

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(gridHeight)
                ) {
                    placedItems.forEach { placed ->
                        val itemWidth = cellWidth * placed.spanColumns + gap * (placed.spanColumns - 1)
                        val itemHeight = cellHeight * placed.spanRows + gap * (placed.spanRows - 1)
                        Box(
                            modifier = Modifier
                                .offset(
                                    x = sidePadding + (cellWidth + gap) * placed.column,
                                    y = (cellHeight + gap) * placed.row
                                )
                                .size(itemWidth, itemHeight)
                                .onGloballyPositioned { coords ->
                                    val pos = coords.positionInWindow()
                                    itemBounds[placed.item.id] = ItemBoundsDp(
                                        left = with(density) { pos.x.toDp().value },
                                        top = with(density) { pos.y.toDp().value },
                                        width = with(density) { coords.size.width.toDp().value },
                                        height = with(density) { coords.size.height.toDp().value }
                                    )
                                }
                                .then(
                                    if (uiState.isEditMode) {
                                        Modifier.pointerInput(placed.item.id, uiState.isEditMode) {
                                            detectDragGesturesAfterLongPress(
                                                onDragStart = {
                                                    dragItemId = placed.item.id
                                                    dragOffsetPx = Offset.Zero
                                                },
                                                onDrag = { change, amount ->
                                                    change.consume()
                                                    dragOffsetPx += amount
                                                },
                                                onDragEnd = {
                                                    val draggedId = dragItemId
                                                    val off = dragOffsetPx
                                                    dragItemId = null
                                                    dragOffsetPx = Offset.Zero
                                                    val placedNow = currentPlaced
                                                    val from = placedNow.firstOrNull { it.item.id == draggedId }
                                                    if (from != null && (off.x != 0f || off.y != 0f)) {
                                                        val cwPx = with(density) { cellWidth.toPx() }
                                                        val chPx = with(density) { cellHeight.toPx() }
                                                        if (cwPx > 0f && chPx > 0f) {
                                                            val targetCol = ((from.column * cwPx + off.x) / cwPx)
                                                                .roundToInt().coerceIn(0, 3)
                                                            val targetRow = ((from.row * chPx + off.y) / chPx)
                                                                .roundToInt().coerceAtLeast(0)
                                                            val centerCol = targetCol
                                                            val centerRow = targetRow
                                                            val target = placedNow.firstOrNull {
                                                                it.item.id != draggedId &&
                                                                    centerCol in it.column until (it.column + it.spanColumns) &&
                                                                    centerRow in it.row until (it.row + it.spanRows)
                                                            }
                                                            if (target != null) {
                                                                draggedId?.let { currentSelect(it) }
                                                                currentSelect(target.item.id)
                                                            }
                                                        }
                                                    }
                                                },
                                                onDragCancel = {
                                                    dragItemId = null
                                                    dragOffsetPx = Offset.Zero
                                                }
                                            )
                                        }
                                    } else Modifier
                                )
                                .then(
                                    if (dragItemId == placed.item.id) {
                                        Modifier
                                            .zIndex(2f)
                                            .offset(
                                                x = with(density) { dragOffsetPx.x.toDp() },
                                                y = with(density) { dragOffsetPx.y.toDp() }
                                            )
                                    } else Modifier
                                )
                        ) {
                            when (val slotItem = placed.item) {
                                is HomeSlotItem.AppShortcut -> {
                                    val app = uiState.appMap[slotItem.appKey]
                                    if (app != null) {
                                        Box(
                                            contentAlignment = Alignment.TopCenter,
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            val wantedIcon = rememberPdfUnit() * PdfGrid.ICON
                                            LauncherAppIconTile(
                                                app = app,
                                                appCatalogRepository = appCatalogRepository,
                                                iconStyleMode = uiState.iconStyleMode,
                                                tintColor = tintColor,
                                                isLargeIcons = uiState.isLargeIcons,
                                                isEditMode = uiState.isEditMode,
                                                isSelectedForMove = uiState.selectedHomeItemForMoveId == slotItem.id,
                                                iconSize = wantedIcon,
                                                tileWidth = cellWidth,
                                                onClick = {
                                                    if (uiState.isEditMode) {
                                                        onSelectItemInEditMode(slotItem.id)
                                                    } else {
                                                        onAppClick(app)
                                                    }
                                                },
                                                onLongClick = { onAppLongPress(slotItem.id, slotItem.appKey, false, itemBounds[slotItem.id]) },
                                                canRemove = slotItem.appKey !in uiState.lockedAppKeys,
                                                isLocked = slotItem.appKey in uiState.lockedAppKeys,
                                                onRemoveClick = { onRemoveHomeItem(slotItem.id) },
                                                modifier = Modifier.padding(top = rememberPdfUnit() * PdfGrid.ICON_TOP_INSET)
                                            )
                                        }
                                    }
                                }
                                is HomeSlotItem.WidgetCard -> {
                                  Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(
                                            horizontal = rememberPdfUnit() * PdfGrid.WIDGET_INSET_X,
                                            vertical = rememberPdfUnit() * PdfGrid.WIDGET_INSET_Y
                                        )
                                  ) {
                                    RenderHomeWidget(
                                        item = slotItem,
                                        uiState = uiState,
                                        tintColor = tintColor,
                                        appCatalogRepository = appCatalogRepository,
                                        onAppClick = onAppClick,
                                        onLongClick = { onItemLongPress(slotItem.id) },
                                        onSelectInEditMode = { onSelectItemInEditMode(slotItem.id) },
                                        onRemove = { onRemoveHomeItem(slotItem.id) },
                                        onOpenAppLibraryPage = onOpenAppLibraryPage,
                                        onRequestCalendarPermission = onRequestCalendarPermission,
                                        onRefreshWeather = onRefreshWeather,
                                        appWidgetHost = appWidgetHost,
                                        onNowPlayingPlayPause = onNowPlayingPlayPause,
                                        onNowPlayingNext = onNowPlayingNext,
                                        onNowPlayingPrevious = onNowPlayingPrevious,
                                        onOpenAlarms = onOpenAlarms,
                                        onAppLongPress = onAppLongPress,
                                        height = itemHeight - rememberPdfUnit() * PdfGrid.WIDGET_INSET_Y * 2,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                  }
                                }
                                is HomeSlotItem.AppWidgetItem -> {
                                  Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(
                                            horizontal = rememberPdfUnit() * PdfGrid.WIDGET_INSET_X,
                                            vertical = rememberPdfUnit() * PdfGrid.WIDGET_INSET_Y
                                        )
                                  ) {
                                    WidgetContainerFrame(
                                        widgetId = slotItem.id,
                                        widgetLabel = slotItem.label,
                                        isEditMode = uiState.isEditMode,
                                        isSelectedForMove = uiState.selectedHomeItemForMoveId == slotItem.id,
                                        height = itemHeight - rememberPdfUnit() * PdfGrid.WIDGET_INSET_Y * 2,
                                        onClick = {
                                            if (uiState.isEditMode) onSelectItemInEditMode(slotItem.id)
                                        },
                                        onLongClick = { onItemLongPress(slotItem.id) },
                                        onRemoveClick = { onRemoveHomeItem(slotItem.id) },
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        AppWidgetHostCell(
                                            item = slotItem,
                                            host = appWidgetHost,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                  }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RenderHomeWidget(
    item: HomeSlotItem.WidgetCard,
    uiState: LauncherUiState,
    tintColor: Color,
    appCatalogRepository: AppCatalogRepository,
    onAppClick: (InstalledApp) -> Unit,
    onLongClick: () -> Unit,
    onSelectInEditMode: () -> Unit,
    onRemove: () -> Unit,
    onOpenAppLibraryPage: () -> Unit,
    onRequestCalendarPermission: () -> Unit,
    onRefreshWeather: () -> Unit,
    appWidgetHost: AppWidgetHost,
    onNowPlayingPlayPause: () -> Unit = {},
    onNowPlayingNext: () -> Unit = {},
    onNowPlayingPrevious: () -> Unit = {},
    onOpenAlarms: () -> Unit = {},
    onAppLongPress: (String, String, Boolean, ItemBoundsDp?) -> Unit = { _, _, _, _ -> },
    height: Dp,
    modifier: Modifier = Modifier
) {

    WidgetContainerFrame(
        widgetId = item.id,
        widgetLabel = item.widgetType.title,
        isEditMode = uiState.isEditMode,
        isSelectedForMove = uiState.selectedHomeItemForMoveId == item.id,
        height = height,
        onClick = {
            if (uiState.isEditMode) {
                onSelectInEditMode()
            } else when (item.widgetType) {
                WidgetType.WEATHER -> onRefreshWeather()
                WidgetType.ALARM -> onOpenAlarms()
                WidgetType.PHOTOS -> uiState.appMap.values.firstOrNull { app ->
                    val s = "${app.packageName} ${app.label}".lowercase()
                    s.contains("photo") || s.contains("gallery")
                }?.let(onAppClick)
                WidgetType.NOW_PLAYING -> uiState.appMap.values.firstOrNull { app ->
                    val s = "${app.packageName} ${app.label}".lowercase()
                    s.contains("music") || s.contains("spotify") || s.contains("youtube")
                }?.let(onAppClick)
                else -> Unit
            }
        },
        onLongClick = onLongClick,
        onRemoveClick = onRemove,
        modifier = modifier
    ) {
        when (item.widgetType) {
            WidgetType.SUGGESTIONS -> {
                SuggestionsWidgetCard(
                    suggestedApps = uiState.suggestedApps,
                    appCatalogRepository = appCatalogRepository,
                    iconStyleMode = uiState.iconStyleMode,
                    tintColor = tintColor,
                    isEditMode = uiState.isEditMode,
                    onAppClick = onAppClick,
                    onOpenAppLibrary = onOpenAppLibraryPage,
                    onAppLongPress = { app, bounds ->
                        onAppLongPress("sug_" + app.key, app.key, false, bounds)
                    }
                )
            }
            WidgetType.WEATHER -> {
                WeatherWidgetCard(
                    weather = uiState.weather,
                    iconStyleMode = uiState.iconStyleMode,
                    tintColor = tintColor
                )
            }
            WidgetType.CALENDAR -> {
                CalendarWidgetCard(
                    calendar = uiState.calendar,
                    iconStyleMode = uiState.iconStyleMode,
                    tintColor = tintColor,
                    isEditMode = uiState.isEditMode,
                    onRequestPermission = onRequestCalendarPermission
                )
            }
            WidgetType.BATTERY -> {
                BatteryWidgetCard(
                    battery = uiState.battery,
                    iconStyleMode = uiState.iconStyleMode,
                    tintColor = tintColor
                )
            }
            WidgetType.STORAGE -> {
                StorageWidgetCard(
                    storage = uiState.storage,
                    iconStyleMode = uiState.iconStyleMode,
                    tintColor = tintColor
                )
            }
            WidgetType.ALARM -> {
                AlarmWidgetCard(
                    alarm = uiState.alarm,
                    iconStyleMode = uiState.iconStyleMode,
                    tintColor = tintColor
                )
            }
            WidgetType.SUNRISE -> {
                SunriseWidgetCard(
                    sunTimes = uiState.sunTimes,
                    iconStyleMode = uiState.iconStyleMode,
                    tintColor = tintColor
                )
            }
            WidgetType.WORLD_CLOCK -> {
                WorldClockWidgetCard(
                    iconStyleMode = uiState.iconStyleMode,
                    tintColor = tintColor
                )
            }
            WidgetType.PHOTOS -> {
                PhotosWidgetCard()
            }
            WidgetType.NOW_PLAYING -> {
                NowPlayingWidgetCard(
                    nowPlaying = uiState.nowPlaying,
                    iconStyleMode = uiState.iconStyleMode,
                    tintColor = tintColor,
                    onPlayPause = onNowPlayingPlayPause,
                    onSkipNext = onNowPlayingNext,
                    onSkipPrevious = onNowPlayingPrevious
                )
            }
        }
    }
}
