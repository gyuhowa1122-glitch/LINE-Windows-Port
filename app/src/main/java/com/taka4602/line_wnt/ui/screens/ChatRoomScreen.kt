package com.taka4602.line_wnt.ui.screens

import com.taka4602.line_wnt.ui.theme.onBubbleReceivedColor
import com.taka4602.line_wnt.ui.theme.customChatColors
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.taka4602.line_wnt.R
import com.taka4602.line_wnt.data.LineRepository.MediaState
import com.taka4602.line_wnt.line.ContentType
import com.taka4602.line_wnt.line.Message
import com.taka4602.line_wnt.line.MessageRelationType
import com.taka4602.line_wnt.line.StickerPack
import com.styropyr0.prismal.PrismalBackdrop
import com.styropyr0.prismal.sources.prismalGlassLayer
import com.styropyr0.prismal.drawPrismalGlass
import com.styropyr0.prismal.effects.applyPrismalGlassEffects
import com.styropyr0.prismal.shapes.PrismalRoundedRectangle
import com.styropyr0.prismal.sources.PrismalGlassLayer
import com.styropyr0.prismal.sources.rememberPrismalGlassLayer
import com.styropyr0.prismal.specular.PrismalSpecular
import com.taka4602.line_wnt.ui.theme.composerSurfaceColor
import com.taka4602.line_wnt.ui.GlassConfig
import com.taka4602.line_wnt.ui.UiConfig
import com.taka4602.line_wnt.ui.t
import com.taka4602.line_wnt.ui.components.Avatar
import com.taka4602.line_wnt.ui.components.BottomEdgeFade
import com.taka4602.line_wnt.ui.components.TopEdgeFade
import com.taka4602.line_wnt.ui.motion.Motion
import com.taka4602.line_wnt.ui.motion.MotionSwap
import com.taka4602.line_wnt.ui.motion.motionPress
import com.taka4602.line_wnt.ui.motion.motionPressObserver
import com.taka4602.line_wnt.ui.motion.rememberItemPlacement
import com.taka4602.line_wnt.ui.motion.rememberMotionPress
import com.taka4602.line_wnt.ui.motion.rememberScrollReaction
import com.taka4602.line_wnt.ui.theme.composerFieldColor
import com.taka4602.line_wnt.ui.theme.linkColor
import com.taka4602.line_wnt.ui.theme.sendActiveColor
import com.taka4602.line_wnt.ui.components.GlassMenuCard
import com.taka4602.line_wnt.ui.components.GlassMenuItem
import com.taka4602.line_wnt.ui.theme.bubbleReceivedColor
import com.taka4602.line_wnt.ui.theme.chatBackgroundColor
import com.taka4602.line_wnt.ui.theme.onSentBubbleColor
import com.taka4602.line_wnt.ui.theme.sentBubbleColor
import com.taka4602.line_wnt.ui.components.MediaBubble
import com.taka4602.line_wnt.ui.components.copyToClipboard
import com.taka4602.line_wnt.ui.components.shareText
import com.taka4602.line_wnt.ui.components.crossesDay
import com.taka4602.line_wnt.ui.components.dayStamp
import com.taka4602.line_wnt.ui.components.formatClock
import com.taka4602.line_wnt.ui.components.formatDayLabel
import com.taka4602.line_wnt.ui.components.LinkableText
import com.taka4602.line_wnt.ui.theme.LinkBlue

