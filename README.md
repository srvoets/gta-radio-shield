# GTA Radio TV — test wrapper (v0.1)

Unofficial personal Android TV WebView wrapper for https://gtamusic.fun/. It does not host, download, bundle, or redistribute station audio or website artwork. The original site, its credits, and its legal notice remain in place. This project is independent of the site's author and Rockstar Games.

## Build a sideloadable APK using GitHub Actions

1. Extract this ZIP into a new directory. Open a terminal there (the folder containing `settings.gradle`).
2. Create an empty private repository on GitHub (no README or license). Copy its HTTPS Git URL.
3. Run `git init -b main`, `git add .`, `git commit -m "Initial Shield wrapper"`, `git remote add origin YOUR_REPO_URL`, and `git push -u origin main`.
4. Open the repository's Actions tab and select **Build Shield APK**. A push should start it automatically; otherwise use **Run workflow**.
5. Download the `GTA-Radio-TV-debug` artifact and extract `app-debug.apk`.

Alternatively, with Android SDK platform 35, build-tools 35.0.0, Java 17 and Gradle 8.9 installed, set ANDROID_HOME and run `gradle :app:assembleDebug`. The output is `app/build/outputs/apk/debug/app-debug.apk`.

Debug signing is suitable for local testing only. A new CI runner may use a different debug key, so future installs over this version may require uninstalling first (which removes app-local site settings). A persistent signing key is recommended for subsequent releases.

## Shield installation

Enable developer options (Settings > Device Preferences > About > tap Build seven times), then enable network debugging if available. From a PC with Android platform-tools, use `adb connect SHIELD_IP:5555`, approve the authorization on the television, and run `adb install -r app-debug.apk`. You may also use USB/file-manager sideloading. Open GTA Radio TV from the Shield apps screen.

## Remote controls

- OK: accept the site's first-run notice; then OK starts playback. Once playing, OK opens the wheel; OK again confirms the station.
- Left/right: open the wheel and move selection; while open, all four arrows move around the wheel.
- Up/down with wheel closed: previous/next game.
- Back: dismiss wheel or station guide; otherwise exit. Back on the first-run notice exits without accepting it.
- Play/pause key: toggles mute (not a true pause) in this test version; when idle, starts radio.
- Menu key: opens the station guide. Arrows move guide focus, OK activates a link, Back closes it.
- Volume: normal Android system control.

## Verification and limitations

`node tests/remote.test.cjs` tests mappings with a mock DOM and mock site key handler. These tests do not validate an Android build, a real WebView, audio playback or the deployed site. The Android SDK and Gradle were not available in the generation environment; the APK has not been compiled or installed. The CI workflow is provided for that step. The site may change its keyboard handlers and DOM IDs. The wrapper uses synthetic web key events and enables WebView media playback without a gesture; actual Web Audio and streaming compatibility must be checked on a Shield. No background media service, screen saver, local audio mode, or audio cache is implemented. The app keeps the screen awake in the foreground; avoid leaving static content displayed on OLED screens. External top-level navigation is blocked. The app requires internet connectivity and the original site's availability.
