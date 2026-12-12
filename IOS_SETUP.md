# Running the app on iPhone

The app is now a Kotlin Multiplatform project. The same screens and logic run on
Android and iPhone:

| Folder | What it is |
|---|---|
| `composeApp/` | **Shared code**: all screens, view models, Firebase and the local database. |
| `composeApp/src/androidMain`, `iosMain` | The few bits that differ per platform (Toast vs alert, file sharing, database location). |
| `app/` | Android app shell: `MainActivity` (with Google Sign-In), launcher icons, `google-services.json`. |
| `iosApp/` | iPhone app shell: an Xcode project that shows the shared app. |

Android works exactly as before: open the project in Android Studio and run `app`.

## What you need for iPhone

- A **Mac** with **Xcode 26.2 or newer** (and Android Studio or a JDK 17+ for Gradle).
- An **Apple ID** (free is enough to test on your own iPhone; a paid Apple Developer
  account is needed for TestFlight and the App Store).
- Access to the app's **Firebase console**.

## One-time setup (on the Mac)

1. **Add an iOS app in Firebase.** In the Firebase console, open the project, click
   *Add app → iOS*, and use the bundle ID `com.roy.ngong` (or your own; see step 3).
   Download **`GoogleService-Info.plist`** and put it here:

   ```
   iosApp/iosApp/GoogleService-Info.plist
   ```

   The Xcode project already points at that location.

2. **Link Firebase's iOS libraries (once).** The Firebase Kotlin library pulls in
   Google's Firebase iOS SDK through Swift Package Manager. Run this once from the
   project folder, then commit the files it adds/changes:

   ```
   XCODEPROJ_PATH="$(pwd)/iosApp/iosApp.xcodeproj" ./gradlew :composeApp:integrateLinkagePackage
   ```

   If the first Xcode build stops with a message asking you to run another Gradle
   command (for example `integrateEmbedAndSign`), run the command it prints, then build again.

3. **Signing.** Open `iosApp/iosApp.xcodeproj` in Xcode, select the `iosApp` target,
   then *Signing & Capabilities* and pick your Team. (Or put your Team ID in
   `iosApp/Configuration/Config.xcconfig`.) If the bundle ID `com.roy.ngong` is taken,
   change `BUNDLE_ID` there and use the same ID in Firebase.

## Run it

- Plug in your iPhone (or pick a simulator) at the top of Xcode and press **Run** (▶).
- The first build takes a while: Gradle compiles the shared Kotlin code for iOS.
- On the iPhone, the first time: *Settings → General → VPN & Device Management*, trust
  your developer certificate.

## Not done yet on iPhone

- **Google Sign-In**: hidden on iPhone for now; users sign in with email and password.
  Adding it needs Google's iOS sign-in SDK and an iOS OAuth client in Firebase.
  The code is ready for it: `App(onGoogleSignInClick = …)` in `MainViewController.kt`.
- The iPhone version has not been compiled or run yet. That can only happen on a Mac,
  so expect to fix small issues on the first build.

## If something goes wrong

- `module.modulemap has been modified since the module file … was built`: run
  `./gradlew clean` (or delete `composeApp/build/kotlin/swiftPMXcodeDumps`) and build again.
- Gradle errors about sandboxing: run `./gradlew --stop` and build again
  (user script sandboxing is already turned off in the project).
- `Permission denied: ./gradlew`: run `chmod +x gradlew`.
