package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppCatalogRepository
import com.example.model.HomePageModel
import com.example.model.HomeSlotItem
import com.example.model.LauncherUiState
import com.example.model.WidgetType
import com.example.ui.glass.GlassTone
import com.example.ui.glass.LiquidGlassSurface
import com.example.ui.glass.StyledAppIconGlyph
import com.example.ui.icons.SfSymbolImage
import com.example.ui.icons.SfSymbols
import com.example.ui.theme.AppleBlue
import com.example.ui.theme.AppleCoral

@Composable
fun EditPagesOverlay(
    uiState: LauncherUiState,
    appCatalogRepository: AppCatalogRepository,
    onSelectPage: (Int) -> Unit,
    onDeletePage: (String) -> Unit,
    onAddPage: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tintColor = Color(uiState.tintColorArgb)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.16f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("edit_pages_overlay"),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Right Done Capsule (PDF Page 8)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.End
        ) {
            LiquidGlassSurface(
                shape = CircleShape,
                cornerRadiusHint = 22.dp,
                tone = GlassTone.FROST_LIGHT,
                modifier = Modifier
                    .height(48.dp)
                    .clickable(role = Role.Button, onClick = onDone)
                    .testTag("edit_pages_done_button")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 22.dp)
                ) {
                    Text(
                        text = stringResource(R.string.done),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White
                    )
                }
            }
        }

        // Horizontally Scrollable Miniature Page Previews + Red Frosted X Remove Buttons (PDF Page 8)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            itemsIndexed(uiState.pages, key = { _, page -> page.id }) { index, page ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(30.dp),
                        cornerRadiusHint = 30.dp,
                        tone = GlassTone.FROST_DARK,
                        modifier = Modifier
                            .width(172.dp)
                            .height(348.dp)
                            .clickable { onSelectPage(index) }
                            .testTag("edit_page_card_${page.id}")
                    ) {
                        MiniHomePagePreview(
                            page = page,
                            uiState = uiState,
                            tintColor = tintColor,
                            appCatalogRepository = appCatalogRepository
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (uiState.pages.size > 1) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable(role = Role.Button) { onDeletePage(page.id) }
                                .testTag("delete_page_${page.id}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(AppleCoral.copy(alpha = 0.88f))
                                    .border(1.dp, Color.White.copy(alpha = 0.7f), CircleShape)
                            ) {
                                SfSymbolImage(
                                    resId = R.drawable.sf_xmark,
                                    contentDescription = "Delete page ${index + 1}",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.height(48.dp))
                    }
                }
            }

            // Add Page Card
            item(key = "add_new_page_card") {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(30.dp),
                        cornerRadiusHint = 30.dp,
                        tone = GlassTone.FROST_LIGHT,
                        modifier = Modifier
                            .width(172.dp)
                            .height(348.dp)
                            .clickable(role = Role.Button, onClick = onAddPage)
                            .testTag("add_new_page_button")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.25f))
                            ) {
                                Icon(
                                    imageVector = SfSymbols.Plus,
                                    contentDescription = "Add new page",
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "New Page",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(62.dp))
                }
            }
        }
    }
}

@Composable
private fun MiniHomePagePreview(
    page: HomePageModel,
    uiState: LauncherUiState,
    tintColor: Color,
    appCatalogRepository: AppCatalogRepository
) {
    // Miniature of the real page using the same 4-column grid as Home (PDF Page 8).
    val placedItems = placeItemsIntoGrid(page.items, maxRows = uiState.maxGridRows)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth().weight(1f)) {
            val gap = 5.dp
            val cellWidth = (maxWidth - gap * 3) / 4
            val totalRows = placedItems.maxOfOrNull { it.row + it.spanRows } ?: 0
            val cellHeight = if (totalRows > 0) {
                minOf(cellWidth * 1.18f, (maxHeight - gap * (totalRows - 1)) / totalRows)
            } else cellWidth

            placedItems.forEach { placed ->
                val itemWidth = cellWidth * placed.spanColumns + gap * (placed.spanColumns - 1)
                val itemHeight = cellHeight * placed.spanRows + gap * (placed.spanRows - 1)
                Box(
                    modifier = Modifier
                        .offset(
                            x = (cellWidth + gap) * placed.column,
                            y = (cellHeight + gap) * placed.row
                        )
                        .size(itemWidth, itemHeight)
                ) {
                    when (val slotItem = placed.item) {
                        is HomeSlotItem.AppShortcut -> {
                            val app = uiState.appMap[slotItem.appKey]
                            if (app != null) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    StyledAppIconGlyph(
                                        packageName = app.packageName,
                                        activityName = app.activityName,
                                        label = app.label,
                                        appCatalogRepository = appCatalogRepository,
                                        iconStyleMode = uiState.iconStyleMode,
                                        tintColor = tintColor,
                                        size = minOf(cellWidth * 0.86f, cellHeight * 0.72f)
                                    )
                                }
                            }
                        }
                        is HomeSlotItem.WidgetCard -> {
                            MiniWidgetFace(
                                type = slotItem.widgetType,
                                uiState = uiState,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        is HomeSlotItem.AppWidgetItem -> {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(alpha = 0.18f))
                                    .border(0.75.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            ) {
                                Text(
                                    text = slotItem.label.take(2).uppercase(),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Miniature Dock preview at bottom
        Row(
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color.Black.copy(alpha = 0.35f))
                .border(0.75.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                .padding(horizontal = 8.dp)
        ) {
            uiState.dockAppKeys.take(4).forEach { key ->
                val app = uiState.appMap[key]
                if (app != null) {
                    StyledAppIconGlyph(
                        packageName = app.packageName,
                        activityName = app.activityName,
                        label = app.label,
                        appCatalogRepository = appCatalogRepository,
                        iconStyleMode = uiState.iconStyleMode,
                        tintColor = tintColor,
                        size = 24.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniWidgetFace(type: WidgetType, uiState: LauncherUiState, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(12.dp)
    val bg = when (type) {
        WidgetType.WEATHER -> com.example.ui.theme.WeatherDayTop
        WidgetType.CALENDAR -> Color.White
        else -> Color.White.copy(alpha = 0.18f)
    }
    Box(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .border(0.75.dp, Color.White.copy(alpha = 0.4f), shape)
            .padding(6.dp)
    ) {
        when (type) {
            WidgetType.WEATHER -> Text(
                text = uiState.weather.temperatureC?.let { "$it\u00B0" } ?: "--\u00B0",
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.Light),
                color = Color.White,
                modifier = Modifier.align(Alignment.TopStart)
            )
            WidgetType.CALENDAR -> Text(
                text = uiState.calendar?.dayOfMonth?.toString() ?: "10",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp, fontWeight = FontWeight.Light),
                color = Color.Black,
                modifier = Modifier.align(Alignment.TopStart)
            )
            WidgetType.BATTERY -> Text(
                text = "${uiState.battery.percentage}%",
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                color = Color.White,
                modifier = Modifier.align(Alignment.BottomStart)
            )
            WidgetType.STORAGE -> Text(
                text = "${uiState.storage.usedGb}GB",
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                color = Color.White,
                modifier = Modifier.align(Alignment.BottomStart)
            )
            WidgetType.SUGGESTIONS -> Unit
            WidgetType.ALARM,
            WidgetType.SUNRISE,
            WidgetType.WORLD_CLOCK,
            WidgetType.PHOTOS,
            WidgetType.NOW_PLAYING -> Unit
        }
    }
}
