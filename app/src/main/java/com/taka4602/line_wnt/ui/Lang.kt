package com.taka4602.line_wnt.ui

/**
 * App language.  The UI is authored in English; Japanese is a lookup
 * table ([JaStrings]) keyed by the English source string.  MainActivity
 * persists the choice and recreates the Activity on a switch, so this
 * plain global is stable for an Activity's lifetime — composables and
 * background string builders (notifications, status lines) alike just
 * read it through [t].
 */
object AppLang {
    @Volatile
    var japanese: Boolean = true
}

/** The Japanese rendering of [en] while the app language is Japanese. */
fun t(en: String): String =
    if (AppLang.japanese) JaStrings[en] ?: en else en

/** [t] for strings carrying format placeholders (%d, %s, %1$s …). */
fun t(en: String, vararg args: Any?): String =
    (if (AppLang.japanese) JaStrings[en] ?: en else en).format(*args)
