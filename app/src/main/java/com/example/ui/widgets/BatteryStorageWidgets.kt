package com.example.ui.widgets

import com.example.ui.theme.rememberPdfWidgetShape
import com.example.R
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BatteryState
import com.example.model.IconStyleMode
import com.example.model.StorageState
import com.example.ui.glass.GlassTone
import com.example.ui.glass.LiquidGlassSurface
import com.example.ui.icons.SfSymbolImage
import com.example.ui.icons.SfSymbols
import com.example.ui.theme.AppleAmber
import com.example.ui.theme.AppleCoral
import com.example.ui.theme.AppleGreen
import com.example.ui.theme.AppleRed

@Composable
fun BatteryWidgetCard(
    battery: BatteryState,
    iconStyleMode: IconStyleMode,
    tintColor: Color,
    modifier: Modifier = Modifier
) {
    val animatedFraction by animateFloatAsState(
        targetValue = (battery.percentage / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 600),
        label = "battery_ring"
    )

    val ringColor = when {
        iconStyleMode == IconStyleMode.TINTED -> tintColor
        battery.percentage <= 15 -> AppleRed
        battery.isCharging -> AppleGreen
        battery.percentage <= 25 -> AppleAmber
        else -> AppleGreen
    }

    val tone = when (iconStyleMode) {
        IconStyleMode.DARK -> GlassTone.FROST_DARK
        IconStyleMode.CLEAR -> GlassTone.CLEAR_BRIGHT
        else -> GlassTone.CLEAR_DARK
    }

    LiquidGlassSurface(
        modifier = modifier.fillMaxSize(),
        shape = rememberPdfWidgetShape(),
        cornerRadiusHint = 28.dp,
        tone = tone,
        tintColor = if (iconStyleMode == IconStyleMode.TINTED) tintColor else null
    ) {
        // PDF Pages 5/11: ring centred at the top, huge percentage bottom-left, no caption.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(72.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 5.dp.toPx()
                    drawArc(
                        color = Color.White.copy(alpha = 0.28f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedFraction,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = SfSymbols.Iphone,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                    if (battery.isCharging) {
                        SfSymbolImage(
                            resId = R.drawable.sf_bolt_fill,
                            contentDescription = "Charging",
                            tint = AppleGreen,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Text(
                text = "${battery.percentage}%",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Medium,
                    fontFeatureSettings = "tnum"
                ),
                color = Color.White,
                modifier = Modifier.align(Alignment.Start)
            )
        }
    }
}

@Composable
fun StorageWidgetCard(
    storage: StorageState,
    iconStyleMode: IconStyleMode,
    tintColor: Color,
    modifier: Modifier = Modifier
) {
    val animatedFraction by animateFloatAsState(
        targetValue = storage.usedFraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 650),
        label = "storage_ring"
    )

    val ringColor = if (iconStyleMode == IconStyleMode.TINTED) tintColor else AppleCoral
    val tone = when (iconStyleMode) {
        IconStyleMode.DARK -> GlassTone.FROST_DARK
        IconStyleMode.CLEAR -> GlassTone.CLEAR_BRIGHT
        else -> GlassTone.CLEAR_DARK
    }

    LiquidGlassSurface(
        modifier = modifier.fillMaxSize(),
        shape = rememberPdfWidgetShape(),
        cornerRadiusHint = 28.dp,
        tone = tone,
        tintColor = if (iconStyleMode == IconStyleMode.TINTED) tintColor else null
    ) {
        // PDF Pages 5/11: red ring top-left, "120GB /128GB" bottom-left, no caption.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(72.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 5.dp.toPx()
                    drawArc(
                        color = Color.White.copy(alpha = 0.28f),
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = ringColor,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedFraction,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                Icon(
                    imageVector = SfSymbols.CylinderSplit,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }

            Text(
                text = buildAnnotatedString {
                    withStyle(
                        SpanStyle(fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    ) { append("${storage.usedGb}GB") }
                    withStyle(
                        SpanStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    ) { append(" /${storage.totalGb}GB") }
                },
                style = MaterialTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                color = Color.White,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
