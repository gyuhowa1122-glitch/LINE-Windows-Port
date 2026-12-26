package com.taka4602.line_wnt.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The simplest possible edge fade: a fixed semi-transparent gradient laid
 * *over* the top of a scroll container, dissolving to fully transparent by its
 * lower edge.  Content scrolling under it thins out into the app bar and the
 * list background instead of being cut by a hard boundary.
 *
 * It is an overlay, not a mask: nothing is recorded, blurred, re-measured, or
 * re-laid out, and the scroll container's own layout and clip are untouched.
 * That is what keeps it cheap — a single gradient rect per frame — and what
 * keeps it out of the coordinate and clipping problems the layered version
 * ran into.  True local blur of the content is deliberately out of scope; this
 * is the visual effect only.
 *
 * Put it last in the same Box as the scroll content, aligned to the top.
 *
 * @param color the surface the content should dissolve into — the app bar's
 *   container colour, so the fade and the bar read as one continuous surface.
 */
@Composable
fun TopEdgeFade(
    color: Color,
    modifier: Modifier = Modifier,
    height: Dp = 32.dp,
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .background(
                Brush.verticalGradient(
                    colors = listOf(color, color.copy(alpha = 0f)),
                )
            ),
    )
}

/** Convenience for the Box that holds the scroll content: [TopEdgeFade] pinned to the top. */
@Composable
fun androidx.compose.foundation.layout.BoxScope.topEdgeFade(color: Color, height: Dp = 32.dp) {
    TopEdgeFade(color = color, modifier = Modifier.align(Alignment.TopCenter), height = height)
}

/**
 * The bottom twin of [TopEdgeFade]: the same fixed semi-transparent gradient,
 * mirrored, dissolving *upward* from the bottom edge.  Content scrolling down
 * thins out into the bottom bar's region instead of being cut by a hard
 * boundary — and because the fade sits in the captured content, a glass bar
 * sampling it reads a quieter backdrop behind its labels.
 *
 * Same trade as [TopEdgeFade]: an overlay, not a mask — one gradient rect per
 * frame, no recording, no re-layout.
 *
 * Put it last in the same Box as the scroll content, aligned to the bottom.
 *
 * @param color the surface the content should dissolve into.
 */
@Composable
fun BottomEdgeFade(
    color: Color,
    modifier: Modifier = Modifier,
    height: Dp = 32.dp,
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .background(
                Brush.verticalGradient(
                    colors = listOf(color.copy(alpha = 0f), color),
                )
            ),
    )
}

/** Convenience for the Box that holds the scroll content: [BottomEdgeFade] pinned to the bottom. */
@Composable
fun androidx.compose.foundation.layout.BoxScope.bottomEdgeFade(color: Color, height: Dp = 32.dp) {
    BottomEdgeFade(color = color, modifier = Modifier.align(Alignment.BottomCenter), height = height)
}


