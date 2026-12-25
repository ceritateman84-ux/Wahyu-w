package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LegalDao {
    // Reports
    @Query("SELECT * FROM legal_reports ORDER BY id DESC")
    fun observeAllReports(): Flow<List<LegalReportEntity>>

    @Query("SELECT * FROM legal_reports ORDER BY id DESC")
    suspend fun getAllReportsOnce(): List<LegalReportEntity>

    @Query("SELECT * FROM legal_reports WHERE id = :id LIMIT 1")
    suspend fun getReportById(id: Long): LegalReportEntity?

    @Query("SELECT * FROM legal_reports WHERE sync_id = :syncId LIMIT 1")
    suspend fun getReportBySyncId(syncId: String): LegalReportEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: LegalReportEntity): Long

    @Update
    suspend fun updateReport(report: LegalReportEntity)

    @Query("UPDATE legal_reports SET is_favorite = :favorite WHERE id = :id")
    suspend fun setReportFavorite(id: Long, favorite: Boolean)

    @Query("UPDATE legal_reports SET konten = :konten, sitasi = :sitasi, current_version = :version WHERE id = :id")
    suspend fun updateReportContentAndVersion(id: Long, konten: String, sitasi: String, version: Int)

    @Query("DELETE FROM legal_reports WHERE id = :id")
    suspend fun deleteReport(id: Long)

    // Versions
    @Query("SELECT * FROM report_versions WHERE report_id = :reportId ORDER BY versi DESC")
    fun observeVersionsForReport(reportId: Long): Flow<List<ReportVersionEntity>>

    @Query("SELECT * FROM report_versions WHERE report_id = :reportId ORDER BY versi DESC")
    suspend fun getVersionsForReportOnce(reportId: Long): List<ReportVersionEntity>

    @Query("SELECT * FROM report_versions WHERE sync_id = :syncId LIMIT 1")
    suspend fun getVersionBySyncId(syncId: String): ReportVersionEntity?

    @Query("SELECT * FROM report_versions ORDER BY id DESC")
    suspend fun getAllVersionsOnce(): List<ReportVersionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVersion(version: ReportVersionEntity): Long

    @Update
    suspend fun updateVersion(version: ReportVersionEntity)

    @Query("DELETE FROM report_versions WHERE report_id = :reportId")
    suspend fun deleteVersionsForReport(reportId: Long)

    // Prompts
    @Query("SELECT * FROM report_prompts ORDER BY is_default DESC, id DESC")
    fun observeAllPrompts(): Flow<List<ReportPromptEntity>>

    @Query("SELECT * FROM report_prompts WHERE report_type_id = :typeId ORDER BY is_default DESC, id DESC")
    fun observePromptsByType(typeId: String): Flow<List<ReportPromptEntity>>

    @Query("SELECT * FROM report_prompts WHERE report_type_id = :typeId AND is_default = 1 LIMIT 1")
    suspend fun getDefaultPromptForType(typeId: String): ReportPromptEntity?

    @Query("SELECT * FROM report_prompts WHERE id = :id LIMIT 1")
    suspend fun getPromptById(id: Long): ReportPromptEntity?

    @Query("SELECT * FROM report_prompts WHERE sync_id = :syncId LIMIT 1")
    suspend fun getPromptBySyncId(syncId: String): ReportPromptEntity?

    @Query("SELECT * FROM report_prompts ORDER BY id DESC")
    suspend fun getAllPromptsOnce(): List<ReportPromptEntity>

    @Query("UPDATE report_prompts SET is_default = 0 WHERE report_type_id = :typeId")
    suspend fun clearDefaultPromptsForType(typeId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrompt(prompt: ReportPromptEntity): Long

    @Update
    suspend fun updatePrompt(prompt: ReportPromptEntity)

    @Query("DELETE FROM report_prompts WHERE id = :id")
    suspend fun deletePrompt(id: Long)

    // Reminders
    @Query("SELECT * FROM reminders ORDER BY trigger_at_millis ASC")
    fun observeAllReminders(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE aktif = 1 ORDER BY trigger_at_millis ASC")
    suspend fun getActiveRemindersOnce(): List<ReminderEntity>

    @Query("SELECT * FROM reminders WHERE id = :id LIMIT 1")
    suspend fun getReminderById(id: Long): ReminderEntity?

    @Query("SELECT * FROM reminders WHERE sync_id = :syncId LIMIT 1")
    suspend fun getReminderBySyncId(syncId: String): ReminderEntity?

    @Query("SELECT * FROM reminders ORDER BY trigger_at_millis ASC")
    suspend fun getAllRemindersOnce(): List<ReminderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity): Long

    @Update
    suspend fun updateReminder(reminder: ReminderEntity)

    @Query("UPDATE reminders SET aktif = :aktif WHERE id = :id")
    suspend fun setReminderActive(id: Long, aktif: Boolean)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteReminder(id: Long)

    // Favorite Templates
    @Query("SELECT template_id FROM favorite_templates")
    fun observeFavoriteTemplateIds(): Flow<List<String>>

    @Query("SELECT * FROM favorite_templates")
    suspend fun getAllFavoriteTemplatesOnce(): List<FavoriteTemplateEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavoriteTemplate(entity: FavoriteTemplateEntity)

    @Query("DELETE FROM favorite_templates WHERE template_id = :templateId")
    suspend fun deleteFavoriteTemplate(templateId: String)
}