data class ChatTarget(
    val mid: String,
    val name: String,
    val isGroup: Boolean,
    val picturePath: String?,
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ChatRoomScreen(
    target: ChatTarget,
    messages: List<Message>,
    /** readerMid -> the newest message id that reader has read, for this chat. */
    receipts: Map<String, String>,
    /** Group roster minus yourself — the "not read" side of a read list. */
    members: List<String>,
    selfMid: String,
    nameOf: (String?) -> String,
    pictureOf: (String?) -> String?,
    onBack: () -> Unit,
    onSend: (text: String, replyToId: String?) -> Unit,
    onSendSticker: (StickerPack, Int) -> Unit,
    onLoadStickerPacks: suspend () -> List<StickerPack>,
    onUnsend: (Message) -> Unit,
    onMarkRead: () -> Unit,
    onOpenProfile: (String) -> Unit,
    onSendImage: (Uri) -> Unit,
    sendingImage: Boolean,
    mediaState: (Message) -> MediaState?,
    onRequestMedia: (Message) -> Unit,
    onRetryMedia: (Message) -> Unit,
    onOpenMedia: (Message) -> Unit,
    onReload: () -> Unit,
    reloading: Boolean,
    onStatus: (String) -> Unit,
    /** Asked to fetch names for mids about to be listed — strangers in the roster. */
    onResolveNames: (List<String>) -> Unit,
    snackbarHost: @Composable () -> Unit = {},
) {
    var draft by remember { mutableStateOf("") }
    // Legacy mode: the message list is captured into this layer and every
    // glass surface in the room (the long-press menu) samples it — the old
    // app's arrangement.  Unused in stock mode.
    val chatBackdrop = rememberPrismalGlassLayer()
    val listState = rememberLazyListState()
    // Legacy mode: the old app's placement spec (springs at rest, snaps
    // while scrolling) and the shared scroll reaction the floating
    // composer answers to, on the same physics as the nav bar.
    val placement = if (UiConfig.legacy) rememberItemPlacement(listState) else null
    val composerReaction = if (UiConfig.legacy) rememberScrollReaction(listState) else null
    // The floating composer's measured height (legacy): the list's bottom
    // reserve follows it, so opening the sticker panel lifts the newest
    // messages above the panel instead of covering them — the same lift
    // the keyboard gets from imePadding.
    var composerHeightPx by remember { mutableStateOf(0) }
    val screenDensity = LocalDensity.current
    val context = LocalContext.current
    val copyMessage: (String) -> Unit = { text ->
        if (copyToClipboard(context, "Message", text)) onStatus(t("Copied"))
    }
    val copyStickerUrl: (String) -> Unit = { url ->
        if (copyToClipboard(context, "Sticker URL", url)) onStatus(t("Copied sticker URL"))
    }
    // Cleared when the chat changes: a reply drafted in one conversation
    // has no meaning in another.
    var replyingTo by remember(target.mid) { mutableStateOf<Message?>(null) }
    var stickerPanelOpen by remember { mutableStateOf(false) }
    // Back with the sticker panel open closes the panel, not the room.
    BackHandler(enabled = stickerPanelOpen) { stickerPanelOpen = false }
    var stickerPacks by remember { mutableStateOf<List<StickerPack>?>(null) }
    // Owned packs are fetched the first time the picker opens, not on every
    // chat visit — most conversations never open it.
    LaunchedEffect(stickerPanelOpen) {
        if (stickerPanelOpen && stickerPacks == null) {
            stickerPacks = onLoadStickerPacks()
        }
    }
    val byId = remember(messages) { messages.associateBy { it.id } }
    val readCounts = remember(messages, receipts, selfMid) {
        readCounts(messages, receipts, selfMid)
    }
    // Tapping a read count opens the list of who has actually read it.
    var readersFor by remember { mutableStateOf<List<String>?>(null) }
    // Opening a chat should land at the newest message outright; only later
    // arrivals are worth animating to.
    var landed by remember(target.mid) { mutableStateOf(false) }

    // The list is bottom-anchored, so the newest message is position 0.
    LaunchedEffect(target.mid, messages.size) {
        if (messages.isEmpty()) return@LaunchedEffect
        if (landed) {
            listState.animateScrollToItem(0)
        } else {
            listState.scrollToItem(0)
            landed = true
        }
    }

    // One composer, two placements: the stock layout docks it in the
    // Scaffold's bottom bar; the legacy layout floats it over the list.
    val composerContent: @Composable (Modifier) -> Unit = { composerModifier ->
        Composer(
            backdrop = if (UiConfig.legacy) chatBackdrop else null,
            value = draft,
            onValueChange = { draft = it },
            sendingImage = sendingImage,
            onPickImage = onSendImage,
            replyingTo = replyingTo,
            replyingToName = nameOf(replyingTo?.sender),
            onCancelReply = { replyingTo = null },
            stickerPanelOpen = stickerPanelOpen,
            onToggleStickerPanel = { stickerPanelOpen = !stickerPanelOpen },
            stickerPacks = stickerPacks,
            // The panel stays open on send: sticker runs are normal, and
            // closing after one tap makes the second sticker three taps away.
            onSendSticker = onSendSticker,
            onSend = {
                if (draft.isNotBlank()) {
                    onSend(draft, replyingTo?.id)
                    draft = ""
                    replyingTo = null
                }
            },
            reaction = composerReaction,
            modifier = composerModifier,
        )
    }

    Scaffold(
        containerColor = if (UiConfig.legacy || MaterialTheme.customChatColors) {
            MaterialTheme.chatBackgroundColor
        } else {
            MaterialTheme.colorScheme.surface
        },
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onOpenProfile(target.mid) }
                            .padding(end = 8.dp),
                    ) {
                        Avatar(
                            name = target.name,
                            picturePath = target.picturePath,
                            mid = target.mid,
                            size = 36.dp,
                            isGroup = target.isGroup,
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = target.name,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = t("Back"))
                    }
                },
                actions = {
                    IconButton(onClick = onReload, enabled = !reloading) {
                        if (UiConfig.legacy) {
                            // The spinner and the icon are one object
                            // changing its mind, not two swapping places.
                            MotionSwap(reloading, label = "reload") { reloadingNow ->
                                if (reloadingNow) {
                                    CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Filled.Refresh, contentDescription = t("Reload"))
                                }
                            }
                        } else if (reloading) {
                            CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Filled.Refresh, contentDescription = t("Reload"))
                        }
                    }
                    // Read receipts are visible to the other party, so they are
                    // never sent just because a chat was opened.
                    IconButton(onClick = onMarkRead, enabled = messages.isNotEmpty()) {
                        Icon(Icons.Filled.Done, contentDescription = t("Mark as read"))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (UiConfig.legacy) {
                        MaterialTheme.chatBackgroundColor
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    }
                ),
            )
        },
        bottomBar = {
            if (!UiConfig.legacy) {
                composerContent(Modifier)
            }
        },
        // Shares the host state with the tab screen, so a confirmation raised
        // in here appears in here rather than queueing up behind the back
        // navigation.
        snackbarHost = snackbarHost,
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .then(if (UiConfig.legacy) Modifier.imePadding() else Modifier),
        ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (UiConfig.legacy && GlassConfig.level.samples) {
                        Modifier.prismalGlassLayer(chatBackdrop)
                    } else {
                        Modifier
                    }
                ),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 12.dp,
                top = 8.dp,
                end = 12.dp,
                // reverseLayout puts this at the visual bottom: in legacy
                // mode it is the space the floating composer rests over.
                bottom = if (UiConfig.legacy) {
                    if (composerHeightPx > 0) {
                        with(screenDensity) { composerHeightPx.toDp() }
                    } else {
                        96.dp
                    }
                } else {
                    8.dp
                },
            ),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            // Anchored at the bottom, which is what keeps the newest messages in
            // view when the keyboard or the reply strip takes height off the
            // list: the content it is pinned to is the edge that moves.
            reverseLayout = true,
        ) {
            itemsIndexedStable(messages, placement) { index, msg ->
                val previous = messages.getOrNull(index - 1)
                val readBy = readCounts[msg.id] ?: emptyList()
                // The day to compare against is the last one we actually know,
                // not whatever sits directly above: a message that arrived
                // without a timestamp would otherwise read as a day boundary
                // and push the separator down past the message it belongs to.
                // Nearly always that is the message above, so the walk stops at
                // the first step.
                val previousDay = (index - 1 downTo 0).firstNotNullOfOrNull {
                    dayStamp(messages[it].createdTime)
                }
                if (crossesDay(previousDay, msg.createdTime)) {
                    DaySeparator(formatDayLabel(msg.createdTime))
                }
                val mine = msg.sender == selfMid
                // In a group, only label the first message of a run — repeating
                // the name on every bubble is noise.
                val showSender = target.isGroup && !mine &&
                    previous?.sender != msg.sender
                MessageBubble(
                    message = msg,
                    mine = mine,
                    readBy = readBy,
                    onShowReaders = { readersFor = readBy },
                    isGroup = target.isGroup,
                    senderName = if (showSender) nameOf(msg.sender) else null,
                    senderPicture = pictureOf(msg.sender),
                    showAvatar = target.isGroup && !mine,
                    avatarVisible = showSender,
                    onOpenProfile = onOpenProfile,
                    mediaState = mediaState,
                    onRequestMedia = onRequestMedia,
                    onRetryMedia = onRetryMedia,
                    onOpenMedia = onOpenMedia,
                    onCopy = copyMessage,
                    onCopyStickerUrl = copyStickerUrl,
                    onShare = { shareText(context, it) },
                    onReply = { replyingTo = it },
                    onUnsend = onUnsend,
                    originalOf = { id -> byId[id] },
                    nameOf = nameOf,
                )
            }
        }
        if (UiConfig.legacy) {
            // The bottom edge fade, drawn under the floating composer: the
            // composer covers its lower half, so what shows is only the
            // strip of messages thinning out toward the input field.
            BottomEdgeFade(
                color = MaterialTheme.chatBackgroundColor,
                modifier = Modifier.align(Alignment.BottomCenter),
                height = 96.dp,
            )
        }
        if (UiConfig.legacy) {
            // The composer floats over the list instead of sitting under
            // it, a sibling of the captured list, so its glass has real
            // messages behind it to refract as they scroll past.
            composerContent(
                Modifier
                    .align(Alignment.BottomCenter)
                    .onSizeChanged { composerHeightPx = it.height },
            )
            // The top edge fades messages into the app bar above them — a
            // fixed gradient over the list, drawn last.
            TopEdgeFade(
                color = MaterialTheme.chatBackgroundColor,
                modifier = Modifier.align(Alignment.TopCenter),
            )
        }
        }
    }

    readersFor?.let { readers ->
        // The roster can include non-friend members whose names are still
        // raw MIDs — fetch them so the dialog is not a wall of machine names.
        LaunchedEffect(readers) { onResolveNames(readers + members) }
        ReadersDialog(
            readers = readers,
            notRead = members.filter { it !in readers },
            nameOf = nameOf,
            pictureOf = pictureOf,
            onOpenProfile = {
                readersFor = null
                onOpenProfile(it)
            },
            onDismiss = { readersFor = null },
        )
    }
}

