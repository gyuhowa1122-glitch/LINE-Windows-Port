package com.taka4602.line_wnt.ui.screens

import com.taka4602.line_wnt.ui.t
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.taka4602.line_wnt.ui.theme.readableOnColor

/** Which chat colour a setting row edits. */
enum class ChatColorSlot { Background, Sent, Received }

/**
 * A miniature chat room drawn with the colours being configured, so the
 * effect of a pick is visible before opening a real conversation.
 */
@Composable
fun ChatColorPreview(
    chatBg: Color,
    sent: Color,
    onSent: Color,
    received: Color,
    onReceived: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(chatBg)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Box(
                Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                    ),
            )
            Spacer(Modifier.width(6.dp))
            Box(
                Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(received)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text(
                    t("Are you free tonight?"),
                    color = onReceived,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            Box(
                Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(sent)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                Text(
                    t("I am!"),
                    color = onSent,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

/** One tappable row in the チャットの色 section: label, swatch, state. */
@Composable
fun ColorSettingRow(
    label: String,
    color: Color,
    custom: Boolean,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(color)
                .border(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant,
                    RoundedCornerShape(10.dp),
                ),
        )
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            Text(
                if (custom) t("Custom") else t("Default"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            "›",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun Color.toHsv(): FloatArray {
    val hsv = FloatArray(3)
    android.graphics.Color.RGBToHSV(
        (red * 255).toInt(),
        (green * 255).toInt(),
        (blue * 255).toInt(),
        hsv,
    )
    return hsv
}

private fun Color.toHexText(): String =
    "#%06X".format(toArgb() and 0xFFFFFF)

private fun parseHex(text: String): Color? {
    val digits = text.trim().removePrefix("#")
    if (digits.length != 6) return null
    val value = digits.toIntOrNull(16) ?: return null
    return Color(0xFF000000 or value.toLong())
}

private val PRESET_COLORS: List<Color> = listOf(
    0xFF06C755, 0xFF3B82F6, 0xFF38BDF8, 0xFFA78BFA, 0xFFF472B6, 0xFFFB923C,
    0xFFFACC15, 0xFFFFFFFF, 0xFFECE5DD, 0xFF9CA3AF, 0xFF1F2937, 0xFF000000,
).map { Color(it) }

/**
 * A free colour picker: saturation/value square, hue bar, hex entry and
 * presets, with a live chat preview on top.  [onReset] is offered only
 * when the slot already holds a custom colour.
 */
@Composable
fun ColorPickerDialog(
    title: String,
    initial: Color,
    isCustom: Boolean,
    preview: @Composable (Color) -> Unit,
    onDismiss: () -> Unit,
    onReset: () -> Unit,
    onConfirm: (Color) -> Unit,
) {
    val start = remember { initial.toHsv() }
    var hue by remember { mutableFloatStateOf(start[0]) }
    var saturation by remember { mutableFloatStateOf(start[1]) }
    var value by remember { mutableFloatStateOf(start[2]) }
    val working = Color.hsv(hue, saturation, value)
    var hexText by remember { mutableStateOf(initial.toHexText()) }

    fun syncHex() {
        hexText = Color.hsv(hue, saturation, value).toHexText()
    }

    fun setFromColor(color: Color) {
        val hsv = color.toHsv()
        hue = hsv[0]
        saturation = hsv[1]
        value = hsv[2]
    }

    val density = LocalDensity.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                preview(working)

                // Saturation / value square.
                var svSize by remember { mutableStateOf(IntSize.Zero) }
                fun applySv(offset: Offset) {
                    if (svSize.width > 0 && svSize.height > 0) {
                        saturation = (offset.x / svSize.width).coerceIn(0f, 1f)
                        value = 1f - (offset.y / svSize.height).coerceIn(0f, 1f)
                        syncHex()
                    }
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.White, Color.hsv(hue, 1f, 1f)),
                            ),
                        )
                        .onSizeChanged { svSize = it }
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { applySv(it) },
                                onDrag = { change, _ -> applySv(change.position) },
                            )
                        },
                ) {
                    Box(
                        Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color.Black),
                                ),
                            ),
                    )
                    val wDp = with(density) { svSize.width.toDp() }
                    val hDp = with(density) { svSize.height.toDp() }
                    Box(
                        Modifier
                            .offset(
                                x = wDp * saturation - 9.dp,
                                y = hDp * (1f - value) - 9.dp,
                            )
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(working)
                            .border(2.dp, Color.White, CircleShape),
                    )
                }

                // Hue bar.
                var hueSize by remember { mutableStateOf(IntSize.Zero) }
                fun applyHue(offset: Offset) {
                    if (hueSize.width > 0) {
                        hue = (offset.x / hueSize.width).coerceIn(0f, 1f) * 360f
                        syncHex()
                    }
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(26.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(
                            Brush.horizontalGradient(
                                (0..12).map { Color.hsv(it * 30f, 1f, 1f) },
                            ),
                        )
                        .onSizeChanged { hueSize = it }
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { applyHue(it) },
                                onDrag = { change, _ -> applyHue(change.position) },
                            )
                        },
                ) {
                    val wDp = with(density) { hueSize.width.toDp() }
                    Box(
                        Modifier
                            .offset(x = wDp * (hue / 360f) - 9.dp, y = 4.dp)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color.hsv(hue, 1f, 1f))
                            .border(2.dp, Color.White, CircleShape),
                    )
                }

                OutlinedTextField(
                    value = hexText,
                    onValueChange = { raw ->
                        hexText = raw
                        parseHex(raw)?.let { setFromColor(it) }
                    },
                    label = { Text(t("Color code")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                // Presets.
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PRESET_COLORS.chunked(6).forEach { rowColors ->
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            rowColors.forEach { preset ->
                                Box(
                                    Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(preset)
                                        .border(
                                            1.dp,
                                            MaterialTheme.colorScheme.outlineVariant,
                                            CircleShape,
                                        )
                                        .clickable {
                                            setFromColor(preset)
                                            hexText = preset.toHexText()
                                        },
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(working) }) { Text(t("OK")) }
        },
        dismissButton = {
            Row {
                if (isCustom) {
                    TextButton(onClick = onReset) { Text(t("Reset to default")) }
                }
                TextButton(onClick = onDismiss) { Text(t("Cancel")) }
            }
        },
    )
}
