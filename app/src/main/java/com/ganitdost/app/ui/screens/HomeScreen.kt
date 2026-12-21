package com.ganitdost.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ganitdost.app.data.local.SubcategoryEntity
import com.ganitdost.app.data.local.WeakTopicStat
import com.ganitdost.app.data.prefs.UserPrefsState
import com.ganitdost.app.ui.components.GanitDostBrandMark
import com.ganitdost.app.ui.components.GdResponsiveContainer
import com.ganitdost.app.ui.i18n.AppStrings
import com.ganitdost.app.ui.i18n.tr
import com.ganitdost.app.ui.theme.AmberHint
import com.ganitdost.app.ui.theme.EmeraldSuccess
import com.ganitdost.app.ui.theme.NavyDark
import com.ganitdost.app.ui.theme.NavyPrimary
import com.ganitdost.app.ui.theme.RoseError
import com.ganitdost.app.ui.theme.RoyalBlue
import com.ganitdost.app.ui.theme.SaffronOrange
import com.ganitdost.app.ui.theme.VioletAccent
import java.time.LocalDate
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    strings: AppStrings,
    prefs: UserPrefsState,
    activeExamName: String,
    syllabusTopics: List<SubcategoryEntity>,
    weakestTopics: List<WeakTopicStat>,
    totalQuestions: Int,
    solvedCount: Int,
    testsCount: Int,
    avgAccuracy: Double,
    mistakeCount: Int,
    bookmarkCount: Int,
    onQuickPractice: () -> Unit,
    onOpenPracticeSetup: () -> Unit = {},
    onStartQuickDemo: () -> Unit = {},
    onOpenBookmarks: () -> Unit,
    onOpenMistakeVault: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    onSwitchExam: () -> Unit,
    onStartDailyChallenge: () -> Unit,
    onStartSpeedGym: () -> Unit,
    onOpenFormulaDeck: () -> Unit,
    onStartWeakTopicBoost: (WeakTopicStat) -> Unit,
    onStartTopicQuiz: (SubcategoryEntity) -> Unit,
    onSelectCategory: (String) -> Unit
) {
    val isDailyDoneToday = remember(prefs.lastDailyChallengeDay) {
        prefs.lastDailyChallengeDay == LocalDate.now().toEpochDay()
    }
    val hasReasoningTopics = remember(syllabusTopics) {
        syllabusTopics.any { it.category == "REASONING" }
    }
    var topicFilter by rememberSaveable(hasReasoningTopics) {
        mutableStateOf("ALL")
    }
    val visibleTopics = remember(syllabusTopics, topicFilter) {
        if (topicFilter == "ALL") syllabusTopics
        else syllabusTopics.filter { it.category == topicFilter }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = NavyPrimary,
                    titleContentColor = Color.White
                ),
                title = {
                    GanitDostBrandMark(onDarkBackground = true, iconSize = 32.dp)
                },
                actions = {
                    Surface(
                        color = Color.White.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Rounded.LocalFireDepartment,
                                contentDescription = "Streak",
                                tint = Color(0xFFFBBF24),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${prefs.streakDays}d",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = Color.White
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
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Iconic Hero Card
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Brush.linearGradient(listOf(NavyDark, NavyPrimary, RoyalBlue)))
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Exam Selector Pill
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onSwitchExam),
                            color = Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.School, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(20.dp))
                                    Text(
                                        text = activeExamName,
                                        color = Color.White,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Switch", tint = Color(0xFF93C5FD), modifier = Modifier.size(18.dp))
                            }
                        }

                        // Symbolic 3-Stat Row (Solved, Accuracy, Tests)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HeroStatChip(Modifier.weight(1f), Icons.Rounded.TaskAlt, "$solvedCount", strings.solvedLabel, Color(0xFF34D399))
                            HeroStatChip(Modifier.weight(1f), Icons.Rounded.Speed, String.format(Locale.US, "%.0f%%", avgAccuracy), strings.accuracyLabel, Color(0xFFFBBF24))
                            HeroStatChip(Modifier.weight(1f), Icons.Rounded.History, "$testsCount", strings.testsLabel, Color(0xFF93C5FD))
                        }

                        val targetProgress = if (totalQuestions > 0) (solvedCount.toFloat() / totalQuestions).coerceIn(0f, 1f) else 0f
                        val progress by animateFloatAsState(targetValue = targetProgress, label = "home_progress")
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = Color(0xFF34D399),
                            trackColor = Color.White.copy(alpha = 0.22f)
                        )

                        Button(
                            onClick = onStartDailyChallenge,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDailyDoneToday) Color(0xFFD1FAE5) else Color.White,
                                contentColor = if (isDailyDoneToday) EmeraldSuccess else NavyPrimary
                            )
                        ) {
                            Icon(
                                if (isDailyDoneToday) Icons.Rounded.CheckCircle else Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isDailyDoneToday) strings.dailyChallengeDone else strings.dailyChallenge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 1-Tap 10Q Trending Demo for first-time users (disappears after 1st test)
            if (testsCount == 0 && solvedCount == 0) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(onClick = onStartQuickDemo),
                        shape = RoundedCornerShape(16.dp),
                        color = SaffronOrange.copy(alpha = 0.14f),
                        border = BorderStroke(1.5.dp, SaffronOrange)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(SaffronOrange),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = prefs.language.tr(
                                            "Trending 10Q Demo Quiz",
                                            "ट्रेंडिंग 10 प्रश्नों का डेमो क्विज़"
                                        ),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = prefs.language.tr(
                                            "1-tap preview with hints, Rough Pad & solutions",
                                            "हिंट, रफ पैड और हल के साथ तुरंत अभ्यास"
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Start Demo",
                                tint = SaffronOrange,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // 2 Primary Study Options on Home (Quick Practice vs Custom Mock Exam)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconicActionTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.PlayArrow,
                        tint = RoyalBlue,
                        title = strings.quickPractice,
                        badge = "25 Qs",
                        onClick = onQuickPractice
                    )
                    IconicActionTile(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Rounded.AutoAwesome,
                        tint = EmeraldSuccess,
                        title = strings.mockExam,
                        badge = prefs.language.tr("Custom", "कस्टम"),
                        onClick = onOpenPracticeSetup
                    )
                }
            }

            // Compact Study Tools Strip (Mistake Vault, Bookmarks, Formula Deck, Speed Gym, History)
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        CompactToolChip(
                            icon = Icons.Rounded.ReportProblem,
                            tint = RoseError,
                            title = strings.mistakeVault,
                            badge = "$mistakeCount",
                            onClick = onOpenMistakeVault
                        )
                    }
                    item {
                        CompactToolChip(
                            icon = Icons.Rounded.Bookmark,
                            tint = AmberHint,
                            title = strings.bookmarks,
                            badge = "$bookmarkCount",
                            onClick = onOpenBookmarks
                        )
                    }
                    item {
                        CompactToolChip(
                            icon = Icons.AutoMirrored.Rounded.MenuBook,
                            tint = RoyalBlue,
                            title = strings.formulaDeckTitle,
                            badge = strings.tricksBadge,
                            onClick = onOpenFormulaDeck
                        )
                    }
                    item {
                        CompactToolChip(
                            icon = Icons.Rounded.Speed,
                            tint = SaffronOrange,
                            title = strings.speedGymTitle,
                            badge = if (prefs.speedGymBestScore > 0) "${prefs.speedGymBestScore}" else strings.noPenBadge,
                            onClick = onStartSpeedGym
                        )
                    }
                    item {
                        CompactToolChip(
                            icon = Icons.Rounded.History,
                            tint = VioletAccent,
                            title = strings.testHistory,
                            badge = "$testsCount",
                            onClick = onOpenHistory
                        )
                    }
                }
            }

            // Smart Weakest Topics Detector (shows once user has >=3 attempts in any topic)
            if (weakestTopics.isNotEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, RoseError.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.TrendingDown, contentDescription = null, tint = RoseError, modifier = Modifier.size(18.dp))
                                Text(
                                    text = strings.weakTopicsTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                weakestTopics.forEach { wt ->
                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onStartWeakTopicBoost(wt) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = RoseError.copy(alpha = 0.08f),
                                        border = BorderStroke(1.dp, RoseError.copy(alpha = 0.25f))
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = wt.name,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = prefs.language.tr("${wt.accuracyPercent}% Acc", "${wt.accuracyPercent}% सटीक"),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = RoseError,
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

            // Iconic Category Cards (placed prominently above syllabus topics)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CategoryIconCard(
                        modifier = Modifier.weight(1f),
                        title = strings.mathCategory,
                        icon = Icons.Rounded.Calculate,
                        accent = RoyalBlue,
                        onClick = { onSelectCategory("MATH") }
                    )
                    if (hasReasoningTopics) {
                        CategoryIconCard(
                            modifier = Modifier.weight(1f),
                            title = strings.reasoningCategory,
                            icon = Icons.Rounded.Psychology,
                            accent = EmeraldSuccess,
                            onClick = { onSelectCategory("REASONING") }
                        )
                    }
                }
            }

            // Square-Bracket Highlighted Filter Row (All / Math / Reasoning) + See All
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val filterItems = buildList {
                            add("ALL" to strings.allLabel)
                            add("MATH" to strings.mathShort)
                            if (hasReasoningTopics) add("REASONING" to strings.reasoningShort)
                        }
                        filterItems.forEach { (key, label) ->
                            val selected = topicFilter == key
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { topicFilter = key },
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) NavyPrimary else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (selected) 2.dp else 1.dp,
                                    color = if (selected) RoyalBlue else MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Text(
                                    text = label,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                    TextButton(onClick = { onSelectCategory(topicFilter) }) {
                        Text(prefs.language.tr("See All →", "सभी देखें →"), fontWeight = FontWeight.Bold)
                    }
                }
            }

            // 2-Column Vertical Grid of All Syllabus Topics (cleaner readability on 5.0–5.5" screens)
            items(
                items = visibleTopics.chunked(2),
                key = { row -> row.first().id }
            ) { rowTopics ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowTopics.forEach { sub ->
                        val isMath = sub.category == "MATH"
                        val accent = if (isMath) RoyalBlue else EmeraldSuccess
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onStartTopicQuiz(sub) },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(accent.copy(alpha = 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            if (isMath) Icons.Rounded.Calculate else Icons.Rounded.Psychology,
                                            contentDescription = null,
                                            tint = accent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Icon(
                                        Icons.Rounded.PlayArrow,
                                        contentDescription = "Start",
                                        tint = accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = sub.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    minLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = prefs.language.tr("${sub.questionCount} Qs", "${sub.questionCount} प्रश्न"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    if (rowTopics.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun HeroStatChip(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    value: String,
    label: String,
    tint: Color
) {
    Surface(
        modifier = modifier,
        color = Color.White.copy(alpha = 0.12f),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Column {
                Text(
                    text = value,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1
                )
                Text(
                    text = label,
                    color = Color.White.copy(alpha = 0.78f),
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun IconicActionTile(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    tint: Color,
    title: String,
    badge: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(tint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = tint,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun CategoryIconCard(
    modifier: Modifier = Modifier,
    title: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(26.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CompactToolChip(
    icon: ImageVector,
    tint: Color,
    title: String,
    badge: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            Surface(
                color = tint.copy(alpha = 0.14f),
                shape = RoundedCornerShape(999.dp)
            ) {
                Text(
                    text = badge,
                    color = tint,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
        }
    }
}
