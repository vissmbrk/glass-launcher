package com.example.ui.screens

import android.appwidget.AppWidgetProviderInfo
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppCatalogRepository
import com.example.data.AppWidgetRepository
import com.example.model.LauncherUiState
import com.example.model.WidgetApp
import com.example.model.WidgetType
import androidx.compose.runtime.CompositionLocalProvider
import com.example.ui.glass.LocalGlassBackdrop
import com.example.ui.icons.SfSymbolImage
import com.example.ui.icons.SfSymbols
import com.example.ui.theme.AppleBlue
import com.example.ui.theme.CalendarTextPrimary
import com.example.ui.theme.CalendarTextSecondary
import com.example.ui.widgets.AlarmWidgetCard
import com.example.ui.widgets.BatteryWidgetCard
import com.example.ui.widgets.CalendarWidgetCard
import com.example.ui.widgets.NowPlayingWidgetCard
import com.example.ui.widgets.PhotosWidgetCard
import com.example.ui.widgets.StorageWidgetCard
import com.example.ui.widgets.SuggestionsWidgetCard
import com.example.ui.widgets.SunriseWidgetCard
import com.example.ui.widgets.WeatherWidgetCard
import com.example.ui.widgets.WorldClockWidgetCard

private val wideWidgetTypes = listOf(
    WidgetType.WEATHER,
    WidgetType.CALENDAR,
    WidgetType.SUGGESTIONS,
    WidgetType.NOW_PLAYING
)

private val smallWidgetTypes = listOf(
    WidgetType.ALARM,
    WidgetType.SUNRISE,
    WidgetType.WORLD_CLOCK,
    WidgetType.PHOTOS,
    WidgetType.BATTERY,
    WidgetType.STORAGE
)

