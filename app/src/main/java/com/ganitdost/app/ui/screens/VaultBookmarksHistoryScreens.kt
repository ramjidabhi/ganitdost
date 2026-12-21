package com.ganitdost.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.BookmarkRemove
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ganitdost.app.data.local.AttemptWithQuestion
import com.ganitdost.app.data.local.QuestionEntity
import com.ganitdost.app.data.local.TestSessionEntity
import com.ganitdost.app.data.prefs.AppLanguage
import com.ganitdost.app.ui.components.GdCard
import com.ganitdost.app.ui.components.GdEmptyState
import com.ganitdost.app.ui.components.GdPrimaryButton
import com.ganitdost.app.ui.components.GdRadius
import com.ganitdost.app.ui.components.GdResponsiveContainer
import com.ganitdost.app.ui.components.GdSpacing
import com.ganitdost.app.ui.components.GdTopBar
import com.ganitdost.app.ui.i18n.AppStrings
import com.ganitdost.app.ui.i18n.tr
import com.ganitdost.app.ui.theme.EmeraldSuccess
import com.ganitdost.app.ui.theme.NavyPrimary
import com.ganitdost.app.ui.theme.RoseError
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BookmarksScreen(
    strings: AppStrings,
    language: AppLanguage = AppLanguage.ENGLISH,
    questions: List<QuestionEntity>,
    onRemoveBookmark: (Int) -> Unit,
    onSpeak: (String) -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    val filtered = remember(questions, searchQuery) {
        if (searchQuery.isBlank()) questions
        else questions.filter {
            it.question.contains(searchQuery, ignoreCase = true) ||
                it.questionHi.contains(searchQuery, ignoreCase = true) ||
                it.topic.contains(searchQuery, ignoreCase = true)
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            GdTopBar(title = "${strings.bookmarks} (${questions.size})")
        }
    ) { innerPadding ->
        GdResponsiveContainer(
            modifier = Modifier
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(GdSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(GdSpacing.md)
            ) {
                if (questions.isNotEmpty()) {
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text(strings.searchBookmarksPlaceholder) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(GdRadius.md)
                        )
                    }
                }
                if (filtered.isEmpty()) {
                    item {
                        GdEmptyState(
                            icon = Icons.Rounded.BookmarkBorder,
                            title = if (questions.isEmpty()) strings.noBookmarksYet else strings.noMatchesFound,
                            subtitle = if (questions.isEmpty()) {
                                language.tr(
                                    "Tap the bookmark icon during any quiz to save questions here for quick revision.",
                                    "त्वरित दोहराव के लिए किसी भी क्विज़ में बुकमार्क आइकन पर टैप करें।"
                                )
                            } else {
                                language.tr("Try a different search keyword.", "कोई दूसरा शब्द खोजकर देखें।")
                            }
                        )
                    }
                } else {
                    items(filtered, key = { it.id }) { q ->
                        SavedQuestionCard(
                            question = q,
                            language = language,
                            actionIcon = Icons.Rounded.BookmarkRemove,
                            actionTint = RoseError,
                            onAction = { onRemoveBookmark(q.id) },
                            onSpeak = { onSpeak("${q.displayQuestion(language)}. Answer is ${q.correctOption}.") }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MistakeVaultScreen(
    strings: AppStrings,
    language: AppLanguage = AppLanguage.ENGLISH,
    questions: List<QuestionEntity>,
    onStartVaultQuiz: () -> Unit,
    onResolveMistake: (Int) -> Unit,
    onSpeak: (String) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            GdTopBar(
                title = "${strings.mistakeVault} (${questions.size})",
                onBack = onBack
            )
        }
    ) { innerPadding ->
        GdResponsiveContainer(
            modifier = Modifier
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(GdSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(GdSpacing.md)
            ) {
                if (questions.isNotEmpty()) {
                    item {
                        GdPrimaryButton(
                            text = "${strings.reviseMistakeVault} (${questions.size})",
                            icon = Icons.Rounded.PlayArrow,
                            containerColor = RoseError,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = onStartVaultQuiz
                        )
                    }
                }

                if (questions.isEmpty()) {
                    item {
                        GdEmptyState(
                            icon = Icons.Rounded.ReportProblem,
                            title = strings.mistakeVaultEmpty,
                            subtitle = language.tr(
                                "Any questions you answer incorrectly will appear here automatically for targeted revision.",
                                "जो भी प्रश्न आप गलत करेंगे, वे दोहराव के लिए यहाँ अपने-आप सहेजे जाएंगे।"
                            )
                        )
                    }
                } else {
                    items(questions, key = { it.id }) { q ->
                        SavedQuestionCard(
                            question = q,
                            language = language,
                            actionIcon = Icons.Rounded.CheckCircle,
                            actionTint = EmeraldSuccess,
                            onAction = { onResolveMistake(q.id) },
                            onSpeak = { onSpeak("${q.displayQuestion(language)}. Answer is ${q.correctOption}.") }
                        )
                    }
                }
                item { Spacer(Modifier.navigationBarsPadding()) }
            }
        }
    }
}

@Composable
fun TestHistoryScreen(
    strings: AppStrings,
    language: AppLanguage = AppLanguage.ENGLISH,
    sessions: List<TestSessionEntity>,
    onSelectSession: (TestSessionEntity) -> Unit,
    onBack: () -> Unit
) {
    val formatter = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()) }
    var modeFilter by remember { mutableStateOf("ALL") }
    val filteredSessions = remember(sessions, modeFilter) {
        if (modeFilter == "ALL") sessions
        else sessions.filter { it.mode == modeFilter }
    }

    Scaffold(
        topBar = {
            GdTopBar(title = strings.testHistory, onBack = onBack)
        }
    ) { innerPadding ->
        GdResponsiveContainer(
            modifier = Modifier
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(GdSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(GdSpacing.md)
            ) {
                if (sessions.isEmpty()) {
                    item {
                        GdEmptyState(
                            icon = Icons.Rounded.History,
                            title = strings.noTestsCompleted,
                            subtitle = language.tr(
                                "Complete a Quick Practice or Mock Exam to track your scores and accuracy.",
                                "अपना स्कोर और सटीकता ट्रैक करने के लिए क्विक प्रैक्टिस या मॉक परीक्षा पूरी करें।"
                            )
                        )
                    }
                } else {
                    item {
                        val avgAcc = sessions.map { it.accuracy }.average()
                        val bestScore = sessions.maxOf { it.score }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(GdRadius.lg))
                                .background(
                                    Brush.linearGradient(
                                        listOf(NavyPrimary, com.ganitdost.app.ui.theme.RoyalBlue)
                                    )
                                )
                                .padding(GdSpacing.lg)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${sessions.size}", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    Text(language.tr("Tests", "टेस्ट"), color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(String.format(Locale.US, "%.1f%%", avgAcc), color = Color(0xFF34D399), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    Text(language.tr("Avg Accuracy", "औसत सटीकता"), color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    val bestFmt = if (bestScore % 1.0 == 0.0) "%.0f" else "%.2f"
                                    Text(String.format(Locale.US, bestFmt, bestScore), color = Color(0xFFFBBF24), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    Text(language.tr("Best Score", "सर्वश्रेष्ठ स्कोर"), color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(
                                "ALL" to language.tr("All", "सभी"),
                                "PRACTICE" to language.tr("Practice", "प्रैक्टिस"),
                                "MOCK" to language.tr("Mock", "मॉक"),
                                "QUICK" to language.tr("Quick", "त्वरित"),
                                "DAILY_CHALLENGE" to language.tr("Daily", "दैनिक"),
                                "MISTAKE_VAULT" to language.tr("Vault", "गलती तिजोरी")
                            ).forEach { (key, label) ->
                                FilterChip(
                                    selected = modeFilter == key,
                                    onClick = { modeFilter = key },
                                    label = { Text(label) }
                                )
                            }
                        }
                    }

                    items(filteredSessions, key = { it.id }) { s ->
                        val accColor = when {
                            s.accuracy >= 75.0 -> EmeraldSuccess
                            s.accuracy >= 45.0 -> com.ganitdost.app.ui.theme.AmberHint
                            else -> RoseError
                        }
                        val mm = s.durationSec / 60
                        val ss = s.durationSec % 60
                        GdCard(onClick = { onSelectSession(s) }) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(s.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                Spacer(Modifier.width(8.dp))
                                Surface(
                                    color = if (s.synced == 1) EmeraldSuccess.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(999.dp)
                                ) {
                                    Text(
                                        text = if (s.synced == 1) language.tr("Synced", "सिंक") else language.tr("Local", "लोकल"),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (s.synced == 1) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = formatter.format(Date(s.createdAt)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = String.format(Locale.US, "%02d:%02d", mm, ss),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            LinearProgressIndicator(
                                progress = { (s.accuracy / 100.0).toFloat().coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = accColor,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val scoreFmt = if (s.score % 1.0 == 0.0) "%.0f" else "%.2f"
                                Text(
                                    text = language.tr("Score: ", "स्कोर: ") + String.format(Locale.US, scoreFmt, s.score) + "/${s.totalQuestions}",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = String.format(Locale.US, "%.0f%% · ✓%d  ✗%d  –%d", s.accuracy, s.correctCount, s.wrongCount, s.skippedCount),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = language.tr("Tap to Review", "समीक्षा करें"),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
                item { Spacer(Modifier.navigationBarsPadding()) }
            }
        }
    }
}

@Composable
fun SessionReviewScreen(
    title: String,
    language: AppLanguage = AppLanguage.ENGLISH,
    attempts: List<AttemptWithQuestion>,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = { GdTopBar(title = title, onBack = onBack) }
    ) { innerPadding ->
        GdResponsiveContainer(
            modifier = Modifier
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(GdSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(GdSpacing.md)
            ) {
                items(attempts.size) { index ->
                    val a = attempts[index]
                    GdCard(radius = GdRadius.md, contentPadding = GdSpacing.md) {
                        Text(
                            text = "Q${index + 1}. ${a.displayQuestion(language)}",
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(
                                "A" to a.displayOptionA(language),
                                "B" to a.displayOptionB(language),
                                "C" to a.displayOptionC(language),
                                "D" to a.displayOptionD(language)
                            ).forEach { (key, optText) ->
                                val isOptCorrect = key == a.correctOption
                                val isUserWrong = key == a.selectedOption && a.isCorrect == 0
                                val optColor = when {
                                    isOptCorrect -> EmeraldSuccess
                                    isUserWrong -> RoseError
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                }
                                Text(
                                    text = "$key) $optText",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = optColor,
                                    fontWeight = if (isOptCorrect || isUserWrong) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                        val answerSummary = if (a.selectedOption == "E") {
                            language.tr("Skipped · Correct: ${a.correctOption}", "छोड़ा गया · सही: ${a.correctOption}")
                        } else {
                            language.tr("Your Answer: ${a.selectedOption} · Correct: ${a.correctOption}", "आपका उत्तर: ${a.selectedOption} · सही: ${a.correctOption}")
                        }
                        Text(
                            text = answerSummary,
                            color = if (a.isCorrect == 1) EmeraldSuccess else if (a.selectedOption == "E") com.ganitdost.app.ui.theme.AmberHint else RoseError,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium
                        )
                        val expText = a.displayExplanation(language)
                        if (expText.isNotBlank()) {
                            Text(
                                text = expText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                item { Spacer(Modifier.navigationBarsPadding()) }
            }
        }
    }
}

@Composable
private fun SavedQuestionCard(
    question: QuestionEntity,
    language: AppLanguage = AppLanguage.ENGLISH,
    actionIcon: ImageVector,
    actionTint: Color,
    onAction: () -> Unit,
    onSpeak: () -> Unit
) {
    GdCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = question.topic,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Row {
                IconButton(onClick = onSpeak) {
                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Speak", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = onAction) {
                    Icon(actionIcon, contentDescription = "Action", tint = actionTint)
                }
            }
        }
        Text(text = question.displayQuestion(language), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(
                "A" to question.displayOptionA(language),
                "B" to question.displayOptionB(language),
                "C" to question.displayOptionC(language),
                "D" to question.displayOptionD(language)
            ).forEach { (key, optText) ->
                val isCorrectOpt = key == question.correctOption
                Text(
                    text = "$key) $optText",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isCorrectOpt) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (isCorrectOpt) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
        val expText = question.displayExplanation(language)
        if (expText.isNotBlank()) {
            Text(
                text = expText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
