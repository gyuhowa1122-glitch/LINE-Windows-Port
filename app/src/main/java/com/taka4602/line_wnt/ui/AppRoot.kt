package com.taka4602.line_wnt.ui

import com.taka4602.line_wnt.ui.screens.ChatColorSlot
import android.os.Build
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp as lerpColor
import androidx.compose.ui.util.lerp
import com.taka4602.line_wnt.ui.motion.MotionEasing
import androidx.compose.ui.geometry.Size
import androidx.activity.compose.BackHandler
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterExitState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ShortNavigationBar
import androidx.compose.material3.ShortNavigationBarItem
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.taka4602.line_wnt.R
import com.taka4602.line_wnt.data.LineRepository
import com.taka4602.line_wnt.data.ThemeMode
import com.taka4602.line_wnt.data.UiMode
import com.taka4602.line_wnt.ui.components.FluidGlassNavBar
import com.taka4602.line_wnt.ui.components.FluidNavTab
import com.taka4602.line_wnt.ui.motion.MotionConfig
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.rememberLazyListState
import com.taka4602.line_wnt.ui.motion.rememberScrollReaction
import com.taka4602.line_wnt.ui.theme.listBackgroundColor
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.IntSize
import com.taka4602.line_wnt.ui.components.ExpandingVeil
import com.taka4602.line_wnt.ui.components.rememberExpansion
import com.taka4602.line_wnt.ui.theme.chatBackgroundColor
import com.styropyr0.prismal.sources.rememberPrismalGlassLayer
import com.taka4602.line_wnt.data.LineRepository.AuthState
import com.taka4602.line_wnt.line.Message
import com.taka4602.line_wnt.ui.components.ConnectionBanner
import com.taka4602.line_wnt.ui.components.EmptyState
import com.taka4602.line_wnt.ui.screens.ChatRoomScreen
import com.taka4602.line_wnt.ui.screens.ChatTarget
import com.taka4602.line_wnt.ui.screens.ChatsScreen
import com.taka4602.line_wnt.ui.screens.FriendsScreen
import com.taka4602.line_wnt.ui.screens.LoginScreen
import com.taka4602.line_wnt.ui.screens.MediaViewerScreen
import com.taka4602.line_wnt.ui.screens.ProfileScreen
import com.taka4602.line_wnt.ui.screens.SettingsScreen
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch

/**
 * Where the panes split.
 *
 * A Fold's cover screen is about 340dp wide and its inner one about 670dp, so
 * 600dp puts those two states cleanly either side.  It is a width test rather
 * than a foldable test on purpose: an ordinary phone turned landscape is around
 * 640-900dp and gets the two-pane layout as well, which is the point.
 */
private val TWO_PANE_MIN_WIDTH = 600.dp

/** The list pane tracks the window but stays legible and never hogs it. */
private const val LIST_PANE_FRACTION = 0.38f
private val LIST_PANE_MIN = 280.dp
private val LIST_PANE_MAX = 400.dp

private enum class Tab(val label: String) { Chats("Chats"), Friends("Friends"), Profile("Profile"), Settings("Settings") }

/**
 * What the detail pane is showing, as identity rather than content.
 *
 * The pane rebuilds everything it draws from the mid, so this deliberately
 * carries nothing else.  A [ChatTarget] would have been the obvious state to
 * animate between, but it is a data class over a name and a picture that both
 * arrive a moment after the conversation opens — each arrival would be a new,
 * unequal value, and a seeking transition would restart mid-swipe every time.
 */
private sealed interface Pane {
    val mid: String

    data class Profile(override val mid: String) : Pane
    data class Chat(override val mid: String) : Pane
}

/**
 * How deep a pane sits, so a transition can tell going in from coming out.
 *
 * A profile is reachable both from the list and from a conversation; either way
 * it is the deepest thing on screen, which is all this has to get right.
 */
private fun Pane?.depth() = when (this) {
    null -> 0
    is Pane.Chat -> 1
    is Pane.Profile -> 2
}

/** How long an untouched push or pop runs for. */
private const val PANE_MS = 350

/**
 * How far the pane underneath trails the one sliding over it, as a divisor of
 * the width.  A quarter is enough to read as depth without the two looking like
 * they are on separate rails.
 */
private const val PANE_PARALLAX = 4

/** How dark the covered pane goes once it is fully behind the one above it. */
private const val PANE_DIM = 0.32f

/** How long a stacked pane transition runs purely to keep the leaving pane
 *  composed while the frame-stepped reveal plays (see stepReveal). */
private const val PANE_KEEP_MS = 700

/** The reveal band's own duration dial base (the old app's PUSH_MS). */
private const val PUSH_MS = 300

/** How long a profile push/pop runs (the old app's PROFILE_MS). */
private const val PROFILE_MS = 280

private val PUSH_EASING = CubicBezierEasing(0.2f, 0f, 0f, 1f)

/** Per-frame cap for stepReveal: a stalled frame can never swallow the
 *  reveal — it still visits every value, just over more wall-clock time. */
private const val REVEAL_MAX_STEP_MS = 24L

/** Corner the reveal band starts with, square once it lands flush. */
private const val ZOOM_START_CORNER_DP = 28f

/** Gaussian blur on the band while it moves (px). */
private const val BAND_MAX_BLUR = 8f

/** Share of the reveal over which the room fades in. */
private const val REVEAL_FADE_PORTION = 0.4f

/** The melt at the band's edges, as a share of the band's height. */
private const val BAND_FEATHER_FRACTION = 0.28f
private const val BAND_FEATHER_MAX_DP = 260f
private const val BAND_FEATHER_MIN_DP = 48f

/** How much opacity the band's very edge gives up (DstOut). */
private const val BAND_EDGE_MAX_ERASE = 0.45f

