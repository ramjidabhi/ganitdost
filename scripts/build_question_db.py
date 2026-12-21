#!/usr/bin/env python3
"""Verifies, deduplicates, and builds the Room-compatible SQLite database for GanitDost."""

import csv
import glob
import json
import os
import re
import sqlite3

ROOT_DIR = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
MATHS_DIR = os.path.join(ROOT_DIR, "maths")
OUT_DB = os.path.join(ROOT_DIR, "app", "src", "main", "assets", "databases", "ganitdost.db")

SHORT_NAMES = {
    # Math JSONs
    "01_bodmas_and_simplification": "BODMAS",
    "02_fractions_and_decimals": "Fractions",
    "03_hcf_and_lcm": "HCF & LCM",
    "04_divisibility_and_remainders": "Divisibility",
    "05_unit_digit_and_indices": "Unit Digit",
    "06_number_properties_and_series": "Number Series",
    "07_squares_cubes_and_roots": "Squares & Roots",
    "08_surds_indices_and_logarithms": "Surds & Logs",
    "09_percentage": "Percentage",
    "10_profit_and_loss": "Profit & Loss",
    "11_discount": "Discount",
    "12_simple_interest": "Simple Interest",
    "13_compound_interest": "Compound Interest",
    "14_ratio_and_proportion": "Ratio",
    "15_partnership": "Partnership",
    "16_mixture_and_alligation": "Mixture",
    "17_averages": "Averages",
    "18_problems_on_ages": "Ages",
    "19_time_and_work": "Time & Work",
    "20_pipes_and_cisterns": "Pipes & Cisterns",
    "21_time_speed_and_distance": "Time & Distance",
    "22_problems_on_trains": "Trains",
    "23_boats_and_streams": "Boats & Streams",
    "24_races_and_circular_tracks": "Races",
    "25_algebra_and_quadratics": "Algebra",
    "26_mensuration_2d_area_perimeter": "Mensuration 2D",
    "27_mensuration_3d_surface_volume": "Mensuration 3D",
    "28_geometry": "Geometry",
    "29_trigonometry_heights_distances": "Trigonometry",
    "30_coordinate_geometry": "Coordinate Geo",
    "31_set_theory": "Set Theory",
    "32_permutations_and_combinations": "Permutations",
    "33_probability": "Probability",
    "34_statistics": "Statistics",
    "35_di_tabular_data": "DI Tables",
    "36_di_bar_graphs": "DI Bar Graphs",
    "37_di_line_graphs": "DI Line Graphs",
    "38_di_pie_charts": "DI Pie Charts",
    "39_di_caselets_and_mixed": "DI Caselets",
    # Reasoning JSONs
    "01_number_series": "Number Series",
    "02_alphabet_and_letter_series": "Letter Series",
    "03_coding_decoding": "Coding-Decoding",
    "04_analogy": "Analogy",
    "05_classification_odd_one_out": "Odd One Out",
    "06_blood_relations": "Blood Relations",
    "07_direction_and_distance": "Directions",
    "08_order_and_ranking": "Order & Ranking",
    "09_syllogisms": "Syllogisms",
    "10_logical_venn_diagrams": "Venn Diagrams",
    "11_inequalities": "Inequalities",
    "12_data_sufficiency": "Data Sufficiency",
    "13_statements_assumptions_conclusions": "Statements",
    "14_course_of_action_and_cause_effect": "Cause & Effect",
    "15_word_formation_and_dictionary": "Word Formation",
    "16_missing_number_matrix_grid": "Missing Number",
    "17_clock_and_calendar": "Clock & Calendar",
    "18_mathematical_operations": "Math Operations",
    "19_machine_input_output_and_assertion_reason": "Input-Output",
    "20_linear_seating_arrangement": "Linear Seating",
    "21_circular_seating_arrangement": "Circular Seating",
    "22_floor_and_box_puzzles": "Floor Puzzles",
    "23_scheduling_day_based_puzzles": "Day Puzzles",
    "24_mirror_and_water_images": "Mirror Images",
    "25_paper_folding_and_cutting": "Paper Folding",
    "26_embedded_figures": "Embedded Figures",
    "27_figure_completion": "Figure Completion",
    "28_dice_and_cubes": "Dice & Cubes",
    "29_non_verbal_series_analogy_classification": "Non-Verbal",
    "30_counting_of_figures": "Counting Figures",
    # Bilingual CSVs
    "01_reasoning_data_interpretation_1000": "DI & Reasoning (GUJ)",
    "02_quantitative_aptitude_1000": "Quant (GUJ)",
    "07_maths_700": "Maths (GUJ)",
    "08_reasoning_1000": "Reasoning (GUJ)",
}


