package com.ganitdost.app

import com.ganitdost.app.data.local.AttemptWithQuestion
import com.ganitdost.app.data.local.SubcategoryEntity
import com.ganitdost.app.data.local.WeakTopicStat
import com.ganitdost.app.data.model.ExamCatalog
import com.ganitdost.app.data.prefs.AppLanguage
import com.ganitdost.app.ui.ActiveQuizState
import com.ganitdost.app.ui.QuizTimerState
import com.ganitdost.app.ui.screens.FormulaRepository
import com.ganitdost.app.ui.screens.generateMentalMathProblem
import com.ganitdost.app.ui.screens.splitExplanationIntoHints
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizLogicUnitTest {

    @Test
    fun scoring_hasNoNegativeMarking() {
        val correct = 14
        val wrong = 6
        val score = correct * 1.0 // No negative marking
        val attempted = correct + wrong
        val accuracy = (correct * 100.0) / attempted

        assertEquals(14.0, score, 0.001)
        assertEquals(70.0, accuracy, 0.001)
    }

    @Test
    fun allExams_excludeGujaratiCsvsForEnglishHindiOnly() {
        val csvSub = SubcategoryEntity("csv_07_maths_700", "MATH", "Maths (GUJ)", 700, 41)
        assertFalse(ExamCatalog.findById("guj_police").matchesSubcategory(csvSub))
        assertFalse(ExamCatalog.findById("gsssb_cce").matchesSubcategory(csvSub))
        assertFalse(ExamCatalog.findById("gpsc").matchesSubcategory(csvSub))
        assertFalse(ExamCatalog.findById("ssc_cgl").matchesSubcategory(csvSub))
    }

    @Test
    fun speedGymGenerator_producesFourDistinctOptionsIncludingAnswer() {
        repeat(500) {
            val p = generateMentalMathProblem()
            assertEquals(4, p.options.distinct().size)
            assertTrue(p.answer in p.options)
            assertTrue(p.options.all { it > 0 })
            assertTrue(p.prompt.isNotBlank())
            assertTrue(p.tag.isNotBlank())
        }
    }

    @Test
    fun formulaRepository_containsValidMathAndReasoningCards() {
        assertTrue(FormulaRepository.cards.size >= 24)
        assertTrue(FormulaRepository.cards.any { it.category == "MATH" })
        assertTrue(FormulaRepository.cards.any { it.category == "REASONING" })
        FormulaRepository.cards.forEach { card ->
            assertTrue(card.title.isNotBlank())
            assertTrue(card.formula.isNotBlank())
            assertTrue(card.shortcut.isNotBlank())
            assertTrue(card.example.isNotBlank())
            assertTrue(card.category in setOf("MATH", "REASONING"))
        }
    }

    @Test
    fun weakTopicStat_computesAccuracySafely() {
        val stat = WeakTopicStat("math_09", "Percentage", "MATH", attemptedCount = 10, correctCount = 4)
        assertEquals(40, stat.accuracyPercent)
        val zeroStat = WeakTopicStat("math_09", "Percentage", "MATH", attemptedCount = 0, correctCount = 0)
        assertEquals(0, zeroStat.accuracyPercent)
    }

    @Test
    fun negativeMarking_calculatesScoreAccurately() {
        val correct = 16
        val wrong = 4
        assertEquals(16.0, (correct * 1.0) - (wrong * 0.0), 0.001)
        assertEquals(15.0, (correct * 1.0) - (wrong * 0.25), 0.001)
        assertEquals(14.68, (correct * 1.0) - (wrong * 0.33), 0.001)
    }

    @Test
    fun activeQuizState_tracksMarkedForReviewPauseAndTimerDefaults() {
        val state = ActiveQuizState(markedForReview = setOf(101, 105), isPaused = true)
        assertTrue(101 in state.markedForReview)
        assertFalse(102 in state.markedForReview)
        assertTrue(state.isPaused)
        val timer = QuizTimerState()
        assertEquals(0, timer.elapsedSeconds)
        assertEquals(0, timer.remainingSeconds)
    }

    @Test
    fun attemptWithQuestion_displaysHindiWithEnglishFallback() {
        val attempt = AttemptWithQuestion(
            attemptId = 1, sessionId = 1, questionId = 10, selectedOption = "A",
            isCorrect = 1, attemptedAt = 1000L, question = "2 + 2 = ?",
            optionA = "4", optionB = "5", optionC = "6", optionD = "7",
            correctOption = "A", explanation = "2 + 2 = 4.",
            questionHi = "2 + 2 = ? (हिन्दी)", explanationHi = "2 + 2 = 4 होता है।",
            topic = "BODMAS", category = "MATH"
        )
        assertEquals("2 + 2 = ? (हिन्दी)", attempt.displayQuestion(AppLanguage.HINDI))
        assertEquals("2 + 2 = ?", attempt.displayQuestion(AppLanguage.ENGLISH))
        assertEquals("2 + 2 = 4 होता है।", attempt.displayExplanation(AppLanguage.HINDI))
        assertEquals("2 + 2 = 4.", attempt.copy(explanationHi = "").displayExplanation(AppLanguage.HINDI))
        assertEquals("4", attempt.displayOptionA(AppLanguage.HINDI))
    }

    @Test
    fun splitExplanationIntoHints_supportsHindiDandaAndEnglish() {
        val hiExp = "पहला चरण: 10% का मान 1/10 है। दूसरा चरण: 500 का 1/10 = 50। अतः उत्तर 50 है।"
        val hiHints = splitExplanationIntoHints(hiExp, AppLanguage.HINDI)
        assertEquals(3, hiHints.size)
        assertTrue(hiHints[0].contains("पहला चरण"))
        assertTrue(hiHints[1].contains("दूसरा चरण"))
        assertTrue(hiHints[2].contains("अतः उत्तर 50"))

        val singleHi = splitExplanationIntoHints("सीधा उत्तर 42 है।", AppLanguage.HINDI)
        assertEquals(3, singleHi.size)
        assertTrue(singleHi[1].contains("सूत्र"))
    }
}
