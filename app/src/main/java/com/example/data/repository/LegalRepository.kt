package com.example.data.repository

import com.example.data.local.FavoriteTemplateEntity
import com.example.data.local.LegalDao
import com.example.data.local.LegalReportEntity
import com.example.data.local.ReminderEntity
import com.example.data.local.ReportPromptEntity
import com.example.data.local.ReportVersionEntity
import com.example.util.DateUtils
import kotlinx.coroutines.flow.Flow

class LegalRepository(private val dao: LegalDao) {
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
    ): Long {
        val now = DateUtils.nowTimestamp()
        val sitasiStr = sitasi.joinToString("|")
        val reportId = dao.insertReport(
            LegalReportEntity(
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
        )
        dao.insertVersion(
            ReportVersionEntity(
                reportId = reportId,
                versi = 1,
                konten = konten,
                sitasi = sitasiStr,
                promptDigunakan = promptDigunakan,
                catatanRevisi = catatanRevisi,
                createdAt = now
            )
        )
        return reportId
    }

    suspend fun saveNewVersion(
        reportId: Long,
        konten: String,
        sitasi: List<String>,
        promptDigunakan: String? = null,
        catatanRevisi: String? = null
    ): Int {
        val existing = dao.getVersionsForReportOnce(reportId)
        val nextVersion = (existing.maxOfOrNull { it.versi } ?: 0) + 1
        val now = DateUtils.nowTimestamp()
        val sitasiStr = sitasi.joinToString("|")
        dao.insertVersion(
            ReportVersionEntity(
                reportId = reportId,
                versi = nextVersion,
                konten = konten,
                sitasi = sitasiStr,
                promptDigunakan = promptDigunakan,
                catatanRevisi = catatanRevisi?.takeIf { it.isNotBlank() } ?: "Revisi v$nextVersion",
                createdAt = now
            )
        )
        dao.updateReportContentAndVersion(reportId, konten, sitasiStr, nextVersion)
        return nextVersion
    }

    suspend fun toggleFavorite(report: LegalReportEntity) {
        dao.setReportFavorite(report.id, !report.isFavorite)
    }

    suspend fun deleteReport(reportId: Long) {
        dao.deleteVersionsForReport(reportId)
        dao.deleteReport(reportId)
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

    suspend fun getAllPromptsOnce(): List<ReportPromptEntity> = dao.getAllPromptsOnce()

    suspend fun savePrompt(prompt: ReportPromptEntity): Long {
        if (prompt.isDefault) {
            dao.clearDefaultPromptsForType(prompt.reportTypeId)
        }
        return if (prompt.id == 0L) {
            dao.insertPrompt(prompt)
        } else {
            dao.updatePrompt(prompt)
            prompt.id
        }
    }

    suspend fun deletePrompt(id: Long) = dao.deletePrompt(id)

    // Reminders
    val allReminders: Flow<List<ReminderEntity>> = dao.observeAllReminders()

    suspend fun getAllRemindersOnce(): List<ReminderEntity> = dao.getAllRemindersOnce()

    suspend fun getActiveRemindersOnce(): List<ReminderEntity> = dao.getActiveRemindersOnce()

    suspend fun saveReminder(reminder: ReminderEntity): Long = dao.insertReminder(reminder)

    suspend fun setReminderActive(id: Long, active: Boolean) = dao.setReminderActive(id, active)

    suspend fun deleteReminder(id: Long) = dao.deleteReminder(id)

    // Favorite Templates
    val favoriteTemplateIds: Flow<List<String>> = dao.observeFavoriteTemplateIds()

    suspend fun getAllFavoriteTemplatesOnce(): List<FavoriteTemplateEntity> =
        dao.getAllFavoriteTemplatesOnce()

    suspend fun toggleFavoriteTemplate(templateId: String, currentlyFavorite: Boolean) {
        if (currentlyFavorite) {
            dao.deleteFavoriteTemplate(templateId)
        } else {
            dao.insertFavoriteTemplate(
                FavoriteTemplateEntity(
                    templateId = templateId,
                    addedAt = DateUtils.nowTimestamp()
                )
            )
        }
    }
}
