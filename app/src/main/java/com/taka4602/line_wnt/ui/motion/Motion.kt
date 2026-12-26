package com.taka4602.line_wnt.ui.motion

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.Alignment

/**
 * The app's motion vocabulary — one place where every animation's shape is
 * decided, so a tab, a pane, a button and a popup all move like parts of the
 * same object instead of each inventing its own curve.
 *
 * The reference is iOS 26's Liquid Glass, abstracted rather than copied: what is
 * taken from it is *behaviour*, not appearance.
 *
 *  - **Continuous** — movement is always carried over, never restarted.  Every
 *    spec here is used with [androidx.compose.animation.core.Animatable] or an
 *    `animate*AsState`, which re-target from the current value *and velocity*.
 *    Interrupting a tab switch half way and reversing it therefore bends back
 *    from where it was, at the speed it had.
 *  - **Immediate** — anything a finger is touching uses [interactive]: almost
 *    no ramp-in, because a control that lags behind the finger feels broken
 *    rather than smooth.
 *  - **Physical** — position, size, corner radius and light all settle on
 *    springs, not on durations.  Springs are what make a surface look like it
 *    has mass: it can be pushed, and it stops when the push stops.
 *  - **Connected** — related properties are driven from the *same* progress
 *    value (see `MotionPress` and `rememberScrollReaction`), so a shape that
 *    grows and a highlight that brightens are one event, not two that happen to
 *    overlap.
 *  - **Restrained** — damping ratios stay at 0.85 or above (mostly critically
 *    damped).  A little overshoot reads as weight; more than a little reads as a
 *    toy.
 *
 * Nothing here is duration-shaped except appearance and disappearance, which
 * have no velocity to inherit: a thing fading in was not moving before, so
 * there is nothing for a spring to carry.
 *
 * Spring or tween, how to choose:
 *  - **Spring** — anything with a position, size or physical presence, and
 *    anything a finger is driving or can interrupt.  A spring carries its
 *    current value *and velocity* into the next target, which is what makes
 *    interrupted motion bend instead of snap.  Keep damping at 0.85 or above.
 *  - **Tween** — pure appearance (fade) and disappearance, which start from
 *    rest and have no velocity to carry, and seek-driven transitions
 *    (`SeekableTransitionState`), where every child must agree on one linear
 *    timeline for the seeking fraction to map onto.  Always pair a tween with
 *    an easing from [MotionEasing]; never leave the default.
 *
 * Accessibility: Compose scales duration-based specs by the system animator
 * duration scale (`MotionDurationScale` in the animation coroutine context), so
 * "remove animations" collapses [appearance] and [disappearance] to a frame.
 * Springs are physics and are left alone, which is why they are kept short and
 * small in amplitude — the whole vocabulary is meant to read as quiet.
 */
object Motion {

    /**
     * A finger is on the surface.  Stiffer and slightly under-damped: it dives
     * to the pressed value in ~70ms with a whisper of weight, which is what an
     * iOS-style tap feels like — the surface acknowledges the touch on the very
     * first frames instead of easing down to it.
     */
    fun <T> interactive(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.75f, stiffness = 1600f)

    /**
     * The finger is off and the surface is coming home.  Soft and quick with a
     * breath of overshoot, so the release reads as springy rather than as a
     * fade back to rest — but over in a quarter of a second, so it never feels
     * loose.
     */
    fun <T> resting(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.8f, stiffness = 640f)

    /**
     * A selection moved from one thing to another — a droplet, a check, a
     * highlighted row.  Slightly under-damped so it arrives with a hint of
     * weight, and soft enough to be interruptible mid-flight by the next tap.
     */
    fun <T> selection(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.85f, stiffness = 520f)

    /**
     * A surface changed shape, size or position — a capsule stretching, a
     * corner radius morphing, a bar reacting to a scroll.  Softer still, so the
     * deformation reads as material rather than as a transform.
     */
    fun <T> surface(): FiniteAnimationSpec<T> =
        spring(dampingRatio = 0.9f, stiffness = 320f)

    /**
     * Something appeared.  Fades in with a small drift and a barely-there scale,
     * which is enough to say "this came from there" without a slide that has to
     * be read as a direction.
     */
    fun <T> appearance(): FiniteAnimationSpec<T> =
        tween(MotionConfig.generalDurationMs(MotionDuration.Appearance), easing = MotionEasing.decelerate)

    /** Something left.  Faster than it arrived — a dismissal should not linger. */
    fun <T> disappearance(): FiniteAnimationSpec<T> =
        tween(MotionConfig.generalDurationMs(MotionDuration.Disappearance), easing = MotionEasing.accelerate)

