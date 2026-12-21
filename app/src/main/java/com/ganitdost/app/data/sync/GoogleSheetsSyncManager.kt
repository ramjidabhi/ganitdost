package com.ganitdost.app.data.sync

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.ganitdost.app.data.local.GanitDostDao
import com.ganitdost.app.data.local.MistakeVaultEntity
import com.ganitdost.app.data.local.TestSessionEntity
import com.ganitdost.app.data.prefs.UserPrefsState
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

sealed class SyncResult {
    data class Success(val message: String) : SyncResult()
    data class Error(val message: String) : SyncResult()
}

class GoogleSheetsSyncManager(
    private val context: Context,
    private val dao: GanitDostDao
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    private val gson = Gson()
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    companion object {
        fun normalizeUrl(rawUrl: String): String = rawUrl.replace("\\s".toRegex(), "")

        fun validateSheetsUrl(rawUrl: String): String? {
            val url = normalizeUrl(rawUrl)
            if (url.isBlank()) {
                return "Cloud backup server is not configured yet. Please set DEFAULT_SHEETS_URL in this build."
            }
            if (!url.startsWith("https://")) {
                return "Web App URL must start with https://"
            }
            if (url.contains("docs.google.com/spreadsheets")) {
                return "That is a Google Sheet link. Please paste the deployed Apps Script Web App URL (https://script.google.com/macros/s/.../exec)."
            }
            if (!url.contains("script.google.com/")) {
                return "Invalid URL. Use the Google Apps Script Web App URL (https://script.google.com/macros/s/.../exec)."
            }
            if (url.endsWith("/dev")) {
                return "Please use the /exec Web App URL from Deploy -> New deployment (not /dev)."
            }
            return null
        }

        fun normalizePhone(rawPhone: String): String {
            val digits = rawPhone.filter { it.isDigit() }
            return when {
                digits.length == 12 && digits.startsWith("91") -> digits.substring(2)
                digits.length == 11 && digits.startsWith("0") -> digits.substring(1)
                else -> digits
            }
        }

        fun validateBackupPhone(rawPhone: String): String? {
            val trimmed = rawPhone.trim()
            if (trimmed.isBlank()) {
                return "Please enter your 10-digit mobile number to use Cloud Backup."
            }
            val digits = normalizePhone(trimmed)
            if (digits.length != 10) {
                return "Enter a valid 10-digit mobile number."
            }
            if (digits.first() !in '6'..'9') {
                return "Mobile number must start with 6, 7, 8, or 9."
            }
            if (digits.toSet().size == 1) {
                return "Invalid number: all digits cannot be the same (e.g. 9999999999)."
            }
            if (digits.chunked(2).toSet().size == 1) {
                return "Invalid number: repeating digit pairs (e.g. 9090909090) are not allowed."
            }
            if (digits == "9876543210" || digits == "0123456789" || digits == "1234567890" || digits == "6789012345") {
                return "Invalid number: sequential test numbers are not allowed."
            }
            return null
        }

        fun validateBackupPin(rawPin: String): String? {
            val digits = rawPin.filter { it.isDigit() }
            if (digits.length != 4) {
                return "Enter a 4-digit Backup PIN to protect your cloud progress."
            }
            if (digits.toSet().size == 1) {
                return "Invalid PIN: all 4 digits cannot be the same (e.g. 1111)."
            }
            return null
        }

        fun filterNewRestoredSessions(
            existing: List<TestSessionEntity>,
            restored: List<TestSessionEntity>
        ): List<TestSessionEntity> {
            val existingKeys = existing.mapTo(HashSet()) {
                Triple(it.createdAt, it.title, it.totalQuestions)
            }
            return restored.filter {
                val key = Triple(it.createdAt, it.title, it.totalQuestions)
                existingKeys.add(key)
            }
        }

        fun sanitizeRestoredSession(obj: JsonObject): TestSessionEntity? {
            val title = obj.get("title")?.takeIf { !it.isJsonNull }?.asString?.trim().orEmpty()
            val totalQuestions = obj.get("totalQuestions")?.takeIf { !it.isJsonNull }?.asInt ?: 0
            if (title.isBlank() || totalQuestions <= 0) return null
            return TestSessionEntity(
                id = 0,
                title = title,
                mode = obj.get("mode")?.takeIf { !it.isJsonNull }?.asString?.ifBlank { "PRACTICE" } ?: "PRACTICE",
                categoryFilter = obj.get("categoryFilter")?.takeIf { !it.isJsonNull }?.asString?.ifBlank { "ALL" } ?: "ALL",
                totalQuestions = totalQuestions,
                correctCount = obj.get("correctCount")?.takeIf { !it.isJsonNull }?.asInt ?: 0,
                wrongCount = obj.get("wrongCount")?.takeIf { !it.isJsonNull }?.asInt ?: 0,
                skippedCount = obj.get("skippedCount")?.takeIf { !it.isJsonNull }?.asInt ?: 0,
                score = obj.get("score")?.takeIf { !it.isJsonNull }?.asDouble ?: 0.0,
                accuracy = obj.get("accuracy")?.takeIf { !it.isJsonNull }?.asDouble ?: 0.0,
                durationSec = obj.get("durationSec")?.takeIf { !it.isJsonNull }?.asInt ?: 0,
                createdAt = obj.get("createdAt")?.takeIf { !it.isJsonNull }?.asLong ?: 0L,
                synced = 1
            )
        }

        fun sanitizeRestoredMistake(obj: JsonObject): MistakeVaultEntity? {
            val qid = obj.get("questionId")?.takeIf { !it.isJsonNull }?.asInt ?: 0
            if (qid <= 0) return null
            return MistakeVaultEntity(
                questionId = qid,
                wrongCount = (obj.get("wrongCount")?.takeIf { !it.isJsonNull }?.asInt ?: 1).coerceAtLeast(1),
                lastWrongAt = obj.get("lastWrongAt")?.takeIf { !it.isJsonNull }?.asLong ?: System.currentTimeMillis(),
                resolved = obj.get("resolved")?.takeIf { !it.isJsonNull }?.asInt ?: 0,
                note = obj.get("note")?.takeIf { !it.isJsonNull }?.asString.orEmpty(),
                synced = 1
            )
        }
    }

    private fun isNetworkAvailable(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    suspend fun syncToSheets(prefs: UserPrefsState): SyncResult = withContext(Dispatchers.IO) {
        val urlError = validateSheetsUrl(prefs.sheetsWebAppUrl)
        if (urlError != null) return@withContext SyncResult.Error(urlError)

        val phoneError = validateBackupPhone(prefs.userPhone)
        if (phoneError != null) {
            return@withContext SyncResult.Error(phoneError)
        }
        val pinError = validateBackupPin(prefs.backupPin)
        if (pinError != null) {
            return@withContext SyncResult.Error(pinError)
        }
        val phone = normalizePhone(prefs.userPhone)
        val pin = prefs.backupPin.filter { it.isDigit() }.take(4)
        if (!isNetworkAvailable()) {
            return@withContext SyncResult.Error("No internet connection. Please turn on Wi-Fi or Mobile Data and try again.")
        }

        val url = normalizeUrl(prefs.sheetsWebAppUrl)
        try {
            val unsyncedSessions = dao.getUnsyncedSessions()
            val unsyncedMistakes = dao.getUnsyncedMistakes()
            val initialAttempts = dao.getUnsyncedAttempts()
            if (unsyncedSessions.isEmpty() && initialAttempts.isEmpty() && unsyncedMistakes.isEmpty()) {
                return@withContext SyncResult.Success("Already up to date with Google Sheets!")
            }

            var totalAttemptsSynced = 0
            var firstBatch = true

            while (true) {
                val unsyncedAttempts = if (firstBatch) initialAttempts else dao.getUnsyncedAttempts()
                if (!firstBatch && unsyncedAttempts.isEmpty()) break

                val sessionsToSend = if (firstBatch) unsyncedSessions else emptyList()
                val mistakesToSend = if (firstBatch) unsyncedMistakes else emptyList()

                val payload = mapOf(
                    "action" to "sync",
                    "user" to mapOf(
                        "name" to prefs.userName,
                        "phone" to phone,
                        "pin" to pin,
                        "streak" to prefs.streakDays,
                        "rank" to prefs.rankTitle
                    ),
                    "sessions" to sessionsToSend,
                    "attempts" to unsyncedAttempts,
                    "mistakes" to mistakesToSend
                )

                val body = gson.toJson(payload).toRequestBody(jsonMediaType)
                val request = Request.Builder()
                    .url(url)
                    .post(body)
                    .build()

                client.newCall(request).execute().use { response ->
                    val respText = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        return@withContext SyncResult.Error("Sync failed (HTTP ${response.code})")
                    }
                    if (respText.trimStart().startsWith("<")) {
                        return@withContext SyncResult.Error("Apps Script returned HTML instead of JSON. Set 'Who has access' to 'Anyone' in Apps Script Deploy.")
                    }
                    val respJson = runCatching { gson.fromJson(respText, JsonObject::class.java) }.getOrNull()
                        ?: return@withContext SyncResult.Error("Invalid response from Google Sheets. Please re-deploy Code.gs and check your URL.")
                    if (respJson.get("status")?.asString != "ok") {
                        val msg = respJson.get("message")?.asString ?: "Google Sheet script error"
                        return@withContext SyncResult.Error(msg)
                    }
                }

                if (sessionsToSend.isNotEmpty()) {
                    sessionsToSend.map { it.id }.chunked(500).forEach { dao.markSessionsSynced(it) }
                }
                if (unsyncedAttempts.isNotEmpty()) {
                    unsyncedAttempts.map { it.id }.chunked(500).forEach { dao.markAttemptsSynced(it) }
                    totalAttemptsSynced += unsyncedAttempts.size
                }
                if (mistakesToSend.isNotEmpty()) {
                    mistakesToSend.map { it.questionId }.chunked(500).forEach { dao.markMistakesSynced(it) }
                }

                firstBatch = false
                if (unsyncedAttempts.size < 500) break
            }

            SyncResult.Success(
                "Backed up ${unsyncedSessions.size} tests, $totalAttemptsSynced attempts, ${unsyncedMistakes.size} vault items."
            )
        } catch (_: UnknownHostException) {
            SyncResult.Error("Cannot reach script.google.com. Check your internet/Wi-Fi or DNS settings and try again.")
        } catch (_: SocketTimeoutException) {
            SyncResult.Error("Connection timed out while contacting Google Sheets. Please try again.")
        } catch (e: Exception) {
            SyncResult.Error("Sync error: ${e.localizedMessage ?: "Network unavailable"}")
        }
    }

    suspend fun restoreFromSheets(prefs: UserPrefsState): SyncResult = withContext(Dispatchers.IO) {
        val urlError = validateSheetsUrl(prefs.sheetsWebAppUrl)
        if (urlError != null) return@withContext SyncResult.Error(urlError)

        val phoneError = validateBackupPhone(prefs.userPhone)
        if (phoneError != null) {
            return@withContext SyncResult.Error(phoneError)
        }
        val pinError = validateBackupPin(prefs.backupPin)
        if (pinError != null) {
            return@withContext SyncResult.Error(pinError)
        }
        val phone = normalizePhone(prefs.userPhone)
        val pin = prefs.backupPin.filter { it.isDigit() }.take(4)
        if (!isNetworkAvailable()) {
            return@withContext SyncResult.Error("No internet connection. Please turn on Wi-Fi or Mobile Data and try again.")
        }

        val url = normalizeUrl(prefs.sheetsWebAppUrl)
        try {
            val sep = if (url.contains("?")) "&" else "?"
            val encodedPhone = URLEncoder.encode(phone, "UTF-8")
            val encodedPin = URLEncoder.encode(pin, "UTF-8")
            val restoreUrl = "${url}${sep}action=restore&phone=$encodedPhone&pin=$encodedPin"
            val request = Request.Builder().url(restoreUrl).get().build()

            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext SyncResult.Error("Restore failed (HTTP ${response.code})")
                }
                if (body.trimStart().startsWith("<")) {
                    return@withContext SyncResult.Error("Apps Script returned HTML instead of JSON. Set 'Who has access' to 'Anyone' in Apps Script Deploy.")
                }
                val root = runCatching { gson.fromJson(body, JsonObject::class.java) }.getOrNull()
                    ?: return@withContext SyncResult.Error("Invalid response from Google Sheets. Please check your Web App URL.")
                if (root.get("status")?.asString != "ok") {
                    val msg = root.get("message")?.asString ?: "Google Sheet restore error"
                    return@withContext SyncResult.Error(msg)
                }

                val rawSessions = root.getAsJsonArray("sessions")?.mapNotNull { el ->
                    runCatching {
                        if (el.isJsonObject) sanitizeRestoredSession(el.asJsonObject) else null
                    }.getOrNull()
                }.orEmpty()
                val newSessions = filterNewRestoredSessions(dao.getAllSessionsOnce(), rawSessions)

                val mistakes = root.getAsJsonArray("mistakes")?.mapNotNull { el ->
                    runCatching {
                        if (el.isJsonObject) sanitizeRestoredMistake(el.asJsonObject) else null
                    }.getOrNull()
                }.orEmpty()

                if (newSessions.isNotEmpty()) dao.insertRestoredSessions(newSessions)
                var mergedMistakesCount = 0
                if (mistakes.isNotEmpty()) {
                    for (m in mistakes) {
                        val existing = dao.getMistakeEntry(m.questionId)
                        if (existing == null) {
                            dao.upsertMistake(m)
                            mergedMistakesCount++
                        } else {
                            val resolvedState = if (m.lastWrongAt >= existing.lastWrongAt) m.resolved else existing.resolved
                            val merged = existing.copy(
                                wrongCount = maxOf(existing.wrongCount, m.wrongCount),
                                lastWrongAt = maxOf(existing.lastWrongAt, m.lastWrongAt),
                                resolved = resolvedState,
                                note = existing.note.ifBlank { m.note },
                                synced = 1
                            )
                            if (merged != existing) {
                                dao.upsertMistake(merged)
                                mergedMistakesCount++
                            }
                        }
                    }
                }

                if (newSessions.isEmpty() && mergedMistakesCount == 0) {
                    if (rawSessions.isNotEmpty() || mistakes.isNotEmpty()) {
                        SyncResult.Success("All cloud progress is already up to date on this device.")
                    } else {
                        SyncResult.Success("No backup data found for ID '$phone' in this Google Sheet.")
                    }
                } else {
                    SyncResult.Success("Restored ${newSessions.size} test sessions and $mergedMistakesCount vault items.")
                }
            }
        } catch (_: UnknownHostException) {
            SyncResult.Error("Cannot reach script.google.com. Check your internet/Wi-Fi or DNS settings and try again.")
        } catch (_: SocketTimeoutException) {
            SyncResult.Error("Connection timed out while contacting Google Sheets. Please try again.")
        } catch (e: Exception) {
            SyncResult.Error("Restore error: ${e.localizedMessage ?: "Invalid response"}")
        }
    }
}
