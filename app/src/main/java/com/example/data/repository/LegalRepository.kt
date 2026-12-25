package com.example.data.repository

import com.example.data.local.FavoriteTemplateEntity
import com.example.data.local.LegalDao
import com.example.data.local.LegalReportEntity
import com.example.data.local.ReminderEntity
import com.example.data.local.ReportPromptEntity
import com.example.data.local.ReportVersionEntity
import com.example.data.local.newSyncId
import com.example.util.DateUtils
import kotlinx.coroutines.flow.Flow

class LegalRepository(private val dao: LegalDao) {
    val legalDao: LegalDao get() = dao

    // Reports
    val allReports: Flow<List<LegalReportEntity>> = dao.observeAllReports()

    suspend fun getReportById(id: Long): LegalReportEntity? = dao.getReportById(id)

    suspend fun getAllReportsOnce(): List<LegalReportEntity> = dao.getAllReportsOnce()

    suspend fun saveNewReport(
        reportTypeId: String,
        judul: String,
        praktisi: String,
        konten: String,
        sitasi: List<String>,
        klien: String?,
        nomorPerkara: String?,
        promptDigunakan: String? = null,
        catatanRevisi: String? = "Versi awal"
    ): Pair<LegalReportEntity, ReportVersionEntity> {
        val now = DateUtils.nowTimestamp()
        val sitasiStr = sitasi.joinToString("|")
        val reportSyncId = newSyncId()
        val versionSyncId = newSyncId()
        val reportEntity = LegalReportEntity(
            syncId = reportSyncId,
            reportTypeId = reportTypeId,
            judul = judul,
            praktisi = praktisi,
            konten = konten,
            sitasi = sitasiStr,
            klien = klien?.takeIf { it.isNotBlank() },
            nomorPerkara = nomorPerkara?.takeIf { it.isNotBlank() },
            createdAt = now,
            status = "FINAL",
            isFavorite = false,
            currentVersion = 1
        )
        val reportId = dao.insertReport(reportEntity)
        val versionEntity = ReportVersionEntity(
            syncId = versionSyncId,
            reportSyncId = reportSyncId,
            reportId = reportId,
            versi = 1,
            konten = konten,
            sitasi = sitasiStr,
            promptDigunakan = promptDigunakan,
            catatanRevisi = catatanRevisi,
            createdAt = now
        )
        val versionId = dao.insertVersion(versionEntity)
        return reportEntity.copy(id = reportId) to versionEntity.copy(id = versionId)
    }

    suspend fun saveNewVersion(
        reportId: Long,
        konten: String,
        sitasi: List<String>,
        promptDigunakan: String? = null,
        catatanRevisi: String? = null
    ): Triple<Int, LegalReportEntity?, ReportVersionEntity> {
        val parentReport = dao.getReportById(reportId)
        val reportSyncId = parentReport?.syncId ?: "local_r_$reportId"
        val existing = dao.getVersionsForReportOnce(reportId)
        val nextVersion = (existing.maxOfOrNull { it.versi } ?: 0) + 1
        val now = DateUtils.nowTimestamp()
        val sitasiStr = sitasi.joinToString("|")
        val versionEntity = ReportVersionEntity(
            syncId = newSyncId(),
            reportSyncId = reportSyncId,
            reportId = reportId,
            versi = nextVersion,
            konten = konten,
            sitasi = sitasiStr,
            promptDigunakan = promptDigunakan,
            catatanRevisi = catatanRevisi?.takeIf { it.isNotBlank() } ?: "Revisi v$nextVersion",
            createdAt = now
        )
        val versionId = dao.insertVersion(versionEntity)
        dao.updateReportContentAndVersion(reportId, konten, sitasiStr, nextVersion)
        val updatedReport = dao.getReportById(reportId)
        return Triple(nextVersion, updatedReport, versionEntity.copy(id = versionId))
    }

