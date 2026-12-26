package com.taka4602.line_wnt.data

import android.content.Context

/**
 * Access token, refresh token and the login email, in app-private storage.
 *
 * The E2EE private keys live separately under `filesDir` in the layout the
 * Python client uses — see `E2eeStore`.
 */
class SessionStore(context: Context) {

    private val prefs = context.getSharedPreferences("line_session", Context.MODE_PRIVATE)

    /** How often the poller does each of the things it does.  See [PollingSettings]. */
    val polling = PollingSettings(prefs)

    var accessToken: String?
        get() = prefs.getString(KEY_ACCESS, null)
        set(v) = prefs.edit().putString(KEY_ACCESS, v).apply()

    var refreshToken: String?
        get() = prefs.getString(KEY_REFRESH, null)
        set(v) = prefs.edit().putString(KEY_REFRESH, v).apply()

    var email: String?
        get() = prefs.getString(KEY_EMAIL, null)
        set(v) = prefs.edit().putString(KEY_EMAIL, v).apply()

    /** Notifications stay on unless the user turns them off in Settings. */
    var notificationsEnabled: Boolean
        get() = prefs.getBoolean(KEY_NOTIFY, true)
        set(v) = prefs.edit().putBoolean(KEY_NOTIFY, v).apply()

    /**
     * Official accounts broadcast a lot; muting just them keeps the master
     * switch on for people.  Off by default so nobody loses a message silently.
     */
    var muteBuddyNotifications: Boolean
        get() = prefs.getBoolean(KEY_MUTE_BUDDY, false)
        set(v) = prefs.edit().putBoolean(KEY_MUTE_BUDDY, v).apply()

    /** Which UI the app wears.  See [UiMode]. */
    var uiMode: UiMode
        get() = UiMode.fromKey(prefs.getString(KEY_UI_MODE, null))
        set(v) = prefs.edit().putString(KEY_UI_MODE, v.key).apply()

    /** Follows the system unless the user pins it in Settings.  See [ThemeMode]. */
    var themeMode: ThemeMode
        get() = ThemeMode.fromKey(prefs.getString(KEY_THEME, null))
        set(v) = prefs.edit().putString(KEY_THEME, v.key).apply()

    /** The stock (Windows) UI's own theme choice: System / Light / Dark. */
    var stockThemeMode: ThemeMode
        get() = ThemeMode.fromKey(prefs.getString(KEY_STOCK_THEME, null))
        set(v) = prefs.edit().putString(KEY_STOCK_THEME, v.key).apply()

    /** Custom chat colours (ARGB ints); 0 means "theme default". */
    var chatBgColorArgb: Int
        get() = prefs.getInt(KEY_CHAT_BG, 0)
        set(v) = prefs.edit().putInt(KEY_CHAT_BG, v).apply()

    var sentBubbleColorArgb: Int
        get() = prefs.getInt(KEY_SENT_BUBBLE, 0)
        set(v) = prefs.edit().putInt(KEY_SENT_BUBBLE, v).apply()

    var receivedBubbleColorArgb: Int
        get() = prefs.getInt(KEY_RECEIVED_BUBBLE, 0)
        set(v) = prefs.edit().putInt(KEY_RECEIVED_BUBBLE, v).apply()

    /** The dark themes' own custom chat colours; 0 = theme default. */
    var chatBgColorArgbDark: Int
        get() = prefs.getInt(KEY_CHAT_BG_DARK, 0)
        set(v) = prefs.edit().putInt(KEY_CHAT_BG_DARK, v).apply()

    var sentBubbleColorArgbDark: Int
        get() = prefs.getInt(KEY_SENT_BUBBLE_DARK, 0)
        set(v) = prefs.edit().putInt(KEY_SENT_BUBBLE_DARK, v).apply()

    var receivedBubbleColorArgbDark: Int
        get() = prefs.getInt(KEY_RECEIVED_BUBBLE_DARK, 0)
        set(v) = prefs.edit().putInt(KEY_RECEIVED_BUBBLE_DARK, v).apply()

    /** UI language: true = Japanese (the default), false = English. */
    var languageJa: Boolean
        get() = prefs.getBoolean(KEY_LANGUAGE_JA, true)
        set(v) = prefs.edit().putBoolean(KEY_LANGUAGE_JA, v).apply()

    /** Dark theme base: false = the green palette, true = #00345B blue. */
    var darkBaseBlue: Boolean
        get() = prefs.getBoolean(KEY_DARK_BASE_BLUE, false)
        set(v) = prefs.edit().putBoolean(KEY_DARK_BASE_BLUE, v).apply()

