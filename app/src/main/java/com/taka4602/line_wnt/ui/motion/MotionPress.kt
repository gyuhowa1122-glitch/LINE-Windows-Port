package com.taka4602.line_wnt.ui.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** How far a surface sinks while held, unless a caller says otherwise. */
const val MotionPressedScale = 0.96f

/**
 * One press, as a number a drawing can read.
 *
 * Two animated values travel together and both are [Animatable], which is what
 * makes a press interruptible: pressing again, releasing early, or pressing one
 * control while another is still springing back all re-target from the value and
 * velocity already in flight instead of restarting from a fixed origin.
 *
 * [progress] is the shared driver the design calls for — the same 0..1 value
 * feeds scale, highlight, blur, shadow and corner radius, so those properties
 * cannot disagree about how far through the press is.  Nothing here is read
 * during composition by the primitives below (they read inside `graphicsLayer`),
 * so a press costs a layer invalidation rather than a recomposition.
 */
@Stable
class MotionPress internal constructor(
    private val scope: CoroutineScope,
    private val progressAnimation: Animatable<Float, AnimationVector1D>,
    private val scaleAnimation: Animatable<Float, AnimationVector1D>,
    private val pressedScale: Float,
) {

    /** 0 at rest, 1 fully pressed. */
    val progress: Float get() = progressAnimation.value

    /** The surface's current scale, [MotionPressedScale] while held. */
    val scale: Float get() = scaleAnimation.value

    internal fun press() = animate(to = 1f, scale = pressedScale, spec = Motion.interactive())

    /**
     * The release is deliberately *not* the press reversed: coming home rides
     * [Motion.resting] so the surface springs back with a breath of overshoot
     * instead of easing back down the press curve.
     */
    internal fun release() = animate(to = 0f, scale = 1f, spec = Motion.resting())

    private fun animate(to: Float, scale: Float, spec: androidx.compose.animation.core.FiniteAnimationSpec<Float>) {
        scope.launch {
            launch { progressAnimation.animateTo(to, spec) }
            launch { scaleAnimation.animateTo(scale, spec) }
        }
    }
}

/**
 * Press state for a surface this app draws itself.
 *
 * Pass [interactionSource] when the surface is a Material component that already
 * reports presses (`Button`, `IconButton`, a `clickable` with its own source);
 * leave it null for anything that only needs the numbers, in which case
 * [Modifier.motionPressObserver] supplies them from raw pointer events.
 */
@Composable
fun rememberMotionPress(
    interactionSource: MutableInteractionSource? = null,
    pressedScale: Float = MotionPressedScale,
): MotionPress {
    val scope = rememberCoroutineScope()
    val progress = remember { Animatable(0f) }
    val scale = remember { Animatable(1f) }
    val press = remember(scope, progress, scale, pressedScale) {
        MotionPress(scope, progress, scale, pressedScale)
    }

    if (interactionSource != null) {
        val isPressed by interactionSource.collectIsPressedAsState()
        LaunchedEffect(press, isPressed) {
            if (isPressed) press.press() else press.release()
        }
    }
    return press
}

/**
 * Watches presses without consuming them, so whatever is underneath still gets
 * its click.  Events are read on the *initial* pass, which arrives before a
 * child's `clickable` has a chance to take the down event for itself.
 */
fun Modifier.motionPressObserver(press: MotionPress, enabled: Boolean = true): Modifier {
    if (!enabled) return this
    return pointerInput(press) {
        awaitPointerEventScope {
            while (true) {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                press.press()
                var held = true
                while (held) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    held = event.changes.any { it.id == down.id && it.pressed }
                }
                press.release()
            }
        }
    }
}

/** The sinking half of a press.  Read at draw time, so no recomposition. */
fun Modifier.motionPressScale(press: MotionPress, enabled: Boolean = true): Modifier {
    if (!enabled) return this
    return graphicsLayer {
        val scale = press.scale
        scaleX = scale
        scaleY = scale
    }
}

/** [motionPressObserver] and [motionPressScale] together — the common case. */
fun Modifier.motionPress(press: MotionPress, enabled: Boolean = true): Modifier =
    motionPressObserver(press, enabled).motionPressScale(press, enabled)
