# PixelProof

An Android app that checks whether an image you received on WhatsApp is AI-generated.

You open a picture in WhatsApp, tap **Share**, pick **PixelProof**, and the app tells you what it thinks: *likely AI-generated*, *likely a real photo*, or *can't tell*. It also says how often it can be wrong, in plain words.

This is the mobile part of our Final Year Project (FYP-1) at MUET, Software Engineering.

> **Project status:** the app is built and runs. The verdict you see right now is a **mock (fake) result**, because the detection model is still being trained. When the server is ready, we switch one setting and the real results appear. See [Connecting the real server](#connecting-the-real-server).

---

## Why this exists

Most fake news images in Pakistan travel through WhatsApp. WhatsApp compresses and resizes every image it sends, and that quietly breaks most AI-image detectors, because they were trained on clean, uncompressed pictures.

PixelProof is built around that problem. The AI side of the project studies what WhatsApp does to an image and trains a detector that knows how the image was shared. This repository is the Android app that sits in front of it.

One rule in the app matters a lot: **the image is uploaded exactly as it was received.** We never compress it a second time, because that would change the very evidence the detector looks at.

---

## How it works

```mermaid
flowchart LR
    A[Image in WhatsApp] --> B[Tap Share]
    B --> C[Choose PixelProof]
    C --> D[App opens and starts the scan]
    D --> E[Original file sent to the server]
    E --> F[Server returns a verdict]
    F --> G[Result screen]
    G --> H[(Saved in history)]
```

The user never has to open a website or upload anything by hand.

### The three possible answers

| Verdict | Colour | Meaning |
|---|---|---|
| Likely AI-generated | Red | The detector thinks the image was made by AI |
| Likely a real photo | Green | The detector thinks it is a real photograph |
| Can't tell | Yellow | Not sure enough to say. We prefer this to a wrong guess |

The result screen also shows the AI score, the way the image was shared (for example "WhatsApp chat"), and a short sentence about the error rate, such as: *at most 5% of real images are wrongly called AI.*

---

## Screens

| Screen | What it does |
|---|---|
| **Login** | Log in or register. Saved on the phone only for now. Google and Apple buttons say "coming soon" |
| **Scan** | Pick an image from the gallery, or receive one shared from WhatsApp. Shows the last 3 scans |
| **Result** | Image, verdict, AI score, sharing route, error-rate sentence. Can share the report as text |
| **History** | All past scans with thumbnail and time. Search by file name, filter by All / AI / Real / Can't tell |
| **Settings** | Sensitivity (Balanced, High, Conservative), save history, delete uploads after scan, notifications, clear history, log out |

<!-- Add your screenshots to a /screenshots folder and uncomment these lines
![Scan](screenshots/scan.png)
![Result](screenshots/result.png)
![History](screenshots/history.png)
-->

---

## How the code is organised

The app follows **MVVM**. Each screen only draws the UI. Its ViewModel holds the state and the logic. The ViewModel talks to one repository, and the repository decides where the data comes from.

```mermaid
flowchart TD
    UI[Compose screens<br/>Login, Scan, Result, History, Settings]
    VM[ViewModels]
    REPO[ScanRepository]
    API[Ktor client<br/>server API]
    DB[(Room<br/>scan history)]
    PREFS[(SharedPreferences<br/>settings)]

    UI --> VM
    VM --> REPO
    REPO --> API
    REPO --> DB
    REPO --> PREFS
```

Hilt creates all of these objects and connects them, so no class builds its own dependencies.

### Folder layout

```
app/src/main/java/com/pixelproof/app/
├── data/
│   ├── local/        Room database and SharedPreferences
│   ├── remote/       Ktor API calls and the mock server
│   └── repository/   Repository that joins local + remote
├── di/               Hilt modules
├── domain/           Models used across the app
├── ui/               One folder per screen (login, scan, result, history, settings)
├── MainActivity.kt   Receives the image shared from WhatsApp
└── PixelProofApp.kt  Application class (Hilt entry point)
```

---

## Tech stack

| Part | What we used |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose, Material 3 |
| Architecture | MVVM |
| Dependency injection | Hilt |
| Local database | Room |
| Networking | Ktor client |
| Settings storage | SharedPreferences |
| Images | Coil |
| Navigation | Navigation Compose |
| Build | Android Gradle Plugin 9.x, minSdk 26, compileSdk 37 |

---

## Running the project

You need Android Studio (a recent version) and JDK 17 or newer.

1. Clone the repo:
   ```
   git clone https://github.com/faizanpalari-dev/PixelProof.git
   ```
2. Open the folder in Android Studio and wait for the Gradle sync to finish.
3. Connect an Android phone with USB debugging on, or start an emulator.
4. Press **Run**.

### Testing the WhatsApp share

This part only works properly on a **real phone with WhatsApp**:

1. Open any image in a WhatsApp chat.
2. Tap **Share** and choose **PixelProof**.
3. The app opens and scans the image straight away.

---

## Connecting the real server

By default the app uses a mock server that waits about 1.5 seconds and returns a random verdict. This lets us build and demo the whole app without the model.

When the real server is ready, open `ApiConfig.kt` and change two things:

```kotlin
const val USE_MOCK = false
const val BASE_URL = "https://your-server-address"
```

The server should answer with JSON in this shape:

```json
{
  "verdict": "ai",
  "ai_score": 87,
  "route": "WhatsApp chat",
  "error_rate": 5
}
```

`verdict` is one of `ai`, `real` or `unsure`. The exact request fields are in `PixelProofApi.kt`.

---

## What is done and what is next

- [x] Project setup with MVVM, Hilt, Room, Ktor
- [x] All five screens built from the UI design
- [x] WhatsApp share flow, uploading the original file
- [x] Scan history and settings saved on the phone
- [x] Mock server for testing
- [ ] Connect the real detection server
- [ ] Handle errors properly (no internet, slow server, very large images)
- [ ] Test with real WhatsApp images
- [ ] Real login instead of the local one
- [ ] Release build

---

## Team

| Name | Role |
|---|---|
| Sher Muhammad | Group leader, AI engineer (detector and server) |
| Faizan Palari | Android developer (this app) |
| Mazhar | UI/UX designer |

Mehran University of Engineering and Technology (MUET), Software Engineering, Final Year Project.
