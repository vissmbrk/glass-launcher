package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AppCatalogRepository
import com.example.model.LauncherUiState
import com.example.model.WallpaperConfig
import com.example.model.WallpaperSource
import androidx.compose.runtime.CompositionLocalProvider
import com.example.ui.glass.GlassTone
import com.example.ui.glass.LocalGlassBackdrop
import com.example.ui.glass.LiquidGlassSurface
import com.example.ui.glass.StyledAppIconGlyph
import com.example.ui.glass.WallpaperBackdrop
import com.example.ui.glass.WallpaperPresets
import com.example.ui.icons.SfSymbolImage
import com.example.ui.icons.SfSymbols
import com.example.ui.widgets.CalendarWidgetCard

private enum class EditorTab {
    NONE, LIBRARY, COLOR, GRADIENT
}

@Composable
fun WallpaperEditorScreen(
    uiState: LauncherUiState,
    appCatalogRepository: AppCatalogRepository,
    onPickPhoto: () -> Unit,
    onUpdateDraft: (WallpaperConfig) -> Unit,
    onApply: (WallpaperConfig) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var draft by remember(uiState.wallpaper) { mutableStateOf(uiState.wallpaper) }
    var activeTab by remember { mutableStateOf(EditorTab.NONE) }
    val tintColor = Color(uiState.tintColorArgb)

    // Editor glass sits over the draft wallpaper, not the home backdrop layer.
    CompositionLocalProvider(LocalGlassBackdrop provides null) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A0D16))
            .testTag("wallpaper_editor_screen")
    ) {
        // Live blurred background of the draft wallpaper
        WallpaperBackdrop(config = draft, extraBlur = 22.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Cancel & Apply Capsules (PDF Page 10)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidGlassSurface(
                    shape = CircleShape,
                    cornerRadiusHint = 24.dp,
                    tone = GlassTone.FROST_DARK,
                    modifier = Modifier
                        .height(48.dp)
                        .clickable(role = Role.Button, onClick = onCancel)
                        .testTag("wallpaper_cancel_button")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.cancel),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }
                }

                LiquidGlassSurface(
                    shape = CircleShape,
                    cornerRadiusHint = 24.dp,
                    tone = GlassTone.FROST_DARK,
                    modifier = Modifier
                        .height(48.dp)
                        .clickable(role = Role.Button) { onApply(draft) }
                        .testTag("wallpaper_apply_button")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 22.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.apply),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White
                        )
                    }
                }
            }

            // Center Scaled Live Phone Preview (PDF Page 10)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight(0.95f)
                        .aspectRatio(0.47f)
                        .shadow(22.dp, RoundedCornerShape(32.dp))
                        .clip(RoundedCornerShape(32.dp))
                        .border(1.5.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(32.dp))
                ) {
                    WallpaperBackdrop(config = draft)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "9:41",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = Color.White,
                                modifier = Modifier.align(Alignment.Start)
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(122.dp)
                            ) {
                                CalendarWidgetCard(
                                    calendar = uiState.calendar,
                                    iconStyleMode = uiState.iconStyleMode,
                                    tintColor = tintColor,
                                    isEditMode = true,
                                    onRequestPermission = {}
                                )
                            }

                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                uiState.suggestedApps.take(4).chunked(2).forEach { pair ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                        pair.forEach { app ->
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                StyledAppIconGlyph(
                                                    packageName = app.packageName,
                                                    activityName = app.activityName,
                                                    label = app.label,
                                                    appCatalogRepository = appCatalogRepository,
                                                    iconStyleMode = uiState.iconStyleMode,
                                                    tintColor = tintColor,
                                                    size = 36.dp
                                                )
                                                Text(
                                                    text = app.label,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                                    color = Color.White,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.24f))
                                    .padding(horizontal = 12.dp, vertical = 5.dp)
                            ) {
                                SfSymbolImage(
                                    resId = R.drawable.sf_magnifyingglass,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = stringResource(R.string.search_placeholder),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = Color.White
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color.White.copy(alpha = 0.24f))
                                    .border(0.75.dp, Color.White.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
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
                                            size = 36.dp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Inline Sub-Pickers (Library / Color / Gradient)
            AnimatedVisibility(visible = activeTab != EditorTab.NONE) {
                LiquidGlassSurface(
                    shape = CircleShape,
                    cornerRadiusHint = 28.dp,
                    tone = GlassTone.FROST_DARK,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        when (activeTab) {
                            EditorTab.LIBRARY -> {
                                WallpaperLibraryThumb(
                                    resId = R.drawable.img_wallpaper_default_1796914631320,
                                    label = "Dusk",
                                    selected = draft.source == WallpaperSource.LIBRARY_DEFAULT,
                                    onClick = {
                                        draft = draft.copy(source = WallpaperSource.LIBRARY_DEFAULT)
                                        onUpdateDraft(draft)
                                    }
                                )
                                WallpaperLibraryThumb(
                                    resId = R.drawable.img_wallpaper_aurora_1796914631029,
                                    label = "Aurora",
                                    selected = draft.source == WallpaperSource.LIBRARY_AURORA,
                                    onClick = {
                                        draft = draft.copy(source = WallpaperSource.LIBRARY_AURORA)
                                        onUpdateDraft(draft)
                                    }
                                )
                            }
                            EditorTab.COLOR -> {
                                WallpaperPresets.solidColors.forEach { argb ->
                                    val selected = draft.source == WallpaperSource.SOLID_COLOR && draft.solidColorArgb == argb
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Color(argb))
                                            .border(
                                                if (selected) 2.5.dp else 1.dp,
                                                if (selected) Color.White else Color.White.copy(alpha = 0.4f),
                                                CircleShape
                                            )
                                            .clickable {
                                                draft = draft.copy(
                                                    source = WallpaperSource.SOLID_COLOR,
                                                    solidColorArgb = argb
                                                )
                                                onUpdateDraft(draft)
                                            }
                                    )
                                }
                            }
                            EditorTab.GRADIENT -> {
                                WallpaperPresets.gradients.forEachIndexed { index, colors ->
                                    val selected = draft.source == WallpaperSource.GRADIENT && draft.gradientIndex == index
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(colors))
                                            .border(
                                                if (selected) 2.5.dp else 1.dp,
                                                if (selected) Color.White else Color.White.copy(alpha = 0.45f),
                                                CircleShape
                                            )
                                            .clickable {
                                                draft = draft.copy(
                                                    source = WallpaperSource.GRADIENT,
                                                    gradientIndex = index
                                                )
                                                onUpdateDraft(draft)
                                            }
                                    )
                                }
                            }
                            EditorTab.NONE -> Unit
                        }
                    }
                }
            }

            // Bottom Toolbar: Library | Color | Gradient | Photo || Blur (PDF Page 10)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                WallpaperToolOption(
                    label = stringResource(R.string.wallpaper_library),
                    isSelected = activeTab == EditorTab.LIBRARY || draft.source == WallpaperSource.LIBRARY_DEFAULT || draft.source == WallpaperSource.LIBRARY_AURORA,
                    onClick = {
                        activeTab = if (activeTab == EditorTab.LIBRARY) EditorTab.NONE else EditorTab.LIBRARY
                    },
                    testTag = "wp_tool_library"
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_wallpaper_aurora_1796914631029),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                WallpaperToolOption(
                    label = stringResource(R.string.wallpaper_color),
                    isSelected = activeTab == EditorTab.COLOR || draft.source == WallpaperSource.SOLID_COLOR,
                    onClick = {
                        activeTab = if (activeTab == EditorTab.COLOR) EditorTab.NONE else EditorTab.COLOR
                    },
                    testTag = "wp_tool_color"
                ) {
                    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0A0D14)))
                }

                WallpaperToolOption(
                    label = stringResource(R.string.wallpaper_gradient),
                    isSelected = activeTab == EditorTab.GRADIENT || draft.source == WallpaperSource.GRADIENT,
                    onClick = {
                        activeTab = if (activeTab == EditorTab.GRADIENT) EditorTab.NONE else EditorTab.GRADIENT
                    },
                    testTag = "wp_tool_gradient"
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.linearGradient(WallpaperPresets.gradients.first()))
                    )
                }

                WallpaperToolOption(
                    label = stringResource(R.string.wallpaper_photo),
                    isSelected = draft.source == WallpaperSource.CUSTOM_PHOTO,
                    onClick = {
                        activeTab = EditorTab.NONE
                        onPickPhoto()
                    },
                    testTag = "wp_tool_photo"
                ) {
                    if (draft.source == WallpaperSource.CUSTOM_PHOTO && !draft.customPhotoUri.isNullOrBlank()) {
                        coil.compose.AsyncImage(
                            model = draft.customPhotoUri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (draft.source == WallpaperSource.CUSTOM_PHOTO) {
                        Image(
                            painter = painterResource(id = R.drawable.img_wallpaper_default_1796914631320),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (draft.source == WallpaperSource.LIBRARY_DEFAULT) {
                        Image(
                            painter = painterResource(id = R.drawable.img_wallpaper_default_1796914631320),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF283044))
                        ) {
                            SfSymbolImage(
                                resId = R.drawable.sf_photo_fill,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(38.dp)
                        .background(Color.White.copy(alpha = 0.28f))
                )

                WallpaperToolOption(
                    label = stringResource(R.string.wallpaper_blur),
                    isSelected = draft.isBlurred,
                    onClick = {
                        draft = draft.copy(isBlurred = !draft.isBlurred)
                        onUpdateDraft(draft)
                    },
                    testTag = "wp_tool_blur"
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                if (draft.isBlurred) Color.White.copy(alpha = 0.34f)
                                else Color.White.copy(alpha = 0.14f)
                            )
                    ) {
                        Icon(
                            imageVector = SfSymbols.DropFill,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun WallpaperToolOption(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    circleContent: @Composable () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 4.dp)
            .testTag(testTag)
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .border(
                    width = if (isSelected) 2.5.dp else 1.dp,
                    color = if (isSelected) Color.White else Color.White.copy(alpha = 0.38f),
                    shape = CircleShape
                )
                .padding(if (isSelected) 2.5.dp else 0.dp)
                .clip(CircleShape)
        ) {
            circleContent()
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.5.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
            ),
            color = Color.White
        )
    }
}

@Composable
private fun WallpaperLibraryThumb(
    resId: Int,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) Color.White.copy(alpha = 0.24f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Image(
            painter = painterResource(id = resId),
            contentDescription = label,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .border(if (selected) 2.dp else 1.dp, Color.White, CircleShape)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White
        )
    }
}