/**
 * The shape of a pane transition, held deliberately straight.
 *
 * A [SeekableTransitionState] seeks by mapping its fraction onto playback time —
 * `playTime = fraction * totalDuration` — and evaluating every child animation
 * there.  So whatever curve lives in here is a curve a dragging finger has to
 * fight, and the library defaults are springs: a spring covers almost all of its
 * travel in the first third of its estimated duration and then spends the rest
 * asymptotically settling within a one-pixel threshold.  Seeked by hand that
 * reads as a pane which races ahead of the thumb, stalls for the back two thirds
 * of the swipe, and jumps on release.  Worse, each spring estimates its own
 * duration, so a fade and a slide in the same transition finish at different
 * fractions and the outgoing pane can be fully transparent a third of the way
 * across.
 *
 * Linear, and identical for every component, means fraction 0.5 is half way
 * across for all of them at once.  The motion curve is not lost, only moved: it
 * belongs to whatever drives the fraction, which is [PANE_MOTION] for a tap and
 * the finger itself for a gesture.
 */
private fun <T> paneSpec(): FiniteAnimationSpec<T> =
    tween(
        if (UiConfig.legacy) MotionConfig.paneDurationMs(PANE_MS) else PANE_MS,
        easing = LinearEasing,
    )

/** The curve a pane travels on when nothing is dragging it. */
private val PANE_MOTION: FiniteAnimationSpec<Float>
    get() = if (UiConfig.legacy) {
        // The old app's push curve and duration, on its pane speed dial.
        tween(MotionConfig.paneDurationMs(300), easing = CubicBezierEasing(0.2f, 0f, 0f, 1f))
    } else {
        tween(PANE_MS, easing = FastOutSlowInEasing)
    }

/**
 * The curve a released gesture finishes on.  Shorter than [PANE_MOTION] and
 * purely decelerating: the finger has already covered most of the distance, so
 * this only has to carry the last of it and come to rest.
 */
private val PANE_SETTLE: FiniteAnimationSpec<Float>
    get() = tween(
        if (UiConfig.legacy) MotionConfig.paneDurationMs(200) else 200,
        easing = LinearOutSlowInEasing,
    )

/**
 * Raw back progress is linear in finger travel, which glues the pane to the
 * thumb and runs it off screen well before the gesture has committed to
 * anything.  This is the cubic Material curves its own predictive back with.
 */
private val PredictiveBackEasing = CubicBezierEasing(0.1f, 0.1f, 0f, 1f)

@Composable
fun AppRoot(
    pendingChatMid: String?,
    onPendingChatConsumed: () -> Unit,
    uiMode: UiMode,
    onUiModeChanged: (UiMode) -> Unit,
    themeMode: ThemeMode,
    onThemeModeChanged: (ThemeMode) -> Unit,
    stockThemeMode: ThemeMode = ThemeMode.System,
    onStockThemeModeChanged: (ThemeMode) -> Unit = {},
    chatBgArgb: Int = 0,
    sentBubbleArgb: Int = 0,
    receivedBubbleArgb: Int = 0,
    onChatColorChanged: (ChatColorSlot, Int) -> Unit = { _, _ -> },
    darkBaseBlue: Boolean = false,
    onDarkBaseBlueChanged: (Boolean) -> Unit = {},
    languageJa: Boolean = true,
    onLanguageChanged: (Boolean) -> Unit = {},
) {
    val auth by LineRepository.auth.collectAsState()

    when (val state = auth) {
        is AuthState.Starting -> Splash()

        is AuthState.LoggedIn -> SignedIn(
            profile = state.profile,
            pendingChatMid = pendingChatMid,
            onPendingChatConsumed = onPendingChatConsumed,
            uiMode = uiMode,
            onUiModeChanged = onUiModeChanged,
            themeMode = themeMode,
            stockThemeMode = stockThemeMode,
            onStockThemeModeChanged = onStockThemeModeChanged,
            chatBgArgb = chatBgArgb,
            sentBubbleArgb = sentBubbleArgb,
            receivedBubbleArgb = receivedBubbleArgb,
            onChatColorChanged = onChatColorChanged,
            darkBaseBlue = darkBaseBlue,
            onDarkBaseBlueChanged = onDarkBaseBlueChanged,
            languageJa = languageJa,
            onLanguageChanged = onLanguageChanged,
            onThemeModeChanged = onThemeModeChanged,
        )

        else -> LoginScreen(
            state = state,
            savedEmail = LineRepository.savedEmail,
            onEmailLogin = LineRepository::loginWithEmail,
            onTokenLogin = LineRepository::loginWithToken,
            onQrLogin = LineRepository::loginWithQr,
            onDismissError = LineRepository::dismissError,
        )
    }
}