@Composable
fun AddWidgetsSheet(
    uiState: LauncherUiState,
    appCatalogRepository: AppCatalogRepository,
    onSearchChange: (String) -> Unit,
    onAddWidget: (WidgetType) -> Unit,
    onAddAppWidget: (AppWidgetProviderInfo) -> Unit,
    onRequestCalendarPermission: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tintColor = Color(uiState.tintColorArgb)
    var selectedApp by remember { mutableStateOf<WidgetApp?>(null) }

    val query = uiState.widgetSearchQuery.trim().lowercase()
    fun matchesWidget(type: WidgetType) =
        query.isEmpty() || type.title.lowercase().contains(query) || type.subtitle.lowercase().contains(query)

    val wideWidgets = wideWidgetTypes.filter(::matchesWidget)
    val smallWidgets = smallWidgetTypes.filter(::matchesWidget)
    val widgetApps = uiState.widgetApps.filter { app ->
        query.isEmpty() || app.label.lowercase().contains(query) || app.packageName.lowercase().contains(query)
    }

    // Widget previews sit on the white sheet, not the wallpaper: no backdrop sampling.
    CompositionLocalProvider(LocalGlassBackdrop provides null) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.20f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .testTag("add_widgets_sheet"),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .background(Color(0xFFF8F8FA))
                .windowInsetsPadding(WindowInsets.navigationBars)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            val pickedApp = selectedApp
            if (pickedApp != null) {
                AppWidgetProviderPicker(
                    app = pickedApp,
                    onClose = { selectedApp = null },
                    onAdd = onAddAppWidget
                )
            } else {
                // Header Row (PDF Page 7)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 14.dp, top = 16.dp, bottom = 10.dp)
                ) {
                    Spacer(modifier = Modifier.size(48.dp))
                    Text(
                        text = stringResource(R.string.widgets_title),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = CalendarTextPrimary
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("widgets_close_button")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE3E5EC))
                        ) {
                            SfSymbolImage(
                                resId = R.drawable.sf_xmark,
                                contentDescription = "Close widgets",
                                tint = CalendarTextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Search Pill (PDF Page 7)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .height(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEFF0F3))
                        .padding(horizontal = 14.dp)
                ) {
                    SfSymbolImage(
                        resId = R.drawable.sf_magnifyingglass,
                        contentDescription = null,
                        tint = CalendarTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                        if (uiState.widgetSearchQuery.isEmpty()) {
                            Text(
                                text = stringResource(R.string.search_placeholder),
                                style = MaterialTheme.typography.bodyMedium,
                                color = CalendarTextSecondary
                            )
                        }
                        BasicTextField(
                            value = uiState.widgetSearchQuery,
                            onValueChange = onSearchChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = CalendarTextPrimary),
                            cursorBrush = SolidColor(AppleBlue),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("widgets_search_input")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Built-in widgets first (wide rows, then a 2-column grid), then apps
                // that ship their own AppWidgets — same layout as the reference photo.
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(wideWidgets, key = { "wide_${it.name}" }) { widgetType ->
                        BuiltinWidgetEntry(
                            widgetType = widgetType,
                            uiState = uiState,
                            appCatalogRepository = appCatalogRepository,
                            onRequestCalendarPermission = onRequestCalendarPermission,
                            onAdd = { onAddWidget(widgetType) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    items(smallWidgets.chunked(2), key = { pair -> "small_${pair.first().name}" }) { pair ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            pair.forEach { widgetType ->
                                BuiltinWidgetEntry(
                                    widgetType = widgetType,
                                    uiState = uiState,
                                    appCatalogRepository = appCatalogRepository,
                                    onRequestCalendarPermission = onRequestCalendarPermission,
                                    onAdd = { onAddWidget(widgetType) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }

                    if (widgetApps.isNotEmpty()) {
                        item(key = "widget_apps_divider") {
                            HorizontalDivider(color = Color.Black.copy(alpha = 0.08f))
                        }
                        items(widgetApps, key = { "wapp_${it.packageName}" }) { app ->
                            WidgetAppRow(
                                app = app,
                                onClick = { selectedApp = app }
                            )
                        }
                    }

                    if (wideWidgets.isEmpty() && smallWidgets.isEmpty() && widgetApps.isEmpty()) {
                        item(key = "widgets_empty") {
                            Text(
                                text = "No widgets found",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CalendarTextSecondary,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun BuiltinWidgetEntry(
    widgetType: WidgetType,
    uiState: LauncherUiState,
    appCatalogRepository: AppCatalogRepository,
    onRequestCalendarPermission: () -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tintColor = Color(uiState.tintColorArgb)
    val isWide = widgetType in wideWidgetTypes
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isWide) widePreviewHeight(widgetType) else 152.dp)
                .clip(RoundedCornerShape(28.dp))
                .clickable(role = Role.Button, onClick = onAdd)
                .testTag("add_widget_btn_${widgetType.name}"),
            contentAlignment = Alignment.Center
        ) {
            when (widgetType) {
                WidgetType.WEATHER -> WeatherWidgetCard(
                    weather = uiState.weather,
                    iconStyleMode = uiState.iconStyleMode,
                    tintColor = tintColor,
                    modifier = Modifier.fillMaxSize()
                )
                WidgetType.CALENDAR -> CalendarWidgetCard(
                    calendar = uiState.calendar,
                    iconStyleMode = uiState.iconStyleMode,
                    tintColor = tintColor,
                    isEditMode = false,
                    onRequestPermission = onRequestCalendarPermission,
                    modifier = Modifier.fillMaxSize()
                )
                WidgetType.SUGGESTIONS -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White)
                ) {
                    SuggestionsWidgetCard(
                        suggestedApps = uiState.suggestedApps,
                        appCatalogRepository = appCatalogRepository,
                        iconStyleMode = uiState.iconStyleMode,
                        tintColor = tintColor,
                        isEditMode = true,
                        onAppClick = {},
                        onOpenAppLibrary = {},
                        modifier = Modifier.fillMaxSize()
                    )
                }
                WidgetType.NOW_PLAYING -> NowPlayingWidgetCard(
                    nowPlaying = uiState.nowPlaying,
                    iconStyleMode = uiState.iconStyleMode,
                    tintColor = tintColor,
                    onPlayPause = {},
                    onSkipNext = {},
                    onSkipPrevious = {},
                    modifier = Modifier.fillMaxSize()
                )
                WidgetType.ALARM -> AlarmWidgetCard(
                    alarm = uiState.alarm,
                    iconStyleMode = uiState.iconStyleMode,
                    tintColor = tintColor,
                    modifier = Modifier.fillMaxSize()
                )
                WidgetType.SUNRISE -> SunriseWidgetCard(
                    sunTimes = uiState.sunTimes,
                    iconStyleMode = uiState.iconStyleMode,
                    tintColor = tintColor,
                    modifier = Modifier.fillMaxSize()
                )
                WidgetType.WORLD_CLOCK -> WorldClockWidgetCard(
                    iconStyleMode = uiState.iconStyleMode,
                    tintColor = tintColor,
                    modifier = Modifier.fillMaxSize()
                )
                WidgetType.PHOTOS -> PhotosWidgetCard(modifier = Modifier.fillMaxSize())
                WidgetType.BATTERY -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF1F273B))
                ) {
                    BatteryWidgetCard(
                        battery = uiState.battery,
                        iconStyleMode = uiState.iconStyleMode,
                        tintColor = tintColor,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                WidgetType.STORAGE -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF1F273B))
                ) {
                    StorageWidgetCard(
                        storage = uiState.storage,
                        iconStyleMode = uiState.iconStyleMode,
                        tintColor = tintColor,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
        Text(
            text = widgetType.title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            ),
            color = CalendarTextPrimary,
            modifier = Modifier.padding(top = 10.dp)
        )
    }
}

private fun widePreviewHeight(type: WidgetType) = when (type) {
    WidgetType.CALENDAR -> 178.dp
    WidgetType.NOW_PLAYING -> 92.dp
    else -> 168.dp
}

@Composable
private fun WidgetAppRow(app: WidgetApp, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 10.dp)
            .testTag("widget_app_${app.packageName}")
    ) {
        AppIconImage(packageName = app.packageName, label = app.label, size = 46.dp)
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = app.label,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp),
            color = CalendarTextPrimary,
            maxLines = 1,
            modifier = Modifier.weight(1f)
        )
        SfSymbolImage(
            resId = R.drawable.sf_chevron_right,
            contentDescription = null,
            tint = CalendarTextSecondary,
            modifier = Modifier.size(15.dp)
        )
    }
    HorizontalDivider(color = Color.Black.copy(alpha = 0.07f))
}

