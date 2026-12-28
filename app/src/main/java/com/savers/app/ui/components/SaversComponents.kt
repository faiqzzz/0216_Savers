package com.savers.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.savers.app.ui.theme.BotanicalGradientEnd
import com.savers.app.ui.theme.BotanicalGradientMid
import com.savers.app.ui.theme.BotanicalGradientStart
import com.savers.app.ui.theme.BotanicalSoftEnd
import com.savers.app.ui.theme.BotanicalSoftStart
import com.savers.app.ui.theme.DeepForestInk
import com.savers.app.ui.theme.ForestEmerald
import com.savers.app.ui.theme.PureWhite

fun botanicalHeroBrush(): Brush = Brush.linearGradient(
    colors = listOf(BotanicalGradientStart, BotanicalGradientMid, BotanicalGradientEnd),
    start = Offset(0f, 0f),
    end = Offset(700f, 700f),
)

fun botanicalSoftBannerBrush(): Brush = Brush.linearGradient(
    colors = listOf(BotanicalSoftStart, BotanicalSoftEnd),
    start = Offset(0f, 0f),
    end = Offset(900f, 300f),
)

/**
 * Top bar bergaya editorial fintech: tombol kembali melingkar putih di kiri,
 * judul bersih di tengah, dan aksi melingkar atau pil di kanan.
 */
@Composable
fun SaversTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    ) {
        if (onBack != null) {
            SaversCircleIconButton(
                contentDescription = "Kembali",
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart),
            ) { tint ->
                ChevronLeftIcon(tint = tint, size = 18.dp)
            }
        }

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 56.dp),
        )

        if (trailing != null) {
            Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                trailing()
            }
        }
    }
}

@Composable
fun SaversCircleIconButton(
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    size: Dp = 44.dp,
    icon: @Composable (Color) -> Unit,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .size(size)
            .semantics { this.contentDescription = contentDescription },
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shadowElevation = 2.dp,
    ) {
        Box(contentAlignment = Alignment.Center) {
            icon(if (enabled) contentColor else contentColor.copy(alpha = 0.4f))
        }
    }
}

@Composable
fun SaversCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content,
        )
    }
}

@Composable
fun SaversSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SearchGlyphIcon(tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 18.dp)
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (value.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .clickable(role = Role.Button) { onValueChange("") }
                        .semantics { contentDescription = "Hapus pencarian" },
                    contentAlignment = Alignment.Center,
                ) {
                    CloseGlyphIcon(tint = MaterialTheme.colorScheme.onSurfaceVariant, size = 12.dp)
                }
            }
        }
    }
}

@Composable
fun SaversFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface
    val fg = if (selected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
    val border = if (selected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)

    Surface(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        shape = RoundedCornerShape(50),
        color = bg,
        border = border,
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = fg,
            )
        }
    }
}

@Composable
fun SaversAvatarCircle(
    name: String,
    isPro: Boolean,
    size: Dp = 44.dp,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val initials = name
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifEmpty { "S" }

    Box(modifier = modifier.size(size)) {
        Surface(
            modifier = Modifier
                .size(size)
                .then(
                    if (onClick != null) {
                        Modifier.clickable(role = Role.Button, onClick = onClick)
                    } else {
                        Modifier
                    },
                ),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.surface),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = initials,
                    style = if (size >= 72.dp) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }

        if (isPro) {
            val badgeSize = if (size >= 72.dp) 24.dp else 16.dp
            Surface(
                modifier = Modifier
                    .size(badgeSize)
                    .align(Alignment.BottomEnd),
                shape = CircleShape,
                color = ForestEmerald,
                border = BorderStroke(2.dp, MaterialTheme.colorScheme.surface),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    CheckGlyphIcon(tint = PureWhite, size = badgeSize * 0.52f)
                }
            }
        }
    }
}

@Composable
fun SaversDialogTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else 3,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (label.isNotEmpty()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                )
            },
            isError = errorMessage != null,
            supportingText = errorMessage?.let { msg ->
                { Text(text = msg, style = MaterialTheme.typography.bodySmall) }
            },
            singleLine = singleLine,
            maxLines = maxLines,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurface,
            ),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.background,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun SaversDialogSelectField(
    label: String,
    valueText: String,
    placeholder: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    enabled: Boolean = true,
) {
    val hasValue = valueText.isNotBlank()
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (label.isNotEmpty()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Surface(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.background,
            border = BorderStroke(
                1.dp,
                if (errorMessage != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline,
            ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = if (hasValue) valueText else placeholder,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp),
                    color = if (hasValue) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                if (enabled) {
                    ChevronRightIcon(
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        size = 16.dp,
                    )
                }
            }
        }
        errorMessage?.let { msg ->
            Text(
                text = msg,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(start = 4.dp),
            )
        }
    }
}