@Composable
private fun Splash() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(Modifier.size(48.dp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SignedIn(
    profile: com.taka4602.line_wnt.line.Profile,
    pendingChatMid: String?,
    onPendingChatConsumed: () -> Unit,
    uiMode: UiMode,
    onUiModeChanged: (UiMode) -> Unit,
    themeMode: ThemeMode,
    onThemeModeChanged: (ThemeMode) -> Unit,
    stockThemeMode: ThemeMode = ThemeMode.System,
    onStockThemeModeChanged: (ThemeMode) -> Unit = {},
    chatBgArgb: Int = 0,
    sentBubbleArgb: Int = 0,
    receivedBubbleArgb: Int = 0,
    onChatColorChanged: (ChatColorSlot, Int) -> Unit = { _, _ -> },
    darkBaseBlue: Boolean = false,
    onDarkBaseBlueChanged: (Boolean) -> Unit = {},
    languageJa: Boolean = true,
    onLanguageChanged: (Boolean) -> Unit = {},
) {
    val chats by LineRepository.chats.collectAsState()
    val contacts by LineRepository.contacts.collectAsState()
    val groups by LineRepository.groups.collectAsState()
    val messages by LineRepository.messages.collectAsState()
    val readReceipts by LineRepository.readReceipts.collectAsState()
    val syncing by LineRepository.syncing.collectAsState()
    val status by LineRepository.status.collectAsState()
    val connection by LineRepository.connection.collectAsState()
    val profiles by LineRepository.profiles.collectAsState()
    val resolvedNames by LineRepository.nameMap.collectAsState()
    val sendingImage by LineRepository.sendingImage.collectAsState()
    val media by LineRepository.media.collectAsState()
    val reloadingChat by LineRepository.loadingMessages.collectAsState()

    // Saveable, not just remembered: folding and unfolding a Fold recreates the
    // Activity, and losing the open conversation every time would be miserable.
    // Only the mid is kept — the name and picture are derived below, so they
    // also stay current if the contact is renamed.
    val legacy = uiMode == UiMode.Legacy
    UiConfig.legacy = legacy
    // The bar's glass samples the tab content through this layer.  It wraps
    // the content Column alone — never the Scaffold, which contains the bar —
    // because a capture that contains the bar recurses (see the old app).
    val navBackdrop = rememberPrismalGlassLayer()
    // The tap-origin reveal (legacy, single-pane): the tapped row's window
    // bounds and the mid it was armed for, the layout root's own window
    // offset for rebasing, and the expansion the band grows on — the old
    // app's push, ported from its AppRoot.
    var veilOrigin by remember { mutableStateOf<Rect?>(null) }
    var veilMid by remember { mutableStateOf<String?>(null) }
    var layoutOffset by remember { mutableStateOf(Offset.Zero) }
    val expansion = rememberExpansion()
    // List states live here (not inside the screens) so the glass nav bar
    // can react to whichever list is scrolling under it — the old app's
    // arrangement.
    val chatsListState = rememberLazyListState()
    val friendsListState = rememberLazyListState()
    val settingsScrollState = rememberScrollState()
    val chatsReaction = rememberScrollReaction(chatsListState)
    val friendsReaction = rememberScrollReaction(friendsListState)
    val settingsReaction = rememberScrollReaction(settingsScrollState)
    if (legacy) {
        // Live mirrors, the old app's pattern: Settings writes the store and
        // the motion/glass systems read these on every frame.
        val store = LineRepository.sessionStore
        MotionConfig.menuSpeed = store.animSpeedMenu
        MotionConfig.paneSpeed = store.animSpeedPane
        MotionConfig.mediaSpeed = store.animSpeedMedia
        MotionConfig.generalSpeed = store.animSpeedGeneral
        GlassConfig.level = store.glassLevel
    }

    var tab by rememberSaveable { mutableStateOf(Tab.Chats) }
    if (legacy && tab == Tab.Profile) tab = Tab.Chats
    var openChatMid by rememberSaveable { mutableStateOf<String?>(null) }
    var openProfile by rememberSaveable { mutableStateOf<String?>(null) }
    var openMedia by remember { mutableStateOf<Message?>(null) }

    // Built from the mid on demand rather than held in state, so the pane that
    // is sliding out can still be described after the selection has been
    // cleared — which is exactly the window a back gesture spends animating.
    val chatTargetOf: (String) -> ChatTarget = { mid ->
        val info = profiles[mid]
        val summary = chats.find { it.chatMid == mid }
        ChatTarget(
            mid = mid,
            name = info?.name ?: summary?.name ?: LineRepository.nameOf(mid),
            isGroup = info?.isGroup ?: summary?.isGroup ?: !mid.startsWith("u"),
            picturePath = info?.picturePath
                ?: summary?.picturePath
                ?: LineRepository.pictureOf(mid),
        )
    }

    // Profile over conversation: opening someone's profile from a chat leaves
    // the chat underneath it, and closing it comes back to the chat.
    val pane: Pane? = openProfile?.let(Pane::Profile) ?: openChatMid?.let(Pane::Chat)

    // The reveal driver, the old app's bookkeeping: a chat opened from a
    // tapped row steps the band open; a pop from a tap-opened pane replays
    // it in reverse while the pane is still composed; anything else parks
    // the progress at 1 (identity clip) and drops the stale origin so a
    // later non-tap open cannot inherit it.  The pane's *kind* is part of
    // the key: Chat(mid) and Profile(mid) share a mid, and pushing a
    // profile must not replay the chat's row reveal over it.
    val paneMid = pane?.mid
    LaunchedEffect(paneMid, veilMid, pane is Pane.Chat) {
        if (!legacy) return@LaunchedEffect
        if (pane is Pane.Chat && paneMid != null && paneMid == veilMid && veilOrigin != null) {
            stepReveal(expansion, from = 0f, to = 1f)
        } else if (paneMid == null && veilOrigin != null) {
            // The origin deliberately stays set: the pane outlives the
            // collapse (see PANE_KEEP_MS), and clearing it here would hand
            // that still-composed pane to the no-origin fallback.
            stepReveal(expansion, from = 1f, to = 0f)
        } else {
            expansion.snapTo(1f)
            veilOrigin = null
            veilMid = null
        }
    }

    // Keyed on the resolved-name map so a name that lands late — a stranger's
    // profile being opened — repaints every label it was drawn into as a MID.
    val nameOf: (String?) -> String = remember(resolvedNames) {
        { mid -> LineRepository.nameOf(mid) }
    }
    var notificationsEnabled by remember {
        mutableStateOf(LineRepository.sessionStore.notificationsEnabled)
    }
    var muteBuddyNotifications by remember {
        mutableStateOf(LineRepository.sessionStore.muteBuddyNotifications)
    }
    val snackbar = remember { SnackbarHostState() }

    // A notification tap arrives as an Intent extra.  Naming is no longer this
    // effect's problem — chatTargetOf derives that from the mid.
    LaunchedEffect(pendingChatMid) {
        val mid = pendingChatMid ?: return@LaunchedEffect
        openChatMid = mid
        onPendingChatConsumed()
    }

    val lifecycle = LocalLifecycleOwner.current.lifecycle

    // Claiming the open chat has to happen on every resume, not just when the
    // selection changes.  Backgrounding gives the chat up so an incoming message
    // notifies instead of being folded in silently, and coming back to the same
    // mid is not a state change — so keyed on the selection alone this never ran
    // again, and watchOpenChat's refresh loop stayed dead until the reload
    // button was pressed.
    LaunchedEffect(lifecycle, openChatMid, pendingChatMid) {
        // A notification tap resumes us still pointing at the previously open
        // chat and redirects a beat later.  Claiming during that beat fetches
        // the wrong conversation and, worse, cancels its notification out of the
        // tray — so sit the resume out until the pending target has landed.
        if (pendingChatMid != null) return@LaunchedEffect
        val mid = openChatMid ?: return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            LineRepository.openChatMid = mid
            // The long-poll dies quietly while backgrounded, so nothing that
            // arrived in the meantime can be trusted to have landed.
            LineRepository.loadMessages(mid)
            LineRepository.clearUnread(mid)
            try {
                awaitCancellation()
            } finally {
                // Guarded: switching straight from one chat to another cancels
                // this after the incoming effect has already staked its claim,
                // and an unconditional clear would wipe the new mid.
                if (LineRepository.openChatMid == mid) LineRepository.openChatMid = null
            }
        }
    }

    // Coming back to the chat list should show current state.  Without this the
    // list only ever moves when the refresh button is pressed, which makes a
    // stalled long-poll indistinguishable from a broken app.
    LaunchedEffect(lifecycle, tab, openChatMid) {
        if (tab != Tab.Chats || openChatMid != null) return@LaunchedEffect
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            LineRepository.refreshChatsIfStale()
        }
    }

    LaunchedEffect(status) {
        status?.let {
            snackbar.showSnackbar(it)
            LineRepository.dismissError()
        }
    }

    // The viewer is the top layer and the only one that early-returns, so it
    // takes back on its own.  Nothing is composed behind it to preview, so this
    // stays an ordinary handler; the panes below get the predictive treatment.
    BackHandler(enabled = openMedia != null) { openMedia = null }


    // Both layouts render the same two panes; only their arrangement differs,
    // so the panes are defined once here and placed twice below.
    //
    // `shown` is passed in rather than read from state because the stacked
    // layout animates between panes — the outgoing one has to keep drawing what
    // it had, not what has just been selected.
    val detailPane: @Composable (shown: Pane?, sideBySide: Boolean) -> Unit = { shown, sideBySide ->
        if (shown is Pane.Profile) {
            val mid = shown.mid
            ProfileScreen(
                mid = mid,
                profile = profiles[mid],
                participants = LineRepository.participantsOf(mid),
                nameOf = nameOf,
                pictureOf = LineRepository::pictureOf,
                onLoad = LineRepository::loadProfile,
                onBack = { openProfile = null },
                onOpenChat = { mid ->
                    veilOrigin = null
                    veilMid = null
                    openProfile = null
                    openChatMid = mid
                },
                onOpenProfile = { openProfile = it },
                onResolveNames = LineRepository::resolveNames,
            )
        } else if (shown is Pane.Chat) {
            val mid = shown.mid
            ChatRoomScreen(
                target = chatTargetOf(mid),
                messages = messages[mid].orEmpty(),
                receipts = readReceipts[mid].orEmpty(),
                members = LineRepository.participantsOf(mid),
                selfMid = profile.mid,
                nameOf = nameOf,
                pictureOf = LineRepository::pictureOf,
                onBack = { openChatMid = null },
                onSend = { text, replyTo -> LineRepository.send(mid, text, replyTo) },
                onSendSticker = { pack, stickerId -> LineRepository.sendSticker(mid, pack, stickerId) },
                onLoadStickerPacks = LineRepository::getStickerPacks,
                onUnsend = { it.id?.let { id -> LineRepository.unsend(mid, id) } },
                onMarkRead = { LineRepository.sendReadReceipt(mid) },
                onOpenProfile = { openProfile = it },
                onSendImage = { LineRepository.sendMedia(mid, it) },
                sendingImage = sendingImage,
                mediaState = { media[LineRepository.mediaKey(it.id, preview = true)] },
                onRequestMedia = { LineRepository.requestMedia(it, preview = true) },
                onRetryMedia = { LineRepository.retryMedia(it, preview = true) },
                onOpenMedia = { openMedia = it },
                onReload = { LineRepository.reloadConversation(mid) },
                reloading = reloadingChat,
                onStatus = LineRepository::showStatus,
                onResolveNames = LineRepository::resolveNames,
                // Side by side both panes are on screen at once, and two hosts
                // sharing one state would show the same message twice.
                snackbarHost = if (sideBySide) ({ }) else ({ SnackbarHost(snackbar) }),
            )
        } else {
            EmptyState(
                title = t("Nothing open"),
                subtitle = t("Pick a conversation from the list."),
                modifier = Modifier.fillMaxSize(),
            )
        }
    }

    val tabBar: @Composable () -> Unit = {
                    CenterAlignedTopAppBar(
                        title = { Text(t(tab.label)) },
                        actions = {
                            if (tab == Tab.Chats) {
                                // Clears the dots and nothing else — no read
                                // receipt goes out, so nobody is told anything.
                                IconButton(
                                    onClick = { LineRepository.clearAllUnread() },
                                    enabled = chats.any { it.unreadCount > 0 },
                                ) {
                                    Icon(
                                        painterResource(R.drawable.ic_done_all),
                                        contentDescription = t("Clear all unread badges"),
                                    )
                                }
                            }
                            IconButton(
                                onClick = { LineRepository.refreshChats() },
                                enabled = !syncing,
                            ) {
                                if (syncing) {
                                    CircularProgressIndicator(Modifier.size(24.dp))
                                } else {
                                    Icon(Icons.Filled.Refresh, contentDescription = t("Refresh"))
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer
                        ),
                    )
    }

    val tabBody: @Composable (PaddingValues) -> Unit = { padding ->
                // The banner sits below the app bar and above the tab content,
                // so the scaffold's top inset goes on the Column and only the
                // bottom inset is handed to the list.
                Column(
                    Modifier.padding(top = padding.calculateTopPadding()),
                ) {
                    ConnectionBanner(connection)
                    val body = PaddingValues(bottom = padding.calculateBottomPadding())

                    when (tab) {
                        Tab.Chats -> ChatsScreen(
                            backdrop = if (legacy) navBackdrop else null,
                            listState = chatsListState,
                            chats = chats,
                            contentPadding = body,
                            onOpenChatAt = if (legacy) {
                                { summary, bounds ->
                                    veilOrigin = bounds
                                    veilMid = summary.chatMid
                                    openChatMid = summary.chatMid
                                    openProfile = null
                                }
                            } else {
                                null
                            },
                            onOpenChat = { summary ->
                                veilOrigin = null
                                veilMid = null
                                openChatMid = summary.chatMid
                                // Side by side the detail pane shows whichever
                                // of the two is set, so a stale profile would
                                // hide the chat just picked.
                                openProfile = null
                            },
                            onMarkRead = { summary ->
                                LineRepository.sendReadReceipt(
                                    summary.chatMid, summary.lastMessage?.id)
                            },
                            onClearUnread = { summary ->
                                LineRepository.clearUnread(summary.chatMid)
                            },
                        )

                        Tab.Friends -> FriendsScreen(
                            backdrop = if (legacy) navBackdrop else null,
                            listState = friendsListState,
                            contacts = contacts,
                            groups = groups,
                            contentPadding = body,
                            onOpenProfile = { openProfile = it },
                            onOpenProfileAt = if (legacy) {
                                { mid, bounds ->
                                    veilOrigin = bounds
                                    veilMid = mid
                                    openProfile = mid
                                }
                            } else {
                                null
                            },
                        )

                        // Never the active tab — tapping it opens your
                        // profile as a pane instead (see the nav bar).
                        Tab.Profile -> Unit

                        Tab.Settings -> SettingsScreen(
                            uiMode = uiMode,
                            onUiModeChanged = onUiModeChanged,
                            themeMode = themeMode,
                            onThemeModeChanged = onThemeModeChanged,
                            stockThemeMode = stockThemeMode,
                            onStockThemeModeChanged = onStockThemeModeChanged,
                            chatBgArgb = chatBgArgb,
                            sentBubbleArgb = sentBubbleArgb,
                            receivedBubbleArgb = receivedBubbleArgb,
                            onChatColorChanged = onChatColorChanged,
                            darkBaseBlue = darkBaseBlue,
                            onDarkBaseBlueChanged = onDarkBaseBlueChanged,
                            languageJa = languageJa,
                            onLanguageChanged = onLanguageChanged,
                            backdrop = if (legacy) navBackdrop else null,
                            scrollState = settingsScrollState,
                            profile = profile,
                            contentPadding = body,
                            notificationsEnabled = notificationsEnabled,
                            muteBuddyNotifications = muteBuddyNotifications,
                            connection = connection,
                            onNotificationsChanged = {
                                notificationsEnabled = it
                                LineRepository.sessionStore.notificationsEnabled = it
                            },
                            onMuteBuddyChanged = {
                                muteBuddyNotifications = it
                                LineRepository.sessionStore.muteBuddyNotifications = it
                            },
                            onLogout = LineRepository::logout,
                        )
                    }
                }
    }

    // The tab bar belongs to the list, not to the window, so this is the whole
    // left-hand side in both layouts — same bar, same place, just narrower when
    // there is a conversation beside it.
    val listPane: @Composable (Modifier) -> Unit = { modifier ->
        Scaffold(
            modifier = modifier,
            containerColor = if (legacy) {
                MaterialTheme.listBackgroundColor
            } else {
                MaterialTheme.colorScheme.background
            },
            topBar = tabBar,
            bottomBar = {
                if (legacy) {
                    val legacyTabs = listOf(Tab.Chats, Tab.Friends, Tab.Settings)
                    FluidGlassNavBar(
                        tabs = legacyTabs.map { FluidNavTab(it.icon(), t(it.label)) },
                        selectedIndex = legacyTabs.indexOf(tab),
                        onSelected = { tab = legacyTabs[it] },
                        backdrop = navBackdrop,
                        reaction = when (tab) {
                            Tab.Chats -> chatsReaction
                            Tab.Friends -> friendsReaction
                            Tab.Settings -> settingsReaction
                            Tab.Profile -> chatsReaction
                        },
                    )
                } else {
                ShortNavigationBar {
                    Tab.entries.forEach { entry ->
                        ShortNavigationBarItem(
                            // "Profile" is a shortcut, not a tab with a body:
                            // it opens your own profile as a pane, and the
                            // pane's back puts the previous tab back under it.
                            selected = entry != Tab.Profile && tab == entry,
                            onClick = {
                                if (entry == Tab.Profile) openProfile = profile.mid
                                else tab = entry
                            },
                            icon = { Icon(entry.icon(), contentDescription = t(entry.label)) },
                            label = { Text(t(entry.label)) },
                        )
                    }
                }
                }
            },
            snackbarHost = { SnackbarHost(snackbar) },
            content = tabBody,
        )
    }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .onGloballyPositioned {
                layoutOffset = it.positionInWindow()
            },
    ) {
        // Captured here because Row's scope shadows BoxWithConstraintsScope.
        val windowWidth = maxWidth

        // Where back lands: out of a profile opened from a conversation is that
        // conversation, and out of anything else is the list — or, side by side,
        // the empty state standing in for it.
        val under: Pane? =
            if (pane is Pane.Profile) openChatMid?.let(Pane::Chat) else null

        // `pane is Pane.Profile` is the same test as `openProfile != null`,
        // since that is what pane is derived from.
        val closePane = {
            if (pane is Pane.Profile) openProfile = null else openChatMid = null
        }

        if (windowWidth >= TWO_PANE_MIN_WIDTH) {
            Row(Modifier.fillMaxSize()) {
                listPane(
                    Modifier.width(
                        (windowWidth * LIST_PANE_FRACTION).coerceIn(LIST_PANE_MIN, LIST_PANE_MAX)
                    )
                )
                VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                // The list is not going anywhere, so the swipe is scoped to the
                // detail pane: the conversation slides off toward the right edge
                // and the empty state — or the conversation a profile was opened
                // from — comes up underneath it.  Same motion as the stacked
                // layout, played out in a narrower box.
                // Clipped, because a sliding pane is *translated* rather than
                // resized and will happily draw outside the box it belongs to.
                // Stacked that spill goes off-screen and nobody sees it; here
                // it lands on the list, which is how the covered pane's dim
                // ended up as a dark band sitting over the conversation list.
                Box(Modifier.weight(1f).clipToBounds()) {
                    SeekablePanes(pane, under, closePane) { shown, _ ->
                        detailPane(shown, true)
                    }
                }
            }
        } else {
            SeekablePanes(
                pane, under, closePane,
                usePaneMotion = !legacy,
                backEnabled = openMedia == null,
            ) { shown, revealed ->
                if (shown != null) {
                    if (legacy) {
                        RevealBand(
                            revealed = revealed,
                            origin = veilOrigin,
                            expansion = expansion,
                            layoutOffset = layoutOffset,
                        ) {
                            detailPane(shown, false)
                        }
                    } else {
                        detailPane(shown, false)
                    }
                } else {
                    listPane(Modifier)
                }
            }
        }

        // The viewer is the top layer, drawn last inside this Box so the
        // conversation stays composed underneath and keeps its scroll
        // position and draft.  (It used to be emitted with an early return
        // further up, which un-composed the panes while it was open and
        // reset the chat to the newest message on close.)
        openMedia?.let { message ->
            MediaViewerScreen(
                message = message,
                state = media[LineRepository.mediaKey(message.id, preview = false)],
                onRequest = { LineRepository.requestMedia(message, preview = false) },
                onClose = { openMedia = null },
            )
        }
    }
}

/**
 * The pane stack, with a back gesture that can be scrubbed by hand.
 *
 * Seekable rather than fire-and-forget: the same transition a tap plays through
 * is the one a back gesture drives, so letting go part-way rewinds it instead of
 * having to jump.
 *
 * Used by both layouts.  Stacked, [content] draws the whole window and the pane
 * underneath is the list.  Side by side it draws only the detail pane, the list
 * sits beside it untouched, and the thing underneath is the empty state — the
 * surface leaving the screen is smaller, but it is the same surface leaving in
 * the same direction, so back feels identical whichever way the device is open.
 *
 * @param under where a committed gesture lands, which is not always null: a
 *   profile opened from a conversation goes back to that conversation.
 * @param onCommitted clears the selection, once the animation has arrived.
 */
/**
 * Plays the reveal from [from] to [to], one *drawn frame* at a time.
 * Progress advances per frame rather than per millisecond of wall clock,
 * with each step clamped to [REVEAL_MAX_STEP_MS], so a stalled or janky
 * frame can never swallow the animation: the reveal still visits every
 * value and still arrives, it just takes a little longer in wall-clock
 * time on a busy device.  (A spec-driven `animateTo` cannot do this — it
 * is defined against elapsed time, which is exactly what a main-thread
 * stall consumes.)  Ported from the old app.
 */
private suspend fun stepReveal(
    expansion: Animatable<Float, AnimationVector1D>,
    from: Float,
    to: Float,
) {
    expansion.snapTo(from)
    val span = to - from
    var progress = 0f
    var previous = 0L
    // The reveal is the stacked layout's actual pane transition, so it has
    // to honour the pane speed dial.
    val pushMs = MotionConfig.paneDurationMs(PUSH_MS).coerceAtLeast(1)
    while (progress < 1f) {
        val now = withFrameNanos { it }
        if (previous != 0L) {
            val elapsed = ((now - previous) / 1_000_000L).coerceIn(0L, REVEAL_MAX_STEP_MS)
            progress = (progress + elapsed.toFloat() / pushMs).coerceAtMost(1f)
        }
        previous = now
        expansion.snapTo(from + span * PUSH_EASING.transform(progress))
    }
}

/**
 * The old app's tap-origin reveal, wrapped around a stacked detail pane:
 * the pane renders at full size but is *clipped* to a band that starts as
 * the tapped row and grows vertically until it covers the window, its
 * leading edges melting into the room's own background while a soft blur
 * rides the motion.  The list underneath is untouched — no fade, no
 * scale — so the growth literally paints the room over the list.  With no
 * tap origin the pane simply fades with the pane transition ([revealed]).
 * All clip values are read inside draw lambdas, so a changing progress
 * invalidates only the draw phase.
 */
@Composable
private fun RevealBand(
    revealed: () -> Float,
    origin: Rect?,
    expansion: Animatable<Float, AnimationVector1D>,
    layoutOffset: Offset,
    content: @Composable () -> Unit,
) {
    val revealClip = remember { Path() }
    // The room's own background: what the band's leading edges melt into
    // once it has left the row.
    val roomFace = MaterialTheme.chatBackgroundColor
    // The surface the reveal starts from — the list background the tapped
    // row sits on.  Melting from *this* colour to the room's is what makes
    // the band read as the row's own material opening out, rather than a
    // different sheet arriving over it.
    val listFace = MaterialTheme.listBackgroundColor
    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer {
                // Offscreen so the edge erase (a DstOut gradient, see the
                // draw below) can take opacity from this pane's own pixels
                // without touching the list.
                compositingStrategy = CompositingStrategy.Offscreen
                if (origin == null) {
                    // Fallback for entry paths with no tap origin
                    // (notification, restore): fade with the pane
                    // transition instead of hanging full-screen and cutting.
                    alpha = revealed()
                } else {
                    // The band stays opaque for the bulk of the transition
                    // and only dissolves in the slice nearest the row, so
                    // a shrinking room never reads as a ghost of the list
                    // underneath.
                    val e = expansion.value.coerceIn(0f, 1f)
                    alpha = (e / REVEAL_FADE_PORTION).coerceIn(0f, 1f)
                }
                // A soft gaussian blur on the band while it moves, and a
                // residual touch of it while the pane transition finishes,
                // so a fully expanded band still has soft top and bottom
                // edges and resolves without a pop.
                if (origin != null &&
                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                ) {
                    val be = expansion.value.coerceIn(0f, 1f)
                    val settle = 1f - revealed().coerceIn(0f, 1f)
                    val blur = BAND_MAX_BLUR *
                        (4f * be * (1f - be) + settle)
                    renderEffect = if (blur >= 0.5f) {
                        BlurEffect(blur, blur, TileMode.Decal)
                    } else {
                        null
                    }
                }
            }
            .drawWithContent {
                val o = origin
                if (o != null) {
                    val e = expansion.value.coerceIn(0f, 1f)
                    // The band's top and bottom edges walk from the row's
                    // own top/bottom to the window's; it is always full
                    // width, so the reveal is purely vertical.
                    val top = lerp(o.top - layoutOffset.y, 0f, e)
                    val bottom = lerp(o.bottom - layoutOffset.y, size.height, e)
                    // Rounded at the start, square once the band lands
                    // flush with the screen edges.
                    val corner = ZOOM_START_CORNER_DP.dp.toPx() * (1f - e)
                    revealClip.rewind()
                    revealClip.addRoundRect(
                        RoundRect(
                            rect = Rect(0f, top, size.width, bottom),
                            topLeft = CornerRadius(corner),
                            topRight = CornerRadius(corner),
                            bottomLeft = CornerRadius(corner),
                            bottomRight = CornerRadius(corner),
                        ),
                    )
                    clipPath(revealClip) {
                        this@drawWithContent.drawContent()
                        // Melt the band's leading edges into the room's
                        // own background colour, inside the band: the top
                        // and bottom (and with them the corners) lose
                        // their visible edge without ever exposing the
                        // list behind — unlike an alpha erase, which leaks
                        // the list through the strips.
                        //
                        // The melt is scaled by `settle`, the pane
                        // transition's remaining fraction, so it is at full
                        // strength while the band moves and resolves to
                        // nothing exactly as the room takes over the
                        // screen.
                        val settle = (1f - revealed().coerceIn(0f, 1f))
                        // The softened stretch is a *share of the band's
                        // height*, not a fixed strip: the band blends into
                        // the surface behind it over a large area rather
                        // than showing a thin soft edge.
                        val bandHeight = (bottom - top).coerceAtLeast(0f)
                        val soft = (bandHeight * BAND_FEATHER_FRACTION)
                            .coerceIn(
                                BAND_FEATHER_MIN_DP.dp.toPx(),
                                BAND_FEATHER_MAX_DP.dp.toPx(),
                            )
                            .coerceAtMost(bandHeight / 2f) * settle
                        if (soft > 1f && roomFace.alpha > 0f) {
                            // The face colour walks from the row's own
                            // surface to the room's background as the band
                            // leaves the row.
                            val faceColor = lerpColor(listFace, roomFace, e)
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(faceColor, Color.Transparent),
                                    startY = top,
                                    endY = top + soft,
                                ),
                                topLeft = Offset(0f, top),
                                size = Size(size.width, soft),
                            )
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, faceColor),
                                    startY = bottom - soft,
                                    endY = bottom,
                                ),
                                topLeft = Offset(0f, bottom - soft),
                                size = Size(size.width, soft),
                            )
                            // A thin specular line right at the leading
                            // edge — the same faint white wash the nav
                            // bar's glass uses, so the boundary reads as
                            // lit glass rather than a cut.  It rides
                            // `settle` like the melt.
                            val spec = Color.White.copy(
                                alpha = 0.10f * settle,
                            )
                            val line = soft * 0.35f
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(spec, Color.Transparent),
                                    startY = top,
                                    endY = top + line,
                                ),
                                topLeft = Offset(0f, top),
                                size = Size(size.width, line),
                            )
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, spec),
                                    startY = bottom - line,
                                    endY = bottom,
                                ),
                                topLeft = Offset(0f, bottom - line),
                                size = Size(size.width, line),
                            )
                            // Then give up some opacity at the very edge,
                            // so the softness reads as translucency rather
                            // than a flat tint.  DstOut only subtracts
                            // from this pane's own pixels (the layer is
                            // offscreen), so the list keeps its own alpha
                            // untouched.
                            val erase = Color.Black.copy(alpha = BAND_EDGE_MAX_ERASE)
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(erase, Color.Transparent),
                                    startY = top,
                                    endY = top + soft,
                                ),
                                topLeft = Offset(0f, top),
                                size = Size(size.width, soft),
                                blendMode = BlendMode.DstOut,
                            )
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, erase),
                                    startY = bottom - soft,
                                    endY = bottom,
                                ),
                                topLeft = Offset(0f, bottom - soft),
                                size = Size(size.width, soft),
                                blendMode = BlendMode.DstOut,
                            )
                        }
                    }
                } else {
                    drawContent()
                }
            },
    ) {
        content()
    }
}

