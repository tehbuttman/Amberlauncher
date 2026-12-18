# AmberOS Launcher
A clean, true-OLED-black **native Android Home Launcher** built in Kotlin + Jetpack Compose + Material 3, designed as a fast everyday One UI Home replacement (`android.intent.category.HOME`).
## Features
- **3-page Horizontal Pager**:
  - **Page 0 (Today View)**: Live clock/date, real Battery % & charging status (`BatteryManager`), Media Now Playing shortcut, persistent Quick Note, and Planet Fitness streak tracker.
  - **Page 1 (Home Screen)**: At-a-glance clock/date header, 4- or 5-column real installed app icon grid (renders adaptive icons cleanly), floating Search pill with instant app filtering and live math evaluator, and a 4-icon frosted Dock (auto-picks Phone, Messages, Browser, Camera/Music or your pinned apps).
  - **Page 2 (App Library)**: Auto-grouped searchable list of all installed apps with long-press quick menu (**Pin to Dock**, **App Info**, **Uninstall**, **Hide**).
- **Control Center Overlay**: Slide down (or tap the top control handle) for real Flashlight (`CameraManager.setTorchMode`), Android system Settings Panels (`Wi-Fi`, `Bluetooth`, `Display`, `Sound`), brightness slider, and quick app shortcuts.
- **Settings Sheet**: Accent color swatches (Amber `#F0A860`, Blue, Emerald, Rose, White), 4 vs. 5 column grid, Show/Hide labels, Reset Hidden Apps, and **Set as Default Launcher** (`RoleManager.ROLE_HOME` / `ACTION_HOME_SETTINGS`).
## Build & Install (3 Simple Options)
### Option 1: Zero-Local-Setup APK via GitHub Actions
1. Push the project to `main` or `master`, with `settings.gradle.kts`, `app/`, and `.github/` at the repository root.
2. Open the **Actions** tab — the `Build Debug APK` workflow runs automatically with Gradle 8.9 and JDK 17 (no local Android SDK or `gradlew` jar required).
3. While signed in to GitHub, open the successful run on your phone and tap **Download app-debug.apk** in the summary or **app-debug.apk** under Artifacts. Open the downloaded file to install it.
### Option 2: Android Studio
1. Open the unzipped `AmberOSLauncher` folder in Android Studio (Ladybug or newer).
2. Let Gradle sync, connect your Samsung Galaxy with USB Debugging enabled (or select an emulator), and click **Run** — or choose **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
### Option 3: Set as Default Home App on Your Samsung Galaxy
1. Open **Settings → Apps → Choose default apps → Home app**.
2. Select **AmberOS Launcher**.
3. You can also tap the **Set as Default Launcher** button directly inside AmberOS Launcher's **Settings** sheet.
