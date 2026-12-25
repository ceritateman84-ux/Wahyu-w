package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ReportCatalog
import com.example.firebase.configureAppCheck
import com.example.notifications.NotificationHelper
import com.example.ui.LegalViewModel
import com.example.ui.MainTab
import com.example.ui.SubScreen
import com.example.ui.components.AuthorSignatureBadge
import com.example.ui.screens.BatchProgressScreen
import com.example.ui.screens.BatchReportScreen
import com.example.ui.screens.CreateReportScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ReferenceHubScreen
import com.example.ui.screens.RemindersScreen
import com.example.ui.screens.ReportDetailScreen
import com.example.ui.screens.ReportPromptEditorScreen
import com.example.ui.screens.ReportPromptListScreen
import com.example.ui.screens.ReportVersionScreen
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.LegalAssistantTheme
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
    private val viewModel: LegalViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent BEFORE UI or Firebase ops
        configureAppCheck(this, intent)

        // Ensure notification channel exists early
        NotificationHelper.ensureChannel(this)

        enableEdgeToEdge()

        setContent {
            val prefs by viewModel.userPrefs.collectAsState()
            LegalAssistantTheme(darkTheme = prefs.darkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    LegalAssistantApp(viewModel = viewModel)
                }
            }
        }
    }
}

