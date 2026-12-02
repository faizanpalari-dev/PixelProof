# PixelProof Android App

Architecture: MVVM (UI -> ViewModel -> Repository -> Room / Ktor)

app/src/main/java/com/pixelproof/app
- data/local        Room (ScanEntity, ScanDao, AppDatabase) + SettingsStore (SharedPreferences)
- data/remote       Ktor API (PixelProofApi, ScanResponse, ApiConfig)
- data/repository   ScanRepositoryImpl
- domain            models + ScanRepository interface
- di                Hilt modules
- ui/...            one folder per screen: Screen + ViewModel
  (login, scan, result, history, settings, navigation, components, theme)

## How to set it up
1. Android Studio -> New Project -> Empty Activity. Name: PixelProof, package: com.pixelproof.app, min SDK 26.
2. Delete the default MainActivity.kt and the ui/theme folder Studio made.
3. Copy the whole `com` folder from this zip into app/src/main/java/ (replace when asked).
4. Replace app/src/main/AndroidManifest.xml with the one in this zip.
5. Replace the two build.gradle.kts files (root and app) with the ones in this zip.
   If Studio uses a version catalog, that is fine, explicit versions here still work.
6. Sync Gradle, then Run.

## Connect Sher's API
In data/remote/ApiConfig.kt set USE_MOCK = false and set BASE_URL.
Endpoint: POST /predict (multipart form: "image" file + "sensitivity" text)
Response JSON: {"verdict":"ai|real|cant_tell","ai_score":87,"route":"WhatsApp chat","error_rate":5}
