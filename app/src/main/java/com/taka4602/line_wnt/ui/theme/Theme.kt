package com.taka4602.line_wnt.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.taka4602.line_wnt.data.ThemeMode

/**
 * Expressive-scale corner radii.
 *
 * material3 1.4.0 ships the expressive *components* as public API but keeps
 * `MaterialExpressiveTheme` and `MotionScheme` internal, so the theme itself
 * is a plain [MaterialTheme] with the expressive shape scale spelled out here.
 */
private val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

// ---------------------------------------------------------------------------
// Stock theme — this app's own original look (the developer's dark scheme),
// applied when the UI mode is Stock.  Unchanged from how the app shipped.
// ---------------------------------------------------------------------------

private val StockDarkColorScheme = darkColorScheme(
    primary = Green80,
    onPrimary = Green20,
    primaryContainer = GreenContainer,
    onPrimaryContainer = OnGreenContainer,

    secondary = Mint80,
    onSecondary = Mint20,
    secondaryContainer = MintContainer,
    onSecondaryContainer = Mint80,

    tertiary = Sky80,
    onTertiary = Sky20,
    tertiaryContainer = SkyContainer,
    onTertiaryContainer = Sky80,

    background = Background,
    onBackground = OnSurface,
    surface = Background,
    onSurface = OnSurface,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = OnSurfaceVariant,
    surfaceContainerLowest = SurfaceContainerLowest,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    surfaceContainerHighest = SurfaceContainerHighest,

    outline = Outline,
    outlineVariant = OutlineVariant,

    error = ErrorRed,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,
)

private val StockLightColorScheme = lightColorScheme(
    primary = SkyBluePrimary,
    onPrimary = ColorWhite,
    primaryContainer = SkyBlueContainer,
    onPrimaryContainer = OnSkyBlueContainer,

    secondary = Green40,
    onSecondary = ColorWhite,
    secondaryContainer = GreenContainerLight,
    onSecondaryContainer = OnGreenContainerLight,

    tertiary = Blue40,
    onTertiary = ColorWhite,
    tertiaryContainer = BlueContainerLight,
    onTertiaryContainer = OnBlueContainerLight,

    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightBackground,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = OnSurfaceVariantLight,
    surfaceContainerLowest = ColorWhite,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,

    outline = OutlineLight,
    outlineVariant = LightSurfaceVariant,

    error = LightError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
)

/**
 * The stock (Windows) UI's theme.  Dark was the developer's only scheme;
 * the mode adds System / Light alongside it (the light scheme is the one
 * sampled from the old app in the v1 port).
 */
@Composable
fun LineChromeTheme(
    themeMode: ThemeMode = ThemeMode.Dark,
    chatColorsLight: ChatColors = ChatColors(),
    chatColorsDark: ChatColors = ChatColors(),
    content: @Composable () -> Unit,
) {
    val dark = when (themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark, ThemeMode.Midnight -> true
    }
    val scheme = if (dark) StockDarkColorScheme else StockLightColorScheme
    val chatColors = if (dark) chatColorsDark else chatColorsLight
    // The bars are transparent in stock mode, so their icon colour follows
    // the resolved scheme live (no Activity recreate needed).
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }
    }
    MaterialTheme(
        colorScheme = scheme,
        shapes = ExpressiveShapes,
        typography = Typography,
    ) {
        // See LegacyTheme: bare MaterialTheme leaves LocalContentColor black.
        CompositionLocalProvider(
            LocalContentColor provides scheme.onBackground,
            LocalExtendedColors provides ExtendedColors(
                link = LinkBlue,
                chatBackground = scheme.surface,
                bubbleReceived = scheme.surfaceContainerHigh,
                composerSurface = scheme.surfaceContainer,
                composerField = scheme.surfaceContainerHighest,
                sendActive = Green80,
                listBackground = scheme.background,
                sentBubble = scheme.primaryContainer,
                onSentBubble = scheme.onPrimaryContainer,
                onBubbleReceived = scheme.onSurface,
            ).withChatOverrides(chatColors.background, chatColors.sent, chatColors.received),
            content = content,
        )
    }
}

// ---------------------------------------------------------------------------
// Legacy theme — the old app's (LINE Chrome) theme system, ported from its
// source: three schemes (dark / light / midnight) chosen by ThemeMode, plus
// the extended colours Material has no slot for.  Applied only in Legacy UI
// mode.
// ---------------------------------------------------------------------------

private val LegacyDarkColorScheme = darkColorScheme(
    primary = Green80,
    onPrimary = Green20,
    primaryContainer = GreenContainer,
    onPrimaryContainer = OnGreenContainer,

    secondary = LegacyMint80,
    onSecondary = Mint20,
    secondaryContainer = MintContainer,
    onSecondaryContainer = LegacyMint80,

    tertiary = Sky80,
    onTertiary = Sky20,
    tertiaryContainer = SkyContainer,
    onTertiaryContainer = Sky80,

    background = Background,
    onBackground = OnSurface,
    surface = Background,
    onSurface = OnSurface,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = OnSurfaceVariant,
    surfaceContainerLowest = SurfaceContainerLowest,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    surfaceContainerHighest = SurfaceContainerHighest,

    outline = Outline,
    outlineVariant = OutlineVariant,

    error = ErrorRed,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,
)

