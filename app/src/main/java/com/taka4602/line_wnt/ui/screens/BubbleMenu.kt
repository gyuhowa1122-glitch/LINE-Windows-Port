package com.taka4602.line_wnt.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.styropyr0.prismal.drawPrismalGlass
import com.styropyr0.prismal.effects.applyPrismalGlassEffects
import com.styropyr0.prismal.shapes.PrismalRoundedRectangle
import com.styropyr0.prismal.sources.PrismalGlassLayer
import com.styropyr0.prismal.depth.PrismalDepthInset
import com.styropyr0.prismal.specular.PrismalSpecular
import com.taka4602.line_wnt.line.Message
import com.taka4602.line_wnt.ui.theme.composerSurfaceColor
import com.taka4602.line_wnt.ui.motion.MotionConfig
import com.taka4602.line_wnt.ui.motion.motionPress
import com.taka4602.line_wnt.ui.motion.rememberMotionPress
import kotlin.math.PI
import kotlin.math.roundToInt

// Ported from the old app's ChatRoomScreen: the long-press glass menu and
// its morph math, verbatim except for the item labels (the new app's UI is
// English) and the added Unsend item (a new-app feature the old app lacked).

private val MENU_ROW_HEIGHT = 48.dp
private val MENU_WIDTH = 232.dp
private val MENU_EDGE_MARGIN = 16.dp

/** The gap left between the bubble and the menu it becomes. */
private val MENU_GAP = 6.dp

/**
 * How far below the menu's final rest position the motion sinks during the
 * opening, in dp.  The card travels down to this point and then rebounds
 * upward while continuing to expand — the sink, the rebound and the expansion
 * are all driven from the same progress value, so they never read as separate
 * stages.
 *
 * Kept moderate on purpose: enough that the card reads as an independent
 * object that has been tossed downward rather than a bubble inflating in
 * place, but small enough that it never looks like it is falling away from
 * the message it came from.
 */
private val MENU_DROP = 56.dp

private const val MENU_HOLD_END = 0f

/** Flight from the long-pressed bubble to the menu's centre, as progress. */
private const val MENU_FLY_END = 0.42f

/** Bottom of the sink: the DROP peak, as progress. */
private const val MENU_SINK_END = 0.68f

/** End of the rise back to the resting position; after this only settle remains.
 * Kept long on purpose: over a quarter of the travel is pure deceleration,
 * so the card glides to its rest instead of snapping in. */
private const val MENU_RISE_END = 0.72f

/** Total opening / closing time.  Slow on purpose: the whole path is watchable. */
private const val MENU_OPEN_MS = 380
private const val MENU_CLOSE_MS = 340

/** Symmetric ease-in-out: slow off the mark and slow to land, in either direction. */
private val MENU_EASING = CubicBezierEasing(0.34f, 0f, 0.2f, 1f)

private fun menuEased01(x: Float): Float {
    val c = x.coerceIn(0f, 1f)
    return c * c * (3f - 2f * c)
}

private fun menuEaseInOut01(x: Float): Float {
    val c = x.coerceIn(0f, 1f)
    return if (c < 0.5f) 4f * c * c * c else {
        val u = -2f * c + 2f
        1f - u * u * u / 2f
    }
}

private fun menuSharedScale(m: Float, flyEnd: Float): Float {
    val c = m.coerceIn(0f, 1f)
    return when {
        c <= flyEnd -> 0.2f
        else -> {
            // Smooth, continuous growth: the card opens steadily from its
            // small capsule size to full size, decelerating as it lands.
            // No overshoot, no wobble — just a single fluid expansion.
            val t = (c - flyEnd) / (1f - flyEnd)
            lerp(0.2f, 1f, menuEased01(t))
        }
    }.coerceIn(0.12f, 1f)
}

