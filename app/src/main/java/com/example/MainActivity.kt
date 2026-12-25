package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.attemptAutoSignIn
import com.example.auth.signOut
import com.example.data.catalog.ReportCatalog
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.UserPrefs
import com.example.data.remote.CloudSyncRepository
import com.example.firebase.configureAppCheck
import com.example.firebase.isFirebaseInitialized
import com.example.notifications.NotificationHelper
import com.example.ui.CloudSyncState
import com.example.ui.LegalViewModel
import com.example.ui.MainTab
import com.example.ui.SubScreen
import com.example.ui.components.AuthorSignatureBadge
import com.example.ui.screens.AuthScreen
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
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent BEFORE UI or Firebase ops
        configureAppCheck(this, intent)

        // Ensure notification channel exists early
        NotificationHelper.ensureChannel(this)

        enableEdgeToEdge()

        setContent {
            val prefsRepo = remember(applicationContext) {
                UserPreferencesRepository(applicationContext)
            }
            val prefs by prefsRepo.userPrefsFlow.collectAsState(initial = UserPrefs())
            LegalAssistantTheme(darkTheme = prefs.darkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppContent(application = application)
                }
            }
        }
    }
}

@Composable
private fun AppContent(application: Application) {
    val context = LocalContext.current
    val isFirebaseReady = remember(context) { isFirebaseInitialized(context) }

    if (!isFirebaseReady) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.widthIn(max = 480.dp)
            ) {
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Konfigurasi Firebase Belum Terpasang",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.padding(top = 8.dp))
                    Text(
                        text = "File app/google-services.json tidak ditemukan di APK ini, sehingga login Google, Cloud Sync, dan AI belum dapat dijalankan. Pastikan app/google-services.json ikut disertakan lalu build ulang APK terbaru.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }
        }
        return
    }

    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = { },
                scope = scope
            )
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        val uid = user.uid
        key(uid) {
            val cloudSyncRepo = remember(application) { CloudSyncRepository(application) }
            val vm: LegalViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        LegalViewModel(
                            app = application,
                            currentUser = user,
                            cloudSyncRepo = cloudSyncRepo
                        )
                    }
                }
            )
            LegalAssistantApp(
                viewModel = vm,
                currentUser = user,
                onSignOut = {
                    signOut(
                        credentialManager = credentialManager,
                        scope = scope,
                        onSignOutComplete = { currentUser = null }
                    )
                }
            )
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
private fun LegalAssistantApp(
    viewModel: LegalViewModel,
    currentUser: FirebaseUser,
    onSignOut: () -> Unit
) {
    val prefs by viewModel.userPrefs.collectAsState()
    val reports by viewModel.reports.collectAsState()
    val prompts by viewModel.prompts.collectAsState()
    val reminders by viewModel.reminders.collectAsState()
    val favoriteTemplateIds by viewModel.favoriteTemplateIds.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val backStack by viewModel.backStack.collectAsState()
    val aiGenState by viewModel.aiGenState.collectAsState()
    val syncState by viewModel.syncState.collectAsState()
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
    val syncLabel = when (syncState) {
        CloudSyncState.Idle -> "Cloud siap"
        CloudSyncState.Syncing -> "Sinkronisasi..."
        is CloudSyncState.Synced -> "Tersinkron"
        is CloudSyncState.Offline -> "Offline siap"
        is CloudSyncState.Error -> "Perlu sinkron"
    }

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
                                    userEmail = currentUser.email.orEmpty(),
                                    syncLabel = syncLabel,
                                    onOpenAccount = { viewModel.selectTab(MainTab.SETTINGS) },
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
                                    userName = currentUser.displayName.orEmpty(),
                                    userEmail = currentUser.email.orEmpty(),
                                    syncState = syncState,
                                    darkMode = prefs.darkMode,
                                    firmName = prefs.firmName,
                                    reportCount = reports.size,
                                    promptCount = prompts.size,
                                    reminderCount = reminders.size,
                                    onManualSync = { viewModel.triggerCloudSync(showToast = true) },
                                    onSignOut = onSignOut,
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
