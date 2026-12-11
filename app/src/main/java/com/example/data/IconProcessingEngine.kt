package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Shader
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.R
import com.example.model.WallpaperConfig
import com.example.model.WallpaperSource
import com.example.ui.glass.WallpaperPresets
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.min

@Immutable
data class ProcessedAppIcons(
    val fullColor: ImageBitmap,
    val darkAdapted: ImageBitmap,
    val foregroundMask: ImageBitmap
)

object IconProcessingEngine {

    private const val ICON_PX = 192

    fun processDrawable(drawable: Drawable): ProcessedAppIcons {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && drawable is AdaptiveIconDrawable) {
            return processAdaptiveDrawable(drawable)
        }
        return processLegacyDrawable(drawable)
    }

    @androidx.annotation.RequiresApi(Build.VERSION_CODES.O)
    private fun processAdaptiveDrawable(drawable: AdaptiveIconDrawable): ProcessedAppIcons {
        // Android AdaptiveIconDrawable places safe content in central 66/108 (~61%) of the 108dp canvas.
        // Expanding bounds by 18% outward crops the outer bleed so icons sit 100% edge-to-edge flush with their border.
        val inset = (ICON_PX * 0.22f).toInt()
        val fullBounds = Rect(-inset, -inset, ICON_PX + inset, ICON_PX + inset)

        // 1. Full color (background + foreground)
        val fullBmp = Bitmap.createBitmap(ICON_PX, ICON_PX, Bitmap.Config.ARGB_8888)
        val fullCanvas = Canvas(fullBmp)
        drawable.background?.let { bg ->
            bg.bounds = fullBounds
            bg.draw(fullCanvas)
        }
        drawable.foreground?.let { fg ->
            fg.bounds = fullBounds
            fg.draw(fullCanvas)
        }

        // 2. Extracted foreground symbol (alpha-preserved for Tinted / Clear Liquid Glass)
        val fgBmp = Bitmap.createBitmap(ICON_PX, ICON_PX, Bitmap.Config.ARGB_8888)
        val fgCanvas = Canvas(fgBmp)
        drawable.foreground?.let { fg ->
            fg.bounds = fullBounds
            fg.draw(fgCanvas)
        }

        // If foreground happens to be completely opaque (covers entire square), extract high-contrast silhouette
        val resolvedMask = if (hasMeaningfulTransparency(fgBmp)) {
            boostForegroundAlpha(fgBmp)
        } else {
            extractLuminanceSilhouette(fullBmp)
        }

        // 3. Dark Mode adapted (obsidian gradient backing + extracted foreground on top)
        val darkBmp = Bitmap.createBitmap(ICON_PX, ICON_PX, Bitmap.Config.ARGB_8888)
        val darkCanvas = Canvas(darkBmp)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, ICON_PX.toFloat(),
                0xFF232631.toInt(),
                0xFF12141B.toInt(),
                Shader.TileMode.CLAMP
            )
        }
        darkCanvas.drawRect(0f, 0f, ICON_PX.toFloat(), ICON_PX.toFloat(), bgPaint)

        if (hasMeaningfulTransparency(fgBmp)) {
            drawable.foreground?.let { fg ->
                fg.bounds = fullBounds
                fg.draw(darkCanvas)
            }
        } else {
            // Fallback: render toned-down full icon cleanly into dark obsidian backdrop
            val dimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                colorFilter = ColorMatrixColorFilter(
                    ColorMatrix(
                        floatArrayOf(
                            0.85f, 0f, 0f, 0f, -18f,
                            0f, 0.85f, 0f, 0f, -18f,
                            0f, 0f, 0.85f, 0f, -18f,
                            0f, 0f, 0f, 1f, 0f
                        )
                    )
                )
            }
            darkCanvas.drawBitmap(fullBmp, 0f, 0f, dimPaint)
        }

        return ProcessedAppIcons(
            fullColor = fullBmp.asImageBitmap(),
            darkAdapted = darkBmp.asImageBitmap(),
            foregroundMask = resolvedMask.asImageBitmap()
        )
    }

    private fun processLegacyDrawable(drawable: Drawable): ProcessedAppIcons {
        val rawBmp = if (drawable is BitmapDrawable && drawable.bitmap != null) {
            Bitmap.createScaledBitmap(drawable.bitmap, ICON_PX, ICON_PX, true)
        } else {
            Bitmap.createBitmap(ICON_PX, ICON_PX, Bitmap.Config.ARGB_8888).also { bmp ->
                val canvas = Canvas(bmp)
                drawable.setBounds(0, 0, ICON_PX, ICON_PX)
                drawable.draw(canvas)
            }
        }

        // Trim transparent outer borders so legacy icons fill edge-to-edge cleanly
        val cropped = cropTransparentMargin(rawBmp)

        val darkBmp = Bitmap.createBitmap(ICON_PX, ICON_PX, Bitmap.Config.ARGB_8888)
        val darkCanvas = Canvas(darkBmp)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, ICON_PX.toFloat(),
                0xFF222530.toInt(),
                0xFF111319.toInt(),
                Shader.TileMode.CLAMP
            )
        }
        darkCanvas.drawRect(0f, 0f, ICON_PX.toFloat(), ICON_PX.toFloat(), bgPaint)
        val fgFromLegacy = if (hasMeaningfulTransparency(cropped)) {
            cropped
        } else {
            extractLuminanceSilhouette(cropped)
        }
        darkCanvas.drawBitmap(
            if (hasMeaningfulTransparency(cropped)) cropped else invertLightBackground(cropped),
            0f,
            0f,
            null
        )

        return ProcessedAppIcons(
            fullColor = cropped.asImageBitmap(),
            darkAdapted = darkBmp.asImageBitmap(),
            foregroundMask = fgFromLegacy.asImageBitmap()
        )
    }

    private fun cropTransparentMargin(src: Bitmap): Bitmap {
        val w = src.width
        val h = src.height
        val pixels = IntArray(w * h)
        src.getPixels(pixels, 0, w, 0, 0, w, h)

        var left = w
        var top = h
        var right = -1
        var bottom = -1

        for (y in 0 until h step 2) {
            for (x in 0 until w step 2) {
                val alpha = (pixels[y * w + x] ushr 24) and 0xFF
                if (alpha > 20) {
                    left = min(left, x)
                    top = min(top, y)
                    right = max(right, x)
                    bottom = max(bottom, y)
                }
            }
        }

        if (right <= left || bottom <= top) return src
        val marginRatio = (left.toFloat() / w) + ((w - right).toFloat() / w)
        if (marginRatio < 0.06f) return src

        val cropW = (right - left + 1).coerceAtLeast(1)
        val cropH = (bottom - top + 1).coerceAtLeast(1)
        val cropped = Bitmap.createBitmap(src, left, top, cropW, cropH)
        return Bitmap.createScaledBitmap(cropped, ICON_PX, ICON_PX, true)
    }

    private fun hasMeaningfulTransparency(bmp: Bitmap): Boolean {
        val w = bmp.width
        val h = bmp.height
        val step = 6
        var transparentCount = 0
        var total = 0
        for (y in 0 until h step step) {
            for (x in 0 until w step step) {
                total++
                val a = (bmp.getPixel(x, y) ushr 24) and 0xFF
                if (a < 40) transparentCount++
            }
        }
        return total > 0 && (transparentCount.toFloat() / total) > 0.08f
    }

    private fun boostForegroundAlpha(fg: Bitmap): Bitmap {
        val w = fg.width
        val h = fg.height
        val pixels = IntArray(w * h)
        fg.getPixels(pixels, 0, w, 0, 0, w, h)
        for (i in pixels.indices) {
            val c = pixels[i]
            val a = (c ushr 24) and 0xFF
            if (a == 0) continue
            val r = (c ushr 16) and 0xFF
            val g = (c ushr 8) and 0xFF
            val b = c and 0xFF
            // Preserve subtle luminance variation inside pure white mask so details remain legible
            val lum = ((0.299f * r + 0.587f * g + 0.114f * b) * 0.45f + 140f)
                .toInt().coerceIn(130, 255)
            pixels[i] = (a shl 24) or (lum shl 16) or (lum shl 8) or lum
        }
        return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
    }

    private fun extractLuminanceSilhouette(src: Bitmap): Bitmap {
        val w = src.width
        val h = src.height
        val pixels = IntArray(w * h)
        src.getPixels(pixels, 0, w, 0, 0, w, h)
        // Sample border luminance to detect whether background is light or dark
        val edgePixel = pixels[2 * w + 2]
        val edgeLum = (0.299f * ((edgePixel ushr 16) and 0xFF) +
            0.587f * ((edgePixel ushr 8) and 0xFF) +
            0.114f * (edgePixel and 0xFF))
        val isLightBg = edgeLum > 175f

        for (i in pixels.indices) {
            val c = pixels[i]
            val a = (c ushr 24) and 0xFF
            val r = (c ushr 16) and 0xFF
            val g = (c ushr 8) and 0xFF
            val b = c and 0xFF
            val lum = 0.299f * r + 0.587f * g + 0.114f * b
            val outAlpha = if (isLightBg) {
                if (lum > 220f) 0 else ((255f - lum) * 1.15f).toInt().coerceIn(0, 255)
            } else {
                if (lum < 45f) 0 else (lum * 1.1f).toInt().coerceIn(0, 255)
            }
            val finalA = min(a, outAlpha)
            pixels[i] = (finalA shl 24) or 0x00FFFFFF
        }
        return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
    }

    private fun invertLightBackground(src: Bitmap): Bitmap {
        val w = src.width
        val h = src.height
        val pixels = IntArray(w * h)
        src.getPixels(pixels, 0, w, 0, 0, w, h)
        val corner = pixels[2 * w + 2]
        val cornerLum = (0.299f * ((corner ushr 16) and 0xFF) +
            0.587f * ((corner ushr 8) and 0xFF) +
            0.114f * (corner and 0xFF))
        if (cornerLum < 170f) return src

        for (i in pixels.indices) {
            val c = pixels[i]
            val a = (c ushr 24) and 0xFF
            val r = (c ushr 16) and 0xFF
            val g = (c ushr 8) and 0xFF
            val b = c and 0xFF
            val lum = 0.299f * r + 0.587f * g + 0.114f * b
            if (lum > 215f && max(max(r, g), b) - min(min(r, g), b) < 25) {
                pixels[i] = (a shl 24) or 0x00161922
            }
        }
        return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
    }

    suspend fun extractWallpaperAccentColor(
        context: Context,
        config: WallpaperConfig
    ): Long = withContext(Dispatchers.IO) {
        when (config.source) {
            WallpaperSource.SOLID_COLOR -> config.solidColorArgb
            WallpaperSource.GRADIENT -> {
                val palette = WallpaperPresets.gradients[
                    config.gradientIndex.coerceIn(0, WallpaperPresets.gradients.lastIndex)
                ]
                val c = palette.first()
                val argb = ((c.alpha * 255).toInt() shl 24) or
                    ((c.red * 255).toInt() shl 16) or
                    ((c.green * 255).toInt() shl 8) or
                    (c.blue * 255).toInt()
                argb.toLong() and 0xFFFFFFFFL
            }
            WallpaperSource.LIBRARY_DEFAULT -> {
                sampleDominantColorFromRes(context, R.drawable.img_wallpaper_default_1796914631320)
            }
            WallpaperSource.LIBRARY_AURORA -> {
                sampleDominantColorFromRes(context, R.drawable.img_wallpaper_aurora_1796914631029)
            }
            WallpaperSource.CUSTOM_PHOTO -> {
                val uriStr = config.customPhotoUri
                if (!uriStr.isNullOrBlank()) {
                    runCatching {
                        context.contentResolver.openInputStream(Uri.parse(uriStr))?.use { stream ->
                            val opts = BitmapFactory.Options().apply { inSampleSize = 16 }
                            val bmp = BitmapFactory.decodeStream(stream, null, opts)
                            if (bmp != null) {
                                val sampled = sampleVibrantColorFromBitmap(bmp)
                                bmp.recycle()
                                return@withContext sampled
                            }
                        }
                    }
                }
                0xFF5AC8FAL
            }
        }
    }

    private fun sampleDominantColorFromRes(context: Context, resId: Int): Long {
        val opts = BitmapFactory.Options().apply { inSampleSize = 16 }
        val bmp = BitmapFactory.decodeResource(context.resources, resId, opts) ?: return 0xFF5AC8FAL
        val result = sampleVibrantColorFromBitmap(bmp)
        bmp.recycle()
        return result
    }

    private fun sampleVibrantColorFromBitmap(bmp: Bitmap): Long {
        var bestColor = 0xFF5AC8FAL
        var bestScore = -1f
        val hsv = FloatArray(3)
        for (y in 0 until bmp.height step 4) {
            for (x in 0 until bmp.width step 4) {
                val pixel = bmp.getPixel(x, y)
                android.graphics.Color.colorToHSV(pixel, hsv)
                val sat = hsv[1]
                val valB = hsv[2]
                // Prefer colorful, bright, readable tones
                val score = sat * 2.2f + (if (valB in 0.35f..0.92f) 1f else 0.2f)
                if (score > bestScore) {
                    bestScore = score
                    hsv[1] = sat.coerceIn(0.45f, 0.92f)
                    hsv[2] = valB.coerceIn(0.58f, 0.96f)
                    bestColor = android.graphics.Color.HSVToColor(hsv).toLong() and 0xFFFFFFFFL
                }
            }
        }
        return bestColor
    }
}
