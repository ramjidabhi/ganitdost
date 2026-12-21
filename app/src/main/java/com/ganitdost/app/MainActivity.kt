package com.ganitdost.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ganitdost.app.data.prefs.AppLanguage
import com.ganitdost.app.tts.TtsManager
import com.ganitdost.app.ui.GanitDostViewModel
import com.ganitdost.app.ui.i18n.stringsFor
import com.ganitdost.app.ui.i18n.tr
import com.ganitdost.app.ui.screens.BookmarksScreen
import com.ganitdost.app.ui.screens.ExamSelectorScreen
import com.ganitdost.app.ui.screens.FormulaDeckScreen
import com.ganitdost.app.ui.screens.HomeScreen
import com.ganitdost.app.ui.screens.LanguagePickerScreen
import com.ganitdost.app.ui.screens.MistakeVaultScreen
import com.ganitdost.app.ui.screens.PracticeSetupScreen
import com.ganitdost.app.ui.screens.QuizScreen
import com.ganitdost.app.ui.screens.SessionReviewScreen
import com.ganitdost.app.ui.screens.SettingsScreen
import com.ganitdost.app.ui.screens.SpeedGymScreen
import com.ganitdost.app.ui.screens.TestHistoryScreen
import com.ganitdost.app.ui.theme.GanitDostTheme
import com.ganitdost.app.ui.theme.NavyPrimary
import com.ganitdost.app.ui.theme.SaffronOrange
import kotlinx.coroutines.delay

private enum class MainTab { HOME, PRACTICE, BOOKMARKS, SETTINGS }
private enum class OverlayScreen { NONE, EXAM_PICKER, MISTAKE_VAULT, HISTORY, SESSION_REVIEW, QUIZ, SPEED_GYM, FORMULA_DECK }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GanitDostRoot()
        }
    }
}