private fun menuSharedTranslationY(
    m: Float,
    startCenterY: Float,
    dropPx: Float,
    flyEnd: Float,
): Float {
    val c = m.coerceIn(0f, 1f)
    val flySpan = (flyEnd - MENU_HOLD_END).coerceAtLeast(0.0001f)
    if (c <= MENU_HOLD_END) return startCenterY
    if (c <= flyEnd) {
        return lerp(startCenterY, 0f, menuEaseInOut01((c - MENU_HOLD_END) / flySpan))
    }
    // After the flight: a single smooth dip below the resting line and back,
    // ending at rest.  sin²(πx) starts at 0 with positive velocity, peaks at
    // x=0.5 with zero velocity, and ends at 0 with zero velocity — one smooth
    // arc, no bounce, no overshoot, no dead stop.
    val x = ((c - flyEnd) / (1f - flyEnd)).coerceIn(0f, 1f)
    val dip = kotlin.math.sin((PI * x).toDouble()).toFloat()
    return dropPx * dip * dip
}

private fun menuSharedTranslationX(m: Float, startCenterX: Float, flyEnd: Float): Float {
    val c = m.coerceIn(0f, 1f)
    val flySpan = (flyEnd - MENU_HOLD_END).coerceAtLeast(0.0001f)
    return when {
        c <= MENU_HOLD_END -> startCenterX
        c <= flyEnd -> lerp(startCenterX, 0f, menuEaseInOut01((c - MENU_HOLD_END) / flySpan))
        else -> 0f
    }
}

private fun menuSafeCoerce(v: Float, lo: Float, hi: Float): Float =
    if (lo >= hi) lo else v.coerceIn(lo, hi)

/**
 * How clearly the glass surface should read, as a fraction.  Small values
 * mean "a defocused wisp, not a drawn card": while the capsule is small or
 * the morph is near its start, the surface is both faded out and blurred
 * hard, melting into the backdrop so the shrunken state never sits there
 * visibly.  A floor keeps the flying capsule faintly traceable.
 */
private fun menuVisibility(m: Float, scale: Float): Float {
    val t = (m.coerceIn(0f, 1f) / MENU_FLY_END).coerceIn(0f, 1f)
    val s = ((scale - 0.2f) / 0.8f).coerceIn(0f, 1f)
    // Scale is the dominant gate: a fully shrunken card is a wisp no matter
    // where it is in the flight, and the very start of the morph (right at
    // the finger) is practically invisible.  The flight itself stays faintly
    // traceable through the time term.
    return (t * 0.25f + s * s * 0.75f).coerceIn(0f, 1f)
}

/**
 * 1f while the object is the small flying capsule, 0f once it is the expanded
 * card, smoothly blended in between.  Drives the material morph: the capsule
 * wears the bottom bar's liquid droplet recipe (light blur, tight edge lens,
 * full chromatic dispersion) and opens into the frosted card as it grows.
 */
private fun menuDropletFactor(m: Float): Float {
    val c = m.coerceIn(0f, 1f)
    return when {
        c <= MENU_FLY_END -> 1f
        c >= MENU_RISE_END -> 0f
        else -> lerp(1f, 0f, menuEased01((c - MENU_FLY_END) / (MENU_RISE_END - MENU_FLY_END)))
    }
}

/**
 * The opening morph.  Deliberately long and eased symmetrically, so the whole
 * path is watchable: the capsule is born on the long-pressed bubble, holds
 * there for a beat, then flies, sinks, rebounds and settles.  A tween rather
 * than a spring because the duration has to be predictable — a spring covers
 * its first quarter of travel almost instantly, which is what made the flight
 * home invisible.
 */
private fun menuOpenSpec(): FiniteAnimationSpec<Float> =
    tween<Float>(
        durationMillis = MotionConfig.menuDurationMs(MENU_OPEN_MS),
        easing = MENU_EASING,
    )

private fun menuCloseSpec(): FiniteAnimationSpec<Float> =
    tween<Float>(
        durationMillis = MotionConfig.menuDurationMs(MENU_CLOSE_MS),
        easing = MENU_EASING,
    )

