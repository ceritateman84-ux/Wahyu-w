package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.catalog.DictionaryCatalog
import com.example.data.catalog.ReportCatalog
import com.example.data.catalog.ReportType
import com.example.data.catalog.TemplateCatalog
import com.example.data.catalog.YurisprudensiCatalog
import com.example.ui.components.AuthorFooterCredit
import com.example.ui.components.AuthorSignatureBadge
import com.example.ui.components.IconBadge
import com.example.ui.components.SectionHeading
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.NavyMidnight

@Composable
fun HomeScreen(
    selectedPraktisi: String,
    reportCount: Int,
    favoriteCount: Int,
    promptCount: Int,
    activeReminderCount: Int,
    firmName: String,
    userEmail: String = "",
    syncLabel: String = "Offline siap",
    onOpenAccount: () -> Unit = {},
    onSelectPraktisi: (String) -> Unit,
    onOpenCreateReport: (ReportType) -> Unit,
    onOpenBatchReport: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenPromptsPicker: () -> Unit,
    onOpenReference: () -> Unit,
    onOpenTemplates: () -> Unit = onOpenReference,
    onOpenReportsTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val availableReports = ReportCatalog.byPraktisi(selectedPraktisi)
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_legal_hero)
    } else {
        null
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Editorial Banner
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9.2f)
                ) {
                    AsyncImage(
                        model = R.drawable.img_legal_hero,
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        NavyMidnight.copy(alpha = 0.94f),
                                        NavyMidnight.copy(alpha = 0.72f),
                                        NavyMidnight.copy(alpha = 0.25f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = GoldChampagne.copy(alpha = 0.2f),
                                border = BorderStroke(0.75.dp, GoldChampagne.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = "v7.0 PRO",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = GoldChampagne,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                            AuthorSignatureBadge(
                                containerColor = Color.White.copy(alpha = 0.14f),
                                contentColor = Color.White
                            )
                        }

                        Column(modifier = Modifier.fillMaxWidth(0.84f)) {
                            Text(
                                text = "Legal Assistant",
                                style = MaterialTheme.typography.displaySmall,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$firmName • Ruang kerja praktisi hukum offline-first & drafting AI.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Compact Account & Offline/Cloud Sync Pill
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenAccount)
                    .testTag("home_account_sync_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Balance,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (userEmail.isNotBlank()) userEmail else "Mode Offline • Tanpa Login",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = syncLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }

        // Quick Metrics Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MetricTile(
                    label = "Laporan",
                    value = reportCount.toString(),
                    icon = Icons.Default.Description,
                    onClick = onOpenReportsTab,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "Favorit",
                    value = favoriteCount.toString(),
                    icon = Icons.Default.Star,
                    onClick = onOpenReportsTab,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "Prompt",
                    value = promptCount.toString(),
                    icon = Icons.Default.Tune,
                    onClick = onOpenPromptsPicker,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "Sidang",
                    value = activeReminderCount.toString(),
                    icon = Icons.Default.NotificationsActive,
                    onClick = onOpenReminders,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Drafting & Riset Section (matching user request)
        item {
            SectionHeading(
                title = "Drafting & Riset",
                subtitle = "Automasi laporan AI, batch klien, dan pengingat sidang"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FeatureActionCard(
                        title = "Laporan Massal",
                        subtitle = "Buat banyak berkas sekaligus",
                        icon = Icons.Default.Layers,
                        accentBg = MaterialTheme.colorScheme.primaryContainer,
                        accentFg = MaterialTheme.colorScheme.onPrimaryContainer,
                        onClick = onOpenBatchReport,
                        testTag = "batch_report_card",
                        modifier = Modifier.weight(1f)
                    )
                    FeatureActionCard(
                        title = "Pengingat Sidang",
                        subtitle = "Notifikasi jadwal otomatis",
                        icon = Icons.Default.NotificationsActive,
                        accentBg = MaterialTheme.colorScheme.secondaryContainer,
                        accentFg = MaterialTheme.colorScheme.onSecondaryContainer,
                        onClick = onOpenReminders,
                        testTag = "reminders_card",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FeatureActionCard(
                        title = "Instruksi AI",
                        subtitle = "Gaya bahasa firma Anda",
                        icon = Icons.Default.AutoAwesome,
                        accentBg = MaterialTheme.colorScheme.tertiaryContainer,
                        accentFg = MaterialTheme.colorScheme.onTertiaryContainer,
                        onClick = onOpenPromptsPicker,
                        testTag = "custom_prompts_card",
                        modifier = Modifier.weight(1f)
                    )
                    FeatureActionCard(
                        title = "10.000 Template",
                        subtitle = "Offline • PDF & Drafting AI",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        accentBg = MaterialTheme.colorScheme.surfaceContainerHigh,
                        accentFg = MaterialTheme.colorScheme.onSurface,
                        onClick = onOpenTemplates,
                        testTag = "reference_hub_card",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Practitioner Role Selector
        item {
            SectionHeading(
                title = "Pilih Jenis Laporan AI",
                subtitle = "Sesuaikan format dokumen menurut profesi praktisi"
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReportCatalog.praktisiList.forEach { p ->
                    val selected = p.id == selectedPraktisi
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectPraktisi(p.id) },
                        label = { Text(p.nama) },
                        leadingIcon = if (selected) {
                            {
                                Icon(
                                    imageVector = Icons.Default.Balance,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("praktisi_chip_${p.id}")
                    )
                }
            }
        }

        // Report Catalog Cards for active role
        items(availableReports, key = { it.id }) { reportType ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("report_type_card_${reportType.id}")
                    .clickable { onOpenCreateReport(reportType) }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconBadge(
                        icon = Icons.Default.Gavel,
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = reportType.nama,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = reportType.deskripsi,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Offline reference info strip
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenTemplates)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Balance,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "10.000 template dokumen, ${DictionaryCatalog.entries.size} istilah kamus, dan ${YurisprudensiCatalog.entries.size} yurisprudensi siap dipakai offline.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            AuthorFooterCredit()
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun FeatureActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentBg: Color,
    accentFg: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .testTag(testTag)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            IconBadge(
                icon = icon,
                containerColor = accentBg,
                contentColor = accentFg
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
