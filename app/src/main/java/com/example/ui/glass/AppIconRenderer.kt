package com.example.ui.glass

import com.example.R
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppCatalogRepository
import com.example.data.ProcessedAppIcons
import com.example.model.IconCornerShape
import com.example.model.IconStyleMode
import com.example.model.InstalledApp
import com.example.ui.icons.IosAppSymbolMapper
import com.example.ui.icons.IosIconPack
import com.example.ui.icons.SfSymbolImage
import com.example.ui.icons.SfSymbols
import kotlin.math.abs

@Immutable
data class IconVisualConfig(
    val cornerShape: IconCornerShape = IconCornerShape.SQUIRCLE,
    val tintIntensity: Float = 0.92f,
    val glassBorderStrength: Float = 0.78f,
    val useIosSymbols: Boolean = true,
    val boldText: Boolean = false,
    val iconPackIos: Boolean = false,
    val iconSizeScale: Float = 1f
)

val LocalIconVisualConfig = compositionLocalOf { IconVisualConfig() }

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherAppIconTile(
    app: InstalledApp,
    appCatalogRepository: AppCatalogRepository,
    iconStyleMode: IconStyleMode,
    tintColor: Color,
    isLargeIcons: Boolean,
    showLabel: Boolean = !isLargeIcons,
    isEditMode: Boolean = false,
    isSelectedForMove: Boolean = false,
    canRemove: Boolean = true,
    isLocked: Boolean = false,
    iconSize: Dp = if (isLargeIcons) 64.dp else 58.dp,
    tileWidth: Dp = 78.dp,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    onRemoveClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressScale by animateFloatAsState(
        targetValue = when {
            isSelectedForMove -> 1.12f
            isPressed -> 0.88f
            else -> 1f
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "icon_press_scale"
    )

    val jiggleAngle = rememberEditJiggleAngle(enabled = isEditMode, seedKey = app.key)
    val animatedIconSize by animateDpAsState(
        targetValue = iconSize * LocalIconVisualConfig.current.iconSizeScale.coerceIn(0.8f, 1.3f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "icon_size"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .width(tileWidth)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
                rotationZ = jiggleAngle
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 1.dp)
            .testTag("app_tile_${app.packageName}")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(animatedIconSize + 4.dp)
        ) {
            StyledAppIconGlyph(
                packageName = app.packageName,
                activityName = app.activityName,
                label = app.label,
                appCatalogRepository = appCatalogRepository,
                iconStyleMode = iconStyleMode,
                tintColor = tintColor,
                size = animatedIconSize,
                isHighlighted = isSelectedForMove
            )

            this@Column.AnimatedVisibility(
                visible = isEditMode && canRemove,
                enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
                exit = scaleOut() + fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset(x = (-1).dp, y = (-1).dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD8DCE6).copy(alpha = 0.92f))
                        .border(1.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                        .clickable(
                            role = Role.Button,
                            onClick = onRemoveClick
                        )
                        .semantics { contentDescription = "Remove ${app.label}" }
                        .testTag("remove_app_${app.packageName}")
                ) {
                    SfSymbolImage(
                        resId = R.drawable.sf_minus,
                        contentDescription = null,
                        tint = Color(0xFF1A1D26),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            if (isLocked) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 1.dp, y = 1.dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF2C2C2E).copy(alpha = 0.88f))
                        .border(1.dp, Color.White.copy(alpha = 0.75f), CircleShape)
                        .testTag("locked_badge_${app.packageName}")
                ) {
                    SfSymbolImage(
                        resId = R.drawable.sf_lock_fill,
                        contentDescription = "Locked app",
                        tint = Color.White,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = showLabel,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 11.sp,
                        fontWeight = if (LocalIconVisualConfig.current.boldText) FontWeight.SemiBold else FontWeight.Medium,
                        shadow = androidx.compose.ui.graphics.Shadow(
                            color = Color.Black.copy(alpha = 0.55f),
                            offset = Offset(0f, 1.5f),
                            blurRadius = 4f
                        )
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
            }
        }
    }
}