/**
 * A long-press, as the overlay needs it: which message, where its bubble is,
 * which side it sits on, and which items the menu should offer.
 *
 * The bounds are in *window* coordinates, captured by the bubble at tap time —
 * the overlay rebases them into its own box, which is the one coordinate space
 * that stays correct through the Scaffold's padding and the keyboard inset.
 */
class BubbleMenuRequest(
    val message: Message,
    val bounds: Rect,
    val mine: Boolean,
    val body: String?,
    val stickerUrl: String?,
    /**
     * Where the finger was when it long-pressed, in window coordinates — the
     * glass capsule is born there and flies to the menu from that exact spot.
     */
    val press: Offset,
    /** Whether the menu should offer Unsend (own, sent, not yet unsent). */
    val canUnsend: Boolean = false,
)

@Composable
fun BubbleMenuOverlay(
    request: BubbleMenuRequest?,
    backdrop: PrismalGlassLayer,
    overlayWindowOffset: Offset,
    onClosed: () -> Unit,
    onDismiss: () -> Unit,
    onReply: (Message) -> Unit,
    onCopy: (String) -> Unit,
    onCopyStickerUrl: (String) -> Unit,
    onShare: (String) -> Unit,
    onUnsend: (Message) -> Unit,
) {
    // The collapse animates towards the *last* request, so a dismissed menu
    // still knows which bubble to shrink back into — and the overlay's children
    // leave the composition once that collapse has finished.  Keeping them (or
    // merely fading them to zero alpha) would leave a transparent glass surface
    // drawn over the bubble and a full-screen scrim swallowing touches, which is
    // what left the list unscrollable after a dismissal.
    var saved by remember { mutableStateOf<BubbleMenuRequest?>(null) }
    var alive by remember { mutableStateOf(request != null) }
    var container by remember { mutableStateOf(IntSize.Zero) }
    if (request != null) saved = request

    // ONE progress drives the whole morph — position, size, corners, glass and
    // labels all read this single number, so they cannot drift apart.
    //
    // It is an Animatable rather than a transition because of *when* it is
    // created: the overlay is always composed (idle, it draws nothing), but a
    // transition handed its target on the frame it is created starts already
    // arrived, which is exactly why the opening used to appear in a single frame
    // with nothing to watch.  Snapping to 0 and animating from there means the
    // glass always grows out of the bubble that was pressed.
    val morph = remember { Animatable(0f) }
    var opened by remember { mutableStateOf(false) }
    LaunchedEffect(request) {
        if (request != null) {
            alive = true
            // A new long-press while the menu is already open just retargets:
            // snapping would jump the glass instead of flowing to the new
            // bubble.
            if (!opened) morph.snapTo(0f)
            opened = true
            morph.animateTo(1f, menuOpenSpec())
        } else if (opened) {
            opened = false
            // The collapse runs to completion before the children are dropped,
            // so the glass and its labels leave together — and by then the menu
            // is invisible, so nothing is left over the message.  Closing is
            // the opening morph played in reverse: p 1 -> 0 retraces settle,
            // drop and fly-out backwards, so the shrunken capsule lands exactly
            // on the long-pressed bubble it came from.
            morph.animateTo(0f, menuCloseSpec())
            // The backdrop is released only now: while the collapse was still
            // playing, the pressed bubble stayed lifted so the glass sampled a
            // steady backdrop and its blur did not jump.
            onClosed()
            alive = false
            saved = null
        }
    }

    val effective = request ?: saved ?: return
    val density = LocalDensity.current
    val surfaceColor = MaterialTheme.composerSurfaceColor
    // The droplet carries the theme accent, like the bottom bar's selection
    // bubble.  Captured here because the draw lambdas below are not composable.
    val accentColor = MaterialTheme.colorScheme.primary
    Box(
        Modifier
            .fillMaxSize()
            .onSizeChanged { container = it }
    ) {
        if (!alive || container.width == 0 || container.height == 0) return@Box
        val margin = with(density) { MENU_EDGE_MARGIN.toPx() }

        val gap = with(density) { MENU_GAP.toPx() }
        val maxW = container.width.toFloat()
        val maxH = container.height.toFloat()
        val menuW = with(density) { MENU_WIDTH.toPx() }
            .coerceAtMost((maxW - margin * 2f).coerceAtLeast(1f))
        val rows = 1 +
            (if (effective.stickerUrl != null) 1 else 0) +
            (if (effective.body != null) 2 else 0) +
            (if (effective.canUnsend) 1 else 0)
        val menuH = with(density) { MENU_ROW_HEIGHT.toPx() } * rows +
            with(density) { 8.dp.toPx() } * 2f

        // The bubble, rebased from window space into this overlay's own box.
        val bubble = Rect(
            left = effective.bounds.left - overlayWindowOffset.x,
            top = effective.bounds.top - overlayWindowOffset.y,
            right = effective.bounds.right - overlayWindowOffset.x,
            bottom = effective.bounds.bottom - overlayWindowOffset.y,
        )

        // Where the menu wants to be: mine (right side) align to the bubble's
        // right edge, theirs to its left; the menu prefers to grow *below* the
        // bubble (that is where the eye already is), falls back above when the
        // bottom of the screen is too close, and never crosses the screen — no
        // fixed coordinate fits every bubble.
        val preferredLeft = if (effective.mine) bubble.right - menuW else bubble.left
        val left = preferredLeft.coerceIn(
            margin,
            (maxW - menuW - margin).coerceAtLeast(margin),
        )
        val below = bubble.bottom + gap + menuH
        val top = (if (below <= maxH - margin) bubble.bottom + gap else bubble.top - gap - menuH).coerceIn(
            margin,
            (maxH - menuH - margin).coerceAtLeast(margin),
        )

        // Dismiss on a tap outside.  The scrim is transparent on purpose: the
        // morph, not a dim, is what separates the menu from the conversation.
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(Unit) { detectTapGestures { onDismiss() } },
        )


        val dropPx = with(density) { MENU_DROP.toPx() }

        // ガラスカプセルは最終メニュー枠の中心を基準に描画される.
        // 開始時はカプセルの中心が長押しされた指の位置に一致し、そこから斜めに
        // メニュー中心へ飛ぶ。閉じる時も同じ経路を逆にたどり、指の位置で消える.
        val pressCenter = Offset(
            effective.press.x - overlayWindowOffset.x,
            effective.press.y - overlayWindowOffset.y,
        )
        val startCenterX = pressCenter.x - (left + menuW / 2f)
        val startCenterY = pressCenter.y - (top + menuH / 2f)

        // The glass surface.  One density-independent layout, everything else in
        // the layer, so the whole morph invalidates drawing and nothing else.
        Box(
            Modifier
                .offset { IntOffset(left.roundToInt(), top.roundToInt()) }
                .size(
                    with(density) { menuW.toDp() },
                    with(density) { menuH.toDp() },
                )
                .graphicsLayer {
                    // Read the single progress here, in the layer: the whole
                    // morph is a draw-phase concern, so nothing recomposes while
                    // it plays.
                    val p = morph.value
                    // Same helpers for opening and closing: the close is this
                    // very path read backwards, so the capsule shrinks onto the
                    // bubble it flew out of.
                    val sc = menuSharedScale(p, MENU_FLY_END)
                    val ty = menuSharedTranslationY(p, startCenterY, dropPx, MENU_FLY_END)
                    val tx = menuSharedTranslationX(p, startCenterX, MENU_FLY_END)

                    // Expansion reads from the card's own centre, not from the
                    // press point: the diagonal flight carries the capsule from
                    // the finger to the menu, and the card opens radially around
                    // its middle as it grows — never blooming off to one side.
                    transformOrigin = TransformOrigin(0.5f, 0.5f)
                    translationX = tx
                    translationY = ty
                    scaleX = sc
                    scaleY = sc

                    // Visibility: the smaller the card, the less readable it may
                    // be — the helper fades it out while the blur buries what is
                    // left, so the shrunken capsule is a trace, never a plate.
                    val vis = menuVisibility(p, sc)
                    alpha = vis
                }
                .drawPrismalGlass(
                    backdrop = backdrop,
                    shape = {
                        val droplet = menuDropletFactor(morph.value)
                        val stadiumDp = with(density) {
                            (kotlin.math.min(menuW, menuH) / 2f).toDp().value
                        }
                        val cr = lerp(
                            16f * menuSharedScale(morph.value, MENU_FLY_END),
                            stadiumDp,
                            droplet,
                        )
                        PrismalRoundedRectangle(cr.coerceIn(0f, 120f).dp)
                    },
                    effects = {
                        // Material morph, read from the same progress: while the
                        // object is a small capsule it wears the bottom bar's
                        // selection-droplet recipe — light blur, a tight edge
                        // lens, full chromatic dispersion — and opens into the
                        // frosted card as it expands.  Light blur is what makes
                        // a droplet read as liquid; the heavy frost was why the
                        // flying capsule looked like a shrunken card.
                        // As it shrinks home the capsule defocuses hard: the
                        // blur grows while the surface washes fade below, so it
                        // melts into the backdrop instead of popping out drawn.
                        // The same visibility factor drives the fade, so blur
                        // and alpha stay in lockstep.
                        val droplet = menuDropletFactor(morph.value)
                        val scNow = menuSharedScale(morph.value, MENU_FLY_END)
                        val dissolve = 1f - menuVisibility(morph.value, scNow)
                        // Motion pulse, like the nav droplet's: while the glass
                        // is actually moving, the lens deepens and the edges
                        // disperse harder, then calm back to rest.
                        val motion = (kotlin.math.abs(morph.velocity) * dropPx / 2600f)
                            .coerceIn(0f, 0.3f)
                        applyPrismalGlassEffects(
                            density = density,
                            adaptiveLuminance = false,
                            luminance = 0f,
                            blurRadiusPx = with(density) { (lerp(18f, 8f, droplet) + 40f * dissolve).dp.toPx() },
                            refractionHeightPx = with(density) { lerp(46f, 10f, droplet).dp.toPx() },
                            refractionAmountPx = with(density) { lerp(42f, 14f, droplet).dp.toPx() + 10f * motion },
                            depthEffect = true,
                            // The dispersion is a straight multiplier in the
                            // lens shader (it is not clamped), and the split
                            // scales with refractionAmount × this — so pushing
                            // past 1 is what actually deepens the prism.
                            chromaticAberration = lerp(1.5f, 1.6f, droplet) + 0.5f * motion,
                        )
                    },
                    // Weight.  Prismal's own depth-shadow node is skipped on
                    // purpose (null below): drawn inside this transformed chain
                    // its MaskFilter blur is unreliable, and what renders most
                    // frames is the unblurred shape — a hard rectangle hanging
                    // over the conversation.  The soft shadow lives in the
                    // sibling layer placed just behind this one, blurred with a
                    // RenderEffect that always works.
                    depthInset = {
                        PrismalDepthInset(
                            radius = 14.dp,
                            offset = DpOffset(0.dp, -14.dp),
                            color = Color.Black.copy(alpha = 0.22f),
                        )
                    },
                    depthShadow = null,
                    specular = {
                        // The droplet's edge gloss is sharper and brighter than
                        // the card's — a wet bead of glass, not a frosted pane.
                        // A thicker, brighter highlight is also what sells the
                        // slab's thickness: it reads as light caught on the rim.
                        val droplet = menuDropletFactor(morph.value)
                        PrismalSpecular.Default.copy(
                            width = lerp(1.2f, 1.6f, droplet).dp,
                            alpha = lerp(0.9f, 1f, droplet),
                        )
                    },
                    onDrawSurface = {
                        // The droplet carries the theme accent, exactly like the
                        // bar's selection bubble; the card washes back to the
                        // plain surface colour as it opens.  Both washes share
                        // the dissolve factor, so they fade with the blur as
                        // the capsule melts home.
                        val droplet = menuDropletFactor(morph.value)
                        val scNow = menuSharedScale(morph.value, MENU_FLY_END)
                        val keep = menuVisibility(morph.value, scNow)
                        val motion = (kotlin.math.abs(morph.velocity) * dropPx / 2600f)
                            .coerceIn(0f, 0.3f)
                        drawRect(surfaceColor.copy(alpha = 0.30f * (1f - 0.65f * droplet) * keep))
                        if (droplet > 0f && keep > 0f) {
                            drawRect(accentColor.copy(alpha = 0.10f * droplet * keep))
                        }

                        // Volume: light gathers on the upper inside face and the
                        // lower inside falls into shade.  A flat tint cannot
                        // suggest a thickness; this pair of opposing gradients
                        // is what makes the pane read as a slab with depth, and
                        // it strengthens as the card firms up.
                        if (keep > 0.02f) {
                            drawRect(
                                brush = Brush.verticalGradient(
                                    0f to Color.White.copy(alpha = 0.30f * keep),
                                    0.40f to Color.Transparent,
                                    0.68f to Color.Transparent,
                                    1f to Color.Black.copy(alpha = 0.26f * keep),
                                ),
                            )
                        }

                        // Iridescent rim.  The lens shader only shows its
                        // dispersion where the sampled backdrop has structure,
                        // and a chat background is mostly flat — so the prism is
                        // painted here too: a thin spectral sweep along the
                        // outline, riding the same progress as everything else,
                        // so the edge reads as split light whatever is behind.
                        // (DrawScope is a Density, so dp converts directly.)
                        val rimRadius = lerp(
                            16f * scNow,
                            with(density) { (kotlin.math.min(menuW, menuH) / 2f).toDp().value },
                            droplet,
                        )
                        if (keep > 0.02f) {
                            // Inner rim thickness: white on the upper face,
                            // dark on the lower, so the slab has a cross-section
                            // rather than a flat edge.
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    0f to Color.White.copy(alpha = 0.55f),
                                    0.5f to Color.Transparent,
                                    1f to Color.Black.copy(alpha = 0.30f),
                                ),
                                size = size,
                                cornerRadius = CornerRadius(rimRadius.dp.toPx()),
                                style = Stroke(width = 2.5.dp.toPx()),
                                alpha = keep,
                            )
                        }
                        val rimAlpha = (0.55f + 0.35f * droplet + 0.5f * motion) * keep
                        if (rimAlpha > 0.01f) {
                            drawRoundRect(
                                brush = Brush.sweepGradient(
                                    listOf(
                                        Color(0xFFFF5FA8),
                                        Color(0xFFFFC95F),
                                        Color(0xFF7CFFA8),
                                        Color(0xFF5FD8FF),
                                        Color(0xFF9B7CFF),
                                        Color(0xFFFF5FA8),
                                    ),
                                ),
                                size = size,
                                cornerRadius = CornerRadius(rimRadius.dp.toPx()),
                                style = Stroke(width = 2.dp.toPx()),
                                alpha = rimAlpha.coerceIn(0f, 1f),
                            )
                        }
                    },
                ),
        )


        // The items: clipped to the same animated rect as the glass, so the menu
        // reads close with — rather than linger after — the bubble it came
        // from.  Unscaled, so text never distorts; late enough that the surface
        // is clearly on its way before a label appears on it.
        Box(
            Modifier
                .offset { IntOffset(left.roundToInt(), top.roundToInt()) }
                .size(
                    with(density) { menuW.toDp() },
                    with(density) { menuH.toDp() },
                )
                .drawWithContent {
                    // The content's clip follows the same animated rect as the
                    // glass (rebased into this box's own frame, whose top-left
                    // is the menu's), so labels are cropped by the morph itself
                    // and travel back into the bubble together with the surface.
                    val p = morph.value
                    val sc = menuSharedScale(p, MENU_FLY_END)
                    val droplet = menuDropletFactor(p)
                    val stadiumDp = with(density) {
                        (kotlin.math.min(menuW, menuH) / 2f).toDp().value
                    }
                    val tx = menuSharedTranslationX(p, startCenterX, MENU_FLY_END)
                    val ty = menuSharedTranslationY(p, startCenterY, dropPx, MENU_FLY_END)
                    val l = menuSafeCoerce(menuW * 0.5f * (1f - sc) + tx, 0f, menuW)
                    val t = menuSafeCoerce(menuH * 0.5f * (1f - sc) + ty, 0f, menuH)
                    val rr = menuSafeCoerce(menuW * 0.5f * (1f + sc) + tx, 0f, menuW)
                    val bb = menuSafeCoerce(menuH * 0.5f * (1f + sc) + ty, 0f, menuH)
                    val r = rr.coerceAtLeast(l + 0f).let { if (it < l) l else it }
                    val b = bb.coerceAtLeast(t + 0f).let { if (it < t) t else it }
                    if ((r - l) < 1f || (b - t) < 1f) {
                        this@drawWithContent.drawContent()
                    } else {
                    // The clip radius tracks the glass outline: same droplet/
                    // card blend, then scaled down by the same factor, so the
                    // text stays inside the card's rim at every size.
                    val radius = (lerp(16f * sc, stadiumDp, droplet) * sc).dp.toPx()
                        .coerceIn(0f, ((r - l).coerceAtLeast(1f)) / 2f)
                        .coerceIn(0f, ((b - t).coerceAtLeast(1f)) / 2f)
                    val path = Path()
                    path.addRoundRect(
                        RoundRect(
                            rect = Rect(l, t, r, b),
                            topLeft = CornerRadius(radius),
                            topRight = CornerRadius(radius),
                            bottomLeft = CornerRadius(radius),
                            bottomRight = CornerRadius(radius),
                        ),
                    )
                    clipPath(path) { this@drawWithContent.drawContent() }
                    }
                }
                .graphicsLayer {
                    // Use exactly the same shared translation as the glass surface,
                    // plus a tiny label-only lift while fading in. Content therefore
                    // moves with the glass itself, never on its own track.
                    val m = morph.value
                    val ty = menuSharedTranslationY(m, startCenterY, dropPx, MENU_FLY_END)
                    val alpha = ((m.coerceIn(0f, 1f) - 0.55f) / 0.25f).coerceIn(0f, 1f)
                    this.alpha = alpha
                    translationY = (1f - alpha) * 6.dp.toPx() + ty
                }
                // Taps anywhere on the menu belong to the menu, not the scrim.
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
        ) {
            Column(Modifier.padding(vertical = 8.dp)) {
                MenuRow("返信") { onReply(effective.message) }
                if (effective.stickerUrl != null) {
                    MenuRow("スタンプURLをコピー") { onCopyStickerUrl(effective.stickerUrl) }
                }
                if (effective.body != null) {
                    MenuRow("コピー") { onCopy(effective.body) }
                    MenuRow("共有") { onShare(effective.body) }
                }
                if (effective.canUnsend) {
                    MenuRow("送信を取り消す") { onUnsend(effective.message) }
                }
            }
        }
    }
}

/** One row of the context menu, with the app's shared press response. */
@Composable
private fun MenuRow(label: String, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val press = rememberMotionPress(interaction, pressedScale = 0.97f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .motionPress(press)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
    }}