@Composable
fun SaversErrorBanner(
    message: String,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.25f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f),
            )
            if (onRetry != null) {
                TextButton(onClick = onRetry) {
                    Text("Ulangi", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun SaversEmptyStateCard(
    title: String,
    description: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    SaversCard(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 32.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onAction,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                ) {
                    Text(actionLabel, modifier = Modifier.padding(horizontal = 8.dp))
                }
            }
        }
    }
}

enum class SaversNavTab(val label: String) {
    DASHBOARD("Beranda"),
    TARGETS("Target"),
    TRANSACTIONS("Transaksi"),
    PROFILE("Profil"),
}

/**
 * Floating pill bottom navigation bar sesuai referensi: 4 tujuan nyata,
 * tab aktif disorot dalam kapsul hijau emerald.
 */
@Composable
fun SaversFloatingBottomBar(
    selectedTab: SaversNavTab,
    onSelectTab: (SaversNavTab) -> Unit,
    modifier: Modifier = Modifier,
    offlineReadOnly: Boolean = false,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .shadow(
                    elevation = 14.dp,
                    shape = RoundedCornerShape(32.dp),
                    ambientColor = DeepForestInk.copy(alpha = 0.14f),
                    spotColor = DeepForestInk.copy(alpha = 0.14f),
                ),
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SaversNavTab.entries.forEach { tab ->
                    val isSelected = tab == selectedTab
                    val isEnabled = !offlineReadOnly || tab == SaversNavTab.DASHBOARD || tab == SaversNavTab.PROFILE
                    val bgColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
                    val iconTint = when {
                        isSelected -> MaterialTheme.colorScheme.onPrimary
                        !isEnabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                        else -> MaterialTheme.colorScheme.onSurface
                    }

                    Box(
                        modifier = Modifier
                            .size(width = 58.dp, height = 46.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(bgColor)
                            .clickable(
                                enabled = isEnabled,
                                role = Role.Tab,
                                onClick = { if (!isSelected) onSelectTab(tab) },
                            )
                            .semantics { contentDescription = tab.label },
                        contentAlignment = Alignment.Center,
                    ) {
                        when (tab) {
                            SaversNavTab.DASHBOARD -> HomeGlyphIcon(tint = iconTint, size = 21.dp)
                            SaversNavTab.TARGETS -> TargetGlyphIcon(tint = iconTint, size = 21.dp)
                            SaversNavTab.TRANSACTIONS -> SwapGlyphIcon(tint = iconTint, size = 21.dp)
                            SaversNavTab.PROFILE -> ProfileGlyphIcon(tint = iconTint, size = 21.dp)
                        }
                    }
                }
            }
        }
    }
}

// --- Ikon vektor geometris bersih (tanpa emoji, tanpa ketergantungan library ikon ekstra) ---

@Composable
fun ChevronLeftIcon(tint: Color, size: Dp = 18.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val stroke = Stroke(width = size.toPx() * 0.12f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(this@Canvas.size.width * 0.62f, this@Canvas.size.height * 0.22f)
            lineTo(this@Canvas.size.width * 0.34f, this@Canvas.size.height * 0.50f)
            lineTo(this@Canvas.size.width * 0.62f, this@Canvas.size.height * 0.78f)
        }
        drawPath(path, color = tint, style = stroke)
    }
}

@Composable
fun ChevronRightIcon(tint: Color, size: Dp = 16.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val stroke = Stroke(width = size.toPx() * 0.12f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        val path = Path().apply {
            moveTo(this@Canvas.size.width * 0.38f, this@Canvas.size.height * 0.22f)
            lineTo(this@Canvas.size.width * 0.66f, this@Canvas.size.height * 0.50f)
            lineTo(this@Canvas.size.width * 0.38f, this@Canvas.size.height * 0.78f)
        }
        drawPath(path, color = tint, style = stroke)
    }
}

@Composable
fun PlusGlyphIcon(tint: Color, size: Dp = 18.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val sw = size.toPx() * 0.12f
        val midX = this.size.width / 2f
        val midY = this.size.height / 2f
        val pad = this.size.width * 0.22f
        drawLine(tint, Offset(midX, pad), Offset(midX, this.size.height - pad), sw, StrokeCap.Round)
        drawLine(tint, Offset(pad, midY), Offset(this.size.width - pad, midY), sw, StrokeCap.Round)
    }
}

