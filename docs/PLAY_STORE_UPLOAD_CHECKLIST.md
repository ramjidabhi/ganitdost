# GanitDost — Google Play Store Upload & Resources Kit

## 1. Upload File (`.aab`)
* **Built Bundle Path:** `D:\GanitDost\GanitDost-release.aab` (also at `D:\GanitDost\app\build\outputs\bundle\release\app-release.aab`)
* **Package Name (`applicationId`):** `com.ganitdost.app`
* **Version:** `versionCode = 1`, `versionName = "1.0.0"` (`minSdk = 26`, `targetSdk = 35`)
* **Signing Note:** Google Play requires a **signed** `.aab` with your upload keystore. In Android Studio, use **Build → Generate Signed App Bundle / APK → Android App Bundle** (create/select your `.jks` keystore and save a backup of the `.jks` + passwords safely!).

---

## 2. Graphic Assets (Ready in `docs/branding/`)
* **Play Store App Icon (512×512 PNG):** [play_store_icon_512.png](file:///d:/GanitDost/docs/branding/play_store_icon_512.png)
* **Feature Graphic (1024×500 PNG):** [feature_graphic_1024x500.png](file:///d:/GanitDost/docs/branding/feature_graphic_1024x500.png)
* **Master Icon (1024×1024 PNG):** [ic_launcher_1024.png](file:///d:/GanitDost/docs/branding/ic_launcher_1024.png)
* **Screenshots:** Capture **4–7 portrait screenshots** (`1080×1920` or phone screenshots) of:
  1. Language & Exam Selector
  2. Home Dashboard (2026 Exam Syllabus + 10Q Trending Demo)
  3. Quiz Screen with 3-Step Hint & Rough Pad
  4. Result + Share Score Card
  5. Mistake Vault & Formula Deck
  6. Dark Mode

---

## 3. Store Listing Copy (Copy-Paste Ready)

### App Name (30 chars max)
`GanitDost: Math Reasoning MCQ` *(29 chars)*  
*(Alternative pure-keyword title: `Offline Math & Reasoning MCQ` — 28 chars)*

### Short Description (80 chars max)
`34,000+ Offline Math & Reasoning MCQs for SSC, RRB, Bank, GPSC & Police Exams` *(77 chars)*

### Full Description (4,000 chars max)
> Prepare faster for **SSC CGL, CHSL, GD, MTS, CPO, RRB NTPC, Group D, ALP, Technician, JE, IBPS PO/Clerk, SBI, RBI, LIC, Gujarat Police, GSSSB CCE, GPSC, UPSC CSAT, CAT, CMAT, CUET, GATE, AFCAT, CDS & NDA** with **GanitDost**!
>
> **Why Students Choose GanitDost:**
> - **34,000+ Offline Questions (English & Hindi):** Practice anytime without internet — zero lag.
> - **2026 Exam-Wise Syllabus Filter:** Select your target exam to practice only relevant Math & Reasoning chapters, with auto-applied exam negative marking.
> - **Trending 10Q Demo & Daily Challenge:** Warm up with Number Series, Letter Series, Coding-Decoding, Directions, Missing Number, and Mirror Image questions.
> - **3-Step Hints & Rough Pad:** Solve faster using step-by-step hints and a built-in rough scratchpad right on the quiz screen.
> - **Mistake Vault & Bookmarks:** Wrong answers are saved automatically so you can revise weak topics before exam day.
> - **Audio Reader (TTS) & Formula Deck:** Listen to questions hands-free in English or Hindi, and revise quick formulas & shortcuts.
> - **60-Second Speed Gym:** Sharpen mental math calculation speed without pen and paper.
> - **Optional Cloud Backup (Google Sheets):** Back up and restore your test history and Mistake Vault using your mobile number and 4-digit Backup PIN.

### Category & Contact Details
* **App Category:** `Education`
* **Tags:** `Education`, `Test preparation`, `Mathematics`
* **Privacy Policy File:** [privacy-policy.html](file:///d:/GanitDost/docs/privacy-policy.html) *(Host on GitHub Pages / your domain and paste the `https://...` URL in Play Console)*

---

## 4. Play Console Policy & Data Safety Declarations

| Play Console Section | Recommended Answer (Current Build) |
| :--- | :--- |
| **Ads** | **No, my app does not contain ads** *(No AdMob SDK in current build)* |
| **App Access** | **All functionality is available without special access** *(No mandatory login)* |
| **Target Audience** | **13–15, 16–17, 18 and over** *(Competitive exam students; avoid `<13` to skip Families policy)* |
| **Content Rating (IARC)** | **Everyone / PEGI 3** *(Educational MCQs only, no UGC, no violence)* |
| **Data Safety** | Declare **optional** user-initiated backup data (`Name`, `Phone number` / `App activity` synced only if user configures Cloud Backup; encrypted in transit via HTTPS) |
