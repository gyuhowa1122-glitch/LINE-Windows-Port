package com.taka4602.line_wnt.ui.components

import androidx.compose.ui.graphics.luminance
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import com.styropyr0.prismal.PrismalBackdrop
import com.styropyr0.prismal.components.LocalPrismalBottomTabHighlightedIndex
import com.styropyr0.prismal.components.PrismalGlassBottomTab
import com.styropyr0.prismal.components.PrismalGlassBottomTabs
import androidx.compose.foundation.isSystemInDarkTheme
import com.styropyr0.prismal.effects.rememberPrismalAdaptiveLuminance
import com.styropyr0.prismal.sources.PrismalGlassLayer
import com.styropyr0.prismal.sources.rememberPrismalWrappedSource
import com.styropyr0.prismal.specular.PrismalSpecular
import com.taka4602.line_wnt.ui.GlassConfig
import com.taka4602.line_wnt.ui.motion.Motion
import com.taka4602.line_wnt.ui.motion.motionPressObserver
import com.taka4602.line_wnt.ui.motion.rememberMotionPress
import com.taka4602.line_wnt.ui.theme.composerSurfaceColor

/** How far the bar floats above the system navigation edge. */
private val BAR_BOTTOM_MARGIN = 12.dp

/** Horizontal margin between the capsule and the window edge. */
private val BAR_HORIZONTAL_MARGIN = 16.dp

/** How much wider the capsule gets at full scroll reaction, as a fraction. */
private const val REACTION_WIDEN = 0.02f

/** How much shorter it gets at full scroll reaction, as a fraction. */
private const val REACTION_HEIGHTEN = -0.035f

/** Extra blur stacked onto the library's own 8dp, so the capsule reads as frosted glass. */
/**
 * Pre-blur on the backdrop layer, stacked with the library's own 8dp.  The
 * library's AGSL refraction is what carries the material; this pass only
 * softens the source, and past this radius the capsule's look stops changing —
 * so it sits at the original 16dp rather than burning GPU on a heavier blur
 * nobody can see.
 */
private val NAV_PRE_BLUR = 16.dp

/**
 * The tint of the composer surface colour washed over the sampled backdrop.
 * Deliberately light — the tint is what keeps the capsule legible, but every
 * point of it is a point of the AGSL refraction you cannot see.  The base
 * value holds at rest; it thins out while content moves under the glass (see
 * the lit draw), so the material opens up exactly when there is something to
 * refract.
 */
private const val NAV_TINT_ALPHA = 0.26f

/** One tab in the bar. */
data class FluidNavTab(
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val label: String,
)

/**
 * The floating Liquid Glass bottom bar, built on Prismal.
 *
 * The capsule and the selection droplet are drawn by Prismal's AGSL pipeline:
 * the bar samples the live backdrop through [backdrop], blurs and refracts it,
 * and the droplet stretches and squashes with spring physics as it moves
 * (`PrismalSpringMotion`).  Where AGSL or `RenderEffect` is unavailable the
 * library degrades to a frosted fill on its own.
 *
 * The bar floats: horizontal margin plus a bottom margin over the navigation
 * inset come from here, not from the caller.
 *
 * [backdrop] is expected to be the *content* the bar floats over — the tab's
 * list, captured with `Modifier.prismalGlassLayer`.  It used to be a flat paint
 * of the list background, which made the capsule legible but opaque in
 * practice: there was nothing behind it to see blurred.  Pointed at real
 * content, rows pass under the glass and refract as they go, exactly as they do
 * under the composer.
 *
 * [reaction] is the scroll response from `rememberScrollReaction`.  It is read
 * only inside draw-phase lambdas, so scrolling invalidates the bar's layer
 * rather than recomposing it, and every property it drives — width, height,
 * lift, specular brightness, specular width, and the light washed into the
 * sampled backdrop — moves off that one number, which is what makes a shape
 * change and a highlight change read as a single event.
 *
 * [backdrop] must NOT be a layer that records the content containing this
 * bar.  Prismal's droplet merges the backdrop with the bar's own contents, and
 * a self-referencing capture recurses infinitely in `RenderNode.prepareTree`
 * — a RenderThread stack overflow seen on HyperOS 3 / Android 16.  Attach the
 * layer to the tab content (a sibling of this bar) instead.
 */