    suspend fun toggleFavorite(report: LegalReportEntity): LegalReportEntity {
        val next = !report.isFavorite
        dao.setReportFavorite(report.id, next)
        return report.copy(isFavorite = next)
    }

    suspend fun deleteReport(reportId: Long): LegalReportEntity? {
        val existing = dao.getReportById(reportId)
        dao.deleteVersionsForReport(reportId)
        dao.deleteReport(reportId)
        return existing
    }

    // Versions
    fun observeVersionsForReport(reportId: Long): Flow<List<ReportVersionEntity>> =
        dao.observeVersionsForReport(reportId)

    suspend fun getAllVersionsOnce(): List<ReportVersionEntity> = dao.getAllVersionsOnce()

    // Prompts
    val allPrompts: Flow<List<ReportPromptEntity>> = dao.observeAllPrompts()

    fun observePromptsByType(typeId: String): Flow<List<ReportPromptEntity>> =
        dao.observePromptsByType(typeId)

    suspend fun getDefaultPromptForType(typeId: String): ReportPromptEntity? =
        dao.getDefaultPromptForType(typeId)

    suspend fun getPromptById(id: Long): ReportPromptEntity? = dao.getPromptById(id)

    suspend fun getAllPromptsOnce(): List<ReportPromptEntity> = dao.getAllPromptsOnce()

    suspend fun savePrompt(prompt: ReportPromptEntity): ReportPromptEntity {
        if (prompt.isDefault) {
            dao.clearDefaultPromptsForType(prompt.reportTypeId)
        }
        return if (prompt.id == 0L) {
            val saved = prompt.copy(syncId = prompt.syncId.ifBlank { newSyncId() })
            val id = dao.insertPrompt(saved)
            saved.copy(id = id)
        } else {
            val existing = dao.getPromptById(prompt.id)
            val saved = prompt.copy(syncId = existing?.syncId ?: prompt.syncId.ifBlank { newSyncId() })
            dao.updatePrompt(saved)
            saved
        }
    }

    suspend fun deletePrompt(id: Long): ReportPromptEntity? {
        val existing = dao.getPromptById(id)
        dao.deletePrompt(id)
        return existing
    }

    // Reminders
    val allReminders: Flow<List<ReminderEntity>> = dao.observeAllReminders()

    suspend fun getAllRemindersOnce(): List<ReminderEntity> = dao.getAllRemindersOnce()

    suspend fun getActiveRemindersOnce(): List<ReminderEntity> = dao.getActiveRemindersOnce()

    suspend fun getReminderById(id: Long): ReminderEntity? = dao.getReminderById(id)

    suspend fun saveReminder(reminder: ReminderEntity): ReminderEntity {
        val saved = reminder.copy(syncId = reminder.syncId.ifBlank { newSyncId() })
        val id = dao.insertReminder(saved)
        return saved.copy(id = id)
    }

    suspend fun setReminderActive(id: Long, active: Boolean): ReminderEntity? {
        dao.setReminderActive(id, active)
        return dao.getReminderById(id)
    }

    suspend fun deleteReminder(id: Long): ReminderEntity? {
        val existing = dao.getReminderById(id)
        dao.deleteReminder(id)
        return existing
    }

    // Favorite Templates
    val favoriteTemplateIds: Flow<List<String>> = dao.observeFavoriteTemplateIds()

    suspend fun getAllFavoriteTemplatesOnce(): List<FavoriteTemplateEntity> =
        dao.getAllFavoriteTemplatesOnce()

    suspend fun toggleFavoriteTemplate(templateId: String, currentlyFavorite: Boolean): Boolean {
        return if (currentlyFavorite) {
            dao.deleteFavoriteTemplate(templateId)
            false
        } else {
            dao.insertFavoriteTemplate(
                FavoriteTemplateEntity(
                    templateId = templateId,
                    addedAt = DateUtils.nowTimestamp()
                )
            )
            true
        }
    }
}
