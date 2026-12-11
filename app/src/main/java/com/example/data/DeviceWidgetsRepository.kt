package com.example.data

import android.Manifest
import android.app.AlarmManager
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.ContextCompat
import com.example.model.AlarmState
import com.example.model.NowPlayingState
import com.example.model.SunTimesState
import kotlinx.coroutines.flow.MutableStateFlow
import java.text.DateFormat
import java.util.Calendar
import java.util.Date
import java.util.TimeZone
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

/** Tick flow the notification listener bumps so the UI re-reads the media session. */
object NowPlayingRefresh {
    val tick = MutableStateFlow(0)
    fun request() {
        tick.value++
    }
}

/** Currently attached media controller so widget buttons can drive playback. */
object NowPlayingControl {
    @Volatile
    var controller: MediaController? = null

    fun playPause() {
        val c = controller ?: return
        runCatching {
            if (c.playbackState?.state == PlaybackState.STATE_PLAYING) {
                c.transportControls.pause()
            } else {
                c.transportControls.play()
            }
        }
        NowPlayingRefresh.request()
    }

    fun skipNext() {
        runCatching { controller?.transportControls?.skipToNext() }
        NowPlayingRefresh.request()
    }

    fun skipPrevious() {
        runCatching { controller?.transportControls?.skipToPrevious() }
        NowPlayingRefresh.request()
    }
}

/**
 * Declared in the manifest so MediaSessionManager can vend active sessions when the
 * user grants Notification access. It only observes media sessions — it never reads
 * or stores notification content.
 */
class GlassNotificationListenerService : NotificationListenerService() {
    override fun onListenerConnected() {
        super.onListenerConnected()
        NowPlayingRefresh.request()
    }
}

class DeviceWidgetsRepository(private val context: Context) {

    fun readNextAlarm(): AlarmState {
        return try {
            val alarmManager = context.getSystemService(AlarmManager::class.java)
            val info = alarmManager?.nextAlarmClock
            val trigger = info?.triggerTime
            if (trigger != null && trigger > 0L) {
                val formatted = DateFormat.getTimeInstance(DateFormat.SHORT).format(Date(trigger))
                AlarmState(nextAlarmTimeMillis = trigger, nextAlarmLabel = formatted)
            } else {
                AlarmState()
            }
        } catch (e: Exception) {
            AlarmState()
        }
    }

    fun readSunTimes(): SunTimesState {
        val hasPermission =
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED
        if (!hasPermission) {
            return SunTimesState(hasLocationPermission = false, hasLocationFix = false)
        }
        val location = try {
            val lm = context.getSystemService(LocationManager::class.java)
            listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
                .firstNotNullOfOrNull { provider ->
                    runCatching { lm?.getLastKnownLocation(provider) }.getOrNull()
                }
        } catch (e: Exception) {
            null
        }
        if (location == null) {
            return SunTimesState(hasLocationPermission = true, hasLocationFix = false)
        }
        val now = Calendar.getInstance(TimeZone.getDefault())
        return SunTimesState(
            sunriseTimeMillis = sunTimeMillis(now, location.latitude, location.longitude, isSunrise = true),
            sunsetTimeMillis = sunTimeMillis(now, location.latitude, location.longitude, isSunrise = false),
            hasLocationPermission = true,
            hasLocationFix = true
        )
    }

    fun readNowPlaying(): NowPlayingState {
        return try {
            val manager = context.getSystemService(MediaSessionManager::class.java)
                ?: return NowPlayingState()
            val listener = ComponentName(context, GlassNotificationListenerService::class.java)
            val sessions = manager.getActiveSessions(listener)
            val controller = sessions.firstOrNull()
            if (controller == null) {
                NowPlayingControl.controller = null
                return NowPlayingState()
            }
            if (NowPlayingControl.controller !== controller) {
                NowPlayingControl.controller = controller
                runCatching {
                    controller.registerCallback(object : MediaController.Callback() {
                        override fun onMetadataChanged(metadata: MediaMetadata?) {
                            NowPlayingRefresh.request()
                        }

                        override fun onPlaybackStateChanged(state: PlaybackState?) {
                            NowPlayingRefresh.request()
                        }
                    })
                }
            }
            val metadata = controller.metadata
            val artwork = metadata?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
                ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)
            NowPlayingState(
                title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE),
                artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)
                    ?: metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST),
                isPlaying = controller.playbackState?.state == PlaybackState.STATE_PLAYING ||
                    controller.playbackState?.state == PlaybackState.STATE_BUFFERING,
                hasSession = true,
                artwork = artwork?.asImageBitmap()
            )
        } catch (e: Exception) {
            // Not a notification listener (yet) or no media access — empty state.
            NowPlayingState()
        }
    }

    /** NOAA solar calculation (Almanac for Computers algorithm). Returns epoch millis or null at polar day/night. */
    private fun sunTimeMillis(date: Calendar, lat: Double, lng: Double, isSunrise: Boolean): Long? {
        val dayOfYear = date.get(Calendar.DAY_OF_YEAR).toDouble()
        val lngHour = lng / 15.0
        val t = if (isSunrise) dayOfYear + ((6.0 - lngHour) / 24.0) else dayOfYear + ((18.0 - lngHour) / 24.0)

        val m = (0.9856 * t) - 3.289
        var l = m + (1.916 * sin(Math.toRadians(m))) + (0.020 * sin(Math.toRadians(2 * m))) + 282.634
        l = normalize360(l)

        var ra = Math.toDegrees(kotlin.math.atan(0.91764 * tan(Math.toRadians(l))))
        ra = normalize360(ra)
        val raDiff = l - ra
        if (raDiff > 180.0) ra += 360.0 else if (raDiff < -180.0) ra -= 360.0
        ra /= 15.0

        val sinDec = 0.39782 * sin(Math.toRadians(l))
        val cosDec = cos(asin(sinDec))
        val cosH = (cos(Math.toRadians(90.833)) - (sinDec * sin(Math.toRadians(lat)))) /
            (cosDec * cos(Math.toRadians(lat)))
        if (cosH > 1.0 || cosH < -1.0) return null // polar night / midnight sun

        var h = if (isSunrise) 360.0 - Math.toDegrees(acos(cosH)) else Math.toDegrees(acos(cosH))
        h /= 15.0

        val localT = h + ra - (0.06571 * t) - 6.622
        var ut = localT - lngHour
        ut %= 24.0
        if (ut < 0) ut += 24.0

        val result = (date.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, ut.toInt())
            set(Calendar.MINUTE, ((ut - ut.toInt()) * 60).roundToInt())
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return result.timeInMillis
    }

    private fun normalize360(v: Double): Double {
        var r = v % 360.0
        if (r < 0) r += 360.0
        return r
    }
}
