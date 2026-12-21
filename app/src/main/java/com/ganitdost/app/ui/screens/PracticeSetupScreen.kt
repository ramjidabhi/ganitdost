package com.ganitdost.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ganitdost.app.data.local.SubcategoryEntity
import com.ganitdost.app.data.prefs.AppLanguage
import com.ganitdost.app.ui.StudyMode
import com.ganitdost.app.ui.components.GdCard
import com.ganitdost.app.ui.components.GdEmptyState
import com.ganitdost.app.ui.components.GdPrimaryButton
import com.ganitdost.app.ui.components.GdRadius
import com.ganitdost.app.ui.components.GdResponsiveContainer
import com.ganitdost.app.ui.components.GdSpacing
import com.ganitdost.app.ui.components.GdTopBar
import com.ganitdost.app.ui.i18n.AppStrings
import com.ganitdost.app.ui.i18n.tr

@Composable
fun PracticeSetupScreen(
    strings: AppStrings,
    language: AppLanguage = AppLanguage.ENGLISH,
    subcategories: List<SubcategoryEntity>,
    initialCategoryFilter: String = "ALL",
    defaultNegativeMarking: Double = 0.0,
    onBack: () -> Unit,
    onStartTest: (subcategoryIds: List<String>, mode: StudyMode, count: Int, categoryFilter: String, unattemptedOnly: Boolean, negativeMarking: Double) -> Unit
) {
    val hasReasoning = remember(subcategories) { subcategories.any { it.category == "REASONING" } }
    var selectedMode by rememberSaveable { mutableStateOf(StudyMode.PRACTICE) }
    var categoryFilter by rememberSaveable(initialCategoryFilter, hasReasoning) {
        mutableStateOf(
            if (initialCategoryFilter == "REASONING" && !hasReasoning) "ALL" else initialCategoryFilter
        )
    }
    var selectedSubIds by rememberSaveable(initialCategoryFilter) { mutableStateOf(emptyList<String>()) }
    var questionCount by rememberSaveable { mutableIntStateOf(25) }
    var unattemptedOnly by rememberSaveable { mutableStateOf(true) }
    var negativeMarking by rememberSaveable(defaultNegativeMarking) { mutableDoubleStateOf(defaultNegativeMarking) }
    var searchQuery by rememberSaveable { mutableStateOf("") }

    val filteredSubcategories = remember(subcategories, categoryFilter, searchQuery) {
        subcategories.filter { sub ->
            val matchesCat = categoryFilter == "ALL" || sub.category == categoryFilter
            val matchesQuery = searchQuery.isBlank() || sub.name.contains(searchQuery, ignoreCase = true)
            matchesCat && matchesQuery
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            GdTopBar(
                title = strings.practiceSetup,
                onBack = onBack,
                actions = {
                    if (selectedSubIds.isNotEmpty()) {
                        TextButton(onClick = { selectedSubIds = emptyList() }) {
                            Text(strings.clearLabel, color = Color.White)
                        }
                    }
                }
            )
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.navigationBarsPadding()) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = GdSpacing.lg, vertical = GdSpacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(GdSpacing.md)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            val topicHint = if (selectedSubIds.isNotEmpty()) {
                                language.tr("${selectedSubIds.size} topics · ", "${selectedSubIds.size} विषय · ")
                            } else ""
                            Text(
                                text = "$topicHint$questionCount ${language.tr("Qs", "प्रश्न")}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (selectedMode == StudyMode.MOCK) strings.mockExam else strings.practiceMode,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        GdPrimaryButton(
                            text = strings.startTestNow,
                            icon = Icons.Rounded.PlayArrow,
                            onClick = {
                                onStartTest(
                                    selectedSubIds,
                                    selectedMode,
                                    questionCount,
                                    categoryFilter,
                                    unattemptedOnly,
                                    if (selectedMode == StudyMode.MOCK) negativeMarking else 0.0
                                )
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        GdResponsiveContainer(
            modifier = Modifier
                .padding(innerPadding)
                .imePadding()
                .background(MaterialTheme.colorScheme.background)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(GdSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(GdSpacing.md)
            ) {
                // Study Mode Card
                item {
                    GdCard {
                        Text(strings.studyMode, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(GdSpacing.md)
                        ) {
                            ModeOptionCard(
                                modifier = Modifier.weight(1f),
                                title = strings.practiceMode,
                                icon = Icons.Rounded.PlayArrow,
                                selected = selectedMode == StudyMode.PRACTICE,
                                onClick = { selectedMode = StudyMode.PRACTICE }
                            )
                            ModeOptionCard(
                                modifier = Modifier.weight(1f),
                                title = strings.mockExam,
                                icon = Icons.Rounded.Timer,
                                selected = selectedMode == StudyMode.MOCK,
                                onClick = { selectedMode = StudyMode.MOCK }
                            )
                        }
                    }
                }

                // Category & Question Count Card
                item {
                    GdCard {
                        Text(strings.categoryAndCount, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(GdSpacing.sm)
                        ) {
                            val categoryOptions = buildList {
                                add("ALL" to strings.allLabel)
                                add("MATH" to strings.mathShort)
                                if (hasReasoning) add("REASONING" to strings.reasoningShort)
                            }
                            categoryOptions.forEach { (key, label) ->
                                FilterChip(
                                    selected = categoryFilter == key,
                                    onClick = {
                                        categoryFilter = key
                                        selectedSubIds = emptyList()
                                    },
                                    label = { Text(label) }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(GdSpacing.sm)
                        ) {
                            listOf(10, 25, 50, 100).forEach { count ->
                                FilterChip(
                                    selected = questionCount == count,
                                    onClick = { questionCount = count },
                                    label = { Text("$count") }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = strings.freshQsOnly,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Switch(checked = unattemptedOnly, onCheckedChange = { unattemptedOnly = it })
                        }
                        if (selectedMode == StudyMode.MOCK) {
                            Text(strings.negativeMarking, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(GdSpacing.sm)
                            ) {
                                listOf(0.0 to strings.noNegativeLabel, 0.25 to "-0.25", 0.33 to "-0.33", 0.5 to "-0.5").forEach { (penalty, label) ->
                                    FilterChip(
                                        selected = negativeMarking == penalty,
                                        onClick = { negativeMarking = penalty },
                                        label = { Text(label) }
                                    )
                                }
                            }
                        }
                    }
                }

                // Search Bar Header
                item {
                    GdCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (selectedSubIds.isEmpty()) {
                                    "${strings.selectSubcategories} (${strings.allLabel})"
                                } else {
                                    "${strings.selectSubcategories} (${selectedSubIds.size})"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            if (selectedSubIds.isNotEmpty()) {
                                TextButton(onClick = { selectedSubIds = emptyList() }) {
                                    Text(strings.clearLabel)
                                }
                            }
                        }

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            placeholder = { Text(strings.searchTopicsPlaceholder) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(GdRadius.md)
                        )
                    }
                }

                if (filteredSubcategories.isEmpty()) {
                    item {
                        GdEmptyState(
                            icon = Icons.Rounded.Search,
                            title = strings.noTopicsFound,
                            subtitle = language.tr("Clear your search or switch category.", "खोज साफ़ करें या श्रेणी बदलें।")
                        )
                    }
                } else {
                    items(
                        items = filteredSubcategories.chunked(2),
                        key = { row -> row.first().id }
                    ) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { sub ->
                                val isSelected = sub.id in selectedSubIds
                                GdCard(
                                    modifier = Modifier.weight(1f),
                                    selected = isSelected,
                                    onClick = {
                                        selectedSubIds = if (isSelected) selectedSubIds - sub.id else selectedSubIds + sub.id
                                    },
                                    radius = GdRadius.md,
                                    contentPadding = GdSpacing.md
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = sub.name,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = language.tr("${sub.questionCount} Qs", "${sub.questionCount} प्रश्न"),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (isSelected) {
                                            Spacer(Modifier.width(GdSpacing.xs))
                                            Icon(
                                                Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            if (pair.size == 1) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeOptionCard(
    modifier: Modifier = Modifier,
    title: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    GdCard(
        modifier = modifier,
        selected = selected,
        onClick = onClick,
        radius = GdRadius.md,
        contentPadding = GdSpacing.md
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (selected) {
                Icon(
                    Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}
