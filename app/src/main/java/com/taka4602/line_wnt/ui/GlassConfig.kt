package com.taka4602.line_wnt.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.taka4602.line_wnt.data.GlassLevel

/**
 * The live [GlassLevel], read by every glass surface and written by the settings
 * tab.  Held as snapshot state so flipping it repaints the whole UI immediately
 * with no restart.
 *
 * The persisted copy lives in
 * [com.taka4602.line_wnt.data.SessionStore.glassLevel]; this is the in-memory
 * mirror the composables observe.
 */
object GlassConfig {
    var level: GlassLevel by mutableStateOf(GlassLevel.Standard)
}

