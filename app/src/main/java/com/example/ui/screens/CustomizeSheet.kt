package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppCatalogRepository
import com.example.model.IconCornerShape
import com.example.model.IconStyleMode
import com.example.model.LauncherUiState
import com.example.ui.glass.GlassTone
import com.example.ui.glass.LiquidGlassSurface
import com.example.ui.glass.StyledAppIconGlyph
import com.example.ui.icons.SfSymbolImage
import com.example.ui.icons.SfSymbols

private val tintSwatches = listOf(
    0xFF9D4EDD, // Violet
    0xFF0A84FF, // Apple Blue
    0xFF30D158, // Emerald
    0xFFFF453A, // Crimson
    0xFFFF9F0A, // Amber
    0xFF5AC8FA, // Sky Cyan
    0xFFFF375F  // Rose
)

@Composable
fun CustomizeIconsSheet(
    uiState: LauncherUiState,
    appCatalogRepository: AppCatalogRepository,
    onToggleDimWallpaper: () -> Unit,
    onToggleLargeIcons: () -> Unit,
    onSelectStyle: (IconStyleMode) -> Unit,
    onSelectCornerShape: (IconCornerShape) -> Unit,
    onSelectTintColor: (Long) -> Unit,
    onTintIntensityChange: (Float) -> Unit,
    onGlassBorderStrengthChange: (Float) -> Unit,
    onToggleIosSymbols: () -> Unit,
    onMatchWallpaperColor: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeTint = Color(uiState.tintColorArgb)

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .testTag("customize_sheet_backdrop"),
        contentAlignment = Alignment.BottomCenter
    ) {
        LiquidGlassSurface(
            shape = RoundedCornerShape(32.dp),
            cornerRadiusHint = 32.dp,
            tone = GlassTone.FROST_DARK,
            modifier = Modifier
                .padding(start = 18.dp, end = 18.dp, bottom = 20.dp)
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .testTag("customize_sheet")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            ) {
                var showMore by remember { mutableStateOf(false) }

                // Header: Brightness/Dim Toggle | "Customize" | Icon Size Toggle (PDF Page 9)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = onToggleDimWallpaper,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("customize_dim_toggle")
                    ) {
                        SfSymbolImage(
                            resId = R.drawable.sf_sun_max_fill,
                            contentDescription = "Toggle wallpaper brightness",
                            tint = Color.White,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    Text(
                        text = stringResource(R.string.customize_title),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 19.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = Color.White
                    )

                    IconButton(
                        onClick = onToggleLargeIcons,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("customize_size_toggle")
                    ) {
                        Icon(
                            imageVector = SfSymbols.IconSizeDualSquares,
                            contentDescription = "Toggle large icons",
                            tint = Color.White,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 5 Icon Style Modes with live processed icon previews (PDF Page 9)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconStyleMode.entries.forEach { mode ->
                        val isSelected = uiState.iconStyleMode == mode
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(role = Role.Tab) { onSelectStyle(mode) }
                                .padding(vertical = 4.dp)
                                .testTag("icon_style_${mode.name}")
                        ) {
                            CustomizeSampleGlyph(mode = mode, tintColor = activeTint, isSelected = isSelected)
                            Spacer(modifier = Modifier.height(7.dp))
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) Color.White.copy(alpha = 0.26f)
                                        else Color.Transparent
                                    )
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = mode.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.5.sp,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                    ),
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Extra tools live behind "More" so the sheet matches the PDF by default.
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(role = Role.Button) { showMore = !showMore }
                        .padding(vertical = 6.dp, horizontal = 2.dp)
                        .testTag("customize_more_toggle")
                ) {
                    Text(
                        text = "More",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    SfSymbolImage(
                        resId = if (showMore) R.drawable.sf_minus else R.drawable.sf_plus,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(16.dp)
                    )
                }

                AnimatedVisibility(visible = showMore) {
                    Column(modifier = Modifier.fillMaxWidth()) {

                // Border & Shape Tools (Squircle / Rounded / Circle + Glass Border Glow slider)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Border Shape",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconCornerShape.entries.forEach { shapeOption ->
                            val selected = uiState.iconCornerShape == shapeOption
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) Color.White.copy(alpha = 0.28f)
                                        else Color.White.copy(alpha = 0.10f)
                                    )
                                    .border(
                                        width = 0.8.dp,
                                        color = if (selected) Color.White else Color.White.copy(alpha = 0.2f),
                                        shape = CircleShape
                                    )
                                    .clickable { onSelectCornerShape(shapeOption) }
                                    .padding(horizontal = 11.dp, vertical = 5.dp)
                                    .testTag("icon_shape_${shapeOption.name}")
                            ) {
                                Text(
                                    text = shapeOption.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                    ),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Glass Rim",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.78f),
                        modifier = Modifier.width(82.dp)
                    )
                    Slider(
                        value = uiState.glassBorderStrength,
                        onValueChange = onGlassBorderStrengthChange,
                        valueRange = 0.15f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = Color.White.copy(alpha = 0.85f),
                            inactiveTrackColor = Color.White.copy(alpha = 0.22f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(32.dp)
                            .testTag("glass_rim_slider")
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "iOS Symbols",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (uiState.useIosSymbols) Color(0xFF0A84FF).copy(alpha = 0.78f)
                                else Color.White.copy(alpha = 0.12f)
                            )
                            .border(
                                width = 0.8.dp,
                                color = if (uiState.useIosSymbols) Color.White else Color.White.copy(alpha = 0.22f),
                                shape = CircleShape
                            )
                            .clickable(onClick = onToggleIosSymbols)
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                            .testTag("toggle_ios_symbols")
                    ) {
                        SfSymbolImage(
                            resId = R.drawable.sf_sparkles,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (uiState.useIosSymbols) "SF Symbols On" else "Device Icons",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = Color.White
                        )
                    }
                }

                    }
                }

                // Tinted Studio: Swatches + Match Wallpaper + Intensity slider
                AnimatedVisibility(visible = uiState.iconStyleMode == IconStyleMode.TINTED) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                tintSwatches.forEach { argb ->
                                    val selected = uiState.tintColorArgb == argb
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(Color(argb))
                                            .then(
                                                if (selected) Modifier.border(2.2.dp, Color.White, CircleShape)
                                                else Modifier.border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                                            )
                                            .clickable { onSelectTintColor(argb) }
                                            .testTag("tint_swatch_$argb")
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.18f))
                                    .border(0.8.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                                    .clickable(onClick = onMatchWallpaperColor)
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                    .testTag("match_wallpaper_tint")
                            ) {
                                SfSymbolImage(
                                    resId = R.drawable.sf_sparkles,
                                    contentDescription = "Match wallpaper color",
                                    tint = activeTint,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Auto",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Tint Depth",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.78f),
                                modifier = Modifier.width(82.dp)
                            )
                            Slider(
                                value = uiState.tintIntensity,
                                onValueChange = onTintIntensityChange,
                                valueRange = 0.35f..1f,
                                colors = SliderDefaults.colors(
                                    thumbColor = activeTint,
                                    activeTrackColor = activeTint,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.22f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(32.dp)
                                    .testTag("tint_intensity_slider")
                            )
                        }
                    }
                }
            }
        }
    }
}