@Composable
fun SearchGlyphIcon(tint: Color, size: Dp = 18.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val sw = size.toPx() * 0.11f
        val r = this.size.width * 0.31f
        val center = Offset(this.size.width * 0.44f, this.size.height * 0.44f)
        drawCircle(tint, radius = r, center = center, style = Stroke(sw))
        drawLine(
            color = tint,
            start = Offset(center.x + r * 0.72f, center.y + r * 0.72f),
            end = Offset(this.size.width * 0.86f, this.size.height * 0.86f),
            strokeWidth = sw,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun CloseGlyphIcon(tint: Color, size: Dp = 14.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val sw = size.toPx() * 0.15f
        val pad = this.size.width * 0.22f
        drawLine(tint, Offset(pad, pad), Offset(this.size.width - pad, this.size.height - pad), sw, StrokeCap.Round)
        drawLine(tint, Offset(this.size.width - pad, pad), Offset(pad, this.size.height - pad), sw, StrokeCap.Round)
    }
}

@Composable
fun CheckGlyphIcon(tint: Color, size: Dp = 14.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val sw = size.toPx() * 0.18f
        val path = Path().apply {
            moveTo(this@Canvas.size.width * 0.18f, this@Canvas.size.height * 0.52f)
            lineTo(this@Canvas.size.width * 0.42f, this@Canvas.size.height * 0.76f)
            lineTo(this@Canvas.size.width * 0.84f, this@Canvas.size.height * 0.26f)
        }
        drawPath(path, color = tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun HomeGlyphIcon(tint: Color, size: Dp = 20.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val sw = size.toPx() * 0.095f
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.16f, h * 0.46f)
            lineTo(w * 0.50f, h * 0.16f)
            lineTo(w * 0.84f, h * 0.46f)
            lineTo(w * 0.84f, h * 0.84f)
            lineTo(w * 0.60f, h * 0.84f)
            lineTo(w * 0.60f, h * 0.60f)
            lineTo(w * 0.40f, h * 0.60f)
            lineTo(w * 0.40f, h * 0.84f)
            lineTo(w * 0.16f, h * 0.84f)
            close()
        }
        drawPath(path, color = tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun TargetGlyphIcon(tint: Color, size: Dp = 20.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val sw = size.toPx() * 0.095f
        val c = Offset(this.size.width / 2f, this.size.height / 2f)
        drawCircle(tint, radius = this.size.width * 0.38f, center = c, style = Stroke(sw))
        drawCircle(tint, radius = this.size.width * 0.20f, center = c, style = Stroke(sw))
        drawCircle(tint, radius = this.size.width * 0.06f, center = c)
    }
}

@Composable
fun SwapGlyphIcon(tint: Color, size: Dp = 20.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val sw = size.toPx() * 0.095f
        val w = this.size.width
        val h = this.size.height
        // Bar chart / transaksi
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.16f, h * 0.52f),
            size = Size(w * 0.16f, h * 0.32f),
            cornerRadius = CornerRadius(3f, 3f),
            style = Stroke(sw),
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.42f, h * 0.24f),
            size = Size(w * 0.16f, h * 0.60f),
            cornerRadius = CornerRadius(3f, 3f),
            style = Stroke(sw),
        )
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.68f, h * 0.40f),
            size = Size(w * 0.16f, h * 0.44f),
            cornerRadius = CornerRadius(3f, 3f),
            style = Stroke(sw),
        )
    }
}

@Composable
fun ProfileGlyphIcon(tint: Color, size: Dp = 20.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val sw = size.toPx() * 0.095f
        val w = this.size.width
        val h = this.size.height
        drawCircle(tint, radius = w * 0.17f, center = Offset(w * 0.50f, h * 0.32f), style = Stroke(sw))
        val body = Path().apply {
            moveTo(w * 0.20f, h * 0.84f)
            cubicTo(w * 0.20f, h * 0.58f, w * 0.80f, h * 0.58f, w * 0.80f, h * 0.84f)
        }
        drawPath(body, color = tint, style = Stroke(sw, cap = StrokeCap.Round))
    }
}

