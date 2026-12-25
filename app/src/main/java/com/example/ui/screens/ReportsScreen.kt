package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ReportCatalog
import com.example.data.local.LegalReportEntity
import com.example.ui.components.AuthorFooterCredit
import com.example.ui.components.EmptyStateIllustrated
import com.example.ui.components.StatusPill
import com.example.ui.theme.GoldBurnished

@Composable
fun ReportsScreen(
    reports: List<LegalReportEntity>,
    onOpenReport: (LegalReportEntity) -> Unit,
    onOpenVersions: (LegalReportEntity) -> Unit,
    onToggleFavorite: (LegalReportEntity) -> Unit,
    onSharePdf: (LegalReportEntity) -> Unit,
    onShareText: (LegalReportEntity) -> Unit,
    onDeleteReport: (Long) -> Unit,
    onStartNewReport: () -> Unit,
    modifier: Modifier = Modifier
) {
    var query by remember { mutableStateOf("") }
    var favoritesOnly by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<LegalReportEntity?>(null) }

    val filtered = remember(reports, query, favoritesOnly) {
        reports.filter { report ->
            val matchesFav = !favoritesOnly || report.isFavorite
            val q = query.trim()
            val matchesQuery = q.isEmpty() ||
                report.judul.contains(q, ignoreCase = true) ||
                report.klien.orEmpty().contains(q, ignoreCase = true) ||
                report.nomorPerkara.orEmpty().contains(q, ignoreCase = true)
            matchesFav && matchesQuery
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Cari judul, klien, atau nomor perkara...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reports_search_input")
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !favoritesOnly,
                    onClick = { favoritesOnly = false },
                    label = { Text("Semua (${reports.size})") }
                )
                FilterChip(
                    selected = favoritesOnly,
                    onClick = { favoritesOnly = true },
                    label = { Text("Favorit (${reports.count { it.isFavorite }})") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateIllustrated(
                    title = if (favoritesOnly) "Belum ada laporan favorit" else "Belum ada laporan tersimpan",
                    message = if (favoritesOnly) {
                        "Tandai bintang pada laporan penting agar mudah ditemukan kembali."
                    } else {
                        "Buat pendapat hukum, somasi, atau batch report pertama Anda dengan bantuan AI."
                    },
                    action = if (!favoritesOnly) {
                        {
                            Button(
                                onClick = onStartNewReport,
                                modifier = Modifier.testTag("empty_create_report_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Buat Laporan Baru")
                            }
                        }
                    } else null
                )
            }
        } else {
            items(filtered, key = { it.id }) { report ->
                ReportItemCard(
                    report = report,
                    onOpen = { onOpenReport(report) },
                    onToggleFavorite = { onToggleFavorite(report) },
                    onOpenVersions = { onOpenVersions(report) },
                    onSharePdf = { onSharePdf(report) },
                    onShareText = { onShareText(report) },
                    onDelete = { pendingDelete = report }
                )
            }
        }

        item { AuthorFooterCredit() }
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Hapus Laporan?") },
            text = { Text("\"${target.judul}\" beserta seluruh riwayat versinya akan dihapus permanen dari perangkat.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteReport(target.id)
                        pendingDelete = null
                    }
                ) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun ReportItemCard(
    report: LegalReportEntity,
    onOpen: () -> Unit,
    onToggleFavorite: () -> Unit,
    onOpenVersions: () -> Unit,
    onSharePdf: () -> Unit,
    onShareText: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("report_card_${report.id}")
            .clickable(onClick = onOpen)
    ) {
        Column(modifier = Modifier.padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 4.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(text = "v${report.currentVersion}")
                        StatusPill(
                            text = ReportCatalog.praktisiName(report.praktisi),
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = report.judul,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val meta = buildList {
                        if (!report.klien.isNullOrBlank()) add("Klien: ${report.klien}")
                        if (!report.nomorPerkara.isNullOrBlank()) add("No: ${report.nomorPerkara}")
                        add(report.createdAt)
                    }.joinToString(" • ")
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (report.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = if (report.isFavorite) "Hapus favorit" else "Favoritkan",
                        tint = if (report.isFavorite) GoldBurnished else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Menu laporan"
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(if (report.isFavorite) "Hapus Favorit" else "Favoritkan") },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (report.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                                    contentDescription = null,
                                    tint = GoldBurnished
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onToggleFavorite()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Riwayat Versi") },
                            leadingIcon = { Icon(Icons.Default.History, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onOpenVersions()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Bagikan PDF (Watermark)") },
                            leadingIcon = { Icon(Icons.Default.PictureAsPdf, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onSharePdf()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Bagikan Teks") },
                            leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                            onClick = {
                                menuExpanded = false
                                onShareText()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Hapus", color = MaterialTheme.colorScheme.error) },
                            leadingIcon = {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
                    }
                }
            }

            if (report.citationList().isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${report.citationList().size} pasal/yurisprudensi dirujuk",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
