package com.example.data.remote

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.R
import com.example.data.local.FavoriteTemplateEntity
import com.example.data.local.LegalDao
import com.example.data.local.LegalReportEntity
import com.example.data.local.ReminderEntity
import com.example.data.local.ReportPromptEntity
import com.example.data.local.ReportVersionEntity
import com.example.util.DateUtils
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.firestoreSettings
import com.google.firebase.firestore.persistentCacheSettings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

data class SyncSummary(
    val uploadedCount: Int = 0,
    val downloadedCount: Int = 0,
    val offlineQueued: Boolean = false
)

class CloudSyncRepository(
    private val context: Context,
    private val db: FirebaseFirestore
) {
    constructor(context: Context) : this(
        context = context.applicationContext,
        db = createConfiguredFirestore(context.applicationContext)
    )

    private val auth = Firebase.auth

    companion object {
        private val VALID_PRAKTISI = setOf("advokat", "notaris", "corporate", "akademisi")
        private val VALID_ID_REGEX = Regex("^[a-zA-Z0-9_\\-]{1,128}$")

        fun createConfiguredFirestore(context: Context): FirebaseFirestore {
            val databaseId = context.getString(R.string.firestore_database_id)
            val instance = FirebaseFirestore.getInstance(databaseId)
            runCatching {
                instance.firestoreSettings = firestoreSettings {
                    setLocalCacheSettings(persistentCacheSettings {})
                }
            }
            return instance
        }
    }

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Pengguna harus masuk dengan Google terlebih dahulu.")
        }
        return uid
    }

    fun isOnline(): Boolean {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    private fun safePraktisi(value: String): String =
        if (value in VALID_PRAKTISI) value else "advokat"

    private fun safeStatus(value: String): String =
        if (value == "DRAFT") "DRAFT" else "FINAL"

    private fun safeId(raw: String, fallbackPrefix: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        return if (cleaned.matches(VALID_ID_REGEX)) cleaned else "${fallbackPrefix}_${System.currentTimeMillis()}"
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)
    private fun reportsCol(uid: String) = userDoc(uid).collection("reports")
    private fun versionsCol(uid: String) = userDoc(uid).collection("versions")
    private fun promptsCol(uid: String) = userDoc(uid).collection("prompts")
    private fun remindersCol(uid: String) = userDoc(uid).collection("reminders")
    private fun favoritesCol(uid: String) = userDoc(uid).collection("favorite_templates")

    suspend fun upsertUserProfile(
        user: FirebaseUser,
        firmName: String,
        defaultPraktisi: String
    ): Result<Unit> {
        var docPath = "users/${user.uid}"
        return try {
            val uid = requireUserId()
            val ref = userDoc(uid)
            docPath = ref.path
            val displayName = (user.displayName?.trim().takeIf { !it.isNullOrBlank() }
                ?: user.email?.substringBefore("@")
                ?: "Praktisi Hukum").take(120)
            val email = (user.email?.trim().takeIf { !it.isNullOrBlank() }
                ?: "unknown@example.com").take(200)
            val cleanFirm = firmName.trim().ifEmpty { "Legal Assistant" }.take(120)
            val cleanPraktisi = safePraktisi(defaultPraktisi)
            val photoUrl = user.photoUrl?.toString()?.take(500)

            val updatePayload = mutableMapOf<String, Any?>(
                "displayName" to displayName,
                "email" to email,
                "photoUrl" to photoUrl,
                "firmName" to cleanFirm,
                "defaultPraktisi" to cleanPraktisi,
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            val createPayload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "displayName" to displayName,
                "email" to email,
                "photoUrl" to photoUrl,
                "firmName" to cleanFirm,
                "defaultPraktisi" to cleanPraktisi,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            if (!isOnline()) {
                // Queue safely without blocking offline UX
                ref.set(createPayload)
                return Result.success(Unit)
            }

            withTimeoutOrNull(8_000L) {
                try {
                    ref.update(updatePayload).await()
                } catch (e: FirebaseFirestoreException) {
                    if (e.code == FirebaseFirestoreException.Code.NOT_FOUND) {
                        ref.set(createPayload).await()
                    } else throw e
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun pushReport(report: LegalReportEntity, isNew: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/reports/${report.syncId}"
        return try {
            val uid = requireUserId()
            val sid = safeId(report.syncId, "rpt")
            val ref = reportsCol(uid).document(sid)
            docPath = ref.path

            val updatePayload = mutableMapOf<String, Any?>(
                "reportTypeId" to report.reportTypeId.take(80).ifBlank { "legal_opinion" },
                "judul" to report.judul.take(300).ifBlank { "Laporan Hukum" },
                "praktisi" to safePraktisi(report.praktisi),
                "konten" to report.konten.take(200_000),
                "sitasi" to report.sitasi.take(10_000),
                "klien" to report.klien?.take(200),
                "nomorPerkara" to report.nomorPerkara?.take(120),
                "status" to safeStatus(report.status),
                "favorite" to report.isFavorite,
                "currentVersion" to report.currentVersion.coerceIn(1, 10_000).toLong(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            val createPayload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "syncId" to sid,
                "reportTypeId" to report.reportTypeId.take(80).ifBlank { "legal_opinion" },
                "judul" to report.judul.take(300).ifBlank { "Laporan Hukum" },
                "praktisi" to safePraktisi(report.praktisi),
                "konten" to report.konten.take(200_000),
                "sitasi" to report.sitasi.take(10_000),
                "klien" to report.klien?.take(200),
                "nomorPerkara" to report.nomorPerkara?.take(120),
                "createdAtLocal" to report.createdAt.ifBlank { DateUtils.nowTimestamp() }.take(60),
                "status" to safeStatus(report.status),
                "favorite" to report.isFavorite,
                "currentVersion" to report.currentVersion.coerceIn(1, 10_000).toLong(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            if (!isOnline()) {
                if (isNew) ref.set(createPayload) else ref.update(updatePayload)
                return Result.success(Unit)
            }

            withTimeoutOrNull(8_000L) {
                if (isNew) {
                    ref.set(createPayload).await()
                } else {
                    try {
                        ref.update(updatePayload).await()
                    } catch (e: FirebaseFirestoreException) {
                        if (e.code == FirebaseFirestoreException.Code.NOT_FOUND) {
                            ref.set(createPayload).await()
                        } else throw e
                    }
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteReport(syncId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/reports/$syncId"
        return try {
            val uid = requireUserId()
            val sid = safeId(syncId, "rpt")
            val ref = reportsCol(uid).document(sid)
            docPath = ref.path
            if (!isOnline()) {
                ref.delete()
                return Result.success(Unit)
            }
            withTimeoutOrNull(8_000L) {
                ref.delete().await()
                // Also delete matching versions
                val vers = versionsCol(uid).whereEqualTo("reportSyncId", sid).get().await()
                vers.documents.forEach { it.reference.delete().await() }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun pushVersion(version: ReportVersionEntity, isNew: Boolean = true): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/versions/${version.syncId}"
        return try {
            val uid = requireUserId()
            val sid = safeId(version.syncId, "ver")
            val rsid = safeId(version.reportSyncId.ifBlank { "local_r_${version.reportId}" }, "rpt")
            val ref = versionsCol(uid).document(sid)
            docPath = ref.path

            val createPayload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "syncId" to sid,
                "reportSyncId" to rsid,
                "versi" to version.versi.coerceIn(1, 10_000).toLong(),
                "konten" to version.konten.take(200_000),
                "sitasi" to version.sitasi.take(10_000),
                "promptDigunakan" to version.promptDigunakan?.take(10_000),
                "catatanRevisi" to version.catatanRevisi?.take(500),
                "createdAtLocal" to version.createdAt.ifBlank { DateUtils.nowTimestamp() }.take(60),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            val updatePayload = mutableMapOf<String, Any?>(
                "versi" to version.versi.coerceIn(1, 10_000).toLong(),
                "konten" to version.konten.take(200_000),
                "sitasi" to version.sitasi.take(10_000),
                "promptDigunakan" to version.promptDigunakan?.take(10_000),
                "catatanRevisi" to version.catatanRevisi?.take(500),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            if (!isOnline()) {
                if (isNew) ref.set(createPayload) else ref.update(updatePayload)
                return Result.success(Unit)
            }

            withTimeoutOrNull(8_000L) {
                if (isNew) {
                    ref.set(createPayload).await()
                } else {
                    try {
                        ref.update(updatePayload).await()
                    } catch (e: FirebaseFirestoreException) {
                        if (e.code == FirebaseFirestoreException.Code.NOT_FOUND) {
                            ref.set(createPayload).await()
                        } else throw e
                    }
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun pushPrompt(prompt: ReportPromptEntity, isNew: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/prompts/${prompt.syncId}"
        return try {
            val uid = requireUserId()
            val sid = safeId(prompt.syncId, "prm")
            val ref = promptsCol(uid).document(sid)
            docPath = ref.path

            val updatePayload = mutableMapOf<String, Any?>(
                "reportTypeId" to prompt.reportTypeId.take(80).ifBlank { "legal_opinion" },
                "nama" to prompt.nama.take(150).ifBlank { "Prompt Kustom" },
                "firma" to prompt.firma?.take(120),
                "promptTeks" to prompt.promptTeks.take(10_000).ifBlank { "-" },
                "catatan" to prompt.catatan?.take(1_000),
                "defaultPrompt" to prompt.isDefault,
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            val createPayload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "syncId" to sid,
                "reportTypeId" to prompt.reportTypeId.take(80).ifBlank { "legal_opinion" },
                "nama" to prompt.nama.take(150).ifBlank { "Prompt Kustom" },
                "firma" to prompt.firma?.take(120),
                "promptTeks" to prompt.promptTeks.take(10_000).ifBlank { "-" },
                "catatan" to prompt.catatan?.take(1_000),
                "defaultPrompt" to prompt.isDefault,
                "createdAtLocal" to prompt.createdAt.ifBlank { DateUtils.nowTimestamp() }.take(60),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            if (!isOnline()) {
                if (isNew) ref.set(createPayload) else ref.update(updatePayload)
                return Result.success(Unit)
            }

            withTimeoutOrNull(8_000L) {
                if (isNew) {
                    ref.set(createPayload).await()
                } else {
                    try {
                        ref.update(updatePayload).await()
                    } catch (e: FirebaseFirestoreException) {
                        if (e.code == FirebaseFirestoreException.Code.NOT_FOUND) {
                            ref.set(createPayload).await()
                        } else throw e
                    }
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePrompt(syncId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/prompts/$syncId"
        return try {
            val uid = requireUserId()
            val sid = safeId(syncId, "prm")
            val ref = promptsCol(uid).document(sid)
            docPath = ref.path
            if (!isOnline()) {
                ref.delete()
                return Result.success(Unit)
            }
            withTimeoutOrNull(8_000L) { ref.delete().await() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun pushReminder(reminder: ReminderEntity, isNew: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/reminders/${reminder.syncId}"
        return try {
            val uid = requireUserId()
            val sid = safeId(reminder.syncId, "rem")
            val ref = remindersCol(uid).document(sid)
            docPath = ref.path

            val updatePayload = mutableMapOf<String, Any?>(
                "judul" to reminder.judul.take(200).ifBlank { "Jadwal Sidang" },
                "deskripsi" to reminder.deskripsi?.take(1_000),
                "tanggal" to reminder.tanggal.take(30).ifBlank { "2026-01-01" },
                "waktu" to reminder.waktu.take(20).ifBlank { "09:00" },
                "triggerAtMillis" to reminder.triggerAtMillis.coerceAtLeast(0L),
                "notificationId" to reminder.notificationId.coerceAtLeast(0).toLong(),
                "aktif" to reminder.aktif,
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            val createPayload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "syncId" to sid,
                "judul" to reminder.judul.take(200).ifBlank { "Jadwal Sidang" },
                "deskripsi" to reminder.deskripsi?.take(1_000),
                "tanggal" to reminder.tanggal.take(30).ifBlank { "2026-01-01" },
                "waktu" to reminder.waktu.take(20).ifBlank { "09:00" },
                "triggerAtMillis" to reminder.triggerAtMillis.coerceAtLeast(0L),
                "notificationId" to reminder.notificationId.coerceAtLeast(0).toLong(),
                "aktif" to reminder.aktif,
                "createdAtLocal" to reminder.createdAt.ifBlank { DateUtils.nowTimestamp() }.take(60),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            if (!isOnline()) {
                if (isNew) ref.set(createPayload) else ref.update(updatePayload)
                return Result.success(Unit)
            }

            withTimeoutOrNull(8_000L) {
                if (isNew) {
                    ref.set(createPayload).await()
                } else {
                    try {
                        ref.update(updatePayload).await()
                    } catch (e: FirebaseFirestoreException) {
                        if (e.code == FirebaseFirestoreException.Code.NOT_FOUND) {
                            ref.set(createPayload).await()
                        } else throw e
                    }
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteReminder(syncId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/reminders/$syncId"
        return try {
            val uid = requireUserId()
            val sid = safeId(syncId, "rem")
            val ref = remindersCol(uid).document(sid)
            docPath = ref.path
            if (!isOnline()) {
                ref.delete()
                return Result.success(Unit)
            }
            withTimeoutOrNull(8_000L) { ref.delete().await() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun setFavoriteTemplate(templateId: String, favorite: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/favorite_templates/$templateId"
        return try {
            val uid = requireUserId()
            val tid = safeId(templateId, "tpl")
            val ref = favoritesCol(uid).document(tid)
            docPath = ref.path
            if (!favorite) {
                if (!isOnline()) {
                    ref.delete()
                    return Result.success(Unit)
                }
                withTimeoutOrNull(8_000L) { ref.delete().await() }
            } else {
                val createPayload = mapOf(
                    "userId" to uid,
                    "templateId" to tid,
                    "addedAtLocal" to DateUtils.nowTimestamp().take(60),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                val updatePayload = mapOf(
                    "addedAtLocal" to DateUtils.nowTimestamp().take(60),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!isOnline()) {
                    ref.set(createPayload)
                    return Result.success(Unit)
                }
                withTimeoutOrNull(8_000L) {
                    try {
                        ref.update(updatePayload).await()
                    } catch (e: FirebaseFirestoreException) {
                        if (e.code == FirebaseFirestoreException.Code.NOT_FOUND) {
                            ref.set(createPayload).await()
                        } else throw e
                    }
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    /**
     * Full bidirectional sync between local Room database and Cloud Firestore.
     * - Pulls cloud records and merges into Room by `syncId` (no duplicates).
     * - Pushes any local records missing from cloud (or updates newer metadata).
     * - Safely falls back to offline status if no internet connection.
     */
    suspend fun syncWithRoom(
        dao: LegalDao,
        user: FirebaseUser,
        firmName: String,
        defaultPraktisi: String
    ): Result<SyncSummary> {
        val path = "users/${user.uid}"
        if (!isOnline()) {
            return Result.success(SyncSummary(offlineQueued = true))
        }
        return try {
            val uid = requireUserId()
            upsertUserProfile(user, firmName, defaultPraktisi)

            var uploaded = 0
            var downloaded = 0
            val behavior = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            val source = Source.DEFAULT

            // 1. Reports
            val cloudReportSnap = reportsCol(uid).get(source).await()
            val cloudReports = cloudReportSnap.toObjects(CloudReport::class.java, behavior)
            val cloudReportIds = cloudReports.map { it.syncId.ifBlank { it.id } }.toSet()

            for (cr in cloudReports) {
                val sid = cr.syncId.ifBlank { cr.id }
                if (sid.isBlank()) continue
                val existing = dao.getReportBySyncId(sid)
                if (existing == null) {
                    dao.insertReport(
                        LegalReportEntity(
                            syncId = sid,
                            reportTypeId = cr.reportTypeId,
                            judul = cr.judul,
                            praktisi = cr.praktisi,
                            konten = cr.konten,
                            sitasi = cr.sitasi,
                            klien = cr.klien,
                            nomorPerkara = cr.nomorPerkara,
                            createdAt = cr.createdAtLocal.ifBlank { DateUtils.nowTimestamp() },
                            status = cr.status,
                            isFavorite = cr.favorite,
                            currentVersion = cr.currentVersion.toInt().coerceAtLeast(1)
                        )
                    )
                    downloaded++
                } else if (cr.currentVersion.toInt() > existing.currentVersion) {
                    dao.updateReport(
                        existing.copy(
                            judul = cr.judul,
                            konten = cr.konten,
                            sitasi = cr.sitasi,
                            isFavorite = cr.favorite,
                            currentVersion = cr.currentVersion.toInt().coerceAtLeast(1)
                        )
                    )
                    downloaded++
                }
            }

            val localReports = dao.getAllReportsOnce()
            val reportIdToSyncId = localReports.associate { it.id to it.syncId }
            val syncIdToReportId = localReports.associate { it.syncId to it.id }.toMutableMap()

            for (lr in localReports) {
                if (lr.syncId !in cloudReportIds) {
                    if (pushReport(lr, isNew = true).isSuccess) uploaded++
                }
            }

            // Refresh map after cloud pulls
            dao.getAllReportsOnce().forEach { syncIdToReportId[it.syncId] = it.id }

            // 2. Versions
            val cloudVersionSnap = versionsCol(uid).get(source).await()
            val cloudVersions = cloudVersionSnap.toObjects(CloudVersion::class.java, behavior)
            val cloudVersionIds = cloudVersions.map { it.syncId.ifBlank { it.id } }.toSet()

            for (cv in cloudVersions) {
                val sid = cv.syncId.ifBlank { cv.id }
                if (sid.isBlank()) continue
                val parentLocalId = syncIdToReportId[cv.reportSyncId] ?: continue
                if (dao.getVersionBySyncId(sid) == null) {
                    dao.insertVersion(
                        ReportVersionEntity(
                            syncId = sid,
                            reportSyncId = cv.reportSyncId,
                            reportId = parentLocalId,
                            versi = cv.versi.toInt().coerceAtLeast(1),
                            konten = cv.konten,
                            sitasi = cv.sitasi,
                            promptDigunakan = cv.promptDigunakan,
                            catatanRevisi = cv.catatanRevisi,
                            createdAt = cv.createdAtLocal.ifBlank { DateUtils.nowTimestamp() }
                        )
                    )
                    downloaded++
                }
            }

            for (lv in dao.getAllVersionsOnce()) {
                val resolvedParentSyncId = lv.reportSyncId.ifBlank {
                    reportIdToSyncId[lv.reportId] ?: "local_r_${lv.reportId}"
                }
                if (lv.syncId !in cloudVersionIds) {
                    val fixed = if (lv.reportSyncId.isBlank()) lv.copy(reportSyncId = resolvedParentSyncId) else lv
                    if (lv.reportSyncId.isBlank()) dao.updateVersion(fixed)
                    if (pushVersion(fixed, isNew = true).isSuccess) uploaded++
                }
            }

            // 3. Prompts
            val cloudPromptSnap = promptsCol(uid).get(source).await()
            val cloudPrompts = cloudPromptSnap.toObjects(CloudPrompt::class.java, behavior)
            val cloudPromptIds = cloudPrompts.map { it.syncId.ifBlank { it.id } }.toSet()

            for (cp in cloudPrompts) {
                val sid = cp.syncId.ifBlank { cp.id }
                if (sid.isBlank()) continue
                if (dao.getPromptBySyncId(sid) == null) {
                    dao.insertPrompt(
                        ReportPromptEntity(
                            syncId = sid,
                            reportTypeId = cp.reportTypeId,
                            nama = cp.nama,
                            firma = cp.firma,
                            promptTeks = cp.promptTeks,
                            catatan = cp.catatan,
                            isDefault = cp.defaultPrompt,
                            createdAt = cp.createdAtLocal.ifBlank { DateUtils.nowTimestamp() }
                        )
                    )
                    downloaded++
                }
            }

            for (lp in dao.getAllPromptsOnce()) {
                if (lp.syncId !in cloudPromptIds) {
                    if (pushPrompt(lp, isNew = true).isSuccess) uploaded++
                }
            }

            // 4. Reminders
            val cloudRemSnap = remindersCol(uid).get(source).await()
            val cloudRems = cloudRemSnap.toObjects(CloudReminder::class.java, behavior)
            val cloudRemIds = cloudRems.map { it.syncId.ifBlank { it.id } }.toSet()

            for (cm in cloudRems) {
                val sid = cm.syncId.ifBlank { cm.id }
                if (sid.isBlank()) continue
                if (dao.getReminderBySyncId(sid) == null) {
                    dao.insertReminder(
                        ReminderEntity(
                            syncId = sid,
                            judul = cm.judul,
                            deskripsi = cm.deskripsi,
                            tanggal = cm.tanggal,
                            waktu = cm.waktu,
                            triggerAtMillis = cm.triggerAtMillis,
                            notificationId = cm.notificationId.toInt(),
                            aktif = cm.aktif,
                            createdAt = cm.createdAtLocal.ifBlank { DateUtils.nowTimestamp() }
                        )
                    )
                    downloaded++
                }
            }

            for (lm in dao.getAllRemindersOnce()) {
                if (lm.syncId !in cloudRemIds) {
                    if (pushReminder(lm, isNew = true).isSuccess) uploaded++
                }
            }

            // 5. Favorite Templates
            val cloudFavSnap = favoritesCol(uid).get(source).await()
            val cloudFavs = cloudFavSnap.toObjects(CloudFavoriteTemplate::class.java, behavior)
            val cloudFavIds = cloudFavs.map { it.templateId.ifBlank { it.id } }.toSet()
            val localFavs = dao.getAllFavoriteTemplatesOnce()
            val localFavIds = localFavs.map { it.templateId }.toSet()

            for (cf in cloudFavs) {
                val tid = cf.templateId.ifBlank { cf.id }
                if (tid.isNotBlank() && tid !in localFavIds) {
                    dao.insertFavoriteTemplate(
                        FavoriteTemplateEntity(
                            templateId = tid,
                            addedAt = cf.addedAtLocal.ifBlank { DateUtils.nowTimestamp() }
                        )
                    )
                    downloaded++
                }
            }

            for (lf in localFavs) {
                if (lf.templateId !in cloudFavIds) {
                    if (setFavoriteTemplate(lf.templateId, true).isSuccess) uploaded++
                }
            }

            Result.success(SyncSummary(uploadedCount = uploaded, downloadedCount = downloaded, offlineQueued = false))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }
}