@Composable
fun ArrowUpRightGlyphIcon(tint: Color, size: Dp = 15.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val sw = size.toPx() * 0.13f
        val w = this.size.width
        val h = this.size.height
        drawLine(tint, Offset(w * 0.24f, h * 0.76f), Offset(w * 0.76f, h * 0.24f), sw, StrokeCap.Round)
        val head = Path().apply {
            moveTo(w * 0.36f, h * 0.24f)
            lineTo(w * 0.76f, h * 0.24f)
            lineTo(w * 0.76f, h * 0.64f)
        }
        drawPath(head, color = tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun ArrowDownLeftGlyphIcon(tint: Color, size: Dp = 15.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val sw = size.toPx() * 0.13f
        val w = this.size.width
        val h = this.size.height
        drawLine(tint, Offset(w * 0.76f, h * 0.24f), Offset(w * 0.24f, h * 0.76f), sw, StrokeCap.Round)
        val head = Path().apply {
            moveTo(w * 0.64f, h * 0.76f)
            lineTo(w * 0.24f, h * 0.76f)
            lineTo(w * 0.24f, h * 0.36f)
        }
        drawPath(head, color = tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun DocumentGlyphIcon(tint: Color, size: Dp = 18.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val sw = size.toPx() * 0.10f
        val w = this.size.width
        val h = this.size.height
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.20f, h * 0.14f),
            size = Size(w * 0.60f, h * 0.72f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
            style = Stroke(sw),
        )
        drawLine(tint, Offset(w * 0.34f, h * 0.38f), Offset(w * 0.66f, h * 0.38f), sw, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.34f, h * 0.56f), Offset(w * 0.60f, h * 0.56f), sw, StrokeCap.Round)
    }
}

@Composable
fun RefreshGlyphIcon(tint: Color, size: Dp = 18.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val sw = size.toPx() * 0.11f
        val w = this.size.width
        val h = this.size.height
        val inset = w * 0.18f
        drawArc(
            color = tint,
            startAngle = -50f,
            sweepAngle = 290f,
            useCenter = false,
            topLeft = Offset(inset, inset),
            size = Size(w - inset * 2f, h - inset * 2f),
            style = Stroke(sw, cap = StrokeCap.Round),
        )
        // Ujung panah melingkar agar ikon refresh langsung dikenali
        val arrow = Path().apply {
            moveTo(w * 0.66f, h * 0.14f)
            lineTo(w * 0.80f, h * 0.28f)
            lineTo(w * 0.62f, h * 0.34f)
        }
        drawPath(arrow, color = tint, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun CategoryGlyphIcon(tint: Color, size: Dp = 18.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val sw = size.toPx() * 0.10f
        val w = this.size.width
        val h = this.size.height
        val boxSize = w * 0.30f
        val r = CornerRadius(w * 0.08f, w * 0.08f)
        drawRoundRect(tint, Offset(w * 0.14f, h * 0.14f), Size(boxSize, boxSize), r, style = Stroke(sw))
        drawRoundRect(tint, Offset(w * 0.56f, h * 0.14f), Size(boxSize, boxSize), r, style = Stroke(sw))
        drawRoundRect(tint, Offset(w * 0.14f, h * 0.56f), Size(boxSize, boxSize), r, style = Stroke(sw))
        drawRoundRect(tint, Offset(w * 0.56f, h * 0.56f), Size(boxSize, boxSize), r, style = Stroke(sw))
    }
}

@Composable
fun CalendarGlyphIcon(tint: Color, size: Dp = 18.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val sw = size.toPx() * 0.10f
        val w = this.size.width
        val h = this.size.height
        drawRoundRect(
            color = tint,
            topLeft = Offset(w * 0.16f, h * 0.22f),
            size = Size(w * 0.68f, h * 0.62f),
            cornerRadius = CornerRadius(w * 0.12f, w * 0.12f),
            style = Stroke(sw),
        )
        drawLine(tint, Offset(w * 0.16f, h * 0.44f), Offset(w * 0.84f, h * 0.44f), sw, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.34f, h * 0.12f), Offset(w * 0.34f, h * 0.28f), sw, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.66f, h * 0.12f), Offset(w * 0.66f, h * 0.28f), sw, StrokeCap.Round)
    }
}

@Composable
fun BudgetGlyphIcon(tint: Color, size: Dp = 18.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val sw = size.toPx() * 0.10f
        val w = this.size.width
        val h = this.size.height
        val c = Offset(w * 0.50f, h * 0.50f)
        val r = w * 0.36f
        drawCircle(tint, radius = r, center = c, style = Stroke(sw))
        drawLine(tint, c, Offset(c.x, c.y - r), sw, StrokeCap.Round)
        drawLine(tint, c, Offset(c.x + r * 0.82f, c.y + r * 0.42f), sw, StrokeCap.Round)
    }
}
