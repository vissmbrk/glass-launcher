package com.example.ui.icons

import androidx.annotation.DrawableRes
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource

/**
 * Renders an official SF Symbols glyph bundled from
 * https://github.com/andrewtavis/sf-symbols-online (white glyph renders in
 * res/drawable-nodpi, tinted here per instance). Used for small chrome icons
 * (paintbrush, search, mic, lock, …) where their exact shapes matter.
 * Large app-icon glyphs stay vectorised via [SfSymbols] so they stay crisp.
 */
@Composable
fun SfSymbolImage(
    @DrawableRes resId: Int,
    contentDescription: String?,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Icon(
        painter = painterResource(id = resId),
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier
    )
}
