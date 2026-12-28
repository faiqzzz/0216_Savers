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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.savers.app.ui.components.CheckGlyphIcon
import com.savers.app.ui.components.SaversDialogSelectField
import com.savers.app.ui.components.SaversFilterPill

// Palet warna terkurasi yang harmonis dengan tema botanical emerald Savers
val CATEGORY_COLOR_SWATCHES: List<String> = listOf(
    "#2A7D3E",
    "#1B572A",
    "#0F766E",
    "#5BA85D",
    "#65A30D",
    "#C47F17",
    "#D97706",
    "#B45309",
    "#C9372C",
    "#2563EB",
    "#475569",
    "#0E2417",
)

fun parseRgbHexColor(hex: String?): Color? {
    val normalized = hex?.trim()?.uppercase().orEmpty()
    if (!Regex("^#[0-9A-F]{6}$").matches(normalized)) return null
    return runCatching { Color(AndroidColor.parseColor(normalized)) }.getOrNull()
}

fun hsvToRgbHex(hue: Float, saturation: Float, value: Float): String {
    val argb = AndroidColor.HSVToColor(
        floatArrayOf(hue.coerceIn(0f, 360f), saturation.coerceIn(0f, 1f), value.coerceIn(0f, 1f)),
    )
    val r = AndroidColor.red(argb)
    val g = AndroidColor.green(argb)
    val b = AndroidColor.blue(argb)
    return String.format("#%02X%02X%02X", r, g, b)
}

private fun rgbHexToHsv(hex: String?): FloatArray {
    val hsv = floatArrayOf(134f, 0.66f, 0.49f)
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

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Warna kategori (opsional)",
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp, fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
        )

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(parsedColor ?: MaterialTheme.colorScheme.surface)
                            .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape),
                    )
                    Column {
                        Text(
                            text = if (parsedColor == null) "Tanpa warna" else "Warna aktif",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (parsedColor != null) {
                            Text(
                                text = normalizedSelected,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                SaversFilterPill(
                    label = "Tanpa warna",
                    selected = parsedColor == null,
                    onClick = { onSelectHex("") },
                )
            }
        }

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
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline,
                            shape = CircleShape,
                        )
                        .clickable { onSelectHex(hex) },
                    contentAlignment = Alignment.Center,
                ) {
                    if (isSelected) {
                        CheckGlyphIcon(tint = checkTint, size = 15.dp)
                    }
                }
            }
        }

        SaversDialogSelectField(
            label = "",
            valueText = "Pilih warna kustom",
            placeholder = "Pilih warna kustom",
            onClick = onOpenCustomPicker,
        )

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
    val pureHueColor = parseRgbHexColor(hsvToRgbHex(hue, 1f, 1f)) ?: MaterialTheme.colorScheme.primary
    val satStartColor = parseRgbHexColor(hsvToRgbHex(hue, 0f, value)) ?: Color.LightGray
    val satEndColor = parseRgbHexColor(hsvToRgbHex(hue, 1f, value)) ?: pureHueColor

    val sliderColors = SliderDefaults.colors(
        thumbColor = MaterialTheme.colorScheme.primary,
        activeTrackColor = MaterialTheme.colorScheme.primary,
        inactiveTrackColor = MaterialTheme.colorScheme.outline,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = "Pilih warna kustom",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(previewColor)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = previewHex,
                        color = previewTextColor,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Rona warna", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text("${hue.toInt()}°", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFFE05252),
                                        Color(0xFFE0B852),
                                        Color(0xFF4CA85D),
                                        Color(0xFF3E9E9E),
                                        Color(0xFF4C7BE0),
                                        Color(0xFF9C52E0),
                                        Color(0xFFE05252),
                                    ),
                                ),
                            ),
                    )
                    Slider(value = hue, onValueChange = { hue = it }, valueRange = 0f..360f, colors = sliderColors)
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Kejenuhan", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text("${(saturation * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Brush.horizontalGradient(listOf(satStartColor, satEndColor))),
                    )
                    Slider(value = saturation, onValueChange = { saturation = it }, valueRange = 0f..1f, colors = sliderColors)
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Kecerahan", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF0E1410), satEndColor))),
                    )
                    Slider(value = value, onValueChange = { value = it }, valueRange = 0f..1f, colors = sliderColors)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmHex(previewHex) },
                shape = RoundedCornerShape(50),
                modifier = Modifier.height(46.dp),
            ) {
                Text("Gunakan warna")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
    )
}
