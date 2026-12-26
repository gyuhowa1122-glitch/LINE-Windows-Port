package com.taka4602.line_wnt.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Badge
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.styropyr0.prismal.PrismalBackdrop
import com.styropyr0.prismal.sources.prismalGlassLayer
import com.styropyr0.prismal.sources.PrismalGlassLayer
import com.taka4602.line_wnt.line.ChatSummary
import com.taka4602.line_wnt.ui.GlassConfig
import com.taka4602.line_wnt.ui.t
import com.taka4602.line_wnt.ui.components.Avatar
import com.taka4602.line_wnt.ui.components.EmptyState
import com.taka4602.line_wnt.ui.components.GlassMenuCard
import com.taka4602.line_wnt.ui.components.GlassMenuItem
import com.taka4602.line_wnt.ui.components.formatTimestamp
import kotlin.math.roundToInt

@Composable
fun ChatsScreen(
    backdrop: PrismalGlassLayer? = null,
    listState: LazyListState = rememberLazyListState(),
    chats: List<ChatSummary>,
    contentPadding: PaddingValues,
    onOpenChat: (ChatSummary) -> Unit,
    onOpenChatAt: ((ChatSummary, Rect) -> Unit)? = null,
    onMarkRead: (ChatSummary) -> Unit,
    onClearUnread: (ChatSummary) -> Unit,
) {
    if (chats.isEmpty()) {
        EmptyState(
            title = t("No conversations yet"),
            subtitle = t(
                "Chats appear here once there is a message in them. Pull the " +
                    "refresh button above if you expected something."
            ),
            modifier = Modifier.fillMaxSize().padding(contentPadding),
        )
        return
    }

    // The long-press menu (legacy mode): which row asked, and where it sits.
    // The card is rendered here — a sibling of the captured list — because a
    // glass surface inside the capture it samples recurses and crashes.
    var rowMenu by remember { mutableStateOf<Pair<ChatSummary, Rect>?>(null) }
    var lastMenu by remember { mutableStateOf<Pair<ChatSummary, Rect>?>(null) }
    var boxOffset by remember { mutableStateOf(Offset.Zero) }

    Box(
        Modifier
            .fillMaxSize()
            .onGloballyPositioned { boxOffset = it.positionInWindow() },
    ) {
        LazyColumn(
            state = listState,
            contentPadding = contentPadding,
            modifier = if (backdrop != null && GlassConfig.level.samples) {
                Modifier.prismalGlassLayer(backdrop)
            } else {
                Modifier
            },
        ) {
            items(chats, key = { it.chatMid }) { chat ->
                ChatRow(
                    chat,
                    onClick = { onOpenChat(chat) },
                    onClickAt = onOpenChatAt?.let { cb ->
                        { rect -> cb(chat, rect) }
                    },
                    onMarkRead = { onMarkRead(chat) },
                    onClearUnread = { onClearUnread(chat) },
                    onMenuRequest = if (backdrop != null) {
                        { c, bounds ->
                            lastMenu = c to bounds
                            rowMenu = c to bounds
                        }
                    } else {
                        null
                    },
                )
            }
        }
        if (backdrop != null && lastMenu != null) {
            val (chat, bounds) = lastMenu!!
            if (rowMenu != null) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { rowMenu = null },
                )
                BackHandler { rowMenu = null }
            }
            GlassMenuCard(
                backdrop = backdrop,
                visible = rowMenu != null,
                modifier = Modifier.offset {
                    IntOffset(
                        (bounds.left - boxOffset.x).roundToInt(),
                        (bounds.bottom - boxOffset.y).roundToInt(),
                    )
                },
                items = listOf(
                    GlassMenuItem(
                        t("Mark as read"),
                        enabled = chat.unreadCount > 0,
                    ) { rowMenu = null; onMarkRead(chat) },
                    GlassMenuItem(
                        t("Clear badge"),
                        enabled = chat.unreadCount > 0,
                    ) { rowMenu = null; onClearUnread(chat) },
                ),
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatRow(
    chat: ChatSummary,
    onClick: () -> Unit,
    onClickAt: ((Rect) -> Unit)? = null,
    onMarkRead: () -> Unit,
    onClearUnread: () -> Unit,
    onMenuRequest: ((ChatSummary, Rect) -> Unit)? = null,
) {
    var menuOpen by remember { mutableStateOf(false) }
    var rowCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { rowCoords = it }
            .combinedClickable(
                onClick = {
                    val b = rowCoords?.boundsInWindow()
                    if (onClickAt != null && b != null) {
                        onClickAt(
                            Rect(
                                b.left.toFloat(), b.top.toFloat(),
                                b.right.toFloat(), b.bottom.toFloat(),
                            ),
                        )
                    } else {
                        onClick()
                    }
                },
                onLongClick = {
                    val b = rowCoords?.boundsInWindow()
                    if (onMenuRequest != null && b != null) {
                        onMenuRequest(
                            chat,
                            Rect(
                                b.left.toFloat(), b.top.toFloat(),
                                b.right.toFloat(), b.bottom.toFloat(),
                            ),
                        )
                    } else {
                        menuOpen = true
                    }
                },
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onMenuRequest == null) {
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                // A real receipt — the other party sees you read it.
                DropdownMenuItem(
                    text = { Text(t("Mark as read")) },
                    onClick = { menuOpen = false; onMarkRead() },
                    enabled = chat.unreadCount > 0,
                )
                // Local only — nobody is told anything.
                DropdownMenuItem(
                    text = { Text(t("Clear badge")) },
                    onClick = { menuOpen = false; onClearUnread() },
                    enabled = chat.unreadCount > 0,
                )
            }
        }
        Avatar(
            name = chat.name,
            picturePath = chat.picturePath,
            mid = chat.chatMid,
            isGroup = chat.isGroup,
        )

        Spacer(Modifier.width(14.dp))

        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = chat.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (chat.unreadCount > 0) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = formatTimestamp(chat.timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(Modifier.height(2.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    // In a group the sender matters; in a 1:1 it is redundant
                    // with the row's own name, except when it is you.
                    text = buildPreview(chat),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (chat.unreadCount > 0) {
                    Spacer(Modifier.width(8.dp))
                    Badge { Text(chat.unreadCount.coerceAtMost(99).toString()) }
                }
            }
        }
    }
}

private fun buildPreview(chat: ChatSummary): String {
    val prefix = when {
        // senderLabel() produces t("You") for own messages, so the check
        // must compare against the same rendered value in either language.
        chat.senderName == t("You") -> t("You: ")
        chat.isGroup && chat.senderName != null -> "${chat.senderName}: "
        else -> ""
    }
    return prefix + chat.preview
}
