package com.taka4602.line_wnt.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.styropyr0.prismal.PrismalBackdrop
import com.styropyr0.prismal.drawPrismalGlass
import com.styropyr0.prismal.effects.applyPrismalGlassEffects
import com.styropyr0.prismal.shapes.PrismalRoundedRectangle
import com.styropyr0.prismal.specular.PrismalSpecular
import com.taka4602.line_wnt.ui.GlassConfig
import com.taka4602.line_wnt.ui.motion.MotionConfig
import com.taka4602.line_wnt.ui.motion.MotionDuration
import com.taka4602.line_wnt.ui.motion.MotionEasing

/** One row of a [GlassMenuCard]. */
data class GlassMenuItem(
    val label: String,
    val enabled: Boolean = true,
    val onClick: () -> Unit,
)

/**
 * The old app's long-press menu as a card of real glass: a Prismal surface
 * sampling the same backdrop layer the screen's content is captured into,
 * arriving on the menu speed dial (see MotionConfig).  Rendered in place —
 * inside the screen's own composition, never a Popup — because a separate
 * window has nothing of the app's backdrop to refract.
 *
 * The caller owns placement (alignment/offset in its Box) and dismissal
 * state; this only draws the card while [visible].
 */
@Composable
fun GlassMenuCard(
    backdrop: PrismalBackdrop,
    items: List<GlassMenuItem>,
    visible: Boolean,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val level = GlassConfig.level
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(
            tween(MotionConfig.menuDurationMs(MotionDuration.MenuIn), easing = MotionEasing.decelerate)
        ) + scaleIn(
            initialScale = 0.92f,
            animationSpec = tween(
                MotionConfig.menuDurationMs(MotionDuration.MenuIn), easing = MotionEasing.decelerate
            ),
        ),
        exit = fadeOut(
            tween(MotionConfig.menuDurationMs(MotionDuration.MenuOut), easing = MotionEasing.accelerate)
        ) + scaleOut(
            targetScale = 0.96f,
            animationSpec = tween(
                MotionConfig.menuDurationMs(MotionDuration.MenuOut), easing = MotionEasing.accelerate
            ),
        ),
    ) {
        Column(
            Modifier
                .width(224.dp)
                .then(
                    if (level.samples) {
                        Modifier.drawPrismalGlass(
                            backdrop = backdrop,
                            shape = { PrismalRoundedRectangle(20.dp) },
                            effects = {
                                applyPrismalGlassEffects(
                                    density = density,
                                    adaptiveLuminance = level.adaptive,
                                    luminance = 0.5f,
                                    blurRadiusPx = with(density) {
                                        (8f * level.blurScale).dp.toPx()
                                    },
                                    refractionHeightPx = with(density) { 20.dp.toPx() },
                                    refractionAmountPx = with(density) { 20.dp.toPx() },
                                )
                            },
                            specular = if (level.specular) {
                                { PrismalSpecular.Default }
                            } else {
                                null
                            },
                        )
                    } else {
                        // Lightest level: no sampling anywhere, so the card
                        // falls back to a flat translucent-looking fill —
                        // the old app's behaviour at that level too.
                        Modifier.background(
                            MaterialTheme.colorScheme.surfaceContainerHigh,
                            RoundedCornerShape(20.dp),
                        )
                    }
                )
                .padding(vertical = 6.dp),
        ) {
            items.forEach { item ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clickable(enabled = item.enabled, onClick = item.onClick)
                        .padding(horizontal = 16.dp, vertical = 11.dp),
                ) {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (item.enabled) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
        }
    }
}
