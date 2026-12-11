package com.example.ui.icons

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R

/**
 * Bundled iOS-style icon pack (WebP 256px in drawable-nodpi, prefixed ios_/iosx_).
 *
 * - Catalog entries (ios_*) are full-colour opaque iOS app icons: rendered cropped
 *   edge-to-edge and clipped to the tile squircle.
 * - Extra entries (iosx_*) are transparent brand glyphs: rendered either as a white
 *   silhouette on their brand background ([whiteGlyph] = true), or in their original
 *   colours over a contrasting background.
 *
 * Only used for full-colour modes (Default/Dark/Bubble). Clear/Tinted keep using the
 * glyph-mask glass machinery, matching iOS 26 clear icons.
 */
data class IosPackEntry(
    @DrawableRes val resId: Int,
    val isExtra: Boolean = false,
    val bgTop: Color = Color.Transparent,
    val bgBottom: Color = Color.Transparent,
    val whiteGlyph: Boolean = false
)

object IosIconPack {

    private fun catalog(@DrawableRes resId: Int) = IosPackEntry(resId = resId)

    private fun extra(
        @DrawableRes resId: Int,
        bgTop: Long,
        bgBottom: Long,
        whiteGlyph: Boolean
    ) = IosPackEntry(
        resId = resId,
        isExtra = true,
        bgTop = Color(bgTop),
        bgBottom = Color(bgBottom),
        whiteGlyph = whiteGlyph
    )

