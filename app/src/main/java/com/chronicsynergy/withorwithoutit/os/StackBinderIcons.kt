/**
 * Procedural single-layer `<= 24dp` geometric `ImageVector` icon definitions for `Slot 03` (`STACK`)
 * (`INV-02`, `INV-03` zero-raster-art contract).
 *
 * Attribution:
 * - Jetpack Compose `androidx.compose.ui.graphics.vector.ImageVector` and `PathBuilder`:
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/reference/kotlin/androidx/compose/ui/graphics/vector/ImageVector`).
 */
package com.chronicsynergy.withorwithoutit.os

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.unit.dp

object StackBinderIcons {
    const val ICON_VIEWPORT_SIZE: Float = 24f
    const val BINDER_STROKE_WIDTH_DP: Float = 1.75f

    /**
     * Procedural `24dp` (`<= 24dp`) single-layer `2x2` binder-grid `ImageVector`
     * rendered strictly with a `1.75dp` stroke width and `0` raster assets.
     */
    val BinderGrid2x2: ImageVector by lazy {
        ImageVector.Builder(
            name = "StackBinderGrid2x2",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = ICON_VIEWPORT_SIZE,
            viewportHeight = ICON_VIEWPORT_SIZE,
        ).addPath(
            pathData = PathBuilder().apply {
                // Cell (0, 0)
                moveTo(3.25f, 3.25f)
                lineTo(10.75f, 3.25f)
                lineTo(10.75f, 10.75f)
                lineTo(3.25f, 10.75f)
                close()

                // Cell (1, 0)
                moveTo(13.25f, 3.25f)
                lineTo(20.75f, 3.25f)
                lineTo(20.75f, 10.75f)
                lineTo(13.25f, 10.75f)
                close()

                // Cell (0, 1)
                moveTo(3.25f, 13.25f)
                lineTo(10.75f, 13.25f)
                lineTo(10.75f, 20.75f)
                lineTo(3.25f, 20.75f)
                close()

                // Cell (1, 1)
                moveTo(13.25f, 13.25f)
                lineTo(20.75f, 13.25f)
                lineTo(20.75f, 20.75f)
                lineTo(13.25f, 20.75f)
                close()
            }.nodes,
            fill = null,
            stroke = SolidColor(Color.White),
            strokeLineWidth = BINDER_STROKE_WIDTH_DP,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ).build()
    }
}