/**
 * The dark scheme with its green families turned blue around #00345B;
 * Settings picks which dark.  Everything that was blackish in the green
 * scheme — the background, the surface containers, the outlines — is
 * deliberately identical: only the parts that were green turn blue.
 */
private val LegacyDarkBlueColorScheme = darkColorScheme(
    primary = BluePrimary,
    onPrimary = BlueOnPrimary,
    primaryContainer = BluePrimaryContainer,
    onPrimaryContainer = BlueOnPrimaryContainer,

    secondary = BlueSecondary,
    onSecondary = BlueOnSecondary,
    secondaryContainer = BlueSecondaryContainer,
    onSecondaryContainer = BlueOnSecondaryContainer,

    tertiary = Sky80,
    onTertiary = Sky20,
    tertiaryContainer = SkyContainer,
    onTertiaryContainer = Sky80,

    background = Background,
    onBackground = OnSurface,
    surface = Background,
    onSurface = OnSurface,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = OnSurfaceVariant,
    surfaceContainerLowest = SurfaceContainerLowest,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    surfaceContainerHighest = SurfaceContainerHighest,

    outline = Outline,
    outlineVariant = OutlineVariant,

    error = ErrorRed,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,
)

/** The light counterpart — same roles, same tonal logic; blue accent. */
private val LegacyLightColorScheme = lightColorScheme(
    primary = Blue40,
    onPrimary = OnBlue40,
    primaryContainer = BlueContainerLight,
    onPrimaryContainer = OnBlueContainerLight,

    secondary = Mint40,
    onSecondary = OnMint40,
    secondaryContainer = MintContainerLight,
    onSecondaryContainer = OnMintContainerLight,

    tertiary = Sky40,
    onTertiary = OnSky40,
    tertiaryContainer = SkyContainerLight,
    onTertiaryContainer = OnSkyContainerLight,

    background = BackgroundLight,
    onBackground = OnSurfaceLight,
    surface = BackgroundLight,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    surfaceContainerLowest = SurfaceContainerLowestLight,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    surfaceContainerHighest = SurfaceContainerHighestLight,

    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,

    error = ErrorRedLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
)

/** A true-black variant of the dark scheme — same accents, black surfaces. */
private val LegacyMidnightColorScheme = darkColorScheme(
    primary = Green80,
    onPrimary = Green20,
    primaryContainer = GreenContainer,
    onPrimaryContainer = OnGreenContainer,

    secondary = LegacyMint80,
    onSecondary = Mint20,
    secondaryContainer = MintContainer,
    onSecondaryContainer = LegacyMint80,

    tertiary = Sky80,
    onTertiary = Sky20,
    tertiaryContainer = SkyContainer,
    onTertiaryContainer = Sky80,

    background = MidnightBlack,
    onBackground = OnSurface,
    surface = MidnightBlack,
    onSurface = OnSurface,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = OnSurfaceVariant,
    surfaceContainerLowest = MidnightBlack,
    surfaceContainerLow = MidnightSurfaceContainerLow,
    surfaceContainer = MidnightSurfaceContainer,
    surfaceContainerHigh = MidnightSurfaceContainerHigh,
    surfaceContainerHighest = MidnightSurfaceContainerHighest,

    outline = Outline,
    outlineVariant = OutlineVariant,

    error = ErrorRed,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,
)

/**
 * Colours Material has no slot for: the link colour; the chat-room
 * background; flat-white overrides that only apply in light mode; and the
 * sent-message bubble, kept LINE-green independent of the scheme's accent.
 */
private data class ExtendedColors(
    val link: Color,
    val chatBackground: Color,
    val bubbleReceived: Color,
    val composerSurface: Color,
    val composerField: Color,
    val sendActive: Color,
    val listBackground: Color,
    val sentBubble: Color,
    val onSentBubble: Color,
    val onBubbleReceived: Color,
    /** True when the user has pinned at least one chat colour in Settings. */
    val customColors: Boolean = false,
)

private val LocalExtendedColors = staticCompositionLocalOf {
    ExtendedColors(
        link = LinkBlue,
        chatBackground = Background,
        bubbleReceived = SurfaceContainerHigh,
        composerSurface = SurfaceContainer,
        composerField = SurfaceContainerHighest,
        sendActive = Green80,
        listBackground = Background,
        sentBubble = SentBubbleDark,
        onSentBubble = OnSentBubbleDark,
        onBubbleReceived = Color(0xFFE6E1E5),
    )
}

/** The current theme's link colour — see [ExtendedColors]. */
val MaterialTheme.linkColor: Color
    @Composable get() = LocalExtendedColors.current.link

/** The current theme's chat-room background — see [ExtendedColors]. */
val MaterialTheme.chatBackgroundColor: Color
    @Composable get() = LocalExtendedColors.current.chatBackground

/** The current theme's received-message bubble colour — see [ExtendedColors]. */
val MaterialTheme.bubbleReceivedColor: Color
    @Composable get() = LocalExtendedColors.current.bubbleReceived

