/**
 * Procedural `OsSkinMode.RetroWin95` `2dp` crisp `Canvas` beveled chrome, `#008080` desktop teal,
 * `#C0C0C0` silver surfaces, and procedural geometric `Start` glyph (`ENG-EXP-REBUILD`, `INV-03`).
 *
 * Attribution:
 * - Jetpack Compose Foundation / UI Draw (`Modifier.drawWithContent`, `Canvas`) and Semantics:
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/jetpack/compose/graphics/draw/modifiers`).
 * - Conceptual 1990s beveled desktop windowing lineage rendered strictly via procedural `Canvas`
 *   strokes and bundled `DotGothic16` (`pixel.ttf`, `OFL-1.1`; `0` raster assets; `THIRD_PARTY_NOTICES.md` Section 4.3).
 */
package com.chronicsynergy.withorwithoutit.ui.expressive

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object Win95Palette {
    val DesktopTeal = Color(0xFF008080)
    val ChromeSilver = Color(0xFFC0C0C0)
    val HighlightWhite = Color(0xFFFFFFFF)
    val LightFace = Color(0xFFDFDFDF)
    val ShadowGrey = Color(0xFF808080)
    val OuterBlack = Color(0xFF000000)
    val ActiveTitleNavy = Color(0xFF000080)
    val InactiveTitleGrey = Color(0xFF808080)
    val TextBlack = Color(0xFF000000)
    val TextDisabledGrey = Color(0xFF555555)
    val InputWellWhite = Color(0xFFFFFFFF)
}

val Win95BevelSemanticsKey = SemanticsPropertyKey<Boolean>("Win95BevelActive")

/**
 * Draws crisp `2dp` classic 3D beveled borders via procedural `Canvas` (`drawWithContent`):
 * - Raised (`sunken = false`): `#FFFFFF` top/start outer + `#DFDFDF` inner; `#000000` bottom/end outer + `#808080` inner.
 * - Sunken (`sunken = true`): `#808080` top/start outer + `#000000` inner; `#FFFFFF` bottom/end outer + `#DFDFDF` inner.
 */
fun Modifier.win95BevelBorder(
    sunken: Boolean = false,
    bevelWidth: Dp = 2.dp,
    enabled: Boolean = true,
): Modifier {
    if (!enabled) return this
    return this
        .semantics {
            set(Win95BevelSemanticsKey, true)
        }
        .drawWithContent {
            drawContent()
            val totalPx = bevelWidth.toPx().coerceAtLeast(2f)
            val halfPx = (totalPx * 0.5f).coerceAtLeast(1f)
            val w = size.width
            val h = size.height
            if (w <= totalPx || h <= totalPx) return@drawWithContent

            val topStartOuter = if (sunken) Win95Palette.ShadowGrey else Win95Palette.HighlightWhite
            val topStartInner = if (sunken) Win95Palette.OuterBlack else Win95Palette.LightFace
            val bottomEndOuter = if (sunken) Win95Palette.HighlightWhite else Win95Palette.OuterBlack
            val bottomEndInner = if (sunken) Win95Palette.LightFace else Win95Palette.ShadowGrey

            // Outer top & left (`1dp`)
            drawRect(color = topStartOuter, topLeft = Offset.Zero, size = Size(w, halfPx))
            drawRect(color = topStartOuter, topLeft = Offset.Zero, size = Size(halfPx, h))

            // Inner top & left (`1dp`)
            drawRect(
                color = topStartInner,
                topLeft = Offset(halfPx, halfPx),
                size = Size((w - totalPx).coerceAtLeast(0f), halfPx),
            )
            drawRect(
                color = topStartInner,
                topLeft = Offset(halfPx, halfPx),
                size = Size(halfPx, (h - totalPx).coerceAtLeast(0f)),
            )

            // Inner bottom & right (`1dp`)
            drawRect(
                color = bottomEndInner,
                topLeft = Offset(halfPx, h - totalPx),
                size = Size((w - totalPx).coerceAtLeast(0f), halfPx),
            )
            drawRect(
                color = bottomEndInner,
                topLeft = Offset(w - totalPx, halfPx),
                size = Size(halfPx, (h - totalPx).coerceAtLeast(0f)),
            )

            // Outer bottom & right (`1dp`)
            drawRect(
                color = bottomEndOuter,
                topLeft = Offset(0f, h - halfPx),
                size = Size(w, halfPx),
            )
            drawRect(
                color = bottomEndOuter,
                topLeft = Offset(w - halfPx, 0f),
                size = Size(halfPx, h),
            )
        }
}

/**
 * Procedural `Canvas` 4-pane geometric emblem for the classic `RetroWin95` `Start` taskbar button (`0` raster art).
 */
@Composable
fun Win95FlagGlyph(
    modifier: Modifier = Modifier,
    sizeDp: Dp = 14.dp,
) {
    Canvas(modifier = modifier.size(sizeDp)) {
        if (size.minDimension <= 0f) return@Canvas
        val gap = (size.minDimension * 0.10f).coerceAtLeast(1f)
        val cellW = (size.width - gap * 3f) * 0.5f
        val cellH = (size.height - gap * 3f) * 0.5f
        drawRect(color = Color(0xFFD93829), topLeft = Offset(gap, gap), size = Size(cellW, cellH))
        drawRect(color = Color(0xFF2FA346), topLeft = Offset(gap * 2f + cellW, gap), size = Size(cellW, cellH))
        drawRect(color = Color(0xFF1F78D1), topLeft = Offset(gap, gap * 2f + cellH), size = Size(cellW, cellH))
        drawRect(color = Color(0xFFE5B526), topLeft = Offset(gap * 2f + cellW, gap * 2f + cellH), size = Size(cellW, cellH))
    }
}
