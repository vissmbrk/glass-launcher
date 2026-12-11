package com.example.ui.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy

/**
 * Shared wallpaper backdrop layer (Kyant Backdrop library) provided at the app root.
 * When present, [LiquidGlassSurface] renders true backdrop blur + lens refraction
 * sampled from the live wallpaper; when null (previews, editor), it falls back to
 * the tinted-gradient glass below.
 */
val LocalGlassBackdrop = compositionLocalOf<LayerBackdrop?> { null }

enum class GlassTone {
    FROST_LIGHT,   // Widgets, Dock, App Library folders, Search pills
    FROST_DARK,    // Page indicator pill, dark glass overlays
    CLEAR_BRIGHT,  // Clear mode widgets / buttons
    MENU_POPOVER,  // Edit Context Menu (PDF Page 6)
    CLEAR_DARK     // PDF Pages 3/9/11: barely-tinted dark glass, wallpaper shows through
}

@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    tone: GlassTone = GlassTone.FROST_LIGHT,
    tintColor: Color? = null,
    cornerRadiusHint: Dp = 28.dp,
    elevation: Dp = 3.dp,
    borderWidth: Dp = 1.15.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val backgroundBrush = when (tone) {
        GlassTone.FROST_LIGHT -> {
            val baseTop = tintColor?.copy(alpha = 0.28f) ?: Color.White.copy(alpha = 0.26f)
            val baseMid = tintColor?.copy(alpha = 0.16f) ?: Color(0xFFEAF2FF).copy(alpha = 0.16f)
            val baseBot = tintColor?.copy(alpha = 0.12f) ?: Color.White.copy(alpha = 0.11f)
            Brush.linearGradient(
                colors = listOf(baseTop, baseMid, baseBot),
                start = Offset.Zero,
                end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
            )
        }
        GlassTone.FROST_DARK -> {
            val top = tintColor?.copy(alpha = 0.44f) ?: Color(0xFF1A2030).copy(alpha = 0.56f)
            val bot = tintColor?.copy(alpha = 0.34f) ?: Color(0xFF0E121D).copy(alpha = 0.48f)
            Brush.verticalGradient(colors = listOf(top, bot))
        }
        GlassTone.CLEAR_BRIGHT -> {
            val top = Color.White.copy(alpha = 0.28f)
            val bot = Color.White.copy(alpha = 0.12f)
            Brush.linearGradient(colors = listOf(top, bot))
        }
        GlassTone.MENU_POPOVER -> {
            Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFF9FAFD).copy(alpha = 0.90f),
                    Color(0xFFECEFF6).copy(alpha = 0.84f)
                )
            )
        }
        GlassTone.CLEAR_DARK -> {
            // PDF home widgets / folders: the wallpaper stays clearly visible through
            // the container, only a faint smoked tint + bright rim separates it.
            val top = tintColor?.copy(alpha = 0.40f) ?: Color(0xFF10141F).copy(alpha = 0.34f)
            val bot = tintColor?.copy(alpha = 0.28f) ?: Color(0xFF0B0F18).copy(alpha = 0.22f)
            Brush.verticalGradient(colors = listOf(top, bot))
        }
    }

    val borderBrush = when (tone) {
        GlassTone.MENU_POPOVER -> Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.95f),
                Color.White.copy(alpha = 0.45f),
                Color.White.copy(alpha = 0.80f)
            )
        )
        GlassTone.FROST_DARK, GlassTone.CLEAR_DARK -> Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.55f),
                Color.White.copy(alpha = 0.16f),
                Color.White.copy(alpha = 0.38f)
            )
        )
        else -> Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.68f),
                Color.White.copy(alpha = 0.16f),
                Color.White.copy(alpha = 0.42f)
            )
        )
    }

    val backdrop = LocalGlassBackdrop.current
    val useBackdrop = backdrop != null && tone != GlassTone.MENU_POPOVER
    val backdropShape: Shape = if (shape == CircleShape) RoundedCornerShape(999.dp) else shape
    val blurRadius = when (tone) {
        GlassTone.FROST_DARK -> 16.dp
        GlassTone.CLEAR_DARK -> 10.dp
        GlassTone.CLEAR_BRIGHT -> 12.dp
        else -> 14.dp
    }
    val lensHeight = (cornerRadiusHint * 0.45f).coerceAtMost(16.dp)

    var surfaceModifier = modifier
        .shadow(
            elevation = if (useBackdrop) 0.dp else elevation,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = 0.22f),
            spotColor = Color.Black.copy(alpha = 0.22f)
        )
        .clip(shape)

    if (useBackdrop) {
        // Real iOS-style liquid glass via Kyant Backdrop: vibrant blurred backdrop
        // with lens refraction at the edges, tinted by our tone brush on the surface.
        // The library also draws its own highlight rim + shadow, so our border and
        // specular passes are skipped in this mode.
        surfaceModifier = surfaceModifier.drawBackdrop(
            backdrop = backdrop!!,
            shape = { backdropShape },
            effects = {
                vibrancy()
                blur(blurRadius.toPx())
                lens(lensHeight.toPx(), (lensHeight * 2.4f).toPx())
            },
            onDrawSurface = { drawRect(backgroundBrush) }
        )
    } else {
        surfaceModifier = surfaceModifier
            .background(backgroundBrush)
            .drawBehind {
                // iOS 26 Liquid Glass optics: top refraction sheen, a diagonal specular
                // band sweeping from the top-left, and a soft inner shade at the bottom
                // edge so the slab reads as thick glass, not a flat tint.
                val radiusPx = cornerRadiusHint.toPx()
                val corner = CornerRadius(radiusPx, radiusPx)
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (tone == GlassTone.MENU_POPOVER) 0.35f else 0.26f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.45f
                    ),
                    cornerRadius = corner
                )
                if (tone != GlassTone.MENU_POPOVER) {
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            start = Offset.Zero,
                            end = Offset(size.width * 0.7f, size.height * 0.7f)
                        ),
                        cornerRadius = corner
                    )
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.10f)
                            ),
                            startY = size.height * 0.78f,
                            endY = size.height
                        ),
                        cornerRadius = corner
                    )
                }
            }
            .border(
                width = borderWidth,
                brush = borderBrush,
                shape = shape
            )
    }

    Box(
        modifier = surfaceModifier,
        content = content
    )
}
