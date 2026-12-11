package com.example.ui.widgets

import com.example.ui.theme.rememberPdfWidgetShape
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AlarmState
import com.example.model.IconStyleMode
import com.example.model.NowPlayingState
import com.example.model.SunTimesState
import com.example.ui.glass.GlassTone
import com.example.ui.glass.LiquidGlassSurface
import com.example.ui.icons.SfSymbolImage
import com.example.ui.icons.SfSymbols
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.TimeZone
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
private fun opaqueCard(
    shape: RoundedCornerShape,
    brush: Brush,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .shadow(6.dp, shape)
            .clip(shape)
            .background(brush)
            .border(1.dp, Color.White.copy(alpha = 0.22f), shape)
    ) {
        content()
    }
}

// ---------------------------------------------------------------- Alarm

@Composable
fun AlarmWidgetCard(
    alarm: AlarmState,
    iconStyleMode: IconStyleMode,
    tintColor: Color,
    modifier: Modifier = Modifier
) {
    val shape = rememberPdfWidgetShape()
    val useGlass = iconStyleMode == IconStyleMode.CLEAR || iconStyleMode == IconStyleMode.TINTED
    val accent = if (useGlass) Color.White else Color(0xFFFF9F0A)

    @Composable
    fun Body() {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SfSymbolImage(
                    resId = R.drawable.sf_clock_fill,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = "ALARM",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    ),
                    color = accent
                )
            }
            if (alarm.nextAlarmLabel != null) {
                Column {
                    Text(
                        text = alarm.nextAlarmLabel,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 30.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = Color.White
                    )
                    Text(
                        text = "Next alarm",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                        color = Color.White.copy(alpha = 0.65f)
                    )
                }
            } else {
                Text(
                    text = "No Alarms",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = Color.White.copy(alpha = 0.78f)
                )
            }
        }
    }

    if (useGlass) {
        LiquidGlassSurface(
            modifier = modifier.fillMaxSize(),
            shape = shape,
            cornerRadiusHint = 28.dp,
            tone = if (iconStyleMode == IconStyleMode.CLEAR) GlassTone.CLEAR_BRIGHT else GlassTone.FROST_DARK,
            tintColor = if (iconStyleMode == IconStyleMode.TINTED) tintColor else null
        ) { Body() }
    } else {
        opaqueCard(
            shape = shape,
            brush = Brush.verticalGradient(listOf(Color(0xFF2E2E33), Color(0xFF1C1C1E))),
            modifier = modifier
        ) { Body() }
    }
}

// ---------------------------------------------------------------- Sunrise & Sunset

@Composable
fun SunriseWidgetCard(
    sunTimes: SunTimesState,
    iconStyleMode: IconStyleMode,
    tintColor: Color,
    modifier: Modifier = Modifier
) {
    val shape = rememberPdfWidgetShape()
    val useGlass = iconStyleMode == IconStyleMode.CLEAR || iconStyleMode == IconStyleMode.TINTED
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    @Composable
    fun Body() {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = SfSymbols.SunMaxFill,
                    contentDescription = null,
                    tint = Color(0xFFFFD60A),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = "SUNRISE",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    ),
                    color = Color.White
                )
            }
            when {
                !sunTimes.hasLocationPermission -> Column {
                    Text(
                        text = "--",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = Color.White
                    )
                    Text(
                        text = "No Location\npermission.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.5.sp,
                            lineHeight = 17.sp
                        ),
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }
                sunTimes.sunriseTimeMillis != null -> Column {
                    Text(
                        text = timeFormat.format(Date(sunTimes.sunriseTimeMillis)),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 30.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = SfSymbols.SunMaxFill,
                            contentDescription = null,
                            tint = Color(0xFFFF9F0A),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = sunTimes.sunsetTimeMillis?.let {
                                "Sunset ${timeFormat.format(Date(it))}"
                            } ?: "Sunset --:--",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
                else -> Column {
                    Text(
                        text = "--",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = Color.White
                    )
                    Text(
                        text = "Locating…",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }
            }
        }
    }

    if (useGlass) {
        LiquidGlassSurface(
            modifier = modifier.fillMaxSize(),
            shape = shape,
            cornerRadiusHint = 28.dp,
            tone = if (iconStyleMode == IconStyleMode.CLEAR) GlassTone.CLEAR_BRIGHT else GlassTone.FROST_DARK,
            tintColor = if (iconStyleMode == IconStyleMode.TINTED) tintColor else null
        ) { Body() }
    } else {
        opaqueCard(
            shape = shape,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF2E6B8A), Color(0xFF0B2B52)),
                start = Offset.Zero,
                end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
            ),
            modifier = modifier
        ) { Body() }
    }
}

