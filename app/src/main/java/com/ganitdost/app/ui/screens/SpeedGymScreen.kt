package com.ganitdost.app.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganitdost.app.data.prefs.AppLanguage
import com.ganitdost.app.ui.components.GdCard
import com.ganitdost.app.ui.components.GdPrimaryButton
import com.ganitdost.app.ui.components.GdRadius
import com.ganitdost.app.ui.components.GdResponsiveContainer
import com.ganitdost.app.ui.components.GdSpacing
import com.ganitdost.app.ui.components.GdTopBar
import com.ganitdost.app.ui.i18n.tr
import com.ganitdost.app.ui.theme.EmeraldSuccess
import com.ganitdost.app.ui.theme.NavyPrimary
import com.ganitdost.app.ui.theme.RoseError
import com.ganitdost.app.ui.theme.SaffronOrange
import kotlinx.coroutines.delay
import kotlin.random.Random

data class MentalProblem(
    val prompt: String,
    val tag: String,
    val options: List<Int>,
    val answer: Int
)

fun generateMentalMathProblem(random: Random = Random.Default): MentalProblem {
    val type = random.nextInt(5)
    val (prompt, tag, answer) = when (type) {
        0 -> {
            val n = random.nextInt(11, 36)
            Triple("$n² = ?", "Square", n * n)
        }
        1 -> {
            val n = random.nextInt(11, 36)
            Triple("√${n * n} = ?", "Root", n)
        }
        2 -> {
            val a = random.nextInt(12, 26)
            val b = random.nextInt(11, 20)
            Triple("$a × $b = ?", "Multiply", a * b)
        }
        3 -> {
            val pcts = listOf(10, 15, 20, 25, 30, 40, 50, 75)
            val p = pcts[random.nextInt(pcts.size)]
            val base = random.nextInt(2, 25) * 20
            Triple("$p% of $base = ?", "Percent", (p * base) / 100)
        }
        else -> {
            val a = random.nextInt(25, 95)
            val b = random.nextInt(15, 65)
            val c = random.nextInt(10, 40)
            Triple("$a + $b − $c = ?", "Quick Add", a + b - c)
        }
    }

    val distractors = mutableSetOf(answer)
    val deltas = listOf(-10, -4, -2, -1, 1, 2, 4, 10, 20)
    while (distractors.size < 4) {
        val candidate = (answer + deltas[random.nextInt(deltas.size)]).coerceAtLeast(1)
        distractors.add(candidate)
    }
    return MentalProblem(
        prompt = prompt,
        tag = tag,
        options = distractors.shuffled(random),
        answer = answer
    )
}

