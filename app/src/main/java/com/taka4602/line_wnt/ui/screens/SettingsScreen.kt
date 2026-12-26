package com.taka4602.line_wnt.ui.screens

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.height
import com.taka4602.line_wnt.ui.theme.sentBubbleColor
import com.taka4602.line_wnt.ui.theme.readableOnColor
import com.taka4602.line_wnt.ui.theme.onSentBubbleColor
import com.taka4602.line_wnt.ui.theme.onBubbleReceivedColor
import com.taka4602.line_wnt.ui.theme.chatBackgroundColor
import com.taka4602.line_wnt.ui.theme.bubbleReceivedColor
import androidx.compose.ui.graphics.toArgb
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import com.styropyr0.prismal.sources.prismalGlassLayer
import com.styropyr0.prismal.sources.PrismalGlassLayer
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import com.taka4602.line_wnt.data.GlassLevel
import com.taka4602.line_wnt.data.LineRepository
import com.taka4602.line_wnt.data.ThemeMode
import com.taka4602.line_wnt.data.UiMode
import com.taka4602.line_wnt.ui.GlassConfig
import com.taka4602.line_wnt.ui.t
import com.taka4602.line_wnt.ui.motion.MotionConfig
import com.taka4602.line_wnt.data.LineRepository.Connection
import com.taka4602.line_wnt.data.PollingInterval
import com.taka4602.line_wnt.line.Profile
import com.taka4602.line_wnt.service.PollingService
import com.taka4602.line_wnt.ui.components.Avatar
import com.taka4602.line_wnt.ui.components.formatTimestamp
import kotlin.system.exitProcess

