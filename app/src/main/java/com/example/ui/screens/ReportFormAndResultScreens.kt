package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.catalog.ReportCatalog
import com.example.data.catalog.ReportType
import com.example.data.local.LegalReportEntity
import com.example.data.local.ReportPromptEntity
import com.example.data.local.ReportVersionEntity
import com.example.ui.AiGenState
import com.example.ui.components.AuthorFooterCredit
import com.example.ui.components.EmptyStateIllustrated
import com.example.ui.components.StatusPill
import com.example.ui.theme.GoldBurnished

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateReportScreen(
    reportType: ReportType,
    praktisi: String,
    availablePrompts: List<ReportPromptEntity>,
    aiGenState: AiGenState,
    onBack: () -> Unit,
    onManagePrompts: () -> Unit,
    onGenerate: (values: Map<String, String>, selectedPromptId: Long?) -> Unit
) {
    BackHandler(onBack = onBack)

    val fieldValues = remember(reportType.id) { mutableStateMapOf<String, String>() }
    var selectedPromptId by remember(availablePrompts) {
        mutableStateOf(availablePrompts.firstOrNull { it.isDefault }?.id)
    }
    var validationError by remember { mutableStateOf<String?>(null) }
    val isLoading = aiGenState is AiGenState.Loading

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(reportType.nama, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                actions = {
                    IconButton(onClick = onManagePrompts) {
                        Icon(Icons.Default.Tune, contentDescription = "Kelola prompt kustom")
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Praktisi: ${ReportCatalog.praktisiName(praktisi)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = reportType.deskripsi,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            items(reportType.fields, key = { it.key }) { field ->
                OutlinedTextField(
                    value = fieldValues[field.key].orEmpty(),
                    onValueChange = {
                        fieldValues[field.key] = it
                        validationError = null
                    },
                    label = { Text(if (field.required) "${field.label} *" else field.label) },
                    placeholder = { Text(field.hint) },
                    minLines = if (field.multiline) 3 else 1,
                    maxLines = if (field.multiline) 8 else 1,
                    shape = RoundedCornerShape(14.dp),
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("field_${field.key}")
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Prompt Tambahan Firma",
                        style = MaterialTheme.typography.titleSmall
                    )
                    TextButton(onClick = onManagePrompts) {
                        Text("Kelola")
                    }
                }
                if (availablePrompts.isEmpty()) {
                    Text(
                        text = "Belum ada prompt kustom untuk laporan ini. Sistem akan menggunakan instruksi hukum standar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilterChip(
                            selected = selectedPromptId == null,
                            onClick = { selectedPromptId = null },
                            label = { Text("Standar") }
                        )
                        availablePrompts.forEach { p ->
                            FilterChip(
                                selected = selectedPromptId == p.id,
                                onClick = { selectedPromptId = p.id },
                                label = { Text(if (p.isDefault) "${p.nama} (Default)" else p.nama) }
                            )
                        }
                    }
                }
            }

            if (validationError != null) {
                item {
                    Text(
                        text = validationError.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            if (aiGenState is AiGenState.Error) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = aiGenState.message,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        val missing = reportType.fields.firstOrNull {
                            it.required && fieldValues[it.key].isNullOrBlank()
                        }
                        if (missing != null) {
                            validationError = "Harap lengkapi kolom wajib: ${missing.label}"
                        } else {
                            onGenerate(fieldValues.toMap(), selectedPromptId)
                        }
                    },
                    enabled = !isLoading,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("generate_report_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text((aiGenState as AiGenState.Loading).message)
                    } else {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(19.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Generate Laporan Hukum AI")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                AuthorFooterCredit()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReportDetailScreen(
    report: LegalReportEntity?,
    aiGenState: AiGenState,
    onBack: () -> Unit,
    onToggleFavorite: (LegalReportEntity) -> Unit,
    onOpenVersions: (LegalReportEntity) -> Unit,
    onSharePdf: (LegalReportEntity) -> Unit,
    onShareText: (LegalReportEntity) -> Unit,
    onRegenerate: (LegalReportEntity, String) -> Unit,
    onCopyMessage: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    var showRegenDialog by remember { mutableStateOf(false) }
    var revisionNote by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Laporan", maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                },
                actions = {
                    if (report != null) {
                        IconButton(onClick = { onToggleFavorite(report) }) {
                            Icon(
                                imageVector = if (report.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = "Favorit",
                                tint = if (report.isFavorite) GoldBurnished else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(
                            onClick = { onOpenVersions(report) },
                            modifier = Modifier.testTag("open_versions_button")
                        ) {
                            Icon(Icons.Default.History, contentDescription = "Riwayat versi")
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (report == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(text = "Versi v${report.currentVersion}")
                    StatusPill(
                        text = ReportCatalog.praktisiName(report.praktisi),
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = report.judul,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = buildList {
                        if (!report.klien.isNullOrBlank()) add("Klien: ${report.klien}")
                        if (!report.nomorPerkara.isNullOrBlank()) add("Perkara: ${report.nomorPerkara}")
                        add(report.createdAt)
                    }.joinToString(" • "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Action row
            item {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onSharePdf(report) },
                        modifier = Modifier.testTag("export_pdf_button")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share PDF")
                    }
                    OutlinedButton(onClick = { onShareText(report) }) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Teks")
                    }
                    OutlinedButton(onClick = {
                        clipboard.setText(AnnotatedString(report.konten))
                        onCopyMessage("Isi laporan disalin ke clipboard")
                    }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Salin")
                    }
                    OutlinedButton(
                        onClick = { showRegenDialog = true },
                        enabled = aiGenState !is AiGenState.Loading,
                        modifier = Modifier.testTag("regenerate_version_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Revisi AI")
                    }
                }
            }

            if (aiGenState is AiGenState.Loading) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Text(aiGenState.message, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            } else if (aiGenState is AiGenState.Error) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = aiGenState.message,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SelectionContainer {
                        Text(
                            text = report.konten,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(18.dp)
                        )
                    }
                }
            }

            if (report.citationList().isNotEmpty()) {
                item {
                    Text(
                        text = "Rujukan Pasal & Yurisprudensi",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        report.citationList().forEach { cite ->
                            StatusPill(
                                text = cite,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            item { AuthorFooterCredit() }
        }
    }

    if (showRegenDialog && report != null) {
        AlertDialog(
            onDismissRequest = { showRegenDialog = false },
            title = { Text("Buat Revisi Versi Baru (v${report.currentVersion + 1})") },
            text = {
                OutlinedTextField(
                    value = revisionNote,
                    onValueChange = { revisionNote = it },
                    label = { Text("Catatan Revisi") },
                    placeholder = { Text("Misal: Perkuat analisis wanprestasi dan tambahkan estimasi biaya perkara") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onRegenerate(report, revisionNote)
                    revisionNote = ""
                    showRegenDialog = false
                }) {
                    Text("Generate v${report.currentVersion + 1}")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRegenDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportVersionScreen(
    reportJudul: String,
    versions: List<ReportVersionEntity>,
    onBack: () -> Unit,
    onExportPdf: (ReportVersionEntity) -> Unit
) {
    BackHandler(onBack = onBack)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Versi: $reportJudul", maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back))
                    }
                }
            )
        }
    ) { padding ->
        if (versions.isEmpty()) {
            EmptyStateIllustrated(
                title = "Belum ada riwayat versi",
                message = "Setiap Anda melakukan revisi atau regenerate AI, versi baru akan tersimpan otomatis.",
                modifier = Modifier.padding(padding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(versions, key = { it.id }) { v ->
                    var expanded by remember(v.id) { mutableStateOf(v == versions.first()) }
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expanded = !expanded }
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill(text = "v${v.versi}")
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = v.createdAt,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = v.catatanRevisi ?: "${v.citationList().size} pasal dirujuk",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                    contentDescription = if (expanded) "Tutup" else "Buka"
                                )
                            }
                            AnimatedVisibility(visible = expanded) {
                                Column(modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp)) {
                                    OutlinedButton(onClick = { onExportPdf(v) }) {
                                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Export PDF v${v.versi}")
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    SelectionContainer {
                                        Text(
                                            text = v.konten,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                item { AuthorFooterCredit() }
            }
        }
    }
}
