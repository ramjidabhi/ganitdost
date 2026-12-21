package com.ganitdost.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ganitdost.app.data.prefs.AppLanguage
import kotlinx.coroutines.flow.Flow

data class AttemptWithQuestion(
    val attemptId: Int,
    val sessionId: Int,
    val questionId: Int,
    val selectedOption: String,
    val isCorrect: Int,
    val attemptedAt: Long,
    val question: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctOption: String,
    val explanation: String,
    val questionHi: String = "",
    val optionAHi: String = "",
    val optionBHi: String = "",
    val optionCHi: String = "",
    val optionDHi: String = "",
    val explanationHi: String = "",
    val topic: String,
    val category: String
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

data class WeakTopicStat(
    val subcategoryId: String,
    val name: String,
    val category: String,
    val attemptedCount: Int,
    val correctCount: Int
) {
    val accuracyPercent: Int
        get() = if (attemptedCount > 0) ((correctCount * 100.0) / attemptedCount).toInt() else 0
}

@Dao
interface GanitDostDao {

    @Query("SELECT * FROM subcategories ORDER BY category ASC, sortOrder ASC")
    fun observeSubcategories(): Flow<List<SubcategoryEntity>>

    @Query("SELECT * FROM subcategories WHERE category = :category ORDER BY sortOrder ASC")
    suspend fun getSubcategoriesByCategory(category: String): List<SubcategoryEntity>

    @Query("SELECT COUNT(*) FROM questions")
    fun observeTotalQuestionCount(): Flow<Int>

    @Query("SELECT COUNT(DISTINCT questionId) FROM attempts WHERE selectedOption != 'E'")
    fun observeSolvedCount(): Flow<Int>

    @Query(
        """
        SELECT COUNT(DISTINCT a.questionId)
        FROM attempts a
        INNER JOIN questions q ON a.questionId = q.id
        WHERE a.selectedOption != 'E' AND q.subcategoryId IN (:subcategoryIds)
        """
    )
    fun observeSolvedCountForSubcategories(subcategoryIds: List<String>): Flow<Int>

    @Query("SELECT COUNT(*) FROM mistake_vault WHERE resolved = 0")
    fun observeMistakeVaultCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM bookmarks")
    fun observeBookmarkCount(): Flow<Int>

    @Query(
        """
        SELECT s.id AS subcategoryId, s.name AS name, s.category AS category,
               COUNT(a.id) AS attemptedCount,
               SUM(a.isCorrect) AS correctCount
        FROM attempts a
        INNER JOIN questions q ON a.questionId = q.id
        INNER JOIN subcategories s ON q.subcategoryId = s.id
        WHERE a.selectedOption != 'E'
        GROUP BY s.id
        HAVING attemptedCount >= 3
        ORDER BY (CAST(correctCount AS REAL) / attemptedCount) ASC
        LIMIT 3
        """
    )
    fun observeWeakestTopics(): Flow<List<WeakTopicStat>>

    @Query(
        """
        SELECT s.id AS subcategoryId, s.name AS name, s.category AS category,
               COUNT(a.id) AS attemptedCount,
               SUM(a.isCorrect) AS correctCount
        FROM attempts a
        INNER JOIN questions q ON a.questionId = q.id
        INNER JOIN subcategories s ON q.subcategoryId = s.id
        WHERE a.selectedOption != 'E' AND s.id IN (:subcategoryIds)
        GROUP BY s.id
        HAVING attemptedCount >= 3
        ORDER BY (CAST(correctCount AS REAL) / attemptedCount) ASC
        LIMIT 3
        """
    )
    fun observeWeakestTopicsForSubcategories(subcategoryIds: List<String>): Flow<List<WeakTopicStat>>

    @Query(
        """
        SELECT id FROM questions
        WHERE subcategoryId IN (:subcategoryIds)
        AND NOT EXISTS (
            SELECT 1 FROM attempts a
            WHERE a.questionId = questions.id AND a.selectedOption != 'E'
        )
        """
    )
    suspend fun getUnattemptedQuestionIdsForSubcategories(
        subcategoryIds: List<String>
    ): List<Int>

    @Query(
        """
        SELECT id FROM questions
        WHERE (:category = 'ALL' OR category = :category)
        AND NOT EXISTS (
            SELECT 1 FROM attempts a
            WHERE a.questionId = questions.id AND a.selectedOption != 'E'
        )
        """
    )
    suspend fun getUnattemptedQuestionIdsByCategory(
        category: String
    ): List<Int>

    @Query("SELECT id FROM questions WHERE subcategoryId IN (:subcategoryIds)")
    suspend fun getQuestionIdsForSubcategories(
        subcategoryIds: List<String>
    ): List<Int>

    @Query("SELECT id FROM questions WHERE (:category = 'ALL' OR category = :category)")
    suspend fun getQuestionIdsByCategory(
        category: String
    ): List<Int>

    @Query("SELECT * FROM questions WHERE id IN (:ids)")
    suspend fun getQuestionsByIds(ids: List<Int>): List<QuestionEntity>

    @Query(
        """
        SELECT q.* FROM questions q
        INNER JOIN mistake_vault mv ON q.id = mv.questionId
        WHERE mv.resolved = 0
        ORDER BY mv.lastWrongAt DESC
        LIMIT :limit
        """
    )
    suspend fun getMistakeVaultQuestions(limit: Int = 50): List<QuestionEntity>

    @Query(
        """
        SELECT q.* FROM questions q
        INNER JOIN mistake_vault mv ON q.id = mv.questionId
        WHERE mv.resolved = 0
        ORDER BY mv.lastWrongAt DESC
        """
    )
    fun observeMistakeVaultQuestions(): Flow<List<QuestionEntity>>

    @Query(
        """
        SELECT q.* FROM questions q
        INNER JOIN bookmarks b ON q.id = b.questionId
        ORDER BY b.createdAt DESC
        """
    )
    fun observeBookmarkedQuestions(): Flow<List<QuestionEntity>>

    @Query("SELECT questionId FROM bookmarks")
    fun observeBookmarkedIds(): Flow<List<Int>>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE questionId = :questionId)")
    suspend fun isBookmarked(questionId: Int): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE questionId = :questionId")
    suspend fun deleteBookmark(questionId: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: TestSessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempts(attempts: List<AttemptEntity>)

    @Query("SELECT * FROM mistake_vault WHERE questionId = :questionId LIMIT 1")
    suspend fun getMistakeEntry(questionId: Int): MistakeVaultEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMistake(entry: MistakeVaultEntity)

    @Query("UPDATE mistake_vault SET resolved = 1, synced = 0 WHERE questionId = :questionId")
    suspend fun resolveMistake(questionId: Int)

    @Query("SELECT * FROM test_sessions ORDER BY createdAt DESC")
    fun observeTestSessions(): Flow<List<TestSessionEntity>>

    @Query(
        """
        SELECT a.id AS attemptId, a.sessionId, a.questionId, a.selectedOption, a.isCorrect, a.attemptedAt,
               q.question, q.optionA, q.optionB, q.optionC, q.optionD, q.correctOption, q.explanation,
               q.questionHi, q.optionAHi, q.optionBHi, q.optionCHi, q.optionDHi, q.explanationHi,
               q.topic, q.category
        FROM attempts a
        INNER JOIN questions q ON a.questionId = q.id
        WHERE a.sessionId = :sessionId
        ORDER BY a.id ASC
        """
    )
    suspend fun getAttemptsForSession(sessionId: Int): List<AttemptWithQuestion>

    // Sync helpers for Google Sheets
    @Query("SELECT * FROM test_sessions WHERE synced = 0")
    suspend fun getUnsyncedSessions(): List<TestSessionEntity>

    @Query("UPDATE test_sessions SET synced = 1 WHERE id IN (:ids)")
    suspend fun markSessionsSynced(ids: List<Int>)

    @Query("SELECT * FROM attempts WHERE synced = 0 LIMIT 500")
    suspend fun getUnsyncedAttempts(): List<AttemptEntity>

    @Query("UPDATE attempts SET synced = 1 WHERE id IN (:ids)")
    suspend fun markAttemptsSynced(ids: List<Int>)

    @Query("SELECT * FROM mistake_vault WHERE synced = 0")
    suspend fun getUnsyncedMistakes(): List<MistakeVaultEntity>

    @Query("UPDATE mistake_vault SET synced = 1 WHERE questionId IN (:ids)")
    suspend fun markMistakesSynced(ids: List<Int>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRestoredSessions(sessions: List<TestSessionEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRestoredMistakes(mistakes: List<MistakeVaultEntity>)

    @Query("SELECT * FROM test_sessions")
    suspend fun getAllSessionsOnce(): List<TestSessionEntity>

    @Query("SELECT (SELECT COUNT(*) FROM test_sessions WHERE synced = 0) + (SELECT COUNT(*) FROM mistake_vault WHERE synced = 0)")
    fun observeUnsyncedCount(): Flow<Int>
}
