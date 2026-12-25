package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.DictionaryCatalog
import com.example.data.catalog.ReportCatalog
import com.example.data.catalog.ReportType
import com.example.data.catalog.TemplateCatalog
import com.example.data.catalog.YurisprudensiCatalog
import com.example.ui.components.AuthorSignatureBadge

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    darkMode: Boolean,
    firmName: String,
    reportCount: Int,
    promptCount: Int,
    reminderCount: Int,
    onToggleDarkMode: (Boolean) -> Unit,
    onUpdateFirmName: (String) -> Unit,
    onOpenPromptManager: (ReportType) -> Unit,
    onExportBackup: () -> Unit,
    onPreloadAssets: () -> Unit,
    openPromptSheetInitially: Boolean = false,
    onPromptSheetConsumed: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showFirmDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showPromptSheet by remember { mutableStateOf(false) }

    LaunchedEffect(openPromptSheetInitially) {
        if (openPromptSheetInitially) {
            showPromptSheet = true
            onPromptSheetConsumed()
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Brand Identity Card with prominent by.wahyu
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Legal Assistant",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Versi 7.0.0 • Aplikasi Praktisi Hukum",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                        )
                    }
                    AuthorSignatureBadge(
                        containerColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f),
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }

        // App Stats
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Statistik Aplikasi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    StatRow("Template Dokumen", "${TemplateCatalog.entries.size} template")
                    StatRow("Kamus Hukum", "${DictionaryCatalog.entries.size} istilah")
                    StatRow("Yurisprudensi", "${YurisprudensiCatalog.entries.size} putusan")
                    StatRow("Laporan Tersimpan", "$reportCount laporan")
                    StatRow("Prompt AI Kustom", "$promptCount prompt")
                    StatRow("Pengingat Sidang", "$reminderCount jadwal")
                }
            }
        }

        // Theme & Firm Preferences
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (darkMode) Icons.Default.DarkMode else Icons.Default.LightMode,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Mode Gelap", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Tampilan nyaman untuk riset malam hari",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = darkMode,
                            onCheckedChange = onToggleDarkMode,
                            modifier = Modifier.testTag("dark_mode_switch")
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingsRowItem(
                        icon = Icons.Default.Business,
                        title = "Nama Firma & Watermark PDF",
                        subtitle = "$firmName • Watermark: by.wahyu",
                        onClick = { showFirmDialog = true }
                    )
                }
            }
        }

        // Tools & Backup
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    SettingsRowItem(
                        icon = Icons.Default.AutoAwesome,
                        title = "Prompt AI Kustom",
                        subtitle = "Kelola instruksi AI khusus per jenis laporan",
                        onClick = { showPromptSheet = true },
                        testTag = "settings_prompts_row"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingsRowItem(
                        icon = Icons.Default.Backup,
                        title = "Backup Data",
                        subtitle = "Ekspor laporan, versi, prompt & jadwal sebagai JSON",
                        onClick = onExportBackup,
                        testTag = "settings_backup_row"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingsRowItem(
                        icon = Icons.Default.Refresh,
                        title = "Preload Aset",
                        subtitle = "Periksa & indeks ulang seluruh katalog offline",
                        onClick = onPreloadAssets
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SettingsRowItem(
                        icon = Icons.Default.Verified,
                        title = "Tentang Aplikasi",
                        subtitle = "Legal Assistant v7.0.0 • by.wahyu",
                        onClick = { showAboutDialog = true }
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Dikembangkan & disempurnakan oleh by.wahyu • Mendukung Firebase AI Logic (Gemini) untuk pembuatan laporan hukum.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    }

    if (showFirmDialog) {
        var input by remember { mutableStateOf(firmName) }
        AlertDialog(
            onDismissRequest = { showFirmDialog = false },
            title = { Text("Nama Firma / Kantor Hukum") },
            text = {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    label = { Text("Nama Firma") },
                    placeholder = { Text("Misal: Firma Hukum Wahyu & Rekan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateFirmName(input)
                    showFirmDialog = false
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showFirmDialog = false }) { Text("Batal") }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("Legal Assistant v7.0.0") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "by.wahyu",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Aplikasi praktisi hukum offline-first lengkap untuk Advokat, Notaris/PPAT, Legal Corporate, dan Akademisi.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Fitur utama: laporan hukum AI, batch report, riwayat versi laporan, prompt AI kustom per firma, pengingat sidang dengan notifikasi, ekspor PDF ber-watermark by.wahyu, kamus hukum, yurisprudensi, template dokumen favorit, dan backup JSON.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(onClick = { showAboutDialog = false }) { Text("Tutup") }
            }
        )
    }

    if (showPromptSheet) {
        ModalBottomSheet(onDismissRequest = { showPromptSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "Pilih Jenis Laporan untuk Kelola Prompt",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(ReportCatalog.all, key = { it.id }) { reportType ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showPromptSheet = false
                                    onOpenPromptManager(reportType)
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(reportType.nama, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        reportType.deskripsi,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                                Icon(Icons.Default.ChevronRight, contentDescription = null)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SettingsRowItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
