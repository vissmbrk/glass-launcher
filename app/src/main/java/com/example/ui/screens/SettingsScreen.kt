package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.IconCornerShape
import com.example.model.IconStyleMode
import com.example.model.LauncherUiState
import com.example.ui.icons.SfSymbolImage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val SettingsBackground = Color(0xFFF2F2F7)
private val SettingsRowDivider = Color.Black.copy(alpha = 0.08f)
private val SettingsSecondaryText = Color(0xFF8E8E93)

const val SETTINGS_PAGE_MAIN = 0
const val SETTINGS_PAGE_APPEARANCE = 1
const val SETTINGS_PAGE_WALLPAPER = 2
const val SETTINGS_PAGE_ICON = 3

@Composable
fun SettingsScreen(
    uiState: LauncherUiState,
    onClose: () -> Unit,
    onPageChange: (Int) -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onOpenWallpaperEditor: () -> Unit,
    onOpenCustomize: () -> Unit,
    onSelectAppearanceDark: (Boolean) -> Unit,
    onToggleAutoAppearance: (Boolean) -> Unit,
    onToggleBoldText: (Boolean) -> Unit,
    onTextSizeTap: () -> Unit,
    onDisplayZoomTap: () -> Unit,
    appCatalogRepository: com.example.data.AppCatalogRepository,
    onSelectIconPackIos: (Boolean) -> Unit,
    onIconSizeScaleChange: (Float) -> Unit,
    onSelectIconStyle: (IconStyleMode) -> Unit,
    onCycleMaxRows: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = uiState.settingsPage != SETTINGS_PAGE_MAIN) {
        onPageChange(
            if (uiState.settingsPage == SETTINGS_PAGE_ICON) SETTINGS_PAGE_APPEARANCE
            else SETTINGS_PAGE_MAIN
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SettingsBackground)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .testTag("settings_screen")
    ) {
        when (uiState.settingsPage) {
            SETTINGS_PAGE_APPEARANCE -> AppearanceSettingsPage(
                uiState = uiState,
                onBack = { onPageChange(SETTINGS_PAGE_MAIN) },
                onSelectDark = onSelectAppearanceDark,
                onToggleAuto = onToggleAutoAppearance,
                onToggleBold = onToggleBoldText,
                onTextSizeTap = onTextSizeTap,
                onDisplayZoomTap = onDisplayZoomTap,
                onOpenCustomize = onOpenCustomize,
                onOpenIcon = { onPageChange(SETTINGS_PAGE_ICON) },
                onCycleMaxRows = onCycleMaxRows
            )
            SETTINGS_PAGE_ICON -> IconSettingsPage(
                uiState = uiState,
                appCatalogRepository = appCatalogRepository,
                onBack = { onPageChange(SETTINGS_PAGE_APPEARANCE) },
                onSelectIconPackIos = onSelectIconPackIos,
                onIconSizeScaleChange = onIconSizeScaleChange,
                onSelectIconStyle = onSelectIconStyle
            )
            SETTINGS_PAGE_WALLPAPER -> WallpaperSettingsPage(
                onBack = { onPageChange(SETTINGS_PAGE_MAIN) },
                onOpenEditor = onOpenWallpaperEditor
            )
            else -> SettingsMainPage(
                uiState = uiState,
                onClose = onClose,
                onPageChange = onPageChange,
                onSetDefaultLauncher = onSetDefaultLauncher
            )
        }
    }
}

// ------------------------------------------------------------------ Header helpers

@Composable
private fun SettingsHeader(
    title: String,
    onBack: (() -> Unit)? = null,
    onClose: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .height(40.dp)
    ) {
        if (onBack != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(0.8.dp, Color.Black.copy(alpha = 0.08f), CircleShape)
                    .clickable(role = Role.Button, onClick = onBack)
                    .testTag("settings_back_button")
            ) {
                SfSymbolImage(
                    resId = R.drawable.sf_chevron_right,
                    contentDescription = "Back",
                    tint = Color.Black,
                    modifier = Modifier
                        .size(16.dp)
                        .graphicsLayer { rotationZ = 180f }
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = Color.Black,
            modifier = Modifier.align(Alignment.Center)
        )
        if (onClose != null) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(0.8.dp, Color.Black.copy(alpha = 0.08f), CircleShape)
                    .clickable(role = Role.Button, onClick = onClose)
                    .testTag("settings_close_button")
            ) {
                SfSymbolImage(
                    resId = R.drawable.sf_xmark,
                    contentDescription = "Close Settings",
                    tint = Color.Black,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
private fun SettingsChevron(modifier: Modifier = Modifier) {
    SfSymbolImage(
        resId = R.drawable.sf_chevron_right,
        contentDescription = null,
        tint = SettingsSecondaryText,
        modifier = modifier.size(14.dp)
    )
}

@Composable
private fun SettingsCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
    ) {
        content()
    }
}


@Composable
private fun SettingsRow(
    label: String,
    value: String? = null,
    showChevron: Boolean = true,
    testTag: String? = null,
    onClick: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
            color = Color.Black,
            modifier = Modifier.weight(1f)
        )
        if (trailing != null) {
            trailing()
        } else if (value != null) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                color = SettingsSecondaryText
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        if (showChevron) SettingsChevron()
    }
}

