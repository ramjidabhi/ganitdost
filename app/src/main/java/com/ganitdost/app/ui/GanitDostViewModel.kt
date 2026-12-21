package com.ganitdost.app.ui

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ganitdost.app.GanitDostApp
import com.ganitdost.app.data.local.AttemptEntity
import com.ganitdost.app.data.local.AttemptWithQuestion
import com.ganitdost.app.data.local.BookmarkEntity
import com.ganitdost.app.data.local.MistakeVaultEntity
import com.ganitdost.app.data.local.QuestionEntity
import com.ganitdost.app.data.local.SubcategoryEntity
import com.ganitdost.app.data.local.TestSessionEntity
import com.ganitdost.app.data.local.WeakTopicStat
import com.ganitdost.app.data.model.ExamCatalog
import com.ganitdost.app.data.model.ExamProfile
import com.ganitdost.app.data.prefs.AppLanguage
import com.ganitdost.app.data.prefs.ReminderSlot
import com.ganitdost.app.data.prefs.UserPrefsState
import com.ganitdost.app.data.sync.CloudSyncScheduler
import com.ganitdost.app.data.sync.GoogleSheetsSyncManager
import com.ganitdost.app.data.sync.SyncResult
import com.ganitdost.app.notifications.StudyReminderScheduler
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class StudyMode { PRACTICE, MOCK }

data class QuizTimerState(
    val elapsedSeconds: Int = 0,
    val remainingSeconds: Int = 0
)

data class ActiveQuizState(
    val title: String = "",
    val mode: StudyMode = StudyMode.PRACTICE,
    val sessionType: String = "PRACTICE", // PRACTICE, MOCK, QUICK, MISTAKE_VAULT
    val categoryFilter: String = "ALL",
    val questions: List<QuestionEntity> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptions: Map<Int, String> = emptyMap(), // questionId -> "A".."E"
    val revealedAnswers: Set<Int> = emptySet(), // questionIds revealed in practice mode
    val hintSteps: Map<Int, Int> = emptyMap(), // questionId -> 0..3
    val markedForReview: Set<Int> = emptySet(),
    val negativeMarking: Double = 0.0,
    val elapsedSeconds: Int = 0,
    val remainingSeconds: Int = 0,
    val isPaused: Boolean = false,
    val isFinished: Boolean = false,
    val lastSessionId: Long? = null,
    val score: Double = 0.0,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val skippedCount: Int = 0
)

data class QuizDraft(
    val title: String,
    val mode: StudyMode,
    val sessionType: String,
    val categoryFilter: String,
    val questionIds: List<Int>,
    val currentIndex: Int,
    val selectedOptions: Map<Int, String>,
    val revealedAnswers: Set<Int>,
    val hintSteps: Map<Int, Int>,
    val markedForReview: Set<Int>,
    val negativeMarking: Double,
    val elapsedSeconds: Int,
    val remainingSeconds: Int,
    val isPaused: Boolean
)

