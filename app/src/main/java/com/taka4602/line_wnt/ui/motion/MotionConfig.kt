package com.taka4602.line_wnt.ui.motion

/**
 * Live animation-speed multipliers, one per surface family.  The Settings tab
 * writes here (and persists to SessionStore), and every spec in this app
 * divides its authored duration by the matching entry — so one gesture moves
 * one slider and the whole corresponding surface follows, mid-session.
 *
 * 1.0 is the authored pace; larger is faster, smaller is slower.  Only the
 * tween-based vocabulary reads this: springs carry their own physics and are
 * left alone.
 */
object MotionConfig {

    /** Long-press glass context menu appearing / dissolving. */
    var menuSpeed: Float = 1f

    /** Pane push/pop (list <-> conversation, conversation <-> profile). */
    var paneSpeed: Float = 1f

    /** Full-screen media viewer. */
    var mediaSpeed: Float = 1f

    /** Everything else driven by Motion's time-based specs. */
    var generalSpeed: Float = 1f

    fun menuDurationMs(baseMs: Int): Int = (baseMs / menuSpeed.coerceIn(0.25f, 2.5f)).toInt()

    fun paneDurationMs(baseMs: Int): Int = (baseMs / paneSpeed.coerceIn(0.25f, 2.5f)).toInt()

    fun mediaDurationMs(baseMs: Int): Int = (baseMs / mediaSpeed.coerceIn(0.25f, 2.5f)).toInt()

    fun generalDurationMs(baseMs: Int): Int = (baseMs / generalSpeed.coerceIn(0.25f, 2.5f)).toInt()
}
