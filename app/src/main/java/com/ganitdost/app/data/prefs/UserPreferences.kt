package com.ganitdost.app.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.dataStore by preferencesDataStore(name = "ganitdost_prefs")

const val DEFAULT_SHEETS_URL = "https://script.google.com/macros/s/AKfycbwMSkcHcNSylLR3wugOJd_E2IpLEgQJF4KaNKfny0AXZ4RtxuWae6PTBVUlmHjPn1n4/exec"

enum class AppLanguage(val code: String, val label: String) {
    ENGLISH("en", "English"),
    HINDI("hi", "हिन्दी")
}

data class ReminderSlot(
    val id: Int,
    val enabled: Boolean,
    val hour: Int,
    val minute: Int
)

data class UserPrefsState(
    val isLoaded: Boolean = false,
    val darkMode: Boolean = false,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val hasSelectedLanguage: Boolean = false,
    val userName: String = "GanitDost Aspirant",
    val userPhone: String = "",
    val backupPin: String = "",
    val selectedExamId: String = "",
    val hasAskedNotificationPermission: Boolean = false,
    val streakDays: Int = 0,
    val lastActiveEpochDay: Long = 0L,
    val lastDailyChallengeDay: Long = 0L,
    val speedGymBestScore: Int = 0,
    val sheetsWebAppUrl: String = DEFAULT_SHEETS_URL,
    val autoSyncEnabled: Boolean = false,
    val lastSyncTimeMs: Long = 0L,
    val remindersMasterEnabled: Boolean = true,
    val morningReminder: ReminderSlot = ReminderSlot(1, true, 6, 30),
    val afternoonReminder: ReminderSlot = ReminderSlot(2, true, 13, 30),
    val nightReminder: ReminderSlot = ReminderSlot(3, true, 21, 15)
) {
    val rankTitle: String
        get() = when {
            streakDays >= 30 -> "Grandmaster"
            streakDays >= 14 -> "Scholar"
            streakDays >= 7 -> "Warrior"
            else -> "Cadet"
        }
}

class UserPreferences(private val context: Context) {

    companion object {
        fun computeEffectiveStreak(
            storedStreak: Int,
            lastActiveEpochDay: Long,
            todayEpochDay: Long = LocalDate.now().toEpochDay()
        ): Int {
            if (lastActiveEpochDay <= 0L) return 0
            return if (lastActiveEpochDay >= todayEpochDay - 1L) {
                storedStreak.coerceAtLeast(1)
            } else {
                0
            }
        }
    }

    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val LANGUAGE_SELECTED = booleanPreferencesKey("language_selected")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_PHONE = stringPreferencesKey("user_phone")
        val BACKUP_PIN = stringPreferencesKey("backup_pin")
        val SELECTED_EXAM_ID = stringPreferencesKey("selected_exam_id")
        val NOTIF_PERMISSION_ASKED = booleanPreferencesKey("notif_permission_asked")
        val ACTIVE_QUIZ_DRAFT = stringPreferencesKey("active_quiz_draft")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val LAST_ACTIVE_DAY = longPreferencesKey("last_active_day")
        val LAST_DAILY_CHALLENGE_DAY = longPreferencesKey("last_daily_challenge_day")
        val SPEED_GYM_BEST = intPreferencesKey("speed_gym_best")
        val SHEETS_URL = stringPreferencesKey("sheets_web_app_url")
        val AUTO_SYNC = booleanPreferencesKey("auto_sync")
        val LAST_SYNC_MS = longPreferencesKey("last_sync_ms")

