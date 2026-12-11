package com.example.ui.widgets

import com.example.ui.theme.rememberPdfWidgetShape
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HourlyForecastPoint
import com.example.model.IconStyleMode
import com.example.model.WeatherState
import com.example.ui.glass.GlassTone
import com.example.ui.glass.LiquidGlassSurface
import com.example.ui.icons.SfSymbols
import com.example.ui.theme.WeatherDayBottom
import com.example.ui.theme.WeatherDayTop
import com.example.ui.theme.WeatherNightBottom
import com.example.ui.theme.WeatherNightTop
import com.example.ui.theme.WeatherStormBottom
import com.example.ui.theme.WeatherStormTop

@Composable
fun WeatherWidgetCard(
    weather: WeatherState,
    iconStyleMode: IconStyleMode,
    tintColor: Color,
    modifier: Modifier = Modifier
) {
    val shape = rememberPdfWidgetShape()
    val useGlassOverride = iconStyleMode == IconStyleMode.CLEAR || iconStyleMode == IconStyleMode.TINTED

    val skyBrush = when {
        weather.weatherCode >= 51 -> Brush.verticalGradient(listOf(WeatherStormTop, WeatherStormBottom))
        !weather.isDay -> Brush.verticalGradient(listOf(WeatherNightTop, WeatherNightBottom))
        else -> Brush.verticalGradient(listOf(WeatherDayTop, WeatherDayBottom))
    }

    if (useGlassOverride) {
        LiquidGlassSurface(
            modifier = modifier.fillMaxSize(),
            shape = shape,
            cornerRadiusHint = 28.dp,
            tone = if (iconStyleMode == IconStyleMode.CLEAR) GlassTone.CLEAR_BRIGHT else GlassTone.FROST_DARK,
            tintColor = if (iconStyleMode == IconStyleMode.TINTED) tintColor else null
        ) {
            WeatherWidgetBody(weather = weather, isGlassMode = true)
        }
    } else {
        Box(
            modifier = modifier
                .fillMaxSize()
                .shadow(6.dp, shape)
                .clip(shape)
                .background(skyBrush)
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(Color.White.copy(alpha = 0.48f), Color.White.copy(alpha = 0.14f))
                    ),
                    shape = shape
                )
        ) {
            WeatherWidgetBody(weather = weather, isGlassMode = false)
        }
    }
}

@Composable
private fun WeatherWidgetBody(
    weather: WeatherState,
    isGlassMode: Boolean
) {
    val tempDisplay = weather.temperatureC?.let { "$it°" } ?: "--°"
    val hiLoDisplay = if (weather.highC != null && weather.lowC != null) {
        "H:${weather.highC}°  L:${weather.lowC}°"
    } else {
        "H:--  L:--"
    }
    // No live data yet (photo/PDF Page 1): every readout renders as "--" placeholders.
    val hasData = weather.temperatureC != null
    val hourlyItems = weather.hourly.ifEmpty {
        listOf(
            HourlyForecastPoint("Now", weather.temperatureC ?: 24, weather.weatherCode, weather.isDay),
            HourlyForecastPoint("13:00", (weather.temperatureC ?: 24) + 1, 1, true),
            HourlyForecastPoint("14:00", (weather.temperatureC ?: 24) + 1, 2, true),
            HourlyForecastPoint("15:00", weather.temperatureC ?: 24, 2, true),
            HourlyForecastPoint("16:00", (weather.temperatureC ?: 24) - 1, 3, true),
            HourlyForecastPoint("17:00", (weather.temperatureC ?: 24) - 1, 3, true)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column {
                Text(
                    text = if (hasData) weather.locationLabel else "--",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = tempDisplay,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 44.sp,
                        lineHeight = 46.sp,
                        fontWeight = FontWeight.Light
                    ),
                    color = Color.White
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Icon(
                    imageVector = weatherIconForCode(weather.weatherCode, weather.isDay),
                    contentDescription = weather.conditionLabel,
                    tint = weatherIconTint(weather.weatherCode, weather.isDay, isGlassMode)
                        .copy(alpha = if (hasData) 1f else 0.55f),
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (hasData) weather.conditionLabel else "--",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    ),
                    color = Color.White.copy(alpha = 0.94f)
                )
                Text(
                    text = hiLoDisplay,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = Color.White.copy(alpha = 0.84f)
                )
            }
        }

        // Hourly forecast sits directly on the sky gradient (PDF Pages 1/7) — no strip card.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            hourlyItems.take(6).forEach { point ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (hasData) point.hourLabel else "--",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontFeatureSettings = "tnum"
                        ),
                        color = Color.White.copy(alpha = 0.78f)
                    )
                    Icon(
                        imageVector = weatherIconForCode(point.weatherCode, point.isDay),
                        contentDescription = null,
                        tint = weatherIconTint(point.weatherCode, point.isDay, isGlassMode)
                            .copy(alpha = if (hasData) 1f else 0.55f),
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (hasData) "${point.temperatureC}°" else "--",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = Color.White
                    )
                }
            }
        }
    }
}

private fun weatherIconForCode(code: Int, isDay: Boolean): ImageVector = when {
    code >= 95 -> SfSymbols.CloudBoltRainFill
    code in listOf(71, 73, 75, 77, 85, 86) -> SfSymbols.Snowflake
    code in listOf(51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82) -> SfSymbols.CloudRainFill
    code in listOf(2, 3, 45, 48) -> SfSymbols.CloudFill
    !isDay -> SfSymbols.MoonStarsFill
    else -> SfSymbols.SunMaxFill
}

private fun weatherIconTint(code: Int, isDay: Boolean, isGlassMode: Boolean): Color {
    if (isGlassMode) return Color.White
    return when {
        code in 0..1 && isDay -> Color(0xFFFFD60A)
        code in listOf(51, 53, 55, 61, 63, 65, 80, 81, 82) -> Color(0xFF7DD3FC)
        else -> Color.White
    }
}
