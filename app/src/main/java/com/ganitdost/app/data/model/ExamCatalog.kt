package com.ganitdost.app.data.model

import com.ganitdost.app.data.local.SubcategoryEntity

enum class ExamGroup(val label: String) {
    ALL("All"),
    RAILWAY("Railway"),
    SSC("SSC & Police"),
    GUJARAT("Gujarat State"),
    BANKING("Banking & Insurance"),
    ENTRANCE("UPSC / GATE / MBA"),
    DEFENCE("Defence")
}

data class ExamProfile(
    val id: String,
    val name: String,
    val group: ExamGroup,
    val coverage: String,
    val mathNums: Set<Int>,
    val reasoningNums: Set<Int>,
    val includeGujaratiCsv: Boolean = false,
    val pattern: String = "",
    val syllabusNote: String = "",
    val defaultNegativeMarking: Double = 0.0
) {
    fun matchesSubcategory(sub: SubcategoryEntity): Boolean {
        if (id == "ALL") return true
        val sid = sub.id
        if (sid.startsWith("csv_")) return includeGujaratiCsv
        if (sid.startsWith("math_")) {
            val num = sid.removePrefix("math_").take(2).toIntOrNull() ?: return false
            return num in mathNums
        }
        if (sid.startsWith("reasoning_")) {
            val num = sid.removePrefix("reasoning_").take(2).toIntOrNull() ?: return false
            return num in reasoningNums
        }
        return false
    }
}

object ExamCatalog {
    private fun range(vararg items: Any): Set<Int> = buildSet {
        for (item in items) {
            when (item) {
                is Int -> add(item)
                is IntRange -> addAll(item)
            }
        }
    }
    private fun nums(vararg values: Int): Set<Int> = values.toSet()

    val ALL_EXAMS_PROFILE = ExamProfile(
        id = "ALL",
        name = "All Exams (Complete Bank)",
        group = ExamGroup.ALL,
        coverage = "100% Bank",
        mathNums = (1..39).toSet(),
        reasoningNums = (1..30).toSet(),
        includeGujaratiCsv = false,
        pattern = "All 39 Math + 30 Reasoning topics (English & Hindi)"
    )

