package com.amberos.launcher
import android.app.role.RoleManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import com.amberos.launcher.data.HomeWidgets
import com.amberos.launcher.ui.LauncherSearch
import com.amberos.launcher.ui.WidgetPicker
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.amberos.launcher.data.AppEntry
import com.amberos.launcher.data.AppRepository
import com.amberos.launcher.data.LauncherPrefs
import com.amberos.launcher.ui.AmberHomePager
import com.amberos.launcher.ui.QuickOverlay
import com.amberos.launcher.ui.SettingsSheet
import com.amberos.launcher.ui.theme.AmberOSTheme
import kotlinx.coroutines.launch
class MainActivity : ComponentActivity() {
    private lateinit var appRepository: AppRepository
    private lateinit var widgets: HomeWidgets
    private lateinit var launcherPrefs: LauncherPrefs
    private var homePressSignal by mutableIntStateOf(0)
    @OptIn(ExperimentalFoundationApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        widgets = HomeWidgets(this, savedInstanceState)
        appRepository = AppRepository(this)
        launcherPrefs = LauncherPrefs(this)
        setContent {
            var launcherState by remember { mutableStateOf(launcherPrefs.loadState()) }
            var allApps by remember { mutableStateOf<List<AppEntry>>(emptyList()) }
            var showControlCenter by remember { mutableStateOf(false) }
            var showSearch by remember { mutableStateOf(false) }
            var showWidgets by remember { mutableStateOf(false) }
            var showSettings by remember { mutableStateOf(false) }
            var reloadTrigger by remember { mutableIntStateOf(0) }
            val pagerState = rememberPagerState(initialPage = 1, pageCount = { 3 })
            val scope = rememberCoroutineScope()
            val roleRequestLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.StartActivityForResult()
            ) {
                // Returning from role picker — no extra state required
            }
            // Refresh installed apps on startup and whenever packages change
            LaunchedEffect(reloadTrigger) {
                allApps = appRepository.loadApps()
            }
            // Listen for app install / uninstall / update events
            DisposableEffect(Unit) {
                val receiver = object : BroadcastReceiver() {
                    override fun onReceive(context: Context?, intent: Intent?) {
                        reloadTrigger++
                    }
                }
                val filter = IntentFilter().apply {
                    addAction(Intent.ACTION_PACKAGE_ADDED)
                    addAction(Intent.ACTION_PACKAGE_REMOVED)
                    addAction(Intent.ACTION_PACKAGE_CHANGED)
                    addDataScheme("package")
                }
                ContextCompat.registerReceiver(
                    this@MainActivity,
                    receiver,
                    filter,
                    ContextCompat.RECEIVER_NOT_EXPORTED
                )
                onDispose {
                    unregisterReceiver(receiver)
                }
            }
            // Pressing Home button while already in launcher smoothly returns to Page 1
            LaunchedEffect(homePressSignal) {
                if (homePressSignal > 0) {
                    showControlCenter = false
                    showSettings = false
                    showSearch = false
                    showWidgets = false
                    if (pagerState.currentPage != 1) {
                        pagerState.animateScrollToPage(1)
                    }
                }
            }
            val dockApps = remember(allApps, launcherState.pinnedDockPackages, launcherState.hiddenPackages) {
                val visible = allApps.filter { it.packageName !in launcherState.hiddenPackages }
                appRepository.resolveDefaultDockApps(visible, launcherState.pinnedDockPackages)
            }
            val openApp: (AppEntry) -> Unit = { app ->
                if (appRepository.launchApp(app)) {
                    launcherState = launcherState.copy(recentApps = launcherPrefs.recordLaunch(app.id))
                    showSearch = false
                } else {
                    Toast.makeText(this, "This app is no longer available.", Toast.LENGTH_SHORT).show()
                    reloadTrigger++
                }
            }
            BackHandler(enabled = showControlCenter || pagerState.currentPage != 1) {
                if (showControlCenter) showControlCenter = false
                else scope.launch { pagerState.animateScrollToPage(1) }
            }
            AmberOSTheme(accentPreset = launcherState.accentPreset) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AmberHomePager(
                        pagerState = pagerState,
                        widgets = widgets,
                        onAddWidget = { showWidgets = true },
                        onSearch = { showSearch = true },
                        allApps = allApps,
                        dockApps = dockApps,
                        state = launcherState,
                        onLaunchApp = openApp,
                        onOpenAppInfo = { app -> appRepository.openAppInfo(app.packageName) },
                        onUninstallApp = { app -> appRepository.uninstallApp(app.packageName) },
                        onPinToDock = { app ->
                            val updatedDock = launcherPrefs.pinToDock(
                                app,
                                launcherState.pinnedDockPackages
                            )
                            launcherState = launcherState.copy(pinnedDockPackages = updatedDock)
                        },
                        onHideApp = { app ->
                            val updatedHidden = launcherPrefs.hideApp(app.packageName)
                            launcherState = launcherState.copy(hiddenPackages = updatedHidden)
                        },
                        onSaveQuickNote = { note ->
                            launcherPrefs.setQuickNote(note)
                            launcherState = launcherState.copy(quickNote = note)
                        },
                        onTogglePfCheckIn = {
                            val (newStreak, newDate) = launcherPrefs.togglePlanetFitnessCheckIn()
                            launcherState = launcherState.copy(
                                pfStreakCount = newStreak,
                                pfLastCheckInDate = newDate
                            )
                        },
                        onOpenControlCenter = { showControlCenter = true },
                        onOpenSettings = { showSettings = true }
                    )
                    QuickOverlay(
                        visible = showControlCenter,
                        onDismiss = { showControlCenter = false },
                        onOpenSettings = { showSettings = true }
                    )
                    if (showWidgets) WidgetPicker(widgets) { showWidgets = false }
                    if (showSearch) LauncherSearch(
                        allApps.filter { it.packageName !in launcherState.hiddenPackages },
                        launcherState.recentApps, openApp
                    ) { showSearch = false }
                    if (showSettings) {
                        SettingsSheet(
                            state = launcherState,
                            onWallpaper = { choice ->
                                launcherPrefs.setWallpaper(choice)
                                launcherState = launcherState.copy(wallpaper = choice)
                            },
                            onSelectAccent = { preset ->
                                launcherPrefs.setAccent(preset)
                                launcherState = launcherState.copy(accentPreset = preset)
                            },
                            onSelectGridColumns = { cols ->
                                launcherPrefs.setGridColumns(cols)
                                launcherState = launcherState.copy(gridColumns = cols)
                            },
                            onToggleShowLabels = { show ->
                                launcherPrefs.setShowLabels(show)
                                launcherState = launcherState.copy(showLabels = show)
                            },
                            onResetHiddenApps = {
                                val cleared = launcherPrefs.resetHiddenApps()
                                launcherState = launcherState.copy(hiddenPackages = cleared)
                            },
                            onRequestDefaultLauncher = {
                                showSettings = false
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                    val roleManager = getSystemService(RoleManager::class.java)
                                    if (roleManager != null &&
                                        roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
                                        !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
                                    ) {
                                        roleRequestLauncher.launch(
                                            roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
                                        )
                                    } else {
                                        startActivity(
                                            Intent(Settings.ACTION_HOME_SETTINGS)
                                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        )
                                    }
                                } else {
                                    startActivity(
                                        Intent(Settings.ACTION_HOME_SETTINGS)
                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                }
                            },
                            onDismiss = {
                                showSettings = false
                                scope.launch {
                                    if (pagerState.currentPage != 1) {
                                        pagerState.animateScrollToPage(1)
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
    override fun onStart() {
        super.onStart()
        widgets.host.startListening()
    }

    override fun onStop() {
        widgets.host.stopListening()
        super.onStop()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        widgets.saveState(outState)
    }

    @Deprecated("Used by the Android widget configuration flow")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        if (!widgets.result(requestCode, resultCode)) super.onActivityResult(requestCode, resultCode, data)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) {
            homePressSignal++
        }
    }
}