@Composable
fun SettingsScreen(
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
    backdrop: PrismalGlassLayer? = null,
    scrollState: ScrollState = rememberScrollState(),
    profile: Profile?,
    contentPadding: PaddingValues,
    notificationsEnabled: Boolean,
    muteBuddyNotifications: Boolean,
    connection: Connection,
    onNotificationsChanged: (Boolean) -> Unit,
    onMuteBuddyChanged: (Boolean) -> Unit,
    onLogout: () -> Unit,
) {
    var confirmLogout by remember { mutableStateOf(false) }
    var confirmQuit by remember { mutableStateOf(false) }
    var pickerSlot by remember { mutableStateOf<ChatColorSlot?>(null) }
    val context = LocalContext.current

    Column(
        Modifier
            .verticalScroll(scrollState)
            .then(
                if (backdrop != null && GlassConfig.level.samples) {
                    Modifier.prismalGlassLayer(backdrop)
                } else {
                    Modifier
                }
            )
            .padding(contentPadding)
            .padding(horizontal = 16.dp),
    ) {
        Spacer(Modifier.padding(top = 8.dp))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Avatar(
                    name = profile?.displayName ?: "?",
                    picturePath = profile?.picturePath,
                    mid = profile?.mid ?: "",
                    size = 60.dp,
                )
                Spacer(Modifier.width(16.dp))
                Column {
                    Text(
                        text = profile?.displayName ?: t("Not signed in"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    profile?.statusMessage?.takeIf { it.isNotBlank() }?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    profile?.mid?.let {
                        Text(
                            it,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        Spacer(Modifier.padding(top = 20.dp))

        Text(
            t("Notifications"),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp),
        )

        Row(
            Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(Modifier.weight(1f)) {
                Text(t("Notify on new messages"), style = MaterialTheme.typography.bodyLarge)
                Text(
                    t("The connection stays open either way — this only controls whether messages raise a notification."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(12.dp))
            Switch(checked = notificationsEnabled, onCheckedChange = onNotificationsChanged)
        }

        Row(
            Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(Modifier.weight(1f)) {
                Text(t("Mute official accounts"), style = MaterialTheme.typography.bodyLarge)
                Text(
                    t("LINE's service accounts and brand bots still arrive in your chats — they just never raise a notification."),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(12.dp))
            Switch(
                checked = muteBuddyNotifications,
                onCheckedChange = onMuteBuddyChanged,
            )
        }

        HorizontalDivider(Modifier.padding(vertical = 16.dp))

        Text(
            t("User interface"),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            UiMode.entries.forEachIndexed { index, mode ->
                SegmentedButton(
                    selected = uiMode == mode,
                    onClick = { onUiModeChanged(mode) },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index, count = UiMode.entries.size
                    ),
                ) {
                    Text(t(mode.label))
                }
            }
        }
        Text(
            t(uiMode.description),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp),
        )

        // Language names are never translated, and the heading is
        // bilingual on purpose: the control must be findable in both
        // languages.  Switching recreates the Activity (MainActivity).
        Text(
            "言語 / Language",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
        )
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            val langOptions = listOf(true to "日本語", false to "English")
            langOptions.forEachIndexed { index, (ja, label) ->
                SegmentedButton(
                    selected = languageJa == ja,
                    onClick = { onLanguageChanged(ja) },
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index, count = langOptions.size
                    ),
                ) {
                    Text(label)
                }
            }
        }

        if (uiMode == UiMode.Stock) {
            Text(
                t("Theme"),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
            )
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                val stockOptions = listOf(ThemeMode.System, ThemeMode.Light, ThemeMode.Dark)
                stockOptions.forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = stockThemeMode == mode,
                        onClick = { onStockThemeModeChanged(mode) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index, count = stockOptions.size
                        ),
                    ) {
                        Text(t(mode.label))
                    }
                }
            }
            Text(
                t("Applies to the Windows interface only."),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp),
            )
        }

        if (uiMode == UiMode.Legacy) {
            HorizontalDivider(Modifier.padding(vertical = 16.dp))

            Text(
                t("Appearance"),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp),
            )
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                ThemeMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = themeMode == mode,
                        onClick = { onThemeModeChanged(mode) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index, count = ThemeMode.entries.size
                        ),
                    ) {
                        Text(t(mode.label))
                    }
                }
            }

            Text(
                t("Dark base color"),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp),
            )
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                val baseOptions = listOf(false to t("Green"), true to t("Blue"))
                baseOptions.forEachIndexed { index, (blue, label) ->
                    SegmentedButton(
                        selected = darkBaseBlue == blue,
                        onClick = { onDarkBaseBlueChanged(blue) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index, count = baseOptions.size
                        ),
                    ) {
                        Text(label)
                    }
                }
            }
            Text(
                t("Turns the parts of the Dark theme that were green blue. The background and the blackish parts do not change (not applied to Midnight). The blue is based on #00345B."),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp),
            )

            HorizontalDivider(Modifier.padding(vertical = 16.dp))

            MotionSpeedSection()

            HorizontalDivider(Modifier.padding(vertical = 16.dp))

            GlassSection()
        }

        HorizontalDivider(Modifier.padding(vertical = 16.dp))

        Text(
            t("Chat colors"),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        // Light and dark themes keep separate colour sets; this section
        // edits the one the resolved theme is wearing now.
        val colorsDark = when (
            if (uiMode == UiMode.Legacy) themeMode else stockThemeMode
        ) {
            ThemeMode.System -> isSystemInDarkTheme()
            ThemeMode.Light -> false
            ThemeMode.Dark, ThemeMode.Midnight -> true
        }
        Text(
            if (colorsDark) t("Colors for dark mode") else t("Colors for light mode"),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        ChatColorPreview(
            chatBg = MaterialTheme.chatBackgroundColor,
            sent = MaterialTheme.sentBubbleColor,
            onSent = MaterialTheme.onSentBubbleColor,
            received = MaterialTheme.bubbleReceivedColor,
            onReceived = MaterialTheme.onBubbleReceivedColor,
        )
        Spacer(Modifier.height(4.dp))
        ColorSettingRow(
            label = t("Background"),
            color = MaterialTheme.chatBackgroundColor,
            custom = chatBgArgb != 0,
            onClick = { pickerSlot = ChatColorSlot.Background },
        )
        ColorSettingRow(
            label = t("Your messages"),
            color = MaterialTheme.sentBubbleColor,
            custom = sentBubbleArgb != 0,
            onClick = { pickerSlot = ChatColorSlot.Sent },
        )
        ColorSettingRow(
            label = t("Their messages"),
            color = MaterialTheme.bubbleReceivedColor,
            custom = receivedBubbleArgb != 0,
            onClick = { pickerSlot = ChatColorSlot.Received },
        )
        pickerSlot?.let { slot ->
            val title: String
            val initial: androidx.compose.ui.graphics.Color
            val custom: Boolean
            when (slot) {
                ChatColorSlot.Background -> {
                    title = t("Background color")
                    initial = MaterialTheme.chatBackgroundColor
                    custom = chatBgArgb != 0
                }
                ChatColorSlot.Sent -> {
                    title = t("Your message color")
                    initial = MaterialTheme.sentBubbleColor
                    custom = sentBubbleArgb != 0
                }
                ChatColorSlot.Received -> {
                    title = t("Their message color")
                    initial = MaterialTheme.bubbleReceivedColor
                    custom = receivedBubbleArgb != 0
                }
            }
            ColorPickerDialog(
                title = title,
                initial = initial,
                isCustom = custom,
                preview = { working ->
                    ChatColorPreview(
                        chatBg = if (slot == ChatColorSlot.Background) {
                            working
                        } else {
                            MaterialTheme.chatBackgroundColor
                        },
                        sent = if (slot == ChatColorSlot.Sent) {
                            working
                        } else {
                            MaterialTheme.sentBubbleColor
                        },
                        onSent = if (slot == ChatColorSlot.Sent) {
                            working.readableOnColor()
                        } else {
                            MaterialTheme.onSentBubbleColor
                        },
                        received = if (slot == ChatColorSlot.Received) {
                            working
                        } else {
                            MaterialTheme.bubbleReceivedColor
                        },
                        onReceived = if (slot == ChatColorSlot.Received) {
                            working.readableOnColor()
                        } else {
                            MaterialTheme.onBubbleReceivedColor
                        },
                    )
                },
                onDismiss = { pickerSlot = null },
                onReset = {
                    onChatColorChanged(slot, 0)
                    pickerSlot = null
                },
                onConfirm = { color ->
                    onChatColorChanged(slot, color.toArgb())
                    pickerSlot = null
                },
            )
        }

        HorizontalDivider(Modifier.padding(vertical = 16.dp))

        Text(
            t("Connection"),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        ConnectionDetail(connection)

        HorizontalDivider(Modifier.padding(vertical = 16.dp))

        PollingSection()

        HorizontalDivider(Modifier.padding(vertical = 16.dp))

        Text(
            t("Sign-in"),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp),
        )

        var hasPassword by remember { mutableStateOf(LineRepository.canReloginUnattended) }
        var autoRelogin by remember { mutableStateOf(LineRepository.autoReloginEnabled) }

        Row(
            Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(Modifier.weight(1f)) {
                Text(t("Sign in again automatically"), style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = if (hasPassword) {
                        t("LINE expires the session every few days (hours?). With this on the app signs itself back in — including while it is in the background, so message notifications keep arriving.")
                    } else {
                        t("No password saved. Sign out and sign in again with \"Stay signed in\" ticked to use this.")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(12.dp))
            Switch(
                checked = autoRelogin && hasPassword,
                enabled = hasPassword,
                onCheckedChange = {
                    autoRelogin = it
                    LineRepository.autoReloginEnabled = it
                },
            )
        }

        if (hasPassword) {
            LineRepository.savedEmail?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
            // Turning the switch off only stops the password being used;
            // this is how you actually get rid of it.
            TextButton(onClick = {
                LineRepository.forgetCredentials()
                hasPassword = false
            }) {
                Text(t("Forget saved password"))
            }
        }

        HorizontalDivider(Modifier.padding(vertical = 16.dp))

        Text(
            t("About"),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp),
        )
        Text(
            t("Unofficial client built by reverse-engineering LINE's desktop protocol. It violates LINE's terms of service and can get the account restricted or banned. Sealed group chats can be read and written, but sealed media is receive-only."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.padding(top = 24.dp))

        OutlinedButton(
            onClick = { confirmLogout = true },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(t("Sign out"))
        }

        Spacer(Modifier.padding(top = 12.dp))

        OutlinedButton(
            onClick = { confirmQuit = true },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            ),
        ) {
            Text(t("Quit app"))
        }
        Text(
            t("Stops the connection and closes the app. You stay signed in, but nothing arrives until you open it again."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp),
        )

        Spacer(Modifier.padding(top = 32.dp))
    }

    ConfirmLogoutDialog(confirmLogout, { confirmLogout = false }, onLogout)

    if (confirmQuit) {
        AlertDialog(
            onDismissRequest = { confirmQuit = false },
            title = { Text(t("Quit the app?")) },
            text = {
                Text(
                    t("The connection closes and no messages or notifications arrive until you open the app again. You stay signed in.")
                )
            },
            confirmButton = {
                TextButton(onClick = { confirmQuit = false; quitApp(context) }) {
                    Text(t("Quit"))
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmQuit = false }) { Text(t("Cancel")) }
            },
        )
    }
}