// ---------------------------------------------------------------- World Clock

@Composable
fun WorldClockWidgetCard(
    iconStyleMode: IconStyleMode,
    tintColor: Color,
    modifier: Modifier = Modifier
) {
    val shape = rememberPdfWidgetShape()
    val useGlass = iconStyleMode == IconStyleMode.CLEAR || iconStyleMode == IconStyleMode.TINTED
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            nowMillis = System.currentTimeMillis()
        }
    }
    val zones = remember {
        listOf(
            TimeZone.getDefault(),
            TimeZone.getTimeZone("Asia/Tokyo"),
            TimeZone.getTimeZone("Europe/London")
        )
    }
    val digitalFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    @Composable
    fun Body() {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            zones.forEach { zone ->
                val zdt = Calendar.getInstance(zone, Locale.getDefault()).apply {
                    timeInMillis = nowMillis
                }
                val city = zone.id.substringAfter('/').replace('_', ' ')
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(
                            text = city,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1
                        )
                        Text(
                            text = digitalFormat.apply { timeZone = zone }.format(Date(nowMillis)),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium,
                                fontFeatureSettings = "tnum"
                            ),
                            color = Color.White
                        )
                    }
                    AnalogClockFace(
                        hourFraction = (zdt.get(Calendar.HOUR) + zdt.get(Calendar.MINUTE) / 60f) / 12f,
                        minuteFraction = (zdt.get(Calendar.MINUTE) + zdt.get(Calendar.SECOND) / 60f) / 60f,
                        secondFraction = zdt.get(Calendar.SECOND) / 60f,
                        modifier = Modifier.size(38.dp)
                    )
                }
            }
        }
    }

    if (useGlass) {
        LiquidGlassSurface(
            modifier = modifier.fillMaxSize(),
            shape = shape,
            cornerRadiusHint = 28.dp,
            tone = if (iconStyleMode == IconStyleMode.CLEAR) GlassTone.CLEAR_BRIGHT else GlassTone.FROST_DARK,
            tintColor = if (iconStyleMode == IconStyleMode.TINTED) tintColor else null
        ) { Body() }
    } else {
        opaqueCard(
            shape = shape,
            brush = Brush.verticalGradient(listOf(Color(0xFF26262B), Color(0xFF141416))),
            modifier = modifier
        ) { Body() }
    }
}

