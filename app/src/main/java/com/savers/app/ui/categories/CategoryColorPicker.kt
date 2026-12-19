package com.savers.app.ui.categories

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp

val CATEGORY_COLOR_SWATCHES: List<String> = listOf(
    "#0F766E",
    "#0D9488",
    "#16A34A",
    "#2563EB",
    "#4F46E5",
    "#7C3AED",
    "#DB2777",
    "#E11D48",
    "#EA580C",
    "#D97706",
    "#475569",
    "#78350F",
)

/**
 * Mengurai string "#RRGGBB" menjadi Compose Color secara aman (null jika kosong/tidak valid).
 */
fun parseRgbHexColor(hex: String?): Color? {
    val normalized = hex?.trim()?.uppercase().orEmpty()
    if (!Regex("^#[0-9A-F]{6}$").matches(normalized)) return null
    return runCatching { Color(AndroidColor.parseColor(normalized)) }.getOrNull()
}

/**
 * Mengonversi nilai HSV menjadi string "#RRGGBB" uppercase (tanpa alpha #AARRGGBB).
 */
fun hsvToRgbHex(hue: Float, saturation: Float, value: Float): String {
    val argb = AndroidColor.HSVToColor(floatArrayOf(hue.coerceIn(0f, 360f), saturation.coerceIn(0f, 1f), value.coerceIn(0f, 1f)))
    val r = AndroidColor.red(argb)
    val g = AndroidColor.green(argb)
    val b = AndroidColor.blue(argb)
    return String.format("#%02X%02X%02X", r, g, b)
}

private fun rgbHexToHsv(hex: String?): FloatArray {
    val hsv = floatArrayOf(175f, 0.87f, 0.46f)
    val normalized = hex?.trim()?.uppercase().orEmpty()
    if (Regex("^#[0-9A-F]{6}$").matches(normalized)) {
        runCatching { AndroidColor.colorToHSV(AndroidColor.parseColor(normalized), hsv) }
    }
    return hsv
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryColorSelector(
    selectedHex: String,
    errorText: String?,
    onSelectHex: (String) -> Unit,
    onOpenCustomPicker: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val normalizedSelected = selectedHex.trim().uppercase()
    val parsedColor = parseRgbHexColor(normalizedSelected)

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Warna kategori (opsional)", style = MaterialTheme.typography.labelMedium)

        // Pratinjau warna aktif
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(parsedColor ?: MaterialTheme.colorScheme.surface)
                            .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (parsedColor == null) {
                            Text("—", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Column {
                        Text(
                            if (parsedColor == null) "Tanpa warna" else "Warna dipilih",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        if (parsedColor != null) {
                            Text(
                                normalizedSelected,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                FilterChip(
                    selected = parsedColor == null,
                    onClick = { onSelectHex("") },
                    label = { Text("Tanpa warna") },
                )
            }
        }

        // Palet swatch terkurasi
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CATEGORY_COLOR_SWATCHES.forEach { hex ->
                val swatchColor = parseRgbHexColor(hex) ?: MaterialTheme.colorScheme.primary
                val isSelected = normalizedSelected == hex
                val checkTint = if (swatchColor.luminance() > 0.5f) Color.Black else Color.White
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(swatchColor)
                        .border(
                            width = if (isSelected) 3.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant,
                            shape = CircleShape,
                        )
                        .clickable { onSelectHex(hex) },
                    contentAlignment = Alignment.Center,
                ) {
                    if (isSelected) {
                        Text("✓", color = checkTint, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        OutlinedButton(onClick = onOpenCustomPicker, modifier = Modifier.fillMaxWidth()) {
            Text("Warna lainnya…")
        }

        errorText?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun CustomHsvColorPickerDialog(
    initialHex: String?,
    onDismiss: () -> Unit,
    onConfirmHex: (String) -> Unit,
) {
    val initialHsv = remember(initialHex) { rgbHexToHsv(initialHex) }
    var hue by remember(initialHex) { mutableFloatStateOf(initialHsv[0]) }
    var saturation by remember(initialHex) { mutableFloatStateOf(initialHsv[1]) }
    var value by remember(initialHex) { mutableFloatStateOf(initialHsv[2]) }

    val previewHex = hsvToRgbHex(hue, saturation, value)
    val previewColor = parseRgbHexColor(previewHex) ?: MaterialTheme.colorScheme.primary
    val previewTextColor = if (previewColor.luminance() > 0.5f) Color.Black else Color.White

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pilih warna kustom") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(previewColor)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(previewHex, color = previewTextColor, style = MaterialTheme.typography.titleMedium)
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Warna (Hue): ${hue.toInt()}°", style = MaterialTheme.typography.labelMedium)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color.Red,
                                        Color.Yellow,
                                        Color.Green,
                                        Color.Cyan,
                                        Color.Blue,
                                        Color.Magenta,
                                        Color.Red,
                                    ),
                                ),
                            ),
                    )
                    Slider(value = hue, onValueChange = { hue = it }, valueRange = 0f..360f)
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Kejenuhan (Saturation): ${(saturation * 100).toInt()}%", style = MaterialTheme.typography.labelMedium)
                    Slider(value = saturation, onValueChange = { saturation = it }, valueRange = 0f..1f)
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Kecerahan (Brightness): ${(value * 100).toInt()}%", style = MaterialTheme.typography.labelMedium)
                    Slider(value = value, onValueChange = { value = it }, valueRange = 0f..1f)
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirmHex(previewHex) }) {
                Text("Gunakan warna")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        },
    )
}
