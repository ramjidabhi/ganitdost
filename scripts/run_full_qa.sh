#!/usr/bin/env bash
set -u

ROOT="/mnt/d/GanitDost"
DB_PATH="$ROOT/app/src/main/assets/databases/ganitdost.db"
APK_PATH="D:\\GanitDost\\app\\build\\outputs\\apk\\debug\\app-debug.apk"
ADB="/mnt/c/Users/RAM/AppData/Local/Android/Sdk/platform-tools/adb.exe"
PASS_COUNT=0
FAIL_COUNT=0

pass() { echo "[PASS] $1"; PASS_COUNT=$((PASS_COUNT + 1)); }
fail() { echo "[FAIL] $1"; FAIL_COUNT=$((FAIL_COUNT + 1)); }

echo "=========================================="
echo "  GanitDost Full QA & Verification Suite  "
echo "=========================================="

# 1. SQLite Database Integrity Check
echo ""
echo "--- 1. Database Integrity & Question Audit ---"
if python3 - <<'PY'
import os, sqlite3, sys
db = "/mnt/d/GanitDost/app/src/main/assets/databases/ganitdost.db"
if not os.path.exists(db):
    print("Missing database:", db); sys.exit(1)
conn = sqlite3.connect(db)
cur = conn.cursor()
uv = cur.execute("PRAGMA user_version").fetchone()[0]
subs = cur.execute("SELECT COUNT(*) FROM subcategories").fetchone()[0]
qs = cur.execute("SELECT COUNT(*) FROM questions").fetchone()[0]
bad = cur.execute("""
    SELECT COUNT(*) FROM questions
    WHERE trim(question)='' OR trim(optionA)='' OR trim(optionB)=''
       OR trim(optionC)='' OR trim(optionD)=''
       OR correctOption NOT IN ('A','B','C','D')
""").fetchone()[0]
dups = cur.execute("""
    SELECT COUNT(*) FROM (
        SELECT lower(trim(question)) AS q, COUNT(*) c FROM questions GROUP BY q HAVING c > 1
    )
""").fetchone()[0]
conn.close()
print(f"DB user_version={uv}, subcategories={subs}, questions={qs}, invalid={bad}, duplicates={dups}")
if uv != 2 or subs < 69 or qs < 30000 or bad > 0 or dups > 0:
    sys.exit(1)
PY
then
  pass "SQLite database schema, counts, and Q&A integrity"
else
  fail "SQLite database integrity check failed"
fi

# 2. Brand Assets & Manifest Security Check
echo ""
echo "--- 2. Brand Assets & Manifest Security ---"
MISSING_ASSETS=0
for f in \
  "$ROOT/docs/branding/ic_launcher_1024.png" \
  "$ROOT/docs/branding/ganitdost_symbol.svg" \
  "$ROOT/docs/branding/ganitdost_full_logo.svg" \
  "$ROOT/app/src/main/res/drawable/ic_launcher_foreground.xml" \
  "$ROOT/app/src/main/res/drawable/ic_ganitdost_symbol.xml" \
  "$ROOT/app/src/main/res/drawable/ic_notification.xml" \
  "$ROOT/app/src/main/res/drawable/splash_background.xml" \
  "$ROOT/app/src/main/res/mipmap-xxxhdpi/ic_launcher.png"; do
  if [ ! -f "$f" ]; then
    echo "Missing asset: $f"
    MISSING_ASSETS=1
  fi
done
if [ "$MISSING_ASSETS" -eq 0 ] && grep -q 'usesCleartextTraffic="false"' "$ROOT/app/src/main/AndroidManifest.xml"; then
  pass "Brand assets and HTTPS-only manifest verified"
else
  fail "Missing brand asset or cleartext traffic flag"
fi

# 3. Gradle Lint, Unit Tests & APK Build
echo ""
echo "--- 3. Gradle Lint, Unit Tests & Build ---"
if /mnt/c/Windows/System32/cmd.exe /c "set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot&& cd /d D:\GanitDost && C:\Users\RAM\.gradle\wrapper\dists\gradle-8.11.1-bin\bpt9gzteqjrbo1mjrsomdt32c\gradle-8.11.1\bin\gradle.bat lintDebug testDebugUnitTest assembleDebug --no-daemon --console=plain" < /dev/null; then
  pass "Gradle lintDebug, testDebugUnitTest, and assembleDebug"
else
  fail "Gradle lint, unit tests, or APK build failed"
fi

# 4. Live Device QA (Install + Monkey Stress + Logcat Crash Check)
echo ""
echo "--- 4. Physical/Emulator Device QA ---"
DEVICE_ID=$("$ADB" devices < /dev/null | tr -d '\r' | awk 'NR>1 && $2=="device" {print $1; exit}')
if [ -n "$DEVICE_ID" ]; then
  echo "Testing on device: $DEVICE_ID"
  if "$ADB" -s "$DEVICE_ID" install -r "$APK_PATH" < /dev/null && \
     "$ADB" -s "$DEVICE_ID" logcat -c < /dev/null && \
     "$ADB" -s "$DEVICE_ID" shell am start -n com.ganitdost.app/.MainActivity < /dev/null && \
     "$ADB" -s "$DEVICE_ID" shell monkey -p com.ganitdost.app --pct-syskeys 0 -v 250 < /dev/null > /tmp/ganitdost_monkey.log 2>&1; then
    CRASHES=$("$ADB" -s "$DEVICE_ID" logcat -d AndroidRuntime:E *:S < /dev/null | tr -d '\r')
    if [ -z "$CRASHES" ]; then
      pass "Device install, launch, 250-event Monkey stress test, 0 crashes"
    else
      echo "$CRASHES"
      fail "Fatal crash detected in logcat during Monkey test"
    fi
  else
    fail "Device install or Monkey execution failed"
  fi
else
  echo "[SKIP] No Android device/emulator connected via adb."
fi

echo ""
echo "=========================================="
echo "  QA RESULT: $PASS_COUNT PASSED, $FAIL_COUNT FAILED"
echo "=========================================="
[ "$FAIL_COUNT" -eq 0 ]