@Composable
private fun AnalogClockFace(hourFraction: Float, minuteFraction: Float, secondFraction: Float, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val r = size.minDimension / 2f
        val c = center
        drawCircle(color = Color.White.copy(alpha = 0.28f), radius = r, style = Stroke(width = 1.6f))
        for (i in 0 until 12) {
            val a = Math.toRadians((i * 30 - 90).toDouble())
            val tickStart = Offset(c.x + (r * 0.80f) * cos(a).toFloat(), c.y + (r * 0.80f) * sin(a).toFloat())
            val tickEnd = Offset(c.x + (r * 0.92f) * cos(a).toFloat(), c.y + (r * 0.92f) * sin(a).toFloat())
            drawLine(Color.White.copy(alpha = 0.55f), tickStart, tickEnd, strokeWidth = 1.4f, cap = StrokeCap.Round)
        }
        fun hand(fraction: Float, length: Float, width: Float, color: Color) {
            val a = Math.toRadians((fraction * 360f - 90f).toDouble())
            drawLine(
                color = color,
                start = c,
                end = Offset(c.x + (r * length) * cos(a).toFloat(), c.y + (r * length) * sin(a).toFloat()),
                strokeWidth = width,
                cap = StrokeCap.Round
            )
        }
        hand(hourFraction, 0.52f, 2.6f, Color.White)
        hand(minuteFraction, 0.76f, 2.0f, Color.White)
        hand(secondFraction, 0.82f, 1.2f, Color(0xFFFF9F0A))
        drawCircle(color = Color.White, radius = 2.2f)
    }
}

// ---------------------------------------------------------------- Photos

@Composable
fun PhotosWidgetCard(modifier: Modifier = Modifier) {
    val shape = rememberPdfWidgetShape()
    Box(
        modifier = modifier
            .fillMaxSize()
            .shadow(6.dp, shape)
            .clip(shape)
            .testTag("photos_widget_image")
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_wallpaper_default_1796914631320),
            contentDescription = "Photo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

// ---------------------------------------------------------------- Now Playing

@Composable
fun NowPlayingWidgetCard(
    nowPlaying: NowPlayingState,
    iconStyleMode: IconStyleMode,
    tintColor: Color,
    onPlayPause: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrevious: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = rememberPdfWidgetShape()
    val useGlass = iconStyleMode == IconStyleMode.CLEAR || iconStyleMode == IconStyleMode.TINTED
    val controlAlpha = if (nowPlaying.hasSession) 1f else 0.35f

    @Composable
    fun Body() {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(58.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF2C2C2E))
                    .testTag("now_playing_artwork")
            ) {
                if (nowPlaying.artwork != null) {
                    Image(
                        bitmap = nowPlaying.artwork,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = SfSymbols.MusicNote,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = nowPlaying.title ?: "Not Playing",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = Color.White.copy(alpha = if (nowPlaying.title != null) 1f else 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (nowPlaying.artist != null) {
                    Text(
                        text = nowPlaying.artist,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                        color = Color.White.copy(alpha = 0.65f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(onClick = onSkipPrevious, modifier = Modifier.size(38.dp)) {
                SfSymbolImage(
                    resId = R.drawable.sf_backward_fill,
                    contentDescription = "Previous track",
                    tint = Color.White.copy(alpha = controlAlpha),
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(onClick = onPlayPause, modifier = Modifier.size(42.dp)) {
                SfSymbolImage(
                    resId = if (nowPlaying.isPlaying) R.drawable.sf_pause_fill else R.drawable.sf_play_fill,
                    contentDescription = if (nowPlaying.isPlaying) "Pause" else "Play",
                    tint = Color.White.copy(alpha = controlAlpha),
                    modifier = Modifier.size(22.dp)
                )
            }
            IconButton(onClick = onSkipNext, modifier = Modifier.size(38.dp)) {
                SfSymbolImage(
                    resId = R.drawable.sf_forward_fill,
                    contentDescription = "Next track",
                    tint = Color.White.copy(alpha = controlAlpha),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }

    if (useGlass) {
        LiquidGlassSurface(
            modifier = modifier.fillMaxSize(),
            shape = shape,
            cornerRadiusHint = 28.dp,
            tone = if (iconStyleMode == IconStyleMode.CLEAR) GlassTone.CLEAR_BRIGHT else GlassTone.FROST_DARK,
            tintColor = if (iconStyleMode == IconStyleMode.TINTED) tintColor else null
        ) { Body() }
    } else {
        opaqueCard(
            shape = shape,
            brush = Brush.verticalGradient(listOf(Color(0xFF26262B), Color(0xFF141416))),
            modifier = modifier
        ) { Body() }
    }
}
