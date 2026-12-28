package com.savers.app.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.savers.app.ui.theme.BotanicalGradientMid
import com.savers.app.ui.theme.BotanicalGradientStart
import com.savers.app.ui.theme.DeepForestInk
import com.savers.app.ui.theme.ForestEmerald
import com.savers.app.ui.theme.PureWhite

/**
 * Tata letak autentikasi Savers:
 * - Hero visual botanikal-emerald full-bleed di bagian atas.
 * - Sheet/card putih bersih penuh hingga tepi kiri, kanan, dan bawah layar
 *   tanpa bingkai latar tambahan di sekelilingnya.
 * - Hierarki tipografi tegas antara merek, judul utama, subjudul, label field, dan CTA.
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
    heroHeight: Dp = 248.dp,
    formContent: @Composable ColumnScope.() -> Unit,
) {
    val sheetOverlap = 32.dp

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
    ) {
        val minSheetHeight = (maxHeight - heroHeight).coerceAtLeast(0.dp)

        // Hero visual di lapisan belakang bagian atas (full-bleed sampai status bar)
        AuthEditorialHeroBanner(
            height = heroHeight + sheetOverlap,
            bottomContentPadding = sheetOverlap + 22.dp,
        )

        // Sheet putih penuh dari bawah hero hingga mentok ke bawah layar (dan bisa di-scroll saat konten panjang)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState()),
        ) {
            Spacer(modifier = Modifier.height(heroHeight))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minSheetHeight),
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp)
                        .padding(top = 32.dp, bottom = 24.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 27.sp,
                            lineHeight = 33.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.6).sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                        content = formContent,
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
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
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthEditorialHeroBanner(
    height: Dp,
    bottomContentPadding: Dp,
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

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        BotanicalGradientStart.copy(alpha = 0.42f),
                        BotanicalGradientStart.copy(alpha = 0.08f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.85f, h * 0.20f),
                    radius = w * 0.58f,
                ),
                radius = w * 0.58f,
                center = Offset(w * 0.85f, h * 0.20f),
            )

            drawCircle(
                color = PureWhite.copy(alpha = 0.08f),
                radius = w * 0.44f,
                center = Offset(w * 0.86f, h * 0.68f),
            )
            drawCircle(
                color = PureWhite.copy(alpha = 0.14f),
                radius = w * 0.44f,
                center = Offset(w * 0.86f, h * 0.68f),
                style = Stroke(width = 1.5.dp.toPx()),
            )
            drawCircle(
                color = PureWhite.copy(alpha = 0.06f),
                radius = w * 0.28f,
                center = Offset(w * 0.14f, h * 0.16f),
            )

            val leafPath = Path().apply {
                moveTo(w * 0.68f, h * 0.96f)
                cubicTo(w * 0.70f, h * 0.50f, w * 0.86f, h * 0.26f, w * 1.02f, h * 0.18f)
                cubicTo(w * 0.98f, h * 0.56f, w * 0.88f, h * 0.80f, w * 0.68f, h * 0.96f)
                close()
            }
            drawPath(
                path = leafPath,
                brush = Brush.linearGradient(
                    colors = listOf(
                        PureWhite.copy(alpha = 0.16f),
                        PureWhite.copy(alpha = 0.04f),
                    ),
                    start = Offset(w * 0.70f, h * 0.28f),
                    end = Offset(w, h),
                ),
            )

            val stemPath = Path().apply {
                moveTo(w * 0.69f, h * 0.94f)
                cubicTo(w * 0.78f, h * 0.64f, w * 0.88f, h * 0.42f, w * 0.99f, h * 0.22f)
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
                .padding(horizontal = 28.dp)
                .padding(bottom = bottomContentPadding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Savers",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = 38.sp,
                    lineHeight = 42.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-1.1).sp,
                    shadow = Shadow(
                        color = DeepForestInk.copy(alpha = 0.42f),
                        offset = Offset(0f, 4f),
                        blurRadius = 14f,
                    ),
                ),
                color = PureWhite,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Tabungan terencana, finansial lebih tenang.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Medium,
                    shadow = Shadow(
                        color = DeepForestInk.copy(alpha = 0.36f),
                        offset = Offset(0f, 2f),
                        blurRadius = 10f,
                    ),
                ),
                color = PureWhite.copy(alpha = 0.92f),
                textAlign = TextAlign.Center,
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
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.3f)),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 13.sp,
                lineHeight = 19.sp,
            ),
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
    placeholder: String = "",
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = MaterialTheme.colorScheme.onSurface,
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = if (placeholder.isNotEmpty()) {
                {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    )
                }
            } else {
                null
            },
            isError = errorMessage != null,
            supportingText = errorMessage?.let { message ->
                {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            },
            singleLine = true,
            enabled = enabled,
            textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.background,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            ),
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            modifier = Modifier.fillMaxWidth(),
        )
    }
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
    placeholder: String = "Masukkan kata sandi",
) {
    val supportingMessage = errorMessage ?: helperText
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            ),
            color = MaterialTheme.colorScheme.onSurface,
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                )
            },
            isError = errorMessage != null,
            supportingText = supportingMessage?.let { message ->
                {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            },
            singleLine = true,
            enabled = enabled,
            textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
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
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            },
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            modifier = Modifier.fillMaxWidth(),
        )
    }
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
            .padding(top = 8.dp)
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
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
            )
        }
    }
}