def clean_str(val) -> str:
    if val is None:
        return ""
    return str(val).strip()


def norm_question(s: str) -> str:
    s = re.sub(r"^\[\d+\]\s*", "", s.strip())
    return re.sub(r"\s+", " ", s).lower()


def strip_question_id_prefix(s: str) -> str:
    # Remove internal CSV ID tags like "[9037] ..." at line start or right after "(".
    s = re.sub(r"^\[\d+\]\s*", "", s.strip())
    s = re.sub(r"(\n\()\s*\[\d+\]\s*", r"\1", s)
    return s


def format_subcategory_name(filename: str, first_topic: str) -> str:
    stem = os.path.splitext(os.path.basename(filename))[0]
    if stem in SHORT_NAMES:
        return SHORT_NAMES[stem]
    if first_topic and len(first_topic) <= 22:
        return first_topic
    stem = re.sub(r"^\d+_", "", stem)
    return stem.replace("_", " ").title()[:22].strip()


def parse_json_item(item: dict) -> tuple[str, dict[str, str], str] | None:
    q_text = clean_str(item.get("question"))
    if not q_text:
        return None

    opts_raw = item.get("options")
    if isinstance(opts_raw, list):
        if len(opts_raw) < 4:
            return None
        opts = {
            "A": clean_str(opts_raw[0]),
            "B": clean_str(opts_raw[1]),
            "C": clean_str(opts_raw[2]),
            "D": clean_str(opts_raw[3]),
        }
    elif isinstance(opts_raw, dict):
        opts = {
            "A": clean_str(opts_raw.get("A") or opts_raw.get("a")),
            "B": clean_str(opts_raw.get("B") or opts_raw.get("b")),
            "C": clean_str(opts_raw.get("C") or opts_raw.get("c")),
            "D": clean_str(opts_raw.get("D") or opts_raw.get("d")),
        }
    else:
        opts = {
            "A": clean_str(item.get("option_a")),
            "B": clean_str(item.get("option_b")),
            "C": clean_str(item.get("option_c")),
            "D": clean_str(item.get("option_d")),
        }

    if any(not opts[k] for k in ("A", "B", "C", "D")):
        return None
    if len({opts[k].lower() for k in ("A", "B", "C", "D")}) < 4:
        return None

    # Resolve correct option letter and verify against answer text if available
    letter = clean_str(item.get("correct_option") or item.get("answer_key") or "").upper()
    ans_field = clean_str(item.get("answer"))
    if not letter and ans_field.upper() in ("A", "B", "C", "D"):
        letter = ans_field.upper()

    ans_text = clean_str(
        item.get("correct_answer")
        or item.get("answer_text")
        or item.get("answer_value")
        or item.get("correct_value")
        or (ans_field if ans_field.upper() not in ("A", "B", "C", "D") else "")
    )

    if not letter and ans_text:
        matches = [k for k in ("A", "B", "C", "D") if opts[k] == ans_text]
        if len(matches) == 1:
            letter = matches[0]
        else:
            matches_ci = [k for k in ("A", "B", "C", "D") if opts[k].lower() == ans_text.lower()]
            if len(matches_ci) == 1:
                letter = matches_ci[0]

    if letter not in ("A", "B", "C", "D"):
        return None

    # Consistency check when both letter and answer text exist
    if ans_text and opts[letter] != ans_text and opts[letter].lower() != ans_text.lower():
        matches = [k for k in ("A", "B", "C", "D") if opts[k].lower() == ans_text.lower()]
        if len(matches) == 1:
            letter = matches[0]
        else:
            return None

    return q_text, opts, letter


