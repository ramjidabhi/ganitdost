# GanitDost: Math Reasoning Test — Setup & Additional Resources

## 1. Local Offline Question Bank (Already Built)
- **Source**: `/mnt/d/GanitDost/maths/math/*.json` (39 subcategories, 18,300 Qs) & `/mnt/d/GanitDost/maths/reasoning/*.json` (30 subcategories, 13,800 Qs)
- **Compiled SQLite Asset**: `app/src/main/assets/databases/ganitdost.db` (32,100 questions, 69 subcategories, 13.84 MB)
- **Regenerate DB anytime** (after editing/adding JSON files):
  ```bash
  python3 /mnt/d/GanitDost/scripts/build_question_db.py
  ```

## 2. Google Sheets Cloud Sync Setup (2 Minutes)
1. Create a Google Sheet (e.g., `GanitDost_Backup`) in Google Drive.
2. Open **Extensions → Apps Script**.
3. Paste the contents of `docs/google_apps_script/Code.gs` into `Code.gs`.
4. Click **Deploy → New deployment → Web app**:
   - **Execute as**: `Me`
   - **Who has access**: `Anyone`
5. Copy the Web App URL (`https://script.google.com/macros/s/.../exec`).
6. Open **GanitDost → Settings → Google Sheets Cloud Sync**, paste the URL, and tap **Sync Now** or enable **Auto-Sync**.

It automatically creates and populates 3 tabs in your Google Sheet:
- `TestHistory` (scores, accuracy, duration, mode)
- `AttemptedQuestions` (every question ID, selected option, correct/wrong)
- `MistakeVault` (wrong count, resolved status, notes)

## 3. Additional Resources Needed for Play Store Release
1. **Release Signing Keystore (`.jks`)**: Generate via Android Studio (`Build → Generate Signed Bundle / APK`) for Play Store `.aab` publishing.
2. **App Icon & Feature Graphic**: Adaptive vector launcher icon is included; for Play Store listing, prepare a 512×512 PNG icon and 1024×500 feature graphic.
3. **Gujarati Voice Pack (Optional for TTS)**: Users who switch to Gujarati TTS can download Google Speech Services `gu-IN` from Android Settings → Voice Settings (button is built directly into GanitDost Settings).
4. **Privacy Policy URL**: Required if publishing to Google Play Store.