@Composable
fun FluidGlassNavBar(
    tabs: List<FluidNavTab>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    backdrop: PrismalBackdrop,
    modifier: Modifier = Modifier,
    reaction: () -> Float = { 0f },
) {
    // Prismal keys `remember(selectedTabIndex)` and `LaunchedEffect(selectedTabIndex)`
    // on the *identity* of these two lambdas, and drives the droplet from a
    // `snapshotFlow { currentIndex }` that only animates on a change it observes.
    // A lambda rebuilt on every recomposition — `{ selectedIndex }` — resets that
    // remembered index to the target during composition instead of letting the
    // flow see it change, so the droplet teleports in the layout and never runs
    // its spring.  Keep both identities stable and feed them live values.
    val latestSelected = rememberUpdatedState(selectedIndex)
    val latestOnSelected = rememberUpdatedState(onSelected)
    val latestReaction = rememberUpdatedState(reaction)
    val selectedProvider = remember { { latestSelected.value } }
    val onSelectedProvider = remember { { index: Int -> latestOnSelected.value(index) } }
    val reactionProvider = remember { { latestReaction.value().coerceIn(0f, 1f) } }

    // The light that travels with the droplet.
    //
    // When the selection moves, a short pulse runs 0 -> 1 -> 0 on a spring and
    // is read by the bar's specular and surface-wash lambdas below.  While the
    // droplet is in flight the boundary of the glass sharpens and brightens a
    // little; when it settles, the light calms back down.  The point is that
    // the highlight is not a static property the droplet slides under — the
    // glass as a whole acknowledges the move, the way a liquid surface ripples
    // when something passes through it.
    //
    // Interruption: a new selection cancels the previous rise-and-fall where it
    // is and animates up from the current value, so rapid tab flips compound
    // into one continuous glow instead of restarting a flash from black.
    val travelPulse = remember { Animatable(0f) }
    var travelPulseArmed by remember { mutableStateOf(false) }
    LaunchedEffect(selectedIndex) {
        if (!travelPulseArmed) {
            travelPulseArmed = true
            return@LaunchedEffect
        }
        launch {
            travelPulse.animateTo(1f, spring(dampingRatio = 1f, stiffness = 2200f))
            travelPulse.animateTo(0f, spring(dampingRatio = 1f, stiffness = 700f))
        }
    }
    // Read at draw time, like [reactionProvider]: the pulse animates without
    // recomposing, so a state-based read would go stale between frames.
    val travelPulseProvider = remember(travelPulse) { { travelPulse.value } }

    // The bar's glass treatment.
    //
    // The blur is attached to the *backdrop layer itself* rather than applied
    // here as an extra pass.  That layer is only ever sampled — the tab content
    // is drawn to the screen separately — so a `BlurEffect` on it softens
    // exactly what the bar and its selection droplet sample, and nothing else.
    //
    // This replaces an earlier pre-blur that recorded a private layer inside
    // this draw lambda.  That layer was written once for the bar *and* again for
    // the droplet's sample row, with different geometry every frame while the
    // droplet's press scale animated, so the two writes fought and the capsule
    // flickered on touch.  Blurring the source layer has no such ordering: it is
    // set once, and every consumer just samples a softer copy of it.  It stacks
    // with the library's own fixed 8dp, which lands the capsule around 18dp —
    // the frosted weight the composer has.
    val navDensity = LocalDensity.current
    val backdropLayer = backdrop as? PrismalGlassLayer
    val glassLevel = GlassConfig.level
    // Adaptive glass: the bar probes the brightness of what is behind it (the
    // layer above) and hands that to the AGSL chain, which retunes blur and
    // brightness per backdrop — light backdrops read cooler and harder, dark
    // ones deeper and softer.  This is the "the material reacts to what is
    // behind it" part of Liquid Glass, and it uses the library's own probe, so
    // no new animation or sampling code lives here.  The probe reads the backdrop
    // back to the CPU every frame, so it only runs at the Standard level.
    val adaptiveLuminance = backdropLayer?.let {
        rememberPrismalAdaptiveLuminance(
            enabled = glassLevel.adaptive,
            source = it,
            isLightTheme = !isSystemInDarkTheme(),
        )
    }
    // Below Android 12 there is no RenderEffect; the library's own blur and its
    // legacy frost fill carry the frosted look there.  Scaled by the glass level
    // so Light blurs the source less, and Lightest (which samples nothing) skips
    // the pre-blur entirely.
    val preBlur = remember(navDensity, glassLevel.blurScale) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && glassLevel.blurScale > 0f) {
            val px = with(navDensity) { (NAV_PRE_BLUR * glassLevel.blurScale).toPx() }
            BlurEffect(px, px, TileMode.Clamp)
        } else {
            null
        }
    }
    SideEffect {
        if (preBlur != null && backdropLayer != null) {
            backdropLayer.graphicsLayer.renderEffect = preBlur
        }
    }

    // A tint of the composer surface colour, so the capsule sits a little more
    // solidly on the list instead of dissolving into it, plus a wash of light
    // under scroll — still driven by [reaction], so the shape of the capsule,
    // its lift, its specular and this wash all move off that one number.
    val barSurface = rememberUpdatedState(
        MaterialTheme.composerSurfaceColor.copy(alpha = NAV_TINT_ALPHA)
    )
    val litDraw = remember<(DrawScope.(DrawScope.() -> Unit) -> Unit)> {
        { sample ->
            sample()
            // The surface tint thins out while content moves under the glass:
            // the reaction channel opens the material up exactly when there is
            // something moving to refract, and closes it again at rest so the
            // labels stay legible.  Driven by the same reaction number the
            // shape, lift and specular already use.
            val lift = reactionProvider()
            drawRect(barSurface.value.copy(alpha = barSurface.value.alpha * (1f - 0.35f * lift)))
            val pulse = travelPulseProvider()
            if (lift > 0f || pulse > 0f) {
                drawRect(Color.White.copy(alpha = 0.05f * lift + 0.04f * pulse))
            }
        }
    }
    val litBackdrop = rememberPrismalWrappedSource(backdrop, litDraw)

    Box(
        modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = BAR_HORIZONTAL_MARGIN)
            .padding(bottom = BAR_BOTTOM_MARGIN)
            // Scroll response, whole bar: the capsule widens a touch, flattens a
            // touch, and lifts off the edge while content is moving under it,
            // then springs back when the list stops.  Small on purpose — it
            // should be felt as the bar having weight, not watched.
            .graphicsLayer {
                val lift = reactionProvider()
                scaleX = 1f + REACTION_WIDEN * lift
                scaleY = 1f + REACTION_HEIGHTEN * lift
                translationY = -1.5.dp.toPx() * lift
            },
    ) {
        PrismalGlassBottomTabs(
            selectedTabIndex = selectedProvider,
            onTabSelected = onSelectedProvider,
            backdrop = litBackdrop,
            tabsCount = tabs.size,
            // Background-reactive: the AGSL chain retunes blur and brightness
            // from the bar's own backdrop probe, so the glass visibly answers
            // whatever passes under it instead of wearing one fixed frost.  The
            // probe itself only runs at Standard, so gate the flag the same way.
            adaptiveLuminance = glassLevel.adaptive && adaptiveLuminance != null,
            luminance = { adaptiveLuminance?.luminance ?: 0.5f },
            // On, with the theme accent, so the droplet carries a visible tint as
            // it travels.  Left off, a light-backdrop droplet renders as near-
            // invisible glass, which reads as "the pill never moved" even when it
            // did.
            tintDropletContent = true,
            dropletContentTint = MaterialTheme.colorScheme.primary,
            // The library's default container follows the *system* theme;
            // this app forces its own, so resolve the capsule wash from
            // the scheme actually in force — and sit a little more solid
            // in the dark, where the pale default washed the labels out.
            containerColor = if (
                MaterialTheme.colorScheme.background.luminance() < 0.5f
            ) {
                Color(0xFF121212).copy(alpha = 0.55f)
            } else {
                Color(0xFFFAFAFA).copy(alpha = 0.4f)
            },
            // The gloss is the one glass parameter the library leaves to the
            // caller, and it is re-evaluated on every draw: at rest the edge sits
            // quiet, and under a scroll it sharpens and thickens slightly, so the
            // boundary of the glass breathes with the content instead of sitting
            // at a fixed contrast.  Below Light the gloss is dropped entirely.
            specular = if (glassLevel.specular) {
                {
                    val lift = reactionProvider()
                    // The selection pulse rides on top of the scroll response: as
                    // the droplet travels, the boundary sharpens and thickens, and
                    // both calm down together when it settles.  One light, one
                    // event — never a highlight lagging behind a moving pill.
                    val pulse = travelPulseProvider()
                    PrismalSpecular.Default.copy(
                        width = (0.5f + 0.3f * lift + 0.6f * pulse).dp,
                        alpha = (0.72f + 0.28f * lift + 0.2f * pulse).coerceAtMost(1f),
                    )
                }
            } else {
                null
            },
        ) {
            tabs.forEachIndexed { index, tab ->
                FluidNavItem(
                    tab = tab,
                    index = index,
                    onClick = { onSelected(index) },
                )
            }
        }
    }
}

