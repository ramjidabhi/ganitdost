package com.ganitdost.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ganitdost.app.data.local.QuestionEntity
import com.ganitdost.app.data.prefs.AppLanguage
import com.ganitdost.app.ui.ActiveQuizState
import com.ganitdost.app.ui.QuizTimerState
import com.ganitdost.app.ui.StudyMode
import kotlinx.coroutines.flow.StateFlow
import com.ganitdost.app.ui.components.GdResponsiveContainer
import com.ganitdost.app.ui.i18n.AppStrings
import com.ganitdost.app.ui.i18n.tr
import com.ganitdost.app.ui.theme.AmberHint
import com.ganitdost.app.ui.theme.EmeraldSuccess
import com.ganitdost.app.ui.theme.NavyPrimary
import com.ganitdost.app.ui.theme.RoseError
import com.ganitdost.app.ui.theme.RoyalBlue
import com.ganitdost.app.ui.theme.VioletAccent
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuizScreen(
    strings: AppStrings,
    language: AppLanguage = AppLanguage.ENGLISH,
    state: ActiveQuizState,
    timerFlow: StateFlow<QuizTimerState>,
    bookmarkedIds: List<Int>,
    onSelectOption: (Int, String) -> Unit,
    onRevealHint: (Int) -> Unit,
    onToggleMarkForReview: (Int) -> Unit,
    onToggleBookmark: (Int) -> Unit,
    ttsSpeaking: Boolean,
    onSpeak: (String) -> Unit,
    onTogglePause: () -> Unit = {},
    onToggleLanguage: () -> Unit = {},
    onGoToQuestion: (Int) -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onFinish: () -> Unit,
    onClose: () -> Unit
) {
    if (state.isFinished) {
        QuizResultScreen(
            strings = strings,
            language = language,
            state = state,
            onToggleLanguage = onToggleLanguage,
            onClose = onClose
        )
        return
    }

    val question = state.questions.getOrNull(state.currentIndex) ?: return
    val context = LocalContext.current
    val isBookmarked = question.id in bookmarkedIds
    val isMarkedForReview = question.id in state.markedForReview
    val haptic = LocalHapticFeedback.current
    var showPalette by remember { mutableStateOf(false) }
    var showFinishConfirm by remember { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }
    var showRoughPad by remember { mutableStateOf(false) }
    val strokesByQuestion = remember { mutableStateMapOf<Int, SnapshotStateList<Pair<List<Offset>, Color>>>() }
    val strokes = strokesByQuestion.getOrPut(question.id) { mutableStateListOf() }
    var activePenColor by remember { mutableStateOf(NavyPrimary) }

    val handleBack = {
        if (state.selectedOptions.isNotEmpty()) {
            showExitConfirm = true
        } else {
            onClose()
        }
    }

    androidx.activity.compose.BackHandler(onBack = handleBack)

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyPrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                ),
                navigationIcon = {
                    IconButton(onClick = handleBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = {
                    Text(
                        text = "${state.currentIndex + 1}/${state.questions.size}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                },
                actions = {
                    QuizTimerPill(
                        mode = state.mode,
                        isPaused = state.isPaused,
                        timerFlow = timerFlow,
                        onClick = onTogglePause
                    )
                    Spacer(Modifier.width(4.dp))
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onToggleLanguage),
                        color = Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (language == AppLanguage.HINDI) "हि/EN" else "EN/हि",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                        )
                    }
                    IconButton(onClick = { showRoughPad = !showRoughPad }, modifier = Modifier.size(36.dp)) {
                        Icon(
                            Icons.Rounded.Brush,
                            contentDescription = "Rough Pad",
                            tint = if (showRoughPad) Color(0xFFFF922B) else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleMarkForReview(question.id)
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Flag,
                            contentDescription = strings.markForReview,
                            tint = if (isMarkedForReview) Color(0xFFC084FC) else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onToggleBookmark(question.id)
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Bookmark",
                            tint = if (isBookmarked) Color(0xFFFBBF24) else Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = { showPalette = true }, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Rounded.GridView, contentDescription = "Question Grid", modifier = Modifier.size(20.dp))
                    }
                }
            )
        },
        bottomBar = {
            Surface(tonalElevation = 6.dp, color = MaterialTheme.colorScheme.surface) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onPrev,
                        enabled = state.currentIndex > 0,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 6.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.previous, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    }
                    Button(
                        onClick = { showFinishConfirm = true },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 6.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = Color.White)
                    ) {
                        Text(strings.finishPractice, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = onNext,
                        enabled = state.currentIndex < state.questions.size - 1,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 6.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NavyPrimary,
                            contentColor = Color.White,
                            disabledContainerColor = NavyPrimary.copy(alpha = 0.45f),
                            disabledContentColor = Color.White.copy(alpha = 0.7f)
                        )
                    ) {
                        Text(strings.next, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    ) { innerPadding ->
        GdResponsiveContainer(
            modifier = Modifier
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            val targetQuizProgress = (state.currentIndex + 1).toFloat() / state.questions.size.coerceAtLeast(1)
            val animatedQuizProgress by animateFloatAsState(targetValue = targetQuizProgress, label = "quiz_progress")
            LinearProgressIndicator(
                progress = { animatedQuizProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp),
                color = EmeraldSuccess,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            AnimatedVisibility(visible = showRoughPad) {
                RoughScratchpadPanel(
                    title = strings.roughPad,
                    strokes = strokes,
                    activeColor = activePenColor,
                    onSelectColor = { activePenColor = it },
                    onUndo = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) },
                    onClear = { strokes.clear() },
                    onClose = { showRoughPad = false }
                )
            }
        AnimatedContent(
            targetState = state.currentIndex,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "quiz_question_transition"
        ) { targetIdx ->
            val q = state.questions.getOrNull(targetIdx) ?: return@AnimatedContent
            val selected = state.selectedOptions[q.id]
            val isRevealed = q.id in state.revealedAnswers
            val hintLevel = state.hintSteps[q.id] ?: 0
            val options = remember(q.id, language) {
                listOf(
                    "A" to q.displayOptionA(language),
                    "B" to q.displayOptionB(language),
                    "C" to q.displayOptionC(language),
                    "D" to q.displayOptionD(language)
                )
            }
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Question Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = q.topic,
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        val speakText = "${q.displayQuestion(language)}. Option A: ${q.displayOptionA(language)}. Option B: ${q.displayOptionB(language)}. Option C: ${q.displayOptionC(language)}. Option D: ${q.displayOptionD(language)}."
                                        onSpeak(speakText)
                                    },
                                color = if (ttsSpeaking) RoseError.copy(alpha = 0.14f) else MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = "Audio",
                                        tint = if (ttsSpeaking) RoseError else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = q.displayQuestion(language),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Step Hint Banner
            val qExplanation = q.displayExplanation(language)
            if (qExplanation.isNotBlank()) {
                item {
                    val hintParts = remember(q.id, language) { splitExplanationIntoHints(qExplanation, language) }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onRevealHint(q.id)
                            },
                        color = AmberHint.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, AmberHint.copy(alpha = 0.4f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.Lightbulb, contentDescription = "Hint", tint = AmberHint, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "${strings.stepHint} ($hintLevel/3)",
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    (1..3).forEach { step ->
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (step <= hintLevel) AmberHint
                                                    else AmberHint.copy(alpha = 0.25f)
                                                )
                                        )
                                    }
                                }
                            }
                            AnimatedVisibility(visible = hintLevel > 0) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    hintParts.take(hintLevel).forEachIndexed { idx, part ->
                                        Text(
                                            text = "${idx + 1}. $part",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Options A, B, C, D
            options.forEach { (key, text) ->
                item(key = "${q.id}_$key") {
                    val isSelected = selected == key
                    val isCorrectOption = key == q.correctOption
                    val targetBgColor = when {
                        isRevealed && isCorrectOption -> EmeraldSuccess.copy(alpha = 0.14f)
                        isRevealed && isSelected && !isCorrectOption && key != "E" -> RoseError.copy(alpha = 0.14f)
                        isSelected -> MaterialTheme.colorScheme.primaryContainer
                        else -> MaterialTheme.colorScheme.surface
                    }
                    val targetBorderColor = when {
                        isRevealed && isCorrectOption -> EmeraldSuccess
                        isRevealed && isSelected && !isCorrectOption && key != "E" -> RoseError
                        isSelected -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.surfaceVariant
                    }
                    val bgColor by animateColorAsState(targetValue = targetBgColor, label = "opt_bg")
                    val borderColor by animateColorAsState(targetValue = targetBorderColor, label = "opt_border")

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onSelectOption(q.id, key)
                            },
                        shape = RoundedCornerShape(14.dp),
                        color = bgColor,
                        border = BorderStroke(if (isSelected || (isRevealed && isCorrectOption)) 2.dp else 1.dp, borderColor)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = key,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = text,
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            )
                            if (isRevealed && isCorrectOption) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = EmeraldSuccess)
                            } else if (isRevealed && isSelected && !isCorrectOption && key != "E") {
                                Icon(Icons.Rounded.Close, contentDescription = null, tint = RoseError)
                            }
                        }
                    }
                }
            }

            // Explanation in Practice Mode
            item {
                AnimatedVisibility(visible = isRevealed) {
                    val isRight = selected == q.correctOption
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = (if (isRight) EmeraldSuccess else RoseError).copy(alpha = 0.09f)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (isRight) "✓ Correct (+1)" else "✕ Incorrect · Answer: ${q.correctOption}",
                                fontWeight = FontWeight.Bold,
                                color = if (isRight) EmeraldSuccess else RoseError,
                                style = MaterialTheme.typography.labelLarge
                            )
                            val expText = q.displayExplanation(language)
                            if (expText.isNotBlank()) {
                                Text(
                                    text = expText,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                            TextButton(
                                onClick = { sendQuestionDoubtEmail(context, q) },
                                contentPadding = PaddingValues(horizontal = 0.dp, vertical = 2.dp)
                            ) {
                                Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(language.tr("Any doubt in this question? Contact us", "इस प्रश्न में कोई संदेह है? संपर्क करें"), style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
        }
        }
        }
    }

    if (showPalette) {
        ModalBottomSheet(onDismissRequest = { showPalette = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "${strings.questionPalette} (${state.selectedOptions.size}/${state.questions.size} · ${state.markedForReview.size} ★)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PaletteLegendItem(color = NavyPrimary, label = strings.paletteCurrent)
                    PaletteLegendItem(color = EmeraldSuccess.copy(alpha = 0.45f), label = strings.paletteAnswered)
                    PaletteLegendItem(color = VioletAccent.copy(alpha = 0.45f), label = strings.paletteReview)
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.questions.forEachIndexed { idx, q ->
                        val answered = state.selectedOptions.containsKey(q.id)
                        val isReview = q.id in state.markedForReview
                        val isCurrent = idx == state.currentIndex
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    when {
                                        isCurrent -> NavyPrimary
                                        isReview -> VioletAccent.copy(alpha = 0.25f)
                                        answered -> EmeraldSuccess.copy(alpha = 0.25f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant
                                    }
                                )
                                .clickable {
                                    onGoToQuestion(idx)
                                    showPalette = false
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${idx + 1}",
                                fontWeight = FontWeight.Bold,
                                color = if (isCurrent) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (state.isPaused) {
        AlertDialog(
            onDismissRequest = onTogglePause,
            title = { Text(language.tr("Test Paused", "टेस्ट रोका गया"), fontWeight = FontWeight.Bold) },
            text = { Text(language.tr("Timer is paused. Resume whenever you are ready to continue.", "टाइमर रुका हुआ है। जब आप तैयार हों तो फिर से शुरू करें।")) },
            confirmButton = {
                Button(onClick = onTogglePause) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(language.tr("Resume", "जारी रखें"))
                }
            }
        )
    }

    if (showFinishConfirm) {
        val answeredCount = state.selectedOptions.size
        AlertDialog(
            onDismissRequest = { showFinishConfirm = false },
            title = { Text(strings.finishTestTitle, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    language.tr(
                        "You have answered $answeredCount of ${state.questions.size} questions. Do you want to submit and view your results?",
                        "आपने ${state.questions.size} में से $answeredCount प्रश्नों के उत्तर दिए हैं। क्या आप सबमिट करके परिणाम देखना चाहते हैं?"
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showFinishConfirm = false
                        onFinish()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = Color.White)
                ) {
                    Text(strings.submitTest)
                }
            },
            dismissButton = {
                TextButton(onClick = { showFinishConfirm = false }) {
                    Text(strings.continueTest)
                }
            }
        )
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            title = { Text(strings.exitTestTitle, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    language.tr(
                        "You answered ${state.selectedOptions.size} of ${state.questions.size} questions. Submit to save your progress or discard?",
                        "आपने ${state.questions.size} में से ${state.selectedOptions.size} प्रश्नों के उत्तर दिए। प्रगति सहेजने के लिए सबमिट करें या छोड़ें?"
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExitConfirm = false
                        onFinish()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = Color.White)
                ) {
                    Text(strings.submitAndSave)
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = {
                        showExitConfirm = false
                        onClose()
                    }) {
                        Text(strings.discard, color = RoseError)
                    }
                    TextButton(onClick = { showExitConfirm = false }) {
                        Text(strings.continueTest)
                    }
                }
            }
        )
    }
}

private enum class ExplanationFilter { ALL, WRONG, SKIPPED, CORRECT }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuizResultScreen(
    strings: AppStrings,
    language: AppLanguage,
    state: ActiveQuizState,
    onToggleLanguage: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val attempted = state.correctCount + state.wrongCount
    val accuracy = if (attempted > 0) (state.correctCount * 100.0 / attempted) else 0.0
    var showExplanations by remember { mutableStateOf(false) }

    if (showExplanations) {
        BackHandler { showExplanations = false }
        QuizExplanationsView(
            language = language,
            state = state,
            onToggleLanguage = onToggleLanguage,
            onBack = { showExplanations = false }
        )
        return
    }

    val scoreDisplay = if (state.score % 1.0 == 0.0) {
        "${state.score.toInt()} / ${state.questions.size}"
    } else {
        String.format(Locale.US, "%.2f / %d", state.score, state.questions.size)
    }

    val performanceTitle = when {
        accuracy >= 85.0 -> language.tr("Outstanding Performance!", "शानदार प्रदर्शन!")
        accuracy >= 65.0 -> language.tr("Great Job!", "बहुत बढ़िया!")
        accuracy >= 40.0 -> language.tr("Good Effort!", "अच्छा प्रयास!")
        else -> language.tr("Keep Practicing!", "अभ्यास जारी रखें!")
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyPrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                ),
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                title = { Text(strings.testResult, fontWeight = FontWeight.Bold) }
            )
        }
    ) { innerPadding ->
        GdResponsiveContainer(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(Brush.linearGradient(listOf(NavyPrimary, RoyalBlue)))
                            .padding(24.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = Color(0xFFFBBF24),
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                            Text(
                                text = performanceTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = state.title,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.White.copy(alpha = 0.14f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = language.tr("YOUR SCORE", "आपका स्कोर"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.75f),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = scoreDisplay,
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF34D399)
                                    )
                                }
                            }
                            LinearProgressIndicator(
                                progress = { (accuracy / 100.0).toFloat().coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = Color(0xFF34D399),
                                trackColor = Color.White.copy(alpha = 0.2f)
                            )
                            Text(
                                text = String.format(
                                    Locale.US,
                                    language.tr(
                                        "Accuracy: %.1f%%  ·  Time: %02d:%02d",
                                        "सटीकता: %.1f%%  ·  समय: %02d:%02d"
                                    ),
                                    accuracy,
                                    state.elapsedSeconds / 60,
                                    state.elapsedSeconds % 60
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.9f),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                item {
                    val wrongLabel = if (state.negativeMarking > 0.0) {
                        String.format(Locale.US, language.tr("Wrong (-%.2f)", "गलत (-%.2f)"), state.negativeMarking)
                    } else {
                        language.tr("Wrong", "गलत")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatPillCard(Modifier.weight(1f), language.tr("Correct", "सही"), "${state.correctCount}", EmeraldSuccess)
                        StatPillCard(Modifier.weight(1f), wrongLabel, "${state.wrongCount}", RoseError)
                        StatPillCard(Modifier.weight(1f), language.tr("Skipped", "छोड़े गए"), "${state.skippedCount}", AmberHint)
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = { showExplanations = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary, contentColor = Color.White)
                            ) {
                                Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = language.tr(
                                        "View Explanations (${state.questions.size} Questions)",
                                        "व्याख्या देखें (${state.questions.size} प्रश्न)"
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val shareMsg = "I scored $scoreDisplay (${String.format(Locale.US, "%.0f%%", accuracy)} accuracy) on ${state.title} in GanitDost!\n\nPractice 34,000+ offline Math & Reasoning MCQs: https://play.google.com/store/apps/details?id=${context.packageName}"
                                        val sendIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(android.content.Intent.EXTRA_TEXT, shareMsg)
                                        }
                                        runCatching {
                                            context.startActivity(android.content.Intent.createChooser(sendIntent, "Share Your Score"))
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.shareScore, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    onClick = onClose,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(strings.backToHome, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuizExplanationsView(
    language: AppLanguage,
    state: ActiveQuizState,
    onToggleLanguage: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var filter by remember { mutableStateOf(ExplanationFilter.ALL) }
    val indexedQuestions = remember(state.questions, state.selectedOptions, filter) {
        state.questions.mapIndexed { idx, q -> idx to q }.filter { (_, q) ->
            val sel = state.selectedOptions[q.id] ?: "E"
            when (filter) {
                ExplanationFilter.ALL -> true
                ExplanationFilter.WRONG -> sel != "E" && sel != q.correctOption
                ExplanationFilter.SKIPPED -> sel == "E"
                ExplanationFilter.CORRECT -> sel == q.correctOption
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyPrimary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Result")
                    }
                },
                title = {
                    Text(
                        language.tr("Explanations (${state.questions.size})", "व्याख्या (${state.questions.size})"),
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    Surface(
                        modifier = Modifier
                            .padding(end = 10.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onToggleLanguage),
                        color = Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (language == AppLanguage.HINDI) "हि/EN" else "EN/हि",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        GdResponsiveContainer(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = filter == ExplanationFilter.ALL,
                        onClick = { filter = ExplanationFilter.ALL },
                        label = { Text(language.tr("All (${state.questions.size})", "सभी (${state.questions.size})")) }
                    )
                    FilterChip(
                        selected = filter == ExplanationFilter.WRONG,
                        onClick = { filter = ExplanationFilter.WRONG },
                        label = { Text(language.tr("Wrong (${state.wrongCount})", "गलत (${state.wrongCount})")) }
                    )
                    FilterChip(
                        selected = filter == ExplanationFilter.SKIPPED,
                        onClick = { filter = ExplanationFilter.SKIPPED },
                        label = { Text(language.tr("Skipped (${state.skippedCount})", "छोड़े गए (${state.skippedCount})")) }
                    )
                    FilterChip(
                        selected = filter == ExplanationFilter.CORRECT,
                        onClick = { filter = ExplanationFilter.CORRECT },
                        label = { Text(language.tr("Correct (${state.correctCount})", "सही (${state.correctCount})")) }
                    )
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (indexedQuestions.isEmpty()) {
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Text(
                                    text = "No questions in this filter.",
                                    modifier = Modifier.padding(20.dp),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    items(indexedQuestions.size, key = { indexedQuestions[it].second.id }) { pos ->
                        val (origIndex, q) = indexedQuestions[pos]
                        val sel = state.selectedOptions[q.id] ?: "E"
                        val isCorrect = sel == q.correctOption
                        val isSkipped = sel == "E"
                        val statusColor = when {
                            isCorrect -> EmeraldSuccess
                            isSkipped -> AmberHint
                            else -> RoseError
                        }
                        val statusLabel = when {
                            isCorrect -> language.tr("Correct", "सही")
                            isSkipped -> language.tr("Skipped", "छोड़ा गया")
                            else -> language.tr("Wrong", "गलत")
                        }

                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, statusColor.copy(alpha = 0.25f))
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = NavyPrimary.copy(alpha = 0.1f)
                                        ) {
                                            Text(
                                                text = "Q${origIndex + 1}",
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Text(
                                            text = q.topic,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = statusColor.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = statusLabel,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = statusColor
                                        )
                                    }
                                }

                                Text(
                                    text = q.displayQuestion(language),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )

                                val options = listOf(
                                    "A" to q.displayOptionA(language),
                                    "B" to q.displayOptionB(language),
                                    "C" to q.displayOptionC(language),
                                    "D" to q.displayOptionD(language)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    options.forEach { (key, text) ->
                                        val isOptCorrect = key == q.correctOption
                                        val isOptUserWrong = key == sel && !isCorrect
                                        val optBg = when {
                                            isOptCorrect -> EmeraldSuccess.copy(alpha = 0.12f)
                                            isOptUserWrong -> RoseError.copy(alpha = 0.12f)
                                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                        }
                                        val optTextColor = when {
                                            isOptCorrect -> EmeraldSuccess
                                            isOptUserWrong -> RoseError
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = optBg
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = "$key. $text",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = if (isOptCorrect || isOptUserWrong) FontWeight.Bold else FontWeight.Normal,
                                                    color = optTextColor,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (isOptCorrect) {
                                                    Icon(
                                                        Icons.Rounded.CheckCircle,
                                                        contentDescription = "Correct",
                                                        tint = EmeraldSuccess,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                } else if (isOptUserWrong) {
                                                    Icon(
                                                        Icons.Rounded.Close,
                                                        contentDescription = "Your Answer",
                                                        tint = RoseError,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.32f)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.Lightbulb,
                                                contentDescription = null,
                                                tint = AmberHint,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = language.tr("Explanation", "व्याख्या"),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Text(
                                            text = q.displayExplanation(language).ifBlank {
                                                language.tr("Correct answer is Option ${q.correctOption}.", "सही उत्तर विकल्प ${q.correctOption} है।")
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        TextButton(
                                            onClick = { sendQuestionDoubtEmail(context, q) },
                                            contentPadding = PaddingValues(horizontal = 0.dp, vertical = 0.dp)
                                        ) {
                                            Icon(Icons.Rounded.Email, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = language.tr("Any doubt? Email sooryavanshi598@gmail.com", "कोई संदेह है? ईमेल करें: sooryavanshi598@gmail.com"),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold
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
    }
}

@Composable
private fun StatPillCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    color: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = color)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = color)
        }
    }
}

@Composable
private fun RoughScratchpadPanel(
    title: String,
    strokes: MutableList<Pair<List<Offset>, Color>>,
    activeColor: Color,
    onSelectColor: (Color) -> Unit,
    onUndo: () -> Unit,
    onClear: () -> Unit,
    onClose: () -> Unit
) {
    val activeStroke = remember { mutableStateListOf<Offset>() }
    var strokeTick by remember { mutableIntStateOf(0) }
    val latestColor by rememberUpdatedState(activeColor)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    listOf(NavyPrimary, Color(0xFFFF922B), EmeraldSuccess).forEach { c ->
                        val isSelected = activeColor == c
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .then(
                                    if (isSelected) {
                                        Modifier
                                            .border(2.dp, MaterialTheme.colorScheme.onPrimaryContainer, CircleShape)
                                            .padding(3.dp)
                                    } else {
                                        Modifier.padding(2.dp)
                                    }
                                )
                                .clip(CircleShape)
                                .background(c)
                                .clickable { onSelectColor(c) }
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onUndo, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onClear, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                    }
                }
            }
            val drawPath = remember { Path() }
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(Color(0xFFFAFCFF))
                    .pointerInput(strokes) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                activeStroke.clear()
                                activeStroke.add(offset)
                                strokeTick++
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                activeStroke.add(change.position)
                                strokeTick++
                            },
                            onDragEnd = {
                                if (activeStroke.size > 1) {
                                    strokes.add(activeStroke.toList() to latestColor)
                                }
                                activeStroke.clear()
                                strokeTick++
                            },
                            onDragCancel = {
                                activeStroke.clear()
                                strokeTick++
                            }
                        )
                    }
            ) {
                @Suppress("UNUSED_EXPRESSION")
                strokeTick
                fun drawPts(pts: List<Offset>, color: Color) {
                    if (pts.size < 2) return
                    drawPath.reset()
                    drawPath.moveTo(pts.first().x, pts.first().y)
                    for (i in 1 until pts.size) {
                        drawPath.lineTo(pts[i].x, pts[i].y)
                    }
                    drawPath(
                        path = drawPath,
                        color = color,
                        style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
                strokes.forEach { (pts, col) -> drawPts(pts, col) }
                drawPts(activeStroke, latestColor)
            }
        }
    }
}

internal fun splitExplanationIntoHints(
    explanation: String,
    language: AppLanguage = AppLanguage.ENGLISH
): List<String> {
    val parts = explanation.split(Regex("(?<=[.;।])\\s+")).filter { it.isNotBlank() }
    val step2Fallback = language.tr(
        "Check the formula & units carefully.",
        "सूत्र और इकाइयों की सावधानी से जांच करें।"
    )
    val step3Fallback = language.tr(
        "Compare with the 4 options.",
        "सभी 4 विकल्पों से मिलान करें।"
    )
    val finalComputeFallback = language.tr(
        "Compute the final value carefully.",
        "अंतिम मान की गणना सावधानी से करें।"
    )
    return when {
        parts.isEmpty() -> listOf(explanation)
        parts.size == 1 -> listOf(parts[0], step2Fallback, step3Fallback)
        parts.size == 2 -> listOf(parts[0], parts[1], finalComputeFallback)
        else -> listOf(parts[0], parts[1], parts.drop(2).joinToString(" "))
    }
}

@Composable
private fun QuizTimerPill(
    mode: StudyMode,
    isPaused: Boolean,
    timerFlow: StateFlow<QuizTimerState>,
    onClick: () -> Unit
) {
    val timer by timerFlow.collectAsState()
    val timerSec = if (mode == StudyMode.MOCK) timer.remainingSeconds else timer.elapsedSeconds
    val timerText = String.format(Locale.US, "%02d:%02d", timerSec / 60, timerSec % 60)
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        color = Color.White.copy(alpha = 0.16f),
        shape = RoundedCornerShape(50)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                contentDescription = if (isPaused) "Resume Timer" else "Pause Timer",
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = timerText,
                color = if (mode == StudyMode.MOCK && timerSec < 60) Color(0xFFFCA5A5) else Color.White,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Composable
private fun PaletteLegendItem(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun sendQuestionDoubtEmail(context: android.content.Context, q: QuestionEntity) {
    val subject = "GanitDost Question Doubt - ID #${q.id} (${q.topic})"
    val body = buildString {
        appendLine("Hi GanitDost Support,")
        appendLine()
        appendLine("I have a doubt in this question:")
        appendLine("Question ID: ${q.id}")
        appendLine("Topic: ${q.topic}")
        appendLine("Question: ${q.question}")
        appendLine("A) ${q.optionA}")
        appendLine("B) ${q.optionB}")
        appendLine("C) ${q.optionC}")
        appendLine("D) ${q.optionD}")
        appendLine("Given Answer: ${q.correctOption}")
        appendLine()
        appendLine("My Doubt:")
    }
    val mailtoIntent = android.content.Intent(android.content.Intent.ACTION_SENDTO).apply {
        data = android.net.Uri.parse("mailto:sooryavanshi598@gmail.com")
        putExtra(android.content.Intent.EXTRA_SUBJECT, subject)
        putExtra(android.content.Intent.EXTRA_TEXT, body)
    }
    runCatching {
        context.startActivity(android.content.Intent.createChooser(mailtoIntent, "Ask Doubt via Email"))
    }.onFailure {
        val fallback = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
            type = "message/rfc822"
            putExtra(android.content.Intent.EXTRA_EMAIL, arrayOf("sooryavanshi598@gmail.com"))
            putExtra(android.content.Intent.EXTRA_SUBJECT, subject)
            putExtra(android.content.Intent.EXTRA_TEXT, body)
        }
        runCatching {
            context.startActivity(android.content.Intent.createChooser(fallback, "Ask Doubt via Email"))
        }
    }
}
