package com.taka4602.line_wnt.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * A dark-only palette built around LINE's green, warmed slightly so the
 * expressive surfaces read as tinted rather than grey.
 */

val Green80 = Color(0xFF7FDC94)
val Green20 = Color(0xFF003919)
val GreenContainer = Color(0xFF00602B)
val OnGreenContainer = Color(0xFFB8F5C4)

val Mint80 = Color(0xFFB3CCB8)
val Mint20 = Color(0xFF1D3524)
val MintContainer = Color(0xFF344E39)

val Sky80 = Color(0xFFA5CDDC)
val Sky20 = Color(0xFF06343F)
val SkyContainer = Color(0xFF234C59)

val Background = Color(0xFF101410)
val SurfaceContainerLowest = Color(0xFF0B0F0B)
val SurfaceContainerLow = Color(0xFF181D18)
val SurfaceContainer = Color(0xFF1C211C)
val SurfaceContainerHigh = Color(0xFF272B26)
val SurfaceContainerHighest = Color(0xFF313631)
val SurfaceVariant = Color(0xFF414941)
val OnSurface = Color(0xFFE0E4DB)
val OnSurfaceVariant = Color(0xFFC1C9BF)
val Outline = Color(0xFF8B938A)
val OutlineVariant = Color(0xFF414941)

/**
 * Links, in message text.
 *
 * Pale for a blue, because it has to clear 4.5:1 against the *sent* bubble as
 * well as the received one — `GreenContainer` is much lighter than the chat
 * background, and a saturated blue that looks right on the darker surface only
 * reaches about 4.3:1 on the green one.  This lands at 5.5:1 there and 10:1 on
 * received.
 */
val LinkBlue = Color(0xFF4D9FFF)

/**
 * The blue accent families for the dark scheme's alternative tone,
 * built around #00345B: they replace only the green families (primary
 * and secondary).  The dark neutrals stay the green scheme's — what
 * was blackish stays blackish.
 */
val BluePrimary = Color(0xFF8FCBFF)
val BlueOnPrimary = Color(0xFF003354)
val BluePrimaryContainer = Color(0xFF004A77)
val BlueOnPrimaryContainer = Color(0xFFCDE8FF)
val BlueSecondary = Color(0xFF9FC2DC)
val BlueOnSecondary = Color(0xFF0E344D)
val BlueSecondaryContainer = Color(0xFF00345B)
val BlueOnSecondaryContainer = Color(0xFFCDE8FF)

val ErrorRed = Color(0xFFFFB4AB)
val ErrorContainer = Color(0xFF93000A)
val OnErrorContainer = Color(0xFFFFDAD6)

/** Deterministic avatar tints for contacts with no profile picture. */
val AvatarTints = listOf(
    Color(0xFF3F6E4B), Color(0xFF4A5F7A), Color(0xFF6E5B3F),
    Color(0xFF6E3F5B), Color(0xFF3F6A6E), Color(0xFF5B4A7A),
)

// -- Ported from the old app (LINE Chrome): its fixed light palette.
// Background and the error tones are the old app's own constants; the sky
// blue primary and its container were sampled from the old app running on
// the user's phone (sign-in button / lock badge).
val SkyBluePrimary = Color(0xFF4EB7EE)
val SkyBlueContainer = Color(0xFFD1E4FF)
val OnSkyBlueContainer = Color(0xFF00325E)
val LightBackground = Color(0xFFFBFDF7)
val LightOnSurface = Color(0xFF1A1C1A)
val LightSurfaceContainerLow = Color(0xFFF5F8F1)
val LightSurfaceContainer = Color(0xFFE9ECE5)
val LightSurfaceContainerHigh = Color(0xFFE3E7DF)
val LightSurfaceContainerHighest = Color(0xFFDEE5DA)
val LightError = Color(0xFFBA1A1A)
val LightErrorContainer = Color(0xFFFFDAD6)
val LightOnErrorContainer = Color(0xFF93000A)
val ColorWhite = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFE0E4DB)
