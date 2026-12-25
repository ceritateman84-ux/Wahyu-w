package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.LegalAiService
import com.example.data.catalog.DictionaryCatalog
import com.example.data.catalog.LegalTemplateEntry
import com.example.data.catalog.ReportCatalog
import com.example.data.catalog.ReportType
import com.example.data.catalog.TemplateCatalog
import com.example.data.catalog.YurisprudensiCatalog
import com.example.data.local.LegalDatabase
import com.example.data.local.LegalReportEntity
import com.example.data.local.ReminderEntity
import com.example.data.local.ReportPromptEntity
import com.example.data.local.ReportVersionEntity
import com.example.data.local.UserPrefs
import com.example.data.local.UserPreferencesRepository
import com.example.data.remote.CloudSyncRepository
import com.example.data.repository.LegalRepository
import com.example.export.BackupService
import com.example.export.ReportShareService
import com.example.firebase.isFirebaseInitialized
import com.example.notifications.NotificationHelper
import com.example.util.DateUtils
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicInteger

private const val TAG = "LegalViewModel"

enum class MainTab(val label: String) {
    HOME("Beranda"),
    REPORTS("Laporan"),
    REFERENCE("Referensi"),
    SETTINGS("Pengaturan")
}

sealed interface SubScreen {
    data class CreateReport(val reportTypeId: String, val initialPraktisi: String) : SubScreen
    data class ReportDetail(val reportId: Long) : SubScreen
    data class ReportVersions(
        val reportId: Long,
        val reportJudul: String,
        val praktisi: String,
        val klien: String? = null,
        val nomorPerkara: String? = null
    ) : SubScreen
    data object BatchReport : SubScreen
    data object BatchProgress : SubScreen
    data object Reminders : SubScreen
    data class PromptList(val reportTypeId: String, val reportTypeName: String) : SubScreen
    data class PromptEditor(
        val reportTypeId: String,
        val reportTypeName: String,
        val existing: ReportPromptEntity? = null
    ) : SubScreen
    data class TemplateDraft(val templateId: String) : SubScreen
}

sealed interface AiGenState {
    data object Idle : AiGenState
    data class Loading(val message: String) : AiGenState
    data class Success(val reportId: Long, val version: Int) : AiGenState
    data class Error(val message: String) : AiGenState
}

sealed interface CloudSyncState {
    data object Idle : CloudSyncState
    data object Syncing : CloudSyncState
    data class Synced(val summary: String) : CloudSyncState
    data class Offline(val message: String) : CloudSyncState
    data class Error(val message: String) : CloudSyncState
}

enum class BatchStatus { PENDING, RUNNING, DONE, FAILED }

data class BatchItemUi(
    val reportTypeId: String,
    val nama: String,
    val status: BatchStatus = BatchStatus.PENDING,
    val savedReportId: Long? = null,
    val error: String? = null
)

