#!/usr/bin/env python3
"""Batch-translate GanitDost JSON question files into Hindi using Gemini API.

Adds `question_hi`, `option_a_hi`, `option_b_hi`, `option_c_hi`, `option_d_hi`,
and `explanation_hi` to each question object in `maths/math/*.json` and
`maths/reasoning/*.json`. Resumable: skips questions that already have non-empty
`question_hi` and saves after every batch.
"""

import argparse
import concurrent.futures
import glob
import json
import os
import sys
import time
import urllib.error
import urllib.request

ROOT_DIR = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
MATHS_DIR = os.path.join(ROOT_DIR, "maths")
DEFAULT_MODEL = "gemini-3.5-flash-lite"


def call_gemini_batch(api_key: str, model: str, items: list[dict]) -> list[dict]:
    url = f"https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent?key={api_key}"
    prompt = (
        "Translate the following Math/Reasoning MCQ items from English into clear, natural Hindi "
        "(Devanagari script) suitable for SSC, RRB, and Banking exams.\n"
        "Rules:\n"
        "1. Keep all numbers, mathematical symbols (+, -, ×, ÷, =, %, √, ^), variables (x, y, A, B), "
        "and units accurate.\n"
        "2. Return a JSON array of objects in the exact same order, each with keys: "
        "id, question_hi, option_a_hi, option_b_hi, option_c_hi, option_d_hi, explanation_hi.\n"
        "3. If an option is purely a number or symbol (like '175' or 'A'), keep it as-is.\n\n"
        f"Input JSON:\n{json.dumps(items, ensure_ascii=False)}"
    )

    payload = {
        "contents": [{"parts": [{"text": prompt}]}],
        "generationConfig": {
            "temperature": 0.1,
            "responseMimeType": "application/json",
        },
    }
    data = json.dumps(payload).encode("utf-8")
    req = urllib.request.Request(
        url,
        data=data,
        headers={"Content-Type": "application/json"},
        method="POST",
    )

    with urllib.request.urlopen(req, timeout=90) as resp:
        resp_json = json.loads(resp.read().decode("utf-8"))

    text = resp_json["candidates"][0]["content"]["parts"][0]["text"]
    parsed = json.loads(text)
    if not isinstance(parsed, list):
        raise ValueError("Expected JSON array from Gemini")
    return parsed


def translate_file(path: str, api_key: str, model: str, batch_size: int, delay_sec: float) -> tuple[int, int]:
    with open(path, "r", encoding="utf-8") as f:
        questions = json.load(f)

    pending_indices = [
        i for i, q in enumerate(questions)
        if not str(q.get("question_hi", "")).strip()
    ]
    if not pending_indices:
        return 0, len(questions)

    translated_count = 0
    for start in range(0, len(pending_indices), batch_size):
        chunk_indices = pending_indices[start:start + batch_size]
        batch_input = []
        for idx in chunk_indices:
            q = questions[idx]
            batch_input.append({
                "id": q.get("id", idx + 1),
                "question": q.get("question", ""),
                "option_a": q.get("option_a", ""),
                "option_b": q.get("option_b", ""),
                "option_c": q.get("option_c", ""),
                "option_d": q.get("option_d", ""),
                "explanation": q.get("explanation", ""),
            })

        retries = 0
        fallback_models = [model, "gemini-3-flash-preview", "gemini-3.1-flash-lite-preview", "gemini-flash-latest"]
        while True:
            active_model = fallback_models[retries % len(fallback_models)]
            try:
                results = call_gemini_batch(api_key, active_model, batch_input)
                by_id = {str(r.get("id")): r for r in results if isinstance(r, dict)}
                for pos, idx in enumerate(chunk_indices):
                    q = questions[idx]
                    qid = str(q.get("id", idx + 1))
                    r = by_id.get(qid) or (results[pos] if pos < len(results) else None)
                    if not isinstance(r, dict):
                        continue
                    q["question_hi"] = str(r.get("question_hi", "")).strip()
                    q["option_a_hi"] = str(r.get("option_a_hi", "")).strip()
                    q["option_b_hi"] = str(r.get("option_b_hi", "")).strip()
                    q["option_c_hi"] = str(r.get("option_c_hi", "")).strip()
                    q["option_d_hi"] = str(r.get("option_d_hi", "")).strip()
                    q["explanation_hi"] = str(r.get("explanation_hi", "")).strip()
                    if q["question_hi"]:
                        translated_count += 1

                with open(path, "w", encoding="utf-8") as f:
                    json.dump(questions, f, ensure_ascii=False, indent=2)
                break
            except urllib.error.HTTPError as e:
                body = e.read().decode("utf-8", errors="ignore")
                if e.code in (404, 429, 500, 502, 503, 504):
                    retries += 1
                    if retries > 20:
                        raise RuntimeError(f"Transient HTTP {e.code} exceeded retries: {body[:200]}")
                    wait = min(30, 3 * retries)
                    print(f"  [{e.code}] Transient error on {active_model}, waiting {wait}s...", flush=True)
                    time.sleep(wait)
                else:
                    retries += 1
                    if retries > 3:
                        raise RuntimeError(f"HTTP {e.code}: {body[:200]}")
                    time.sleep(3)
            except Exception as e:
                retries += 1
                if retries > 12:
                    raise
                wait = min(30, 5 * retries)
                print(f"  [Retry {retries}] {e} (waiting {wait}s)", flush=True)
                time.sleep(wait)

        if delay_sec > 0:
            time.sleep(delay_sec)

    return translated_count, len(questions)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--api-key", default=os.environ.get("GEMINI_API_KEY", ""))
    parser.add_argument("--model", default=DEFAULT_MODEL)
    parser.add_argument("--batch-size", type=int, default=25)
    parser.add_argument("--delay", type=float, default=1.0)
    parser.add_argument("--limit-files", type=int, default=0, help="0 = all files")
    parser.add_argument("--file", default="", help="Translate a single JSON file path")
    parser.add_argument("--workers", type=int, default=4, help="Parallel file workers")
    args = parser.parse_args()

    if not args.api_key:
        print("Error: GEMINI_API_KEY not set.", file=sys.stderr)
        sys.exit(1)

    if args.file:
        files = [args.file]
    else:
        files = sorted(
            glob.glob(os.path.join(MATHS_DIR, "math", "*.json"))
            + glob.glob(os.path.join(MATHS_DIR, "reasoning", "*.json"))
        )
        if args.limit_files > 0:
            files = files[:args.limit_files]

    total_new = 0
    errors = []

    def run_one(idx_and_path):
        idx, fpath = idx_and_path
        name = os.path.basename(fpath)
        print(f"[{idx}/{len(files)}] Translating {name}...", flush=True)
        new_cnt, total_cnt = translate_file(fpath, args.api_key, args.model, args.batch_size, args.delay)
        print(f"  Done {name}: +{new_cnt} translated (total {total_cnt})", flush=True)
        return new_cnt

    with concurrent.futures.ThreadPoolExecutor(max_workers=max(1, args.workers)) as pool:
        futures = {pool.submit(run_one, (idx, fp)): fp for idx, fp in enumerate(files, 1)}
        for fut in concurrent.futures.as_completed(futures):
            fp = futures[fut]
            try:
                total_new += fut.result()
            except Exception as e:
                print(f"  Error on {os.path.basename(fp)}: {e}", file=sys.stderr, flush=True)
                errors.append((fp, e))

    if errors:
        print(f"Finished with {len(errors)} file errors. Total newly translated: {total_new}", file=sys.stderr)
        sys.exit(2)

    print(f"ALL DONE! Newly translated questions: {total_new}")


if __name__ == "__main__":
    main()
