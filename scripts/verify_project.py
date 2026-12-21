#!/usr/bin/env python3
"""Portable project QA & integrity verification script for GanitDost."""

import os
import re
import sqlite3
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
DB_PATH = os.path.join(ROOT, "app", "src", "main", "assets", "databases", "ganitdost.db")
MANIFEST_PATH = os.path.join(ROOT, "app", "src", "main", "AndroidManifest.xml")
STRINGS_PATH = os.path.join(ROOT, "app", "src", "main", "java", "com", "ganitdost", "app", "ui", "i18n", "AppStrings.kt")


def norm(s: str) -> str:
    return re.sub(r"\s+", " ", (s or "").strip().lower())


def check_database() -> list[str]:
    errors = []
    if not os.path.exists(DB_PATH):
        return [f"Missing database: {DB_PATH}"]
    conn = sqlite3.connect(DB_PATH)
    cur = conn.cursor()
    uv = cur.execute("PRAGMA user_version").fetchone()[0]
    subs = cur.execute("SELECT COUNT(*) FROM subcategories").fetchone()[0]
    rows = cur.execute(
        "SELECT id, subcategoryId, question, optionA, optionB, optionC, optionD, correctOption, explanation FROM questions"
    ).fetchall()
    if uv != 2:
        errors.append(f"Expected PRAGMA user_version=2, got {uv}")
    if subs < 73 or len(rows) < 34000:
        errors.append(f"Unexpected counts: subcategories={subs}, questions={len(rows)}")

    seen_q = set()
    dup_q = 0
    dup_opt = 0
    bad_row = 0
    prefixed = 0
    for qid, sub_id, q, oa, ob, oc, od, corr, exp in rows:
        if not all((x or "").strip() for x in (q, oa, ob, oc, od, exp)) or corr not in ("A", "B", "C", "D"):
            bad_row += 1
        if re.match(r"^\[\d+\]", (q or "").strip()):
            prefixed += 1
        qn = re.sub(r"[\s\.\?\:]+$", "", norm(q))
        if qn in seen_q:
            dup_q += 1
        seen_q.add(qn)
        if len({re.sub(r"[\s\.]+$", "", norm(x)) for x in (oa, ob, oc, od)}) < 4:
            dup_opt += 1

    if bad_row:
        errors.append(f"Invalid/blank question rows: {bad_row}")
    if dup_q:
        errors.append(f"Duplicate questions: {dup_q}")
    if dup_opt:
        errors.append(f"Questions with duplicate options: {dup_opt}")
    if prefixed:
        errors.append(f"Questions with raw [id] prefix: {prefixed}")

    sub_counts = dict(cur.execute("SELECT subcategoryId, COUNT(*) FROM questions GROUP BY subcategoryId").fetchall())
    for sid, qc in cur.execute("SELECT id, questionCount FROM subcategories").fetchall():
        if qc != sub_counts.get(sid, 0):
            errors.append(f"Subcategory count mismatch for {sid}: {qc} vs {sub_counts.get(sid, 0)}")
    conn.close()
    print(f"[DB] user_version={uv}, subcategories={subs}, questions={len(rows)}, bad={bad_row}, dup_q={dup_q}, dup_opt={dup_opt}")
    return errors


def check_manifest_and_assets() -> list[str]:
    errors = []
    with open(MANIFEST_PATH, "r", encoding="utf-8") as f:
        manifest = f.read()
    if 'usesCleartextTraffic="false"' not in manifest:
        errors.append("AndroidManifest.xml missing usesCleartextTraffic=\"false\"")
    required = [
        "app/src/main/res/drawable/ic_launcher_foreground.xml",
        "app/src/main/res/drawable/ic_ganitdost_symbol.xml",
        "app/src/main/res/drawable/ic_notification.xml",
        "app/src/main/res/drawable/splash_background.xml",
        "app/src/main/res/mipmap-xxxhdpi/ic_launcher.png",
    ]
    for rel in required:
        if not os.path.exists(os.path.join(ROOT, rel)):
            errors.append(f"Missing asset: {rel}")
    print("[Assets/Manifest] Verified HTTPS-only manifest & required brand drawables")
    return errors


def check_i18n_parity() -> list[str]:
    errors = []
    with open(STRINGS_PATH, "r", encoding="utf-8") as f:
        src = f.read()
    fields = re.findall(r"^\s*val\s+(\w+):\s*String", src, re.M)
    en_block = src.split("private val englishStrings = AppStrings(")[1].split("private val hindiStrings = AppStrings(")[0]
    hi_block = src.split("private val hindiStrings = AppStrings(")[1]
    for fld in fields:
        if f"{fld} =" not in en_block:
            errors.append(f"Missing English string for {fld}")
        if f"{fld} =" not in hi_block:
            errors.append(f"Missing Hindi string for {fld}")
    print(f"[Strings] Verified {len(fields)} English & Hindi AppStrings fields")
    return errors


def main() -> int:
    errs = check_database() + check_manifest_and_assets() + check_i18n_parity()
    if errs:
        for e in errs:
            print("[FAIL]", e)
        return 1
    print("[PASS] All GanitDost QA verification checks passed!")
    return 0


if __name__ == "__main__":
    sys.exit(main())