@OptIn(ExperimentalCoroutinesApi::class)
class GanitDostViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as GanitDostApp
    private val dao = app.database.dao()
    private val prefs = app.preferences
    private val syncManager = app.syncManager
    private val gson = Gson()

    val prefsState: StateFlow<UserPrefsState> = prefs.state
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserPrefsState())

    val allSubcategories: StateFlow<List<SubcategoryEntity>> = dao.observeSubcategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeExam: StateFlow<ExamProfile> = prefsState
        .combine(allSubcategories) { p, _ -> ExamCatalog.findById(p.selectedExamId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ExamCatalog.ALL_EXAMS_PROFILE)

    val subcategories: StateFlow<List<SubcategoryEntity>> = combine(
        allSubcategories,
        prefsState
    ) { all, p ->
        val englishHindiOnly = all.filter { !it.id.startsWith("csv_") }
        val exam = ExamCatalog.findById(p.selectedExamId)
        if (exam.id == "ALL") englishHindiOnly else englishHindiOnly.filter { exam.matchesSubcategory(it) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalQuestions: StateFlow<Int> = combine(
        dao.observeTotalQuestionCount(),
        subcategories,
        prefsState
    ) { dbTotal, examSubs, p ->
        val exam = ExamCatalog.findById(p.selectedExamId)
        if (exam.id == "ALL" || examSubs.isEmpty()) dbTotal else examSubs.sumOf { it.questionCount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 34020)

    val solvedCount: StateFlow<Int> = combine(subcategories, prefsState) { examSubs, p ->
        val exam = ExamCatalog.findById(p.selectedExamId)
        if (exam.id == "ALL" || examSubs.isEmpty()) emptyList() else examSubs.map { it.id }
    }.flatMapLatest { scopedIds ->
        if (scopedIds.isEmpty()) dao.observeSolvedCount()
        else dao.observeSolvedCountForSubcategories(scopedIds)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val mistakeVaultCount: StateFlow<Int> = dao.observeMistakeVaultCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val bookmarkCount: StateFlow<Int> = dao.observeBookmarkCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val bookmarkedIds: StateFlow<List<Int>> = dao.observeBookmarkedIds()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarkedQuestions: StateFlow<List<QuestionEntity>> = dao.observeBookmarkedQuestions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mistakeVaultQuestions: StateFlow<List<QuestionEntity>> = dao.observeMistakeVaultQuestions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val testSessions: StateFlow<List<TestSessionEntity>> = dao.observeTestSessions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val weakestTopics: StateFlow<List<WeakTopicStat>> = combine(subcategories, prefsState) { examSubs, p ->
        val exam = ExamCatalog.findById(p.selectedExamId)
        if (exam.id == "ALL" || examSubs.isEmpty()) emptyList() else examSubs.map { it.id }
    }.flatMapLatest { scopedIds ->
        if (scopedIds.isEmpty()) dao.observeWeakestTopics()
        else dao.observeWeakestTopicsForSubcategories(scopedIds)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unsyncedCount: StateFlow<Int> = dao.observeUnsyncedCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _quizState = MutableStateFlow<ActiveQuizState?>(null)
    val quizState: StateFlow<ActiveQuizState?> = _quizState

    private val _quizTimer = MutableStateFlow(QuizTimerState())
    val quizTimer: StateFlow<QuizTimerState> = _quizTimer

    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage: StateFlow<String?> = _syncMessage

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing

    private val _sessionReview = MutableStateFlow<List<AttemptWithQuestion>>(emptyList())
    val sessionReview: StateFlow<List<AttemptWithQuestion>> = _sessionReview

    private var timerJob: Job? = null
    private var profileSaveJob: Job? = null
    private var isFinishingQuiz = false
    private var isStartingQuiz = false

    init {
        viewModelScope.launch {
            val p = prefs.state.first()
            val hasNotifPerm = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(app, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            if (p.remindersMasterEnabled && hasNotifPerm) {
                StudyReminderScheduler.rescheduleAll(app, p)
            }
            if (GoogleSheetsSyncManager.validateBackupPhone(p.userPhone) == null) {
                CloudSyncScheduler.enqueueWhenOnline(app)
            }
            restoreQuizDraftIfPresent()
        }
    }

    private fun persistQuizDraft() {
        val state = _quizState.value ?: return
        if (state.isFinished || state.questions.isEmpty()) return
        val timer = _quizTimer.value
        val draft = QuizDraft(
            title = state.title,
            mode = state.mode,
            sessionType = state.sessionType,
            categoryFilter = state.categoryFilter,
            questionIds = state.questions.map { it.id },
            currentIndex = state.currentIndex,
            selectedOptions = state.selectedOptions,
            revealedAnswers = state.revealedAnswers,
            hintSteps = state.hintSteps,
            markedForReview = state.markedForReview,
            negativeMarking = state.negativeMarking,
            elapsedSeconds = timer.elapsedSeconds,
            remainingSeconds = timer.remainingSeconds,
            isPaused = state.isPaused
        )
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { prefs.saveQuizDraft(gson.toJson(draft)) }
        }
    }

    private suspend fun restoreQuizDraftIfPresent() {
        if (_quizState.value != null) return
        val raw = runCatching { prefs.getQuizDraft() }.getOrDefault("")
        if (raw.isBlank()) return
        val draft = runCatching { gson.fromJson(raw, QuizDraft::class.java) }.getOrNull() ?: return
        if (draft.questionIds.isEmpty()) return
        val questions = withContext(Dispatchers.IO) {
            val byId = draft.questionIds.chunked(500).flatMap { dao.getQuestionsByIds(it) }.associateBy { it.id }
            draft.questionIds.mapNotNull { byId[it] }
        }
        if (questions.isEmpty()) {
            prefs.clearQuizDraft()
            return
        }
        launchQuiz(
            title = draft.title,
            mode = draft.mode,
            sessionType = draft.sessionType,
            categoryFilter = draft.categoryFilter,
            questions = questions,
            negativeMarking = draft.negativeMarking,
            initialIndex = draft.currentIndex.coerceIn(0, questions.lastIndex),
            initialSelected = draft.selectedOptions,
            initialRevealed = draft.revealedAnswers,
            initialHints = draft.hintSteps,
            initialMarked = draft.markedForReview,
            initialElapsed = draft.elapsedSeconds,
            initialRemaining = draft.remainingSeconds,
            initialPaused = draft.isPaused
        )
    }

    fun clearSyncMessage() {
        _syncMessage.value = null
    }

    private suspend fun fetchNonRepeatingQuestions(
        categoryFilter: String,
        subcategoryIds: List<String>,
        limit: Int,
        unattemptedOnly: Boolean
    ): List<QuestionEntity> = withContext(Dispatchers.IO) {
        val currentExam = ExamCatalog.findById(prefs.state.first().selectedExamId)
        val allSubs = allSubcategories.value.ifEmpty { dao.observeSubcategories().first() }
            .filter { !it.id.startsWith("csv_") }
        val scopedIds = if (subcategoryIds.isNotEmpty()) {
            subcategoryIds
        } else {
            val examSubs = if (currentExam.id == "ALL") {
                allSubs
            } else {
                allSubs.filter { currentExam.matchesSubcategory(it) }
            }
            val filtered = if (categoryFilter == "ALL") examSubs else examSubs.filter { it.category == categoryFilter }
            filtered.map { it.id }
        }
        val useScoped = (scopedIds.isNotEmpty() && currentExam.id != "ALL") || subcategoryIds.isNotEmpty()

        suspend fun loadShuffledByIds(ids: List<Int>, takeCount: Int): List<QuestionEntity> {
            if (ids.isEmpty() || takeCount <= 0) return emptyList()
            val picked = ids.shuffled().take(takeCount)
            val byId = picked.chunked(500).flatMap { dao.getQuestionsByIds(it) }.associateBy { it.id }
            return picked.mapNotNull { byId[it] }
        }

        if (!unattemptedOnly) {
            val allIds = if (!useScoped) {
                dao.getQuestionIdsByCategory(categoryFilter)
            } else {
                dao.getQuestionIdsForSubcategories(scopedIds)
            }
            return@withContext loadShuffledByIds(allIds, limit)
        }

        val freshIds = if (!useScoped) {
            dao.getUnattemptedQuestionIdsByCategory(categoryFilter)
        } else {
            dao.getUnattemptedQuestionIdsForSubcategories(scopedIds)
        }
        if (freshIds.size >= limit) {
            return@withContext loadShuffledByIds(freshIds, limit)
        }

        val freshSet = freshIds.toHashSet()
        val allIds = if (!useScoped) {
            dao.getQuestionIdsByCategory(categoryFilter)
        } else {
            dao.getQuestionIdsForSubcategories(scopedIds)
        }
        val fallbackIds = allIds.filter { it !in freshSet }.shuffled().take(limit - freshIds.size)
        loadShuffledByIds(freshIds.shuffled() + fallbackIds, limit)
    }

    fun startTopicQuiz(
        subcategory: SubcategoryEntity,
        count: Int = 15,
        onStarted: () -> Unit
    ) {
        if (isStartingQuiz) return
        isStartingQuiz = true
        viewModelScope.launch {
            try {
                val qs = fetchNonRepeatingQuestions(
                    categoryFilter = subcategory.category,
                    subcategoryIds = listOf(subcategory.id),
                    limit = count,
                    unattemptedOnly = true
                )
                if (qs.isNotEmpty()) {
                    val exam = ExamCatalog.findById(prefsState.value.selectedExamId)
                    val title = if (exam.id == "ALL") {
                        subcategory.name
                    } else {
                        "${exam.name} · ${subcategory.name}"
                    }
                    launchQuiz(
                        title = title,
                        mode = StudyMode.PRACTICE,
                        sessionType = "PRACTICE",
                        categoryFilter = subcategory.category,
                        questions = qs
                    )
                    onStarted()
                } else {
                    _syncMessage.value = "No questions available for ${subcategory.name}."
                }
            } finally {
                isStartingQuiz = false
            }
        }
    }

    fun startTrendingDemoQuiz(onStarted: () -> Unit) {
        if (isStartingQuiz) return
        isStartingQuiz = true
        viewModelScope.launch {
            try {
                val currentExam = ExamCatalog.findById(prefs.state.first().selectedExamId)
                val allSubs = allSubcategories.value.ifEmpty { dao.observeSubcategories().first() }
                    .filter { !it.id.startsWith("csv_") }
                val examSubs = if (currentExam.id == "ALL") {
                    allSubs
                } else {
                    allSubs.filter { currentExam.matchesSubcategory(it) }
                }

                // Trending Reasoning topics: Number Series (1), Letter Series (2), Coding-Decoding (3),
                // Analogy (4), Odd One Out (5), Blood Relations (6), Directions (7),
                // Missing Number (16), Mirror & Water Image (24), Dice & Cubes (28)
                val trendingReasoningNums = setOf(1, 2, 3, 4, 5, 6, 7, 16, 24, 28)
                val trendingMathNums = setOf(1, 9, 10, 14, 17, 19, 21)

                val reasoningSubs = examSubs.filter { it.category == "REASONING" }
                val targetSubs = if (reasoningSubs.isNotEmpty()) {
                    val trending = reasoningSubs.filter { sub ->
                        val num = sub.id.removePrefix("reasoning_").take(2).toIntOrNull()
                        num in trendingReasoningNums
                    }
                    trending.ifEmpty { reasoningSubs }
                } else {
                    val mathSubs = examSubs.filter { it.category == "MATH" }
                    val trending = mathSubs.filter { sub ->
                        val num = sub.id.removePrefix("math_").take(2).toIntOrNull()
                        num in trendingMathNums
                    }
                    trending.ifEmpty { mathSubs }
                }

                val qs = withContext(Dispatchers.IO) {
                    val picked = mutableListOf<QuestionEntity>()
                    val shuffledSubs = targetSubs.shuffled()
                    // Pick 1 unattempted question per trending topic first for broad variety
                    for (sub in shuffledSubs) {
                        if (picked.size >= 10) break
                        val one = fetchNonRepeatingQuestions(
                            categoryFilter = sub.category,
                            subcategoryIds = listOf(sub.id),
                            limit = 1,
                            unattemptedOnly = true
                        )
                        picked.addAll(one)
                    }
                    if (picked.size < 10 && targetSubs.isNotEmpty()) {
                        val existingIds = picked.map { it.id }.toSet()
                        val extra = fetchNonRepeatingQuestions(
                            categoryFilter = targetSubs.first().category,
                            subcategoryIds = targetSubs.map { it.id },
                            limit = 10 - picked.size + 5,
                            unattemptedOnly = true
                        ).filter { it.id !in existingIds }.take(10 - picked.size)
                        picked.addAll(extra)
                    }
                    picked
                }

                if (qs.isNotEmpty()) {
                    launchQuiz(
                        title = "Trending 10Q Demo",
                        mode = StudyMode.PRACTICE,
                        sessionType = "DEMO",
                        categoryFilter = if (reasoningSubs.isNotEmpty()) "REASONING" else "MATH",
                        questions = qs
                    )
                    onStarted()
                } else {
                    _syncMessage.value = "No demo questions found for this exam."
                }
            } finally {
                isStartingQuiz = false
            }
        }
    }

    fun startDailyChallenge(onStarted: () -> Unit) {
        if (isStartingQuiz) return
        isStartingQuiz = true
        viewModelScope.launch {
            try {
                val qs = fetchNonRepeatingQuestions(
                    categoryFilter = "ALL",
                    subcategoryIds = emptyList(),
                    limit = 10,
                    unattemptedOnly = true
                )
                if (qs.isNotEmpty()) {
                    launchQuiz(
                        title = "Daily 10Q Challenge",
                        mode = StudyMode.MOCK,
                        sessionType = "DAILY_CHALLENGE",
                        categoryFilter = "ALL",
                        questions = qs
                    )
                    onStarted()
                } else {
                    _syncMessage.value = "No questions available for Daily Challenge."
                }
            } finally {
                isStartingQuiz = false
            }
        }
    }

    fun startQuickPractice(category: String = "ALL", count: Int = 25, onStarted: () -> Unit) {
        if (isStartingQuiz) return
        isStartingQuiz = true
        viewModelScope.launch {
            try {
                val qs = fetchNonRepeatingQuestions(
                    categoryFilter = category,
                    subcategoryIds = emptyList(),
                    limit = count,
                    unattemptedOnly = true
                )
                if (qs.isNotEmpty()) {
                    launchQuiz(
                        title = when (category) {
                            "MATH" -> "Quick Math Practice"
                            "REASONING" -> "Quick Reasoning Practice"
                            else -> "Quick Mixed Practice"
                        },
                        mode = StudyMode.PRACTICE,
                        sessionType = "QUICK",
                        categoryFilter = category,
                        questions = qs
                    )
                    onStarted()
                } else {
                    _syncMessage.value = "No questions found for this exam selection."
                }
            } finally {
                isStartingQuiz = false
            }
        }
    }

    fun startCustomTest(
        subcategoryIds: List<String>,
        mode: StudyMode,
        questionCount: Int,
        categoryFilter: String,
        unattemptedOnly: Boolean = true,
        negativeMarking: Double = 0.0,
        onStarted: () -> Unit
    ) {
        if (isStartingQuiz) return
        isStartingQuiz = true
        viewModelScope.launch {
            try {
                val qs = fetchNonRepeatingQuestions(
                    categoryFilter = categoryFilter,
                    subcategoryIds = subcategoryIds,
                    limit = questionCount,
                    unattemptedOnly = unattemptedOnly
                )
                if (qs.isNotEmpty()) {
                    val title = if (mode == StudyMode.MOCK) "Mock Exam ($questionCount Qs)" else "Topic Practice ($questionCount Qs)"
                    launchQuiz(
                        title = title,
                        mode = mode,
                        sessionType = if (mode == StudyMode.MOCK) "MOCK" else "PRACTICE",
                        categoryFilter = categoryFilter,
                        questions = qs,
                        negativeMarking = if (mode == StudyMode.MOCK) negativeMarking else 0.0
                    )
                    onStarted()
                } else {
                    _syncMessage.value = "No questions found for the selected topics."
                }
            } finally {
                isStartingQuiz = false
            }
        }
    }

    fun startMistakeVaultQuiz(onStarted: () -> Unit) {
        if (isStartingQuiz) return
        isStartingQuiz = true
        viewModelScope.launch {
            try {
                val qs = withContext(Dispatchers.IO) {
                    dao.getMistakeVaultQuestions(50)
                }
                if (qs.isNotEmpty()) {
                    launchQuiz(
                        title = "Mistake Vault Revision",
                        mode = StudyMode.PRACTICE,
                        sessionType = "MISTAKE_VAULT",
                        categoryFilter = "VAULT",
                        questions = qs
                    )
                    onStarted()
                } else {
                    _syncMessage.value = "Your Mistake Vault is empty!"
                }
            } finally {
                isStartingQuiz = false
            }
        }
    }

    private fun launchQuiz(
        title: String,
        mode: StudyMode,
        sessionType: String,
        categoryFilter: String,
        questions: List<QuestionEntity>,
        negativeMarking: Double = 0.0,
        initialIndex: Int = 0,
        initialSelected: Map<Int, String> = emptyMap(),
        initialRevealed: Set<Int> = emptySet(),
        initialHints: Map<Int, Int> = emptyMap(),
        initialMarked: Set<Int> = emptySet(),
        initialElapsed: Int = 0,
        initialRemaining: Int? = null,
        initialPaused: Boolean = false
    ) {
        timerJob?.cancel()
        isFinishingQuiz = false
        val mockSeconds = initialRemaining ?: (questions.size * 60) // 1 min per question in Mock Exam
        _quizTimer.value = QuizTimerState(
            elapsedSeconds = initialElapsed,
            remainingSeconds = if (mode == StudyMode.MOCK) mockSeconds else 0
        )
        _quizState.value = ActiveQuizState(
            title = title,
            mode = mode,
            sessionType = sessionType,
            categoryFilter = categoryFilter,
            questions = questions,
            currentIndex = initialIndex,
            selectedOptions = initialSelected,
            revealedAnswers = initialRevealed,
            hintSteps = initialHints,
            markedForReview = initialMarked,
            negativeMarking = negativeMarking,
            elapsedSeconds = initialElapsed,
            remainingSeconds = if (mode == StudyMode.MOCK) mockSeconds else 0,
            isPaused = initialPaused
        )
        persistQuizDraft()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val current = _quizState.value ?: break
                if (current.isFinished) break
                if (current.isPaused) continue
                if (current.mode == StudyMode.MOCK) {
                    val prevRem = _quizTimer.value.remainingSeconds
                    val nextRem = (prevRem - 1).coerceAtLeast(0)
                    _quizTimer.update {
                        it.copy(
                            elapsedSeconds = it.elapsedSeconds + 1,
                            remainingSeconds = nextRem
                        )
                    }
                    if (nextRem == 0) {
                        finishQuiz()
                        break
                    }
                } else {
                    _quizTimer.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
                }
                if (_quizTimer.value.elapsedSeconds % 5 == 0) {
                    persistQuizDraft()
                }
            }
        }
    }

    fun toggleQuizPause() {
        _quizState.update { state ->
            if (state == null || state.isFinished) return@update state
            state.copy(isPaused = !state.isPaused)
        }
        persistQuizDraft()
    }

    fun selectOption(questionId: Int, option: String) {
        _quizState.update { state ->
            if (state == null || state.isFinished) return@update state
            val updated = state.selectedOptions.toMutableMap()
            updated[questionId] = option
            val revealed = if (state.mode == StudyMode.PRACTICE) {
                state.revealedAnswers + questionId
            } else {
                state.revealedAnswers
            }
            state.copy(selectedOptions = updated, revealedAnswers = revealed)
        }
        persistQuizDraft()
    }

    fun revealNextHint(questionId: Int) {
        _quizState.update { state ->
            if (state == null) return@update state
            val current = state.hintSteps[questionId] ?: 0
            if (current >= 3) return@update state
            state.copy(hintSteps = state.hintSteps + (questionId to current + 1))
        }
        persistQuizDraft()
    }

    fun toggleMarkForReview(questionId: Int) {
        _quizState.update { state ->
            if (state == null || state.isFinished) return@update state
            val next = if (questionId in state.markedForReview) {
                state.markedForReview - questionId
            } else {
                state.markedForReview + questionId
            }
            state.copy(markedForReview = next)
        }
        persistQuizDraft()
    }

    fun goToQuestion(index: Int) {
        _quizState.update { state ->
            if (state == null) return@update state
            state.copy(currentIndex = index.coerceIn(0, (state.questions.size - 1).coerceAtLeast(0)))
        }
        persistQuizDraft()
    }

    fun nextQuestion() {
        val state = _quizState.value ?: return
        if (state.currentIndex < state.questions.size - 1) {
            goToQuestion(state.currentIndex + 1)
        }
    }

    fun previousQuestion() {
        val state = _quizState.value ?: return
        if (state.currentIndex > 0) {
            goToQuestion(state.currentIndex - 1)
        }
    }

    fun finishQuiz() {
        val state = _quizState.value ?: return
        if (state.isFinished || isFinishingQuiz) return
        isFinishingQuiz = true
        timerJob?.cancel()
        val finalElapsed = _quizTimer.value.elapsedSeconds
        val finalRemaining = _quizTimer.value.remainingSeconds

        viewModelScope.launch {
            val now = System.currentTimeMillis()
            var correct = 0
            var wrong = 0
            var skipped = 0

            state.questions.forEach { q ->
                val sel = state.selectedOptions[q.id]
                when {
                    sel == null || sel == "E" -> skipped++
                    sel == q.correctOption -> correct++
                    else -> wrong++
                }
            }

            val score = (correct * 1.0) - (wrong * state.negativeMarking)
            val attempted = correct + wrong
            val accuracy = if (attempted > 0) (correct * 100.0 / attempted) else 0.0

            val sessionId = withContext(Dispatchers.IO) {
                val id = dao.insertSession(
                    TestSessionEntity(
                        title = state.title,
                        mode = state.sessionType,
                        categoryFilter = state.categoryFilter,
                        totalQuestions = state.questions.size,
                        correctCount = correct,
                        wrongCount = wrong,
                        skippedCount = skipped,
                        score = score,
                        accuracy = accuracy,
                        durationSec = finalElapsed,
                        createdAt = now,
                        synced = 0
                    )
                )

                val attempts = state.questions.mapNotNull { q ->
                    val sel = state.selectedOptions[q.id] ?: "E"
                    val isCorr = if (sel == q.correctOption) 1 else 0
                    if (sel != "E") {
                        if (isCorr == 0) {
                            val existing = dao.getMistakeEntry(q.id)
                            dao.upsertMistake(
                                MistakeVaultEntity(
                                    questionId = q.id,
                                    wrongCount = (existing?.wrongCount ?: 0) + 1,
                                    lastWrongAt = now,
                                    resolved = 0,
                                    note = existing?.note.orEmpty(),
                                    synced = 0
                                )
                            )
                        } else if (state.sessionType == "MISTAKE_VAULT") {
                            dao.resolveMistake(q.id)
                        }
                    }
                    AttemptEntity(
                        sessionId = id.toInt(),
                        questionId = q.id,
                        selectedOption = sel,
                        isCorrect = isCorr,
                        attemptedAt = now,
                        synced = 0
                    )
                }
                dao.insertAttempts(attempts)
                id
            }

            prefs.clearQuizDraft()
            prefs.recordDailyActivity()
            if (state.sessionType == "DAILY_CHALLENGE") {
                prefs.markDailyChallengeCompleted()
            }

            _quizState.update {
                it?.copy(
                    isFinished = true,
                    lastSessionId = sessionId,
                    elapsedSeconds = finalElapsed,
                    remainingSeconds = finalRemaining,
                    score = score,
                    correctCount = correct,
                    wrongCount = wrong,
                    skippedCount = skipped
                )
            }

            // Auto-sync to Google Sheets whenever user has a valid backup mobile number
            val currentPrefs = prefs.state.first()
            if (currentPrefs.sheetsWebAppUrl.isNotBlank() && GoogleSheetsSyncManager.validateBackupPhone(currentPrefs.userPhone) == null) {
                CloudSyncScheduler.enqueueWhenOnline(app)
                syncNow(silentOnError = true)
            }
        }
    }

    fun closeQuiz() {
        timerJob?.cancel()
        isFinishingQuiz = false
        _quizState.value = null
        viewModelScope.launch(Dispatchers.IO) {
            prefs.clearQuizDraft()
        }
    }

    fun toggleBookmark(questionId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            if (dao.isBookmarked(questionId)) {
                dao.deleteBookmark(questionId)
            } else {
                dao.insertBookmark(BookmarkEntity(questionId = questionId, createdAt = System.currentTimeMillis()))
            }
        }
    }

    fun resolveMistake(questionId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            dao.resolveMistake(questionId)
        }
    }

    fun loadSessionReview(sessionId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            _sessionReview.value = dao.getAttemptsForSession(sessionId)
        }
    }

    // Preferences & Settings actions
    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { prefs.setDarkMode(enabled) }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { prefs.setLanguage(language) }
    }

    fun updateProfile(name: String, phone: String, pin: String = "") {
        profileSaveJob = viewModelScope.launch {
            val cleaned = if (phone.isBlank()) "" else GoogleSheetsSyncManager.normalizePhone(phone).ifBlank { phone.trim() }
            val cleanedPin = pin.filter { it.isDigit() }.take(4)
            prefs.updateProfile(name, cleaned, cleanedPin)
            val p = prefs.state.first()
            if (GoogleSheetsSyncManager.validateBackupPhone(p.userPhone) == null && cleanedPin.length == 4) {
                prefs.setSheetsConfig(p.sheetsWebAppUrl, true)
                CloudSyncScheduler.enqueueWhenOnline(app)
            } else {
                prefs.setSheetsConfig(p.sheetsWebAppUrl, false)
                CloudSyncScheduler.cancel(app)
            }
        }
    }

    fun markNotificationPermissionAsked() {
        viewModelScope.launch {
            prefs.markNotificationPermissionAsked()
            val p = prefs.state.first()
            val hasNotifPerm = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(app, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            if (p.remindersMasterEnabled && hasNotifPerm) {
                StudyReminderScheduler.rescheduleAll(app, p)
            }
        }
    }

    fun selectExam(examId: String) {
        viewModelScope.launch { prefs.setSelectedExam(examId) }
    }

    fun recordSpeedGymScore(score: Int) {
        viewModelScope.launch {
            prefs.updateSpeedGymBest(score)
            prefs.clearQuizDraft()
            prefs.recordDailyActivity()
        }
    }

    fun setMasterReminders(enabled: Boolean) {
        viewModelScope.launch {
            prefs.setMasterReminders(enabled)
            StudyReminderScheduler.rescheduleAll(app, prefs.state.first())
        }
    }

    fun updateReminder(slot: ReminderSlot) {
        viewModelScope.launch {
            prefs.updateReminder(slot)
            StudyReminderScheduler.rescheduleAll(app, prefs.state.first())
        }
    }

    fun syncNow(silentOnError: Boolean = false) {
        viewModelScope.launch {
            _isSyncing.value = true
            profileSaveJob?.join()
            val currentPrefs = prefs.state.first()
            val result = syncManager.syncToSheets(currentPrefs)
            when (result) {
                is SyncResult.Success -> {
                    prefs.setLastSyncTime(System.currentTimeMillis())
                    _syncMessage.value = result.message
                }
                is SyncResult.Error -> {
                    if (!silentOnError) {
                        _syncMessage.value = result.message
                    }
                }
            }
            _isSyncing.value = false
        }
    }

    fun restoreFromSheets() {
        viewModelScope.launch {
            _isSyncing.value = true
            profileSaveJob?.join()
            val currentPrefs = prefs.state.first()
            val result = syncManager.restoreFromSheets(currentPrefs)
            _syncMessage.value = when (result) {
                is SyncResult.Success -> result.message
                is SyncResult.Error -> result.message
            }
            _isSyncing.value = false
        }
    }
}
