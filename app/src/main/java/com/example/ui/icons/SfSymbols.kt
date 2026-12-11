package com.example.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Crisp 24x24 vector glyphs matching Apple SF Symbols geometry and stroke weights
 * for native iOS 26 Liquid Glass parity across all launcher surfaces.
 */
object SfSymbols {

    val MagnifyingGlass: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_magnifyingglass",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(10.5f, 4.3f)
                arcTo(6.2f, 6.2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 10.5f, 16.7f)
                arcTo(6.2f, 6.2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 10.5f, 4.3f)
                close()
                moveTo(15.0f, 15.0f)
                lineTo(20.0f, 20.0f)
            }
        }.build()
    }

    val MicFill: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_mic_fill",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(12f, 2.5f)
                arcTo(3.1f, 3.1f, 0f, false, false, 8.9f, 5.6f)
                verticalLineTo(11.4f)
                arcTo(3.1f, 3.1f, 0f, false, false, 15.1f, 11.4f)
                verticalLineTo(5.6f)
                arcTo(3.1f, 3.1f, 0f, false, false, 12f, 2.5f)
                close()
            }
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6.2f, 11.3f)
                arcTo(5.8f, 5.8f, 0f, false, false, 17.8f, 11.3f)
                moveTo(12f, 17.1f)
                verticalLineTo(21.0f)
                moveTo(8.8f, 21.0f)
                horizontalLineTo(15.2f)
            }
        }.build()
    }

    val Checkmark: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_checkmark",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.4f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.8f, 12.8f)
                lineTo(9.6f, 17.5f)
                lineTo(19.2f, 6.8f)
            }
        }.build()
    }

    val Xmark: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_xmark",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.2f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(6.2f, 6.2f)
                lineTo(17.8f, 17.8f)
                moveTo(17.8f, 6.2f)
                lineTo(6.2f, 17.8f)
            }
        }.build()
    }

    val Minus: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_minus",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.4f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(5.8f, 12f)
                horizontalLineTo(18.2f)
            }
        }.build()
    }

    val Plus: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_plus",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.3f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 5.2f)
                verticalLineTo(18.8f)
                moveTo(5.2f, 12f)
                horizontalLineTo(18.8f)
            }
        }.build()
    }

    val Paintbrush: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_paintbrush",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Handle
                moveTo(18.4f, 3.6f)
                curveTo(19.2f, 2.8f, 20.5f, 2.8f, 21.2f, 3.6f)
                curveTo(21.9f, 4.3f, 21.9f, 5.5f, 21.1f, 6.3f)
                lineTo(12.3f, 15.1f)
                lineTo(9.6f, 12.4f)
                close()
                // Brush tip
                moveTo(9.6f, 12.4f)
                curveTo(7.2f, 12.5f, 5.5f, 14.3f, 5.3f, 16.8f)
                curveTo(5.1f, 18.2f, 4.2f, 19.3f, 3.0f, 19.9f)
                curveTo(5.2f, 20.7f, 7.9f, 20.4f, 9.8f, 18.7f)
                curveTo(11.3f, 17.4f, 11.9f, 16.0f, 12.3f, 15.1f)
            }
        }.build()
    }

    val PlusSquareOnSquare: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_plus_square_on_square",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Front rounded square
                moveTo(5.5f, 8.2f)
                horizontalLineTo(13.8f)
                arcTo(2.0f, 2.0f, 0f, false, true, 15.8f, 10.2f)
                verticalLineTo(18.5f)
                arcTo(2.0f, 2.0f, 0f, false, true, 13.8f, 20.5f)
                horizontalLineTo(5.5f)
                arcTo(2.0f, 2.0f, 0f, false, true, 3.5f, 18.5f)
                verticalLineTo(10.2f)
                arcTo(2.0f, 2.0f, 0f, false, true, 5.5f, 8.2f)
                close()
                // Plus inside front square
                moveTo(9.65f, 11.4f)
                verticalLineTo(17.3f)
                moveTo(6.7f, 14.35f)
                horizontalLineTo(12.6f)
                // Back stacked square
                moveTo(8.2f, 6.2f)
                verticalLineTo(5.4f)
                arcTo(1.9f, 1.9f, 0f, false, true, 10.1f, 3.5f)
                horizontalLineTo(18.6f)
                arcTo(1.9f, 1.9f, 0f, false, true, 20.5f, 5.4f)
                verticalLineTo(13.9f)
                arcTo(1.9f, 1.9f, 0f, false, true, 18.6f, 15.8f)
                horizontalLineTo(17.8f)
            }
        }.build()
    }

    val RectangleStack: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_rectangle_stack",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6.5f, 4.5f)
                horizontalLineTo(17.5f)
                moveTo(5.0f, 7.5f)
                horizontalLineTo(19.0f)
                moveTo(5.2f, 10.5f)
                horizontalLineTo(18.8f)
                arcTo(2.0f, 2.0f, 0f, false, true, 20.8f, 12.5f)
                verticalLineTo(18.0f)
                arcTo(2.0f, 2.0f, 0f, false, true, 18.8f, 20.0f)
                horizontalLineTo(5.2f)
                arcTo(2.0f, 2.0f, 0f, false, true, 3.2f, 18.0f)
                verticalLineTo(12.5f)
                arcTo(2.0f, 2.0f, 0f, false, true, 5.2f, 10.5f)
                close()
            }
        }.build()
    }

    val PhotoOnRectangle: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_photo_on_rectangle",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(5.2f, 4.5f)
                horizontalLineTo(18.8f)
                arcTo(2.2f, 2.2f, 0f, false, true, 21.0f, 6.7f)
                verticalLineTo(17.3f)
                arcTo(2.2f, 2.2f, 0f, false, true, 18.8f, 19.5f)
                horizontalLineTo(5.2f)
                arcTo(2.2f, 2.2f, 0f, false, true, 3.0f, 17.3f)
                verticalLineTo(6.7f)
                arcTo(2.2f, 2.2f, 0f, false, true, 5.2f, 4.5f)
                close()
                moveTo(3.5f, 16.0f)
                lineTo(8.5f, 11.2f)
                lineTo(13.0f, 15.4f)
                lineTo(15.8f, 12.8f)
                lineTo(20.5f, 17.0f)
            }
            path(fill = SolidColor(Color.White)) {
                moveTo(15.8f, 6.9f)
                arcTo(1.4f, 1.4f, 0f, false, true, 15.8f, 9.7f)
                arcTo(1.4f, 1.4f, 0f, false, true, 15.8f, 6.9f)
                close()
            }
        }.build()
    }

    val House: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_house",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3.4f, 11.0f)
                lineTo(12.0f, 3.8f)
                lineTo(20.6f, 11.0f)
                moveTo(5.8f, 9.6f)
                verticalLineTo(19.5f)
                horizontalLineTo(10.0f)
                verticalLineTo(14.3f)
                horizontalLineTo(14.0f)
                verticalLineTo(19.5f)
                horizontalLineTo(18.2f)
                verticalLineTo(9.6f)
            }
        }.build()
    }

    val HandTapFill: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_hand_tap_fill",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            // Ripple arc above fingertip
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.6f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(7.5f, 6.5f)
                arcTo(4.2f, 4.2f, 0f, false, true, 14.5f, 6.5f)
            }
            path(fill = SolidColor(Color.White)) {
                moveTo(11.0f, 6.2f)
                arcTo(1.3f, 1.3f, 0f, false, true, 12.3f, 7.5f)
                verticalLineTo(12.2f)
                horizontalLineTo(13.2f)
                arcTo(1.2f, 1.2f, 0f, false, true, 14.4f, 13.4f)
                verticalLineTo(12.8f)
                arcTo(1.1f, 1.1f, 0f, false, true, 15.5f, 11.7f)
                arcTo(1.1f, 1.1f, 0f, false, true, 16.6f, 12.8f)
                verticalLineTo(13.5f)
                arcTo(1.1f, 1.1f, 0f, false, true, 17.7f, 12.5f)
                arcTo(1.1f, 1.1f, 0f, false, true, 18.8f, 13.6f)
                verticalLineTo(17.4f)
                curveTo(18.8f, 19.8f, 16.9f, 21.5f, 14.3f, 21.5f)
                horizontalLineTo(11.8f)
                curveTo(9.9f, 21.5f, 8.6f, 20.5f, 7.6f, 18.8f)
                lineTo(5.6f, 15.4f)
                arcTo(1.2f, 1.2f, 0f, false, true, 7.5f, 13.9f)
                lineTo(9.7f, 15.6f)
                verticalLineTo(7.5f)
                arcTo(1.3f, 1.3f, 0f, false, true, 11.0f, 6.2f)
                close()
            }
        }.build()
    }

    val Iphone: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_iphone",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(8.2f, 2.5f)
                horizontalLineTo(15.8f)
                arcTo(2.2f, 2.2f, 0f, false, true, 18.0f, 4.7f)
                verticalLineTo(19.3f)
                arcTo(2.2f, 2.2f, 0f, false, true, 15.8f, 21.5f)
                horizontalLineTo(8.2f)
                arcTo(2.2f, 2.2f, 0f, false, true, 6.0f, 19.3f)
                verticalLineTo(4.7f)
                arcTo(2.2f, 2.2f, 0f, false, true, 8.2f, 2.5f)
                close()
                // Dynamic Island pill
                moveTo(10.5f, 5.1f)
                horizontalLineTo(13.5f)
            }
        }.build()
    }

    val BoltFill: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_bolt_fill",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(13.5f, 2.5f)
                lineTo(5.8f, 13.0f)
                horizontalLineTo(11.6f)
                lineTo(10.4f, 21.5f)
                lineTo(18.2f, 10.8f)
                horizontalLineTo(12.4f)
                close()
            }
        }.build()
    }

    val CylinderSplit: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_externaldrive_cylinder",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.85f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Top ellipse
                moveTo(5.0f, 6.2f)
                arcTo(7.0f, 2.7f, 0f, true, false, 19.0f, 6.2f)
                arcTo(7.0f, 2.7f, 0f, true, false, 5.0f, 6.2f)
                close()
                // Side walls & bottom curves
                moveTo(5.0f, 6.2f)
                verticalLineTo(17.8f)
                arcTo(7.0f, 2.7f, 0f, false, false, 19.0f, 17.8f)
                verticalLineTo(6.2f)
                moveTo(5.0f, 12.0f)
                arcTo(7.0f, 2.7f, 0f, false, false, 19.0f, 12.0f)
            }
        }.build()
    }

    val DropFill: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_drop_fill",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(12.0f, 2.6f)
                curveTo(12.0f, 2.6f, 5.8f, 10.1f, 5.8f, 14.6f)
                arcTo(6.2f, 6.2f, 0f, true, false, 18.2f, 14.6f)
                curveTo(18.2f, 10.1f, 12.0f, 2.6f, 12.0f, 2.6f)
                close()
            }
        }.build()
    }

    val IconSizeDualSquares: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_dual_squares",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            // Large rear square (PDF Page 9 right button)
            path(fill = SolidColor(Color.White)) {
                moveTo(10.5f, 3.6f)
                horizontalLineTo(18.6f)
                arcTo(1.8f, 1.8f, 0f, false, true, 20.4f, 5.4f)
                verticalLineTo(13.5f)
                arcTo(1.8f, 1.8f, 0f, false, true, 18.6f, 15.3f)
                horizontalLineTo(13.8f)
                verticalLineTo(11.6f)
                arcTo(1.6f, 1.6f, 0f, false, false, 12.2f, 10.0f)
                horizontalLineTo(8.7f)
                verticalLineTo(5.4f)
                arcTo(1.8f, 1.8f, 0f, false, true, 10.5f, 3.6f)
                close()
            }
            // Small front square
            path(fill = SolidColor(Color.White)) {
                moveTo(5.2f, 11.6f)
                horizontalLineTo(11.0f)
                arcTo(1.6f, 1.6f, 0f, false, true, 12.6f, 13.2f)
                verticalLineTo(18.8f)
                arcTo(1.6f, 1.6f, 0f, false, true, 11.0f, 20.4f)
                horizontalLineTo(5.2f)
                arcTo(1.6f, 1.6f, 0f, false, true, 3.6f, 18.8f)
                verticalLineTo(13.2f)
                arcTo(1.6f, 1.6f, 0f, false, true, 5.2f, 11.6f)
                close()
            }
        }.build()
    }

    val Sparkles: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_sparkles",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(10.5f, 3.0f)
                lineTo(12.2f, 8.3f)
                lineTo(17.5f, 10.0f)
                lineTo(12.2f, 11.7f)
                lineTo(10.5f, 17.0f)
                lineTo(8.8f, 11.7f)
                lineTo(3.5f, 10.0f)
                lineTo(8.8f, 8.3f)
                close()
                moveTo(18.0f, 13.5f)
                lineTo(19.0f, 16.0f)
                lineTo(21.5f, 17.0f)
                lineTo(19.0f, 18.0f)
                lineTo(18.0f, 20.5f)
                lineTo(17.0f, 18.0f)
                lineTo(14.5f, 17.0f)
                lineTo(17.0f, 16.0f)
                close()
            }
        }.build()
    }

    val SquareGrid2x2: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_square_grid_2x2",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                // Top-left rounded square (4.0..10.6)
                moveTo(5.5f, 4.0f)
                horizontalLineTo(9.1f)
                arcTo(1.5f, 1.5f, 0f, false, true, 10.6f, 5.5f)
                verticalLineTo(9.1f)
                arcTo(1.5f, 1.5f, 0f, false, true, 9.1f, 10.6f)
                horizontalLineTo(5.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 4.0f, 9.1f)
                verticalLineTo(5.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 5.5f, 4.0f)
                close()
                // Top-right rounded square (13.4..20.0)
                moveTo(14.9f, 4.0f)
                horizontalLineTo(18.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 20.0f, 5.5f)
                verticalLineTo(9.1f)
                arcTo(1.5f, 1.5f, 0f, false, true, 18.5f, 10.6f)
                horizontalLineTo(14.9f)
                arcTo(1.5f, 1.5f, 0f, false, true, 13.4f, 9.1f)
                verticalLineTo(5.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 14.9f, 4.0f)
                close()
                // Bottom-left rounded square
                moveTo(5.5f, 13.4f)
                horizontalLineTo(9.1f)
                arcTo(1.5f, 1.5f, 0f, false, true, 10.6f, 14.9f)
                verticalLineTo(18.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 9.1f, 20.0f)
                horizontalLineTo(5.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 4.0f, 18.5f)
                verticalLineTo(14.9f)
                arcTo(1.5f, 1.5f, 0f, false, true, 5.5f, 13.4f)
                close()
                // Bottom-right rounded square
                moveTo(14.9f, 13.4f)
                horizontalLineTo(18.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 20.0f, 14.9f)
                verticalLineTo(18.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 18.5f, 20.0f)
                horizontalLineTo(14.9f)
                arcTo(1.5f, 1.5f, 0f, false, true, 13.4f, 18.5f)
                verticalLineTo(14.9f)
                arcTo(1.5f, 1.5f, 0f, false, true, 14.9f, 13.4f)
                close()
            }
        }.build()
    }

    // Weather SF Symbols
    val SunMaxFill: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_sun_max_fill",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(12f, 7.2f)
                arcTo(4.8f, 4.8f, 0f, false, true, 12f, 16.8f)
                arcTo(4.8f, 4.8f, 0f, false, true, 12f, 7.2f)
                close()
            }
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 2.4f); verticalLineTo(4.3f)
                moveTo(12f, 19.7f); verticalLineTo(21.6f)
                moveTo(2.4f, 12f); horizontalLineTo(4.3f)
                moveTo(19.7f, 12f); horizontalLineTo(21.6f)
                moveTo(5.2f, 5.2f); lineTo(6.6f, 6.6f)
                moveTo(17.4f, 17.4f); lineTo(18.8f, 18.8f)
                moveTo(18.8f, 5.2f); lineTo(17.4f, 6.6f)
                moveTo(6.6f, 17.4f); lineTo(5.2f, 18.8f)
            }
        }.build()
    }

    val CloudFill: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_cloud_fill",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(7.2f, 18.5f)
                horizontalLineTo(17.2f)
                arcTo(4.1f, 4.1f, 0f, false, false, 18.0f, 10.4f)
                arcTo(5.4f, 5.4f, 0f, false, false, 7.6f, 8.8f)
                arcTo(4.4f, 4.4f, 0f, false, false, 7.2f, 18.5f)
                close()
            }
        }.build()
    }

    val CloudRainFill: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_cloud_rain_fill",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(7.2f, 15.2f)
                horizontalLineTo(17.2f)
                arcTo(3.8f, 3.8f, 0f, false, false, 18.0f, 7.8f)
                arcTo(5.1f, 5.1f, 0f, false, false, 7.8f, 6.3f)
                arcTo(4.2f, 4.2f, 0f, false, false, 7.2f, 15.2f)
                close()
            }
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(8.5f, 17.8f); lineTo(7.3f, 20.6f)
                moveTo(12.4f, 17.8f); lineTo(11.2f, 20.6f)
                moveTo(16.3f, 17.8f); lineTo(15.1f, 20.6f)
            }
        }.build()
    }

    val CloudBoltRainFill: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_cloud_bolt_fill",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(7.2f, 14.5f)
                horizontalLineTo(17.2f)
                arcTo(3.8f, 3.8f, 0f, false, false, 18.0f, 7.2f)
                arcTo(5.1f, 5.1f, 0f, false, false, 7.8f, 5.8f)
                arcTo(4.2f, 4.2f, 0f, false, false, 7.2f, 14.5f)
                close()
                moveTo(12.8f, 15.0f)
                lineTo(9.4f, 19.2f)
                horizontalLineTo(12.1f)
                lineTo(11.3f, 22.0f)
                lineTo(15.0f, 17.6f)
                horizontalLineTo(12.3f)
                close()
            }
        }.build()
    }

    val MoonStarsFill: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_moon_stars_fill",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(14.5f, 19.8f)
                arcTo(7.8f, 7.8f, 0f, false, true, 9.6f, 5.2f)
                arcTo(6.4f, 6.4f, 0f, false, false, 18.8f, 14.4f)
                arcTo(7.8f, 7.8f, 0f, false, true, 14.5f, 19.8f)
                close()
                moveTo(17.5f, 4.5f)
                lineTo(18.2f, 6.3f)
                lineTo(20.0f, 7.0f)
                lineTo(18.2f, 7.7f)
                lineTo(17.5f, 9.5f)
                lineTo(16.8f, 7.7f)
                lineTo(15.0f, 7.0f)
                lineTo(16.8f, 6.3f)
                close()
            }
        }.build()
    }

    val Snowflake: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_snowflake",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12f, 3.0f); verticalLineTo(21.0f)
                moveTo(4.2f, 7.5f); lineTo(19.8f, 16.5f)
                moveTo(19.8f, 7.5f); lineTo(4.2f, 16.5f)
            }
        }.build()
    }

    // iOS System App Symbols for SF-Symbol App Icon Mode
    val CameraFill: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_camera_fill",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.White),
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(8.5f, 4.8f)
                horizontalLineTo(15.5f)
                lineTo(17.0f, 6.8f)
                horizontalLineTo(19.6f)
                arcTo(2.2f, 2.2f, 0f, false, true, 21.8f, 9.0f)
                verticalLineTo(17.6f)
                arcTo(2.2f, 2.2f, 0f, false, true, 19.6f, 19.8f)
                horizontalLineTo(4.4f)
                arcTo(2.2f, 2.2f, 0f, false, true, 2.2f, 17.6f)
                verticalLineTo(9.0f)
                arcTo(2.2f, 2.2f, 0f, false, true, 4.4f, 6.8f)
                horizontalLineTo(7.0f)
                close()
                // Center lens cutout
                moveTo(12.0f, 9.5f)
                arcTo(3.7f, 3.7f, 0f, false, true, 12.0f, 16.9f)
                arcTo(3.7f, 3.7f, 0f, false, true, 12.0f, 9.5f)
                close()
            }
        }.build()
    }

    val SafariCompass: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_safari",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 2.6f)
                arcTo(9.4f, 9.4f, 0f, false, true, 12f, 21.4f)
                arcTo(9.4f, 9.4f, 0f, false, true, 12f, 2.6f)
                close()
            }
            path(fill = SolidColor(Color.White)) {
                moveTo(15.8f, 8.2f)
                lineTo(13.2f, 13.2f)
                lineTo(8.2f, 15.8f)
                lineTo(10.8f, 10.8f)
                close()
            }
        }.build()
    }

    val MessageFill: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_message_fill",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(12.0f, 3.8f)
                curveTo(6.9f, 3.8f, 2.8f, 7.2f, 2.8f, 11.4f)
                curveTo(2.8f, 13.7f, 4.0f, 15.7f, 6.0f, 17.1f)
                lineTo(4.6f, 20.5f)
                lineTo(8.6f, 18.6f)
                curveTo(9.7f, 18.9f, 10.8f, 19.0f, 12.0f, 19.0f)
                curveTo(17.1f, 19.0f, 21.2f, 15.6f, 21.2f, 11.4f)
                curveTo(21.2f, 7.2f, 17.1f, 3.8f, 12.0f, 3.8f)
                close()
            }
        }.build()
    }

    val PhoneFill: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_phone_fill",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(6.6f, 3.6f)
                curveTo(5.8f, 3.6f, 4.5f, 4.7f, 4.2f, 6.2f)
                curveTo(3.7f, 8.9f, 5.4f, 13.0f, 8.2f, 15.8f)
                curveTo(11.0f, 18.6f, 15.1f, 20.3f, 17.8f, 19.8f)
                curveTo(19.3f, 19.5f, 20.4f, 18.2f, 20.4f, 17.4f)
                lineTo(17.2f, 14.5f)
                curveTo(16.6f, 14.0f, 15.8f, 14.1f, 15.2f, 14.7f)
                lineTo(14.1f, 15.7f)
                curveTo(12.2f, 14.7f, 9.3f, 11.8f, 8.3f, 9.9f)
                lineTo(9.3f, 8.8f)
                curveTo(9.9f, 8.2f, 10.0f, 7.4f, 9.5f, 6.8f)
                close()
            }
        }.build()
    }

    val GearshapeFill: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_gearshape_fill",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.White),
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(10.6f, 2.8f)
                horizontalLineTo(13.4f)
                lineTo(14.1f, 5.2f)
                lineTo(16.0f, 6.0f)
                lineTo(18.2f, 4.8f)
                lineTo(20.2f, 6.8f)
                lineTo(19.0f, 9.0f)
                lineTo(19.8f, 10.9f)
                lineTo(22.2f, 11.6f)
                verticalLineTo(14.4f)
                lineTo(19.8f, 15.1f)
                lineTo(19.0f, 17.0f)
                lineTo(20.2f, 19.2f)
                lineTo(18.2f, 21.2f)
                lineTo(16.0f, 20.0f)
                lineTo(14.1f, 20.8f)
                lineTo(13.4f, 23.2f)
                horizontalLineTo(10.6f)
                lineTo(9.9f, 20.8f)
                lineTo(8.0f, 20.0f)
                lineTo(5.8f, 21.2f)
                lineTo(3.8f, 19.2f)
                lineTo(5.0f, 17.0f)
                lineTo(4.2f, 15.1f)
                lineTo(1.8f, 14.4f)
                verticalLineTo(11.6f)
                lineTo(4.2f, 10.9f)
                lineTo(5.0f, 9.0f)
                lineTo(3.8f, 6.8f)
                lineTo(5.8f, 4.8f)
                lineTo(8.0f, 6.0f)
                lineTo(9.9f, 5.2f)
                close()
                // Center hole
                moveTo(12.0f, 9.6f)
                arcTo(3.4f, 3.4f, 0f, false, true, 12.0f, 16.4f)
                arcTo(3.4f, 3.4f, 0f, false, true, 12.0f, 9.6f)
                close()
            }
        }.build()
    }

    val MusicNote: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_music_note",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(10.0f, 5.0f)
                lineTo(19.0f, 3.2f)
                verticalLineTo(15.8f)
                arcTo(2.8f, 2.8f, 0f, true, true, 17.0f, 13.1f)
                verticalLineTo(7.4f)
                lineTo(12.0f, 8.4f)
                verticalLineTo(17.8f)
                arcTo(2.8f, 2.8f, 0f, true, true, 10.0f, 15.1f)
                close()
            }
        }.build()
    }

    val ClockFill: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_clock_fill",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = SolidColor(Color.White),
                pathFillType = PathFillType.EvenOdd
            ) {
                moveTo(12f, 2.8f)
                arcTo(9.2f, 9.2f, 0f, false, true, 12f, 21.2f)
                arcTo(9.2f, 9.2f, 0f, false, true, 12f, 2.8f)
                close()
                moveTo(11.2f, 6.5f)
                verticalLineTo(12.6f)
                lineTo(15.6f, 15.2f)
                lineTo(16.4f, 13.8f)
                lineTo(12.8f, 11.6f)
                verticalLineTo(6.5f)
                close()
            }
        }.build()
    }

    val FolderFill: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_folder_fill",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(4.2f, 5.2f)
                horizontalLineTo(9.2f)
                lineTo(11.0f, 7.2f)
                horizontalLineTo(19.8f)
                arcTo(2.0f, 2.0f, 0f, false, true, 21.8f, 9.2f)
                verticalLineTo(17.6f)
                arcTo(2.0f, 2.0f, 0f, false, true, 19.8f, 19.6f)
                horizontalLineTo(4.2f)
                arcTo(2.0f, 2.0f, 0f, false, true, 2.2f, 17.6f)
                verticalLineTo(7.2f)
                arcTo(2.0f, 2.0f, 0f, false, true, 4.2f, 5.2f)
                close()
            }
        }.build()
    }

    val PlayFill: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_play_fill",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(8.0f, 5.0f)
                lineTo(19.0f, 12.0f)
                lineTo(8.0f, 19.0f)
                close()
            }
        }.build()
    }

    val PauseFill: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_pause_fill",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(7.0f, 5.0f)
                horizontalLineTo(10.4f)
                verticalLineTo(19.0f)
                horizontalLineTo(7.0f)
                close()
                moveTo(13.6f, 5.0f)
                horizontalLineTo(17.0f)
                verticalLineTo(19.0f)
                horizontalLineTo(13.6f)
                close()
            }
        }.build()
    }

    val SkipNextFill: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_skip_next_fill",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(5.0f, 5.5f)
                lineTo(13.5f, 12.0f)
                lineTo(5.0f, 18.5f)
                close()
                moveTo(15.5f, 5.5f)
                horizontalLineTo(18.5f)
                verticalLineTo(18.5f)
                horizontalLineTo(15.5f)
                close()
            }
        }.build()
    }

    val SkipPreviousFill: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_skip_previous_fill",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(fill = SolidColor(Color.White)) {
                moveTo(19.0f, 5.5f)
                lineTo(10.5f, 12.0f)
                lineTo(19.0f, 18.5f)
                close()
                moveTo(5.5f, 5.5f)
                horizontalLineTo(8.5f)
                verticalLineTo(18.5f)
                horizontalLineTo(5.5f)
                close()
            }
        }.build()
    }

    val LockFill: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_lock_fill",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                // Shackle
                moveTo(8.0f, 11.0f)
                verticalLineTo(8.0f)
                arcTo(4.0f, 4.0f, 0f, false, true, 16.0f, 8.0f)
                verticalLineTo(11.0f)
                // Body
                moveTo(6.0f, 11.0f)
                horizontalLineTo(18.0f)
                arcTo(1.8f, 1.8f, 0f, false, true, 19.8f, 12.8f)
                verticalLineTo(18.2f)
                arcTo(1.8f, 1.8f, 0f, false, true, 18.0f, 20.0f)
                horizontalLineTo(6.0f)
                arcTo(1.8f, 1.8f, 0f, false, true, 4.2f, 18.2f)
                verticalLineTo(12.8f)
                arcTo(1.8f, 1.8f, 0f, false, true, 6.0f, 11.0f)
                close()
            }
            path(fill = SolidColor(Color.White)) {
                arcTo(1.4f, 1.4f, 0f, false, true, 12.0f, 17.0f)
                arcTo(1.4f, 1.4f, 0f, false, true, 12.0f, 14.2f)
                close()
            }
        }.build()
    }

    val Pencil: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_pencil",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.2f, 19.8f)
                lineTo(5.1f, 15.9f)
                lineTo(16.1f, 4.9f)
                arcTo(1.7f, 1.7f, 0f, false, true, 19.1f, 7.9f)
                lineTo(8.1f, 18.9f)
                close()
                moveTo(14.4f, 6.6f)
                lineTo(17.4f, 9.6f)
            }
        }.build()
    }

    val InfoCircle: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_info_circle",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(12.0f, 4.0f)
                arcTo(8.0f, 8.0f, 0f, false, true, 12.0f, 20.0f)
                arcTo(8.0f, 8.0f, 0f, false, true, 12.0f, 4.0f)
                close()
                moveTo(12.0f, 11.2f)
                verticalLineTo(16.2f)
            }
            path(fill = SolidColor(Color.White)) {
                arcTo(1.3f, 1.3f, 0f, false, true, 12.0f, 9.4f)
                arcTo(1.3f, 1.3f, 0f, false, true, 12.0f, 6.8f)
                close()
            }
        }.build()
    }

    val TrashFill: ImageVector by lazy {
        ImageVector.Builder(
            name = "sf_trash_fill",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.0f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4.0f, 6.8f)
                horizontalLineTo(20.0f)
                moveTo(9.2f, 6.8f)
                verticalLineTo(5.2f)
                arcTo(1.2f, 1.2f, 0f, false, true, 10.4f, 4.0f)
                horizontalLineTo(13.6f)
                arcTo(1.2f, 1.2f, 0f, false, true, 14.8f, 5.2f)
                verticalLineTo(6.8f)
                moveTo(6.2f, 6.8f)
                lineTo(7.0f, 18.6f)
                arcTo(1.8f, 1.8f, 0f, false, true, 8.8f, 20.4f)
                horizontalLineTo(15.2f)
                arcTo(1.8f, 1.8f, 0f, false, true, 17.0f, 18.6f)
                lineTo(17.8f, 6.8f)
                moveTo(10.2f, 10.8f)
                verticalLineTo(16.4f)
                moveTo(13.8f, 10.8f)
                verticalLineTo(16.4f)
            }
        }.build()
    }
}
