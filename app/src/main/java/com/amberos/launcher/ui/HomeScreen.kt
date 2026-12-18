package com.amberos.launcher.ui
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amberos.launcher.data.AppEntry
import com.amberos.launcher.data.LauncherState
import com.amberos.launcher.ui.theme.AmberColors
import kotlinx.coroutines.delay
import java.text.DecimalFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AmberHomePager(
    pagerState: PagerState,
    allApps: List<AppEntry>,
    dockApps: List<AppEntry>,
    state: LauncherState,
    onLaunchApp: (AppEntry) -> Unit,
    onOpenAppInfo: (AppEntry) -> Unit,
    onUninstallApp: (AppEntry) -> Unit,
    onPinToDock: (AppEntry) -> Unit,
    onHideApp: (AppEntry) -> Unit,
    onSaveQuickNote: (String) -> Unit,
    onTogglePfCheckIn: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val visibleApps = remember(allApps, state.hiddenPackages) {
        allApps.filter { it.packageName !in state.hiddenPackages }
    }
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(15_000L)
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AmberColors.OledBlack)
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (dragAmount > 34f) {
                        onOpenControlCenter()
                    }
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f)
            ) { page ->
                when (page) {
                    0 -> TodayViewPage(
                        now = now,
                        state = state,
                        allApps = visibleApps,
                        onSaveQuickNote = onSaveQuickNote,
                        onTogglePfCheckIn = onTogglePfCheckIn,
                        onLaunchApp = onLaunchApp,
                        onOpenControlCenter = onOpenControlCenter,
                        onOpenSettings = onOpenSettings
                    )
                    1 -> HomeGridPage(
                        now = now,
                        visibleApps = visibleApps,
                        dockApps = dockApps,
                        gridColumns = state.gridColumns,
                        showLabels = state.showLabels,
                        onLaunchApp = onLaunchApp,
                        onOpenAppInfo = onOpenAppInfo,
                        onUninstallApp = onUninstallApp,
                        onPinToDock = onPinToDock,
                        onHideApp = onHideApp,
                        onOpenControlCenter = onOpenControlCenter,
                        onOpenSettings = onOpenSettings
                    )
                    else -> AppLibraryPage(
                        visibleApps = visibleApps,
                        onLaunchApp = onLaunchApp,
                        onOpenAppInfo = onOpenAppInfo,
                        onUninstallApp = onUninstallApp,
                        onPinToDock = onPinToDock,
                        onHideApp = onHideApp,
                        onOpenSettings = onOpenSettings
                    )
                }
            }
            // Minimal iOS-style page indicator dots
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp, top = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(3) { index ->
                    val selected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(width = if (selected) 18.dp else 6.dp, height = 6.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected) MaterialTheme.colorScheme.primary
                                else Color.White.copy(alpha = 0.24f)
                            )
                    )
                }
            }
        }
    }
}
// ---------------------------------------------------------------------------
// PAGE 0: TODAY VIEW
// ---------------------------------------------------------------------------
@Composable
private fun TodayViewPage(
    now: LocalDateTime,
    state: LauncherState,
    allApps: List<AppEntry>,
    onSaveQuickNote: (String) -> Unit,
    onTogglePfCheckIn: () -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val accent = MaterialTheme.colorScheme.primary
    val battery = remember(now) { readBatteryStatus(context) }
    val timeText = remember(now) { now.format(DateTimeFormatter.ofPattern("h:mm")) }
    val amPmText = remember(now) { now.format(DateTimeFormatter.ofPattern("a")) }
    val dateText = remember(now) { now.format(DateTimeFormatter.ofPattern("EEEE, MMMM d")) }
    var noteText by remember(state.quickNote) { mutableStateOf(state.quickNote) }
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top header bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TODAY",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    letterSpacing = 1.6.sp
                )
                Row {
                    IconButton(onClick = onOpenControlCenter, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Control Center",
                            tint = AmberColors.TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(onClick = onOpenSettings, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = "Settings",
                            tint = AmberColors.TextSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
        // Live Clock / Date Widget
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = AmberColors.FrostedSurface,
                border = BorderStroke(0.5.dp, AmberColors.HairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.displayLarge
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = amPmText,
                            style = MaterialTheme.typography.titleLarge,
                            color = accent,
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.titleMedium,
                        color = AmberColors.TextSecondary
                    )
                }
            }
        }
        // Battery & Media Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Real Battery Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = AmberColors.FrostedSurface,
                    border = BorderStroke(0.5.dp, AmberColors.HairlineBorder),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = if (battery.isCharging) {
                                    Icons.Rounded.BatteryChargingFull
                                } else {
                                    Icons.Rounded.BatteryStd
                                },
                                contentDescription = "Battery",
                                tint = if (battery.isCharging) AmberColors.Success else accent,
                                modifier = Modifier.size(22.dp)
                            )
                            Text(
                                text = if (battery.isCharging) "Charging" else "Battery",
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberColors.TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "${battery.levelPercent}%",
                            style = MaterialTheme.typography.displayMedium
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LinearProgressIndicator(
                            progress = { (battery.levelPercent / 100f).coerceIn(0f, 1f) },
                            color = if (battery.isCharging) AmberColors.Success else accent,
                            trackColor = Color.White.copy(alpha = 0.12f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                        )
                    }
                }
                // Media Now Playing Shortcut Card
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = AmberColors.FrostedSurface,
                    border = BorderStroke(0.5.dp, AmberColors.HairlineBorder),
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            val mediaApp = allApps.firstOrNull { app ->
                                val key = "${app.label.lowercase()} ${app.packageName.lowercase()}"
                                key.contains("spotify") || key.contains("music") || key.contains("youtube")
                            }
                            if (mediaApp != null) {
                                onLaunchApp(mediaApp)
                            } else {
                                try {
                                    context.startActivity(
                                        Intent(Intent.ACTION_MAIN).apply {
                                            addCategory(Intent.CATEGORY_APP_MUSIC)
                                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        }
                                    )
                                } catch (_: Exception) {
                                }
                            }
                        }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = "Media",
                                tint = accent,
                                modifier = Modifier.size(22.dp)
                            )
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Open Music",
                                tint = AmberColors.TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Now Playing",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Tap to open music",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberColors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }
        }
        // Planet Fitness Streak Check-Off Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = if (state.checkedInToday) accent.copy(alpha = 0.16f) else AmberColors.FrostedSurface,
                border = BorderStroke(
                    0.5.dp,
                    if (state.checkedInToday) accent.copy(alpha = 0.65f) else AmberColors.HairlineBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onTogglePfCheckIn)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(accent.copy(alpha = 0.18f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FitnessCenter,
                                contentDescription = "Planet Fitness",
                                tint = accent,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "Planet Fitness Streak",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = if (state.checkedInToday) {
                                    "Checked in today · ${state.pfStreakCount} day streak"
                                } else {
                                    "${state.pfStreakCount} day streak · Tap to check in"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (state.checkedInToday) accent else AmberColors.TextSecondary
                            )
                        }
                    }
                    Icon(
                        imageVector = if (state.checkedInToday) {
                            Icons.Rounded.CheckCircle
                        } else {
                            Icons.Rounded.RadioButtonUnchecked
                        },
                        contentDescription = "Toggle check-in",
                        tint = if (state.checkedInToday) accent else AmberColors.TextSecondary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
        // Quick Tasks / Notes Card
        item {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = AmberColors.FrostedSurface,
                border = BorderStroke(0.5.dp, AmberColors.HairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = "Quick Note",
                            tint = accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Quick Note",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    BasicTextField(
                        value = noteText,
                        onValueChange = { updated ->
                            noteText = updated
                            onSaveQuickNote(updated)
                        },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = AmberColors.TextPrimary,
                            lineHeight = 20.sp
                        ),
                        cursorBrush = SolidColor(accent),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(82.dp)
                    )
                }
            }
        }
    }
}
// ---------------------------------------------------------------------------
// PAGE 1: HOME SCREEN
// ---------------------------------------------------------------------------
@Composable
private fun HomeGridPage(
    now: LocalDateTime,
    visibleApps: List<AppEntry>,
    dockApps: List<AppEntry>,
    gridColumns: Int,
    showLabels: Boolean,
    onLaunchApp: (AppEntry) -> Unit,
    onOpenAppInfo: (AppEntry) -> Unit,
    onUninstallApp: (AppEntry) -> Unit,
    onPinToDock: (AppEntry) -> Unit,
    onHideApp: (AppEntry) -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    var searchQuery by remember { mutableStateOf("") }
    val timeText = remember(now) { now.format(DateTimeFormatter.ofPattern("h:mm")) }
    val dateText = remember(now) { now.format(DateTimeFormatter.ofPattern("EEE, MMM d")) }
    val dockIds = remember(dockApps) { dockApps.map { it.id }.toSet() }
    val mathResult = remember(searchQuery) { evaluateMathExpression(searchQuery) }
    val gridApps = remember(visibleApps, dockIds, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            visibleApps.filter { it.id !in dockIds }
        } else {
            visibleApps.filter {
                it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q)
            }
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp)
    ) {
        // At-a-Glance Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp, bottom = 12.dp, start = 4.dp, end = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = timeText,
                    style = MaterialTheme.typography.displayMedium
                )
                Text(
                    text = dateText,
                    style = MaterialTheme.typography.labelMedium,
                    color = accent
                )
            }
            Row {
                IconButton(onClick = onOpenControlCenter, modifier = Modifier.size(38.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Control Center",
                        tint = AmberColors.TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onOpenSettings, modifier = Modifier.size(38.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = "Settings",
                        tint = AmberColors.TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        // Instant math evaluator result chip
        if (mathResult != null) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = accent.copy(alpha = 0.16f),
                border = BorderStroke(0.5.dp, accent.copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Calculate,
                            contentDescription = "Calculator result",
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = searchQuery.trim(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = AmberColors.TextSecondary
                        )
                    }
                    Text(
                        text = "= $mathResult",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = accent
                    )
                }
            }
        }
        // App Icon Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(gridColumns),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(top = 6.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(gridApps, key = { it.id }) { app ->
                AppIconCell(
                    app = app,
                    showLabel = showLabels,
                    iconSize = if (gridColumns == 5) 48.dp else 56.dp,
                    onClick = { onLaunchApp(app) },
                    onPinToDock = { onPinToDock(app) },
                    onAppInfo = { onOpenAppInfo(app) },
                    onUninstall = { onUninstallApp(app) },
                    onHide = { onHideApp(app) }
                )
            }
        }
        // Floating Search Pill
        Surface(
            shape = RoundedCornerShape(99.dp),
            color = AmberColors.FrostedSurface,
            border = BorderStroke(0.5.dp, AmberColors.HairlineBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Search apps or calc (e.g. 24*7)…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AmberColors.TextTertiary
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = AmberColors.TextPrimary
                        ),
                        cursorBrush = SolidColor(accent),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        tint = AmberColors.TextSecondary,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { searchQuery = "" }
                    )
                }
            }
        }
        // 4-Icon Frosted Dock
        Surface(
            shape = RoundedCornerShape(30.dp),
            color = AmberColors.FrostedSurface,
            border = BorderStroke(0.5.dp, AmberColors.HairlineBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                dockApps.take(4).forEach { app ->
                    AppIconCell(
                        app = app,
                        showLabel = false,
                        iconSize = 54.dp,
                        onClick = { onLaunchApp(app) },
                        onPinToDock = { onPinToDock(app) },
                        onAppInfo = { onOpenAppInfo(app) },
                        onUninstall = { onUninstallApp(app) },
                        onHide = { onHideApp(app) }
                    )
                }
            }
        }
    }
}
// ---------------------------------------------------------------------------
// PAGE 2: APP LIBRARY
// ---------------------------------------------------------------------------
@Composable
private fun AppLibraryPage(
    visibleApps: List<AppEntry>,
    onLaunchApp: (AppEntry) -> Unit,
    onOpenAppInfo: (AppEntry) -> Unit,
    onUninstallApp: (AppEntry) -> Unit,
    onPinToDock: (AppEntry) -> Unit,
    onHideApp: (AppEntry) -> Unit,
    onOpenSettings: () -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    var query by remember { mutableStateOf("") }
    val grouped = remember(visibleApps, query) {
        val q = query.trim().lowercase()
        val filtered = if (q.isEmpty()) visibleApps else {
            visibleApps.filter {
                it.label.lowercase().contains(q) ||
                    it.category.lowercase().contains(q) ||
                    it.packageName.lowercase().contains(q)
            }
        }
        filtered.groupBy { it.category }.toSortedMap()
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "App Library",
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "${visibleApps.size} installed apps",
                    style = MaterialTheme.typography.labelSmall,
                    color = AmberColors.TextSecondary
                )
            }
            IconButton(onClick = onOpenSettings) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = "Settings",
                    tint = AmberColors.TextSecondary
                )
            }
        }
        // Library Search Bar
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = AmberColors.FrostedSurface,
            border = BorderStroke(0.5.dp, AmberColors.HairlineBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search App Library",
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = "App Library",
                            style = MaterialTheme.typography.bodyMedium,
                            color = AmberColors.TextTertiary
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = AmberColors.TextPrimary
                        ),
                        cursorBrush = SolidColor(accent),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (query.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear",
                        tint = AmberColors.TextSecondary,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { query = "" }
                    )
                }
            }
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            grouped.forEach { (category, appsInCategory) ->
                item(key = "header_$category") {
                    Text(
                        text = category.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = accent,
                        letterSpacing = 1.2.sp,
                        modifier = Modifier.padding(start = 6.dp, top = 6.dp)
                    )
                }
                item(key = "card_$category") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = AmberColors.FrostedSurface,
                        border = BorderStroke(0.5.dp, AmberColors.HairlineBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            appsInCategory.chunked(4).forEach { rowApps ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.Start
                                ) {
                                    rowApps.forEach { app ->
                                        Box(
                                            modifier = Modifier.weight(1f),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            AppIconCell(
                                                app = app,
                                                showLabel = true,
                                                iconSize = 52.dp,
                                                onClick = { onLaunchApp(app) },
                                                onPinToDock = { onPinToDock(app) },
                                                onAppInfo = { onOpenAppInfo(app) },
                                                onUninstall = { onUninstallApp(app) },
                                                onHide = { onHideApp(app) }
                                            )
                                        }
                                    }
                                    repeat(4 - rowApps.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
// ---------------------------------------------------------------------------
// SHARED APP ICON CELL + LONG-PRESS MENU
// ---------------------------------------------------------------------------
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppIconCell(
    app: AppEntry,
    showLabel: Boolean,
    iconSize: Dp,
    onClick: () -> Unit,
    onPinToDock: () -> Unit,
    onAppInfo: () -> Unit,
    onUninstall: () -> Unit,
    onHide: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    Box(contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = { menuExpanded = true }
                )
                .padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            if (app.icon != null) {
                Image(
                    bitmap = app.icon,
                    contentDescription = app.label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(iconSize)
                        .clip(RoundedCornerShape(15.dp))
                )
            } else {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(iconSize)
                        .clip(RoundedCornerShape(15.dp))
                        .background(AmberColors.FrostedElevated)
                ) {
                    Text(
                        text = app.label.take(1).uppercase(),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            if (showLabel) {
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = AmberColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(iconSize + 18.dp)
                )
            }
        }
        DropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            containerColor = Color(0xFF1A1A1E)
        ) {
            DropdownMenuItem(
                text = { Text("Pin to Dock", color = AmberColors.TextPrimary) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.PushPin,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                onClick = {
                    menuExpanded = false
                    onPinToDock()
                }
            )
            DropdownMenuItem(
                text = { Text("App Info", color = AmberColors.TextPrimary) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = AmberColors.TextSecondary
                    )
                },
                onClick = {
                    menuExpanded = false
                    onAppInfo()
                }
            )
            DropdownMenuItem(
                text = { Text("Hide", color = AmberColors.TextPrimary) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.VisibilityOff,
                        contentDescription = null,
                        tint = AmberColors.TextSecondary
                    )
                },
                onClick = {
                    menuExpanded = false
                    onHide()
                }
            )
            DropdownMenuItem(
                text = { Text("Uninstall", color = AmberColors.Destructive) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = null,
                        tint = AmberColors.Destructive
                    )
                },
                onClick = {
                    menuExpanded = false
                    onUninstall()
                }
            )
        }
    }
}
// ---------------------------------------------------------------------------
// REAL BATTERY READER & SAFE MATH EVALUATOR
// ---------------------------------------------------------------------------
private data class BatteryStatus(val levelPercent: Int, val isCharging: Boolean)
private fun readBatteryStatus(context: Context): BatteryStatus {
    val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
    val percent = if (level >= 0 && scale > 0) ((level * 100f) / scale).toInt() else 0
    val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
        status == BatteryManager.BATTERY_STATUS_FULL
    return BatteryStatus(levelPercent = percent, isCharging = charging)
}
/**
 * Lightweight recursive-descent arithmetic evaluator supporting +, -, *, /, parentheses, and decimals.
 */
