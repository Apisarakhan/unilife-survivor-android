# 🌱 UniLife Survivor — Android Life Simulation Game

A native Android life-simulation game built with **Kotlin**, **Jetpack Compose (Material 3)**, **MVVM Architecture**, and **Firebase Authentication & Cloud Firestore**. Balance your university stats (health, energy, mood, study) while growing your interactive virtual Bonsai Mind Tree!

## ✨ Key Features
- **Interactive Simulation Loop:** Perform daily university activities (`ActivityScreen`) that dynamically affect student stats (`StatBar`) and trigger game-over / reset flows (`GameOverDialog`, `ResetGameDialog`).
- **Custom Canvas Visualization:** Procedural `BonsaiTreeCanvas` and `MindTreeCard` reflecting the player's well-being state in real time.
- **Activity History Log:** Tracks past decisions and outcomes (`HistoryLogScreen`).
- **Cloud Sync & Auth:** User authentication (`LoginScreen`, `AccountScreen`) and cloud state persistence via **Firebase Auth** and **Cloud Firestore**.
- **Clean Architecture:** Modular **MVVM** separation (`data/model`, `data/repository`, `data/firestore`, `ui/viewmodel`, `ui/screens`, `ui/navigation`).

## 🛠️ Tech Stack
- **Language:** Kotlin (JVM 17)
- **UI Framework:** Jetpack Compose · Material 3 · Navigation Compose · Custom Canvas
- **Architecture:** MVVM (`ViewModel`, `StateFlow`, `Repository Pattern`)
- **Async:** Kotlin Coroutines
- **Backend / Cloud:** Firebase Authentication · Cloud Firestore

## 📂 Project Structure
```text
app/src/main/java/com/unilife/survivor/
├── data/
│   ├── firestore/FirestoreDataSource.kt
│   ├── model/ (StudentProfile, PlantProfile, LifeActivity, ActivityLog)
│   └── repository/UniLifeRepository.kt
└── ui/
    ├── navigation/ (Screen, UniLifeNavGraph)
    ├── screens/ (Login, Dashboard, Activity, HistoryLog, Account + components)
    ├── theme/ (Color, Theme, Type)
    └── viewmodel/ (GameViewModel, GameViewModelFactory)
```

## 🚀 Getting Started
1. Open the project in **Android Studio** (Giraffe or newer, JDK 17).
2. Create a Firebase project with **Authentication** and **Cloud Firestore** enabled.
3. Download your own `google-services.json` from Firebase Console and place it inside `app/` *(excluded from Git for security)*.
4. Sync Gradle and run on an Android emulator or device (`minSdk 26`, `targetSdk 34`).

---
Developed by **Apisara Khantaram** — B.S. Computer Science, Kasetsart University Sriracha Campus
