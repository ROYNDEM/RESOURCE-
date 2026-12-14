# RESOURCE web app (for iPhone users, free)

The same app, built for the browser. iPhone users open a link in Safari and tap
**Add to Home Screen**; it then opens full-screen with its own icon, like an app.
It uses the same Firebase project and data as the Android app.

## What's different on the web
- Entries waiting to be submitted are kept in the **browser's storage**. Clearing the
  browser's website data deletes unsubmitted entries (submitted ones are safe in Firebase).
- **Google Sign-In** is hidden for now; use email + password.
- **Export CSV** downloads the file instead of opening a share sheet.
- Needs a recent browser: **iPhone with iOS 18.2 or later** (Safari), or a recent
  Chrome/Edge/Firefox. Older phones see an "update your iPhone" message.

---

## 1. Register a Web app in Firebase (once)
1. Open https://console.firebase.google.com → project **KIDS** → ⚙️ **Project settings**.
2. Under **Your apps**, click **Add app** → the **Web** icon (`</>`).
3. App nickname: `KIDS Web`. Tick **"Also set up Firebase Hosting"**. Click **Register app**.
4. Firebase shows a `firebaseConfig = { ... }` block. Copy two values into
   `composeApp/src/wasmJsMain/kotlin/com/roy/ngong/platform/WebFirebaseConfig.kt`:
   - `apiKey` → replace `PASTE_apiKey_HERE`
   - `appId`  → replace `PASTE_appId_HERE`
   (The other values are already filled in; check they match.)
5. Click through the remaining steps (you don't need to run their commands).

## 2. Try it on your PC
In Android Studio's Terminal:
```
./gradlew :composeApp:wasmJsBrowserDevelopmentRun
```
The first run downloads tools and takes several minutes. Your browser opens the app
(usually at http://localhost:8080). Sign in and click around. Press **Ctrl+C** in the
terminal to stop it.

## 3. Build the version to publish
```
./gradlew :composeApp:wasmJsBrowserDistribution
```
The finished site is in `composeApp/build/dist/wasmJs/productionExecutable`.

## 4. Publish it with Firebase Hosting (free)
One-time setup:
1. Install **Node.js** (LTS) from https://nodejs.org.
2. Install the Firebase tools:
   ```
   npm install -g firebase-tools
   ```
3. Sign in (opens your browser; use the Google account that owns the Firebase project):
   ```
   firebase login
   ```

Every time you want to publish (after step 3's build):
```
firebase deploy --only hosting
```
It prints your site address, e.g. **https://kids-2a3df.web.app**.

## 5. Send it to iPhone users
Send the link with these steps:
1. Open the link in **Safari** (not Chrome).
2. Tap the **Share** button (square with an arrow).
3. Tap **Add to Home Screen** → **Add**.
4. Open **RESOURCE** from the home screen and sign in.

Updates: just run steps 3 and 4 again. Everyone gets the new version the next
time they open the app.

## If something goes wrong
- **"Setup needed: add the Firebase web settings…"** — step 1 isn't done yet.
- **Login fails with "auth/unauthorized-domain"** — Firebase console → Authentication →
  Settings → **Authorized domains** → add your site's domain (`kids-2a3df.web.app` is
  usually there already; `localhost` too).
- **Blank page** — open the browser's developer console (F12 on PC) and copy the red
  error lines.
