package com.example.ui.widgets

import com.example.ui.theme.rememberPdfWidgetShape
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.os.Bundle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.HomeSlotItem

/**
 * Hosts a real third-party AppWidget (bound via AppWidgetHost in the ViewModel).
 * The host view is sized by the grid cell through the standard size options.
 */
@Composable
fun AppWidgetHostCell(
    item: HomeSlotItem.AppWidgetItem,
    host: AppWidgetHost,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val info = remember(item.appWidgetId) {
        runCatching { AppWidgetManager.getInstance(context).getAppWidgetInfo(item.appWidgetId) }.getOrNull()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(rememberPdfWidgetShape())
            .background(Color.White.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        if (info == null) {
            Text(
                text = "${item.label}\nWidget unavailable",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            val lastWidth = remember(item.appWidgetId) { mutableIntStateOf(0) }
            val lastHeight = remember(item.appWidgetId) { mutableIntStateOf(0) }
            AndroidView(
                factory = { ctx ->
                    host.createView(ctx, item.appWidgetId, info).apply {
                        setPadding(0, 0, 0, 0)
                    }
                },
                update = { view ->
                    val wDp = with(density) { view.width.toDp().value.toInt() }
                    val hDp = with(density) { view.height.toDp().value.toInt() }
                    if (wDp > 0 && hDp > 0 && (wDp != lastWidth.intValue || hDp != lastHeight.intValue)) {
                        lastWidth.intValue = wDp
                        lastHeight.intValue = hDp
                        val options = Bundle().apply {
                            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, wDp)
                            putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, hDp)
                            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, wDp)
                            putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, hDp)
                        }
                        runCatching { AppWidgetManager.getInstance(context).updateAppWidgetOptions(item.appWidgetId, options) }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
