package com.savers.app.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.savers.app.BuildConfig
import com.savers.app.ui.components.RefreshGlyphIcon
import com.savers.app.ui.components.SaversAvatarCircle
import com.savers.app.ui.components.SaversCard
import com.savers.app.ui.components.SaversCircleIconButton
import com.savers.app.ui.components.SaversErrorBanner
import com.savers.app.ui.components.SaversFloatingBottomBar
import com.savers.app.ui.components.SaversNavTab
import com.savers.app.ui.components.SaversTopBar
import com.savers.app.ui.components.botanicalSoftBannerBrush
import com.savers.app.ui.theme.DeepForestInk
import com.savers.app.ui.theme.PureWhite
import com.savers.app.viewmodel.ProfileUiState

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onNameChange: (String) -> Unit,
    onSaveProfile: () -> Unit,
    onSwitchPlan: (String) -> Unit,
    onRequestLogout: () -> Unit,
    onDismissLogout: () -> Unit,
    onConfirmLogout: () -> Unit,
    onNavigateTab: (SaversNavTab) -> Unit = { tab -> if (tab == SaversNavTab.DASHBOARD) onBack() },
    modifier: Modifier = Modifier,
) {
    var isEditExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 10.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            SaversTopBar(
                title = "Profil",
                onBack = onBack,
                trailing = {
                    SaversCircleIconButton(
                        contentDescription = "Muat ulang profil",
                        onClick = onRefresh,
                        enabled = !state.isLoading,
                    ) { tint ->
                        RefreshGlyphIcon(tint = tint, size = 18.dp)
                    }
                },
            )

            if (state.isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50)),
                )
            }

            state.errorMessage?.let { message ->
                SaversErrorBanner(message = message, onRetry = onRefresh)
            }

            state.successMessage?.let { message ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    )
                }
            }

            // Header profil terpusat sesuai referensi
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SaversAvatarCircle(
                    name = state.user.name,
                    isPro = state.role == "PRO",
                    size = 86.dp,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = state.user.name,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "${state.email} · Paket ${state.role}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Surface(
                    onClick = { isEditExpanded = !isEditExpanded },
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Text(
                        text = if (isEditExpanded) "Tutup editor" else "Edit profil",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
                    )
                }
            }

            // Banner gradien hijau lembut untuk status paket (selaras referensi)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(botanicalSoftBannerBrush())
                    .padding(20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = if (state.role == "PRO") "Paket PRO Aktif" else "Paket STANDARD Aktif",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = DeepForestInk,
                        )
                        Text(
                            text = if (state.role == "PRO") {
                                "Akses penuh target tanpa batas, anggaran bulanan, rencana berkala, dan ekspor PDF."
                            } else {
                                "Maksimal 3 target tabungan aktif dan ekspor laporan CSV."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = DeepForestInk.copy(alpha = 0.82f),
                        )
                    }

                    val isLocalDevApi = BuildConfig.API_BASE_URL.contains("10.0.2.2") ||
                        BuildConfig.API_BASE_URL.contains("localhost") ||
                        BuildConfig.API_BASE_URL.contains("127.0.0.1")
                    if (BuildConfig.DEBUG && isLocalDevApi) {
                        val nextRole = if (state.role == "PRO") "STANDARD" else "PRO"
                        Surface(
                            onClick = { onSwitchPlan(nextRole) },
                            enabled = !state.isSwitchingPlan,
                            shape = RoundedCornerShape(50),
                            color = PureWhite,
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (state.isSwitchingPlan) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = DeepForestInk,
                                    )
                                } else {
                                    Text(
                                        text = "Ke $nextRole",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = DeepForestInk,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Kartu Informasi Pribadi (langsung terbuka bila user klik Edit profil atau ada error nama)
            if (isEditExpanded || state.nameError != null) {
                SaversCard {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(
                            text = "Informasi pribadi",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        OutlinedTextField(
                            value = state.nameInput,
                            onValueChange = onNameChange,
                            label = { Text("Nama lengkap") },
                            isError = state.nameError != null,
                            supportingText = state.nameError?.let { { Text(it) } },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedContainerColor = MaterialTheme.colorScheme.background,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        OutlinedTextField(
                            value = state.email,
                            onValueChange = {},
                            label = { Text("Alamat email") },
                            enabled = false,
                            supportingText = { Text("Alamat email bersifat tetap dan tidak dapat diubah.") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Button(
                            onClick = onSaveProfile,
                            enabled = !state.isSaving && !state.isLoading,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                        ) {
                            if (state.isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            } else {
                                Text("Simpan perubahan", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            // Kartu Keamanan & Sesi Akun
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Keamanan & sesi",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                SaversCard(contentPadding = PaddingValues(18.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Keluar akan menghapus token sesi terenkripsi pada perangkat ini dan mencabut sesi Anda di server.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(
                            onClick = onRequestLogout,
                            enabled = !state.isLoggingOut,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.error,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                        ) {
                            Text("Keluar dari akun", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        SaversFloatingBottomBar(
            selectedTab = SaversNavTab.PROFILE,
            onSelectTab = onNavigateTab,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }

    if (state.isLogoutDialogVisible) {
        AlertDialog(
            onDismissRequest = onDismissLogout,
            title = { Text("Keluar dari Savers?") },
            text = { Text("Sesi lokal Anda pada perangkat ini akan dihapus dan Anda perlu masuk kembali untuk mengakses data.") },
            confirmButton = {
                Button(
                    onClick = onConfirmLogout,
                    enabled = !state.isLoggingOut,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError,
                    ),
                ) {
                    if (state.isLoggingOut) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onError,
                        )
                    } else {
                        Text("Keluar")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissLogout, enabled = !state.isLoggingOut) {
                    Text("Batal")
                }
            },
        )
    }
}
