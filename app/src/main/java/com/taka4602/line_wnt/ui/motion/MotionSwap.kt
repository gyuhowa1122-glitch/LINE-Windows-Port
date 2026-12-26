package com.taka4602.line_wnt.ui.motion

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset

/**
 * Swaps between the two states of one small piece of UI — a spinner standing in
 * for an icon, a check replacing a label.
 *
 * A touch of direction, on top of the fade-and-scale: the outgoing state sinks
 * a couple of density pixels as it leaves and the incoming state rises the
 * same distance as it arrives, so the swap reads as a quick physical flip of
 * the same object rather than one picture dissolving into another.  The whole
 * thing runs on [MotionDuration.Swap] — short enough that a send button never
 * reads as thinking, where the general appearance curve would.
 *
 * `sizeTransform = null` because these swaps live inside fixed-size chrome (a
 * 48dp icon button, a list row slot); letting the container animate between the
 * two sizes would make whole rows jump.
 *
 * Interruption is inherited from `AnimatedContent`: flipping back mid-swap
 * re-targets both children from wherever they are, so rapid tapping thrashes
 * the state without ever snapping.
 */
@Composable
fun <T> MotionSwap(
    target: T,
    modifier: Modifier = Modifier,
    label: String = "motionSwap",
    content: @Composable AnimatedContentScope.(T) -> Unit,
) {
    val swapIn = tween<Float>(MotionDuration.Swap, easing = MotionEasing.decelerate)
    val swapOut = tween<Float>(MotionDuration.Swap, easing = MotionEasing.accelerate)
    val swapInOffset = tween<IntOffset>(MotionDuration.Swap, easing = MotionEasing.decelerate)
    val swapOutOffset = tween<IntOffset>(MotionDuration.Swap, easing = MotionEasing.accelerate)
    AnimatedContent(
        targetState = target,
        transitionSpec = {
            ContentTransform(
                targetContentEnter = fadeIn(swapIn) +
                    scaleIn(initialScale = 0.6f, animationSpec = swapIn) +
                    slideInVertically(swapInOffset) { it / 14 },
                initialContentExit = fadeOut(swapOut) +
                    scaleOut(targetScale = 0.6f, animationSpec = swapOut) +
                    slideOutVertically(swapOutOffset) { -(it / 14) },
                targetContentZIndex = 1f,
                sizeTransform = null,
            )
        },
        label = label,
        modifier = modifier,
        content = content,
    )
}
