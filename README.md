# GameDeals

Android app built with Kotlin and Jetpack Compose that lists PC game deals from the [CheapShark API](https://apidocs.cheapshark.com/), displays deal details, and lets authenticated users sync their favorites in real time with Firebase.

## Features

- **REST API (OkHttp):** Asynchronous HTTP GET requests with JSON parsing and error handling.
- **List → Detail (Jetpack Compose):** `LazyColumn` deal list with reusable rows (`DealRowView`) navigating to `DealDetailView`, handling loading, error, empty, and success states via `ViewModel` + `StateFlow` / `collectAsState()`.
- **Multi-screen Navigation (Navigation Compose):** `sealed class Screen`, `NavHost`, `Scaffold` with dynamic `MyTopBar` (back, share, bookmark, logout) and `MyBottomBar` preserving tab selection.
- **Firebase BaaS:** Email/password authentication with Firebase Auth and real-time per-user favorites (`users/{uid}/favorites`) synced via Cloud Firestore `addSnapshotListener`.

## Firebase Setup

`app/google-services.json` is excluded from Git. To build and run the app:

1. Create a Firebase project in the [Firebase Console](https://console.firebase.google.com/).
2. Enable **Authentication** (Email/Password sign-in method) and **Cloud Firestore**.
3. Register an Android app with package name `upca.example.gamedeals`.
4. Download `google-services.json` and place it in `app/google-services.json` (see `app/google-services.json.example` for the expected structure).
5. Configure Firestore Security Rules so each user can only access their own favorites:

```js
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId}/favorites/{dealId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```
