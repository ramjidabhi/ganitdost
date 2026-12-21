package com.ganitdost.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ganitdost.app.data.prefs.AppLanguage
import com.ganitdost.app.ui.components.GdCard
import com.ganitdost.app.ui.components.GdRadius
import com.ganitdost.app.ui.components.GdResponsiveContainer
import com.ganitdost.app.ui.components.GdSpacing
import com.ganitdost.app.ui.components.GdTopBar
import com.ganitdost.app.ui.i18n.tr
import com.ganitdost.app.ui.theme.EmeraldSuccess
import com.ganitdost.app.ui.theme.NavyPrimary
import com.ganitdost.app.ui.theme.RoyalBlue
import com.ganitdost.app.ui.theme.SaffronOrange
import kotlinx.coroutines.launch

data class FormulaCard(
    val id: Int,
    val category: String, // "MATH" or "REASONING"
    val topic: String,
    val title: String,
    val formula: String,
    val shortcut: String,
    val example: String
)

object FormulaRepository {
    val cards: List<FormulaCard> = listOf(
        FormulaCard(1, "MATH", "Percentage", "Successive % Change", "Net % = a + b + (ab / 100)", "Use negative sign for decrease.", "+20% then −10% = 20 − 10 − 2 = +8%"),
        FormulaCard(2, "MATH", "Percentage", "Fraction ↔ % Table", "1/8 = 12.5%, 1/6 = 16.67%, 3/8 = 37.5%", "Convert % to fraction for 2-second multiplication.", "37.5% of 640 = (3/8) × 640 = 240"),
        FormulaCard(3, "MATH", "Profit & Loss", "Profit / Loss %", "Profit % = (Profit / CP) × 100", "Always calculate on Cost Price (CP) unless stated.", "CP=200, SP=250 → (50/200)×100 = 25%"),
        FormulaCard(4, "MATH", "Profit & Loss", "Same SP, Same % Gain & Loss", "Always Loss % = (x² / 100)%", "Selling two items at same SP with +x% & −x% always loses.", "+20% & −20% → Loss = 400/100 = 4%"),
        FormulaCard(5, "MATH", "Discount", "Marked Price & CP Relation", "CP / MP = (100 − D%) / (100 + P%)", "Direct 1-step ratio between Cost Price & Marked Price.", "D=10%, P=20% → CP:MP = 90:120 = 3:4"),
        FormulaCard(6, "MATH", "Simple Interest", "SI & Doubling Rule", "SI = (P × R × T) / 100", "Money doubles in T years → R = 100 / T.", "Doubles in 8 yrs → R = 100/8 = 12.5%"),
        FormulaCard(7, "MATH", "Compound Interest", "2-Year CI − SI Difference", "Diff = P × (R / 100)²", "Instant formula for 2 years CI vs SI gap.", "P=10,000, R=10% → Diff = 10000×(0.1)² = 100"),
        FormulaCard(8, "MATH", "Time & Work", "Combined Work Shortcut", "Time = (A × B) / (A + B)", "Use LCM method for 3+ workers.", "A=12d, B=15d → (12×15)/27 = 6.67 days"),
        FormulaCard(9, "MATH", "Time & Distance", "Average Speed (Equal Dist)", "Avg Speed = 2xy / (x + y)", "Valid when onward & return distances are equal.", "40 km/h & 60 km/h → (2×40×60)/100 = 48 km/h"),
        FormulaCard(10, "MATH", "Trains", "km/h ↔ m/s Conversion", "km/h × (5/18) = m/s", "Multiply m/s by 18/5 to get km/h.", "72 km/h = 72 × (5/18) = 20 m/s"),
        FormulaCard(11, "MATH", "Boats & Streams", "Speed in Still Water", "Boat = (D + U) / 2, Stream = (D − U) / 2", "D = Downstream, U = Upstream.", "D=18, U=12 → Boat=15, Stream=3"),
        FormulaCard(12, "MATH", "Averages", "Consecutive Numbers Avg", "Avg = (First + Last) / 2", "Also equals the exact middle term!", "Avg of 11, 13, 15, 17, 19 = (11+19)/2 = 15"),
        FormulaCard(13, "MATH", "Algebra", "Square Identities", "(a + b)² − (a − b)² = 4ab", "(a + b)² + (a − b)² = 2(a² + b²)", "If x + 1/x = k, then x² + 1/x² = k² − 2"),
        FormulaCard(14, "MATH", "Mensuration 2D", "Circle & Equilateral Triangle", "Circle Area = πr², Tri Area = (√3/4)a²", "Remember 7, 44, 154 for r=7 (C=44, A=154).", "r=14 (2×7) → A = 154 × 2² = 616"),
        FormulaCard(15, "MATH", "Mensuration 3D", "Cylinder, Cone & Sphere", "Cone Vol = (1/3)πr²h, Sphere = (4/3)πr³", "Cone volume is always 1/3rd of same-base Cylinder.", "Cylinder=90 cm³ → Cone = 30 cm³"),
        FormulaCard(16, "MATH", "Trigonometry", "Max/Min of a·sin²θ + b·cos²θ", "Max = max(a, b), Min = min(a, b)", "For a·sinθ + b·cosθ → Max = √(a² + b²).", "Max(22sin²θ + 8cos²θ) = 22"),
        FormulaCard(17, "REASONING", "Clock", "Angle Between Hands", "Angle = |30H − 5.5M|", "If > 180°, subtract from 360° for smaller angle.", "At 4:20 → |120 − 110| = 10°"),
        FormulaCard(18, "REASONING", "Calendar", "Odd Days Rule", "100 yrs = 5, 200 = 3, 300 = 1, 400 = 0", "Ordinary year = 1 odd day, Leap year = 2 odd days.", "30 days = 30 mod 7 = 2 odd days"),
        FormulaCard(19, "REASONING", "Number Series", "Difference Ladder", "Check 1st diff → 2nd diff → ×n ± k", "Look for n² ± n or n³ ± n when growth is fast.", "2, 6, 12, 20, 30 → n(n+1) → next 42"),
        FormulaCard(20, "REASONING", "Coding-Decoding", "EJOTY & Opposite Letters", "E=5, J=10, O=15, T=20, Y=25", "Opposite letter sum is always 27 (A↔Z: 1+26=27).", "M(13) opposite = 27−13 = 14 (N)"),
        FormulaCard(21, "REASONING", "Order & Ranking", "Total Persons in Row", "Total = Left + Right − 1", "Subtract 1 so the same person isn't counted twice.", "12th from left, 18th from right → 12+18−1 = 29"),
        FormulaCard(22, "REASONING", "Dice & Cubes", "1-Common Face Rule", "Rotate clockwise from common face", "Opposite faces never appear adjacent to each other.", "Common 3: (3→2→5) & (3→4→1) ⇒ 2↔4, 5↔1"),
        FormulaCard(23, "REASONING", "Mirror & Water", "Mirror & Water Clock Time", "Mirror = 11:60 − Time | Water = 18:30 − Time", "If minutes > 30 in Water image, subtract from 17:90.", "Mirror of 04:20 = 11:60 − 04:20 = 07:40"),
        FormulaCard(24, "REASONING", "Counting Figures", "Triangles in Divided Square", "Total = 2 × (number of small parts)", "For n parts in a triangle from apex: n(n+1)/2.", "Square with 2 diagonals (4 parts) → 4×2 = 8")
    )
}