    /**
     * How much of the glass rendering pipeline runs (legacy UI only).
     * Defaults to Standard.  See [GlassLevel].
     */
    var glassLevel: GlassLevel
        get() = GlassLevel.fromKey(prefs.getString(KEY_GLASS, null))
        set(v) = prefs.edit().putString(KEY_GLASS, v.key).apply()

    /**
     * Animation speed multipliers (legacy UI only), one per category.
     * 1.0 is the authored pace; larger is faster.  Mirrored into
     * MotionConfig's live state.
     */
    var animSpeedMenu: Float
        get() = prefs.getFloat(KEY_ANIM_MENU, 1f).coerceIn(0.25f, 2.5f)
        set(v) = prefs.edit().putFloat(KEY_ANIM_MENU, v.coerceIn(0.25f, 2.5f)).apply()

    var animSpeedPane: Float
        get() = prefs.getFloat(KEY_ANIM_PANE, 1f).coerceIn(0.25f, 2.5f)
        set(v) = prefs.edit().putFloat(KEY_ANIM_PANE, v.coerceIn(0.25f, 2.5f)).apply()

    var animSpeedMedia: Float
        get() = prefs.getFloat(KEY_ANIM_MEDIA, 1f).coerceIn(0.25f, 2.5f)
        set(v) = prefs.edit().putFloat(KEY_ANIM_MEDIA, v.coerceIn(0.25f, 2.5f)).apply()

    var animSpeedGeneral: Float
        get() = prefs.getFloat(KEY_ANIM_GENERAL, 1f).coerceIn(0.25f, 2.5f)
        set(v) = prefs.edit().putFloat(KEY_ANIM_GENERAL, v.coerceIn(0.25f, 2.5f)).apply()

    /**
     * Whether a dead session may be rebuilt from the stored password without
     * asking.  Separate from whether a password exists, so turning this off
     * does not throw the password away — and turning it back on does not mean
     * typing it again.
     */
    var autoReloginEnabled: Boolean
        get() = prefs.getBoolean(KEY_AUTO_RELOGIN, true)
        set(v) = prefs.edit().putBoolean(KEY_AUTO_RELOGIN, v).apply()

    /**
     * The last message id seen in each chat, surviving process death.
     *
     * Without this a restarted process cannot tell a backlog from a first
     * sweep, and the sweep suppresses everything rather than risk notifying for
     * every conversation at once — so anything that arrived while the app was
     * dead was dropped silently.
     *
     * Stored as a string set to keep this dependency-free.  The separator is a
     * tab, which cannot appear in either a MID or a message id.
     */
    var lastSeenIds: Map<String, String>
        get() = prefs.getStringSet(KEY_LAST_SEEN, null).orEmpty()
            .mapNotNull { entry ->
                val at = entry.indexOf(SEP)
                if (at <= 0) null else entry.substring(0, at) to entry.substring(at + 1)
            }
            .toMap()
        set(v) = prefs.edit()
            .putStringSet(KEY_LAST_SEEN, v.map { "${it.key}$SEP${it.value}" }.toSet())
            .apply()

    fun saveTokens(access: String, refresh: String?) = prefs.edit()
        .putString(KEY_ACCESS, access)
        .putString(KEY_REFRESH, refresh)
        .apply()

    fun clear() = prefs.edit().clear().apply()

    private companion object {
        const val KEY_ACCESS = "access_token"
        const val KEY_REFRESH = "refresh_token"
        const val KEY_EMAIL = "email"
        const val KEY_NOTIFY = "notifications"
        const val KEY_MUTE_BUDDY = "mute_buddy_notifications"
        const val KEY_AUTO_RELOGIN = "auto_relogin"
        const val KEY_UI_MODE = "ui_mode"
        const val KEY_THEME = "theme_mode"
        const val KEY_STOCK_THEME = "stock_theme_mode"
        const val KEY_CHAT_BG = "chat_bg_color"
        const val KEY_SENT_BUBBLE = "sent_bubble_color"
        const val KEY_RECEIVED_BUBBLE = "received_bubble_color"
        const val KEY_CHAT_BG_DARK = "chat_bg_color_dark"
        const val KEY_SENT_BUBBLE_DARK = "sent_bubble_color_dark"
        const val KEY_RECEIVED_BUBBLE_DARK = "received_bubble_color_dark"
        const val KEY_DARK_BASE_BLUE = "dark_base_blue"
        const val KEY_LANGUAGE_JA = "language_ja"
        const val KEY_GLASS = "glass_level"
        const val KEY_ANIM_MENU = "anim_speed_menu"
        const val KEY_ANIM_PANE = "anim_speed_pane"
        const val KEY_ANIM_MEDIA = "anim_speed_media"
        const val KEY_ANIM_GENERAL = "anim_speed_general"
        const val KEY_LAST_SEEN = "last_seen_ids"
        const val SEP = '\t'
    }
}