    fun resolve(packageName: String, label: String): IosPackEntry? {
        val text = "$packageName $label".lowercase()
        fun has(vararg keys: String) = keys.any { text.contains(it) }

        return when {
            // ── Brand extras first (transparent glyphs) ──
            has("whatsapp") -> extra(R.drawable.iosx_whatsapp, 0xFF25D366, 0xFF128C7E, whiteGlyph = true)
            has("instagram") -> extra(R.drawable.iosx_instagram, 0xFF833AB4, 0xFFF77737, whiteGlyph = true)
            has("telegram") -> extra(R.drawable.iosx_telegram, 0xFF37AEE2, 0xFF1E96C8, whiteGlyph = true)
            has("discord") -> extra(R.drawable.iosx_discord, 0xFF5865F2, 0xFF4752C4, whiteGlyph = true)
            has("tiktok", "tik tok") -> extra(R.drawable.iosx_tiktok, 0xFF161823, 0xFF161823, whiteGlyph = true)
            has("twitter") || text == "x" || label.equals("X", ignoreCase = true) ->
                extra(R.drawable.iosx_x, 0xFF000000, 0xFF000000, whiteGlyph = true)
            has("spotify") -> extra(R.drawable.iosx_spotify, 0xFF191414, 0xFF191414, whiteGlyph = false)
            has("facebook", "meta ai") -> extra(R.drawable.iosx_facebook, 0xFFFFFFFF, 0xFFFFFFFF, whiteGlyph = false)
            has("gmail") -> extra(R.drawable.iosx_gmail, 0xFFFFFFFF, 0xFFFFFFFF, whiteGlyph = false)
            has("youtube") -> extra(R.drawable.iosx_youtube, 0xFFFFFFFF, 0xFFFFFFFF, whiteGlyph = false)
            has("netflix") -> extra(R.drawable.iosx_netflix, 0xFF000000, 0xFF000000, whiteGlyph = false)
            has("notion") -> extra(R.drawable.iosx_notion, 0xFFFFFFFF, 0xFFFFFFFF, whiteGlyph = false)
            has("zoom") -> extra(R.drawable.iosx_zoom, 0xFF2D8CFF, 0xFF0B5CFF, whiteGlyph = true)
            has("chrome") -> extra(R.drawable.iosx_chrome, 0xFFFFFFFF, 0xFFFFFFFF, whiteGlyph = false)

            // ── Apple catalog icons ──
            has("safari", "browser") -> catalog(R.drawable.ios_safari)
            has("camera") -> catalog(R.drawable.ios_camera)
            has("photo", "gallery", "galeri") -> catalog(R.drawable.ios_photos)
            has("setting", "pengaturan") -> catalog(R.drawable.ios_settings)
            has("clock", "alarm", "jam") -> catalog(R.drawable.ios_clock)
            has("dialer", "phone", "telepon") -> catalog(R.drawable.ios_phone)
            has("messaging", "messages", "pesan", "whatsapp") -> catalog(R.drawable.ios_messages)
            has("facetime") -> catalog(R.drawable.ios_facetime)
            has("mail", "email", "surat") -> catalog(R.drawable.ios_mail)
            has("music", "musik", "apple music") -> catalog(R.drawable.ios_music)
            has("files", "berkas", "file manager") -> catalog(R.drawable.ios_files)
            has("maps", "peta", "map") -> catalog(R.drawable.ios_maps)
            has("compass", "kompas") -> catalog(R.drawable.ios_compass)
            has("calculator", "kalkulator") -> catalog(R.drawable.ios_calculator)
            has("calendar", "kalender") -> catalog(R.drawable.ios_calendar)
            has("weather", "cuaca") -> catalog(R.drawable.ios_weather)
            has("notes", "note", "catatan") -> catalog(R.drawable.ios_notes)
            has("reminder", "pengingat") -> catalog(R.drawable.ios_reminders)
            has("contacts", "kontak") -> catalog(R.drawable.ios_contacts)
            has("books", "buku") -> catalog(R.drawable.ios_books)
            has("health", "kesehatan") -> catalog(R.drawable.ios_health)
            has("wallet", "dompet") -> catalog(R.drawable.ios_wallet)
            has("stocks", "saham") -> catalog(R.drawable.ios_stocks)
            has("news", "berita") -> catalog(R.drawable.ios_news)
            has("podcast") -> catalog(R.drawable.ios_podcasts)
            has("voice memo", "recorder", "depend", "perekam") -> catalog(R.drawable.ios_voicememos)
            has("find my", "findmy") -> catalog(R.drawable.ios_findmy)
            has("tips") -> catalog(R.drawable.ios_tips)
            has("app store", "appstore") -> catalog(R.drawable.ios_appstore)
            has("apple store") -> catalog(R.drawable.ios_applestore)
            has("apple tv", "appletv") -> catalog(R.drawable.ios_appletv)
            has("home", "beranda") -> catalog(R.drawable.ios_home)
            has("measure", "pengukur") -> catalog(R.drawable.ios_measure)
            has("airdrop") -> catalog(R.drawable.ios_airdrop)
            has("keynote") -> catalog(R.drawable.ios_keynote)
            has("pages") -> catalog(R.drawable.ios_pages)
            has("numbers") -> catalog(R.drawable.ios_numbers)
            has("clips") -> catalog(R.drawable.ios_clips)
            has("imovie") -> catalog(R.drawable.ios_imovie)
            has("testflight") -> catalog(R.drawable.ios_testflight)
            has("swift playground") -> catalog(R.drawable.ios_swiftplaygrounds)
            has("itunes store", "itunes") -> catalog(R.drawable.ios_itunesstore)
            has("classroom") -> catalog(R.drawable.ios_classroom)
            has("schoolwork") -> catalog(R.drawable.ios_schoolwork)
            has("support") -> catalog(R.drawable.ios_support)
            has("connect") -> catalog(R.drawable.ios_connect)
            has("activity") -> catalog(R.drawable.ios_activity)
            has("air port", "airport") -> catalog(R.drawable.ios_airport)
            has("indoor") -> catalog(R.drawable.ios_indoorsurvey)
            has("logic remote") -> catalog(R.drawable.ios_logicremote)
            has("music memos") -> catalog(R.drawable.ios_musicmemos)
            has("reality composer") -> catalog(R.drawable.ios_realitycomposer)
            has("remote") -> catalog(R.drawable.ios_remote)
            has("trailer") -> catalog(R.drawable.ios_trailers)
            has("video", "videos") -> catalog(R.drawable.ios_videos)
            has("beddit") -> catalog(R.drawable.ios_beddit)
            has("beatsby") -> catalog(R.drawable.ios_beatspill)
            else -> null
        }
    }
}
