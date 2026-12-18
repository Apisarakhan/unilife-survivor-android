# UniLife Survivor

Android life-simulation game built with Kotlin, Jetpack Compose, and Firebase. Players manage daily student activities (health, energy, mood, study) and grow a virtual bonsai tree.

## Features
- Daily activity simulation with stat bars and game-over/reset handling
- Custom Compose Canvas rendering for the virtual bonsai tree
- Activity history log screen
- Login and cloud sync using Firebase Authentication and Cloud Firestore

## Tech Stack
- Kotlin, Jetpack Compose, Material 3, MVVM (`ViewModel`, `StateFlow`)
- Firebase Authentication, Cloud Firestore

## Setup
1. Open in Android Studio (JDK 17).
2. Add your own `google-services.json` from Firebase Console into `app/`.
3. Sync Gradle and run on an emulator or Android device (`minSdk 26`).
