package com.example.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class IosSystemIconSpec(
    val symbol: ImageVector,
    val bgTop: Color,
    val bgBottom: Color,
    val symbolTint: Color = Color.White
)

object IosAppSymbolMapper {
    /**
     * Only apps whose Android icon would look wrong on an iOS-style home screen get a
     * system-symbol redraw (with proper iOS icon colours). Everything else keeps its
     * real full-colour icon — WhatsApp, ZArchiver, Instagram, Spotify, Photos/Gallery
     * already match the PDF design in their native form.
     */
    fun resolveSystemSymbol(packageName: String, label: String): IosSystemIconSpec? {
        val text = "$packageName $label".lowercase()
        // Native icons that already match the PDF and would otherwise be caught by a
        // redraw branch below (WhatsApp/Messages, Spotify/Music, YouTube Music/Music).
        if (text.contains("whatsapp") || text.contains("spotify") || text.contains("youtube")) {
            return null
        }
        return when {
            // iOS Camera: pale grey glass, dark lens glyph.
            text.contains("camera") -> IosSystemIconSpec(
                symbol = SfSymbols.CameraFill,
                bgTop = Color(0xFFF4F4F8),
                bgBottom = Color(0xFFD9D9E0),
                symbolTint = Color(0xFF2C2C2E)
            )
            // iOS Safari: white squircle, blue compass.
            text.contains("chrome") || text.contains("browser") || text.contains("safari") -> IosSystemIconSpec(
                symbol = SfSymbols.SafariCompass,
                bgTop = Color(0xFFFFFFFF),
                bgBottom = Color(0xFFE6EDF7),
                symbolTint = Color(0xFF0A84FF)
            )
            // iMessage-style green bubble for stock messaging apps.
            text.contains("messaging") || text.contains("messages") || text.contains("sms") -> IosSystemIconSpec(
                symbol = SfSymbols.MessageFill,
                bgTop = Color(0xFF5BD96C),
                bgBottom = Color(0xFF1DB954)
            )
            // iOS Phone: green gradient, white handset.
            text.contains("dialer") || text.contains("phone") -> IosSystemIconSpec(
                symbol = SfSymbols.PhoneFill,
                bgTop = Color(0xFF3ECF5F),
                bgBottom = Color(0xFF24A94A)
            )
            // iOS Settings: mid greys, light gear.
            text.contains("settings") -> IosSystemIconSpec(
                symbol = SfSymbols.GearshapeFill,
                bgTop = Color(0xFF9A9AA0),
                bgBottom = Color(0xFF636366),
                symbolTint = Color(0xFFF2F2F7)
            )
            // Apple Music-style pink/red gradient, white note.
            text.contains("music") || text.contains("audio") -> IosSystemIconSpec(
                symbol = SfSymbols.MusicNote,
                bgTop = Color(0xFFFC7283),
                bgBottom = Color(0xFFFA2D48)
            )
            // iOS Clock: white face, near-black dial.
            text.contains("clock") || text.contains("alarm") -> IosSystemIconSpec(
                symbol = SfSymbols.ClockFill,
                bgTop = Color(0xFFFFFFFF),
                bgBottom = Color(0xFFF2F2F7),
                symbolTint = Color(0xFF1C1C1E)
            )
            // iOS Files: white, blue folder.
            text.contains("files") || text.contains("document") -> IosSystemIconSpec(
                symbol = SfSymbols.FolderFill,
                bgTop = Color(0xFFFFFFFF),
                bgBottom = Color(0xFFEAF3FF),
                symbolTint = Color(0xFF0A84FF)
            )
            text.contains("weather") -> IosSystemIconSpec(
                symbol = SfSymbols.SunMaxFill,
                bgTop = Color(0xFF3E8FE0),
                bgBottom = Color(0xFF1D4ED8)
            )
            else -> null
        }
    }
}
