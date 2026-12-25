package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.ReportCatalog
import com.example.ui.BatchItemUi
import com.example.ui.BatchStatus
import com.example.ui.components.AuthorFooterCredit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatchReportScreen(
    initialPraktisi: String,
    onBack: () -> Unit,
    onStartBatch: (reportTypeIds: List<String>, praktisi: String, klien: String, pokok: String) -> Unit
) {
    BackHandler(onBack = onBack)

    var praktisi by remember { mutableStateOf(initialPraktisi) }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var klien by remember { mutableStateOf("") }
    var pokok by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val selectedIds = remember { mutableStateListOf<String>() }

    val available = remember(praktisi) { ReportCatalog.byPraktisi(praktisi) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Laporan Massal") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Buat beberapa dokumen hukum sekaligus untuk satu klien",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Total laporan dipilih: ${selectedIds.size}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            item {
                ExposedDropdownMenuBox(
                    expanded = dropdownExpanded,
                    onExpandedChange = { dropdownExpanded = it }
                ) {
                    OutlinedTextField(
                        value = ReportCatalog.praktisiName(praktisi),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Praktisi") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        ReportCatalog.praktisiList.forEach { p ->
                            DropdownMenuItem(
                                text = { Text(p.nama) },
                                onClick = {
                                    praktisi = p.id
                                    selectedIds.clear()
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = klien,
                    onValueChange = {
                        klien = it
                        errorMsg = null
                    },
                    label = { Text("Nama Klien *") },
                    placeholder = { Text("Misal: PT Nusantara Sejahtera") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("batch_client_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = pokok,
                    onValueChange = {
                        pokok = it
                        errorMsg = null
                    },
                    label = { Text("Pokok Sengketa / Masalah *") },
                    placeholder = { Text("Deskripsikan singkat fakta perkara klien") },
                    minLines = 3,
                    maxLines = 6,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("batch_pokok_input")
                )
            }

            item {
                Text(
                    text = "Pilih Jenis Laporan",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            items(available, key = { it.id }) { reportType ->
                val checked = selectedIds.contains(reportType.id)
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (checked) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surface
                        }
                    ),
                    border = BorderStroke(
                        0.8.dp,
                        if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (checked) selectedIds.remove(reportType.id)
                            else selectedIds.add(reportType.id)
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { isChecked ->
                                if (isChecked) {
                                    if (!selectedIds.contains(reportType.id)) selectedIds.add(reportType.id)
                                } else {
                                    selectedIds.remove(reportType.id)
                                }
                            }
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(reportType.nama, style = MaterialTheme.typography.titleSmall)
                            Text(
                                reportType.deskripsi,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (errorMsg != null) {
                item {
                    Text(
                        text = errorMsg.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = {
                        when {
                            selectedIds.isEmpty() -> errorMsg = "Pilih minimal satu jenis laporan."
                            klien.isBlank() || pokok.isBlank() -> errorMsg = "Nama klien dan pokok masalah wajib diisi."
                            else -> onStartBatch(selectedIds.toList(), praktisi, klien.trim(), pokok.trim())
                        }
                    },
                    enabled = selectedIds.isNotEmpty(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("run_batch_button")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Buat ${selectedIds.size} Laporan")
                }
                AuthorFooterCredit()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatchProgressScreen(
    items: List<BatchItemUi>,
    finished: Boolean,
    onBack: () -> Unit,
    onOpenSavedReport: (Long) -> Unit
) {
    BackHandler(onBack = onBack)

    val doneCount = items.count { it.status == BatchStatus.DONE }
    val failedCount = items.count { it.status == BatchStatus.FAILED }
    val processedCount = doneCount + failedCount
    val progress = if (items.isEmpty()) 0f else processedCount.toFloat() / items.size.toFloat()
    val runningItem = items.firstOrNull { it.status == BatchStatus.RUNNING }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Progres Laporan Massal ($doneCount/${items.size})") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                if (!finished) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = runningItem?.let { "Sedang memproses: ${it.nama}" } ?: "Menyiapkan batch...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    val allFailed = doneCount == 0 && failedCount > 0
                    val bannerBg = if (allFailed) MaterialTheme.colorScheme.errorContainer
                        else MaterialTheme.colorScheme.tertiaryContainer
                    val bannerTint = if (allFailed) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.tertiary
                    val bannerTextColor = if (allFailed) MaterialTheme.colorScheme.onErrorContainer
                        else MaterialTheme.colorScheme.onTertiaryContainer
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = bannerBg,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (allFailed) Icons.Default.Error else Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = bannerTint
                            )
                            Text(
                                text = "Selesai: $doneCount berhasil, $failedCount gagal.",
                                style = MaterialTheme.typography.titleSmall,
                                color = bannerTextColor
                            )
                        }
                    }
                }
            }

            items(items, key = { it.reportTypeId }) { item ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        when (item.status) {
                            BatchStatus.DONE -> Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = "Selesai",
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                            BatchStatus.FAILED -> Icon(
                                Icons.Default.Error,
                                contentDescription = "Gagal",
                                tint = MaterialTheme.colorScheme.error
                            )
                            BatchStatus.RUNNING -> CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp
                            )
                            BatchStatus.PENDING -> Icon(
                                Icons.Default.HourglassEmpty,
                                contentDescription = "Menunggu",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.nama, style = MaterialTheme.typography.titleSmall)
                            if (item.status == BatchStatus.FAILED && !item.error.isNullOrBlank()) {
                                Text(
                                    text = item.error,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            } else if (item.status == BatchStatus.DONE) {
                                Text(
                                    text = "Tersimpan di daftar laporan",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (item.status == BatchStatus.DONE && item.savedReportId != null) {
                            IconButton(onClick = { onOpenSavedReport(item.savedReportId) }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Buka laporan")
                            }
                        }
                    }
                }
            }

            item { AuthorFooterCredit() }
        }
    }
}
