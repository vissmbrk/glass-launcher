package com.example.ui.widgets

import com.example.ui.theme.rememberPdfWidgetShape
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.CalendarState
import com.example.model.IconStyleMode
import com.example.ui.glass.GlassTone
import com.example.ui.glass.LiquidGlassSurface
import com.example.ui.theme.AppleRed
import com.example.ui.theme.CalendarCardBackground
import com.example.ui.theme.CalendarDarkBackground
import com.example.ui.theme.CalendarTextPrimary
import com.example.ui.theme.CalendarTextSecondary

@Composable
fun CalendarWidgetCard(
    calendar: CalendarState?,
    iconStyleMode: IconStyleMode,
    tintColor: Color,
    isEditMode: Boolean,
    onRequestPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = rememberPdfWidgetShape()
    val useGlass = iconStyleMode == IconStyleMode.CLEAR || iconStyleMode == IconStyleMode.TINTED
    val isDarkCard = iconStyleMode == IconStyleMode.DARK || useGlass

    if (useGlass) {
        LiquidGlassSurface(
            modifier = modifier.fillMaxSize(),
            shape = shape,
            cornerRadiusHint = 28.dp,
            tone = if (iconStyleMode == IconStyleMode.CLEAR) GlassTone.CLEAR_BRIGHT else GlassTone.FROST_DARK,
            tintColor = if (iconStyleMode == IconStyleMode.TINTED) tintColor else null
        ) {
            CalendarWidgetBody(
                calendar = calendar,
                isDark = true,
                accentColor = if (iconStyleMode == IconStyleMode.TINTED) tintColor else AppleRed,
                isEditMode = isEditMode,
                onRequestPermission = onRequestPermission
            )
        }
    } else {
        val bg = if (iconStyleMode == IconStyleMode.DARK) CalendarDarkBackground else CalendarCardBackground
        Box(
            modifier = modifier
                .fillMaxSize()
                .shadow(6.dp, shape)
                .clip(shape)
                .background(bg)
                .border(
                    width = 1.dp,
                    color = if (isDarkCard) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.9f),
                    shape = shape
                )
        ) {
            CalendarWidgetBody(
                calendar = calendar,
                isDark = isDarkCard,
                accentColor = AppleRed,
                isEditMode = isEditMode,
                onRequestPermission = onRequestPermission
            )
        }
    }
}

@Composable
private fun CalendarWidgetBody(
    calendar: CalendarState?,
    isDark: Boolean,
    accentColor: Color,
    isEditMode: Boolean,
    onRequestPermission: () -> Unit
) {
    val primaryText = if (isDark) Color.White else CalendarTextPrimary
    val secondaryText = if (isDark) Color.White.copy(alpha = 0.65f) else CalendarTextSecondary
    val dayOfWeek = calendar?.dayOfWeekHeader ?: "THURSDAY"
    val dayNum = calendar?.dayOfMonth?.toString() ?: "10"
    val monthTitle = calendar?.monthHeader ?: "DECEMBER"

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Left Column: Day of week + big date + Events / Permission Prompt (PDF Page 7)
        Column(
            modifier = Modifier
                .weight(0.95f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = dayOfWeek,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    ),
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = dayNum,
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontSize = 44.sp,
                        lineHeight = 46.sp,
                        fontWeight = FontWeight.Light,
                        fontFeatureSettings = "tnum"
                    ),
                    color = primaryText
                )
            }

            if (calendar?.hasPermission == true) {
                val events = calendar.upcomingEvents
                if (events.isEmpty()) {
                    Text(
                        text = stringResource(R.string.calendar_empty_events),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = secondaryText,
                        maxLines = 2
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        events.take(2).forEach { ev ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(22.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(Color(ev.colorArgb))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = ev.title,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.sp
                                        ),
                                        color = primaryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = ev.timeLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 9.5.sp,
                                            fontFeatureSettings = "tnum"
                                        ),
                                        color = secondaryText
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // PDF Pages 7/10: plain grey prompt text, no boxed background.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isEditMode) { onRequestPermission() }
                        .padding(vertical = 4.dp)
                        .testTag("calendar_permission_prompt")
                ) {
                    Text(
                        text = stringResource(R.string.no_calendar_permission),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        ),
                        color = secondaryText
                    )
                }
            }
        }

        // Right Column: Monthly Grid with Red Circle on Today (PDF Page 7)
        Column(
            modifier = Modifier
                .weight(1.05f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = monthTitle,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.4.sp
                ),
                color = accentColor,
                maxLines = 1
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                listOf("S", "M", "T", "W", "T", "F", "S").forEachIndexed { idx, letter ->
                    Text(
                        text = letter,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (idx == 0) secondaryText.copy(alpha = 0.7f) else secondaryText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            val cells = calendar?.gridCells.orEmpty()
            val weeks = cells.chunked(7)
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                weeks.take(6).forEach { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 0 until 7) {
                            val cell = week.getOrNull(i)
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(17.dp)
                            ) {
                                if (cell?.dayNumber != null) {
                                    if (cell.isToday) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(accentColor)
                                        ) {
                                            Text(
                                                text = cell.dayNumber.toString(),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    fontFeatureSettings = "tnum"
                                                ),
                                                color = Color.White
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = cell.dayNumber.toString(),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Medium,
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = if (i == 0) secondaryText else primaryText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
