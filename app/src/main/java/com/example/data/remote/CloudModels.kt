package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CloudUserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val firmName: String = "Legal Assistant",
    val defaultPraktisi: String = "advokat",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudReport(
    @DocumentId val id: String = "",
    val userId: String = "",
    val syncId: String = "",
    val reportTypeId: String = "",
    val judul: String = "",
    val praktisi: String = "advokat",
    val konten: String = "",
    val sitasi: String = "",
    val klien: String? = null,
    val nomorPerkara: String? = null,
    val createdAtLocal: String = "",
    val status: String = "FINAL",
    val favorite: Boolean = false,
    val currentVersion: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudVersion(
    @DocumentId val id: String = "",
    val userId: String = "",
    val syncId: String = "",
    val reportSyncId: String = "",
    val versi: Long = 1L,
    val konten: String = "",
    val sitasi: String = "",
    val promptDigunakan: String? = null,
    val catatanRevisi: String? = null,
    val createdAtLocal: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudPrompt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val syncId: String = "",
    val reportTypeId: String = "",
    val nama: String = "",
    val firma: String? = null,
    val promptTeks: String = "",
    val catatan: String? = null,
    val defaultPrompt: Boolean = false,
    val createdAtLocal: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudReminder(
    @DocumentId val id: String = "",
    val userId: String = "",
    val syncId: String = "",
    val judul: String = "",
    val deskripsi: String? = null,
    val tanggal: String = "",
    val waktu: String = "",
    val triggerAtMillis: Long = 0L,
    val notificationId: Long = 0L,
    val aktif: Boolean = true,
    val createdAtLocal: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CloudFavoriteTemplate(
    @DocumentId val id: String = "",
    val userId: String = "",
    val templateId: String = "",
    val addedAtLocal: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