@Composable
fun StyledAppIconGlyph(
    packageName: String,
    activityName: String,
    label: String,
    appCatalogRepository: AppCatalogRepository,
    iconStyleMode: IconStyleMode,
    tintColor: Color,
    size: Dp,
    isHighlighted: Boolean = false,
    cornerShapeOverride: IconCornerShape? = null,
    modifier: Modifier = Modifier
) {
    val visualConfig = LocalIconVisualConfig.current
    val effectiveCorner = cornerShapeOverride ?: visualConfig.cornerShape
    val rimStrength = visualConfig.glassBorderStrength.coerceIn(0.15f, 1f)
    val tintAlpha = visualConfig.tintIntensity.coerceIn(0.35f, 1f)

    val iosSpec = remember(packageName, label, visualConfig.useIosSymbols) {
        if (visualConfig.useIosSymbols) {
            IosAppSymbolMapper.resolveSystemSymbol(packageName, label)
        } else {
            null
        }
    }

    val iosPackEntry = remember(packageName, label, visualConfig.iconPackIos) {
        if (visualConfig.iconPackIos) IosIconPack.resolve(packageName, label) else null
    }
    val useIosPackColors = iosPackEntry != null &&
        (iconStyleMode == IconStyleMode.DEFAULT ||
            iconStyleMode == IconStyleMode.DARK ||
            iconStyleMode == IconStyleMode.BUBBLE)

    val processedIcons by produceState<ProcessedAppIcons?>(
        initialValue = null,
        packageName,
        activityName,
        iosSpec != null
    ) {
        value = if (iosSpec == null && !useIosPackColors) {
            appCatalogRepository.getProcessedAppIcons(packageName, activityName)
        } else {
            null
        }
    }

    val iconShape = if (effectiveCorner == IconCornerShape.CIRCLE) {
        CircleShape
    } else {
        RoundedCornerShape(size * effectiveCorner.cornerFraction)
    }

    val colorFilter = remember(iconStyleMode, tintColor, tintAlpha) {
        when (iconStyleMode) {
            IconStyleMode.DEFAULT -> null
            IconStyleMode.DARK -> null // Already cleanly adapted via darkAdapted bitmap
            IconStyleMode.CLEAR -> {
                ColorFilter.tint(Color.White.copy(alpha = 0.94f), BlendMode.SrcIn)
            }
            IconStyleMode.BUBBLE -> {
                val matrix = ColorMatrix().apply { setToSaturation(1.16f) }
                ColorFilter.colorMatrix(matrix)
            }
            IconStyleMode.TINTED -> {
                ColorFilter.tint(tintColor.copy(alpha = tintAlpha), BlendMode.SrcIn)
            }
        }
    }

    val backingBrush = when {
        iosSpec != null && (iconStyleMode == IconStyleMode.DEFAULT || iconStyleMode == IconStyleMode.BUBBLE || iconStyleMode == IconStyleMode.DARK) -> {
            Brush.verticalGradient(listOf(iosSpec.bgTop, iosSpec.bgBottom))
        }
        iconStyleMode == IconStyleMode.DEFAULT -> Brush.verticalGradient(
            listOf(Color(0xFF1F2430), Color(0xFF141822))
        )
        iconStyleMode == IconStyleMode.DARK -> Brush.verticalGradient(
            listOf(Color(0xFF232631), Color(0xFF12141B))
        )
        iconStyleMode == IconStyleMode.CLEAR -> Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = 0.34f),
                Color.White.copy(alpha = 0.14f)
            )
        )
        iconStyleMode == IconStyleMode.BUBBLE -> Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.38f),
                Color(0xFFD8F0FF).copy(alpha = 0.22f)
            )
        )
        else -> {
            val tintedTop = lerp(Color(0xFF1E202B), tintColor, 0.16f)
            val tintedBot = lerp(Color(0xFF0E1017), tintColor, 0.10f)
            Brush.verticalGradient(listOf(tintedTop, tintedBot))
        }
    }

    val rimBrush = when (iconStyleMode) {
        IconStyleMode.CLEAR, IconStyleMode.BUBBLE -> Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = (1.0f * rimStrength).coerceIn(0.3f, 1f)),
                Color.White.copy(alpha = (0.38f * rimStrength).coerceIn(0.1f, 0.5f)),
                Color.White.copy(alpha = (0.72f * rimStrength).coerceIn(0.2f, 0.85f))
            )
        )
        IconStyleMode.TINTED -> Brush.linearGradient(
            listOf(
                tintColor.copy(alpha = (0.78f * rimStrength).coerceIn(0.2f, 0.90f)),
                Color.White.copy(alpha = (0.18f * rimStrength).coerceIn(0.05f, 0.35f)),
                tintColor.copy(alpha = (0.52f * rimStrength).coerceIn(0.15f, 0.70f))
            )
        )
        IconStyleMode.DARK -> Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = (0.34f * rimStrength).coerceIn(0.08f, 0.45f)),
                Color.White.copy(alpha = (0.08f * rimStrength).coerceIn(0.02f, 0.18f)),
                Color.White.copy(alpha = (0.20f * rimStrength).coerceIn(0.04f, 0.30f))
            )
        )
        IconStyleMode.DEFAULT -> Brush.linearGradient(
            listOf(
                Color.White.copy(alpha = (0.34f * rimStrength).coerceIn(0.08f, 0.45f)),
                Color.White.copy(alpha = (0.08f * rimStrength).coerceIn(0.02f, 0.15f))
            )
        )
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .shadow(
                elevation = if (isHighlighted) 14.dp else 5.dp,
                shape = iconShape,
                ambientColor = Color.Black.copy(alpha = 0.35f),
                spotColor = Color.Black.copy(alpha = 0.35f)
            )
            .clip(iconShape)
            .background(backingBrush)
    ) {
        if (useIosPackColors) {
            val entry = iosPackEntry!!
            if (!entry.isExtra) {
                // Catalog: full-colour opaque iOS icon cropped edge-to-edge.
                Image(
                    painter = androidx.compose.ui.res.painterResource(id = entry.resId),
                    contentDescription = label,
                    contentScale = ContentScale.Crop,
                    colorFilter = colorFilter,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                // Extra brand glyph over its brand background.
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(listOf(entry.bgTop, entry.bgBottom))
                        )
                ) {
                    if (entry.whiteGlyph) {
                        Icon(
                            painter = androidx.compose.ui.res.painterResource(id = entry.resId),
                            contentDescription = label,
                            tint = Color.White,
                            modifier = Modifier.size(size * 0.76f)
                        )
                    } else {
                        Image(
                            painter = androidx.compose.ui.res.painterResource(id = entry.resId),
                            contentDescription = label,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(size * 0.09f)
                        )
                    }
                }
            }
        } else if (iosSpec != null) {
            val symbolTint = when (iconStyleMode) {
                IconStyleMode.DARK -> iosSpec.symbolTint
                IconStyleMode.TINTED -> tintColor.copy(alpha = tintAlpha)
                IconStyleMode.CLEAR -> Color.White.copy(alpha = 0.95f)
                IconStyleMode.DEFAULT, IconStyleMode.BUBBLE -> iosSpec.symbolTint
            }
            // iOS 26 Clear icons: glyph sits in the glass with a soft inner shadow
            // offset behind it, then the frosted white surface glyph on top.
            if (iconStyleMode == IconStyleMode.CLEAR || iconStyleMode == IconStyleMode.TINTED) {
                Icon(
                    imageVector = iosSpec.symbol,
                    contentDescription = null,
                    tint = Color.Black.copy(alpha = 0.20f),
                    modifier = Modifier
                        .size(size * 0.62f)
                        .offset(y = 1.5.dp)
                )
            }
            Icon(
                imageVector = iosSpec.symbol,
                contentDescription = label,
                tint = symbolTint,
                modifier = Modifier.size(size * 0.62f)
            )
        } else {
            val chosenBitmap = processedIcons?.let { icons ->
                when (iconStyleMode) {
                    IconStyleMode.DEFAULT, IconStyleMode.BUBBLE -> icons.fullColor
                    IconStyleMode.DARK -> icons.darkAdapted
                    IconStyleMode.CLEAR, IconStyleMode.TINTED -> icons.foregroundMask
                }
            }

            if (chosenBitmap != null) {
                // Clear/Tinted: glyph-shaped mask gets a soft offset shadow pass for glass depth.
                if (iconStyleMode == IconStyleMode.CLEAR || iconStyleMode == IconStyleMode.TINTED) {
                    Image(
                        bitmap = chosenBitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        colorFilter = ColorFilter.tint(Color.Black.copy(alpha = 0.22f), BlendMode.SrcIn),
                        modifier = Modifier
                            .fillMaxSize()
                            .offset(y = 1.5.dp)
                    )
                }
                // 100% edge-to-edge fill matching the outer border seamlessly (no double border / inner gap)
                Image(
                    bitmap = chosenBitmap,
                    contentDescription = label,
                    contentScale = ContentScale.Crop,
                    colorFilter = colorFilter,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = SfSymbols.SquareGrid2x2,
                    contentDescription = label,
                    tint = if (iconStyleMode == IconStyleMode.TINTED) tintColor else Color.White,
                    modifier = Modifier.size(size * 0.56f)
                )
            }
        }

        // Optical specular sheen & bubble depth drawn directly up to the exact border edge
        Canvas(modifier = Modifier.fillMaxSize()) {
            when (iconStyleMode) {
                IconStyleMode.BUBBLE -> {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color.White.copy(alpha = 0.56f), Color.Transparent),
                            center = Offset(this.size.width * 0.28f, this.size.height * 0.22f),
                            radius = this.size.width * 0.48f
                        ),
                        radius = this.size.width * 0.48f,
                        center = Offset(this.size.width * 0.28f, this.size.height * 0.22f)
                    )
                }
                IconStyleMode.CLEAR -> {
                    // Diagonal glass reflection band across the top-left.
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.30f * rimStrength),
                                Color.White.copy(alpha = 0.10f * rimStrength),
                                Color.Transparent
                            ),
                            start = Offset.Zero,
                            end = Offset(this.size.width * 0.85f, this.size.height * 0.85f)
                        )
                    )
                    // Inner shade along the bottom edge gives the tile glass thickness.
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.12f)
                            ),
                            startY = this.size.height * 0.72f,
                            endY = this.size.height
                        )
                    )
                }
                IconStyleMode.TINTED -> {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                tintColor.copy(alpha = 0.14f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = this.size.height * 0.45f
                        )
                    )
                }
                IconStyleMode.DARK -> {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.08f),
                                Color.Black.copy(alpha = 0.10f)
                            )
                        )
                    )
                }
                IconStyleMode.DEFAULT -> Unit
            }
        }

        // Outer Liquid Glass border strictly flush with the icon outer boundary
        Box(
            modifier = Modifier
                .fillMaxSize()
                .border(
                    width = if (isHighlighted) 2.dp else 1.dp,
                    brush = if (isHighlighted) Brush.linearGradient(listOf(Color.White, Color(0xFF5AC8FA))) else rimBrush,
                    shape = iconShape
                )
        )
    }
}

@Composable
fun rememberEditJiggleAngle(enabled: Boolean, seedKey: String): Float {
    if (!enabled) return 0f
    val infiniteTransition = rememberInfiniteTransition(label = "jiggle_transition")
    val phaseOffset = remember(seedKey) { (abs(seedKey.hashCode()) % 360) / 360f }
    val angle by infiniteTransition.animateFloat(
        initialValue = -1.75f,
        targetValue = 1.75f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 135 + (abs(seedKey.hashCode()) % 30),
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "jiggle_angle"
    )
    return if (phaseOffset > 0.5f) -angle else angle
}
