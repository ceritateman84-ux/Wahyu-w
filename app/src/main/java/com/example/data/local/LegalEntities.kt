package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

fun newSyncId(): String = UUID.randomUUID().toString()

@Entity(tableName = "legal_reports")
data class LegalReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "sync_id") val syncId: String = newSyncId(),
    @ColumnInfo(name = "report_type_id") val reportTypeId: String,
    val judul: String,
    val praktisi: String,
    val konten: String,
    val sitasi: String, // pipe-delimited citations
    val klien: String? = null,
    @ColumnInfo(name = "nomor_perkara") val nomorPerkara: String? = null,
    @ColumnInfo(name = "created_at") val createdAt: String,
    val status: String = "FINAL",
    @ColumnInfo(name = "is_favorite") val isFavorite: Boolean = false,
    @ColumnInfo(name = "current_version") val currentVersion: Int = 1
) {
    fun citationList(): List<String> =
        sitasi.split("|").map { it.trim() }.filter { it.isNotEmpty() }
}

@Entity(tableName = "report_versions")
data class ReportVersionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "sync_id") val syncId: String = newSyncId(),
    @ColumnInfo(name = "report_sync_id") val reportSyncId: String = "",
    @ColumnInfo(name = "report_id") val reportId: Long,
    val versi: Int,
    val konten: String,
    val sitasi: String, // pipe-delimited citations
    @ColumnInfo(name = "prompt_digunakan") val promptDigunakan: String? = null,
    @ColumnInfo(name = "catatan_revisi") val catatanRevisi: String? = null,
    @ColumnInfo(name = "created_at") val createdAt: String
) {
    fun citationList(): List<String> =
        sitasi.split("|").map { it.trim() }.filter { it.isNotEmpty() }
}

@Entity(tableName = "report_prompts")
data class ReportPromptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "sync_id") val syncId: String = newSyncId(),
    @ColumnInfo(name = "report_type_id") val reportTypeId: String,
    val nama: String,
    val firma: String? = null,
    @ColumnInfo(name = "prompt_teks") val promptTeks: String,
    val catatan: String? = null,
    @ColumnInfo(name = "is_default") val isDefault: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: String
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "sync_id") val syncId: String = newSyncId(),
    val judul: String,
    val deskripsi: String? = null,
    val tanggal: String,
    val waktu: String,
    @ColumnInfo(name = "trigger_at_millis") val triggerAtMillis: Long,
    @ColumnInfo(name = "perkara_id") val perkaraId: Long? = null,
    @ColumnInfo(name = "notification_id") val notificationId: Int,
    val aktif: Boolean = true,
    @ColumnInfo(name = "created_at") val createdAt: String
)

@Entity(tableName = "favorite_templates")
data class FavoriteTemplateEntity(
    @PrimaryKey @ColumnInfo(name = "template_id") val templateId: String,
    @ColumnInfo(name = "added_at") val addedAt: String
)