private fun evaluateMathExpression(raw: String): String? {
    val expr = raw.replace(" ", "").replace("×", "*").replace("÷", "/")
    if (expr.length < 3) return null
    if (!expr.any { it == '+' || it == '-' || it == '*' || it == '/' }) return null
    if (!expr.all { it.isDigit() || it in "+-*/.()" }) return null
    return try {
        val value = SimpleMathParser(expr).parse()
        if (value.isNaN() || value.isInfinite()) return null
        val df = DecimalFormat("#.######")
        df.format(value)
    } catch (_: Exception) {
        null
    }
}
private class SimpleMathParser(private val input: String) {
    private var pos = 0
    fun parse(): Double {
        val result = parseExpression()
        if (pos < input.length) throw IllegalArgumentException("Unexpected character")
        return result
    }
    private fun parseExpression(): Double {
        var result = parseTerm()
        while (pos < input.length) {
            when (input[pos]) {
                '+' -> {
                    pos++
                    result += parseTerm()
                }
                '-' -> {
                    pos++
                    result -= parseTerm()
                }
                else -> return result
            }
        }
        return result
    }
    private fun parseTerm(): Double {
        var result = parseFactor()
        while (pos < input.length) {
            when (input[pos]) {
                '*' -> {
                    pos++
                    result *= parseFactor()
                }
                '/' -> {
                    pos++
                    val divisor = parseFactor()
                    if (divisor == 0.0) throw ArithmeticException("Division by zero")
                    result /= divisor
                }
                else -> return result
            }
        }
        return result
    }
    private fun parseFactor(): Double {
        if (pos >= input.length) throw IllegalArgumentException("Unexpected end")
        if (input[pos] == '+') {
            pos++
            return parseFactor()
        }
        if (input[pos] == '-') {
            pos++
            return -parseFactor()
        }
        if (input[pos] == '(') {
            pos++
            val inner = parseExpression()
            if (pos >= input.length || input[pos] != ')') {
                throw IllegalArgumentException("Missing closing parenthesis")
            }
            pos++
            return inner
        }
        val start = pos
        while (pos < input.length && (input[pos].isDigit() || input[pos] == '.')) {
            pos++
        }
        if (start == pos) throw IllegalArgumentException("Expected number")
        return input.substring(start, pos).toDouble()
    }
}