/**
 * Every cadence the poller runs on, editable, defaulting to the shipped values.
 *
 * There is no "apply" and no restart: the loops read each value once per tick,
 * so a change lands on the next one.  The bounds live on [PollingInterval]
 * rather than here — this only has to refuse to save what they reject.
 */
@Composable
private fun PollingSection() {
    val polling = LineRepository.sessionStore.polling
    val context = LocalContext.current
    // The store is not observable, so every row would keep showing the value it
    // was composed with.  Bumping this after a write is what re-reads them.
    var revision by remember { mutableIntStateOf(0) }
    var editing by remember { mutableStateOf<PollingInterval?>(null) }

    val seconds = remember(revision) { PollingInterval.entries.map { polling.seconds(it) } }
    val overridden = remember(revision) { polling.anyOverridden }
    val delivering = remember(revision) { polling.deliveryEnabled }

    // The service is what runs these loops, so it has to be told.  Turning the
    // last delivery path off leaves it nothing to do, and it should not sit in
    // the notification shade claiming otherwise.
    val applied: () -> Unit = {
        revision++
        if (LineRepository.auth.value is LineRepository.AuthState.LoggedIn) {
            if (polling.deliveryEnabled) {
                PollingService.start(context)
            } else {
                PollingService.stop(context)
                // stop() alone would leave the Connection section showing
                // whatever was true before this edit.
                LineRepository.setConnection(
                    LineRepository.Connection.Degraded(PollingService.OFF_REASON)
                )
            }
        }
    }

    Text(
        t("Polling"),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(bottom = 4.dp),
    )
    Text(
        t("How often the app asks LINE for anything new. Shorter waits mean messages land sooner and more requests go out — LINE restricts accounts that poll hard, so the defaults stay well clear of it. Set one to 0 to turn it off."),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 8.dp),
    )

    if (!delivering) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.errorContainer
            ),
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        ) {
            Text(
                t("Every way of receiving messages is off, so nothing arrives at all and the connection is stopped. Set the long-poll floor, the fallback check or the safety-net check back above 0."),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.padding(12.dp),
            )
        }
    }

    PollingInterval.entries.forEachIndexed { index, interval ->
        PollingIntervalRow(interval, seconds[index]) { editing = interval }
    }

    if (overridden) {
        TextButton(onClick = { polling.resetAll(); applied() }) {
            Text(t("Restore all defaults"))
        }
    }

    editing?.let { interval ->
        PollingIntervalDialog(
            interval = interval,
            current = seconds[interval.ordinal],
            onDismiss = { editing = null },
            onSave = { polling.set(interval, it); applied(); editing = null },
            onReset = { polling.reset(interval); applied(); editing = null },
        )
    }
}

