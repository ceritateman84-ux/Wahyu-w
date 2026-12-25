package com.example.export

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.data.repository.LegalRepository
import com.example.util.DateUtils
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object BackupService {
    suspend fun exportAndShareJsonBackup(
        context: Context,
        repository: LegalRepository,
        firmName: String
    ): Result<String> = runCatching {
        val reports = repository.getAllReportsOnce()
        val versions = repository.getAllVersionsOnce()
        val prompts = repository.getAllPromptsOnce()
        val reminders = repository.getAllRemindersOnce()
        val favTemplates = repository.getAllFavoriteTemplatesOnce()

        val root = JSONObject().apply {
            put("app", "Legal Assistant")
            put("version", "7.0.0")
            put("author", "by.wahyu")
            put("firma", firmName)
            put("exported_at", DateUtils.nowTimestamp())

            put("legal_reports", JSONArray().apply {
                reports.forEach { r ->
                    put(JSONObject().apply {
                        put("id", r.id)
                        put("report_type_id", r.reportTypeId)
                        put("judul", r.judul)
                        put("praktisi", r.praktisi)
                        put("konten", r.konten)
                        put("sitasi", r.sitasi)
                        put("klien", r.klien)
                        put("nomor_perkara", r.nomorPerkara)
                        put("created_at", r.createdAt)
                        put("status", r.status)
                        put("is_favorite", r.isFavorite)
                        put("current_version", r.currentVersion)
                    })
                }
            })

            put("report_versions", JSONArray().apply {
                versions.forEach { v ->
                    put(JSONObject().apply {
                        put("id", v.id)
                        put("report_id", v.reportId)
                        put("versi", v.versi)
                        put("konten", v.konten)
                        put("sitasi", v.sitasi)
                        put("prompt_digunakan", v.promptDigunakan)
                        put("catatan_revisi", v.catatanRevisi)
                        put("created_at", v.createdAt)
                    })
                }
            })

            put("report_prompts", JSONArray().apply {
                prompts.forEach { p ->
                    put(JSONObject().apply {
                        put("id", p.id)
                        put("report_type_id", p.reportTypeId)
                        put("nama", p.nama)
                        put("firma", p.firma)
                        put("prompt_teks", p.promptTeks)
                        put("catatan", p.catatan)
                        put("is_default", p.isDefault)
                        put("created_at", p.createdAt)
                    })
                }
            })

            put("reminders", JSONArray().apply {
                reminders.forEach { m ->
                    put(JSONObject().apply {
                        put("id", m.id)
                        put("judul", m.judul)
                        put("deskripsi", m.deskripsi)
                        put("tanggal", m.tanggal)
                        put("waktu", m.waktu)
                        put("notification_id", m.notificationId)
                        put("aktif", m.aktif)
                        put("created_at", m.createdAt)
                    })
                }
            })

            put("favorite_templates", JSONArray().apply {
                favTemplates.forEach { f ->
                    put(JSONObject().apply {
                        put("template_id", f.templateId)
                        put("added_at", f.addedAt)
                    })
                }
            })
        }

        val backupsDir = File(context.cacheDir, "backups").apply { mkdirs() }
        val fileName = "legal_assistant_backup_${DateUtils.formatFileTimestamp()}.json"
        val backupFile = File(backupsDir, fileName)
        backupFile.writeText(root.toString(2))

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            backupFile
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Backup Legal Assistant by.wahyu ($fileName)")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, "Ekspor Backup JSON").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
        fileName
    }
}