/**
 * itemsIndexed keyed on message id where one exists, laid out newest first.
 *
 * The list is reversed so it stays anchored to the bottom, which puts the
 * newest message at position 0.  That mapping is confined to here, so the
 * content lambda still gets the index a message actually has in [messages] —
 * oldest first — and can look back at the one before it.
 *
 * The [Column] is load-bearing, not tidiness.  Under `reverseLayout` a lazy
 * list flips each of an item's placeables about the viewport independently, so
 * an item that emits two of them gets them back in the opposite order — a day
 * separator emitted above its message lands below it, filing the first message
 * of a day under the previous one.  One placeable per item, laid out by a
 * Column that `reverseLayout` does not reach into, keeps the order written.
 */
private inline fun androidx.compose.foundation.lazy.LazyListScope.itemsIndexedStable(
    messages: List<Message>,
    placementSpec: FiniteAnimationSpec<IntOffset>? = null,
    crossinline content: @Composable (Int, Message) -> Unit,
) = items(
    count = messages.size,
    key = { position ->
        val index = messages.lastIndex - position
        messages[index].id ?: "idx-$index"
    },
) { position ->
    val index = messages.lastIndex - position
    Column(
        Modifier
            .fillMaxWidth()
            .then(
                if (placementSpec != null) {
                    Modifier.animateItem(placementSpec = placementSpec)
                } else {
                    Modifier
                }
            )
    ) { content(index, messages[index]) }
}