/** The current theme's composer row background — see [ExtendedColors]. */
val MaterialTheme.composerSurfaceColor: Color
    @Composable get() = LocalExtendedColors.current.composerSurface

/** The current theme's message text-field colour — see [ExtendedColors]. */
val MaterialTheme.composerFieldColor: Color
    @Composable get() = LocalExtendedColors.current.composerField

/** The current theme's send-button colour once there is text — see [ExtendedColors]. */
val MaterialTheme.sendActiveColor: Color
    @Composable get() = LocalExtendedColors.current.sendActive

/** The current theme's chats-list background — see [ExtendedColors]. */
val MaterialTheme.listBackgroundColor: Color
    @Composable get() = LocalExtendedColors.current.listBackground

/** The current theme's sent-message bubble colour — see [ExtendedColors]. */
val MaterialTheme.sentBubbleColor: Color
    @Composable get() = LocalExtendedColors.current.sentBubble

/** The current theme's text/icon colour on top of [sentBubbleColor]. */
val MaterialTheme.onSentBubbleColor: Color
    @Composable get() = LocalExtendedColors.current.onSentBubble

/** The current theme's text colour on top of [bubbleReceivedColor]. */
val MaterialTheme.onBubbleReceivedColor: Color
    @Composable get() = LocalExtendedColors.current.onBubbleReceived

/** True when the user has pinned at least one chat colour in Settings. */
val MaterialTheme.customChatColors: Boolean
    @Composable get() = LocalExtendedColors.current.customColors

/**
 * A readable text colour to sit on top of this colour: near-black on light
 * colours, white on dark ones.  Used for bubbles the user recoloured, whose
 * paired on-colour the theme cannot know in advance.
 */
fun Color.readableOnColor(): Color =
    if (luminance() > 0.45f) Color(0xFF111111) else Color.White

/** The user's pinned chat colours for one brightness (light or dark). */
data class ChatColors(
    val background: Color? = null,
    val sent: Color? = null,
    val received: Color? = null,
)

/** Applies the user's pinned chat colours over this theme's defaults. */
private fun ExtendedColors.withChatOverrides(
    chatBg: Color?,
    sent: Color?,
    received: Color?,
): ExtendedColors {
    if (chatBg == null && sent == null && received == null) return this
    return copy(
        chatBackground = chatBg ?: chatBackground,
        sentBubble = sent ?: sentBubble,
        onSentBubble = if (sent != null) sent.readableOnColor() else onSentBubble,
        bubbleReceived = received ?: bubbleReceived,
        onBubbleReceived = if (received != null) {
            received.readableOnColor()
        } else {
            onBubbleReceived
        },
        customColors = true,
    )
}

@Composable
fun LegacyTheme(
    themeMode: ThemeMode = ThemeMode.System,
    chatColorsLight: ChatColors = ChatColors(),
    chatColorsDark: ChatColors = ChatColors(),
    darkBaseBlue: Boolean = false,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark, ThemeMode.Midnight -> true
    }
    val midnight = themeMode == ThemeMode.Midnight
    val colorScheme = when {
        midnight -> LegacyMidnightColorScheme
        darkTheme -> if (darkBaseBlue) LegacyDarkBlueColorScheme else LegacyDarkColorScheme
        else -> LegacyLightColorScheme
    }
    val chatColors = if (darkTheme) chatColorsDark else chatColorsLight

    // Edge-to-edge draws content behind the transparent system bars, so
    // their icon colour has to track the theme: dark icons on the light
    // theme, light icons on the dark ones.
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        shapes = ExpressiveShapes,
        typography = Typography,
    ) {
        CompositionLocalProvider(
            LocalContentColor provides colorScheme.onBackground,
            LocalExtendedColors provides ExtendedColors(
                link = if (darkTheme) LinkBlue else LinkBlueLight,
                chatBackground = when {
                    midnight -> MidnightBlack
                    darkTheme -> Background
                    else -> ChatBackgroundLight
                },
                bubbleReceived = when {
                    midnight -> MidnightSurfaceContainerHigh
                    darkTheme -> SurfaceContainerHigh
                    else -> BubbleReceivedLight
                },
                composerSurface = when {
                    midnight -> MidnightBlack
                    darkTheme -> SurfaceContainer
                    else -> ComposerSurfaceLight
                },
                composerField = when {
                    midnight -> MidnightSurfaceContainerHighest
                    darkTheme -> SurfaceContainerHighest
                    else -> ComposerFieldLight
                },
                sendActive = if (darkTheme) Green80 else SendActiveLight,
                listBackground = when {
                    midnight -> MidnightBlack
                    darkTheme -> Background
                    else -> ChatsListBackgroundLight
                },
                sentBubble = if (darkTheme) SentBubbleDark else SentBubbleLight,
                onSentBubble = if (darkTheme) OnSentBubbleDark else OnSentBubbleLight,
                onBubbleReceived = colorScheme.onSurface,
            ).withChatOverrides(chatColors.background, chatColors.sent, chatColors.received),
            content = content,
        )
    }
}
