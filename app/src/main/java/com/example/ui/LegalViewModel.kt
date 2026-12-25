package com.example.ui

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.LegalAiService
import com.example.data.catalog.DictionaryCatalog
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
import com.example.data.repository.LegalRepository
import com.example.export.BackupService
import com.example.export.ReportShareService
import com.example.notifications.NotificationHelper
import com.example.util.DateUtils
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
}

sealed interface AiGenState {
    data object Idle : AiGenState
    data class Loading(val message: String) : AiGenState
    data class Success(val reportId: Long, val version: Int) : AiGenState
    data class Error(val message: String) : AiGenState
}

enum class BatchStatus { PENDING, RUNNING, DONE, FAILED }

data class BatchItemUi(
    val reportTypeId: String,
    val nama: String,
    val status: BatchStatus = BatchStatus.PENDING,
    val savedReportId: Long? = null,
    val error: String? = null
)

class LegalViewModel(application: Application) : AndroidViewModel(application) {
    private val db = LegalDatabase.getInstance(application)
    private val repository = LegalRepository(db.legalDao())
    private val prefsRepo = UserPreferencesRepository(application)
    private val aiService = LegalAiService()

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
    private val notifCounter = AtomicInteger((System.currentTimeMillis() % 100_000L).toInt())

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
            if (popped is SubScreen.CreateReport && activeGenJob?.isActive == true) {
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
        }
    }

    fun setDefaultPraktisi(id: String) {
        viewModelScope.launch { prefsRepo.setDefaultPraktisi(id) }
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
                val reportId = repository.saveNewReport(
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
                val saved = repository.getReportById(reportId)
                _activeReportDetail.value = saved
                _aiGenState.value = AiGenState.Success(reportId, 1)
                emitMessage("Laporan tersimpan (versi 1)")
                // Replace CreateReport with ReportDetail so back returns to previous hub
                val withoutCreate = _backStack.value.dropLastWhile { it is SubScreen.CreateReport }
                _backStack.value = withoutCreate + SubScreen.ReportDetail(reportId)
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
        val type = ReportCatalog.byId(report.reportTypeId)
        if (type == null) {
            emitMessage("Jenis laporan tidak ditemukan.")
            return
        }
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
                val newVersion = repository.saveNewVersion(
                    reportId = report.id,
                    konten = generated.konten,
                    sitasi = generated.sitasi,
                    promptDigunakan = generated.promptDigunakan,
                    catatanRevisi = revisionNote.ifBlank { "Regenerate AI" }
                )
                _activeReportDetail.value = repository.getReportById(report.id)
                _aiGenState.value = AiGenState.Success(report.id, newVersion)
                emitMessage("Berhasil menyimpan versi v$newVersion")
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
                    val reportId = repository.saveNewReport(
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
                    mutable[i] = item.copy(status = BatchStatus.DONE, savedReportId = reportId)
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
            repository.toggleFavorite(report)
            if (_activeReportDetail.value?.id == report.id) {
                _activeReportDetail.value = report.copy(isFavorite = !report.isFavorite)
            }
            emitMessage(if (report.isFavorite) "Dihapus dari favorit" else "Ditambahkan ke favorit")
        }
    }

    fun deleteReport(reportId: Long) {
        viewModelScope.launch {
            repository.deleteReport(reportId)
            if (_activeReportDetail.value?.id == reportId) {
                _activeReportDetail.value = null
            }
            emitMessage("Laporan dihapus")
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
            repository.savePrompt(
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
            popScreen()
        }
    }

    fun deletePrompt(promptId: Long) {
        viewModelScope.launch {
            repository.deletePrompt(promptId)
            emitMessage("Prompt dihapus")
        }
    }

    fun addReminder(judul: String, deskripsi: String, triggerAtMillis: Long, waktuLabel: String) {
        viewModelScope.launch {
            val ctx = getApplication<Application>()
            val notifId = notifCounter.incrementAndGet().let { if (it <= 0) 1 else it }
            val scheduled = NotificationHelper.scheduleReminder(
                context = ctx,
                notificationId = notifId,
                title = judul.trim(),
                description = deskripsi.trim(),
                triggerAtMillis = triggerAtMillis
            )
            repository.saveReminder(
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
            emitMessage(
                if (scheduled) "Pengingat sidang dijadwalkan"
                else "Pengingat tersimpan (waktu telah lewat)"
            )
        }
    }

    fun toggleReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            val ctx = getApplication<Application>()
            val nextActive = !reminder.aktif
            repository.setReminderActive(reminder.id, nextActive)
            if (nextActive && reminder.triggerAtMillis > System.currentTimeMillis()) {
                NotificationHelper.scheduleReminder(
                    context = ctx,
                    notificationId = reminder.notificationId,
                    title = reminder.judul,
                    description = reminder.deskripsi.orEmpty(),
                    triggerAtMillis = reminder.triggerAtMillis
                )
                emitMessage("Pengingat diaktifkan kembali")
            } else {
                NotificationHelper.cancelReminder(ctx, reminder.notificationId)
                emitMessage("Pengingat dinonaktifkan")
            }
        }
    }

    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            NotificationHelper.cancelReminder(getApplication(), reminder.notificationId)
            repository.deleteReminder(reminder.id)
            emitMessage("Pengingat dihapus")
        }
    }

    fun toggleFavoriteTemplate(templateId: String) {
        viewModelScope.launch {
            val isFav = favoriteTemplateIds.value.contains(templateId)
            repository.toggleFavoriteTemplate(templateId, isFav)
            emitMessage(if (isFav) "Template dihapus dari favorit" else "Template difavoritkan")
        }
    }

    fun exportBackup() {
        viewModelScope.launch {
            val result = BackupService.exportAndShareJsonBackup(
                context = getApplication(),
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
            context = getApplication(),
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
            context = getApplication(),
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
            context = getApplication(),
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

    fun preloadOfflineAssets() {
        val total = TemplateCatalog.entries.size +
            DictionaryCatalog.entries.size +
            YurisprudensiCatalog.entries.size +
            ReportCatalog.all.size
        emitMessage("Aset offline siap digunakan ($total entri terindeks) • by.wahyu")
    }
}
