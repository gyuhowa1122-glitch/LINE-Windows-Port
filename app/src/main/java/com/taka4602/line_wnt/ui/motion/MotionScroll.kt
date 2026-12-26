package com.taka4602.line_wnt.ui.motion

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp

/**
 * How far the content under a floating surface has moved away from rest, as
 * 0..1 for that surface to react to.
 *
 * This is the "scroll-linked" half of the motion system.  A bar that simply
 * floats never acknowledges the list it covers; one that compresses a little and
 * lifts off the edge while content is moving underneath reads as part of the
 * same scene.  The value is deliberately *positional* rather than velocity
 * based: velocity would make the shape flicker with flings and settle unevenly,
 * while "has the list left the top" is a state the eye can follow.
 *
 * Returned as a lambda because the caller reads it inside `graphicsLayer` /
 * draw-phase lambdas: scrolling then invalidates a layer instead of
 * recomposing the bar on every frame.
 *
 * Timed on a [Motion.surface] spring, so the reaction both follows the scroll
 * smoothly and is interruptible by the next flick.
 */
@Composable
fun rememberScrollReaction(
    state: LazyListState,
    threshold: Dp = 16.dp,
): () -> Float {
    val thresholdPx = with(LocalDensity.current) { threshold.toPx() }
    val target by remember(state, thresholdPx) {
        derivedStateOf {
            when {
                // Past the first item there is nothing left to interpolate: the
                // list is unambiguously scrolled.
                state.firstVisibleItemIndex > 0 -> 1f
                // Before that, the first item's own offset is the progress —
                // which is what keeps the reaction continuous with the finger
                // instead of snapping on at the first pixel.
                thresholdPx > 0f -> (state.firstVisibleItemScrollOffset / thresholdPx).coerceIn(0f, 1f)
                else -> 0f
            }
        }
    }
    return scrollReaction(target)
}

/** The same reaction for a plain [androidx.compose.foundation.verticalScroll] column. */
@Composable
fun rememberScrollReaction(
    state: ScrollState,
    threshold: Dp = 16.dp,
): () -> Float {
    val thresholdPx = with(LocalDensity.current) { threshold.toPx() }
    val target by remember(state, thresholdPx) {
        derivedStateOf {
            if (thresholdPx > 0f) (state.value / thresholdPx).coerceIn(0f, 1f) else 0f
        }
    }
    return scrollReaction(target)
}

@Composable
private fun scrollReaction(target: Float): () -> Float {
    val animated: State<Float> = animateFloatAsState(
        targetValue = target,
        animationSpec = Motion.surface(),
        label = "scrollReaction",
    )
    // The state object is stable, so the lambda is created once and stays a
    // draw-phase read for the lifetime of the surface.
    return remember(animated) { { animated.value } }
}

/**
 * The placement spec for `Modifier.animateItem` on a list that may be scrolling.
 *
 * At rest this is the library's own default spring, so rows that arrive or make
 * room for an arriving message shift with the authored weight — unchanged from
 * the plain `animateItem()`.
 *
 * While the list is moving, it is a [snap]: a placement animation running under
 * a fling makes every affected row animate on the same frames the scroll needs,
 * which is exactly the stutter this replaces.  The snap lets a row that lands
 * mid-scroll simply be where it belongs.  The fade-in/out specs of `animateItem`
 * are left alone, so a new message still arrives softly.
 *
 * [LazyListState.isScrollInProgress] is read here, in the caller's composition,
 * so a scroll start or stop recomposes the list once — two recompositions per
 * gesture instead of per-frame layout work.
 */
@Composable
fun rememberItemPlacement(state: LazyListState): FiniteAnimationSpec<IntOffset> =
    if (state.isScrollInProgress) {
        snap()
    } else {
        RestingPlacement
    }

/** The default `animateItem` placement spring, spelled out so rest is unchanged. */
private val RestingPlacement: FiniteAnimationSpec<IntOffset> =
    spring(stiffness = Spring.StiffnessMediumLow)