@Composable
private fun IosSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit, testTag: String) {
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        colors = SwitchDefaults.colors(
            checkedTrackColor = Color(0xFF34C759),
            checkedThumbColor = Color.White,
            checkedBorderColor = Color.Transparent,
            uncheckedTrackColor = Color(0xFFE9E9EA),
            uncheckedThumbColor = Color.White,
            uncheckedBorderColor = Color.Transparent
        ),
        modifier = Modifier.testTag(testTag)
    )
}

// ------------------------------------------------------------------ Main page

private data class SettingsListEntry(val id: String, val title: String)

@Composable
private fun SettingsMainPage(
    uiState: LauncherUiState,
    onClose: () -> Unit,
    onPageChange: (Int) -> Unit,
    onSetDefaultLauncher: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val q = query.trim().lowercase()
    val entries = listOf(
        SettingsListEntry("default_launcher", "Set as default launcher"),
        SettingsListEntry("appearance", "Appearance"),
        SettingsListEntry("wallpaper", "Wallpaper")
    ).filter { q.isEmpty() || it.title.lowercase().contains(q) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        SettingsHeader(title = "Settings", onClose = onClose)

        // Search field (filters the rows below)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFE3E3E8))
                .padding(horizontal = 12.dp)
                .testTag("settings_search_bar")
        ) {
            SfSymbolImage(
                resId = R.drawable.sf_magnifyingglass,
                contentDescription = null,
                tint = SettingsSecondaryText,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) {
                    Text(
                        text = "Search",
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                        color = SettingsSecondaryText
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 16.sp,
                        color = Color.Black
                    ),
                    cursorBrush = SolidColor(Color(0xFF0A84FF)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_search_input")
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (entries.any { it.id == "default_launcher" }) {
            SettingsCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clickable(role = Role.Button, onClick = onSetDefaultLauncher)
                        .padding(horizontal = 16.dp)
                        .testTag("settings_default_launcher_row")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(30.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF0A84FF))
                    ) {
                        SfSymbolImage(
                            resId = R.drawable.sf_house_fill,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Set as default launcher",
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                        color = Color.Black,
                        modifier = Modifier.weight(1f)
                    )
                    if (uiState.isDefaultHomeLauncher) {
                        Text(
                            text = "Default",
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                            color = SettingsSecondaryText
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    SettingsChevron()
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        val navEntries = entries.filter { it.id == "appearance" || it.id == "wallpaper" }
        if (navEntries.isNotEmpty()) {
            SettingsCard(modifier = Modifier.padding(horizontal = 16.dp)) {
                navEntries.forEachIndexed { index, entry ->
                    if (index > 0) {
                        HorizontalDivider(
                            color = SettingsRowDivider,
                            modifier = Modifier.padding(start = 16.dp)
                        )
                    }
                    SettingsRow(
                        label = entry.title,
                        testTag = "settings_${entry.id}_row",
                        onClick = {
                            onPageChange(if (entry.id == "appearance") SETTINGS_PAGE_APPEARANCE else SETTINGS_PAGE_WALLPAPER)
                        }
                    )
                }
            }
        }

        if (entries.isEmpty()) {
            Text(
                text = "No Results",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                color = SettingsSecondaryText,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 28.dp),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}

// ------------------------------------------------------------------ Appearance page

@Composable
private fun AppearanceSettingsPage(
    uiState: LauncherUiState,
    onBack: () -> Unit,
    onSelectDark: (Boolean) -> Unit,
    onToggleAuto: (Boolean) -> Unit,
    onToggleBold: (Boolean) -> Unit,
    onTextSizeTap: () -> Unit,
    onDisplayZoomTap: () -> Unit,
    onOpenCustomize: () -> Unit,
    onOpenIcon: () -> Unit,
    onCycleMaxRows: () -> Unit
) {
    val isDarkSelected = uiState.iconStyleMode == IconStyleMode.DARK
    val liquidGlassValue = when {
        uiState.glassBorderStrength >= 0.85f -> "Strong"
        uiState.glassBorderStrength <= 0.50f -> "Subtle"
        else -> "Default"
    }
    val textSizeValue = if (uiState.isLargeIcons) "Large" else "Default"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        SettingsHeader(title = "Appearance", onBack = onBack)

        Text(
            text = "Appearance",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            ),
            color = SettingsSecondaryText,
            modifier = Modifier.padding(start = 18.dp, top = 8.dp, bottom = 8.dp)
        )

        SettingsCard(modifier = Modifier.padding(horizontal = 16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AppearanceOption(
                        label = "Light",
                        dark = false,
                        selected = !isDarkSelected,
                        onClick = { onSelectDark(false) },
                        modifier = Modifier.weight(1f)
                    )
                    AppearanceOption(
                        label = "Dark",
                        dark = true,
                        selected = isDarkSelected,
                        onClick = { onSelectDark(true) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            HorizontalDivider(color = SettingsRowDivider, modifier = Modifier.padding(start = 16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "Automatic",
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                    color = Color.Black,
                    modifier = Modifier.weight(1f)
                )
                IosSwitch(
                    checked = uiState.appearanceAuto,
                    onCheckedChange = onToggleAuto,
                    testTag = "settings_auto_appearance_switch"
                )
            }
        }

        Text(
            text = "Auto switches between light and dark based on sunrise or sunset.",
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 13.sp,
                lineHeight = 17.sp
            ),
            color = SettingsSecondaryText,
            modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 8.dp)
        )

        Spacer(modifier = Modifier.height(18.dp))

        SettingsCard(modifier = Modifier.padding(horizontal = 16.dp)) {
            SettingsRow(
                label = "Liquid Glass",
                value = liquidGlassValue,
                testTag = "settings_liquid_glass_row",
                onClick = onOpenCustomize
            )
        }
        Text(
            text = "Liquid Glass dynamically adapts to the content beneath.",
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 13.sp,
                lineHeight = 17.sp
            ),
            color = SettingsSecondaryText,
            modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 8.dp)
        )

        Spacer(modifier = Modifier.height(18.dp))

        SettingsCard(modifier = Modifier.padding(horizontal = 16.dp)) {
            SettingsRow(
                label = "Text Size",
                value = textSizeValue,
                testTag = "settings_text_size_row",
                onClick = onTextSizeTap
            )
            HorizontalDivider(color = SettingsRowDivider, modifier = Modifier.padding(start = 16.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "Bold Text",
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                    color = Color.Black,
                    modifier = Modifier.weight(1f)
                )
                IosSwitch(
                    checked = uiState.boldText,
                    onCheckedChange = onToggleBold,
                    testTag = "settings_bold_text_switch"
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        SettingsCard(modifier = Modifier.padding(horizontal = 16.dp)) {
            SettingsRow(
                label = "Display Zoom",
                value = uiState.iconCornerShape.label,
                testTag = "settings_display_zoom_row",
                onClick = onDisplayZoomTap
            )
            HorizontalDivider(color = SettingsRowDivider, modifier = Modifier.padding(start = 16.dp))
            SettingsRow(
                label = "Icon",
                value = if (uiState.iconPackIos) "iOS style" else "System",
                testTag = "settings_icon_row",
                onClick = onOpenIcon
            )
            HorizontalDivider(color = SettingsRowDivider, modifier = Modifier.padding(start = 16.dp))
            SettingsRow(
                label = "Max Rows",
                value = "${uiState.maxGridRows} × 4",
                testTag = "settings_max_rows_row",
                onClick = onCycleMaxRows
            )
        }

        Spacer(modifier = Modifier.height(28.dp))
    }
}

@Composable
private fun AppearanceOption(
    label: String,
    dark: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .clickable(role = Role.Button, onClick = onClick)
            .testTag(if (dark) "appearance_dark_option" else "appearance_light_option")
    ) {
        MiniPhonePreview(
            dark = dark,
            modifier = Modifier
                .width(78.dp)
                .height(150.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
            color = Color.Black,
            modifier = Modifier.padding(top = 10.dp)
        )
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .padding(top = 8.dp)
                .size(24.dp)
                .clip(CircleShape)
                .then(
                    if (selected) Modifier.background(Color(0xFF0A84FF))
                    else Modifier.border(1.5.dp, Color(0xFFC7C7CC), CircleShape)
                )
        ) {
            if (selected) {
                SfSymbolImage(
                    resId = R.drawable.sf_checkmark,
                    contentDescription = "Selected",
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

@Composable
private fun MiniPhonePreview(dark: Boolean, modifier: Modifier = Modifier) {
    val brush = if (dark) {
        Brush.linearGradient(
            colors = listOf(Color(0xFF0B2B52), Color(0xFF14506E), Color(0xFF0E7A6E)),
            start = Offset.Zero,
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        )
    } else {
        Brush.linearGradient(
            colors = listOf(Color(0xFFDFF3FF), Color(0xFF8FE3D0), Color(0xFF3E8FE0)),
            start = Offset.Zero,
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        )
    }
    val timeFormat = remember { SimpleDateFormat("h:mm", Locale.getDefault()) }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(brush)
            .border(0.8.dp, Color.Black.copy(alpha = 0.10f), RoundedCornerShape(18.dp))
    ) {
        Text(
            text = timeFormat.format(Date()),
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            ),
            color = Color.White,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 12.dp)
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 42.dp, start = 10.dp, end = 10.dp)
                .fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(Color.White.copy(alpha = if (dark) 0.28f else 0.45f))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(22.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(Color.White.copy(alpha = if (dark) 0.20f else 0.35f))
            )
        }
    }
}

// ------------------------------------------------------------------ Wallpaper page

@Composable
private fun WallpaperSettingsPage(onBack: () -> Unit, onOpenEditor: () -> Unit) {
    val timeFormat = remember { SimpleDateFormat("h:mm", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        SettingsHeader(title = "Wallpaper", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                .padding(18.dp)
        ) {
            Text(
                text = "CURRENT",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.sp
                ),
                color = SettingsSecondaryText,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                // Lock-screen style preview (wallpaper + clock)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(190.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .testTag("wallpaper_preview_lock")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_wallpaper_aurora_1796914631029),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Text(
                        text = timeFormat.format(Date()),
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Light
                        ),
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 24.dp)
                    )
                    CustomizePill(
                        onClick = onOpenEditor,
                        testTag = "wallpaper_customize_lock",
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 14.dp)
                    )
                }

                // Home-screen style preview (wallpaper + widget/icon placeholders)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(190.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .testTag("wallpaper_preview_home")
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_wallpaper_aurora_1796914631029),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.38f))
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            repeat(2) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White.copy(alpha = 0.28f))
                                )
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            repeat(2) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    repeat(4) {
                                        Box(
                                            modifier = Modifier
                                                .size(20.dp)
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color.White.copy(alpha = 0.32f))
                                        )
                                    }
                                }
                            }
                        }
                    }
                    CustomizePill(
                        onClick = onOpenEditor,
                        testTag = "wallpaper_customize_home",
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 14.dp)
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1C1C1E))
                )
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD1D1D6))
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 16.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0A84FF))
                    .clickable(role = Role.Button, onClick = onOpenEditor)
                    .padding(horizontal = 18.dp, vertical = 10.dp)
                    .testTag("wallpaper_add_new_button")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SfSymbolImage(
                        resId = R.drawable.sf_plus,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Add New Wallpaper",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = Color.White
                    )
                }
            }
        }

        // Info card (adapted from the reference: no lock screen on a launcher)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFFECECF1))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Change your Wallpaper from the Home Screen",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 19.sp
                    ),
                    color = Color(0xFF1C1C1E)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Long-press the Home Screen, then tap Wallpaper to edit, or switch between different wallpapers and widgets.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    ),
                    color = Color(0xFF6E6E73)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Box(
                modifier = Modifier
                    .size(width = 52.dp, height = 92.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .testTag("wallpaper_info_thumb")
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_wallpaper_aurora_1796914631029),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Text(
                    text = timeFormat.format(Date()),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp)
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(11.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.9f))
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun CustomizePill(onClick: () -> Unit, testTag: String, modifier: Modifier = Modifier) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.38f))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 7.dp)
            .testTag(testTag)
    ) {
        Text(
            text = "Customize",
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium
            ),
            color = Color.White
        )
    }
}

