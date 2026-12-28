package com.savers.app.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.savers.app.ui.theme.BotanicalGradientMid
import com.savers.app.ui.theme.BotanicalGradientStart
import com.savers.app.ui.theme.DeepForestInk
import com.savers.app.ui.theme.ForestEmerald
import com.savers.app.ui.theme.PureWhite

/**
 * Tata letak autentikasi Savers bergaya editorial fintech:
 * hero visual botanikal-emerald di bagian atas, diikuti kartu form putih melayang
 * yang tumpang tindih halus dengan tepi bawah hero, dan navigasi bawah yang tenang.
 */
@Composable
fun AuthScreenContainer(
    title: String,
    subtitle: String,
    footerPrompt: String,
    footerActionLabel: String,
    onFooterActionClick: () -> Unit,
    isActionEnabled: Boolean,
    modifier: Modifier = Modifier,
    heroHeight: Dp = 236.dp,
    formContent: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState()),
        ) {
            AuthEditorialHeroBanner(
                height = heroHeight,
            )

            // Kartu form putih melayang menumpuk halus di atas tepi bawah hero
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-28).dp)
                    .padding(horizontal = 20.dp)
                    .shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(28.dp),
                        ambientColor = DeepForestInk.copy(alpha = 0.12f),
                        spotColor = DeepForestInk.copy(alpha = 0.12f),
                    ),
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    formContent()
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = (-12).dp)
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = footerPrompt,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(
                    onClick = onFooterActionClick,
                    enabled = isActionEnabled,
                ) {
                    Text(
                        text = footerActionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

/**
 * Panel visual atas bergaya arsitektural botanikal emerald (tanpa ikon AI generik atau foto stok palsu).
 * Memberi kontras kedalaman hijau tua-emerald di bagian atas agar kartu putih di bawahnya terasa mewah.
 */
@Composable
private fun AuthEditorialHeroBanner(
    height: Dp,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Latar dasar emerald dalam menuju hijau botanikal hangat
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        DeepForestInk,
                        Color(0xFF153D24),
                        ForestEmerald,
                        BotanicalGradientMid,
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w * 0.95f, h * 1.15f),
                ),
            )

            // Sapuan cahaya matahari pagi lembut di kanan atas
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        BotanicalGradientStart.copy(alpha = 0.42f),
                        BotanicalGradientStart.copy(alpha = 0.08f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.85f, h * 0.22f),
                    radius = w * 0.58f,
                ),
                radius = w * 0.58f,
                center = Offset(w * 0.85f, h * 0.22f),
            )

            // Lengkungan arsitektural travertine/kaca halus
            drawCircle(
                color = PureWhite.copy(alpha = 0.08f),
                radius = w * 0.44f,
                center = Offset(w * 0.86f, h * 0.72f),
            )
            drawCircle(
                color = PureWhite.copy(alpha = 0.14f),
                radius = w * 0.44f,
                center = Offset(w * 0.86f, h * 0.72f),
                style = Stroke(width = 1.5.dp.toPx()),
            )
            drawCircle(
                color = PureWhite.copy(alpha = 0.06f),
                radius = w * 0.28f,
                center = Offset(w * 0.14f, h * 0.16f),
            )

            // Siluet daun botanikal minimalis di sisi kanan
            val leafPath = Path().apply {
                moveTo(w * 0.68f, h * 0.98f)
                cubicTo(w * 0.70f, h * 0.52f, w * 0.86f, h * 0.28f, w * 1.02f, h * 0.20f)
                cubicTo(w * 0.98f, h * 0.58f, w * 0.88f, h * 0.82f, w * 0.68f, h * 0.98f)
                close()
            }
            drawPath(
                path = leafPath,
                brush = Brush.linearGradient(
                    colors = listOf(
                        PureWhite.copy(alpha = 0.16f),
                        PureWhite.copy(alpha = 0.04f),
                    ),
                    start = Offset(w * 0.70f, h * 0.30f),
                    end = Offset(w, h),
                ),
            )

            // Garis urat daun tipis
            val stemPath = Path().apply {
                moveTo(w * 0.69f, h * 0.96f)
                cubicTo(w * 0.78f, h * 0.66f, w * 0.88f, h * 0.44f, w * 0.99f, h * 0.24f)
            }
            drawPath(
                path = stemPath,
                color = PureWhite.copy(alpha = 0.22f),
                style = Stroke(width = 1.2.dp.toPx()),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 44.dp),
            verticalArrangement = Arrangement.Bottom,
        ) {
            Text(
                text = "Savers",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.8).sp,
                ),
                color = PureWhite,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Tabungan terencana, finansial lebih tenang.",
                style = MaterialTheme.typography.bodyMedium,
                color = PureWhite.copy(alpha = 0.86f),
            )
        }
    }
}

@Composable
fun AuthErrorBanner(
    message: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
        )
    }
}

@Composable
fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    errorMessage: String?,
    enabled: Boolean,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(text = label) },
        isError = errorMessage != null,
        supportingText = errorMessage?.let { message ->
            { Text(text = message) }
        },
        singleLine = true,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.background,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        ),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
fun AuthPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isPasswordVisible: Boolean,
    onTogglePasswordVisibility: () -> Unit,
    errorMessage: String?,
    enabled: Boolean,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
    modifier: Modifier = Modifier,
    helperText: String? = null,
) {
    val supportingMessage = errorMessage ?: helperText
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(text = label) },
        isError = errorMessage != null,
        supportingText = supportingMessage?.let { message ->
            { Text(text = message) }
        },
        singleLine = true,
        enabled = enabled,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.background,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
        ),
        visualTransformation = if (isPasswordVisible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        trailingIcon = {
            TextButton(
                onClick = onTogglePasswordVisibility,
                enabled = enabled,
            ) {
                Text(
                    text = if (isPasswordVisible) "Sembunyikan" else "Tampilkan",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        },
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
fun AuthPrimaryButton(
    text: String,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = !isLoading,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        } else {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}
