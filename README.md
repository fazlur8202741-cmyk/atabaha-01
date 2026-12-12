# Atabaha Ward 2 Voter Search (আতাবহ ২নং ওয়ার্ড ভোটার অনুসন্ধান)

An offline-first **Android (Kotlin + Jetpack Compose)** application built for searching and managing **legally obtained, authorized voter records** for:

- **Country:** Bangladesh (বাংলাদেশ)
- **District:** Gazipur (গাজীপুর)
- **Upazila:** Kaliakair (কালিয়াকৈর)
- **Union:** Atabaha (আতাবহ)
- **Ward:** 2 (ওয়ার্ড নং ২)

> **Authorization & Privacy Notice:** This application stores zero real voter records by default and never scrapes or uploads personal information. Only legally obtained official datasets or user-authorized files may be imported. A clearly labeled **fictional synthetic dataset** (`কাল্পনিক পরীক্ষামূলক ডেটা`) is provided strictly for testing.

---

## Key Features

1. **Dashboard (`ড্যাশবোর্ড`)**: Total imported records, last import timestamp & source info, search counts (total & today), male/female breakdown, village count, and offline readiness status.
2. **Advanced Search (`অনুসন্ধান`)**: Large search bar + Bengali/English numeral normalization (`১২৩` ↔ `123`) + multi-field filters (Voter Name, Voter Number, Serial Number, Father's Name, Mother's Name, Village, House Name, Ward, Gender, and conditional Date of Birth).
3. **Authorized Data Import (`ডেটা আমদানি`)**:
   - Supports **CSV/TSV**, **Excel (`.xlsx`)**, **Searchable PDF (`.pdf`)**, **Authorized Offline OCR** (for scanned PDFs via `PdfRenderer` and document images via zero-permission `PickVisualMedia` + ML Kit Text Recognition), and **JSON backup restore**.
   - Requires explicit source authorization confirmation before importing.
   - Interactive **Column Mapping**, automatic **NID column blocking**, **duplicate detection** (Skip or Replace), **row-level validation error report**, **import preview**, and **progress indicator**.
4. **Access-Controlled Record Details (`রেকর্ডের বিস্তারিত`)**:
   - Standard View masks Father's Name, Mother's Name, and DOB by default.
   - Authorized Extended View unlocks permitted details (gated by 4-digit PIN when App Lock is enabled).
   - NID numbers are never stored or displayed.
5. **Bookmarks (`সংরক্ষিত`) & Search History (`ইতিহাস`)**:
   - Local bookmarking with search inside bookmarks.
   - Privacy-preserving search history (omits sensitive parent/DOB filters) with tap-to-rerun and one-tap clear.
6. **Privacy, Offline Mode & Security (`গোপনীয়তা ও সেটিংস`)**:
   - 100% offline **Room SQLite** + **DataStore Preferences** storage; no `INTERNET` permission in `AndroidManifest.xml`.
   - Optional 4-digit **App Lock PIN** (stored as salted SHA-256 hash).
   - Manual authorized **JSON / CSV Backup Export** via Android Storage Access Framework.
   - Granular & full **Secure Data Deletion**.

---

## Architecture & Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose, Material Design 3 (Navy Blue & White civic theme), Hind Siliguri & Noto Sans Bengali typography.
- **Local Persistence:** Room Database (`VoterEntity`, `SearchHistoryEntity`, `ImportLogEntity`) & DataStore Preferences (`SecurityPreferences`).
- **Document Parsing:** Pure-Kotlin UTF-8 CSV parser, Zip+XML `.xlsx` parser, `pdfbox-android` for searchable PDFs, `PdfRenderer` + offline `mlkit-text-recognition` for authorized scanned documents.
- **Responsive Design:** Adaptive `NavigationBar` for phones and `NavigationRail` for tablets/foldables.

---

## Running in Google AI Studio & Building APK / AAB

1. **Preview in AI Studio:** Build and launch directly in the AI Studio Streaming Android Emulator—no API keys or cloud database configuration required.
2. **Test Offline Features:** Tap **"পরীক্ষামূলক কাল্পনিক ডেটা লোড করুন"** on the Dashboard or Import screen to load 12 clearly labeled fictional test records, or import your own authorized `.csv` / `.xlsx` / `.pdf` file.
3. **Build APK / AAB Locally or via CLI:**
   ```bash
   gradle :app:assembleDebug
   gradle :app:testDebugUnitTest
   ```
   Or export an APK / Android App Bundle (`.aab`) directly from the AI Studio settings menu.
