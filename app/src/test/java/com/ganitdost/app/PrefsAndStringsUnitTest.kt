package com.ganitdost.app

import com.ganitdost.app.data.local.QuestionEntity
import com.ganitdost.app.data.local.SubcategoryEntity
import com.ganitdost.app.data.local.TestSessionEntity
import com.ganitdost.app.data.model.ExamCatalog
import com.ganitdost.app.data.prefs.AppLanguage
import com.ganitdost.app.data.prefs.DEFAULT_SHEETS_URL
import com.ganitdost.app.data.prefs.UserPreferences
import com.ganitdost.app.data.prefs.UserPrefsState
import com.ganitdost.app.data.sync.GoogleSheetsSyncManager
import com.ganitdost.app.ui.i18n.AppStrings
import com.ganitdost.app.ui.i18n.stringsFor
import com.google.gson.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PrefsAndStringsUnitTest {
    @Test
    fun rankProgression_matchesStreakDays() {
        assertEquals("Cadet", UserPrefsState(streakDays = 1).rankTitle)
        assertEquals("Warrior", UserPrefsState(streakDays = 7).rankTitle)
        assertEquals("Scholar", UserPrefsState(streakDays = 14).rankTitle)
        assertEquals("Grandmaster", UserPrefsState(streakDays = 30).rankTitle)
    }

    @Test
    fun englishStrings_provideAppTitleAndVault() {
        val en = stringsFor(AppLanguage.ENGLISH)
        assertEquals("GanitDost", en.appTitle)
        assertTrue(en.mistakeVault.isNotBlank())
    }

    @Test
    fun examCatalog_scopesSyllabusCorrectly() {
        val sscGd = ExamCatalog.findById("ssc_gd")
        val trigSub = SubcategoryEntity("math_29_trigonometry_heights_distances", "MATH", "Trigonometry", 500, 29)
        val pctSub = SubcategoryEntity("math_09_percentage", "MATH", "Percentage", 500, 9)
        assertEquals(false, sscGd.matchesSubcategory(trigSub))
        assertEquals(true, sscGd.matchesSubcategory(pctSub))
        assertEquals(true, ExamCatalog.ALL_EXAMS_PROFILE.matchesSubcategory(trigSub))
    }

    @Test
    fun allExamsInCatalog_haveValidSyllabusRanges() {
        assertTrue(ExamCatalog.exams.size >= 33)
        val mathOnlyExams = setOf("cds", "nda")
        ExamCatalog.exams.forEach { exam ->
            assertTrue("Empty name for ${exam.id}", exam.name.isNotBlank())
            assertTrue("No math topics for ${exam.id}", exam.mathNums.isNotEmpty())
            if (exam.id !in mathOnlyExams) {
                assertTrue("No reasoning topics for ${exam.id}", exam.reasoningNums.isNotEmpty())
            }
            assertTrue("Invalid math num in ${exam.id}", exam.mathNums.all { it in 1..39 })
            assertTrue("Invalid reasoning num in ${exam.id}", exam.reasoningNums.all { it in 1..30 })
        }
        assertEquals(ExamCatalog.exams.size, ExamCatalog.exams.map { it.id }.distinct().size)
        assertEquals("ALL", ExamCatalog.findById("unknown_id").id)
    }

    @Test
    fun allAppStrings_areNonBlankInEnglishAndHindi() {
        val en = stringsFor(AppLanguage.ENGLISH)
        val hi = stringsFor(AppLanguage.HINDI)
        AppStrings::class.java.declaredFields.forEach { field ->
            if (field.type == String::class.java) {
                field.isAccessible = true
                val enVal = field.get(en) as String
                val hiVal = field.get(hi) as String
                assertTrue("English string blank: ${field.name}", enVal.isNotBlank())
                assertTrue("Hindi string blank: ${field.name}", hiVal.isNotBlank())
            }
        }
    }

    @Test
    fun userPrefsDefaults_keepCloudSyncOptIn() {
        val defaults = UserPrefsState()
        assertEquals(null, GoogleSheetsSyncManager.validateSheetsUrl(DEFAULT_SHEETS_URL))
        assertEquals(DEFAULT_SHEETS_URL, defaults.sheetsWebAppUrl)
        assertFalse(defaults.autoSyncEnabled)
        assertFalse(defaults.hasSelectedLanguage)
        assertFalse(defaults.isLoaded)
    }

    @Test
    fun sheetsUrlValidation_rejectsInvalidAndAcceptsExecUrl() {
        assertTrue(GoogleSheetsSyncManager.validateSheetsUrl("") != null)
        assertTrue(GoogleSheetsSyncManager.validateSheetsUrl("http://script.google.com/macros/s/abc/exec") != null)
        assertTrue(GoogleSheetsSyncManager.validateSheetsUrl("https://docs.google.com/spreadsheets/d/123/edit") != null)
        assertTrue(GoogleSheetsSyncManager.validateSheetsUrl("https://script.google.com/macros/s/abc/dev") != null)
        assertEquals(null, GoogleSheetsSyncManager.validateSheetsUrl(" https://script.google.com/macros/s/abc/exec \n"))
    }

    @Test
    fun restoredSessions_deduplicatesExistingSessions() {
        val existing = listOf(
            TestSessionEntity(
                id = 1, title = "SSC CGL Mock", mode = "MOCK", categoryFilter = "ALL",
                totalQuestions = 25, correctCount = 20, wrongCount = 3, skippedCount = 2,
                score = 38.5, accuracy = 80.0, durationSec = 600, createdAt = 1000L, synced = 1
            )
        )
        val restored = listOf(
            TestSessionEntity(
                id = 0, title = "SSC CGL Mock", mode = "MOCK", categoryFilter = "ALL",
                totalQuestions = 25, correctCount = 20, wrongCount = 3, skippedCount = 2,
                score = 38.5, accuracy = 80.0, durationSec = 600, createdAt = 1000L, synced = 1
            ),
            TestSessionEntity(
                id = 0, title = "RRB NTPC Practice", mode = "PRACTICE", categoryFilter = "MATH",
                totalQuestions = 10, correctCount = 9, wrongCount = 1, skippedCount = 0,
                score = 17.5, accuracy = 90.0, durationSec = 240, createdAt = 2000L, synced = 1
            )
        )
        val filtered = GoogleSheetsSyncManager.filterNewRestoredSessions(existing, restored)
        assertEquals(1, filtered.size)
        assertEquals("RRB NTPC Practice", filtered.first().title)
    }

    @Test
    fun questionEntity_displaysHindiWhenAvailableAndFallsBackToEnglish() {
        val bilingual = QuestionEntity(
            id = 1, subcategoryId = "math_01", category = "MATH", topic = "BODMAS",
            subPattern = "", question = "Simplify: 2+2", optionA = "3", optionB = "4",
            optionC = "5", optionD = "6", correctOption = "B", explanation = "2+2 = 4.",
            questionHi = "सरल कीजिए: 2+2", optionAHi = "3", optionBHi = "4",
            optionCHi = "5", optionDHi = "6", explanationHi = "2+2 = 4 होता है।"
        )
        assertEquals("Simplify: 2+2", bilingual.displayQuestion(AppLanguage.ENGLISH))
        assertEquals("सरल कीजिए: 2+2", bilingual.displayQuestion(AppLanguage.HINDI))
        assertEquals("2+2 = 4 होता है।", bilingual.displayExplanation(AppLanguage.HINDI))

        val englishOnly = bilingual.copy(questionHi = "", explanationHi = "")
        assertEquals("Simplify: 2+2", englishOnly.displayQuestion(AppLanguage.HINDI))
        assertEquals("2+2 = 4.", englishOnly.displayExplanation(AppLanguage.HINDI))
    }

    @Test
    fun backupPhoneValidation_rejectsFakePatternsAndAcceptsValidNumbers() {
        assertTrue(GoogleSheetsSyncManager.validateBackupPhone("") != null)
        assertTrue(GoogleSheetsSyncManager.validateBackupPhone("12345") != null)
        assertTrue(GoogleSheetsSyncManager.validateBackupPhone("5123456789") != null)
        assertTrue(GoogleSheetsSyncManager.validateBackupPhone("9999999999") != null)
        assertTrue(GoogleSheetsSyncManager.validateBackupPhone("9090909090") != null)
        assertTrue(GoogleSheetsSyncManager.validateBackupPhone("9876543210") != null)
        assertTrue(GoogleSheetsSyncManager.validateBackupPhone("1234567890") != null)
        assertEquals(null, GoogleSheetsSyncManager.validateBackupPhone("9825012345"))
        assertEquals(null, GoogleSheetsSyncManager.validateBackupPhone("+91 98250-12345"))
        assertEquals("9825012345", GoogleSheetsSyncManager.normalizePhone("+91 98250-12345"))
    }

    @Test
    fun effectiveStreak_resetsWhenUserMissesADay() {
        val today = 20_000L
        assertEquals(0, UserPreferences.computeEffectiveStreak(5, 0L, today))
        assertEquals(5, UserPreferences.computeEffectiveStreak(5, today, today))
        assertEquals(5, UserPreferences.computeEffectiveStreak(5, today - 1, today))
        assertEquals(0, UserPreferences.computeEffectiveStreak(5, today - 2, today))
    }

    @Test
    fun sanitizeRestoredPayloads_handlesMissingOrNullFieldsSafely() {
        val invalidSession = JsonObject().apply { addProperty("title", "") }
        assertNull(GoogleSheetsSyncManager.sanitizeRestoredSession(invalidSession))

        val partialSession = JsonObject().apply {
            addProperty("title", "SSC Mock")
            addProperty("totalQuestions", 25)
            add("mode", com.google.gson.JsonNull.INSTANCE)
        }
        val cleanSession = GoogleSheetsSyncManager.sanitizeRestoredSession(partialSession)
        assertTrue(cleanSession != null)
        assertEquals("PRACTICE", cleanSession!!.mode)
        assertEquals("ALL", cleanSession.categoryFilter)
        assertEquals(1, cleanSession.synced)

        val partialMistake = JsonObject().apply {
            addProperty("questionId", 42)
            add("note", com.google.gson.JsonNull.INSTANCE)
        }
        val cleanMistake = GoogleSheetsSyncManager.sanitizeRestoredMistake(partialMistake)
        assertTrue(cleanMistake != null)
        assertEquals("", cleanMistake!!.note)
        assertEquals(1, cleanMistake.wrongCount)
    }
}
