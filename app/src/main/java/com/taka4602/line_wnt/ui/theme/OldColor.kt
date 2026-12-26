package com.taka4602.line_wnt.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * The old app's (LINE Chrome) palette, ported from its source: the light and
 * midnight values plus the light scheme's accent family.  Roles that the old
 * dark scheme shares with this app's own palette (Green80, Background, the
 * surface-container scale…) live in Color.kt with identical values and are
 * not repeated here.  The one exception is the old dark scheme's secondary,
 * which was pure white where this app's Mint80 is a pale green — kept apart
 * as [LegacyMint80] so neither mode changes the other's colour.
 */
val LegacyMint80 = Color(0xFFFFFFFF)

val Green40 = Color(0xFF16693A)
val OnGreen40 = Color(0xFFFFFFFF)
val GreenContainerLight = Color(0xFFA6F2B4)
val OnGreenContainerLight = Color(0xFF002109)

val Mint40 = Color(0xFF4C6350)
val OnMint40 = Color(0xFFFFFFFF)
val MintContainerLight = Color(0xFFD1EFF2)
val OnMintContainerLight = Color(0xFF0B1F10)

val Sky40 = Color(0xFF3C6472)
val OnSky40 = Color(0xFFFFFFFF)
val SkyContainerLight = Color(0xFFC0E9F9)
val OnSkyContainerLight = Color(0xFF001F27)

val BackgroundLight = Color(0xFFFBFDF7)
val SurfaceContainerLowestLight = Color(0xFFFFFFFF)
val SurfaceContainerLowLight = Color(0xFFF5F8F1)
val SurfaceContainerLight = Color(0xFFEAF1F2)
val SurfaceContainerHighLight = Color(0xFFE9ECE5)
val SurfaceContainerHighestLight = Color(0xFFE3E7DF)
val SurfaceVariantLight = Color(0xFFDEE5DA)
val OnSurfaceLight = Color(0xFF191D18)
val OnSurfaceVariantLight = Color(0xFF414941)
val OutlineLight = Color(0xFF71796F)
val OutlineVariantLight = Color(0xFFC1C9BE)

val LinkBlueLight = Color(0xFF0060A9)

val ErrorRedLight = Color(0xFFBA1A1A)
val ErrorContainerLight = Color(0xFFFFDAD6)
val OnErrorContainerLight = Color(0xFF410002)

/** Chat-room background, light scheme only — a pale tint. */
val ChatBackgroundLight = Color(0xFFBFDFF1)

/** Flat white overrides, light scheme only (old app). */
val BubbleReceivedLight = Color(0xFFFFFFFF)
val ComposerSurfaceLight = Color(0xFFFFFFFF)
val ChatsListBackgroundLight = Color(0xFFFFFFFF)

/** The composer's text field, one step darker than [ComposerSurfaceLight]. */
val ComposerFieldLight = Color(0xFFEDEDED)

/** The send button once there is text to send, light scheme. */
val SendActiveLight = Color(0xFF4E97FF)

/** The light scheme's general accent (blue); dark/midnight keep green. */
val Blue40 = Color(0xFF54B5EB)
val OnBlue40 = Color(0xFFFFFFFF)
val BlueContainerLight = Color(0xFFD1E4FF)
val OnBlueContainerLight = Color(0xFF001D36)

/** Sent-message bubble, kept LINE-green in every scheme. */
val SentBubbleLight = GreenContainerLight
val OnSentBubbleLight = OnGreenContainerLight
val SentBubbleDark = GreenContainer
val OnSentBubbleDark = OnGreenContainer

// --- Midnight scheme: true-black surfaces, dark scheme's accents. ---
val MidnightBlack = Color(0xFF000000)
val MidnightSurfaceContainerLow = Color(0xFF000000)
val MidnightSurfaceContainer = Color(0xFF000000)
val MidnightSurfaceContainerHigh = Color(0xFF1C1C1C)
val MidnightSurfaceContainerHighest = Color(0xFF000000)
