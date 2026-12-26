package com.taka4602.line_wnt.data

/**
 * The theme preference, stored alongside the rest of [SessionStore].
 *
 * [System] tracks the device's day/night setting; [Light], [Dark], and
 * [Midnight] pin the app regardless of it. [Midnight] is a true-black variant
 * of [Dark] — same accent colours, pure black surfaces.
 */
enum class ThemeMode(val key: String, val label: String) {
    System("system", "System"),
    Light("light", "Light"),
    Dark("dark", "Dark"),
    Midnight("midnight", "Midnight");

    companion object {
        fun fromKey(key: String?): ThemeMode = entries.find { it.key == key } ?: System
    }
}