private data class NavDestination(
    val tab: MainTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val mainDestinations = listOf(
    NavDestination(MainTab.HOME, Icons.Filled.Home, Icons.Outlined.Home),
    NavDestination(MainTab.REPORTS, Icons.Filled.Description, Icons.Outlined.Description),
    NavDestination(MainTab.REFERENCE, Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
    NavDestination(MainTab.SETTINGS, Icons.Filled.Settings, Icons.Outlined.Settings)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LegalAssistantApp(viewModel: LegalViewModel) {
    val prefs by viewModel.userPrefs.collectAsState()
    val reports by viewModel.reports.collectAsState()
    val prompts by viewModel.prompts.collectAsState()
    val reminders by viewModel.reminders.collectAsState()
    val favoriteTemplateIds by viewModel.favoriteTemplateIds.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val backStack by viewModel.backStack.collectAsState()
    val aiGenState by viewModel.aiGenState.collectAsState()
    val batchItems by viewModel.batchItems.collectAsState()
    val batchFinished by viewModel.batchFinished.collectAsState()
    val activeReportDetail by viewModel.activeReportDetail.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var openPromptSheetOnSettings by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessages.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val topScreen = backStack.lastOrNull()

    Box(modifier = Modifier.fillMaxSize()) {
        if (topScreen != null) {
            Box(modifier = Modifier.fillMaxSize()) {
                when (topScreen) {
                    is SubScreen.CreateReport -> {
                        val type = ReportCatalog.byId(topScreen.reportTypeId)
                        if (type != null) {
                            val typePrompts by remember(type.id) {
                                viewModel.observePromptsByType(type.id)
                            }.collectAsState(initial = emptyList())
                            CreateReportScreen(
                                reportType = type,
                                praktisi = topScreen.initialPraktisi,
                                availablePrompts = typePrompts,
                                aiGenState = aiGenState,
                                onBack = { viewModel.popScreen() },
                                onManagePrompts = {
                                    viewModel.pushScreen(SubScreen.PromptList(type.id, type.nama))
                                },
                                onGenerate = { values, selectedPromptId ->
                                    viewModel.generateSingleReport(
                                        type = type,
                                        values = values,
                                        praktisi = topScreen.initialPraktisi,
                                        selectedPromptId = selectedPromptId
                                    )
                                }
                            )
                        }
                    }

                    is SubScreen.ReportDetail -> {
                        LaunchedEffect(topScreen.reportId) {
                            viewModel.loadReportDetail(topScreen.reportId)
                        }
                        ReportDetailScreen(
                            report = activeReportDetail?.takeIf { it.id == topScreen.reportId },
                            aiGenState = aiGenState,
                            onBack = { viewModel.popScreen() },
                            onToggleFavorite = { viewModel.toggleFavorite(it) },
                            onOpenVersions = {
                                viewModel.pushScreen(
                                    SubScreen.ReportVersions(
                                        reportId = it.id,
                                        reportJudul = it.judul,
                                        praktisi = it.praktisi,
                                        klien = it.klien,
                                        nomorPerkara = it.nomorPerkara
                                    )
                                )
                            },
                            onSharePdf = { viewModel.shareReportPdf(it) },
                            onShareText = { viewModel.shareReportText(it) },
                            onRegenerate = { report, note ->
                                viewModel.regenerateNewVersion(report, note)
                            },
                            onCopyMessage = { viewModel.emitMessage(it) }
                        )
                    }

                    is SubScreen.ReportVersions -> {
                        val versions by remember(topScreen.reportId) {
                            viewModel.observeVersions(topScreen.reportId)
                        }.collectAsState(initial = emptyList())
                        ReportVersionScreen(
                            reportJudul = topScreen.reportJudul,
                            versions = versions,
                            onBack = { viewModel.popScreen() },
                            onExportPdf = { version ->
                                viewModel.shareVersionPdf(
                                    reportJudul = topScreen.reportJudul,
                                    praktisi = topScreen.praktisi,
                                    klien = topScreen.klien,
                                    nomorPerkara = topScreen.nomorPerkara,
                                    version = version
                                )
                            }
                        )
                    }

                    SubScreen.BatchReport -> {
                        BatchReportScreen(
                            initialPraktisi = prefs.defaultPraktisi,
                            onBack = { viewModel.popScreen() },
                            onStartBatch = { ids, praktisi, klien, pokok ->
                                viewModel.startBatchReport(ids, praktisi, klien, pokok)
                            }
                        )
                    }

                    SubScreen.BatchProgress -> {
                        BatchProgressScreen(
                            items = batchItems,
                            finished = batchFinished,
                            onBack = { viewModel.popScreen() },
                            onOpenSavedReport = { reportId ->
                                viewModel.pushScreen(SubScreen.ReportDetail(reportId))
                            }
                        )
                    }

                    SubScreen.Reminders -> {
                        RemindersScreen(
                            reminders = reminders,
                            onBack = { viewModel.popScreen() },
                            onAddReminder = { judul, desc, triggerMillis, waktuLabel ->
                                viewModel.addReminder(judul, desc, triggerMillis, waktuLabel)
                            },
                            onToggleReminder = { viewModel.toggleReminder(it) },
                            onDeleteReminder = { viewModel.deleteReminder(it) }
                        )
                    }

                    is SubScreen.PromptList -> {
                        val typePrompts by remember(topScreen.reportTypeId) {
                            viewModel.observePromptsByType(topScreen.reportTypeId)
                        }.collectAsState(initial = emptyList())
                        ReportPromptListScreen(
                            reportTypeName = topScreen.reportTypeName,
                            prompts = typePrompts,
                            onBack = { viewModel.popScreen() },
                            onAddNew = {
                                viewModel.pushScreen(
                                    SubScreen.PromptEditor(
                                        reportTypeId = topScreen.reportTypeId,
                                        reportTypeName = topScreen.reportTypeName
                                    )
                                )
                            },
                            onEdit = { prompt ->
                                viewModel.pushScreen(
                                    SubScreen.PromptEditor(
                                        reportTypeId = topScreen.reportTypeId,
                                        reportTypeName = topScreen.reportTypeName,
                                        existing = prompt
                                    )
                                )
                            },
                            onDelete = { viewModel.deletePrompt(it) }
                        )
                    }

                    is SubScreen.PromptEditor -> {
                        ReportPromptEditorScreen(
                            reportTypeId = topScreen.reportTypeId,
                            reportTypeName = topScreen.reportTypeName,
                            existing = topScreen.existing,
                            onBack = { viewModel.popScreen() },
                            onSave = { id, typeId, nama, firma, promptTeks, catatan, isDefault ->
                                viewModel.savePrompt(id, typeId, nama, firma, promptTeks, catatan, isDefault)
                            }
                        )
                    }
                }
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 24.dp)
                )
            }
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isExpanded = maxWidth >= 700.dp
                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        if (selectedTab != MainTab.HOME) {
                            TopAppBar(
                                title = { Text(selectedTab.label) },
                                actions = {
                                    AuthorSignatureBadge(
                                        modifier = Modifier.padding(end = 12.dp)
                                    )
                                }
                            )
                        }
                    },
                    bottomBar = {
                        if (!isExpanded) {
                            NavigationBar {
                                mainDestinations.forEach { dest ->
                                    val selected = selectedTab == dest.tab
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(dest.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.tab.label
                                            )
                                        },
                                        label = { Text(dest.tab.label) },
                                        modifier = Modifier.testTag("nav_${dest.tab.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                ) { padding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                    ) {
                        if (isExpanded) {
                            NavigationRail {
                                mainDestinations.forEach { dest ->
                                    val selected = selectedTab == dest.tab
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(dest.tab) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = dest.tab.label
                                            )
                                        },
                                        label = { Text(dest.tab.label) }
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter
                        ) {
                            val contentModifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 840.dp)

                            when (selectedTab) {
                                MainTab.HOME -> HomeScreen(
                                    selectedPraktisi = prefs.defaultPraktisi,
                                    reportCount = reports.size,
                                    favoriteCount = reports.count { it.isFavorite },
                                    promptCount = prompts.size,
                                    activeReminderCount = reminders.count {
                                        it.aktif && it.triggerAtMillis > System.currentTimeMillis()
                                    },
                                    firmName = prefs.firmName,
                                    onSelectPraktisi = { viewModel.setDefaultPraktisi(it) },
                                    onOpenCreateReport = { type ->
                                        viewModel.resetAiState()
                                        viewModel.pushScreen(
                                            SubScreen.CreateReport(type.id, prefs.defaultPraktisi)
                                        )
                                    },
                                    onOpenBatchReport = { viewModel.pushScreen(SubScreen.BatchReport) },
                                    onOpenReminders = { viewModel.pushScreen(SubScreen.Reminders) },
                                    onOpenPromptsPicker = {
                                        openPromptSheetOnSettings = true
                                        viewModel.selectTab(MainTab.SETTINGS)
                                    },
                                    onOpenReference = { viewModel.selectTab(MainTab.REFERENCE) },
                                    onOpenReportsTab = { viewModel.selectTab(MainTab.REPORTS) },
                                    modifier = contentModifier
                                )

                                MainTab.REPORTS -> ReportsScreen(
                                    reports = reports,
                                    onOpenReport = { report ->
                                        viewModel.resetAiState()
                                        viewModel.pushScreen(SubScreen.ReportDetail(report.id))
                                    },
                                    onOpenVersions = { report ->
                                        viewModel.pushScreen(
                                            SubScreen.ReportVersions(
                                                reportId = report.id,
                                                reportJudul = report.judul,
                                                praktisi = report.praktisi,
                                                klien = report.klien,
                                                nomorPerkara = report.nomorPerkara
                                            )
                                        )
                                    },
                                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                                    onSharePdf = { viewModel.shareReportPdf(it) },
                                    onShareText = { viewModel.shareReportText(it) },
                                    onDeleteReport = { viewModel.deleteReport(it) },
                                    onStartNewReport = { viewModel.selectTab(MainTab.HOME) },
                                    modifier = contentModifier
                                )

                                MainTab.REFERENCE -> ReferenceHubScreen(
                                    favoriteTemplateIds = favoriteTemplateIds,
                                    onToggleFavoriteTemplate = { viewModel.toggleFavoriteTemplate(it) },
                                    onShowMessage = { viewModel.emitMessage(it) },
                                    modifier = contentModifier
                                )

                                MainTab.SETTINGS -> SettingsScreen(
                                    darkMode = prefs.darkMode,
                                    firmName = prefs.firmName,
                                    reportCount = reports.size,
                                    promptCount = prompts.size,
                                    reminderCount = reminders.size,
                                    onToggleDarkMode = { viewModel.setDarkMode(it) },
                                    onUpdateFirmName = { viewModel.setFirmName(it) },
                                    onOpenPromptManager = { type ->
                                        viewModel.pushScreen(SubScreen.PromptList(type.id, type.nama))
                                    },
                                    onExportBackup = { viewModel.exportBackup() },
                                    onPreloadAssets = { viewModel.preloadOfflineAssets() },
                                    openPromptSheetInitially = openPromptSheetOnSettings,
                                    onPromptSheetConsumed = { openPromptSheetOnSettings = false },
                                    modifier = contentModifier
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
