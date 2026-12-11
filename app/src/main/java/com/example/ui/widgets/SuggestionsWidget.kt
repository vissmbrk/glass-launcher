package com.example.ui.widgets

import com.example.ui.theme.rememberPdfWidgetShape
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.AppCatalogRepository
import com.example.model.IconStyleMode
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import com.example.model.InstalledApp
import com.example.model.ItemBoundsDp
import com.example.ui.glass.GlassTone
import com.example.ui.glass.LiquidGlassSurface
import com.example.ui.glass.StyledAppIconGlyph
import com.example.ui.icons.SfSymbols

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SuggestionsWidgetCard(
    suggestedApps: List<InstalledApp>,
    appCatalogRepository: AppCatalogRepository,
    iconStyleMode: IconStyleMode,
    tintColor: Color,
    isEditMode: Boolean,
    onAppClick: (InstalledApp) -> Unit,
    onOpenAppLibrary: () -> Unit,
    onAppLongPress: (InstalledApp, ItemBoundsDp?) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val iconBounds = remember { mutableMapOf<String, ItemBoundsDp>() }
    fun captureBounds(key: String, coords: androidx.compose.ui.layout.LayoutCoordinates) {
        val pos = coords.positionInWindow()
        iconBounds[key] = ItemBoundsDp(
            left = with(density) { pos.x.toDp().value },
            top = with(density) { pos.y.toDp().value },
            width = with(density) { coords.size.width.toDp().value },
            height = with(density) { coords.size.height.toDp().value }
        )
    }
    val topRow = suggestedApps.take(4)
    val bottomRow = suggestedApps.drop(4).take(3)

    val glassTone = when (iconStyleMode) {
        IconStyleMode.DARK -> GlassTone.FROST_DARK
        IconStyleMode.CLEAR -> GlassTone.CLEAR_BRIGHT
        else -> GlassTone.CLEAR_DARK
    }

    LiquidGlassSurface(
        modifier = modifier.fillMaxSize(),
        shape = rememberPdfWidgetShape(),
        cornerRadiusHint = 30.dp,
        tone = glassTone,
        tintColor = if (iconStyleMode == IconStyleMode.TINTED) tintColor else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (col in 0 until 4) {
                    val app = topRow.getOrNull(col)
                    if (app != null) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .onGloballyPositioned { coords -> captureBounds(app.key, coords) }
                                .combinedClickable(
                                    enabled = !isEditMode,
                                    onClick = { onAppClick(app) },
                                    onLongClick = { onAppLongPress(app, iconBounds[app.key]) }
                                )
                                .testTag("suggested_app_${app.packageName}")
                        ) {
                            StyledAppIconGlyph(
                                packageName = app.packageName,
                                activityName = app.activityName,
                                label = app.label,
                                appCatalogRepository = appCatalogRepository,
                                iconStyleMode = iconStyleMode,
                                tintColor = tintColor,
                                size = 56.dp
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.size(56.dp))
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (col in 0 until 3) {
                    val app = bottomRow.getOrNull(col)
                    if (app != null) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .onGloballyPositioned { coords -> captureBounds(app.key, coords) }
                                .combinedClickable(
                                    enabled = !isEditMode,
                                    onClick = { onAppClick(app) },
                                    onLongClick = { onAppLongPress(app, iconBounds[app.key]) }
                                )
                                .testTag("suggested_app_${app.packageName}")
                        ) {
                            StyledAppIconGlyph(
                                packageName = app.packageName,
                                activityName = app.activityName,
                                label = app.label,
                                appCatalogRepository = appCatalogRepository,
                                iconStyleMode = iconStyleMode,
                                tintColor = tintColor,
                                size = 56.dp
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.size(56.dp))
                    }
                }

                // 8th slot stays empty in the PDF (Pages 1/5/11 show only 7 apps);
                // tapping the empty slot still opens the App Library.
                Spacer(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .clickable(
                            enabled = !isEditMode,
                            role = Role.Button,
                            onClick = onOpenAppLibrary
                        )
                        .semantics { contentDescription = "Open App Library" }
                        .testTag("suggestions_open_library")
                )
            }
        }
    }
}
