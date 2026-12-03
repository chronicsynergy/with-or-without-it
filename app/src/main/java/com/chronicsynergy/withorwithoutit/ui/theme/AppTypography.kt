package com.chronicsynergy.withorwithoutit.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.chronicsynergy.withorwithoutit.R

object AppFontFamilies {
    val Serif: FontFamily = runCatching {
        FontFamily(Font(R.font.serif, FontWeight.Normal))
    }.getOrDefault(FontFamily.Serif)

    val Sans: FontFamily = runCatching {
        FontFamily(Font(R.font.sans, FontWeight.Normal))
    }.getOrDefault(FontFamily.SansSerif)

    val Mono: FontFamily = runCatching {
        FontFamily(Font(R.font.mono, FontWeight.Normal))
    }.getOrDefault(FontFamily.Monospace)

    val Pixel: FontFamily = runCatching {
        FontFamily(Font(R.font.pixel, FontWeight.Normal))
    }.getOrDefault(FontFamily.Monospace)

    val Handwritten: FontFamily = runCatching {
        FontFamily(Font(R.font.handwritten, FontWeight.Normal))
    }.getOrDefault(FontFamily.Cursive)

    fun forScriptFontKey(fontKey: String?): FontFamily = when (fontKey?.lowercase()) {
        "serif" -> Serif
        "sans" -> Sans
        "mono" -> Mono
        "pixel" -> Pixel
        "handwritten" -> Handwritten
        else -> Sans
    }
}
