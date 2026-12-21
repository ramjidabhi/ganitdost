package com.ganitdost.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.ganitdost.app.data.prefs.AppLanguage

@Entity(tableName = "subcategories")
data class SubcategoryEntity(
    @PrimaryKey val id: String,
    val category: String, // "MATH" or "REASONING"
    val name: String,
    val questionCount: Int,
    val sortOrder: Int
)

@Entity(
    tableName = "questions",
    indices = [
        Index(value = ["subcategoryId"], name = "index_questions_subcategoryId"),
        Index(value = ["category"], name = "index_questions_category")
    ]
)
data class QuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val subcategoryId: String,
    val category: String,
    val topic: String,
    val subPattern: String,
    val question: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctOption: String,
    val explanation: String,
    @ColumnInfo(defaultValue = "") val questionHi: String = "",
    @ColumnInfo(defaultValue = "") val optionAHi: String = "",
    @ColumnInfo(defaultValue = "") val optionBHi: String = "",
    @ColumnInfo(defaultValue = "") val optionCHi: String = "",
    @ColumnInfo(defaultValue = "") val optionDHi: String = "",
    @ColumnInfo(defaultValue = "") val explanationHi: String = ""
) {
    fun displayQuestion(lang: AppLanguage): String =
        if (lang == AppLanguage.HINDI && questionHi.isNotBlank()) questionHi else question

    fun displayOptionA(lang: AppLanguage): String =
        if (lang == AppLanguage.HINDI && optionAHi.isNotBlank()) optionAHi else optionA

    fun displayOptionB(lang: AppLanguage): String =
        if (lang == AppLanguage.HINDI && optionBHi.isNotBlank()) optionBHi else optionB

    fun displayOptionC(lang: AppLanguage): String =
        if (lang == AppLanguage.HINDI && optionCHi.isNotBlank()) optionCHi else optionC

    fun displayOptionD(lang: AppLanguage): String =
        if (lang == AppLanguage.HINDI && optionDHi.isNotBlank()) optionDHi else optionD

    fun displayExplanation(lang: AppLanguage): String =
        if (lang == AppLanguage.HINDI && explanationHi.isNotBlank()) explanationHi else explanation
}

@Entity(tableName = "test_sessions")
data class TestSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val mode: String, // "PRACTICE", "MOCK", "QUICK", "MISTAKE_VAULT"
    val categoryFilter: String,
    val totalQuestions: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val skippedCount: Int,
    val score: Double,
    val accuracy: Double,
    val durationSec: Int,
    val createdAt: Long,
    val synced: Int = 0
)

@Entity(
    tableName = "attempts",
    indices = [
        Index(value = ["sessionId"], name = "index_attempts_sessionId"),
        Index(value = ["questionId"], name = "index_attempts_questionId")
    ]
)
data class AttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sessionId: Int,
    val questionId: Int,
    val selectedOption: String, // "A", "B", "C", "D", or "E" (skipped)
    val isCorrect: Int, // 0 or 1
    val attemptedAt: Long,
    val synced: Int = 0
)

@Entity(tableName = "mistake_vault")
data class MistakeVaultEntity(
    @PrimaryKey val questionId: Int,
    val wrongCount: Int,
    val lastWrongAt: Long,
    val resolved: Int = 0,
    val note: String = "",
    val synced: Int = 0
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val questionId: Int,
    val note: String = "",
    val createdAt: Long
)