/**
 * How many people have read each of my messages, keyed by message id.
 *
 * A receipt is cumulative — "read up to here" — so one reader counts for every
 * message of mine at or before their mark.  The comparison is numeric on the
 * message id rather than positional in [messages], because a mark often falls
 * outside the loaded window: someone who is further ahead than anything on
 * screen still counts for all of it, and someone still behind the top of the
 * window counts for none.  An id that is not a number cannot be placed either
 * way and is left out, which shows no label rather than a wrong one.
 *
 * Only my own messages get an entry; nobody is told who read theirs.
 */
internal fun readCounts(
    messages: List<Message>,
    receipts: Map<String, String>,
    selfMid: String,
): Map<String, List<String>> {
    if (receipts.isEmpty()) return emptyMap()
    val marks = receipts.mapNotNull { (mid, mark) ->
        mark.toLongOrNull()?.let { mid to it }
    }
    if (marks.isEmpty()) return emptyMap()

    val counts = HashMap<String, List<String>>()
    for (message in messages) {
        if (message.sender != selfMid) continue
        val id = message.id ?: continue
        val position = id.toLongOrNull() ?: continue
        // Group membership bounds this, so it stays a handful of comparisons.
        val readers = marks.filter { it.second >= position }.map { it.first }
        if (readers.isNotEmpty()) counts[id] = readers
    }
    return counts
}

