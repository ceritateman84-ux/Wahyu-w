package com.example.data.ai

import android.util.Log
import com.example.data.catalog.ReportCatalog
import com.example.data.catalog.ReportType
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "LegalAiService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class GeneratedReport(
    val konten: String,
    val sitasi: List<String>,
    val promptDigunakan: String
)

class LegalAiService(
    private val context: android.content.Context? = null
) {
    private val reportSchema = Schema.obj(
        properties = mapOf(
            "konten" to Schema.string(
                description = "Isi lengkap laporan hukum profesional dalam Bahasa Indonesia, terstruktur rapi dengan penomoran dan paragraf jelas tanpa markdown code fence."
            ),
            "sitasi" to Schema.array(
                items = Schema.string(),
                description = "Daftar rujukan pasal undang-undang, peraturan pemerintah, atau yurisprudensi Indonesia yang relevan."
            )
        )
    )

    private val systemPrompt = content {
        text(
            "Anda adalah asisten hukum senior Indonesia untuk aplikasi Legal Assistant v7.0 (by.wahyu). " +
                "Tulis selalu dalam Bahasa Indonesia hukum yang formal, objektif, akurat, dan terstruktur rapi. " +
                "Jangan menambahkan markdown triple backticks. Berikan dasar hukum Indonesia yang benar-benar relevan (seperti KUHPerdata, HIR/RBg, UU PT, UU JN, UUPA, UU PDP, UU 1/2023 KUHP, atau yurisprudensi MA/MK). " +
                "Sertakan catatan singkat di bagian akhir konten bahwa analisis wajib diverifikasi oleh praktisi hukum berlisensi."
        )
    }

    private fun ensureFirebaseReady() {
        val ctx = context ?: return
        val apps = runCatching { com.google.firebase.FirebaseApp.getApps(ctx) }.getOrDefault(emptyList())
        if (apps.isEmpty()) {
            val init = runCatching { com.google.firebase.FirebaseApp.initializeApp(ctx) }.getOrNull()
            if (init == null && runCatching { com.google.firebase.FirebaseApp.getApps(ctx).isEmpty() }.getOrDefault(true)) {
                throw IllegalStateException(
                    "Layanan AI belum aktif di APK ini karena file app/google-services.json tidak ikut ter-build. " +
                        "Silakan build ulang APK dengan app/google-services.json yang valid (via GitHub Actions terbaru atau AI Studio)."
                )
            }
        }
    }

    private fun extractJsonObject(raw: String): String {
        val trimmed = raw.trim()
        val stripped = if (trimmed.startsWith("```")) {
            trimmed
                .removePrefix("```json")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
        } else {
            trimmed
        }
        val start = stripped.indexOf('{')
        val end = stripped.lastIndexOf('}')
        return if (start in 0 until end) stripped.substring(start, end + 1) else stripped
    }

    private fun createStructuredModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = reportSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen requires ThinkingLevel.LOW (MINIMAL returns HTTP 400)
        createStructuredModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createStructuredModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun buildPrompt(
        type: ReportType,
        values: Map<String, String>,
        praktisi: String,
        firmName: String,
        customPromptText: String?,
        revisionNote: String? = null
    ): String {
        val sb = StringBuilder()
        sb.appendLine("JENIS LAPORAN: ${type.nama}")
        sb.appendLine("PERAN PRAKTISI: ${ReportCatalog.praktisiName(praktisi)}")
        sb.appendLine("FIRMA / INSTANSI: $firmName")
        sb.appendLine("INSTRUKSI STRUKTUR: ${type.instruksiSistem}")
        sb.appendLine()
        sb.appendLine("DATA KLIEN & PERKARA:")
        values.forEach { (k, v) ->
            if (v.isNotBlank()) {
                val label = type.fields.find { it.key == k }?.label ?: k.replace("_", " ")
                sb.appendLine("- $label: $v")
            }
        }
        if (!customPromptText.isNullOrBlank()) {
            sb.appendLine()
            sb.appendLine("INSTRUKSI TAMBAHAN KUSTOM FIRMA:")
            sb.appendLine(customPromptText)
        }
        if (!revisionNote.isNullOrBlank()) {
            sb.appendLine()
            sb.appendLine("CATATAN REVISI YANG DIMINTA UNTUK VERSI BARU:")
            sb.appendLine(revisionNote)
        }
        sb.appendLine()
        sb.appendLine("Kembalikan JSON valid sesuai schema dengan 'konten' yang lengkap dan mendalam serta 'sitasi' berupa array rujukan pasal.")
        return sb.toString()
    }

    suspend fun generateReport(
        type: ReportType,
        values: Map<String, String>,
        praktisi: String,
        firmName: String,
        customPromptText: String?,
        revisionNote: String? = null
    ): GeneratedReport {
        ensureFirebaseReady()
        val prompt = buildPrompt(type, values, praktisi, firmName, customPromptText, revisionNote)
        val rawJson = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (rawJson.isBlank()) {
            throw IllegalStateException("Model mengembalikan respons kosong.")
        }
        val json = JSONObject(extractJsonObject(rawJson))
        val konten = json.optString("konten").trim()
        if (konten.isBlank()) {
            throw IllegalStateException("Isi laporan dari model kosong.")
        }
        val sitasiArray = json.optJSONArray("sitasi")
        val sitasi = if (sitasiArray != null) {
            (0 until sitasiArray.length()).mapNotNull { idx ->
                sitasiArray.optString(idx).trim().takeIf { it.isNotEmpty() }
            }
        } else {
            emptyList()
        }
        return GeneratedReport(
            konten = konten,
            sitasi = sitasi,
            promptDigunakan = customPromptText ?: type.instruksiSistem
        )
    }

    suspend fun draftFromTemplate(
        templateTitle: String,
        templateCategory: String,
        templateBaseText: String,
        values: Map<String, String>,
        firmName: String
    ): GeneratedReport {
        ensureFirebaseReady()
        val sb = StringBuilder()
        sb.appendLine("TUGAS: Susun dan sempurnakan dokumen/surat hukum Indonesia berikut menjadi naskah final yang lengkap, formal, rapi, dan siap digunakan untuk pemberkasan atau legal drafting.")
        sb.appendLine("TEMPLATE DIPILIH: $templateTitle ($templateCategory)")
        sb.appendLine("FIRMA / KANTOR HUKUM: $firmName")
        sb.appendLine()
        sb.appendLine("DATA ISIAN PENGGUNA:")
        values.forEach { (k, v) ->
            if (v.isNotBlank()) {
                sb.appendLine("- $k: $v")
            }
        }
        sb.appendLine()
        sb.appendLine("KERANGKA TEMPLATE DASAR:")
        sb.appendLine(templateBaseText.take(6000))
        sb.appendLine()
        sb.appendLine("Lengkapi seluruh klausul secara profesional dalam Bahasa Indonesia baku tanpa placeholder kosong yang tidak perlu, dan cantumkan daftar pasal/regulasi Indonesia relevan pada 'sitasi'.")

        val prompt = sb.toString()
        val rawJson = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (rawJson.isBlank()) {
            throw IllegalStateException("Model mengembalikan respons kosong.")
        }
        val json = JSONObject(extractJsonObject(rawJson))
        val konten = json.optString("konten").trim()
        if (konten.isBlank()) {
            throw IllegalStateException("Isi draf AI kosong.")
        }
        val sitasiArray = json.optJSONArray("sitasi")
        val sitasi = if (sitasiArray != null) {
            (0 until sitasiArray.length()).mapNotNull { idx ->
                sitasiArray.optString(idx).trim().takeIf { it.isNotEmpty() }
            }
        } else {
            emptyList()
        }
        return GeneratedReport(
            konten = konten,
            sitasi = sitasi,
            promptDigunakan = "Draft Template: $templateTitle"
        )
    }
}