@Composable
private fun GanitDostRoot(vm: GanitDostViewModel = viewModel()) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val ttsManager = remember { TtsManager(context) }
    DisposableEffect(Unit) {
        onDispose { ttsManager.shutdown() }
    }

    val prefs by vm.prefsState.collectAsState()
    val activeExam by vm.activeExam.collectAsState()
    val subcategories by vm.subcategories.collectAsState()
    val totalQuestions by vm.totalQuestions.collectAsState()
    val solvedCount by vm.solvedCount.collectAsState()
    val mistakeCount by vm.mistakeVaultCount.collectAsState()
    val bookmarkCount by vm.bookmarkCount.collectAsState()
    val bookmarkedIds by vm.bookmarkedIds.collectAsState()
    val testSessions by vm.testSessions.collectAsState()
    val weakestTopics by vm.weakestTopics.collectAsState()
    val quizState by vm.quizState.collectAsState()
    val syncMessage by vm.syncMessage.collectAsState()
    val isSyncing by vm.isSyncing.collectAsState()
    val unsyncedCount by vm.unsyncedCount.collectAsState()
    val ttsSpeaking by ttsManager.isSpeaking.collectAsState()
    val ttsFallbackNotice by ttsManager.fallbackNotice.collectAsState()

    val strings = remember(prefs.language) { stringsFor(prefs.language) }
    val snackbarHostState = remember { SnackbarHostState() }
    val activity = androidx.compose.ui.platform.LocalContext.current as? ComponentActivity
    val saveableStateHolder = rememberSaveableStateHolder()
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        vm.markNotificationPermissionAsked()
    }

    SideEffect {
        activity?.enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.parseColor("#071B3A")),
            navigationBarStyle = if (prefs.darkMode) {
                SystemBarStyle.dark(android.graphics.Color.parseColor("#131C31"))
            } else {
                SystemBarStyle.light(
                    android.graphics.Color.parseColor("#FFFFFF"),
                    android.graphics.Color.parseColor("#E2E8F0")
                )
            }
        )
    }

    LaunchedEffect(syncMessage) {
        syncMessage?.let {
            snackbarHostState.showSnackbar(
                message = it,
                duration = if (it.length > 55) SnackbarDuration.Long else SnackbarDuration.Short
            )
            vm.clearSyncMessage()
        }
    }

    LaunchedEffect(ttsFallbackNotice) {
        ttsFallbackNotice?.let {
            snackbarHostState.showSnackbar(
                message = it,
                duration = SnackbarDuration.Long
            )
            ttsManager.clearFallbackNotice()
        }
    }

    var currentTab by rememberSaveable { mutableStateOf(MainTab.HOME) }
    var overlay by rememberSaveable { mutableStateOf(OverlayScreen.NONE) }
    var showOnboardingChoice by rememberSaveable { mutableStateOf(false) }
    var practiceCategoryFilter by rememberSaveable { mutableStateOf("ALL") }
    var selectedReviewSessionId by rememberSaveable { mutableStateOf<Int?>(null) }
    val selectedReviewSession = remember(selectedReviewSessionId, testSessions) {
        testSessions.firstOrNull { it.id == selectedReviewSessionId }
    }
    var minSplashElapsed by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(220)
        minSplashElapsed = true
    }
    val showSplash = !minSplashElapsed || !prefs.isLoaded

    val activeQuiz = quizState

    LaunchedEffect(overlay, activeQuiz, selectedReviewSessionId) {
        if (overlay == OverlayScreen.NONE && activeQuiz != null && !activeQuiz.isFinished) {
            overlay = OverlayScreen.QUIZ
        } else if (overlay == OverlayScreen.QUIZ && activeQuiz == null) {
            overlay = OverlayScreen.NONE
        } else if (overlay == OverlayScreen.SESSION_REVIEW) {
            val sid = selectedReviewSessionId
            if (sid == null) {
                overlay = OverlayScreen.HISTORY
            } else {
                vm.loadSessionReview(sid)
            }
        }
    }

    LaunchedEffect(activeQuiz?.isFinished, prefs.isLoaded, prefs.hasAskedNotificationPermission) {
        if (
            prefs.isLoaded &&
            !prefs.hasAskedNotificationPermission &&
            activeQuiz?.isFinished == true &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
        ) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                vm.markNotificationPermissionAsked()
            } else {
                vm.markNotificationPermissionAsked()
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(overlay, currentTab) {
        val ttsAllowedScreen = overlay == OverlayScreen.QUIZ ||
            overlay == OverlayScreen.MISTAKE_VAULT ||
            (overlay == OverlayScreen.NONE && currentTab == MainTab.BOOKMARKS)
        if (!ttsAllowedScreen) {
            ttsManager.stop()
        }
    }

    BackHandler(enabled = overlay != OverlayScreen.NONE || currentTab != MainTab.HOME) {
        when (overlay) {
            OverlayScreen.QUIZ -> {
                ttsManager.stop()
                vm.closeQuiz()
                overlay = OverlayScreen.NONE
            }
            OverlayScreen.SESSION_REVIEW -> overlay = OverlayScreen.HISTORY
            OverlayScreen.MISTAKE_VAULT -> {
                ttsManager.stop()
                overlay = OverlayScreen.NONE
            }
            OverlayScreen.HISTORY,
            OverlayScreen.SPEED_GYM,
            OverlayScreen.FORMULA_DECK,
            OverlayScreen.EXAM_PICKER -> {
                if (prefs.selectedExamId.isNotEmpty()) {
                    overlay = OverlayScreen.NONE
                }
            }
            OverlayScreen.NONE -> {
                currentTab = MainTab.HOME
            }
        }
    }

    GanitDostTheme(darkTheme = prefs.darkMode) {
        Box(modifier = Modifier.fillMaxSize()) {
        if (prefs.isLoaded && !prefs.hasSelectedLanguage) {
            LanguagePickerScreen(
                initialLanguage = prefs.language,
                onConfirmLanguage = { lang -> vm.setLanguage(lang) }
            )
        } else if ((prefs.isLoaded && prefs.selectedExamId.isEmpty()) || overlay == OverlayScreen.EXAM_PICKER) {
            ExamSelectorScreen(
                strings = strings,
                language = prefs.language,
                currentExamId = prefs.selectedExamId,
                canDismiss = prefs.selectedExamId.isNotEmpty(),
                onSelectExam = { exam ->
                    val isFirstOnboarding = prefs.selectedExamId.isEmpty()
                    vm.selectExam(exam.id)
                    overlay = OverlayScreen.NONE
                    if (isFirstOnboarding) {
                        showOnboardingChoice = true
                    }
                },
                onBack = { overlay = OverlayScreen.NONE }
            )
        } else if (overlay == OverlayScreen.QUIZ && activeQuiz != null) {
            QuizScreen(
                strings = strings,
                language = prefs.language,
                state = activeQuiz,
                timerFlow = vm.quizTimer,
                bookmarkedIds = bookmarkedIds,
                onSelectOption = vm::selectOption,
                onRevealHint = vm::revealNextHint,
                onToggleMarkForReview = vm::toggleMarkForReview,
                onToggleBookmark = vm::toggleBookmark,
                ttsSpeaking = ttsSpeaking,
                onSpeak = { text ->
                    if (ttsSpeaking) ttsManager.stop()
                    else ttsManager.speak(text, prefs.language)
                },
                onTogglePause = vm::toggleQuizPause,
                onToggleLanguage = {
                    val nextLang = if (prefs.language == AppLanguage.ENGLISH) AppLanguage.HINDI else AppLanguage.ENGLISH
                    vm.setLanguage(nextLang)
                },
                onGoToQuestion = { idx ->
                    ttsManager.stop()
                    vm.goToQuestion(idx)
                },
                onPrev = {
                    ttsManager.stop()
                    vm.previousQuestion()
                },
                onNext = {
                    ttsManager.stop()
                    vm.nextQuestion()
                },
                onFinish = {
                    ttsManager.stop()
                    vm.finishQuiz()
                },
                onClose = {
                    ttsManager.stop()
                    vm.closeQuiz()
                    overlay = OverlayScreen.NONE
                }
            )
        } else {
        when (overlay) {
            OverlayScreen.MISTAKE_VAULT -> {
                val mistakeQuestions by vm.mistakeVaultQuestions.collectAsState()
                MistakeVaultScreen(
                    strings = strings,
                    language = prefs.language,
                    questions = mistakeQuestions,
                    onStartVaultQuiz = {
                        ttsManager.stop()
                        vm.startMistakeVaultQuiz { overlay = OverlayScreen.QUIZ }
                    },
                    onResolveMistake = vm::resolveMistake,
                    onSpeak = { text ->
                        if (ttsSpeaking) ttsManager.stop()
                        else ttsManager.speak(text, prefs.language)
                    },
                    onBack = {
                        ttsManager.stop()
                        overlay = OverlayScreen.NONE
                    }
                )
            }

            OverlayScreen.HISTORY -> {
                TestHistoryScreen(
                    strings = strings,
                    language = prefs.language,
                    sessions = testSessions,
                    onSelectSession = { s ->
                        selectedReviewSessionId = s.id
                        vm.loadSessionReview(s.id)
                        overlay = OverlayScreen.SESSION_REVIEW
                    },
                    onBack = { overlay = OverlayScreen.NONE }
                )
            }

            OverlayScreen.SESSION_REVIEW -> {
                val sessionReview by vm.sessionReview.collectAsState()
                SessionReviewScreen(
                    title = selectedReviewSession?.title ?: "Test Review",
                    language = prefs.language,
                    attempts = sessionReview,
                    onBack = { overlay = OverlayScreen.HISTORY }
                )
            }

            OverlayScreen.SPEED_GYM -> {
                SpeedGymScreen(
                    bestScore = prefs.speedGymBestScore,
                    language = prefs.language,
                    onFinishSprint = vm::recordSpeedGymScore,
                    onBack = { overlay = OverlayScreen.NONE }
                )
            }

            OverlayScreen.FORMULA_DECK -> {
                FormulaDeckScreen(
                    language = prefs.language,
                    onBack = { overlay = OverlayScreen.NONE }
                )
            }

            else -> {
                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            NavigationBarItem(
                                selected = currentTab == MainTab.HOME,
                                onClick = { currentTab = MainTab.HOME },
                                icon = { Icon(Icons.Rounded.Home, contentDescription = null) },
                                label = { Text(strings.home) }
                            )
                            NavigationBarItem(
                                selected = currentTab == MainTab.PRACTICE,
                                onClick = {
                                    practiceCategoryFilter = "ALL"
                                    currentTab = MainTab.PRACTICE
                                },
                                icon = { Icon(Icons.Rounded.PlayArrow, contentDescription = null) },
                                label = { Text(strings.practice) }
                            )
                            NavigationBarItem(
                                selected = currentTab == MainTab.BOOKMARKS,
                                onClick = { currentTab = MainTab.BOOKMARKS },
                                icon = { Icon(Icons.Rounded.Bookmark, contentDescription = null) },
                                label = { Text(strings.bookmarks) }
                            )
                            NavigationBarItem(
                                selected = currentTab == MainTab.SETTINGS,
                                onClick = { currentTab = MainTab.SETTINGS },
                                icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                                label = { Text(strings.settings) }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding)
                    ) {
                        Crossfade(targetState = currentTab, label = "main_tab_crossfade") { tab ->
                        saveableStateHolder.SaveableStateProvider(tab.name) {
                        when (tab) {
                            MainTab.HOME -> {
                                val avgAcc = remember(testSessions) {
                                    if (testSessions.isNotEmpty()) testSessions.map { it.accuracy }.average() else 0.0
                                }
                                HomeScreen(
                                    strings = strings,
                                    prefs = prefs,
                                    activeExamName = activeExam.name,
                                    syllabusTopics = subcategories,
                                    weakestTopics = weakestTopics,
                                    totalQuestions = totalQuestions,
                                    solvedCount = solvedCount,
                                    testsCount = testSessions.size,
                                    avgAccuracy = avgAcc,
                                    mistakeCount = mistakeCount,
                                    bookmarkCount = bookmarkCount,
                                    onQuickPractice = {
                                        vm.startQuickPractice("ALL", 25) { overlay = OverlayScreen.QUIZ }
                                    },
                                    onOpenPracticeSetup = {
                                        practiceCategoryFilter = "ALL"
                                        currentTab = MainTab.PRACTICE
                                    },
                                    onStartQuickDemo = {
                                        vm.startTrendingDemoQuiz { overlay = OverlayScreen.QUIZ }
                                    },
                                    onOpenBookmarks = { currentTab = MainTab.BOOKMARKS },
                                    onOpenMistakeVault = { overlay = OverlayScreen.MISTAKE_VAULT },
                                    onOpenHistory = { overlay = OverlayScreen.HISTORY },
                                    onOpenSettings = { currentTab = MainTab.SETTINGS },
                                    onSwitchExam = { overlay = OverlayScreen.EXAM_PICKER },
                                    onStartDailyChallenge = {
                                        vm.startDailyChallenge { overlay = OverlayScreen.QUIZ }
                                    },
                                    onStartSpeedGym = { overlay = OverlayScreen.SPEED_GYM },
                                    onOpenFormulaDeck = { overlay = OverlayScreen.FORMULA_DECK },
                                    onStartWeakTopicBoost = { wt ->
                                        vm.startCustomTest(
                                            subcategoryIds = listOf(wt.subcategoryId),
                                            mode = com.ganitdost.app.ui.StudyMode.PRACTICE,
                                            questionCount = 10,
                                            categoryFilter = wt.category,
                                            unattemptedOnly = true
                                        ) { overlay = OverlayScreen.QUIZ }
                                    },
                                    onStartTopicQuiz = { sub ->
                                        vm.startTopicQuiz(sub, 15) { overlay = OverlayScreen.QUIZ }
                                    },
                                    onSelectCategory = { cat ->
                                        practiceCategoryFilter = cat
                                        currentTab = MainTab.PRACTICE
                                    }
                                )
                            }

                            MainTab.PRACTICE -> {
                                PracticeSetupScreen(
                                    strings = strings,
                                    language = prefs.language,
                                    subcategories = subcategories,
                                    initialCategoryFilter = practiceCategoryFilter,
                                    defaultNegativeMarking = activeExam.defaultNegativeMarking,
                                    onBack = { currentTab = MainTab.HOME },
                                    onStartTest = { subIds, mode, count, catFilter, unattemptedOnly, negativeMarking ->
                                        vm.startCustomTest(subIds, mode, count, catFilter, unattemptedOnly, negativeMarking) {
                                            overlay = OverlayScreen.QUIZ
                                        }
                                    }
                                )
                            }

                            MainTab.BOOKMARKS -> {
                                val bookmarkedQuestions by vm.bookmarkedQuestions.collectAsState()
                                BookmarksScreen(
                                    strings = strings,
                                    language = prefs.language,
                                    questions = bookmarkedQuestions,
                                    onRemoveBookmark = vm::toggleBookmark,
                                    onSpeak = { text ->
                                        if (ttsSpeaking) ttsManager.stop()
                                        else ttsManager.speak(text, prefs.language)
                                    }
                                )
                            }

                            MainTab.SETTINGS -> {
                                SettingsScreen(
                                    strings = strings,
                                    prefs = prefs,
                                    totalQuestions = totalQuestions,
                                    solvedCount = solvedCount,
                                    mistakeCount = mistakeCount,
                                    unsyncedCount = unsyncedCount,
                                    isSyncing = isSyncing,
                                    onToggleDarkMode = vm::setDarkMode,
                                    onSelectLanguage = vm::setLanguage,
                                    onUpdateProfile = vm::updateProfile,
                                    onSyncNow = vm::syncNow,
                                    onRestoreProgress = vm::restoreFromSheets,
                                    onToggleMasterReminders = vm::setMasterReminders,
                                    onUpdateReminder = vm::updateReminder,
                                    onOpenHistory = { overlay = OverlayScreen.HISTORY }
                                )
                            }
                        }
                        }
                        }
                    }
                }
            }
        }
        }

        if (showOnboardingChoice) {
            AlertDialog(
                onDismissRequest = { showOnboardingChoice = false },
                title = {
                    Text(
                        text = prefs.language.tr(
                            "Choose How to Start",
                            "शुरुआत करने का तरीका चुनें"
                        )
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = prefs.language.tr(
                                "Try a 10-question trending demo (Number Series, Letter Series, Coding-Decoding, Directions, Missing Number, Mirror Image) or go straight to Home.",
                                "10 ट्रेंडिंग प्रश्नों का डेमो क्विज़ (संख्या श्रृंखला, कोडिंग-डिकोडिंग, दिशा, दर्पण प्रतिबिंब) खेलें या सीधे होम स्क्रीन पर जाएं।"
                            )
                        )
                        Button(
                            onClick = {
                                showOnboardingChoice = false
                                vm.startTrendingDemoQuiz { overlay = OverlayScreen.QUIZ }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                prefs.language.tr(
                                    "1. Try 10Q Trending Demo Quiz",
                                    "1. 10 प्रश्नों का ट्रेंडिंग डेमो क्विज़"
                                )
                            )
                        }
                        OutlinedButton(
                            onClick = { showOnboardingChoice = false },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                prefs.language.tr(
                                    "2. Go to Home Dashboard",
                                    "2. होम डैशबोर्ड पर जाएं"
                                )
                            )
                        }
                    }
                },
                confirmButton = {}
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = if (overlay == OverlayScreen.NONE) 80.dp else 12.dp)
        )

        AnimatedVisibility(
            visible = showSplash,
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(NavyPrimary),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_ganitdost_symbol),
                        contentDescription = "GanitDost",
                        modifier = Modifier.size(112.dp)
                    )
                    Text(
                        text = buildAnnotatedString {
                            withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) {
                                append("Ganit")
                            }
                            withStyle(SpanStyle(color = SaffronOrange, fontWeight = FontWeight.ExtraBold)) {
                                append("Dost")
                            }
                        },
                        fontSize = 34.sp
                    )
                    Text(
                        text = "Math & Reasoning Companion",
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
        }
    }
}