@Composable
private fun DaySeparator(label: String) {
    Box(Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = RoundedCornerShape(50),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MessageBubble(
    message: Message,
    mine: Boolean,
    readBy: List<String>,
    onShowReaders: () -> Unit,
    isGroup: Boolean,
    senderName: String?,
    senderPicture: String?,
    showAvatar: Boolean,
    avatarVisible: Boolean,
    onOpenProfile: (String) -> Unit,
    mediaState: (Message) -> MediaState?,
    onRequestMedia: (Message) -> Unit,
    onRetryMedia: (Message) -> Unit,
    onOpenMedia: (Message) -> Unit,
    onCopy: (String) -> Unit,
    onCopyStickerUrl: (String) -> Unit,
    onShare: (String) -> Unit,
    onReply: (Message) -> Unit,
    onUnsend: (Message) -> Unit,
    originalOf: (String) -> Message?,
    nameOf: (String?) -> String,
    menuActive: Boolean = false,
    onMenuOpen: ((BubbleMenuRequest) -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp),
        horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom,
    ) {
        if (showAvatar) {
            if (avatarVisible) {
                // In a group the avatar is the natural way in to who someone is.
                Box(Modifier.clickable { message.sender?.let(onOpenProfile) }) {
                    Avatar(
                        name = senderName ?: "?",
                        picturePath = senderPicture,
                        mid = message.sender ?: "",
                        size = 32.dp,
                    )
                }
            } else {
                // Keeps the run of bubbles aligned under the one avatar.
                Spacer(Modifier.size(32.dp))
            }
            Spacer(Modifier.width(8.dp))
        }

        Column(horizontalAlignment = if (mine) Alignment.End else Alignment.Start) {
            if (senderName != null) {
                Text(
                    text = senderName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 8.dp, bottom = 2.dp),
                )
            }

            Row(verticalAlignment = Alignment.Bottom) {
                if (mine) {
                    // The read label sits above the clock, both hugging the bubble, which
                    // is where LINE itself puts them.
                    Column(horizontalAlignment = Alignment.End) {
                        if (readBy.isNotEmpty()) {
                            Box(Modifier.clickable(onClick = onShowReaders)) {
                                ReadLabel(readBy.size, isGroup)
                            }
                        }
                        TimeLabel(message.createdTime)
                    }
                    Spacer(Modifier.width(6.dp))
                }

                // Only real text is worth copying — "[Sticker]" and "[Encrypted]"
                // are labels this app made up, not content.  Replying works on
                // anything, so the gestures sit on every kind of bubble.
                val body = message.text
                    ?.takeIf { message.contentType == ContentType.TEXT && it.isNotEmpty() }
                var menuOpen by remember(message.id) { mutableStateOf(false) }
                // An unsent message keeps rendering whatever we hold — the
                // flag only adds the marker strip below the bubble.
                val unsent = message.isUnsent
                val sticker = message.stickerUrl

                // Where this bubble sits in the window, for the glass menu
                // overlay (legacy mode): the overlay rebases these bounds
                // into its own space and morphs the menu out of this exact
                // rectangle.
                var bubbleBounds by remember { mutableStateOf<Rect?>(null) }
                // Where the finger is while it presses this bubble, in the
                // bubble's own coordinates — the glass capsule is born
                // exactly there, not at the bubble's centre.
                var pressPoint by remember { mutableStateOf(Offset.Zero) }
                // Long-press feedback, immediate and physical: a whisper of
                // scale down and a touch of dim on the first frames, and it
                // stays pressed for as long as its menu is open.
                val menuPress by animateFloatAsState(
                    targetValue = if (menuActive) 1f else 0f,
                    animationSpec = if (menuActive) Motion.interactive()
                    else Motion.resting(),
                    label = "menuPress",
                )
                val openMenu: () -> Unit = {
                    val handler = onMenuOpen
                    val b = bubbleBounds
                    if (handler != null && b != null) {
                        handler(
                            BubbleMenuRequest(
                                message = message,
                                bounds = b,
                                mine = mine,
                                body = body,
                                stickerUrl = sticker,
                                press = b.topLeft + pressPoint,
                                canUnsend = mine && message.id != null && !unsent,
                            ),
                        )
                    } else if (handler == null) {
                        menuOpen = true
                    }
                }

                Box(
                    Modifier
                        .onGloballyPositioned { bubbleBounds = it.boundsInWindow() }
                        .then(
                            if (onMenuOpen != null) {
                                Modifier.pointerInput(Unit) {
                                    // Observe (never consume) the finger's
                                    // position while it presses: the child
                                    // clickables keep working, and openMenu()
                                    // reads the last known position.
                                    awaitEachGesture {
                                        val down = awaitFirstDown(requireUnconsumed = false)
                                        pressPoint = down.position
                                        while (true) {
                                            val event = awaitPointerEvent()
                                            if (event.changes.none { it.pressed }) break
                                        }
                                    }
                                }
                            } else {
                                Modifier
                            }
                        )
                        .graphicsLayer {
                            val press = menuPress
                            val shrink = 1f - 0.035f * press
                            scaleX = shrink
                            scaleY = shrink
                            alpha = 1f - 0.25f * press
                        },
                ) {
                    when {
                        message.isDownloadableMedia -> MediaBubble(
                            message = message,
                            state = mediaState(message),
                            onRequest = { onRequestMedia(message) },
                            onRetry = { onRetryMedia(message) },
                            onOpen = { onOpenMedia(message) },
                            onDoubleTap = { onReply(message) },
                            onLongPress = { openMenu() },
                        )

                        sticker != null -> Box(
                            Modifier.combinedClickable(
                                onClick = {},
                                onDoubleClick = { onReply(message) },
                                onLongClick = openMenu,
                            )
                        ) {
                            // Stickers carry their own shape and transparency,
                            // so a bubble behind one just boxes it in.
                            AsyncImage(
                                model = sticker,
                                contentDescription = t("Sticker"),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(140.dp),
                            )
                        }

                        else -> Surface(
                            color = if (UiConfig.legacy || MaterialTheme.customChatColors) {
                                if (mine) MaterialTheme.sentBubbleColor
                                else MaterialTheme.bubbleReceivedColor
                            } else if (mine) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceContainerHigh,
                            shape = bubbleShape(mine),
                            // Still here for the bubble's padding, which the
                            // text's own handler does not cover.
                            modifier = Modifier
                                .widthIn(max = 280.dp)
                                .combinedClickable(
                                    onClick = {},
                                    onDoubleClick = { onReply(message) },
                                    onLongClick = openMenu,
                                ),
                        ) {
                            Column(Modifier.padding(horizontal = 14.dp, vertical = 9.dp)) {
                                if (message.relationType == MessageRelationType.REPLY) {
                                    QuotedMessage(
                                        original = message.relatedMessageId?.let(originalOf),
                                        nameOf = nameOf,
                                        mine = mine,
                                    )
                                }
                                LinkableText(
                                    text = message.preview,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = if (UiConfig.legacy || MaterialTheme.customChatColors) {
                                        if (mine) {
                                            MaterialTheme.onSentBubbleColor
                                        } else {
                                            MaterialTheme.onBubbleReceivedColor
                                        }
                                    } else if (mine) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurface,
                                    linkStyle = if (UiConfig.legacy) {
                                        SpanStyle(
                                            color = MaterialTheme.linkColor,
                                            textDecoration = TextDecoration.Underline,
                                        )
                                    } else {
                                        LINK_STYLE
                                    },
                                    sticons = message.sticons,
                                    onDoubleTap = { onReply(message) },
                                    onLongPress = { openMenu() },
                                )
                            }
                        }
                    }

                    if (onMenuOpen == null) {
                    DropdownMenu(
                        expanded = menuOpen,
                        onDismissRequest = { menuOpen = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text(t("Reply")) },
                            onClick = { menuOpen = false; onReply(message) },
                        )
                        if (sticker != null) {
                            DropdownMenuItem(
                                text = { Text(t("Copy sticker URL")) },
                                onClick = { menuOpen = false; onCopyStickerUrl(sticker) },
                            )
                        }
                        if (body != null) {
                            DropdownMenuItem(
                                text = { Text(t("Copy")) },
                                onClick = { menuOpen = false; onCopy(body) },
                            )
                            DropdownMenuItem(
                                text = { Text(t("Share")) },
                                onClick = { menuOpen = false; onShare(body) },
                            )
                        }
                        if (mine && message.id != null && !unsent) {
                            DropdownMenuItem(
                                text = { Text(t("Unsend")) },
                                onClick = { menuOpen = false; onUnsend(message) },
                            )
                        }
                    }
                    }
                }

                if (!mine) {
                    Spacer(Modifier.width(6.dp))
                    TimeLabel(message.createdTime)
                }
            }

            if (message.isUnsent) {
                Text(
                    text = t("unsent"),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(top = 1.dp, start = 4.dp, end = 4.dp),
                )
            }
            if (message.reactions.isNotEmpty()) {
                ReactionStrip(
                    reactions = message.reactions,
                    mine = mine,
                    nameOf = nameOf,
                )
            }
        }
    }
}

private fun reactionDrawable(key: String): Int = when (key) {
    "nice" -> R.drawable.reaction_nice
    "love" -> R.drawable.reaction_love
    "fun" -> R.drawable.reaction_fun
    "amazing" -> R.drawable.reaction_amazing
    "sad" -> R.drawable.reaction_sad
    else -> R.drawable.reaction_omg
}

/**
 * The icon strip under a reacted message. LINE groups reactors by reaction
 * kind, so we do the same — each chip shows the official reaction artwork
 * (or the paid sticon image) plus how many applied it.
 */
