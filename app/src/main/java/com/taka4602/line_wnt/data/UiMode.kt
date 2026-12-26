package com.taka4602.line_wnt.data

/**
 * Which UI the app wears, chosen in Settings and stored in [SessionStore].
 *
 * [Legacy] is the old app's (LINE Chrome) look — Prismal glass, its theme
 * family and its motion — and is the only mode the old appearance settings
 * (theme mode, glass level, animation speeds) apply to.  [Stock] is this
 * app's own original look, exactly as the developer shipped it; the old
 * appearance settings are ignored there.
 */
enum class UiMode(val key: String, val label: String, val description: String) {
    Legacy(
        key = "legacy",
        label = "LINE Chrome UI",
        description = "The old app's look: glass surfaces, its themes and its motion. " +
            "The appearance settings below apply only in this mode.",
    ),
    Stock(
        key = "stock",
        label = "Windows UI",
        description = "This app's original look, unchanged. " +
            "The old app's appearance settings do not apply in this mode.",
    ),
    ;

    companion object {
        fun fromKey(key: String?): UiMode = entries.find { it.key == key } ?: Legacy
    }
}
