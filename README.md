# Cheng Bookkeeping - Project 2

An Android bookkeeping application for **Mobile Programming / Mobile Application Programming (2213), Project 2**. The app continues the **United Nations Sustainable Development Goal 1: No Poverty** theme by helping users record income and expenses and review their financial activity.

## Project 2 features

The app provides seven screens:

1. Home and balance overview
2. Add income or expense
3. Monthly summary
4. Transaction details
5. All transactions
6. Receipt scanner
7. Currency converter

It combines the four technical areas required for Project 2:

- **Room local database** stores transaction records on the device.
- **Firebase Authentication and Cloud Firestore** support anonymous sign-in and transaction sync.
- **Frankfurter REST API** provides live MYR exchange-rate data.
- **Camera and Google ML Kit Text Recognition** let users capture or select receipts and recognize their text.

The app supports day-to-day financial awareness in line with SDG 1. It is an educational project and does not claim to solve poverty on its own.

## Technology

- Kotlin
- Android Jetpack Compose and Material 3
- Navigation Compose and ViewModel
- Room
- Firebase Authentication and Cloud Firestore
- Google ML Kit Text Recognition
- Frankfurter REST API

## Setup

1. Install Android Studio, Android SDK 37, and a compatible JDK. The app uses minSdk 24 and Java 11 source compatibility.
2. Clone this repository and open its root folder in Android Studio.
3. In Firebase Console, create or select a project and register the Android app with application ID `com.example.a214534_project1`.
4. Download the matching `google-services.json` into the `app/` folder. This file is excluded from Git; do not force-add it. Enable Anonymous Authentication and configure Cloud Firestore security rules for the app.
5. Sync Gradle and run the app on an Android device or emulator. Grant camera permission for receipt capture. Internet access is needed for Firebase and exchange-rate requests.

## Repository contents

The repository contains the Android Studio project, Gradle wrapper, app source, resources, and this README. Build outputs, Gradle caches, IDE workspace files, `local.properties`, Firebase configuration, and signing credentials should stay out of version control.

## Course submission

The Project 2 video-stimulated recall (VSR) must be no longer than 3 minutes and uploaded to YouTube as **Unlisted**. Include its link in the e-Portfolio, together with a link to this repository.
