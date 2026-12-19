# Cheng Bookkeeping - Project 2

An Android bookkeeping app developed for **Mobile Programming / Mobile Application Programming (2213), Project 2**. It continues the Project 1 theme, **United Nations Sustainable Development Goal 1: No Poverty**, by helping users record income and expenses and review their balance.

> **Project status:** The GitHub repository is being prepared. The Project 1 archive was used to identify the app name, SDG theme, baseline screens, and existing technologies. Add the final Project 2 source files and update this README as the Project 2 implementation is completed.

## Project 2 goals

Project 2 extends the existing app with at least seven screens and four technical areas:

- **Local persistence:** save personal bookkeeping data on-device with Room.
- **Cloud integration:** store or back up community data with Firebase Firestore.
- **Live web data:** retrieve and display data from a public REST API.
- **Mobile sensor:** gather user input through a device sensor, such as the camera.

The app's budgeting and transaction-tracking theme is intended to support financial awareness in line with SDG 1. It does not claim to solve poverty on its own.

## Features in the Project 1 baseline

The supplied Project 1 source archive contains these screens and capabilities. Confirm and update this list against the final Project 2 source before submission.

### Screens

1. Home and balance overview
2. Add income or expense
3. Monthly summary
4. Transaction details
5. All transactions
6. Receipt scanner
7. Currency converter

### Existing capabilities

- Record income and expenses in Malaysian ringgit (RM).
- View the remaining balance, monthly totals, and transaction list.
- Capture or select a receipt image and use Google ML Kit text recognition to read its text.
- Retrieve MYR exchange rates from the Frankfurter API.
- Store transactions locally with Room.
- Sign in anonymously with Firebase Authentication and sync transactions through Cloud Firestore.

## Technology

- Kotlin
- Android Jetpack Compose and Material 3
- Navigation Compose and ViewModel
- Room
- Firebase Authentication and Cloud Firestore
- Google ML Kit Text Recognition
- Frankfurter REST API

## Setup

1. Install Android Studio and a compatible Android SDK. The supplied Project 1 baseline uses **minSdk 24** and Java compatibility **11**.
2. Clone this repository and open its root folder in Android Studio.
3. Add the final Android project files to the repository. The source baseline uses a Gradle wrapper and an app module.
4. To enable Firebase, create or select a Firebase project, register the Android application, and place its generated google-services.json in app/. Enable anonymous sign-in and configure Firestore for the app.
5. Sync Gradle, then run the app on an Android device or emulator. Grant camera permission to use receipt capture; allow network access for exchange-rate requests and Firebase.

Do not commit private credentials, signing keys, local machine configuration, or service-account files. Configure Firebase security rules before using the app with real user data.

## Repository contents

The final repository should include the Android source project and this README. Do not upload generated build output or local IDE state such as .gradle/, build/, .idea/, or local.properties.

## Course submission

The Project 2 video-stimulated recall (VSR) must be no longer than 3 minutes and uploaded to YouTube as **Unlisted**. Include its link in the e-Portfolio. The e-Portfolio should link to this GitHub repository.
