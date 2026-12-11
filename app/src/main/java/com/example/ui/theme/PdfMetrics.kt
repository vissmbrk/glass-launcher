package com.example.ui.theme

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 1 "PDF unit" = 1/705 of the screen width.
 *
 * The design PDF (ios-launcher-design.pdf) was measured on 705-unit-wide renders of the
 * 1080 x 2400 screenshots. Every launcher dimension (icon size, grid cell, widget inset,
 * dock height ...) is expressed in these units so the layout keeps the exact proportions
 * of the design on every screen width.
 *
 * HomePagerWorkspace provides the real value, computed from the available width.
 */
val LocalPdfUnit = compositionLocalOf<Dp> { 411.dp / 705f }

/** Measured values from PDF page 11 (home screen), in PDF units. */
object PdfGrid {
    const val MARGIN_X = 20f          // left/right margin of the 4-column grid
    const val CELL_W = 166.25f        // 4 columns = 665 units
    const val CELL_H = 180f           // one grid row
    const val ICON = 108f             // app icon edge
    const val ICON_TOP_INSET = 11f    // icon top inside a cell
    const val WIDGET_INSET_X = 16f    // widget inset from its cell span (left & right)
    const val WIDGET_INSET_Y = 21f    // widget inset from its cell span (top & bottom)
    const val WIDGET_RADIUS = 54f     // widget corner radius
    const val GRID_TOP = 129f         // distance from the very top of the screen to row 0
    const val DOCK_HEIGHT = 178f
    const val DOCK_RADIUS = 58f
    const val PILL_W = 146f           // "Search" pill / page-dots pill
    const val PILL_H = 46f
    const val PILL_DOCK_GAP = 21f
    const val EDIT_BAR_TOP = 24f
    const val EDIT_BAR_H = 65f
    const val EDIT_BAR_W = 156f
    const val EDIT_BAR_MARGIN_X = 47f
}

/** PDF unit for screens that are not inside the home workspace (sheets, overlays). */
@androidx.compose.runtime.Composable
fun rememberPdfUnit(): Dp =
    androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp.dp / 705f

/** Widget corner radius measured from the PDF (54 units), scaled to the screen. */
@androidx.compose.runtime.Composable
fun rememberPdfWidgetShape(): androidx.compose.foundation.shape.RoundedCornerShape =
    androidx.compose.foundation.shape.RoundedCornerShape(rememberPdfUnit() * PdfGrid.WIDGET_RADIUS)
