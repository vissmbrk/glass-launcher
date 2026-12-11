package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppCatalogRepository
import com.example.model.AppLibraryFolder
import com.example.model.IconStyleMode
import com.example.model.InstalledApp
import com.example.model.LauncherUiState
import com.example.ui.glass.GlassTone
import com.example.ui.glass.LauncherAppIconTile
import com.example.ui.glass.LiquidGlassSurface
import com.example.ui.glass.StyledAppIconGlyph
import com.example.ui.icons.SfSymbolImage
import com.example.ui.icons.SfSymbols
import com.example.ui.theme.GlassDivider
import kotlinx.coroutines.launch

@Composable
fun AppLibraryPageContent(
    uiState: LauncherUiState,
    appCatalogRepository: AppCatalogRepository,
    onAppClick: (InstalledApp) -> Unit,
    onOpenFolder: (AppLibraryFolder) -> Unit,
    onActivateSearch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tintColor = Color(uiState.tintColorArgb)

    // Swipe down while the grid is already at the very top opens Library Search.
    // While scrolled down, the same gesture just scrolls the grid back up first.
    val gridState = rememberLazyGridState()
    val density = LocalDensity.current
    val swipeAccum = remember { mutableFloatStateOf(0f) }
    val swipeThresholdPx by rememberUpdatedState(with(density) { 70.dp.toPx() })
    val currentActivateSearch by rememberUpdatedState(onActivateSearch)
    val swipeDownConnection = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (available.y > 0f) {
                    swipeAccum.floatValue += available.y
                    if (swipeAccum.floatValue > swipeThresholdPx) {
                        swipeAccum.floatValue = 0f
                        currentActivateSearch()
                    }
                }
                return Offset.Zero
            }
        }
    }
    LaunchedEffect(gridState.firstVisibleItemIndex, gridState.firstVisibleItemScrollOffset) {
        if (gridState.firstVisibleItemIndex > 0 || gridState.firstVisibleItemScrollOffset > 0) {
            swipeAccum.floatValue = 0f
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .testTag("app_library_grid_page")
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Top Liquid Glass App Library Search Trigger Pill (PDF Page 3)
        LiquidGlassSurface(
            shape = CircleShape,
            cornerRadiusHint = 28.dp,
            tone = GlassTone.CLEAR_DARK,
            tintColor = if (uiState.iconStyleMode == IconStyleMode.TINTED) tintColor else null,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clickable(role = Role.Button, onClick = onActivateSearch)
                .testTag("app_library_search_bar")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                SfSymbolImage(
                    resId = R.drawable.sf_magnifyingglass,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.78f),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.app_library_title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = Color.White.copy(alpha = 0.80f)
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        LazyVerticalGrid(
            state = gridState,
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(swipeDownConnection)
        ) {
            items(uiState.appLibraryFolders, key = { it.category.name }) { folder ->
                AppLibraryFolderCard(
                    folder = folder,
                    appCatalogRepository = appCatalogRepository,
                    iconStyleMode = uiState.iconStyleMode,
                    tintColor = tintColor,
                    onAppClick = onAppClick,
                    onOpenFolder = { onOpenFolder(folder) }
                )
            }
        }
    }
}

@Composable
private fun AppLibraryFolderCard(
    folder: AppLibraryFolder,
    appCatalogRepository: AppCatalogRepository,
    iconStyleMode: IconStyleMode,
    tintColor: Color,
    onAppClick: (InstalledApp) -> Unit,
    onOpenFolder: () -> Unit
) {
    val topApps = folder.apps.take(3)
    val miniApps = folder.apps.drop(3).take(4)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        LiquidGlassSurface(
            shape = RoundedCornerShape(30.dp),
            cornerRadiusHint = 30.dp,
            tone = if (iconStyleMode == IconStyleMode.DARK) GlassTone.FROST_DARK else GlassTone.CLEAR_DARK,
            tintColor = if (iconStyleMode == IconStyleMode.TINTED) tintColor else null,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clickable(role = Role.Button, onClick = onOpenFolder)
                .testTag("folder_${folder.category.name}")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FolderLargeSlot(
                        app = topApps.getOrNull(0),
                        appCatalogRepository = appCatalogRepository,
                        iconStyleMode = iconStyleMode,
                        tintColor = tintColor,
                        onAppClick = onAppClick,
                        modifier = Modifier.weight(1f)
                    )
                    FolderLargeSlot(
                        app = topApps.getOrNull(1),
                        appCatalogRepository = appCatalogRepository,
                        iconStyleMode = iconStyleMode,
                        tintColor = tintColor,
                        onAppClick = onAppClick,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FolderLargeSlot(
                        app = topApps.getOrNull(2),
                        appCatalogRepository = appCatalogRepository,
                        iconStyleMode = iconStyleMode,
                        tintColor = tintColor,
                        onAppClick = onAppClick,
                        modifier = Modifier.weight(1f)
                    )

                    // Bottom-right 2x2 Mini Cluster (PDF Page 3)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(role = Role.Button, onClick = onOpenFolder)
                            .padding(2.dp)
                    ) {
                        if (miniApps.isNotEmpty()) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    MiniClusterIcon(miniApps.getOrNull(0), appCatalogRepository, iconStyleMode, tintColor, Modifier.weight(1f))
                                    MiniClusterIcon(miniApps.getOrNull(1), appCatalogRepository, iconStyleMode, tintColor, Modifier.weight(1f))
                                }
                                Row(
                                    modifier = Modifier.weight(1f).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    MiniClusterIcon(miniApps.getOrNull(2), appCatalogRepository, iconStyleMode, tintColor, Modifier.weight(1f))
                                    MiniClusterIcon(miniApps.getOrNull(3), appCatalogRepository, iconStyleMode, tintColor, Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = folder.category.displayTitle,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Medium,
                shadow = androidx.compose.ui.graphics.Shadow(
                    color = Color.Black.copy(alpha = 0.55f),
                    offset = androidx.compose.ui.geometry.Offset(0f, 1.5f),
                    blurRadius = 4f
                )
            ),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun FolderLargeSlot(
    app: InstalledApp?,
    appCatalogRepository: AppCatalogRepository,
    iconStyleMode: IconStyleMode,
    tintColor: Color,
    onAppClick: (InstalledApp) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.aspectRatio(1f)
    ) {
        if (app != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onAppClick(app) }
            ) {
                StyledAppIconGlyph(
                    packageName = app.packageName,
                    activityName = app.activityName,
                    label = app.label,
                    appCatalogRepository = appCatalogRepository,
                    iconStyleMode = iconStyleMode,
                    tintColor = tintColor,
                    size = 62.dp,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun MiniClusterIcon(
    app: InstalledApp?,
    appCatalogRepository: AppCatalogRepository,
    iconStyleMode: IconStyleMode,
    tintColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.aspectRatio(1f)
    ) {
        if (app != null) {
            StyledAppIconGlyph(
                packageName = app.packageName,
                activityName = app.activityName,
                label = app.label,
                appCatalogRepository = appCatalogRepository,
                iconStyleMode = iconStyleMode,
                tintColor = tintColor,
                size = 26.dp,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun ExpandedFolderDialog(
    folder: AppLibraryFolder,
    appCatalogRepository: AppCatalogRepository,
    iconStyleMode: IconStyleMode,
    tintColor: Color,
    onAppClick: (InstalledApp) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.28f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .padding(24.dp)
            .testTag("expanded_folder_overlay")
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = folder.category.displayTitle,
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 26.sp),
                color = Color.White,
                modifier = Modifier.padding(bottom = 18.dp)
            )
            LiquidGlassSurface(
                shape = RoundedCornerShape(34.dp),
                cornerRadiusHint = 34.dp,
                tone = GlassTone.FROST_LIGHT,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(folder.apps, key = { it.key }) { app ->
                        LauncherAppIconTile(
                            app = app,
                            appCatalogRepository = appCatalogRepository,
                            iconStyleMode = iconStyleMode,
                            tintColor = tintColor,
                            isLargeIcons = false,
                            showLabel = true,
                            onClick = { onAppClick(app) }
                        )
                    }
                }
            }
        }
    }
}

data class AlphabetSection(
    val header: String,
    val apps: List<InstalledApp>
)

fun groupAppsAlphabetically(apps: List<InstalledApp>, query: String): List<AlphabetSection> {
    val q = query.trim().lowercase()
    val filtered = if (q.isEmpty()) apps else apps.filter {
        it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q)
    }
    return filtered
        .groupBy { app ->
            val first = app.label.trim().firstOrNull()?.uppercaseChar()
            if (first != null && first in 'A'..'Z') first.toString() else "#"
        }
        .toList()
        .sortedWith(compareBy { if (it.first == "#") "ZZZ" else it.first })
        .map { (letter, list) -> AlphabetSection(letter, list) }
}

@Composable
fun AppLibraryAlphabeticalOverlay(
    uiState: LauncherUiState,
    appCatalogRepository: AppCatalogRepository,
    onQueryChange: (String) -> Unit,
    onAppClick: (InstalledApp) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusRequester = remember { FocusRequester() }
    val tintColor = Color(uiState.tintColorArgb)
    val sections = remember(uiState.allApps, uiState.appLibraryQuery) {
        groupAppsAlphabetically(uiState.allApps, uiState.appLibraryQuery)
    }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val sectionIndexMap = remember(sections) {
        buildMap {
            var idx = 0
            sections.forEach { sec ->
                put(sec.header, idx)
                idx += 1 + sec.apps.size
            }
        }
    }
    // PDF Page 4 rail order: A at the top, Z then "#" at the bottom.
    val indexLetters = remember {
        ('A'..'Z').map { it.toString() } + listOf("#")
    }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.12f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp)
            .testTag("app_library_az_overlay")
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Top Search Pill + Cancel Button (PDF Page 4)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            LiquidGlassSurface(
                shape = CircleShape,
                cornerRadiusHint = 28.dp,
                tone = GlassTone.CLEAR_DARK,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp)
                ) {
                    SfSymbolImage(
                        resId = R.drawable.sf_magnifyingglass,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (uiState.appLibraryQuery.isEmpty()) {
                            Text(
                                text = stringResource(R.string.app_library_title),
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White.copy(alpha = 0.68f)
                            )
                        }
                        BasicTextField(
                            value = uiState.appLibraryQuery,
                            onValueChange = onQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
                            cursorBrush = SolidColor(Color(0xFF0A84FF)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(focusRequester)
                                .testTag("app_library_az_input")
                        )
                    }
                    if (uiState.appLibraryQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onQueryChange("") },
                            modifier = Modifier.size(40.dp)
                        ) {
                            SfSymbolImage(
                                resId = R.drawable.sf_xmark,
                                contentDescription = "Clear",
                                tint = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(2.dp))

            // PDF Page 4: plain white "Cancel" text beside the search pill (no button chrome).
            Text(
                text = stringResource(R.string.cancel),
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.5.sp),
                color = Color.White,
                modifier = Modifier
                    .clickable(role = Role.Button, onClick = onDismiss)
                    .padding(horizontal = 8.dp, vertical = 10.dp)
                    .testTag("app_library_az_cancel")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(end = 26.dp, bottom = 28.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                sections.forEach { section ->
                    item(key = "hdr_${section.header}") {
                        Text(
                            text = section.header,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = Color.White.copy(alpha = 0.55f),
                            modifier = Modifier.padding(top = 18.dp, bottom = 8.dp, start = 4.dp)
                        )
                    }
                    items(section.apps, key = { "az_${it.key}" }) { app ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onAppClick(app) }
                                .padding(vertical = 10.dp, horizontal = 4.dp)
                                .testTag("az_app_${app.packageName}")
                        ) {
                            StyledAppIconGlyph(
                                packageName = app.packageName,
                                activityName = app.activityName,
                                label = app.label,
                                appCatalogRepository = appCatalogRepository,
                                iconStyleMode = uiState.iconStyleMode,
                                tintColor = tintColor,
                                size = 54.dp
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Normal
                                ),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        HorizontalDivider(
                            color = GlassDivider,
                            modifier = Modifier.padding(start = 72.dp)
                        )
                    }
                }
            }

            // Right-edge # A-Z Scrubber Bar (PDF Page 4)
            var railHeightPx by remember { mutableStateOf(1) }
            fun scrollToY(y: Float) {
                val frac = (y / railHeightPx.toFloat()).coerceIn(0f, 0.999f)
                val letterIdx = (frac * indexLetters.size).toInt().coerceIn(0, indexLetters.lastIndex)
                val targetLetter = indexLetters[letterIdx]
                val itemIndex = sectionIndexMap[targetLetter]
                    ?: sections.firstOrNull { it.header >= targetLetter }?.let { sectionIndexMap[it.header] }
                if (itemIndex != null) {
                    coroutineScope.launch { listState.scrollToItem(itemIndex) }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight(0.84f)
                    .width(24.dp)
                    .onSizeChanged { railHeightPx = it.height.coerceAtLeast(1) }
                    .pointerInput(sections) {
                        detectVerticalDragGestures(
                            onDragStart = { offset -> scrollToY(offset.y) },
                            onVerticalDrag = { change, _ -> scrollToY(change.position.y) }
                        )
                    }
                    .testTag("az_scrubber_rail")
            ) {
                indexLetters.forEach { letter ->
                    val active = sectionIndexMap.containsKey(letter)
                    Text(
                        text = letter,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = if (active) Color.White.copy(alpha = 0.92f) else Color.White.copy(alpha = 0.35f),
                        modifier = Modifier.clickable(enabled = active) {
                            sectionIndexMap[letter]?.let { idx ->
                                coroutineScope.launch { listState.animateScrollToItem(idx) }
                            }
                        }
                    )
                }
            }
        }
    }
}
