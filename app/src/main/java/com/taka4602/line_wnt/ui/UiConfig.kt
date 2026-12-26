package com.taka4602.line_wnt.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Whether the legacy (old app) UI is active, mirrored as snapshot state so
 * deeply-nested composables — bubble menus, pane specs — can pick their
 * rendering without threading the mode through every signature.  Written by
 * AppRoot from the persisted [com.taka4602.line_wnt.data.UiMode]; the
 * persisted copy lives in SessionStore.
 */
object UiConfig {
    var legacy: Boolean by mutableStateOf(true)
}