// ------------------------------------------------------------------ Icon page

@Composable
private fun IconSettingsPage(
    uiState: LauncherUiState,
    appCatalogRepository: com.example.data.AppCatalogRepository,
    onBack: () -> Unit,
    onSelectIconPackIos: (Boolean) -> Unit,
    onIconSizeScaleChange: (Float) -> Unit,
    onSelectIconStyle: (IconStyleMode) -> Unit
) {
    val tintColor = Color(uiState.tintColorArgb)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        SettingsHeader(title = "Icon", onBack = onBack)

        // Preview: live tiles of suggested apps in the current pack/size/theme.
        Text(
            text = "Preview",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            ),
            color = SettingsSecondaryText,
            modifier = Modifier.padding(start = 18.dp, top = 8.dp, bottom = 8.dp)
        )
        SettingsCard(modifier = Modifier.padding(horizontal = 16.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                uiState.suggestedApps.take(8).chunked(4).forEach { rowApps ->
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        rowApps.forEach { app ->
                            com.example.ui.glass.LauncherAppIconTile(
                                app = app,
                                appCatalogRepository = appCatalogRepository,
                                iconStyleMode = uiState.iconStyleMode,
                                tintColor = tintColor,
                                isLargeIcons = uiState.isLargeIcons,
                                iconSize = 50.dp,
                                tileWidth = 72.dp,
                                onClick = {}
                            )
                        }
                        repeat(4 - rowApps.size) {
                            Spacer(modifier = Modifier.width(72.dp))
                        }
                    }
                }
                if (uiState.suggestedApps.isEmpty()) {
                    Text(
                        text = "No apps to preview",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SettingsSecondaryText,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Icon",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            ),
            color = SettingsSecondaryText,
            modifier = Modifier.padding(start = 18.dp, bottom = 8.dp)
        )
        SettingsCard(modifier = Modifier.padding(horizontal = 16.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                IconPackOption(
                    label = "System",
                    selected = !uiState.iconPackIos,
                    onClick = { onSelectIconPackIos(false) },
                    modifier = Modifier.weight(1f)
                )
                IconPackOption(
                    label = "Default (iOS style)",
                    selected = uiState.iconPackIos,
                    onClick = { onSelectIconPackIos(true) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Text(
            text = "iOS style redraws matched system & popular apps with the bundled iOS icons.",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 17.sp),
            color = SettingsSecondaryText,
            modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 8.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Size",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            ),
            color = SettingsSecondaryText,
            modifier = Modifier.padding(start = 18.dp, bottom = 8.dp)
        )
        SettingsCard(modifier = Modifier.padding(horizontal = 16.dp)) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Icon besar",
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = "${(uiState.iconSizeScale * 100).toInt()}%",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                        color = SettingsSecondaryText
                    )
                }
                androidx.compose.material3.Slider(
                    value = uiState.iconSizeScale,
                    onValueChange = onIconSizeScaleChange,
                    valueRange = 0.8f..1.3f,
                    colors = androidx.compose.material3.SliderDefaults.colors(
                        thumbColor = Color.White,
                        activeTrackColor = Color(0xFF0A84FF),
                        inactiveTrackColor = Color(0xFFE3E3E8)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_icon_size_slider")
                )
                Text(
                    text = "Icon kecil",
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                    color = Color.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Theme",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            ),
            color = SettingsSecondaryText,
            modifier = Modifier.padding(start = 18.dp, bottom = 8.dp)
        )
        SettingsCard(modifier = Modifier.padding(horizontal = 16.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                IconStyleMode.entries.forEach { mode ->
                    val selected = uiState.iconStyleMode == mode
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(if (selected) Color(0xFF0A84FF) else Color(0xFFECECF1))
                            .clickable(role = Role.Button) { onSelectIconStyle(mode) }
                            .padding(vertical = 9.dp)
                            .testTag("settings_icon_theme_${mode.name.lowercase()}")
                    ) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium
                            ),
                            color = if (selected) Color.White else Color.Black,
                            maxLines = 1
                        )
                    }
                }
            }
        }
        Text(
            text = "Clear and Tinted render icons as glass glyphs; the iOS pack applies to Default, Dark and Bubble.",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 17.sp),
            color = SettingsSecondaryText,
            modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 8.dp)
        )

        Spacer(modifier = Modifier.height(28.dp))
    }
}

@Composable
private fun IconPackOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .then(
                if (selected) Modifier.background(Color(0xFF0A84FF))
                else Modifier.background(Color(0xFFECECF1))
            )
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 13.dp)
            .testTag(if (selected) "icon_pack_selected" else "icon_pack_${label.lowercase()}")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (selected) {
                SfSymbolImage(
                    resId = R.drawable.sf_checkmark,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = if (selected) Color.White else Color.Black,
                maxLines = 1
            )
        }
    }
}