def build_db():
    os.makedirs(os.path.dirname(OUT_DB), exist_ok=True)
    if os.path.exists(OUT_DB):
        os.remove(OUT_DB)

    conn = sqlite3.connect(OUT_DB)
    cur = conn.cursor()

    cur.executescript(
        """
        PRAGMA user_version = 2;

        CREATE TABLE IF NOT EXISTS `subcategories` (
            `id` TEXT NOT NULL,
            `category` TEXT NOT NULL,
            `name` TEXT NOT NULL,
            `questionCount` INTEGER NOT NULL,
            `sortOrder` INTEGER NOT NULL,
            PRIMARY KEY(`id`)
        );

        CREATE TABLE IF NOT EXISTS `questions` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `subcategoryId` TEXT NOT NULL,
            `category` TEXT NOT NULL,
            `topic` TEXT NOT NULL,
            `subPattern` TEXT NOT NULL,
            `question` TEXT NOT NULL,
            `optionA` TEXT NOT NULL,
            `optionB` TEXT NOT NULL,
            `optionC` TEXT NOT NULL,
            `optionD` TEXT NOT NULL,
            `correctOption` TEXT NOT NULL,
            `explanation` TEXT NOT NULL,
            `questionHi` TEXT NOT NULL DEFAULT '',
            `optionAHi` TEXT NOT NULL DEFAULT '',
            `optionBHi` TEXT NOT NULL DEFAULT '',
            `optionCHi` TEXT NOT NULL DEFAULT '',
            `optionDHi` TEXT NOT NULL DEFAULT '',
            `explanationHi` TEXT NOT NULL DEFAULT ''
        );

        CREATE INDEX IF NOT EXISTS `index_questions_subcategoryId` ON `questions` (`subcategoryId`);
        CREATE INDEX IF NOT EXISTS `index_questions_category` ON `questions` (`category`);

        CREATE TABLE IF NOT EXISTS `test_sessions` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `title` TEXT NOT NULL,
            `mode` TEXT NOT NULL,
            `categoryFilter` TEXT NOT NULL,
            `totalQuestions` INTEGER NOT NULL,
            `correctCount` INTEGER NOT NULL,
            `wrongCount` INTEGER NOT NULL,
            `skippedCount` INTEGER NOT NULL,
            `score` REAL NOT NULL,
            `accuracy` REAL NOT NULL,
            `durationSec` INTEGER NOT NULL,
            `createdAt` INTEGER NOT NULL,
            `synced` INTEGER NOT NULL
        );

        CREATE TABLE IF NOT EXISTS `attempts` (
            `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            `sessionId` INTEGER NOT NULL,
            `questionId` INTEGER NOT NULL,
            `selectedOption` TEXT NOT NULL,
            `isCorrect` INTEGER NOT NULL,
            `attemptedAt` INTEGER NOT NULL,
            `synced` INTEGER NOT NULL
        );

        CREATE INDEX IF NOT EXISTS `index_attempts_sessionId` ON `attempts` (`sessionId`);
        CREATE INDEX IF NOT EXISTS `index_attempts_questionId` ON `attempts` (`questionId`);

        CREATE TABLE IF NOT EXISTS `mistake_vault` (
            `questionId` INTEGER NOT NULL,
            `wrongCount` INTEGER NOT NULL,
            `lastWrongAt` INTEGER NOT NULL,
            `resolved` INTEGER NOT NULL,
            `note` TEXT NOT NULL,
            `synced` INTEGER NOT NULL,
            PRIMARY KEY(`questionId`)
        );

        CREATE TABLE IF NOT EXISTS `bookmarks` (
            `questionId` INTEGER NOT NULL,
            `note` TEXT NOT NULL,
            `createdAt` INTEGER NOT NULL,
            PRIMARY KEY(`questionId`)
        );
        """
    )

    seen_questions: set[str] = set()
    total_scanned = 0
    total_qs = 0
    total_subs = 0
    removed_invalid = 0
    removed_duplicates = 0

    def insert_batch(sub_id: str, category: str, sub_name: str, sort_order: int, rows: list[tuple]):
        nonlocal total_qs, total_subs
        if not rows:
            return
        cur.executemany(
            """
            INSERT INTO questions (
                subcategoryId, category, topic, subPattern, question,
                optionA, optionB, optionC, optionD, correctOption, explanation,
                questionHi, optionAHi, optionBHi, optionCHi, optionDHi, explanationHi
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """,
            rows,
        )
        cur.execute(
            """
            INSERT INTO subcategories (id, category, name, questionCount, sortOrder)
            VALUES (?, ?, ?, ?, ?)
            """,
            (sub_id, category, sub_name, len(rows), sort_order),
        )
        total_subs += 1
        total_qs += len(rows)

    # 1. JSON files in math/ and reasoning/
    for folder, category in [("math", "MATH"), ("reasoning", "REASONING")]:
        files = sorted(glob.glob(os.path.join(MATHS_DIR, folder, "*.json")))
        for idx, fp in enumerate(files, start=1):
            with open(fp, "r", encoding="utf-8") as f:
                items = json.load(f)
            if not items:
                continue

            stem = os.path.splitext(os.path.basename(fp))[0]
            sub_id = f"{folder}_{stem}"
            sub_name = format_subcategory_name(fp, clean_str(items[0].get("topic")))

            rows = []
            for item in items:
                total_scanned += 1
                parsed = parse_json_item(item)
                if parsed is None:
                    removed_invalid += 1
                    continue
                q_text, opts, letter = parsed
                nq = norm_question(q_text)
                if nq in seen_questions:
                    removed_duplicates += 1
                    continue
                seen_questions.add(nq)

                topic = clean_str(item.get("topic")) or sub_name
                sub_pattern = clean_str(item.get("sub_pattern"))
                explanation = clean_str(item.get("explanation"))
                q_hi = clean_str(item.get("question_hi"))
                oa_hi = clean_str(item.get("option_a_hi"))
                ob_hi = clean_str(item.get("option_b_hi"))
                oc_hi = clean_str(item.get("option_c_hi"))
                od_hi = clean_str(item.get("option_d_hi"))
                exp_hi = clean_str(item.get("explanation_hi"))
                rows.append((
                    sub_id, category, topic, sub_pattern, q_text,
                    opts["A"], opts["B"], opts["C"], opts["D"], letter, explanation,
                    q_hi, oa_hi, ob_hi, oc_hi, od_hi, exp_hi
                ))

            insert_batch(sub_id, category, sub_name, idx, rows)

    # 2. Math & Reasoning CSV files in maths/
    csv_specs = [
        ("02_quantitative_aptitude_1000.csv", "MATH", 40),
        ("07_maths_700.csv", "MATH", 41),
        ("01_reasoning_data_interpretation_1000.csv", "REASONING", 31),
        ("08_reasoning_1000.csv", "REASONING", 32),
    ]
    for filename, category, sort_order in csv_specs:
        fp = os.path.join(MATHS_DIR, filename)
        if not os.path.exists(fp):
            continue
        stem = os.path.splitext(filename)[0]
        sub_id = f"csv_{stem}"
        sub_name = format_subcategory_name(fp, "")
        rows = []
        with open(fp, "r", encoding="utf-8-sig") as f:
            for row in csv.DictReader(f):
                total_scanned += 1
                q_text = strip_question_id_prefix(clean_str(row.get("question")))
                opts = {k: clean_str(row.get(k)) for k in ("A", "B", "C", "D")}
                letter = clean_str(row.get("answer")).upper()
                if not q_text or any(not opts[k] for k in ("A", "B", "C", "D")) or letter not in ("A", "B", "C", "D"):
                    removed_invalid += 1
                    continue
                if len({opts[k].lower() for k in ("A", "B", "C", "D")}) < 4:
                    removed_invalid += 1
                    continue
                nq = norm_question(q_text)
                if nq in seen_questions:
                    removed_duplicates += 1
                    continue
                seen_questions.add(nq)
                topic = clean_str(row.get("topic")) or sub_name
                explanation = clean_str(row.get("explanation"))
                rows.append((
                    sub_id, category, topic, "", q_text,
                    opts["A"], opts["B"], opts["C"], opts["D"], letter, explanation,
                    "", "", "", "", "", ""
                ))
        insert_batch(sub_id, category, sub_name, sort_order, rows)

    conn.commit()
    conn.execute("VACUUM")
    conn.close()

    size_mb = os.path.getsize(OUT_DB) / (1024 * 1024)
    print(
        f"Scanned: {total_scanned} | Verified & Inserted: {total_qs} across {total_subs} subcategories "
        f"| Removed invalid/mismatched: {removed_invalid} | Removed duplicates: {removed_duplicates} "
        f"| DB size: {size_mb:.2f} MB"
    )


if __name__ == "__main__":
    build_db()