@Composable
private fun SeekablePanes(
    pane: Pane?,
    under: Pane?,
    onCommitted: () -> Unit,
    usePaneMotion: Boolean = true,
    backEnabled: Boolean = true,
    content: @Composable (Pane?, () -> Float) -> Unit,
) {
    // Seeded with whatever is already open rather than with the list, so this
    // settles where it starts.  Closing the media viewer recomposes the caller
    // from scratch (it early-returns, disposing the whole thing), and from a
    // null seed that arrives as a conversation sliding in over a list nobody
    // navigated to.  Same for a restore after process death, where the open mid
    // outlives the state here.
    val paneState = remember { SeekableTransitionState(pane) }

    LaunchedEffect(pane) {
        if (paneState.targetState != pane) {
            paneState.animateTo(
                pane,
                if (usePaneMotion) {
                    PANE_MOTION
                } else {
                    // A longer, linear timeline purely to keep the leaving
                    // pane composed while the frame-stepped reveal plays
                    // (see PANE_KEEP_MS).
                    tween(MotionConfig.paneDurationMs(PANE_KEEP_MS), easing = LinearEasing)
                },
            )
        }
    }

    // Every animation a gesture leaves behind runs here rather than in the
    // gesture's own coroutine.  PredictiveBackHandler cancels that coroutine
    // outright — its cleanup does `channel.cancel()` *and* `job.cancel()` —
    // both when the swipe is abandoned and when a second swipe starts on top of
    // the first.  A suspending animateTo in a cancelled job throws at its first
    // suspension point and never draws a frame, which is what leaves a pane
    // stranded half way across the screen with nothing left running to finish
    // it.
    val paneScope = rememberCoroutineScope()

    if (usePaneMotion) {
        PredictiveBackHandler(enabled = pane != null) { progress ->
            try {
                progress.collect {
                    paneState.seekTo(PredictiveBackEasing.transform(it.progress), under)
                }
                // Committed.  The animation is finished off the state it is already
                // seeking to, and only then is the selection cleared — clearing
                // first would restart the effect above against a transition that
                // has already arrived, which reads as "no work to do" and leaves
                // the pane frozen mid-swipe.  Both halves go to paneScope together
                // so that a swipe interrupting this one cannot land between them
                // and strand the selection open under a finished animation.
                paneScope.launch {
                    paneState.animateTo(under, PANE_SETTLE)
                    onCommitted()
                }
            } catch (cancelled: CancellationException) {
                // Abandoned, so wind back to where it began.  Nothing to rethrow:
                // this coroutine is already cancelled, which is exactly why the
                // rewind is handed to paneScope.
                paneScope.launch {
                    paneState.animateTo(paneState.currentState, PANE_SETTLE)
                }
            }
        }
    } else {
        // No seek preview in the reveal layout: the pane swaps in one
        // settled state, and the reveal band collapses back onto the
        // tapped row as its transition.  Disabled while the media
        // viewer is up, so the viewer's own handler takes the press.
        BackHandler(enabled = pane != null && backEnabled) { onCommitted() }
    }

    rememberTransition(paneState, label = "pane").AnimatedContent(
        transitionSpec = {
            // Going deeper slides the new pane over what was there; coming back
            // slides it off and eases the pane underneath in from a slight
            // parallax, so the two directions do not look like the same push
            // twice.
            if (!usePaneMotion) {
                if (targetState is Pane.Profile || initialState is Pane.Profile) {
                    // A profile has no tapped row to grow out of, so it
                    // does not get the reveal band: a plain cross-fade
                    // with a whisper of scale.
                    val settle = tween<Float>(
                        MotionConfig.paneDurationMs(PROFILE_MS),
                        easing = MotionEasing.decelerate,
                    )
                    val leave = tween<Float>(
                        MotionConfig.paneDurationMs(PROFILE_MS),
                        easing = MotionEasing.accelerate,
                    )
                    ContentTransform(
                        targetContentEnter = fadeIn(settle) +
                            scaleIn(initialScale = 0.985f, animationSpec = settle),
                        initialContentExit = fadeOut(leave) +
                            scaleOut(targetScale = 0.995f, animationSpec = leave),
                        targetContentZIndex = targetState.depth().toFloat(),
                        sizeTransform = null,
                    )
                } else {
                    // The reveal clip is the transition's only visual, so
                    // both fades are no-ops on alpha — but they must still
                    // last the whole transition: a snap here would finish
                    // instantly, and AnimatedContent unmounts a pane the
                    // moment its exit completes (the list would vanish on
                    // the first frame, and the room would vanish before
                    // its band could collapse on the way back).
                    ContentTransform(
                        targetContentEnter = fadeIn(snap()),
                        initialContentExit = fadeOut(
                            tween(
                                MotionConfig.paneDurationMs(PANE_KEEP_MS),
                                easing = LinearEasing,
                            ),
                            targetAlpha = 1f,
                        ),
                        targetContentZIndex = targetState.depth().toFloat(),
                        sizeTransform = null,
                    )
                }
            } else {
            val deeper = targetState.depth() > initialState.depth()
            ContentTransform(
                targetContentEnter = slideInHorizontally(paneSpec()) {
                    if (deeper) it else -it / PANE_PARALLAX
                },
                initialContentExit = slideOutHorizontally(paneSpec()) {
                    if (deeper) -it / PANE_PARALLAX else it
                },
                // Depth alone decides what draws on top, which holds in both
                // directions because each pane keeps the z-index it entered
                // under.  Left at the default every pane sits at zero and ties
                // break by arrival order, so a pop paints the arriving list over
                // the conversation that is still sliding off it.
                targetContentZIndex = targetState.depth().toFloat(),
                // Both panes fill the same box, so there is no size to animate —
                // and the default would spring the container and clip whichever
                // pane is mid-slide.
                sizeTransform = null,
            )
            }
        },
    ) { shown ->
        // Nothing fades: a pane that thins out on its way past shows whatever is
        // behind it. Depth is carried by the one underneath going dark instead,
        // which is also what stops the parallax from looking like two unrelated
        // things moving at once.
        //
        // Whichever of the two panes is shallower is the covered one, in both
        // directions — a push and a pop differ only in which of them is the one
        // arriving.
        val covered = shown.depth() <
            maxOf(paneState.currentState.depth(), paneState.targetState.depth())
        val onScreen by transition.animateFloat(
            transitionSpec = { paneSpec() },
            label = "onScreen",
        ) { if (it == EnterExitState.Visible) 1f else 0f }

        Box(
            Modifier
                .fillMaxSize()
                // The dim below darkens whatever the pane drew, so the pane has
                // to have drawn something.  Every pane here is an opaque
                // Scaffold except the empty state, which is a bare Box — over
                // that, the black went straight onto the window and read as a
                // shadow sliding about rather than a surface in shade.
                .background(if (usePaneMotion) MaterialTheme.colorScheme.background else Color.Transparent)
                // Read in the draw lambda, so scrubbing the dim costs a redraw
                // rather than a recomposition of the whole pane.
                .drawWithContent {
                    drawContent()
                    if (usePaneMotion && covered) {
                        drawRect(Color.Black, alpha = (1f - onScreen) * PANE_DIM)
                    }
                }
        ) {
            content(shown, { onScreen })
        }
    }
}

private fun Tab.icon() = when (this) {
    Tab.Chats -> Icons.Filled.Home
    Tab.Friends -> Icons.Filled.Person
    Tab.Profile -> Icons.Filled.AccountCircle
    Tab.Settings -> Icons.Filled.Settings
}
