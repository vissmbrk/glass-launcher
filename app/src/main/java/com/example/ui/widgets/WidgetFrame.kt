package com.example.ui.widgets

import com.example.ui.theme.rememberPdfWidgetShape
import com.example.R
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.glass.rememberEditJiggleAngle
import com.example.ui.icons.SfSymbolImage
import com.example.ui.icons.SfSymbols

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WidgetContainerFrame(
    widgetId: String,
    widgetLabel: String,
    isEditMode: Boolean,
    isSelectedForMove: Boolean = false,
    height: Dp = 158.dp,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = when {
            isSelectedForMove -> 1.04f
            isPressed -> 0.96f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "widget_scale"
    )
    val jiggle = rememberEditJiggleAngle(enabled = isEditMode, seedKey = widgetId)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                rotationZ = jiggle * 0.45f
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = onLongClick
            )
            .testTag("widget_$widgetId")
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .then(
                    if (isSelectedForMove) {
                        Modifier.border(
                            width = 2.dp,
                            color = Color.White,
                            shape = rememberPdfWidgetShape()
                        )
                    } else Modifier
                ),
            content = content
        )

        AnimatedVisibility(
            visible = isEditMode,
            enter = scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
            exit = scaleOut() + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = (-4).dp, y = (-4).dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFD8DCE6).copy(alpha = 0.94f))
                    .border(1.dp, Color.White, CircleShape)
                    .clickable(role = Role.Button, onClick = onRemoveClick)
                    .semantics { contentDescription = "Remove $widgetLabel widget" }
                    .testTag("remove_widget_$widgetId")
            ) {
                SfSymbolImage(
                    resId = R.drawable.sf_minus,
                    contentDescription = null,
                    tint = Color(0xFF1A1D26),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
