package com.taka4602.line_wnt

import com.taka4602.line_wnt.ui.AppLang
import com.taka4602.line_wnt.ui.theme.ChatColors
import androidx.compose.foundation.isSystemInDarkTheme
import com.taka4602.line_wnt.ui.screens.ChatColorSlot
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.taka4602.line_wnt.data.LineRepository
import com.taka4602.line_wnt.data.ThemeMode
import com.taka4602.line_wnt.data.UiMode
import com.taka4602.line_wnt.service.PollingService
import com.taka4602.line_wnt.ui.AppRoot
import com.taka4602.line_wnt.ui.theme.LegacyTheme
import com.taka4602.line_wnt.ui.theme.LineChromeTheme
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val requestNotifications =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    private var pendingChatMid by mutableStateOf<String?>(null)
    private var uiMode by mutableStateOf(UiMode.Legacy)
    private var themeMode by mutableStateOf(ThemeMode.System)
    private var stockThemeMode by mutableStateOf(ThemeMode.System)
    private var chatBgArgb by mutableStateOf(0)
    private var sentBubbleArgb by mutableStateOf(0)
    private var receivedBubbleArgb by mutableStateOf(0)
    private var chatBgDarkArgb by mutableStateOf(0)
    private var sentBubbleDarkArgb by mutableStateOf(0)
    private var receivedBubbleDarkArgb by mutableStateOf(0)
    private var darkBaseBlue by mutableStateOf(false)
    private var languageJa by mutableStateOf(true)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (BuildConfig.MOCK) {
            // Demo flavor: canned data only, so no session restore and no
            // poller — there is nothing on the wire to poll.
            LineRepository.initMock(this)
        } else {
            LineRepository.init(this)
            // The poller only makes sense once there is a session, and it has
            // to outlive this Activity — hence a service rather than a coroutine.
            lifecycleScope.launch {
                LineRepository.auth.collectLatest { state ->
                    when (state) {
                        is LineRepository.AuthState.LoggedIn -> PollingService.start(this@MainActivity)
                        // Failed means recovery gave up and the user has to sign in
                        // again; leaving the service running would just spin.
                        is LineRepository.AuthState.LoggedOut,
                        is LineRepository.AuthState.Failed,
                        -> PollingService.stop(this@MainActivity)
                        else -> Unit
                    }
                }
            }
        }

        // The persisted look, read once here: the system-bar treatment and the
        // window background are Activity-level and cannot follow a Compose
        // recomposition, so a UI-mode switch recreates the Activity (see
        // onUiModeChanged) and lands back here with the new values.
        val store = runCatching { LineRepository.sessionStore }.getOrNull()
        if (store != null) {
            uiMode = store.uiMode
            themeMode = store.themeMode
            stockThemeMode = store.stockThemeMode
            chatBgArgb = store.chatBgColorArgb
            sentBubbleArgb = store.sentBubbleColorArgb
            receivedBubbleArgb = store.receivedBubbleColorArgb
            chatBgDarkArgb = store.chatBgColorArgbDark
            sentBubbleDarkArgb = store.sentBubbleColorArgbDark
            receivedBubbleDarkArgb = store.receivedBubbleColorArgbDark
            darkBaseBlue = store.darkBaseBlue
            languageJa = store.languageJa
        }

        // The string tables read this global; set it before any UI or
        // service string is built.
        AppLang.japanese = languageJa

        if (uiMode == UiMode.Legacy) {
            // The status bar treatment follows the resolved theme, so its
            // icons stay readable: light icons over the slate strip on the
            // dark themes, dark icons over the light strip on the light
            // theme.  The navigation bar stays transparent, and LegacyTheme
            // keeps the icon appearance live once it knows the theme.
            val systemDark = (resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
            val legacyDark = when (themeMode) {
                ThemeMode.System -> systemDark
                ThemeMode.Light -> false
                ThemeMode.Dark, ThemeMode.Midnight -> true
            }
            enableEdgeToEdge(
                statusBarStyle = if (legacyDark) {
                    SystemBarStyle.dark(0xFF6193AD.toInt())
                } else {
                    SystemBarStyle.light(
                        0xFFFBFDF7.toInt(), 0xFF6193AD.toInt(),
                    )
                },
                navigationBarStyle = SystemBarStyle.auto(
                    Color.TRANSPARENT, Color.TRANSPARENT
                ),
            )
        } else {
            // Stock bars are transparent; the icon colour follows the
            // resolved stock theme (LineChromeTheme also keeps it live).
            val systemDark = (resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
            val stockDark = when (stockThemeMode) {
                ThemeMode.System -> systemDark
                ThemeMode.Light -> false
                ThemeMode.Dark, ThemeMode.Midnight -> true
            }
            if (stockDark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                    navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                )
            } else {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.light(
                        Color.TRANSPARENT, Color.TRANSPARENT
                    ),
                    navigationBarStyle = SystemBarStyle.light(
                        Color.TRANSPARENT, Color.TRANSPARENT
                    ),
                )
            }
        }
        window.setBackgroundDrawable(ColorDrawable(windowBackgroundColor()))

        pendingChatMid = intent?.getStringExtra(EXTRA_CHAT_MID)
        askForNotifications()

        setContent {
            // Which brightness the chat-colour settings edit: the resolved
            // darkness of the active UI's theme.  The themes resolve the
            // same way when they pick which stored set to apply.
            val systemDarkNow = isSystemInDarkTheme()
            val settingsDark = when (
                if (uiMode == UiMode.Legacy) themeMode else stockThemeMode
            ) {
                ThemeMode.System -> systemDarkNow
                ThemeMode.Light -> false
                ThemeMode.Dark, ThemeMode.Midnight -> true
            }
            val root: @androidx.compose.runtime.Composable () -> Unit = {
                AppRoot(
                    pendingChatMid = pendingChatMid,
                    onPendingChatConsumed = { pendingChatMid = null },
                    uiMode = uiMode,
                    onUiModeChanged = { applyUiMode(it) },
                    themeMode = themeMode,
                    onThemeModeChanged = {
                        themeMode = it
                        runCatching { LineRepository.sessionStore.themeMode = it }
                    },
                    stockThemeMode = stockThemeMode,
                    onStockThemeModeChanged = {
                        stockThemeMode = it
                        runCatching { LineRepository.sessionStore.stockThemeMode = it }
                    },
                    chatBgArgb = if (settingsDark) chatBgDarkArgb else chatBgArgb,
                    sentBubbleArgb = if (settingsDark) {
                        sentBubbleDarkArgb
                    } else {
                        sentBubbleArgb
                    },
                    receivedBubbleArgb = if (settingsDark) {
                        receivedBubbleDarkArgb
                    } else {
                        receivedBubbleArgb
                    },
                    darkBaseBlue = darkBaseBlue,
                    languageJa = languageJa,
                    onLanguageChanged = { ja ->
                        languageJa = ja
                        AppLang.japanese = ja
                        runCatching { LineRepository.sessionStore.languageJa = ja }
                        recreate()
                    },
                    onDarkBaseBlueChanged = {
                        darkBaseBlue = it
                        runCatching { LineRepository.sessionStore.darkBaseBlue = it }
                    },
                    onChatColorChanged = { slot, argb ->
                        val store = LineRepository.sessionStore
                        when (slot) {
                            ChatColorSlot.Background -> {
                                if (settingsDark) {
                                    chatBgDarkArgb = argb
                                    runCatching { store.chatBgColorArgbDark = argb }
                                } else {
                                    chatBgArgb = argb
                                    runCatching { store.chatBgColorArgb = argb }
                                }
                            }
                            ChatColorSlot.Sent -> {
                                if (settingsDark) {
                                    sentBubbleDarkArgb = argb
                                    runCatching { store.sentBubbleColorArgbDark = argb }
                                } else {
                                    sentBubbleArgb = argb
                                    runCatching { store.sentBubbleColorArgb = argb }
                                }
                            }
                            ChatColorSlot.Received -> {
                                if (settingsDark) {
                                    receivedBubbleDarkArgb = argb
                                    runCatching {
                                        store.receivedBubbleColorArgbDark = argb
                                    }
                                } else {
                                    receivedBubbleArgb = argb
                                    runCatching { store.receivedBubbleColorArgb = argb }
                                }
                            }
                        }
                    },
                )
            }
            if (uiMode == UiMode.Legacy) {
                LegacyTheme(
                    themeMode = themeMode,
                    darkBaseBlue = darkBaseBlue,
                    chatColorsLight = ChatColors(
                        background = chatBgArgb.toComposeColor(),
                        sent = sentBubbleArgb.toComposeColor(),
                        received = receivedBubbleArgb.toComposeColor(),
                    ),
                    chatColorsDark = ChatColors(
                        background = chatBgDarkArgb.toComposeColor(),
                        sent = sentBubbleDarkArgb.toComposeColor(),
                        received = receivedBubbleDarkArgb.toComposeColor(),
                    ),
                ) { root() }
            } else {
                LineChromeTheme(
                    themeMode = stockThemeMode,
                    chatColorsLight = ChatColors(
                        background = chatBgArgb.toComposeColor(),
                        sent = sentBubbleArgb.toComposeColor(),
                        received = receivedBubbleArgb.toComposeColor(),
                    ),
                    chatColorsDark = ChatColors(
                        background = chatBgDarkArgb.toComposeColor(),
                        sent = sentBubbleDarkArgb.toComposeColor(),
                        received = receivedBubbleDarkArgb.toComposeColor(),
                    ),
                ) { root() }
            }
        }
    }

    /** What the window shows before Compose paints its first frame. */
    private fun windowBackgroundColor(): Int {
        if (uiMode == UiMode.Stock) {
            val sysDark = (resources.configuration.uiMode and
                Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
            val stockDark = when (stockThemeMode) {
                ThemeMode.System -> sysDark
                ThemeMode.Light -> false
                ThemeMode.Dark, ThemeMode.Midnight -> true
            }
            return if (stockDark) 0xFF101410.toInt() else 0xFFFBFDF7.toInt()
        }
        val systemDark = (resources.configuration.uiMode and
            Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        val dark = when (themeMode) {
            ThemeMode.System -> systemDark
            ThemeMode.Light -> false
            ThemeMode.Dark -> true
            ThemeMode.Midnight -> true
        }
        return when {
            themeMode == ThemeMode.Midnight -> Color.BLACK
            dark -> 0xFF101410.toInt()
            else -> 0xFFFBFDF7.toInt()
        }
    }

    private fun applyUiMode(mode: UiMode) {
        runCatching { LineRepository.sessionStore.uiMode = mode }
        uiMode = mode
        // Bar styles and the window background are set in onCreate; the
        // clean way to re-run that with the new mode is a recreate.
        recreate()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingChatMid = intent.getStringExtra(EXTRA_CHAT_MID)
    }

    override fun onPause() {
        super.onPause()
        // While the app is backgrounded every chat counts as closed, so an
        // incoming message notifies instead of being silently folded in.
        // AppRoot claims it back on RESUMED — this is only half the handshake.
        LineRepository.openChatMid = null
    }

    private fun askForNotifications() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        val granted = ContextCompat.checkSelfPermission(
            this, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) requestNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    companion object {
        const val EXTRA_CHAT_MID = "chat_mid"
    }
}

/** 0 is the store's "no custom colour" sentinel. */
private fun Int.toComposeColor(): androidx.compose.ui.graphics.Color? =
    if (this == 0) null else androidx.compose.ui.graphics.Color(this)