@Composable
fun FormulaDeckScreen(
    language: AppLanguage = AppLanguage.ENGLISH,
    onBack: () -> Unit
) {
    var categoryFilter by rememberSaveable { mutableStateOf("ALL") }
    val filteredCards = remember(categoryFilter) {
        if (categoryFilter == "ALL") FormulaRepository.cards
        else FormulaRepository.cards.filter { it.category == categoryFilter }
    }
    val pagerState = rememberPagerState(pageCount = { filteredCards.size })
    val scope = rememberCoroutineScope()
    var showExample by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(categoryFilter) {
        pagerState.scrollToPage(0)
    }

    Scaffold(
        topBar = {
            GdTopBar(
                title = language.tr("Formula & Tricks", "फ़ॉर्मूला और ट्रिक्स"),
                subtitle = language.tr("${filteredCards.size} Exam-Day Flashcards", "${filteredCards.size} परीक्षा फ्लैशकार्ड"),
                onBack = onBack
            )
        }
    ) { innerPadding ->
        GdResponsiveContainer(
            modifier = Modifier
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .padding(GdSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(GdSpacing.md)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(GdSpacing.sm)
                    ) {
                        listOf(
                            "ALL" to language.tr("All (${FormulaRepository.cards.size})", "सभी (${FormulaRepository.cards.size})"),
                            "MATH" to language.tr("Math", "गणित"),
                            "REASONING" to language.tr("Reasoning", "रीजनिंग")
                        ).forEach { (key, label) ->
                            FilterChip(
                                selected = categoryFilter == key,
                                onClick = { categoryFilter = key },
                                label = { Text(label) }
                            )
                        }
                    }
                    TextButton(onClick = { showExample = !showExample }) {
                        Text(
                            text = if (showExample) language.tr("Hide Ex", "उदाहरण छिपाएं") else language.tr("Example", "उदाहरण"),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 4.dp),
                    pageSpacing = GdSpacing.md
                ) { page ->
                    val card = filteredCards[page]
                    val accent = if (card.category == "MATH") RoyalBlue else EmeraldSuccess
                    GdCard(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        radius = GdRadius.xl,
                        contentPadding = GdSpacing.xl
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                color = accent.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = card.topic,
                                    color = accent,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = "${page + 1} / ${filteredCards.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Text(
                            text = card.title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = NavyPrimary,
                            shape = RoundedCornerShape(GdRadius.md)
                        ) {
                            Text(
                                text = card.formula,
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(GdSpacing.lg)
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(GdSpacing.sm)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = SaffronOrange, modifier = Modifier.size(18.dp))
                            Text(
                                text = card.shortcut,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                        }

                        AnimatedVisibility(visible = showExample) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = EmeraldSuccess.copy(alpha = 0.10f),
                                shape = RoundedCornerShape(GdRadius.md)
                            ) {
                                Row(
                                    modifier = Modifier.padding(GdSpacing.md),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(GdSpacing.sm)
                                ) {
                                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = EmeraldSuccess, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = card.example,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(GdSpacing.md)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (pagerState.currentPage > 0) {
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                            }
                        },
                        enabled = pagerState.currentPage > 0,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(GdRadius.md)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(language.tr("Prev", "पिछला"))
                    }
                    Button(
                        onClick = {
                            if (pagerState.currentPage < filteredCards.lastIndex) {
                                scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                            }
                        },
                        enabled = pagerState.currentPage < filteredCards.lastIndex,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(GdRadius.md),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NavyPrimary,
                            contentColor = Color.White,
                            disabledContainerColor = NavyPrimary.copy(alpha = 0.45f),
                            disabledContentColor = Color.White.copy(alpha = 0.7f)
                        )
                    ) {
                        Text(language.tr("Next", "अगला"))
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