@Composable
private fun AppIconImage(packageName: String, label: String, size: androidx.compose.ui.unit.Dp) {
    val context = LocalContext.current
    val bitmap = remember(packageName) {
        runCatching {
            val drawable = context.packageManager.getApplicationIcon(packageName)
            drawableToImageBitmap(drawable, 240)
        }.getOrNull()
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.24f))
            .background(Color(0xFFE4E6EE))
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = label.take(1).uppercase(),
                style = MaterialTheme.typography.titleMedium,
                color = CalendarTextPrimary
            )
        }
    }
}

private fun drawableToImageBitmap(drawable: Drawable?, maxDim: Int = 900) =
    drawable?.let {
        val w = it.intrinsicWidth.coerceIn(1, maxDim)
        val h = it.intrinsicHeight.coerceIn(1, maxDim)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bmp)
        it.setBounds(0, 0, w, h)
        it.draw(canvas)
        bmp.asImageBitmap()
    }

/** Per-app widget picker (reference photo 2): provider pages, dots, green Add button. */
@Composable
private fun AppWidgetProviderPicker(
    app: WidgetApp,
    onClose: () -> Unit,
    onAdd: (AppWidgetProviderInfo) -> Unit
) {
    val context = LocalContext.current
    val pagerState = rememberPagerState(pageCount = { app.providers.size })

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 14.dp, top = 16.dp, bottom = 6.dp)
        ) {
            AppIconImage(packageName = app.packageName, label = app.label, size = 40.dp)
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = app.label,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = CalendarTextPrimary,
                maxLines = 1,
                modifier = Modifier.weight(1f)
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFE3E5EC))
                    .clickable(role = Role.Button, onClick = onClose)
                    .testTag("picker_close_button")
            ) {
                SfSymbolImage(
                    resId = R.drawable.sf_xmark,
                    contentDescription = "Back to widgets",
                    tint = CalendarTextPrimary,
                    modifier = Modifier.size(17.dp)
                )
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { page ->
            val provider = app.providers[page]
            val providerLabel = remember(provider.provider) {
                runCatching { provider.loadLabel(context.packageManager) }.getOrDefault(app.label)
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 28.dp)
            ) {
                Text(
                    text = providerLabel,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = CalendarTextPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 34.dp, bottom = 18.dp)
                )
                ProviderPreview(provider = provider, app = app)
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = AppWidgetRepository.sizeLabel(provider),
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                    color = CalendarTextSecondary
                )
            }
        }

        if (app.providers.size > 1) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(bottom = 16.dp)
            ) {
                app.providers.indices.forEach { idx ->
                    Box(
                        modifier = Modifier
                            .size(if (idx == pagerState.currentPage) 8.dp else 7.dp)
                            .clip(CircleShape)
                            .background(if (idx == pagerState.currentPage) Color(0xFF8E8E93) else Color(0xFFD1D1D6))
                    )
                }
            }
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 16.dp)
                .height(56.dp)
                .clip(CircleShape)
                .background(Color(0xFF34C759))
                .clickable(role = Role.Button) { onAdd(app.providers[pagerState.currentPage]) }
                .testTag("picker_add_widget")
        ) {
            Text(
                text = "Add Widget",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = Color.White
            )
        }
    }
}

@Composable
private fun ProviderPreview(provider: AppWidgetProviderInfo, app: WidgetApp) {
    val context = LocalContext.current
    val previewBitmap = remember(provider.provider) {
        runCatching {
            val drawable = provider.loadPreviewImage(context, context.resources.displayMetrics.densityDpi)
            drawableToImageBitmap(drawable, 900)
        }.getOrNull()
    }
    if (previewBitmap != null) {
        Image(
            bitmap = previewBitmap,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .height(200.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
        )
    } else {
        val cols = AppWidgetRepository.columnsFor(AppWidgetRepository.effectiveWidthDp(provider))
        val rows = AppWidgetRepository.rowsFor(AppWidgetRepository.effectiveHeightDp(provider))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .width((cols * 62).dp)
                .height((rows * 58).dp.coerceAtMost(210.dp))
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFFF0F0F4))
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AppIconImage(packageName = app.packageName, label = app.label, size = 44.dp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = CalendarTextSecondary,
                    maxLines = 1
                )
            }
        }
    }
}