@Composable
fun SpeedGymScreen(
    bestScore: Int,
    language: AppLanguage = AppLanguage.ENGLISH,
    onFinishSprint: (Int) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var roundKey by rememberSaveable { mutableIntStateOf(0) }
    var timeLeft by rememberSaveable(roundKey) { mutableIntStateOf(60) }
    var score by rememberSaveable(roundKey) { mutableIntStateOf(0) }
    var streak by rememberSaveable(roundKey) { mutableIntStateOf(0) }
    var attempts by rememberSaveable(roundKey) { mutableIntStateOf(0) }
    var problem by remember(roundKey) { mutableStateOf(generateMentalMathProblem()) }
    var isFinished by rememberSaveable(roundKey) { mutableStateOf(false) }
    var lastTapCorrect by remember(roundKey) { mutableStateOf<Boolean?>(null) }
    var feedbackTick by remember(roundKey) { mutableIntStateOf(0) }

    LaunchedEffect(feedbackTick) {
        if (feedbackTick > 0) {
            delay(450)
            lastTapCorrect = null
        }
    }

    LaunchedEffect(roundKey, isFinished) {
        if (isFinished) return@LaunchedEffect
        while (timeLeft > 0) {
            delay(1000)
            timeLeft--
        }
        isFinished = true
        onFinishSprint(score)
    }

    Scaffold(
        topBar = {
            GdTopBar(
                title = language.tr("60s Speed Gym", "60s स्पीड जिम"),
                subtitle = language.tr("No-Pen Mental Math Sprint", "बिना पेन मानसिक गणित अभ्यास"),
                onBack = onBack,
                actions = {
                    Surface(
                        modifier = Modifier.padding(end = 12.dp),
                        color = Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "${timeLeft}s",
                            color = if (timeLeft <= 10) SaffronOrange else Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        GdResponsiveContainer(
            modifier = Modifier
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (isFinished) {
                val accuracy = if (attempts > 0) (score * 100) / attempts else 0
                val displayBest = maxOf(bestScore, score)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                        .padding(GdSpacing.lg),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    GdCard(
                        containerColor = NavyPrimary,
                        borderColor = NavyPrimary,
                        radius = GdRadius.xl,
                        contentPadding = GdSpacing.xxl
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(GdSpacing.md)
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = SaffronOrange, modifier = Modifier.size(54.dp))
                            Text(language.tr("Time's Up!", "समय समाप्त!"), style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(
                                text = language.tr("$score Correct", "$score सही"),
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color(0xFF34D399),
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = language.tr(
                                    "Speed: $score Qs/min · Accuracy: $accuracy% · Best: $displayBest",
                                    "गति: $score प्रश्न/मिनट · सटीकता: $accuracy% · सर्वश्रेष्ठ: $displayBest"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.85f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(Modifier.height(GdSpacing.xl))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(GdSpacing.md)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val msg = "I solved $score mental math questions in 60 seconds ($accuracy% accuracy) on GanitDost Speed Gym! Beat my score: https://play.google.com/store/apps/details?id=${context.packageName}"
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, msg)
                                }
                                runCatching { context.startActivity(Intent.createChooser(intent, "Share Speed Score")) }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(GdRadius.md)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(language.tr("Share", "शेयर करें"), fontWeight = FontWeight.Bold)
                        }
                        GdPrimaryButton(
                            text = language.tr("Play Again", "फिर खेलें"),
                            icon = Icons.Rounded.Refresh,
                            modifier = Modifier.weight(1f),
                            onClick = { roundKey++ }
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                        .padding(GdSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(GdSpacing.lg)
                ) {
                    val progress by animateFloatAsState(targetValue = timeLeft / 60f, label = "gym_timer")
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = if (timeLeft <= 10) RoseError else SaffronOrange,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = EmeraldSuccess.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Bolt, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(16.dp))
                                Text(language.tr("Score: $score", "स्कोर: $score"), color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                            }
                        }
                        Surface(
                            color = SaffronOrange.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = SaffronOrange, modifier = Modifier.size(16.dp))
                                Text(language.tr("Combo: ${streak}x", "कॉम्बो: ${streak}x"), color = SaffronOrange, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(language.tr("Best: $bestScore", "सर्वश्रेष्ठ: $bestScore"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    GdCard(
                        radius = GdRadius.xl,
                        contentPadding = GdSpacing.xxl,
                        borderColor = when (lastTapCorrect) {
                            true -> EmeraldSuccess
                            false -> RoseError
                            null -> null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(GdSpacing.md)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = problem.tag,
                                        color = MaterialTheme.colorScheme.primary,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                AnimatedVisibility(visible = lastTapCorrect != null) {
                                    val ok = lastTapCorrect == true
                                    Surface(
                                        color = (if (ok) EmeraldSuccess else RoseError).copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, (if (ok) EmeraldSuccess else RoseError).copy(alpha = 0.4f))
                                    ) {
                                        Text(
                                            text = if (ok) "+1 ✓" else "✕",
                                            color = if (ok) EmeraldSuccess else RoseError,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = problem.prompt,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(GdSpacing.md)) {
                        problem.options.chunked(2).forEach { rowOpts ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(GdSpacing.md)
                            ) {
                                rowOpts.forEach { opt ->
                                    Button(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            attempts++
                                            val ok = opt == problem.answer
                                            lastTapCorrect = ok
                                            feedbackTick++
                                            if (ok) {
                                                score++
                                                streak++
                                            } else {
                                                streak = 0
                                            }
                                            problem = generateMentalMathProblem()
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(64.dp),
                                        shape = RoundedCornerShape(GdRadius.md),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = NavyPrimary,
                                            contentColor = Color.White
                                        )
                                    ) {
                                        Text(
                                            text = "$opt",
                                            fontSize = 22.sp,
                                            fontWeight = FontWeight.Bold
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
