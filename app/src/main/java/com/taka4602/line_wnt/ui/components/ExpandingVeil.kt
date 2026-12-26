package com.taka4602.line_wnt.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import kotlin.math.roundToInt

/**
 * Tap-origin expanding panel — the assist that carries a list tap into the chat.
 *
 * A plain surface that starts as the tapped row's own rectangle and grows,
 * pivoted on the row's centre, until it covers the container.  It is the
 * *assist* of the push rather than the push itself: the room arrives on its own
 * scale-and-fade (see `SeekablePanes` in AppRoot), and this panel is what makes
 * that arrival read as coming *out of the row that was tapped* instead of
 * appearing in the middle of the screen.  Two consequences of being the assist:
 *
 *  - It spends its first frames in the row's own colour, so the growth is
 *    invisible against the row it covers and only becomes a surface of its own
 *    as it spreads out into the room's background.
 *  - It dissolves over its last stretch instead of blanketing the screen until
 *    the expansion ends, which is what lets the room's own arrival show through
 *    it.  A panel that stayed opaque to the end would be a cut, not a hand-off.
 *
 * Deliberately *not* glass: this layer sits above the room's background while
 * the room is still arriving, and sampling a moving glass surface over a
 * moving room is exactly the kind of feedback loop Prismal's layer docs warn
 * about.  One flat box, one clip, one cheap shadow — the glass keeps living
 * inside the room, untouched.
 *
 * [expansion] is 0 at the tapped row, 1 at full coverage, driven by an
 * [Animatable] on the pane transition's own spec (see `PANE_MOTION`), so the
 * panel and the room are two properties of one event rather than two animations
 * that happen to overlap.  A second tap re-targets from wherever the first one
 * got to instead of restarting.
 *
 * @param origin the tapped row's bounds in the container's coordinates, or null
 *   for entry paths with no tap (two-pane, notification) where the veil stays off.
 * @param containerSize the box this veil must end up covering, in pixels.
 * @param rowColor the tapped row's own surface — the panel's colour on its first
 *   frame, which is what keeps the start of the growth invisible against the row.
 * @param roomColor the room's background — what the panel has turned into by the
 *   time it reaches full coverage.
 */
@Composable
fun ExpandingVeil(
    origin: Rect?,
    expansion: () -> Float,
    containerSize: IntSize,
    rowColor: Color,
    roomColor: Color,
    modifier: Modifier = Modifier,
    maxCorner: Dp = 28.dp,
) {
    if (origin == null || containerSize.width <= 0 || containerSize.height <= 0) return
    val density = LocalDensity.current

    // Laid out exactly on the tapped row; all movement happens in the layer,
    // pivoted on the layer's own centre — which is the row's centre, so the
    // growth reads as starting from the tap.
    val originW = origin.width.coerceAtLeast(1f)
    val originH = origin.height.coerceAtLeast(1f)

    // Scale needed, grown about its own centre, to cover the container in both
    // dimensions.  Using the diagonal alone can leave gaps when the tapped row is
    // very wide and short (or very tall and narrow), so scale to the larger of the
    // two per-dimension ratios, then add a small margin so no sliver of list
    // peeks through.
    val coverRatioX = (containerSize.width.toFloat() / originW).coerceAtLeast(1f)
    val coverRatioY = (containerSize.height.toFloat() / originH).coerceAtLeast(1f)
    val coverScale = maxOf(coverRatioX, coverRatioY) * 1.05f

    // At full scale the layer's centre must sit on the container's centre.
    val shiftX = containerSize.width / 2f - origin.center.x
    val shiftY = containerSize.height / 2f - origin.center.y

    // Everything reads `expansion()` inside its own draw/layer lambda, so a
    // changing progress invalidates only the draw phase of this one box — no
    // recomposition anywhere on the transition's critical path.  (Reading the
    // progress as a Float parameter instead would recompose this whole subtree
    // — and its caller — every frame of the push, which is exactly the kind of
    // per-frame composition churn that reads on screen as a stutter.)
    Box(modifier.fillMaxSize()) {
        Box(
            Modifier
                .offset {
                    IntOffset(origin.left.roundToInt(), origin.top.roundToInt())
                }
                .size(
                    with(density) { originW.toDp() },
                    with(density) { originH.toDp() },
                )
                .graphicsLayer {
                    val e = expansion().coerceIn(0f, 1f)
                    val scale = lerp(1f, coverScale, e)
                    scaleX = scale
                    scaleY = scale
                    translationX = shiftX * e
                    translationY = shiftY * e
                    // The assist dissolves over its last stretch, so the room's
                    // own scale-and-fade arrives *through* the panel rather than
                    // being uncovered when the panel is dropped.
                    alpha = ((1f - e) / VEIL_FADE_TAIL).coerceIn(0f, 1f)
                    shape = RoundedCornerShape(maxCorner * (1f - e))
                    clip = true
                }
                .drawBehind {
                    // The panel's face walks from the row's surface to the
                    // room's, lerped in the draw phase too.
                    drawRect(lerpColor(rowColor, roomColor, expansion().coerceIn(0f, 1f)))
                },
        )
    }
}

/**
 * How much of the expansion the panel spends dissolving into the room, as a
 * fraction of the whole.  It is fully opaque until this much is left, so the
 * growth reads as a surface first and as a hand-off second.
 */
private const val VEIL_FADE_TAIL = 0.45f

/** The spring an expansion travels on — soft arrival, no bounce. */
fun expansionSpring() = spring<Float>(
    dampingRatio = 0.9f,
    stiffness = Spring.StiffnessMediumLow,
)

/** Expansion progress that survives re-taps: one Animatable per transition. */
@Composable
fun rememberExpansion(): Animatable<Float, androidx.compose.animation.core.AnimationVector1D> =
    remember { Animatable(0f) }