@Composable
private fun CustomizeSampleGlyph(mode: IconStyleMode, tintColor: Color, isSelected: Boolean) {
    // PDF Page 9 samples are all the Weather icon rendered in each style.
    val shape = RoundedCornerShape(16.dp)
    val bg: Brush = when (mode) {
        IconStyleMode.DEFAULT -> Brush.verticalGradient(listOf(Color(0xFF3E8FE0), Color(0xFF1F6FD0)))
        IconStyleMode.DARK -> Brush.verticalGradient(listOf(Color(0xFF232631), Color(0xFF10131B)))
        IconStyleMode.CLEAR -> Brush.linearGradient(
            listOf(Color.White.copy(alpha = 0.34f), Color.White.copy(alpha = 0.14f))
        )
        IconStyleMode.BUBBLE -> Brush.radialGradient(
            colors = listOf(Color(0xFF9ED8FF), Color(0xFF3E8FE0)),
            radius = 220f
        )
        IconStyleMode.TINTED -> Brush.verticalGradient(
            listOf(tintColor.copy(alpha = 0.95f), tintColor.copy(alpha = 0.7f))
        )
    }
    val sunTint = if (mode == IconStyleMode.CLEAR || mode == IconStyleMode.TINTED) {
        Color.White
    } else {
        Color(0xFFFFD60A)
    }
    val cloudTint = Color.White

    Box(
        modifier = Modifier
            .size(62.dp)
            .clip(shape)
            .background(bg)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) Color.White else Color.White.copy(alpha = 0.45f),
                shape = shape
            )
            .testTag("customize_sample_${mode.name}")
    ) {
        Icon(
            imageVector = SfSymbols.SunMaxFill,
            contentDescription = mode.label,
            tint = sunTint,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 9.dp, end = 9.dp)
                .size(24.dp)
        )
        Icon(
            imageVector = SfSymbols.CloudFill,
            contentDescription = null,
            tint = cloudTint,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 7.dp, bottom = 7.dp)
                .size(36.dp)
        )
    }
}
