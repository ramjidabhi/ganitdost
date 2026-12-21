package com.ganitdost.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ganitdost.app.data.model.ExamCatalog
import com.ganitdost.app.data.model.ExamGroup
import com.ganitdost.app.data.model.ExamProfile
import com.ganitdost.app.data.prefs.AppLanguage
import com.ganitdost.app.ui.components.GdCard
import com.ganitdost.app.ui.components.GdEmptyState
import com.ganitdost.app.ui.components.GdIconBadge
import com.ganitdost.app.ui.components.GdPrimaryButton
import com.ganitdost.app.ui.components.GdRadius
import com.ganitdost.app.ui.components.GdResponsiveContainer
import com.ganitdost.app.ui.components.GdSpacing
import com.ganitdost.app.ui.components.GdTopBar
import com.ganitdost.app.ui.i18n.AppStrings
import com.ganitdost.app.ui.i18n.tr
import com.ganitdost.app.ui.theme.EmeraldSuccess

@Composable
fun ExamSelectorScreen(
    strings: AppStrings,
    language: AppLanguage = AppLanguage.ENGLISH,
    currentExamId: String,
    canDismiss: Boolean,
    onSelectExam: (ExamProfile) -> Unit,
    onBack: () -> Unit
) {
    var selectedGroup by rememberSaveable { mutableStateOf(ExamGroup.ALL) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var pendingExamId by rememberSaveable(currentExamId) {
        mutableStateOf(
            if (currentExamId.isNotEmpty()) currentExamId
            else ExamCatalog.ALL_EXAMS_PROFILE.id
        )
    }
    val pendingExam = remember(pendingExamId) { ExamCatalog.findById(pendingExamId) }

    val filtered = remember(selectedGroup, searchQuery) {
        ExamCatalog.exams.filter { exam ->
            val groupMatch = selectedGroup == ExamGroup.ALL || exam.group == selectedGroup
            val queryMatch = searchQuery.isBlank() ||
                exam.name.contains(searchQuery, ignoreCase = true) ||
                exam.group.label.contains(searchQuery, ignoreCase = true)
            groupMatch && queryMatch
        }
    }

    Scaffold(
        topBar = {
            GdTopBar(
                title = strings.targetExamTitle,
                subtitle = strings.targetExamSubtitle,
                onBack = if (canDismiss) onBack else null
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
                            Text(
                                text = pendingExam.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (pendingExam.id == "ALL") {
                                    language.tr("All Math & Reasoning Topics", "सभी गणित और रीजनिंग विषय")
                                } else {
                                    language.tr(
                                        "${pendingExam.mathNums.size} Math + ${pendingExam.reasoningNums.size} Reasoning",
                                        "${pendingExam.mathNums.size} गणित + ${pendingExam.reasoningNums.size} रीजनिंग"
                                    )
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        GdPrimaryButton(
                            text = strings.continueLabel,
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            onClick = { onSelectExam(pendingExam) }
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
            Column(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier.padding(horizontal = GdSpacing.lg, vertical = GdSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(GdSpacing.sm)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text(language.tr("Search SSC, RRB, GPSC, SBI, CAT...", "SSC, RRB, GPSC, SBI, CAT खोजें...")) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(GdRadius.md)
                    )

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(GdSpacing.sm)
                    ) {
                        ExamGroup.entries.forEach { group ->
                            FilterChip(
                                selected = selectedGroup == group,
                                onClick = { selectedGroup = group },
                                label = { Text(group.label) }
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = GdSpacing.lg, end = GdSpacing.lg, bottom = GdSpacing.lg),
                    verticalArrangement = Arrangement.spacedBy(GdSpacing.sm)
                ) {
                    if (filtered.isEmpty()) {
                        item {
                            GdEmptyState(
                                icon = Icons.Rounded.Search,
                                title = language.tr("No matching exams", "कोई मिलती परीक्षा नहीं मिली"),
                                subtitle = language.tr("Try a different keyword or select All.", "कोई दूसरा शब्द खोजें या All चुनें।")
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { exam ->
                            val isSelected = exam.id == pendingExam.id
                            GdCard(
                                selected = isSelected,
                                onClick = { pendingExamId = exam.id },
                                radius = GdRadius.md,
                                contentPadding = GdSpacing.md
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    GdIconBadge(
                                        icon = Icons.Rounded.School,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.width(GdSpacing.md))
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = exam.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (exam.id == "ALL") language.tr("All Topics", "सभी विषय") else "${exam.group.label} · ${exam.mathNums.size}M + ${exam.reasoningNums.size}R",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        color = EmeraldSuccess.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(GdRadius.sm)
                                    ) {
                                        Text(
                                            text = exam.coverage,
                                            color = EmeraldSuccess,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = GdSpacing.sm, vertical = GdSpacing.xs)
                                        )
                                    }
                                    if (isSelected) {
                                        Spacer(Modifier.width(GdSpacing.sm))
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary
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