class LegalViewModel(
    private val app: Application
) : ViewModel() {
    private val db = LegalDatabase.getInstance(app)
    private val repository = LegalRepository(db.legalDao())
    private val prefsRepo = UserPreferencesRepository(app)
    private val aiService = LegalAiService(app)
    private val cloudSyncRepo: CloudSyncRepository? by lazy {
        if (isFirebaseInitialized(app)) CloudSyncRepository(app) else null
    }

    private val _currentUser = MutableStateFlow<FirebaseUser?>(
        if (isFirebaseInitialized(app)) runCatching { Firebase.auth.currentUser }.getOrNull() else null
    )
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    val userPrefs: StateFlow<UserPrefs> = prefsRepo.userPrefsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserPrefs()
    )

    val reports: StateFlow<List<LegalReportEntity>> = repository.allReports.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val prompts: StateFlow<List<ReportPromptEntity>> = repository.allPrompts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val reminders: StateFlow<List<ReminderEntity>> = repository.allReminders.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val favoriteTemplateIds: StateFlow<List<String>> = repository.favoriteTemplateIds.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _selectedTab = MutableStateFlow(MainTab.HOME)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _backStack = MutableStateFlow<List<SubScreen>>(emptyList())
    val backStack: StateFlow<List<SubScreen>> = _backStack.asStateFlow()

    private val _aiGenState = MutableStateFlow<AiGenState>(AiGenState.Idle)
    val aiGenState: StateFlow<AiGenState> = _aiGenState.asStateFlow()

    private val _syncState = MutableStateFlow<CloudSyncState>(CloudSyncState.Idle)
    val syncState: StateFlow<CloudSyncState> = _syncState.asStateFlow()

    private val _batchItems = MutableStateFlow<List<BatchItemUi>>(emptyList())
    val batchItems: StateFlow<List<BatchItemUi>> = _batchItems.asStateFlow()

    private val _batchFinished = MutableStateFlow(false)
    val batchFinished: StateFlow<Boolean> = _batchFinished.asStateFlow()

    private val _activeReportDetail = MutableStateFlow<LegalReportEntity?>(null)
    val activeReportDetail: StateFlow<LegalReportEntity?> = _activeReportDetail.asStateFlow()

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    private var activeGenJob: Job? = null
    private var activeBatchJob: Job? = null
    private var activeSyncJob: Job? = null
    private val notifCounter = AtomicInteger((System.currentTimeMillis() % 100_000L).toInt())

    init {
        // Non-blocking sync only if user has optionally signed in with Google
        if (_currentUser.value != null) {
            triggerCloudSync(showToast = false)
        }
    }

    fun onUserSignedIn(user: FirebaseUser?) {
        val prevUid = _currentUser.value?.uid
        _currentUser.value = user
        if (user != null && user.uid != prevUid) {
            triggerCloudSync(showToast = true)
        }
    }

    fun onUserSignedOut() {
        activeSyncJob?.cancel()
        activeSyncJob = null
        _currentUser.value = null
        _syncState.value = CloudSyncState.Idle
    }

    private fun activeCloudRepoOrNull(): CloudSyncRepository? {
        if (!isFirebaseInitialized(app) || _currentUser.value == null) return null
        return cloudSyncRepo
    }

    fun triggerCloudSync(showToast: Boolean = true) {
        val user = _currentUser.value
        val repo = activeCloudRepoOrNull()
        if (user == null || repo == null) {
            val msg = "Mode offline aktif • akun Google opsional di Pengaturan"
            _syncState.value = CloudSyncState.Idle
            if (showToast) emitMessage(msg)
            return
        }
        if (activeSyncJob?.isActive == true) return
        activeSyncJob = viewModelScope.launch {
            if (!repo.isOnline()) {
                val msg = "Mode offline aktif • berkas tersimpan di perangkat"
                _syncState.value = CloudSyncState.Offline(msg)
                if (showToast) emitMessage(msg)
                return@launch
            }
            _syncState.value = CloudSyncState.Syncing
            val result = repo.syncWithRoom(
                dao = repository.legalDao,
                user = user,
                firmName = userPrefs.value.firmName,
                defaultPraktisi = userPrefs.value.defaultPraktisi
            )
            result.onSuccess { summary ->
                if (summary.offlineQueued) {
                    val msg = "Mode offline • perubahan diantrekan otomatis"
                    _syncState.value = CloudSyncState.Offline(msg)
                    if (showToast) emitMessage(msg)
                } else {
                    val detail = when {
                        summary.uploadedCount > 0 && summary.downloadedCount > 0 ->
                            "Tersinkron (${summary.uploadedCount} unggah, ${summary.downloadedCount} unduh)"
                        summary.uploadedCount > 0 -> "Tersinkron (${summary.uploadedCount} berkas diunggah)"
                        summary.downloadedCount > 0 -> "Tersinkron (${summary.downloadedCount} berkas dipulihkan)"
                        else -> "Semua berkas sudah tersinkron • ${DateUtils.nowTimestamp()}"
                    }
                    _syncState.value = CloudSyncState.Synced(detail)
                    if (showToast) emitMessage(detail)
                }
            }.onFailure { err ->
                val msg = err.localizedMessage ?: "Gagal menyinkronkan ke Cloud"
                _syncState.value = CloudSyncState.Error(msg)
                if (showToast) emitMessage("Sinkronisasi gagal: $msg")
            }
        }
    }

    private fun pushInBackground(action: suspend (CloudSyncRepository) -> Unit) {
        val repo = activeCloudRepoOrNull() ?: return
        viewModelScope.launch {
            try {
                action(repo)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(TAG, "Background cloud sync deferred: ${e.message}")
            }
        }
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
        _backStack.value = emptyList()
    }

    fun pushScreen(screen: SubScreen) {
        if (screen is SubScreen.ReportDetail) {
            loadReportDetail(screen.reportId)
        }
        _backStack.value = _backStack.value + screen
    }

    fun popScreen() {
        val current = _backStack.value
        if (current.isNotEmpty()) {
            val popped = current.last()
            if ((popped is SubScreen.CreateReport || popped is SubScreen.TemplateDraft) && activeGenJob?.isActive == true) {
                activeGenJob?.cancel()
                activeGenJob = null
                _aiGenState.value = AiGenState.Idle
            }
            _backStack.value = current.dropLast(1)
            if (_aiGenState.value !is AiGenState.Loading) {
                _aiGenState.value = AiGenState.Idle
            }
        }
    }

    fun resetAiState() {
        _aiGenState.value = AiGenState.Idle
    }

    fun emitMessage(message: String) {
        _snackbarMessages.tryEmit(message)
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setDarkMode(enabled) }
    }

    fun setFirmName(name: String) {
        viewModelScope.launch {
            prefsRepo.setFirmName(name)
            emitMessage("Nama firma diperbarui")
            pushInBackground { repo ->
                val user = _currentUser.value ?: return@pushInBackground
                repo.upsertUserProfile(user, name, userPrefs.value.defaultPraktisi)
            }
        }
    }

    fun setDefaultPraktisi(id: String) {
        viewModelScope.launch {
            prefsRepo.setDefaultPraktisi(id)
            pushInBackground { repo ->
                val user = _currentUser.value ?: return@pushInBackground
                repo.upsertUserProfile(user, userPrefs.value.firmName, id)
            }
        }
    }

    fun observeVersions(reportId: Long): Flow<List<ReportVersionEntity>> =
        repository.observeVersionsForReport(reportId)

    fun observePromptsByType(typeId: String): Flow<List<ReportPromptEntity>> =
        repository.observePromptsByType(typeId)

    fun loadReportDetail(reportId: Long) {
        viewModelScope.launch {
            _activeReportDetail.value = repository.getReportById(reportId)
        }
    }

    fun generateSingleReport(
        type: ReportType,
        values: Map<String, String>,
        praktisi: String,
        selectedPromptId: Long?
    ) {
        activeGenJob?.cancel()
        activeGenJob = viewModelScope.launch {
            _aiGenState.value = AiGenState.Loading("Menyusun ${type.nama} dengan AI...")
            try {
                val customPrompt = if (selectedPromptId != null) {
                    prompts.value.find { it.id == selectedPromptId }?.promptTeks
                } else {
                    repository.getDefaultPromptForType(type.id)?.promptTeks
                }
                val generated = aiService.generateReport(
                    type = type,
                    values = values,
                    praktisi = praktisi,
                    firmName = userPrefs.value.firmName,
                    customPromptText = customPrompt
                )
                val klien = values["klien"]?.trim().orEmpty()
                val titleSuffix = klien.ifBlank {
                    values.values.firstOrNull { it.isNotBlank() }?.take(36) ?: "Klien"
                }
                val judul = "${type.nama} — $titleSuffix"
                val (savedReport, savedVersion) = repository.saveNewReport(
                    reportTypeId = type.id,
                    judul = judul,
                    praktisi = praktisi,
                    konten = generated.konten,
                    sitasi = generated.sitasi,
                    klien = klien.ifBlank { null },
                    nomorPerkara = values["nomor_perkara"]?.trim()?.takeIf { it.isNotBlank() },
                    promptDigunakan = generated.promptDigunakan,
                    catatanRevisi = "Versi awal (v1)"
                )
                _activeReportDetail.value = savedReport
                _aiGenState.value = AiGenState.Success(savedReport.id, 1)
                emitMessage("Laporan tersimpan (versi 1)")
                pushInBackground { repo ->
                    repo.pushReport(savedReport, isNew = true)
                    repo.pushVersion(savedVersion, isNew = true)
                }
                val withoutCreate = _backStack.value.dropLastWhile { it is SubScreen.CreateReport }
                _backStack.value = withoutCreate + SubScreen.ReportDetail(savedReport.id)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI generation timed out", e)
                _aiGenState.value = AiGenState.Error("Waktu pembuatan habis. Silakan coba lagi.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI generation failed", e)
                _aiGenState.value = AiGenState.Error(
                    e.localizedMessage ?: "Gagal membuat laporan AI. Periksa koneksi internet Anda."
                )
            }
        }
    }

    fun regenerateNewVersion(
        report: LegalReportEntity,
        revisionNote: String
    ) {
        val type = ReportCatalog.byId(report.reportTypeId) ?: ReportCatalog.all.first()
        viewModelScope.launch {
            _aiGenState.value = AiGenState.Loading("Membuat revisi versi baru...")
            try {
                val defaultPrompt = repository.getDefaultPromptForType(type.id)?.promptTeks
                val values = mapOf(
                    "klien" to report.klien.orEmpty(),
                    "nomor_perkara" to report.nomorPerkara.orEmpty(),
                    "pokok_sengketa" to "Berdasarkan draf laporan sebelumnya:\n${report.konten.take(2500)}"
                )
                val generated = aiService.generateReport(
                    type = type,
                    values = values,
                    praktisi = report.praktisi,
                    firmName = userPrefs.value.firmName,
                    customPromptText = defaultPrompt,
                    revisionNote = revisionNote.ifBlank { "Tingkatkan ketajaman analisis hukum dan perkuat dasar pasal." }
                )
                val (newVersion, updatedReport, newVersionEntity) = repository.saveNewVersion(
                    reportId = report.id,
                    konten = generated.konten,
                    sitasi = generated.sitasi,
                    promptDigunakan = generated.promptDigunakan,
                    catatanRevisi = revisionNote.ifBlank { "Regenerate AI" }
                )
                _activeReportDetail.value = updatedReport
                _aiGenState.value = AiGenState.Success(report.id, newVersion)
                emitMessage("Berhasil menyimpan versi v$newVersion")
                pushInBackground { repo ->
                    if (updatedReport != null) repo.pushReport(updatedReport, isNew = false)
                    repo.pushVersion(newVersionEntity, isNew = true)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Regenerate timed out", e)
                _aiGenState.value = AiGenState.Error("Waktu pembuatan revisi habis. Silakan coba lagi.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Regenerate failed", e)
                _aiGenState.value = AiGenState.Error(
                    e.localizedMessage ?: "Gagal membuat versi baru."
                )
            }
        }
    }

    fun startBatchReport(
        reportTypeIds: List<String>,
        praktisi: String,
        klien: String,
        pokok: String
    ) {
        val initial = reportTypeIds.map { id ->
            BatchItemUi(
                reportTypeId = id,
                nama = ReportCatalog.byId(id)?.nama ?: id
            )
        }
        _batchItems.value = initial
        _batchFinished.value = false
        pushScreen(SubScreen.BatchProgress)

        activeBatchJob?.cancel()
        activeBatchJob = viewModelScope.launch {
            val mutable = initial.toMutableList()
            for (i in mutable.indices) {
                val item = mutable[i]
                mutable[i] = item.copy(status = BatchStatus.RUNNING)
                _batchItems.value = mutable.toList()

                val type = ReportCatalog.byId(item.reportTypeId)
                if (type == null) {
                    mutable[i] = item.copy(status = BatchStatus.FAILED, error = "Tipe laporan tidak ditemukan")
                    _batchItems.value = mutable.toList()
                    continue
                }
                try {
                    val defaultPrompt = repository.getDefaultPromptForType(type.id)?.promptTeks
                    val values = mapOf(
                        "klien" to klien,
                        "pokok_sengketa" to pokok,
                        "permasalahan" to pokok,
                        "fakta" to pokok
                    )
                    val generated = aiService.generateReport(
                        type = type,
                        values = values,
                        praktisi = praktisi,
                        firmName = userPrefs.value.firmName,
                        customPromptText = defaultPrompt
                    )
                    val suffix = klien.ifBlank { "Batch" }
                    val (savedReport, savedVersion) = repository.saveNewReport(
                        reportTypeId = type.id,
                        judul = "${type.nama} — $suffix",
                        praktisi = praktisi,
                        konten = generated.konten,
                        sitasi = generated.sitasi,
                        klien = klien.ifBlank { null },
                        nomorPerkara = null,
                        promptDigunakan = generated.promptDigunakan,
                        catatanRevisi = "Batch Report (v1)"
                    )
                    pushInBackground { repo ->
                        repo.pushReport(savedReport, isNew = true)
                        repo.pushVersion(savedVersion, isNew = true)
                    }
                    mutable[i] = item.copy(status = BatchStatus.DONE, savedReportId = savedReport.id)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e(TAG, "Batch item ${item.reportTypeId} failed", e)
                    mutable[i] = item.copy(
                        status = BatchStatus.FAILED,
                        error = e.localizedMessage ?: "Gagal memproses"
                    )
                }
                _batchItems.value = mutable.toList()
            }
            _batchFinished.value = true
            val okCount = mutable.count { it.status == BatchStatus.DONE }
            emitMessage("Batch selesai: $okCount/${mutable.size} laporan tersimpan")
        }
    }

    fun toggleFavorite(report: LegalReportEntity) {
        viewModelScope.launch {
            val updated = repository.toggleFavorite(report)
            if (_activeReportDetail.value?.id == report.id) {
                _activeReportDetail.value = updated
            }
            emitMessage(if (updated.isFavorite) "Ditambahkan ke favorit" else "Dihapus dari favorit")
            pushInBackground { repo -> repo.pushReport(updated, isNew = false) }
        }
    }

    fun deleteReport(reportId: Long) {
        viewModelScope.launch {
            val deleted = repository.deleteReport(reportId)
            if (_activeReportDetail.value?.id == reportId) {
                _activeReportDetail.value = null
            }
            emitMessage("Laporan dihapus")
            if (deleted != null) {
                pushInBackground { repo -> repo.deleteReport(deleted.syncId) }
            }
        }
    }

    fun savePrompt(
        existingId: Long,
        reportTypeId: String,
        nama: String,
        firma: String,
        promptTeks: String,
        catatan: String,
        isDefault: Boolean
    ) {
        viewModelScope.launch {
            val saved = repository.savePrompt(
                ReportPromptEntity(
                    id = existingId,
                    reportTypeId = reportTypeId,
                    nama = nama.trim(),
                    firma = firma.trim().ifBlank { null },
                    promptTeks = promptTeks.trim(),
                    catatan = catatan.trim().ifBlank { null },
                    isDefault = isDefault,
                    createdAt = DateUtils.nowTimestamp()
                )
            )
            emitMessage("Prompt kustom disimpan")
            pushInBackground { repo -> repo.pushPrompt(saved, isNew = existingId == 0L) }
            popScreen()
        }
    }

    fun deletePrompt(promptId: Long) {
        viewModelScope.launch {
            val deleted = repository.deletePrompt(promptId)
            emitMessage("Prompt dihapus")
            if (deleted != null) {
                pushInBackground { repo -> repo.deletePrompt(deleted.syncId) }
            }
        }
    }

    fun addReminder(judul: String, deskripsi: String, triggerAtMillis: Long, waktuLabel: String) {
        viewModelScope.launch {
            val notifId = notifCounter.incrementAndGet().let { if (it <= 0) 1 else it }
            val scheduled = NotificationHelper.scheduleReminder(
                context = app,
                notificationId = notifId,
                title = judul.trim(),
                description = deskripsi.trim(),
                triggerAtMillis = triggerAtMillis
            )
            val saved = repository.saveReminder(
                ReminderEntity(
                    judul = judul.trim(),
                    deskripsi = deskripsi.trim().ifBlank { null },
                    tanggal = DateUtils.formatDateIso(triggerAtMillis),
                    waktu = waktuLabel,
                    triggerAtMillis = triggerAtMillis,
                    notificationId = notifId,
                    aktif = true,
                    createdAt = DateUtils.nowTimestamp()
                )
            )
            pushInBackground { repo -> repo.pushReminder(saved, isNew = true) }
            emitMessage(
                if (scheduled) "Pengingat sidang dijadwalkan"
                else "Pengingat tersimpan (waktu telah lewat)"
            )
        }
    }

    fun toggleReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            val nextActive = !reminder.aktif
            val updated = repository.setReminderActive(reminder.id, nextActive)
            if (nextActive && reminder.triggerAtMillis > System.currentTimeMillis()) {
                NotificationHelper.scheduleReminder(
                    context = app,
                    notificationId = reminder.notificationId,
                    title = reminder.judul,
                    description = reminder.deskripsi.orEmpty(),
                    triggerAtMillis = reminder.triggerAtMillis
                )
                emitMessage("Pengingat diaktifkan kembali")
            } else {
                NotificationHelper.cancelReminder(app, reminder.notificationId)
                emitMessage("Pengingat dinonaktifkan")
            }
            if (updated != null) {
                pushInBackground { repo -> repo.pushReminder(updated, isNew = false) }
            }
        }
    }

    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            NotificationHelper.cancelReminder(app, reminder.notificationId)
            val deleted = repository.deleteReminder(reminder.id)
            emitMessage("Pengingat dihapus")
            if (deleted != null) {
                pushInBackground { repo -> repo.deleteReminder(deleted.syncId) }
            }
        }
    }

    fun toggleFavoriteTemplate(templateId: String) {
        viewModelScope.launch {
            val isFav = favoriteTemplateIds.value.contains(templateId)
            val nowFav = repository.toggleFavoriteTemplate(templateId, isFav)
            emitMessage(if (nowFav) "Template difavoritkan" else "Template dihapus dari favorit")
            pushInBackground { repo -> repo.setFavoriteTemplate(templateId, nowFav) }
        }
    }

    fun exportBackup() {
        viewModelScope.launch {
            val result = BackupService.exportAndShareJsonBackup(
                context = app,
                repository = repository,
                firmName = userPrefs.value.firmName
            )
            result.onSuccess { fileName ->
                emitMessage("Backup siap dibagikan: $fileName")
            }.onFailure { err ->
                Log.e(TAG, "Backup failed", err)
                emitMessage("Gagal mengekspor backup: ${err.localizedMessage}")
            }
        }
    }

    fun shareReportPdf(report: LegalReportEntity) {
        val result = ReportShareService.shareReportPdf(
            context = app,
            report = report,
            firma = userPrefs.value.firmName
        )
        result.onFailure { err ->
            Log.e(TAG, "PDF export failed", err)
            emitMessage("Gagal membuat PDF: ${err.localizedMessage}")
        }
    }

    fun shareVersionPdf(
        reportJudul: String,
        praktisi: String,
        klien: String?,
        nomorPerkara: String?,
        version: ReportVersionEntity
    ) {
        val result = ReportShareService.exportAndSharePdf(
            context = app,
            judul = "$reportJudul v${version.versi}",
            praktisi = praktisi,
            klien = klien,
            nomorPerkara = nomorPerkara,
            tanggal = version.createdAt,
            versi = version.versi,
            konten = version.konten,
            sitasi = version.citationList(),
            firma = userPrefs.value.firmName
        )
        result.onFailure { err ->
            Log.e(TAG, "Version PDF export failed", err)
            emitMessage("Gagal membuat PDF versi: ${err.localizedMessage}")
        }
    }

    fun shareReportText(report: LegalReportEntity) {
        val result = ReportShareService.shareText(
            context = app,
            judul = report.judul,
            praktisi = report.praktisi,
            konten = report.konten,
            sitasi = report.citationList()
        )
        result.onFailure { err ->
            Log.e(TAG, "Text share failed", err)
            emitMessage("Tidak ada aplikasi untuk membagikan teks")
        }
    }

    fun saveTemplateDraftOffline(
        judul: String,
        konten: String,
        klien: String?,
        nomorPerkara: String?,
        sitasi: List<String>
    ) {
        viewModelScope.launch {
            val (savedReport, savedVersion) = repository.saveNewReport(
                reportTypeId = "template_draft",
                judul = judul,
                praktisi = userPrefs.value.defaultPraktisi,
                konten = konten,
                sitasi = sitasi,
                klien = klien,
                nomorPerkara = nomorPerkara,
                promptDigunakan = "Template Offline: $judul",
                catatanRevisi = "Draf template offline (v1)"
            )
            _activeReportDetail.value = savedReport
            emitMessage("Draf template tersimpan offline")
            pushInBackground { repo ->
                repo.pushReport(savedReport, isNew = true)
                repo.pushVersion(savedVersion, isNew = true)
            }
            val withoutDraft = _backStack.value.dropLastWhile { it is SubScreen.TemplateDraft }
            _backStack.value = withoutDraft + SubScreen.ReportDetail(savedReport.id)
        }
    }

    fun exportTemplatePdf(
        judul: String,
        konten: String,
        klien: String?,
        nomorPerkara: String?,
        sitasi: List<String>
    ) {
        val result = ReportShareService.exportAndSharePdf(
            context = app,
            judul = judul,
            praktisi = userPrefs.value.defaultPraktisi,
            klien = klien,
            nomorPerkara = nomorPerkara,
            tanggal = DateUtils.nowTimestamp(),
            versi = 1,
            konten = konten,
            sitasi = sitasi,
            firma = userPrefs.value.firmName
        )
        result.onFailure { err ->
            Log.e(TAG, "Template PDF export failed", err)
            emitMessage("Gagal membuat PDF: ${err.localizedMessage}")
        }
    }

    fun shareTemplateText(judul: String, konten: String) {
        val result = ReportShareService.shareText(
            context = app,
            judul = judul,
            praktisi = userPrefs.value.defaultPraktisi,
            konten = konten,
            sitasi = emptyList()
        )
        result.onFailure { err ->
            Log.e(TAG, "Template text share failed", err)
            emitMessage("Tidak ada aplikasi untuk membagikan teks")
        }
    }

    fun draftTemplateWithAi(
        template: LegalTemplateEntry,
        values: Map<String, String>,
        renderedBase: String
    ) {
        activeGenJob?.cancel()
        activeGenJob = viewModelScope.launch {
            _aiGenState.value = AiGenState.Loading("Menyusun ${template.judul} dengan AI...")
            try {
                val generated = aiService.draftFromTemplate(
                    templateTitle = template.judul,
                    templateCategory = template.kategori,
                    templateBaseText = renderedBase,
                    values = values,
                    firmName = userPrefs.value.firmName
                )
                val klien = values["pihak_1"]?.trim()?.takeIf { it.isNotBlank() }
                val nomor = values["nomor_surat"]?.trim()?.takeIf { it.isNotBlank() }
                val judul = if (klien != null) "${template.judul} — $klien" else template.judul
                val (savedReport, savedVersion) = repository.saveNewReport(
                    reportTypeId = "template_draft",
                    judul = judul,
                    praktisi = userPrefs.value.defaultPraktisi,
                    konten = generated.konten,
                    sitasi = generated.sitasi,
                    klien = klien,
                    nomorPerkara = nomor,
                    promptDigunakan = generated.promptDigunakan,
                    catatanRevisi = "Drafting AI dari template ${template.id} (v1)"
                )
                _activeReportDetail.value = savedReport
                _aiGenState.value = AiGenState.Success(savedReport.id, 1)
                emitMessage("Draf AI tersimpan ke Laporan (v1)")
                pushInBackground { repo ->
                    repo.pushReport(savedReport, isNew = true)
                    repo.pushVersion(savedVersion, isNew = true)
                }
                val withoutDraft = _backStack.value.dropLastWhile { it is SubScreen.TemplateDraft }
                _backStack.value = withoutDraft + SubScreen.ReportDetail(savedReport.id)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Template AI drafting timed out", e)
                _aiGenState.value = AiGenState.Error("Waktu penyusunan AI habis. Silakan coba lagi atau gunakan draf offline.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Template AI drafting failed", e)
                _aiGenState.value = AiGenState.Error(
                    e.localizedMessage ?: "Gagal menyusun dengan AI. Pastikan perangkat terhubung internet."
                )
            }
        }
    }

    fun preloadOfflineAssets() {
        val total = TemplateCatalog.totalCount +
            DictionaryCatalog.entries.size +
            YurisprudensiCatalog.entries.size +
            ReportCatalog.all.size
        emitMessage("Aset offline siap digunakan ($total entri terindeks) • by.wahyu")
    }
}