@Composable
private fun PollingIntervalRow(
    interval: PollingInterval,
    seconds: Int,
    onClick: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(Modifier.weight(1f)) {
            Text(t(interval.label), style = MaterialTheme.typography.bodyLarge)
            Text(
                // At 0 the normal description describes something that is not
                // happening, so say what 0 does instead.
                if (seconds == 0) t(interval.zeroDescription) else t(interval.description),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                if (seconds == 0) t(interval.zeroLabel) else formatInterval(seconds),
                style = MaterialTheme.typography.titleMedium,
                color = if (seconds == 0) MaterialTheme.colorScheme.onSurfaceVariant
                else MaterialTheme.colorScheme.primary,
            )
            if (seconds != interval.defaultSeconds) {
                Text(
                    t("default %s", formatInterval(interval.defaultSeconds)),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PollingIntervalDialog(
    interval: PollingInterval,
    current: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit,
    onReset: () -> Unit,
) {
    var text by remember { mutableStateOf(current.toString()) }
    val parsed = text.toIntOrNull()
    // 0 is always legal and sits below minSeconds on purpose — it is the off
    // switch, not a cadence.
    val valid = parsed != null &&
        (parsed == 0 || (parsed >= interval.minSeconds && parsed <= interval.maxSeconds))

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(t(interval.label)) },
        text = {
            Column {
                Text(
                    t(interval.description),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.padding(top = 8.dp))
                Text(
                    "0 — ${t(interval.zeroLabel).lowercase()}: ${t(interval.zeroDescription)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.padding(top = 12.dp))
                OutlinedTextField(
                    // Digits only, so the value can never be out of range for a
                    // reason the supporting text does not explain.
                    value = text,
                    onValueChange = { text = it.filter(Char::isDigit).take(5) },
                    singleLine = true,
                    isError = text.isNotEmpty() && !valid,
                    label = { Text(t("Seconds")) },
                    supportingText = {
                        Text(
                            t(
                                "0, or %d–%ds · default %ds",
                                interval.minSeconds,
                                interval.maxSeconds,
                                interval.defaultSeconds,
                            )
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                TextButton(onClick = onReset) { Text(t("Restore default")) }
            }
        },
        confirmButton = {
            TextButton(enabled = valid, onClick = { parsed?.let(onSave) }) { Text(t("Save")) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(t("Cancel")) }
        },
    )
}

/** Minutes once seconds stop reading as a duration anyone can picture. */
private fun formatInterval(seconds: Int): String = when {
    seconds < 60 -> t("%ds", seconds)
    seconds % 60 == 0 -> t("%d min", seconds / 60)
    else -> t("%d min %ds", seconds / 60, seconds % 60)
}

/**
 * Stop everything and leave.
 *
 * The service is stopped first and through the framework, so its started state
 * is cleared before the process goes: a foreground service that is merely killed
 * is restarted by Android, which would put the notification straight back.
 */
private fun quitApp(context: Context) {
    PollingService.stop(context)
    context.findActivity()?.finishAndRemoveTask()
    exitProcess(0)
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * The live state of message delivery, with the raw probe output.
 *
 * This exists to be copied into a bug report: when the long-poll route is
 * wrong, the per-candidate errors name the endpoint and method the server
 * rejected, which is the only thing that identifies the right one.
 */
@Composable
private fun ConnectionDetail(connection: Connection) {
    val context = LocalContext.current

    val (label, detail) = when (connection) {
        is Connection.Live -> {
            val mode = if (connection.shortPolling) t("Connected, checking every few seconds")
            else t("Connected, live")
            mode + connection.route?.let { " — $it" }.orEmpty() to null
        }

        is Connection.Degraded -> t("Poll unavailable — checking on a timer") to connection.reason
        is Connection.Idle -> t("Not connected") to null
    }

    val lastCheck by LineRepository.lastCheck.collectAsState()

    Text(label, style = MaterialTheme.typography.bodyLarge)
    Text(
        text = if (lastCheck == 0L) {
            t("Background check has not run yet")
        } else {
            t("Last background check: %s", formatTimestamp(lastCheck))
        },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    if (detail != null) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
            ),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        ) {
            Column(Modifier.padding(12.dp)) {
                Text(
                    text = detail,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(
                    onClick = {
                        context.getSystemService(ClipboardManager::class.java)
                            ?.setPrimaryClip(ClipData.newPlainText("LINE poll diagnostics", detail))
                    },
                    modifier = Modifier.align(Alignment.End),
                ) {
                    Text(t("Copy"))
                }
            }
        }
    }
}

@Composable
private fun ConfirmLogoutDialog(
    visible: Boolean,
    onDismiss: () -> Unit,
    onLogout: () -> Unit,
) {
    if (visible) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(t("Sign out?")) },
            text = {
                Text(
                    t("This also deletes the stored E2EE key. Signing back in will need another PIN confirmation on your phone, and messages sealed with the old key become unreadable.")
                )
            },
            confirmButton = {
                TextButton(onClick = { onDismiss(); onLogout() }) { Text(t("Sign out")) }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text(t("Cancel")) }
            },
        )
    }
}


/**
 * The live speeds for each animation family, editable, defaulting to 1.0×.
 * Ported from the old app's settings: the store is not observable, so a bump
 * forces every row to re-read; MotionConfig is read on every frame, so a
 * change lands on the very next animation.
 */
@Composable
private fun MotionSpeedSection() {
    var revision by remember { mutableIntStateOf(0) }
    val store = LineRepository.sessionStore

    val menuSpeed = remember(revision) { store.animSpeedMenu }
    val paneSpeed = remember(revision) { store.animSpeedPane }
    val mediaSpeed = remember(revision) { store.animSpeedMedia }
    val generalSpeed = remember(revision) { store.animSpeedGeneral }

    Text(
        t("Animation speed"),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(bottom = 4.dp),
    )
    Text(
        t("Adjust each kind of speed individually. 1.0× is the factory default, and larger is faster."),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 8.dp),
    )

    SpeedRow(
        label = t("Menu (glass card opened by long-press)"),
        value = menuSpeed,
        onChange = { store.animSpeedMenu = it; MotionConfig.menuSpeed = it; revision++ },
    )
    SpeedRow(
        label = t("Screen transitions (list, chats, profile)"),
        value = paneSpeed,
        onChange = { store.animSpeedPane = it; MotionConfig.paneSpeed = it; revision++ },
    )
    SpeedRow(
        label = t("Photo & video viewer"),
        value = mediaSpeed,
        onChange = { store.animSpeedMedia = it; MotionConfig.mediaSpeed = it; revision++ },
    )
    SpeedRow(
        label = t("Other fades, appearances and disappearances"),
        value = generalSpeed,
        onChange = { store.animSpeedGeneral = it; MotionConfig.generalSpeed = it; revision++ },
    )

    if (menuSpeed != 1f || paneSpeed != 1f || mediaSpeed != 1f || generalSpeed != 1f) {
        TextButton(onClick = {
            store.animSpeedMenu = 1f; MotionConfig.menuSpeed = 1f
            store.animSpeedPane = 1f; MotionConfig.paneSpeed = 1f
            store.animSpeedMedia = 1f; MotionConfig.mediaSpeed = 1f
            store.animSpeedGeneral = 1f; MotionConfig.generalSpeed = 1f
            revision++
        }) {
            Text(t("Restore all defaults"))
        }
    }
}

@Composable
private fun SpeedRow(
    label: String,
    value: Float,
    onChange: (Float) -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            Text(
                "×%.2f".format(value),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = 0.25f..2.5f,
            steps = 8,
        )
    }
}