@Composable
private fun ReactionStrip(
    reactions: List<Message.Reaction>,
    mine: Boolean,
    nameOf: (String?) -> String,
) {
    Row(
        modifier = Modifier.padding(top = 2.dp, start = if (mine) 0.dp else 4.dp, end = if (mine) 4.dp else 0.dp),
        horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val grouped = reactions.groupBy { it.iconKey ?: it.paidIconUrl ?: "?" }
        grouped.forEach { (key, rs) ->
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerHighest,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.padding(end = 4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                ) {
                    val iconSize = Modifier.size(18.dp)
                    when {
                        rs[0].iconKey != null -> Image(
                            painter = painterResource(reactionDrawable(rs[0].iconKey!!)),
                            contentDescription = key,
                            modifier = iconSize,
                        )
                        rs[0].paidIconUrl != null -> AsyncImage(
                            model = rs[0].paidIconUrl,
                            contentDescription = key,
                            modifier = iconSize,
                        )
                        else -> Text("♡", style = MaterialTheme.typography.labelSmall)
                    }
                    if (rs.size > 1) {
                        Spacer(Modifier.width(2.dp))
                        Text("${rs.size}", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
        if (reactions.size <= 3) {
            Text(
                text = reactions.joinToString("、") { nameOf(it.fromMid) },
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * The message being replied to, shown inside the reply.
 *
 * A quoted original may not be loaded — replies reach far back, and only the
 * recent window is held — so say that rather than drawing an empty block.
 */
@Composable
private fun QuotedMessage(original: Message?, nameOf: (String?) -> String, mine: Boolean) {
    val onBubble = if (mine) {
        if (UiConfig.legacy) MaterialTheme.onSentBubbleColor
        else MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Row(
        Modifier
            .padding(bottom = 6.dp)
            .heightIn(max = 56.dp)
            .widthIn(max = 260.dp),
    ) {
        Box(
            Modifier
                .width(3.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(2.dp))
                .background(onBubble.copy(alpha = 0.5f))
        )
        Column(Modifier.padding(start = 8.dp)) {
            Text(
                text = original?.sender?.let(nameOf) ?: t("Reply"),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = onBubble.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = original?.preview ?: t("Original message not loaded"),
                style = MaterialTheme.typography.bodySmall,
                color = onBubble.copy(alpha = 0.7f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Links, on both bubble colours.
 *
 * Underlined as well as blue, because colour alone is not something everyone
 * can see, and a link that only differs by hue is invisible to a good number of
 * readers.
 */
private val LINK_STYLE = SpanStyle(
    color = LinkBlue,
    textDecoration = TextDecoration.Underline,
)

/** The tail corner points at the sender, the rest stay generously rounded. */
private fun bubbleShape(mine: Boolean) = RoundedCornerShape(
    topStart = 20.dp,
    topEnd = 20.dp,
    bottomStart = if (mine) 20.dp else 6.dp,
    bottomEnd = if (mine) 6.dp else 20.dp,
)

/**
 * The "Read N" label tapped open: everyone the server says has read the
 * message, named.  LINE itself only ever shows the count — the membership of
 * the read range is the part this app knows that official clients keep to
 * themselves.
 */
@Composable
private fun ReadersDialog(
    readers: List<String>,
    notRead: List<String>,
    nameOf: (String?) -> String,
    pictureOf: (String?) -> String?,
    onOpenProfile: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text(t("Close")) } },
        title = { Text(t("Read by %d", readers.size)) },
        text = {
            LazyColumn {
                readers.forEach { mid ->
                    item {
                        ReaderRow(mid, nameOf, pictureOf, onOpenProfile)
                    }
                }
                if (notRead.isNotEmpty()) {
                    item {
                        Text(
                            t("Not read yet"),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 12.dp, bottom = 2.dp),
                        )
                    }
                    notRead.forEach { mid ->
                        item {
                            ReaderRow(mid, nameOf, pictureOf, onOpenProfile, dim = true)
                        }
                    }
                }
            }
        },
    )
}

@Composable
private fun ReaderRow(
    mid: String,
    nameOf: (String?) -> String,
    pictureOf: (String?) -> String?,
    onOpenProfile: (String) -> Unit,
    dim: Boolean = false,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable { onOpenProfile(mid) }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Avatar(
            name = nameOf(mid),
            picturePath = pictureOf(mid),
            mid = mid,
            size = 32.dp,
        )
        Spacer(Modifier.width(10.dp))
        Text(
            nameOf(mid),
            style = MaterialTheme.typography.bodyMedium,
            color = if (dim) MaterialTheme.colorScheme.onSurfaceVariant
            else MaterialTheme.colorScheme.onSurface,
        )
    }
}

/**
 * "Read" in a 1:1 chat, "Read N" in a group — LINE's 既読 and 既読N.
 *
 * A group counts readers because the number is the information — one person of
 * twenty having read is not the same as twenty.  A 1:1 has only one possible
 * reader, so the count would always be 1 and only adds noise.
 */
@Composable
private fun ReadLabel(count: Int, isGroup: Boolean) {
    Text(
        text = if (isGroup) t("Read %d", count) else t("Read"),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun TimeLabel(ms: Long?) {
    Text(
        text = formatClock(ms),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 2.dp),
    )
}

@Composable
private fun Composer(
    backdrop: PrismalGlassLayer? = null,
    value: String,
    onValueChange: (String) -> Unit,
    sendingImage: Boolean,
    onPickImage: (Uri) -> Unit,
    replyingTo: Message?,
    replyingToName: String,
    onCancelReply: () -> Unit,
    stickerPanelOpen: Boolean,
    onToggleStickerPanel: () -> Unit,
    stickerPacks: List<StickerPack>?,
    onSendSticker: (StickerPack, Int) -> Unit,
    onSend: () -> Unit,
    /** The shared scroll reaction — legacy floating composer only. */
    reaction: (() -> Float)? = null,
    modifier: Modifier = Modifier,
) {
    // The system photo picker needs no storage permission and gives access to
    // exactly the one item chosen, so there is nothing to request here.  Two
    // launchers rather than one: the picker filters by what it is asked for,
    // and separate buttons say plainly which is which.
    // Choosing Reply should leave you able to type straight away.
    val composerFocus = remember { FocusRequester() }
    LaunchedEffect(replyingTo) {
        if (replyingTo != null) runCatching { composerFocus.requestFocus() }
    }

    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let(onPickImage) }
    val videoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri -> uri?.let(onPickImage) }

    // Legacy mode: the composer is a floating glass card over the message
    // list, like the old app's — 28dp corners, a light tint pass over the
    // refracted layer, a specular that breathes with the shared scroll
    // reaction, and the whole card answering the finger and the scroll the
    // way the nav bar's capsule does.  At the Lightest glass level nothing
    // samples the list, so the card is a flat tinted slab in the same
    // footprint.  Stock mode keeps the docked bar.
    val legacyComposer = UiConfig.legacy
    val glassLevel = GlassConfig.level
    val composerDensity = LocalDensity.current
    val glassTint = MaterialTheme.composerSurfaceColor.copy(alpha = 0.55f)
    val cardPress = if (legacyComposer) rememberMotionPress(pressedScale = 0.99f) else null
    val reactionNow = { (reaction?.invoke() ?: 0f).coerceIn(0f, 1f) }
    Column(
        if (legacyComposer) {
            Modifier
                .then(modifier)
                .padding(horizontal = 12.dp)
                .padding(vertical = 8.dp)
                .then(cardPress?.let { Modifier.motionPressObserver(it) } ?: Modifier)
                .graphicsLayer {
                    val lift = reactionNow()
                    val sink = cardPress?.scale ?: 1f
                    scaleX = (1f + 0.02f * lift) * sink
                    scaleY = (1f - 0.035f * lift) * sink
                    translationY = -1.5f * density * lift
                }
                .then(
                    if (backdrop != null && glassLevel.samples) {
                        Modifier.drawPrismalGlass(
                            backdrop = backdrop,
                            shape = { PrismalRoundedRectangle(28.dp) },
                            effects = {
                                applyPrismalGlassEffects(
                                    density = composerDensity,
                                    adaptiveLuminance = glassLevel.adaptive,
                                    luminance = 0.5f,
                                    blurRadiusPx = with(composerDensity) {
                                        (8f * glassLevel.blurScale).dp.toPx()
                                    },
                                    refractionHeightPx = with(composerDensity) { 20.dp.toPx() },
                                    refractionAmountPx = with(composerDensity) { 20.dp.toPx() },
                                )
                            },
                            specular = if (glassLevel.specular) {
                                {
                                    val lift = reactionNow()
                                    PrismalSpecular.Default.copy(
                                        width = (0.5f + 0.3f * lift).dp,
                                        alpha = 0.72f + 0.28f * lift,
                                    )
                                }
                            } else {
                                null
                            },
                            onDrawSurface = { drawRect(glassTint) },
                        )
                    } else {
                        Modifier
                            .clip(RoundedCornerShape(28.dp))
                            .background(glassTint)
                    }
                )
        } else {
            modifier
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .navigationBarsPadding()
                .imePadding()
        }
    ) {
        if (!legacyComposer) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        }

        if (legacyComposer) {
            // The reply strip grows in on the surface spring rather than
            // popping, and the last reply is frozen while the strip leaves,
            // so the exit shows the reply that was cancelled rather than a
            // strip emptying mid-animation.
            var frozenReply by remember { mutableStateOf<Message?>(null) }
            var frozenReplyName by remember { mutableStateOf("") }
            if (replyingTo != null) {
                frozenReply = replyingTo
                frozenReplyName = replyingToName
            }
            AnimatedVisibility(
                visible = replyingTo != null,
                enter = Motion.reveal(),
                exit = Motion.conceal(),
            ) {
                ComposerReplyStrip(
                    name = frozenReplyName,
                    preview = frozenReply?.preview.orEmpty(),
                    onCancel = onCancelReply,
                )
            }
        } else if (replyingTo != null) {
            ComposerReplyStrip(
                name = replyingToName,
                preview = replyingTo.preview,
                onCancel = onCancelReply,
            )
        }

        // Shared press response (legacy): the buttons sink under the
        // finger on the interactive spring, on top of their own ripples.
        val photoInteraction = remember { MutableInteractionSource() }
        val photoPress = if (legacyComposer) rememberMotionPress(photoInteraction) else null
        val videoInteraction = remember { MutableInteractionSource() }
        val videoPress = if (legacyComposer) rememberMotionPress(videoInteraction) else null
        val sendInteraction = remember { MutableInteractionSource() }
        val sendPress = if (legacyComposer) rememberMotionPress(sendInteraction) else null

        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            // The spinner replaces whichever button is not in use, so an upload
            // in progress is obvious without the row jumping about.
            IconButton(
                onClick = {
                    imagePicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                enabled = !sendingImage,
                interactionSource = photoInteraction,
                modifier = Modifier
                    .size(48.dp)
                    .then(
                        photoPress?.let {
                            Modifier.motionPress(it, enabled = !sendingImage)
                        } ?: Modifier
                    ),
            ) {
                if (legacyComposer) {
                    // The spinner and the icon are one object changing its
                    // mind, not two swapping places.
                    MotionSwap(sendingImage, label = "photoSend") { sending ->
                        if (sending) {
                            CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(painterResource(R.drawable.ic_photo), contentDescription = t("Send a photo"))
                        }
                    }
                } else if (sendingImage) {
                    CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp)
                } else {
                    Icon(painterResource(R.drawable.ic_photo), contentDescription = t("Send a photo"))
                }
            }
            IconButton(
                onClick = {
                    videoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                    )
                },
                enabled = !sendingImage,
                interactionSource = videoInteraction,
                modifier = Modifier
                    .size(48.dp)
                    .then(
                        videoPress?.let {
                            Modifier.motionPress(it, enabled = !sendingImage)
                        } ?: Modifier
                    ),
            ) {
                Icon(painterResource(R.drawable.ic_videocam), contentDescription = t("Send a video"))
            }
            IconButton(
                onClick = onToggleStickerPanel,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    Icons.Filled.Face,
                    contentDescription = t("Stickers"),
                    tint = if (stickerPanelOpen) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = { Text(t("Message")) },
                maxLines = 5,
                shape = RoundedCornerShape(24.dp),
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                    unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                    // Legacy: transparent, because the glass capsule around
                    // this row is the field's surface now — a second fill
                    // here would hide it.
                    focusedContainerColor = if (legacyComposer) {
                        androidx.compose.ui.graphics.Color.Transparent
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    },
                    unfocusedContainerColor = if (legacyComposer) {
                        androidx.compose.ui.graphics.Color.Transparent
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    },
                ),
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .focusRequester(composerFocus),
            )
            Spacer(Modifier.width(8.dp))
            FilledIconButton(
                onClick = onSend,
                enabled = value.isNotBlank(),
                interactionSource = sendInteraction,
                colors = if (legacyComposer) {
                    IconButtonDefaults.filledIconButtonColors(
                        // Empty, it reads as part of the composer rather
                        // than a separate control; typing turns it into the
                        // one clearly actionable circle.
                        containerColor = MaterialTheme.sendActiveColor,
                        contentColor = androidx.compose.ui.graphics.Color.White,
                        disabledContainerColor = MaterialTheme.composerFieldColor,
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    IconButtonDefaults.filledIconButtonColors()
                },
                modifier = Modifier
                    .size(52.dp)
                    .then(
                        sendPress?.let {
                            Modifier.motionPress(it, enabled = value.isNotBlank())
                        } ?: Modifier
                    ),
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = t("Send"))
            }
        }

        // The panel unfolds from the input row (and folds back into it);
        // the floating card grows with it, and the list's bottom reserve
        // follows the measured height, so the messages ride up smoothly
        // instead of jumping.
        AnimatedVisibility(
            visible = stickerPanelOpen,
            enter = Motion.reveal(),
            exit = Motion.conceal(),
        ) {
            StickerPanel(stickerPacks, onSendSticker)
        }
    }
}

/** The "replying to" strip over the composer's input row. */
@Composable
private fun ComposerReplyStrip(name: String, preview: String, onCancel: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 12.dp, top = 8.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .width(3.dp)
                .height(32.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(MaterialTheme.colorScheme.primary)
        )
        Column(Modifier.weight(1f).padding(start = 8.dp)) {
            Text(
                text = t("Replying to %s", name),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = preview,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(onClick = onCancel) {
            Icon(Icons.Filled.Clear, contentDescription = t("Cancel reply"))
        }
    }
}

/**
 * Owned sticker packs: a tab row of pack names over a grid of the pack's
 * stickers.  Sticker images come straight off LINE's CDN, so there is nothing
 * to download or cache locally.
 */
@Composable
private fun StickerPanel(
    packs: List<StickerPack>?,
    onSendSticker: (StickerPack, Int) -> Unit,
) {
    if (packs == null) {
        Box(Modifier.fillMaxWidth().height(220.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 2.dp)
        }
        return
    }
    if (packs.isEmpty()) {
        Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
            Text(t("No sticker packs"), style = MaterialTheme.typography.bodySmall)
        }
        return
    }
    var selected by remember { mutableStateOf(0) }
    val pack = packs[selected.coerceIn(0, packs.size - 1)]

    Column {
        // Pack icons, not names: collectors carry dozens of packs and a row
        // of text tabs squeezes to nothing, while icons stay one tap wide at
        // any count.
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            packs.forEachIndexed { i, p ->
                AsyncImage(
                    model = p.iconUrl,
                    contentDescription = p.name,
                    modifier = Modifier
                        .size(40.dp)
                        .padding(2.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (i == selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceContainer
                        )
                        .clickable { selected = i }
                        .padding(4.dp),
                )
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            modifier = Modifier.fillMaxWidth().height(220.dp),
        ) {
            items(pack.stickerIds) { id ->
                AsyncImage(
                    model = pack.imageUrl(id),
                    contentDescription = t("Sticker"),
                    modifier = Modifier
                        .size(64.dp)
                        .clickable { onSendSticker(pack, id) },
                )
            }
        }
    }
}