        val REMINDERS_MASTER = booleanPreferencesKey("reminders_master")
        val R1_ENABLED = booleanPreferencesKey("r1_enabled")
        val R1_HOUR = intPreferencesKey("r1_hour")
        val R1_MIN = intPreferencesKey("r1_min")
        val R2_ENABLED = booleanPreferencesKey("r2_enabled")
        val R2_HOUR = intPreferencesKey("r2_hour")
        val R2_MIN = intPreferencesKey("r2_min")
        val R3_ENABLED = booleanPreferencesKey("r3_enabled")
        val R3_HOUR = intPreferencesKey("r3_hour")
        val R3_MIN = intPreferencesKey("r3_min")
    }

    val state: Flow<UserPrefsState> = context.dataStore.data.map { p ->
        val lastActive = p[Keys.LAST_ACTIVE_DAY] ?: 0L
        val rawStreak = p[Keys.STREAK_DAYS] ?: 0
        UserPrefsState(
            isLoaded = true,
            darkMode = p[Keys.DARK_MODE] ?: false,
            language = AppLanguage.entries.firstOrNull { it.code == p[Keys.LANGUAGE] } ?: AppLanguage.ENGLISH,
            hasSelectedLanguage = p[Keys.LANGUAGE_SELECTED] ?: false,
            userName = p[Keys.USER_NAME] ?: "GanitDost Aspirant",
            userPhone = p[Keys.USER_PHONE] ?: "",
            backupPin = p[Keys.BACKUP_PIN] ?: "",
            selectedExamId = p[Keys.SELECTED_EXAM_ID] ?: "",
            hasAskedNotificationPermission = p[Keys.NOTIF_PERMISSION_ASKED] ?: false,
            streakDays = computeEffectiveStreak(rawStreak, lastActive),
            lastActiveEpochDay = lastActive,
            lastDailyChallengeDay = p[Keys.LAST_DAILY_CHALLENGE_DAY] ?: 0L,
            speedGymBestScore = p[Keys.SPEED_GYM_BEST] ?: 0,
            sheetsWebAppUrl = p[Keys.SHEETS_URL]?.takeIf { it.isNotBlank() } ?: DEFAULT_SHEETS_URL,
            autoSyncEnabled = p[Keys.AUTO_SYNC] ?: false,
            lastSyncTimeMs = p[Keys.LAST_SYNC_MS] ?: 0L,
            remindersMasterEnabled = p[Keys.REMINDERS_MASTER] ?: true,
            morningReminder = ReminderSlot(
                1,
                p[Keys.R1_ENABLED] ?: true,
                p[Keys.R1_HOUR] ?: 6,
                p[Keys.R1_MIN] ?: 30
            ),
            afternoonReminder = ReminderSlot(
                2,
                p[Keys.R2_ENABLED] ?: true,
                p[Keys.R2_HOUR] ?: 13,
                p[Keys.R2_MIN] ?: 30
            ),
            nightReminder = ReminderSlot(
                3,
                p[Keys.R3_ENABLED] ?: true,
                p[Keys.R3_HOUR] ?: 21,
                p[Keys.R3_MIN] ?: 15
            )
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit {
            it[Keys.LANGUAGE] = language.code
            it[Keys.LANGUAGE_SELECTED] = true
        }
    }

    suspend fun updateProfile(name: String, phone: String, pin: String = "") {
        context.dataStore.edit {
            it[Keys.USER_NAME] = name.ifBlank { "GanitDost Aspirant" }
            it[Keys.USER_PHONE] = phone.trim()
            it[Keys.BACKUP_PIN] = pin.filter { ch -> ch.isDigit() }.take(4)
        }
    }

    suspend fun markNotificationPermissionAsked() {
        context.dataStore.edit { it[Keys.NOTIF_PERMISSION_ASKED] = true }
    }

    suspend fun saveQuizDraft(json: String) {
        context.dataStore.edit { it[Keys.ACTIVE_QUIZ_DRAFT] = json }
    }

    suspend fun getQuizDraft(): String =
        context.dataStore.data.map { it[Keys.ACTIVE_QUIZ_DRAFT] ?: "" }.first()

    suspend fun clearQuizDraft() {
        context.dataStore.edit { it.remove(Keys.ACTIVE_QUIZ_DRAFT) }
    }

    suspend fun setSelectedExam(examId: String) {
        context.dataStore.edit { it[Keys.SELECTED_EXAM_ID] = examId }
    }

    suspend fun markDailyChallengeCompleted() {
        val today = LocalDate.now().toEpochDay()
        context.dataStore.edit { it[Keys.LAST_DAILY_CHALLENGE_DAY] = today }
    }

    suspend fun updateSpeedGymBest(score: Int) {
        context.dataStore.edit { p ->
            val current = p[Keys.SPEED_GYM_BEST] ?: 0
            if (score > current) p[Keys.SPEED_GYM_BEST] = score
        }
    }

    suspend fun setSheetsConfig(url: String, autoSync: Boolean) {
        context.dataStore.edit {
            it[Keys.SHEETS_URL] = url.trim()
            it[Keys.AUTO_SYNC] = autoSync
        }
    }

    suspend fun setLastSyncTime(timeMs: Long) {
        context.dataStore.edit { it[Keys.LAST_SYNC_MS] = timeMs }
    }

    suspend fun recordDailyActivity() {
        val today = LocalDate.now().toEpochDay()
        context.dataStore.edit { prefs ->
            val last = prefs[Keys.LAST_ACTIVE_DAY] ?: 0L
            val currentStreak = prefs[Keys.STREAK_DAYS] ?: 0
            when {
                last == today -> {
                    if (currentStreak < 1) prefs[Keys.STREAK_DAYS] = 1
                }
                last == today - 1 -> {
                    prefs[Keys.STREAK_DAYS] = currentStreak.coerceAtLeast(0) + 1
                    prefs[Keys.LAST_ACTIVE_DAY] = today
                }
                else -> {
                    prefs[Keys.STREAK_DAYS] = 1
                    prefs[Keys.LAST_ACTIVE_DAY] = today
                }
            }
        }
    }

    suspend fun setMasterReminders(enabled: Boolean) {
        context.dataStore.edit { it[Keys.REMINDERS_MASTER] = enabled }
    }

    suspend fun updateReminder(slot: ReminderSlot) {
        context.dataStore.edit { p ->
            when (slot.id) {
                1 -> {
                    p[Keys.R1_ENABLED] = slot.enabled
                    p[Keys.R1_HOUR] = slot.hour
                    p[Keys.R1_MIN] = slot.minute
                }
                2 -> {
                    p[Keys.R2_ENABLED] = slot.enabled
                    p[Keys.R2_HOUR] = slot.hour
                    p[Keys.R2_MIN] = slot.minute
                }
                3 -> {
                    p[Keys.R3_ENABLED] = slot.enabled
                    p[Keys.R3_HOUR] = slot.hour
                    p[Keys.R3_MIN] = slot.minute
                }
            }
        }
    }
}
