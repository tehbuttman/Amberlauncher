# AmberOS Launcher

AmberOS 2 is a native Android home launcher with a four-app dock, a searchable App Library, and four original wallpapers including a solid-black OLED option.

## Using the home screen

- Swipe between Today, Home, and Library or tap the tabs. Today holds quick notes, battery status, a media shortcut, and a fitness check-in.
- Tap **+** by the clock to add an installed Android widget. Android may ask for permission or open the widget's setup screen. Use the widget menu to resize or remove it.
- Tap **Search** or pull down on the left half of the clock header. Find apps, calculate expressions, revisit recently opened apps, or jump to device settings.
- Pull down on the right half of the header or tap the controls icon. Change media volume and launcher brightness, toggle the torch, or open Android connectivity and sound panels.
- Open **Library** to browse category folders. Long-press an app to pin it to the dock, hide it, open app info, or use shortcuts the app supplies while AmberOS is the default home.
- Tap the palette beside Search to change the wallpaper, accent, column count, or icon labels.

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
