package com.example.ui.glass

import android.net.Uri
import android.os.Build
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.model.WallpaperConfig
import com.example.model.WallpaperSource

object WallpaperPresets {
    val solidColors: List<Long> = listOf(
        0xFF0A0D14, // Deep Obsidian
        0xFF132238, // Midnight Navy
        0xFF1E293B, // Slate Blue
        0xFF2E1F47, // Twilight Plum
        0xFF14342B, // Deep Forest
        0xFF3A1D28, // Dusk Burgundy
        0xFF1E40AF, // Cobalt
        0xFFE5E7EB  // Soft Mist
    )

    val gradients: List<List<Color>> = listOf(
        // 0: Warm Sunset (matches PDF Page 10 gradient circle)
        listOf(Color(0xFFFF7B54), Color(0xFFFFB26B), Color(0xFF4A2545), Color(0xFF121828)),
        // 1: iOS Ocean Silk
        listOf(Color(0xFF0EA5E9), Color(0xFF2563EB), Color(0xFF1E1B4B)),
        // 2: Liquid Aurora
        listOf(Color(0xFF10B981), Color(0xFF0284C7), Color(0xFF6D28D9)),
        // 3: Rose Quartz
        listOf(Color(0xFFF472B6), Color(0xFFA855F7), Color(0xFF1E1B4B)),
        // 4: Emerald Dusk
        listOf(Color(0xFF0F766E), Color(0xFF065F46), Color(0xFF090D16)),
        // 5: Ember Horizon
        listOf(Color(0xFFEF4444), Color(0xFFF97316), Color(0xFF1F122B))
    )
}

@Composable
fun WallpaperBackdrop(
    config: WallpaperConfig,
    extraBlur: Dp = 0.dp,
    parallaxProgress: Float = 0f,
    modifier: Modifier = Modifier
) {
    val targetBlur = when {
        extraBlur > 0.dp -> extraBlur
        config.isBlurred -> 24.dp
        else -> 0.dp
    }
    val animatedBlur by animateDpAsState(
        targetValue = targetBlur,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "wallpaper_blur"
    )
    val dimAlpha by animateFloatAsState(
        targetValue = if (config.isDimmed) 0.34f else if (extraBlur > 0.dp) 0.24f else 0.08f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "wallpaper_dim"
    )

    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && animatedBlur > 0.5.dp) {
        Modifier.blur(radius = animatedBlur, edgeTreatment = BlurredEdgeTreatment.Rectangle)
    } else {
        Modifier
    }

    Box(modifier = modifier.fillMaxSize().background(Color(0xFF090D16))) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    // Subtle wallpaper zoom & horizontal parallax across pages
                    val scale = 1.06f
                    scaleX = scale
                    scaleY = scale
                    translationX = -(parallaxProgress * 22f)
                }
                .then(blurModifier)
        ) {
            when (config.source) {
                WallpaperSource.LIBRARY_DEFAULT -> {
                    Image(
                        painter = painterResource(id = R.drawable.img_wallpaper_default_1796914631320),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                WallpaperSource.LIBRARY_AURORA -> {
                    Image(
                        painter = painterResource(id = R.drawable.img_wallpaper_aurora_1796914631029),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                WallpaperSource.SOLID_COLOR -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(config.solidColorArgb))
                    )
                }
                WallpaperSource.GRADIENT -> {
                    val palette = WallpaperPresets.gradients[
                        config.gradientIndex.coerceIn(0, WallpaperPresets.gradients.lastIndex)
                    ]
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(
                            brush = Brush.linearGradient(
                                colors = palette,
                                start = Offset(0f, 0f),
                                end = Offset(size.width, size.height)
                            )
                        )
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    palette.first().copy(alpha = 0.45f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.22f, size.height * 0.25f),
                                radius = size.width * 0.85f
                            ),
                            radius = size.width * 0.85f,
                            center = Offset(size.width * 0.22f, size.height * 0.25f)
                        )
                    }
                }
                WallpaperSource.CUSTOM_PHOTO -> {
                    val photoUri = config.customPhotoUri
                    if (!photoUri.isNullOrBlank()) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(Uri.parse(photoUri))
                                .crossfade(true)
                                .build(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.img_wallpaper_default_1796914631320),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        // Software frosted overlay fallback on API < 31 when blurred, plus contrast dim scrim
        val fallbackFrostAlpha = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S && animatedBlur > 1.dp) {
            (animatedBlur.value / 48f).coerceIn(0f, 0.55f)
        } else 0f

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = dimAlpha + fallbackFrostAlpha * 0.4f),
                            Color(0xFF0E1424).copy(alpha = dimAlpha * 0.85f + fallbackFrostAlpha * 0.6f)
                        )
                    )
                )
        )
    }
}
