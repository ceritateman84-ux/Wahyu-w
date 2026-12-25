package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.catalog.DictionaryCatalog
import com.example.data.catalog.LegalTemplateEntry
import com.example.data.catalog.TemplateCatalog
import com.example.data.catalog.YurisprudensiCatalog
import com.example.ui.components.AuthorFooterCredit
import com.example.ui.components.StatusPill
import com.example.ui.theme.GoldBurnished
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.util.Locale

private const val TEMPLATE_PAGE_SIZE = 40

private data class TemplateFilterResult(
    val items: List<LegalTemplateEntry>,
    val isLoading: Boolean
)

@Composable
fun ReferenceHubScreen(
    favoriteTemplateIds: List<String>,
    onToggleFavoriteTemplate: (String) -> Unit,
    onOpenTemplate: (LegalTemplateEntry) -> Unit,
    initialTab: Int = 0,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    var searchQuery by remember { mutableStateOf("") }
    var favTemplatesOnly by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var selectedSector by remember { mutableStateOf<String?>(null) }
    var visibleLimit by remember { mutableIntStateOf(TEMPLATE_PAGE_SIZE) }

    val favoriteSet = remember(favoriteTemplateIds) { favoriteTemplateIds.toSet() }
    val indonesianNumber = remember { NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID")) }
    val formattedTotal = remember { indonesianNumber.format(TemplateCatalog.totalCount) }

    LaunchedEffect(searchQuery, favTemplatesOnly, selectedCategory, selectedSector) {
        visibleLimit = TEMPLATE_PAGE_SIZE
    }

    val filteredTemplates by produceState(
        initialValue = TemplateFilterResult(emptyList(), isLoading = true),
        key1 = selectedTab,
        key2 = searchQuery.trim(),
        key3 = Triple(favTemplatesOnly, selectedCategory, selectedSector to favoriteSet)
    ) {
        if (selectedTab != 2) {
            value = TemplateFilterResult(emptyList(), isLoading = false)
            return@produceState
        }
        value = value.copy(isLoading = true)
        val result = withContext(Dispatchers.Default) {
            TemplateCatalog.filter(
                query = searchQuery,
                category = selectedCategory,
                sector = selectedSector,
                favoriteIds = favoriteSet,
                favoritesOnly = favTemplatesOnly
            )
        }
        value = TemplateFilterResult(result, isLoading = false)
    }

    val tabs = listOf("Kamus", "Yurisprudensi", "Template")

    Column(modifier = modifier.fillMaxSize()) {
        PrimaryTabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = {
                        Text(
                            text = if (idx == 2) "Template ($formattedTotal)" else label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    modifier = Modifier.testTag("reference_tab_$idx")
                )
            }
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        when (selectedTab) {
                            0 -> "Cari istilah hukum atau pasal..."
                            1 -> "Cari nomor putusan atau kaidah..."
                            else -> "Cari $formattedTotal template (somasi, kontrak, PT...)"
                        }
                    )
                },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = if (searchQuery.isNotEmpty()) {
                    {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Hapus pencarian")
                        }
                    }
                } else null,
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reference_search_input")
            )

            if (selectedTab == 2) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LibraryBooks,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "$formattedTotal template offline • Ketuk template untuk isi cepat, PDF, atau rapikan dengan AI.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !favTemplatesOnly && selectedCategory == null,
                        onClick = {
                            favTemplatesOnly = false
                            selectedCategory = null
                        },
                        label = { Text("Semua ($formattedTotal)") }
                    )
                    FilterChip(
                        selected = favTemplatesOnly,
                        onClick = { favTemplatesOnly = !favTemplatesOnly },
                        label = { Text("Favorit (${favoriteTemplateIds.size})") },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Star,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                    TemplateCatalog.categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = {
                                selectedCategory = if (selectedCategory == cat) null else cat
                                favTemplatesOnly = false
                            },
                            label = { Text(cat) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedSector == null,
                        onClick = { selectedSector = null },
                        label = { Text("Semua Sektor") }
                    )
                    TemplateCatalog.sectors.forEach { sec ->
                        FilterChip(
                            selected = selectedSector == sec.label,
                            onClick = {
                                selectedSector = if (selectedSector == sec.label) null else sec.label
                            },
                            label = { Text(sec.label) }
                        )
                    }
                }
            }
        }

        val q = searchQuery.trim()
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    val itemsList = DictionaryCatalog.entries.filter {
                        q.isEmpty() || it.istilah.contains(q, true) ||
                            it.definisi.contains(q, true) || it.rujukan.contains(q, true)
                    }
                    items(itemsList, key = { it.istilah }) { item ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.istilah,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    StatusPill(text = item.kategori)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(item.definisi, style = MaterialTheme.typography.bodyMedium)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Rujukan: ${item.rujukan}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }

                1 -> {
                    val itemsList = YurisprudensiCatalog.entries.filter {
                        q.isEmpty() || it.nomorPutusan.contains(q, true) ||
                            it.kaidahHukum.contains(q, true) || it.ringkasan.contains(q, true)
                    }
                    items(itemsList, key = { it.id }) { item ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusPill(text = item.lembaga)
                                    StatusPill(
                                        text = item.tahun,
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(item.nomorPutusan, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(item.kaidahHukum, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = item.ringkasan,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                2 -> {
                    val totalMatched = filteredTemplates.items.size
                    val displayedItems = filteredTemplates.items.take(visibleLimit)

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (filteredTemplates.isLoading) {
                                    "Memindai indeks $formattedTotal template..."
                                } else {
                                    "Menampilkan ${indonesianNumber.format(displayedItems.size)} dari ${indonesianNumber.format(totalMatched)} template"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (filteredTemplates.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                            }
                        }
                    }

                    if (!filteredTemplates.isLoading && displayedItems.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (favTemplatesOnly) {
                                        "Belum ada template favorit. Ketuk ikon bintang pada template untuk menyimpannya."
                                    } else {
                                        "Tidak ada template yang cocok dengan pencarian."
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    items(displayedItems, key = { it.id }) { tpl ->
                        val isFav = favoriteSet.contains(tpl.id)
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenTemplate(tpl) }
                                .testTag("template_item_${tpl.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        StatusPill(text = tpl.kategori)
                                        StatusPill(
                                            text = tpl.sektor,
                                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Text(
                                        text = tpl.judul,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = tpl.deskripsi,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(onClick = { onToggleFavoriteTemplate(tpl.id) }) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarBorder,
                                        contentDescription = if (isFav) "Hapus favorit" else "Favoritkan template",
                                        tint = if (isFav) GoldBurnished else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = "Buka drafting template",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(end = 6.dp)
                                )
                            }
                        }
                    }

                    if (displayedItems.size < totalMatched) {
                        item {
                            val remaining = totalMatched - displayedItems.size
                            val nextBatch = minOf(TEMPLATE_PAGE_SIZE, remaining)
                            OutlinedButton(
                                onClick = { visibleLimit += TEMPLATE_PAGE_SIZE },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("load_more_templates_button")
                            ) {
                                Text("Muat $nextBatch template lagi (sisa ${indonesianNumber.format(remaining)})")
                            }
                        }
                    }
                }
            }
            item { AuthorFooterCredit() }
        }
    }
}