    val exams: List<ExamProfile> = listOf(
        ALL_EXAMS_PROFILE,
        // 1. Railway
        ExamProfile(
            id = "rrb_group_d",
            name = "RRB Group D",
            group = ExamGroup.RAILWAY,
            coverage = "2026 Verified",
            mathNums = range(1..23, 25..29, 34..38),
            reasoningNums = range(1..10, 12..14, 16..18, 20..21, 24..30),
            pattern = "Maths 25Q · Reasoning 30Q · 100Q / 90m / −1/3",
            defaultNegativeMarking = 0.33
        ),
        ExamProfile(
            id = "rrb_ntpc",
            name = "RRB NTPC",
            group = ExamGroup.RAILWAY,
            coverage = "2026 Verified",
            mathNums = range(1..14, 17, 19, 21..23, 25..29, 34..38),
            reasoningNums = range(1..16, 18, 20..23),
            pattern = "CBT1: 30M+30R · CBT2: 35M+35R · 90m / −1/3",
            defaultNegativeMarking = 0.33
        ),
        ExamProfile(
            id = "rrb_alp",
            name = "RRB ALP",
            group = ExamGroup.RAILWAY,
            coverage = "2026 Verified",
            mathNums = range(1..14, 17..23, 25..29, 34),
            reasoningNums = range(1..10, 12..14, 16..18, 20..23, 29),
            pattern = "CBT1: 75Q/60m · CBT2A: 100Q/90m · −1/3",
            defaultNegativeMarking = 0.33
        ),
        ExamProfile(
            id = "rrb_tech_gr3",
            name = "RRB Technician Grade III",
            group = ExamGroup.RAILWAY,
            coverage = "2026 Verified",
            mathNums = range(1..14, 17..23, 25..29, 34),
            reasoningNums = range(1..10, 12..14, 16..18, 29),
            pattern = "Maths 25Q · Reasoning 25Q · 100Q / 90m / −1/3",
            defaultNegativeMarking = 0.33
        ),
        ExamProfile(
            id = "rrb_tech_gr1",
            name = "RRB Technician Grade I Signal",
            group = ExamGroup.RAILWAY,
            coverage = "2026 Verified",
            mathNums = nums(1, 2, 4, 6, 25, 27, 28, 29, 30, 31, 33, 34),
            reasoningNums = range(1..10, 12..14, 16..18, 29),
            pattern = "Maths 20Q · Reasoning 15Q · 100Q / 90m / −1/3",
            defaultNegativeMarking = 0.33
        ),
        ExamProfile(
            id = "rrb_je",
            name = "RRB JE",
            group = ExamGroup.RAILWAY,
            coverage = "2026 Verified",
            mathNums = range(1..14, 17..23, 25..29, 34),
            reasoningNums = range(1..10, 12..14, 16..18, 29),
            pattern = "CBT1: Maths 30Q + Reasoning 25Q · 90m / −1/3",
            defaultNegativeMarking = 0.33
        ),
        // 2. SSC & Police
        ExamProfile(
            id = "ssc_gd",
            name = "SSC GD Constable",
            group = ExamGroup.SSC,
            coverage = "2026 Verified",
            mathNums = range(1..4, 6, 9..14, 16..17, 19, 21..23, 26..27),
            reasoningNums = range(1..7, 10, 13, 15, 18, 24..29),
            pattern = "Maths 20Q (40m) · Reasoning 20Q (40m) · 60m / −0.25",
            defaultNegativeMarking = 0.25
        ),
        ExamProfile(
            id = "ssc_mts",
            name = "SSC MTS",
            group = ExamGroup.SSC,
            coverage = "2026 Verified",
            mathNums = range(1..4, 6..7, 9..14, 17, 19, 21, 26, 28, 35..38),
            reasoningNums = range(1..10, 13, 15..18, 24..29),
            pattern = "Session I: Maths 20Q + Reasoning 20Q · 45m / No neg.",
            defaultNegativeMarking = 0.0
        ),
        ExamProfile(
            id = "ssc_cgl",
            name = "SSC CGL",
            group = ExamGroup.SSC,
            coverage = "2026 Verified",
            mathNums = range(1..23, 25..29, 33..38),
            reasoningNums = range(1..10, 13, 15..18, 24..30),
            pattern = "Tier1: 25M+25R (−0.5) · Tier2: 30M+30R (−1)",
            defaultNegativeMarking = 0.5
        ),
        ExamProfile(
            id = "ssc_chsl",
            name = "SSC CHSL",
            group = ExamGroup.SSC,
            coverage = "2026 Verified",
            mathNums = range(1..23, 25..29, 33..38),
            reasoningNums = range(1..10, 13, 15..18, 20..21, 24..30),
            pattern = "Tier1: 25M+25R (−0.5) · Tier2: 30M+30R (−1)",
            defaultNegativeMarking = 0.5
        ),
        ExamProfile(
            id = "ssc_cpo",
            name = "SSC CPO",
            group = ExamGroup.SSC,
            coverage = "2026 Verified",
            mathNums = range(1..23, 25..29, 34..38),
            reasoningNums = range(1..10, 13, 15..18, 24..30),
            pattern = "Paper1: 25M+25R (−0.25) · Paper2: 20M+20R (−0.5)",
            defaultNegativeMarking = 0.25
        ),
        ExamProfile(
            id = "ssc_sel",
            name = "SSC Selection Post",
            group = ExamGroup.SSC,
            coverage = "2026 Verified",
            mathNums = range(1..23, 25..29, 34..38),
            reasoningNums = range(1..10, 13, 15..18, 24..29),
            pattern = "Maths 25Q (50m) · Reasoning 25Q (50m) · 60m / −0.5",
            defaultNegativeMarking = 0.5
        ),
        ExamProfile(
            id = "delhi_police",
            name = "Delhi Police Constable",
            group = ExamGroup.SSC,
            coverage = "2026 Verified",
            mathNums = range(1..4, 6..14, 17, 19, 21, 26..29),
            reasoningNums = range(1..8, 15..16, 24..29),
            pattern = "Numerical 15Q · Reasoning 25Q · 100Q / 90m / −0.25",
            defaultNegativeMarking = 0.25
        ),
        ExamProfile(
            id = "up_police",
            name = "UP Police Constable",
            group = ExamGroup.SSC,
            coverage = "2026 Verified",
            mathNums = range(1..4, 6, 9..17, 19, 21, 26..27, 35..38),
            reasoningNums = range(1..10, 13..18, 24..29),
            pattern = "Numerical + Mental Ability + IQ/Reasoning · 150Q / 120m",
            defaultNegativeMarking = 0.5
        ),
        ExamProfile(
            id = "upsssc_pet",
            name = "UPSSSC PET",
            group = ExamGroup.SSC,
            coverage = "2026 Verified",
            mathNums = nums(1, 2, 7, 8, 9, 17, 25, 35, 36, 37, 38),
            reasoningNums = nums(1, 2, 3, 5, 6, 8, 9, 11, 13, 14, 17),
            pattern = "Arith 5Q + Logic 5Q + Graphs/Tables 20Q · −0.25",
            defaultNegativeMarking = 0.25
        ),
        // 3. Gujarat State
        ExamProfile(
            id = "guj_police",
            name = "Gujarat Police Constable",
            group = ExamGroup.GUJARAT,
            coverage = "2026 Verified",
            mathNums = range(1..23, 25..29, 32..33, 35..38),
            reasoningNums = range(1..10, 12..13, 17, 20..21, 24, 28..29),
            includeGujaratiCsv = false,
            pattern = "Part A: 30 Reasoning & DI + 30 Quant · 200Q / 3h / −0.25",
            defaultNegativeMarking = 0.25
        ),
        ExamProfile(
            id = "guj_psi",
            name = "Gujarat Police PSI",
            group = ExamGroup.GUJARAT,
            coverage = "2026 Verified",
            mathNums = range(1..23, 25..29, 32..33, 35..38),
            reasoningNums = range(1..10, 12..14, 17, 20..29),
            includeGujaratiCsv = false,
            pattern = "Paper 1 Part A: 50 Reasoning & DI + 50 Quant · −0.25",
            defaultNegativeMarking = 0.25
        ),
        ExamProfile(
            id = "gsssb_cce",
            name = "GSSSB CCE",
            group = ExamGroup.GUJARAT,
            coverage = "2026 Verified",
            mathNums = range(1..4, 7..15, 19, 21..22, 25..30, 33..34),
            reasoningNums = range(1..10, 12..13, 15..18, 29),
            includeGujaratiCsv = false,
            pattern = "Prelims: 60 Reasoning + 30 Quant · 150Q / 120m / −0.25",
            defaultNegativeMarking = 0.25
        ),
        ExamProfile(
            id = "gpsc",
            name = "GPSC Class 1–2",
            group = ExamGroup.GUJARAT,
            coverage = "2026 Verified",
            mathNums = range(1..4, 7..14, 17, 19, 21, 25..28, 33..38),
            reasoningNums = nums(1, 3, 6, 10, 12, 13, 14, 17, 29),
            includeGujaratiCsv = false,
            pattern = "GS Prelims (200Q / 3h) · Mental Ability, Numeracy & DI",
            defaultNegativeMarking = 0.25
        ),
        ExamProfile(
            id = "gpsc_dyso",
            name = "GPSC DySO",
            group = ExamGroup.GUJARAT,
            coverage = "2026 Verified",
            mathNums = range(1..4, 7..14, 17, 19, 21, 25..28, 33..38),
            reasoningNums = nums(1, 3, 6, 10, 12, 13, 14, 17, 29),
            includeGujaratiCsv = false,
            pattern = "GS Prelims (200Q / 2h) · Mental Ability & Numeracy",
            defaultNegativeMarking = 0.25
        ),
        // 4. Banking & Insurance
        ExamProfile(
            id = "sbi_clerk",
            name = "SBI Clerk",
            group = ExamGroup.BANKING,
            coverage = "2026 Verified",
            mathNums = range(1..2, 6, 9..23, 25..27, 32..33, 35..38),
            reasoningNums = range(1..14, 20..23),
            pattern = "Prelims: 35M+35R · Mains: 50M+50R · −0.25",
            defaultNegativeMarking = 0.25
        ),
        ExamProfile(
            id = "sbi_po",
            name = "SBI PO",
            group = ExamGroup.BANKING,
            coverage = "2026 Verified",
            mathNums = range(1..2, 6, 8..23, 25..27, 32..33, 35..39),
            reasoningNums = range(1..14, 19..23),
            pattern = "Prelims: 30M+30R · Mains: 30 DA&I + 40 R&Comp · −0.25",
            defaultNegativeMarking = 0.25
        ),
        ExamProfile(
            id = "ibps_clerk",
            name = "IBPS Clerk",
            group = ExamGroup.BANKING,
            coverage = "2026 Verified",
            mathNums = range(1..2, 6, 9..14, 17, 19, 21..23, 25..27, 33, 35..39),
            reasoningNums = range(1..12, 19..23),
            pattern = "Prelims: 35M+35R · Mains: 40 Quant + 40 R&Comp · −0.25",
            defaultNegativeMarking = 0.25
        ),
        ExamProfile(
            id = "ibps_po",
            name = "IBPS PO",
            group = ExamGroup.BANKING,
            coverage = "2026 Verified",
            mathNums = range(1..2, 6, 8..23, 25, 27, 32..33, 35..39),
            reasoningNums = range(1..15, 19..23),
            pattern = "Prelims: 35M+35R · Mains: 40 DA&I + 40R · −0.25",
            defaultNegativeMarking = 0.25
        ),
        ExamProfile(
            id = "ibps_rrb",
            name = "IBPS RRB Clerk & PO",
            group = ExamGroup.BANKING,
            coverage = "2026 Verified",
            mathNums = range(1..3, 6, 9..23, 25..27, 32..33, 35..39),
            reasoningNums = range(1..15, 19..23),
            pattern = "Prelims: 40R+40M (45m) · Mains: 40R+40M · −0.25",
            defaultNegativeMarking = 0.25
        ),
        ExamProfile(
            id = "rbi_asst",
            name = "RBI Assistant",
            group = ExamGroup.BANKING,
            coverage = "2026 Verified",
            mathNums = range(1..3, 6, 9..23, 25..27, 35..39),
            reasoningNums = range(1..14, 19..23),
            pattern = "Prelims: 35M+35R · Mains: 40M+40R · −0.25",
            defaultNegativeMarking = 0.25
        ),
        ExamProfile(
            id = "rbi_grade_b",
            name = "RBI Grade B",
            group = ExamGroup.BANKING,
            coverage = "2026 Verified",
            mathNums = range(1..3, 6, 9..23, 25..27, 32..33, 35..39),
            reasoningNums = range(1..14, 19..23),
            pattern = "Phase 1: 30 Quant + 60 Reasoning · 200Q / 120m / −0.25",
            defaultNegativeMarking = 0.25
        ),
        ExamProfile(
            id = "lic_aao",
            name = "LIC AAO",
            group = ExamGroup.BANKING,
            coverage = "2026 Verified",
            mathNums = range(1..3, 6, 8..23, 25..28, 32..33, 35..39),
            reasoningNums = range(1..14, 19..23),
            pattern = "Prelims: 35R+35Q · Mains: 30R + 30 DA&I · No neg.",
            defaultNegativeMarking = 0.0
        ),
        ExamProfile(
            id = "lic_ado",
            name = "LIC ADO",
            group = ExamGroup.BANKING,
            coverage = "2026 Verified",
            mathNums = range(1..3, 6, 9..23, 25..27, 35..39),
            reasoningNums = range(1..14, 19..23),
            pattern = "Prelims: 35R+35Num · Mains: 50 R & Num",
            defaultNegativeMarking = 0.0
        ),
        // 5. UPSC / GATE / MBA / Entrance
        ExamProfile(
            id = "cuet_ug",
            name = "CUET UG",
            group = ExamGroup.ENTRANCE,
            coverage = "2026 Verified",
            mathNums = range(1..4, 9..14, 17, 19, 21, 25..28, 34..38),
            reasoningNums = range(1..7, 12..13, 20..23),
            pattern = "Code 501: 50Q / 60m / +5, −1",
            defaultNegativeMarking = 0.25
        ),
        ExamProfile(
            id = "gate_ga",
            name = "GATE",
            group = ExamGroup.ENTRANCE,
            coverage = "2026 Verified",
            mathNums = nums(8, 9, 14, 26, 27, 28, 32, 33, 34, 35, 36, 37, 38),
            reasoningNums = nums(1, 4, 13, 24, 25, 27, 29),
            pattern = "10Q / 15 marks (Verbal + Quant + Analytical + Spatial)",
            defaultNegativeMarking = 0.33
        ),
        ExamProfile(
            id = "upsc_csat",
            name = "UPSC CSAT",
            group = ExamGroup.ENTRANCE,
            coverage = "2026 Verified",
            mathNums = range(1..4, 7, 9..14, 16..17, 19..23, 26..28, 32..38),
            reasoningNums = range(1..9, 12..14, 16, 20..21, 28),
            pattern = "80Q / 200m / 2h / −1/3 (33% qualifying)",
            defaultNegativeMarking = 0.33
        ),
        ExamProfile(
            id = "ugc_net",
            name = "UGC NET",
            group = ExamGroup.ENTRANCE,
            coverage = "2026 Verified",
            mathNums = nums(2, 9, 10, 11, 12, 13, 14, 17, 21, 35, 36, 37, 38),
            reasoningNums = nums(1, 2, 3, 4, 9, 10, 13),
            pattern = "Units V, VI & VII: 15Q / 30m out of 50Q",
            defaultNegativeMarking = 0.0
        ),
        ExamProfile(
            id = "cat",
            name = "CAT",
            group = ExamGroup.ENTRANCE,
            coverage = "2026 Verified",
            mathNums = range(1..29, 31..39),
            reasoningNums = range(1..3, 6..13, 17, 20..23),
            pattern = "QA 22Q (40m) + DILR 22Q (40m) · +3, −1 (TITA no neg.)",
            defaultNegativeMarking = 0.33
        ),
        ExamProfile(
            id = "cmat",
            name = "CMAT",
            group = ExamGroup.ENTRANCE,
            coverage = "2026 Verified",
            mathNums = range(1..23, 25..39),
            reasoningNums = range(1..14, 16, 18, 20..23, 29),
            pattern = "Separate Quant & DI + Logical Reasoning sections",
            defaultNegativeMarking = 0.33
        ),
        ExamProfile(
            id = "clat",
            name = "CLAT",
            group = ExamGroup.ENTRANCE,
            coverage = "2026 Verified",
            mathNums = nums(9, 14, 17, 25, 26, 27, 34, 35, 36, 37, 38),
            reasoningNums = nums(4, 13, 14),
            pattern = "Passage-based Quant + Logical Reasoning · −0.25",
            defaultNegativeMarking = 0.25
        ),
        // 6. Defence
        ExamProfile(
            id = "afcat",
            name = "AFCAT",
            group = ExamGroup.DEFENCE,
            coverage = "2026 Verified",
            mathNums = range(1..3, 6..14, 16..17, 19, 21..23, 25..26, 28..29, 33..34),
            reasoningNums = range(1..10, 12..13, 16, 24..27, 29),
            pattern = "~25 Numerical + ~25 Reasoning & Military Apt · +3, −1",
            defaultNegativeMarking = 0.33
        ),
        ExamProfile(
            id = "cds",
            name = "CDS",
            group = ExamGroup.DEFENCE,
            coverage = "2026 Verified",
            mathNums = range(1..4, 6..14, 16, 19, 21, 25..29, 31, 34..38),
            reasoningNums = emptySet(),
            pattern = "Elementary Maths 100Q / 2h / −1/3 (No written Reasoning)",
            defaultNegativeMarking = 0.33
        ),
        ExamProfile(
            id = "agniveer",
            name = "Agniveer",
            group = ExamGroup.DEFENCE,
            coverage = "2026 Verified",
            mathNums = range(1..3, 7..17, 19..23, 25..29, 34),
            reasoningNums = range(1..5, 8, 13, 15, 18, 29),
            pattern = "Army GD: 15M+5R (+2/−0.5) · Vayu Y: 30Q RAGA",
            defaultNegativeMarking = 0.25
        ),
        ExamProfile(
            id = "nda",
            name = "NDA & NA",
            group = ExamGroup.DEFENCE,
            coverage = "2026 Verified",
            mathNums = nums(1, 4, 6, 8, 25, 28, 29, 30, 31, 32, 33, 34),
            reasoningNums = emptySet(),
            pattern = "Paper I Higher Maths 120Q / 300m / 2.5h / −1/3 (No Reasoning)",
            defaultNegativeMarking = 0.33
        )
    )

    private val legacyAliases = mapOf(
        "rrb_tech" to "rrb_tech_gr3",
        "cat_cmat" to "cat",
        "afcat_cds" to "afcat"
    )

    fun findById(id: String?): ExamProfile {
        val resolvedId = legacyAliases[id] ?: id
        return exams.firstOrNull { it.id == resolvedId } ?: ALL_EXAMS_PROFILE
    }
}