    /** The media viewer's fade-in, on the media dial. */
    fun <T> mediaAppearance(): FiniteAnimationSpec<T> =
        tween(MotionConfig.mediaDurationMs(MotionDuration.Appearance), easing = MotionEasing.decelerate)

    /** The media viewer's fade-out, on the media dial. */
    fun <T> mediaDisappearance(): FiniteAnimationSpec<T> =
        tween(MotionConfig.mediaDurationMs(MotionDuration.Disappearance), easing = MotionEasing.accelerate)

    /**
     * A strip of UI that takes space in a layout — a banner, an inline error.
     * Its own height grows in, on the surface spring, so whatever sits below it
     * is pushed down by material arriving rather than snapped by a flag
     * flipping.
     */
    fun reveal(): EnterTransition = fadeIn(appearance()) +
        expandVertically(animationSpec = surface(), expandFrom = Alignment.Top)

    /** The counterpart to [reveal]. */
    fun conceal(): ExitTransition = fadeOut(disappearance()) +
        shrinkVertically(animationSpec = surface(), shrinkTowards = Alignment.Top)

    /**
     * A panel that overlays the layout instead of taking space from it — a
     * popup, a modal.  Fades and settles in from a barely-smaller scale, so it
     * reads as arriving *towards* the viewer rather than sliding in from an
     * edge it does not have.  The full-screen attachment viewer borrows this
     * curve with the *media* speed dial applied.
     */
    fun show(): EnterTransition = fadeIn(appearance()) +
        scaleIn(initialScale = 0.96f, animationSpec = appearance())

    /** The media viewer's own entry — same vocabulary as [show], on the media dial. */
    fun mediaIn(): EnterTransition = fadeIn(mediaAppearance()) +
        scaleIn(initialScale = 0.96f, animationSpec = mediaAppearance())

    /** The counterpart to [show]. */
    fun hide(): ExitTransition = fadeOut(disappearance()) +
        scaleOut(targetScale = 0.98f, animationSpec = disappearance())

    /** The media viewer's own exit — same vocabulary as [hide], on the media dial. */
    fun mediaOut(): ExitTransition = fadeOut(mediaDisappearance()) +
        scaleOut(targetScale = 0.98f, animationSpec = mediaDisappearance())

    /**
     * A popup anchored to a message — the long-press menu.  Compared to
     * [show], it arrives noticeably quicker and with a whisper of lift, because
     * it grows out of something the finger is already on rather than appearing
     * in the middle of nowhere.  Kept separate so a change to modals never
     * leaks into the menu's snap.
     */
    fun showMenu(): EnterTransition = fadeIn(
        tween(MotionDuration.MenuIn, easing = MotionEasing.decelerate)
    ) + scaleIn(
        initialScale = 0.92f,
        animationSpec = tween(MotionDuration.MenuIn, easing = MotionEasing.decelerate),
    )

    /** The menu leaving: a touch quicker than it arrived. */
    fun hideMenu(): ExitTransition = fadeOut(
        tween(MotionDuration.MenuOut, easing = MotionEasing.accelerate)
    ) + scaleOut(
        targetScale = 0.96f,
        animationSpec = tween(MotionDuration.MenuOut, easing = MotionEasing.accelerate),
    )
}

/** Durations, for the few specs that are time-based rather than physical. */
object MotionDuration {

    /** Something leaving, and dismissals generally. */
    const val Disappearance = 150

    /** Something appearing. */
    const val Appearance = 200

    /**
     * The long-press menu arriving: shorter than a general appearance, because
     * it grows out of a finger that is already waiting.
     */
    const val MenuIn = 140

    /** The long-press menu leaving: a touch quicker than it arrived. */
    const val MenuOut = 110

    /**
     * A finger-driven swap that must feel instant — sending, refreshing, state
     * icons trading places.  Kept out of [Appearance] on purpose: bumps these
     * shorter than anything that merely fades in, and if they inherit the
     * general curve they read as laggy.
     */
    const val Swap = 120
}

/**
 * Easing curves, in the two-part shape Material and iOS both converge on: a
 * decelerating one for things arriving, an accelerating one for things leaving.
 */
object MotionEasing {

    /** Arrivals, and anything settling to rest. */
    val decelerate: Easing = CubicBezierEasing(0f, 0f, 0.2f, 1f)

    /** Departures: gets out of the way immediately. */
    val accelerate: Easing = CubicBezierEasing(0.4f, 0f, 1f, 1f)

    /**
     * Predictive back only.  Raw back progress is linear in finger travel, which
     * glues the pane to the thumb and runs it off screen before the gesture has
     * committed to anything; this is the cubic Material's own predictive back
     * uses, so a drag under a finger and a tap-driven push agree on where the
     * pane should be at the same fraction.
     */
    val predictiveBack: Easing = CubicBezierEasing(0.1f, 0.1f, 0f, 1f)
}