/**
 * How much of the glass rendering pipeline runs.  Ported from the old app's
 * settings; applied live through [GlassConfig.level].
 */
@Composable
private fun GlassSection() {
    val store = LineRepository.sessionStore
    var selected by remember { mutableStateOf(store.glassLevel) }

    Text(
        t("Glass rendering"),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(bottom = 4.dp),
    )
    Text(
        t("The amount of glass effect (blur, refraction and brightness tracking) applied to the UI. Lighter settings save power and feel snappier, but show less visual information. Pick what suits your device."),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(bottom = 8.dp),
    )

    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        GlassLevel.entries.forEachIndexed { index, level ->
            SegmentedButton(
                selected = selected == level,
                onClick = {
                    selected = level
                    store.glassLevel = level
                    GlassConfig.level = level
                },
                shape = SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = GlassLevel.entries.size,
                ),
            ) {
                Text(
                    text = t(glassLevelLabel(level)),
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }

    Text(
        t(glassLevelDescription(selected)),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 8.dp),
    )
}

/**
 * English source strings for [GlassLevel]'s labels and descriptions.
 *
 * The enum itself is authored in Japanese (it came over with the old
 * app's settings), so the lookup keys are picked here at the use site:
 * [t] falls back to them in English, and the settings string table maps
 * them back to the enum's own wording in Japanese.
 */
private fun glassLevelLabel(level: GlassLevel): String = when (level) {
    GlassLevel.Standard -> "Highest"
    GlassLevel.Slight -> "High"
    GlassLevel.Light -> "Medium"
    GlassLevel.Eco -> "Low"
    GlassLevel.Lightest -> "Lowest"
}

private fun glassLevelDescription(level: GlassLevel): String = when (level) {
    GlassLevel.Standard ->
        "Enables everything: backdrop sampling, blur, refraction, chromatic aberration and brightness tracking. The prettiest setting, and the heaviest."
    GlassLevel.Slight ->
        "Stops backdrop brightness tracking. Blur and refraction stay, so it looks almost identical, but the per-frame backdrop read-back stops."
    GlassLevel.Light ->
        "Stops the gloss and chromatic aberration, and thins the blur. The refracted glass texture stays, but the edge highlight is gone."
    GlassLevel.Eco ->
        "Keeps the refracted glass texture while minimising the blur to get lighter still. Gloss and brightness tracking are off. A genuine glass look, with no roughness."
    GlassLevel.Lightest ->
        "Stops sampling the backdrop altogether and substitutes a plain translucent surface. The lightest of all, but with no glass texture."
}
