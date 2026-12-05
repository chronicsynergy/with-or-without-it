/**
 * Shared-bounds transition modifier and spring-morphing capsule container (`ENG-EXP-REBUILD`,
 * `INV-05`) enforcing Spatial springs (`0.6f` fast / `0.8f` default) for geometry/bounds/scale and
 * draw-phase-only `120Hz` clock reads (`0` per-frame `@Composable` recompositions).
 *
 * Attribution:
 * - Jetpack Compose `SharedTransitionScope` / `sharedBounds` `@Composable Modifier` idiom:
 *   Copyright (C) The Android Open Source Project, Apache License 2.0
 *   (`https://developer.android.com/develop/ui/compose/animation/shared-elements`).
 */
package com.chronicsynergy.withorwithoutit.ui.expressive

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chronicsynergy.withorwithoutit.ui.theme.AppFontFamilies
import com.chronicsynergy.withorwithoutit.ui.theme.PhoneColors

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.expressiveSharedBounds(
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?,
    key: String,
    clipShape: Shape = RoundedCornerShape(20.dp),
): Modifier {
    if (sharedTransitionScope == null || animatedVisibilityScope == null) {
        return this
    }
    val tuning = LocalExpressiveTuning.current
    return with(sharedTransitionScope) {
        this@expressiveSharedBounds.sharedBounds(
            sharedContentState = rememberSharedContentState(key = key),
            animatedVisibilityScope = animatedVisibilityScope,
            boundsTransform = { _, _ -> ExpressiveMotionTokens.spatialBoundsSpring(tuning) },
            clipInOverlayDuringTransition = OverlayClip(clipShape),
        )
    }
}

@Composable
fun SpringMorphingCapsule(
    expanded: Boolean,
    onToggle: () -> Unit,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    expandedContent: (@Composable () -> Unit)? = null,
) {
    val tuning = LocalExpressiveTuning.current
    val cornerRadius by animateDpAsState(
        targetValue = if (expanded) 20.dp else 32.dp,
        animationSpec = ExpressiveMotionTokens.spatialFastSpring(tuning),
        label = "capsule_corner_radius",
    )
    val scaleState = animateFloatAsState(
        targetValue = if (expanded) 1.015f else 1.0f,
        animationSpec = ExpressiveMotionTokens.spatialFastSpring(tuning),
        label = "capsule_scale",
    )
    val vsyncState = rememberUncappedVsyncClock(active = true)
    val shape = RoundedCornerShape(cornerRadius)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                val s = scaleState.value
                scaleX = s
                scaleY = s
            }
            .luminousGradientBorder(
                shape = shape,
                angleDegreesProvider = { (vsyncState.value.elapsedSeconds * 54f) % 360f },
                borderWidth = if (expanded) 1.6.dp else 1.1.dp,
                glowWidth = if (expanded) 6.dp else 3.dp,
            )
            .clip(shape)
            .background(ExpressivePalette.GlassTint.copy(alpha = 0.88f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onToggle,
            )
            .animateContentSize(animationSpec = ExpressiveMotionTokens.spatialDefaultSpring(tuning))
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = PhoneColors.PrimaryInk,
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = PhoneColors.SecondaryInk,
                    fontFamily = AppFontFamilies.Mono,
                    fontSize = 10.sp,
                )
            }
            Text(
                text = if (expanded) "EXPANDED" else "COMPACT",
                color = ExpressivePalette.CyanGlow,
                fontFamily = AppFontFamilies.Mono,
                fontSize = 10.sp,
            )
        }

        if (expanded && expandedContent != null) {
            Spacer(modifier = Modifier.height(10.dp))
            expandedContent()
        }
    }
}
