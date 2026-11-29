# பாரதியார் கவிதைகள் – தினம் ஒரு கவிதை
## Bharathiyar Kavithaigal – A Poem a Day

A premium Android application for reading, listening to, exploring, and sharing poems by Mahakavi Subramania Bharathiyar.

## Features

### Phase 1 — Mandatory Features
- **Daily Poem**: A new Bharathiyar poem every day based on date logic (starts Dec 1, 2026, cycles through 30 poems)
- **Text-to-Speech**: Listen to poems in Tamil and English with Play/Pause/Resume/Stop controls
- **Browse by Category**: 8 categories — Patriotism, Women's Empowerment, Nature, Devotion, Children, Equality, Love, Philosophy
- **Favourites**: Save poems with persistent Room database storage
- **Share**: Share poems via WhatsApp, messaging, email using Android Sharesheet
- **Full Offline Access**: All 30 poems bundled locally, no internet required

### Phase 2 — Bonus Features (Planned)
- Daily notification at 7 AM
- Search poems by title or content
- Share as image
- Reading streak tracking
- Dark mode
- Font size settings
- Voice speed settings

## Technology Stack
- **Language**: Kotlin
- **UI**: Jetpack Compose + Material 3
- **Architecture**: MVVM
- **Navigation**: Navigation Compose
- **Database**: Room (favorites)
- **Preferences**: DataStore
- **Audio**: Android TextToSpeech
- **Build System**: Gradle Kotlin DSL

## Project Architecture
```
app/src/main/java/com/bulkpe/bharathi/
├── data/
│   ├── local/          # Room database, entities, DAOs
│   ├── model/          # Data classes (Poem, Category)
│   └── repository/     # PoemRepository, FavoriteRepository
├── presentation/
│   ├── navigation/     # NavHost, routes, bottom nav
│   ├── screens/        # UI composables per screen
│   └── viewmodel/      # ViewModels per screen
├── services/
│   ├── tts/            # Text-to-Speech manager
│   └── sharing/        # Share manager
├── ui/theme/           # Colors, typography, theme
├── BharathiApp.kt      # Application class
└── MainActivity.kt     # Entry point
```

## Poetry Dataset
- 30 authentic Bharathiyar poems in `app/src/main/assets/poems.json`
- Distributed across 8 categories
- Each poem includes Tamil text, Tamil & English explanations, source attribution
- Sources: Project Madurai, published collections

## How to Build

### Prerequisites
- Android Studio (latest stable)
- JDK 17
- Android SDK 35

### Open the Project
1. Open Android Studio
2. Select **File → Open**
3. Navigate to and select the `BharathiyarKavithaigal` folder
4. Wait for Gradle sync to complete

### Build Debug APK
```bash
.\gradlew.bat assembleDebug
```
Output: `app/build/outputs/apk/debug/app-debug.apk`

### Build Release APK
1. In Android Studio: **Build → Generate Signed Bundle / APK**
2. Select **APK**
3. Create or select a signing key
4. Choose **release** build type
5. Build

## Offline Functionality
The app works completely offline:
- All poems bundled in the APK
- Room database for local favorites
- TTS uses device-installed voices
- No internet connection needed

## Package
- **Package name**: `com.bulkpe.bharathi`
- **Min SDK**: 26 (Android 8.0)
- **Target SDK**: 35 (Android 15)
