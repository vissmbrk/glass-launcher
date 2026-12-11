package com.example.data

import android.Manifest
import android.content.BroadcastReceiver
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.os.Environment
import android.os.PowerManager
import android.os.StatFs
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import com.example.model.BatteryState
import com.example.model.CalendarDayCell
import com.example.model.CalendarEventSummary
import com.example.model.CalendarState
import com.example.model.StorageState
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

class DeviceTelemetryRepository(private val context: Context) {

    fun observeBatteryState(): Flow<BatteryState> = callbackFlow {
        trySend(readBatteryState())
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                trySend(readBatteryState(intent))
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
            addAction(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        awaitClose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    fun readBatteryState(stickyIntent: Intent? = null): BatteryState {
        val intent = stickyIntent ?: context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager

        val pctFromIntent = intent?.let {
            val level = it.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = it.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            if (level >= 0 && scale > 0) ((level * 100f) / scale).roundToInt() else null
        }
        val pctFromManager = batteryManager?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            ?.takeIf { it in 0..100 }

        val pct = (pctFromIntent ?: pctFromManager ?: 85).coerceIn(0, 100)
        val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL ||
            (batteryManager?.isCharging == true)
        val isLowPower = (powerManager?.isPowerSaveMode == true) || pct <= 20

        return BatteryState(
            percentage = pct,
            isCharging = isCharging,
            isLowPower = isLowPower
        )
    }

    fun readStorageState(): StorageState {
        return runCatching {
            val stat = StatFs(Environment.getDataDirectory().path)
            val totalBytes = stat.totalBytes.coerceAtLeast(1L)
            val availBytes = stat.availableBytes.coerceIn(0L, totalBytes)
            val usedBytes = (totalBytes - availBytes).coerceAtLeast(0L)
            formatStorageBytes(usedBytes, totalBytes)
        }.getOrElse {
            StorageState(usedGb = 64, totalGb = 128, usedFraction = 0.5f)
        }
    }

    fun hasCalendarPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CALENDAR
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun readCalendarState(
        nowMillis: Long = System.currentTimeMillis(),
        locale: Locale = Locale.getDefault()
    ): CalendarState {
        val hasPerm = hasCalendarPermission()
        val events = if (hasPerm) queryTodayCalendarEvents(nowMillis, locale) else emptyList()
        return buildCalendarState(
            nowMillis = nowMillis,
            locale = locale,
            hasPermission = hasPerm,
            upcomingEvents = events
        )
    }

    private fun queryTodayCalendarEvents(nowMillis: Long, locale: Locale): List<CalendarEventSummary> {
        val cal = Calendar.getInstance(locale).apply { timeInMillis = nowMillis }
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        val startOfDay = cal.timeInMillis
        val endOfDay = startOfDay + 24L * 60L * 60L * 1000L

        val timeFmt = SimpleDateFormat("HH:mm", locale)
        val results = mutableListOf<CalendarEventSummary>()

        runCatching {
            val builder = CalendarContract.Instances.CONTENT_URI.buildUpon()
            ContentUris.appendId(builder, startOfDay)
            ContentUris.appendId(builder, endOfDay)

            val projection = arrayOf(
                CalendarContract.Instances.TITLE,
                CalendarContract.Instances.BEGIN,
                CalendarContract.Instances.ALL_DAY,
                CalendarContract.Instances.DISPLAY_COLOR
            )
            context.contentResolver.query(
                builder.build(),
                projection,
                "${CalendarContract.Instances.END} >= ?",
                arrayOf(nowMillis.toString()),
                "${CalendarContract.Instances.BEGIN} ASC"
            )?.use { cursor ->
                while (cursor.moveToNext() && results.size < 3) {
                    val title = cursor.getString(0)?.takeIf { it.isNotBlank() } ?: "Event"
                    val begin = cursor.getLong(1)
                    val allDay = cursor.getInt(2) == 1
                    val color = cursor.getInt(3)
                    val timeLabel = if (allDay) "All Day" else timeFmt.format(Date(begin))
                    val argb = if (color != 0) (color.toLong() or 0xFF000000L) else 0xFF0A84FFL
                    results += CalendarEventSummary(title = title, timeLabel = timeLabel, colorArgb = argb)
                }
            }
        }
        return results
    }

    companion object {
        fun formatStorageBytes(usedBytes: Long, totalBytes: Long): StorageState {
            val safeTotal = totalBytes.coerceAtLeast(1L)
            val safeUsed = usedBytes.coerceIn(0L, safeTotal)
            val gbDivisor = 1_000_000_000.0
            val totalGb = (safeTotal / gbDivisor).roundToInt().coerceAtLeast(1)
            val usedGb = (safeUsed / gbDivisor).roundToInt().coerceIn(0, totalGb)
            val fraction = (safeUsed.toFloat() / safeTotal.toFloat()).coerceIn(0f, 1f)
            return StorageState(usedGb = usedGb, totalGb = totalGb, usedFraction = fraction)
        }

        fun buildCalendarState(
            nowMillis: Long,
            locale: Locale = Locale.getDefault(),
            hasPermission: Boolean = false,
            upcomingEvents: List<CalendarEventSummary> = emptyList()
        ): CalendarState {
            val cal = Calendar.getInstance(locale).apply { timeInMillis = nowMillis }
            val today = cal.get(Calendar.DAY_OF_MONTH)
            val year = cal.get(Calendar.YEAR)

            val dayFmt = SimpleDateFormat("EEEE", locale)
            val monthFmt = SimpleDateFormat("MMMM", locale)
            val dayHeader = dayFmt.format(Date(nowMillis)).uppercase(locale)
            val monthHeader = monthFmt.format(Date(nowMillis)).uppercase(locale)

            val firstOfMonth = (cal.clone() as Calendar).apply {
                set(Calendar.DAY_OF_MONTH, 1)
            }
            // Sunday = 1 .. Saturday = 7 -> leading offset 0..6
            val leadingBlanks = (firstOfMonth.get(Calendar.DAY_OF_WEEK) - Calendar.SUNDAY + 7) % 7
            val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

            val cells = buildList {
                repeat(leadingBlanks) { add(CalendarDayCell(dayNumber = null)) }
                for (day in 1..maxDays) {
                    add(CalendarDayCell(dayNumber = day, isToday = day == today))
                }
            }

            return CalendarState(
                dayOfWeekHeader = dayHeader,
                dayOfMonth = today,
                monthHeader = monthHeader,
                year = year,
                gridCells = cells,
                hasPermission = hasPermission,
                upcomingEvents = upcomingEvents
            )
        }
    }
}