@Composable
private fun RowScope.FluidNavItem(
    tab: FluidNavTab,
    index: Int,
    onClick: () -> Unit,
) {
    // The droplet carries the selection colour; the icon and label only flip
    // between full and dimmed, so what moves reads as glass, not as paint.
    val highlighted = LocalPrismalBottomTabHighlightedIndex.current() == index
    val tint = if (highlighted) {
        MaterialTheme.colorScheme.onSurface
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.82f)
    }

    val press = rememberMotionPress()
    // How settled into its selected state this item is, on the shared selection
    // spring.  It is read only inside the two `graphicsLayer` blocks below, so a
    // tab change animates glyph size, glyph light and label light without
    // recomposing the row — the same trick the bar uses for its own reaction.
    val activation by animateFloatAsState(
        targetValue = if (highlighted) 1f else 0f,
        animationSpec = Motion.selection(),
        label = "navItemActivation",
    )

    PrismalGlassBottomTab(
        onClick = onClick,
        // Observed, never consumed: the library's own clickable still gets its
        // tap, and the tab's press scale stays the library's business.  This
        // only supplies the numbers for the glyph's own response.
        modifier = Modifier.motionPressObserver(press),
    ) {
        Icon(
            imageVector = tab.icon,
            contentDescription = tab.label,
            tint = tint,
            modifier = Modifier.graphicsLayer {
                val lift = activation
                val scale = (0.92f + 0.08f * lift) * press.scale
                scaleX = scale
                scaleY = scale
                // The glyph floats up as the droplet arrives and settles back
                // down as it leaves — the same activation spring that drives
                // scale and light, so the icon rises *with* the glass instead
                // of brightening on a separate clock.  Two pixels: felt, not
                // watched.
                translationY = -2.dp.toPx() * lift
                // A press lifts the surface towards full opacity rather than
                // dimming it — a pressed thing does not go dark, it goes lit.
                alpha = (((0.86f + 0.14f * lift) + 0.06f * press.progress) *
                    (1f - 0.06f * (1f - press.progress))).coerceIn(0f, 1f)
            },
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = tab.label,
            style = MaterialTheme.typography.labelSmall,
            color = tint,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.graphicsLayer {
                alpha = 0.7f + 0.3f * activation
            },
        )
    }
}
