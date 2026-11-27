# SGSS 360 FLOAT Verification (Android)

Native Android application built with **Kotlin** and **Jetpack Compose** (Material 3) for daily SGSS 360 FLOAT location and Customer ID verification.

## Features
- **Master List (168 Records)**: Pre-seeded locally in Room Database with instant search (`Customer ID`, `Location ID`, `Location Name`, `#No`), status filters (`Semua`, `Betul`, `Belum`), and live progress tracking.
- **Camera & On-Device OCR**: Live CameraX scanner, system camera capture, and Android Photo Picker powered by Google ML Kit Text Recognition to match location IDs/names and auto-mark them as `"BETUL"`.
- **Daily File Import**: Import `.pdf`, `.xlsx`, `.csv`, and `.json` files via Android Storage Access Framework in either `Replace` or `Merge` mode.
- **Record CRUD & Reporting**: Add, edit, or delete location records; export CSV reports or JSON backups; share CSV reports directly to WhatsApp or Android Sharesheet; reset daily checkmarks or restore all 168 default records.
- **Dark & Light Themes**: Toggleable dark/light Material 3 themes persisted via DataStore Preferences.
