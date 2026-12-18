package com.amberos.launcher.ui

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.provider.MediaStore
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.amberos.launcher.data.AppEntry

internal data class DeviceAction(val name: String, val icon: ImageVector, val terms: String, val intent: () -> Intent)

internal val calendarAction = DeviceAction("Calendar", Icons.Rounded.CalendarToday, "date events schedule") {
    Intent(Intent.ACTION_VIEW, CalendarContract.CONTENT_URI.buildUpon()
        .appendPath("time").appendPath(System.currentTimeMillis().toString()).build())
}
internal val clockAction = DeviceAction("Alarms", Icons.Rounded.Alarm, "clock wake timer") { Intent(AlarmClock.ACTION_SHOW_ALARMS) }
internal val batteryAction = DeviceAction("Battery saver", Icons.Rounded.BatteryStd, "power energy") { Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS) }
internal val deviceActions = listOf(calendarAction, clockAction,
    DeviceAction("Downloads", Icons.Rounded.Folder, "files documents") { Intent(DownloadManager.ACTION_VIEW_DOWNLOADS) },
    DeviceAction("Camera", Icons.Rounded.CameraAlt, "photo video") { Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA) },
    DeviceAction("Wi-Fi", Icons.Rounded.Wifi, "internet network wireless") { Intent(Settings.ACTION_WIFI_SETTINGS) },
    DeviceAction("Bluetooth", Icons.Rounded.Bluetooth, "devices headphones") { Intent(Settings.ACTION_BLUETOOTH_SETTINGS) },
    DeviceAction("Do Not Disturb", Icons.Rounded.DoNotDisturbOn, "focus quiet silence notifications") { Intent(Settings.ACTION_ZEN_MODE_PRIORITY_SETTINGS) },
    batteryAction,
    DeviceAction("Storage", Icons.Rounded.Storage, "space disk memory") { Intent(Settings.ACTION_INTERNAL_STORAGE_SETTINGS) },
    DeviceAction("Android settings", Icons.Rounded.Settings, "system preferences") { Intent(Settings.ACTION_SETTINGS) }
)

internal fun openAction(context: Context, action: DeviceAction): Boolean = try {
    context.startActivity(action.intent())
    true
} catch (_: RuntimeException) {
    Toast.makeText(context, "${action.name} is unavailable on this device.", Toast.LENGTH_SHORT).show()
    false
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LauncherSearch(apps: List<AppEntry>, recent: List<String>, onApp: (AppEntry) -> Unit, onClose: () -> Unit) {
    val context = LocalContext.current
    var input by remember { mutableStateOf("") }
    val term = input.trim()
    val ordered = remember(apps, recent) {
        val byId = apps.associateBy { it.id }
        (recent.mapNotNull(byId::get) + apps).distinctBy { it.id }
    }
    val matches = remember(ordered, term) {
        if (term.isEmpty()) ordered.take(4)
        else ordered.filter { it.label.contains(term, true) || it.packageName.contains(term, true) }
            .sortedBy { !it.label.startsWith(term, true) }
    }
    val actions = remember(term) { deviceActions.filter { it.name.contains(term, true) || it.terms.contains(term, true) } }
    val result = remember(term) { if (term.length <= 200) evaluateMathExpression(term) else null }
    val focus = remember { FocusRequester() }
    ModalBottomSheet(onDismissRequest = onClose, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color(0xFF171619)) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(.86f).padding(horizontal = 18.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("Search", Modifier.weight(1f), style = MaterialTheme.typography.headlineMedium)
                IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, "Close search") }
            }
            OutlinedTextField(value = input, onValueChange = { input = it }, modifier = Modifier.fillMaxWidth().focusRequester(focus),
                singleLine = true, shape = RoundedCornerShape(20.dp), placeholder = { Text("Apps, settings, or a calculation") },
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    if (term.isNotBlank() && result == null) {
                        val first = matches.firstOrNull()
                        if (first != null) onApp(first)
                        else actions.firstOrNull()?.let { if (openAction(context, it)) onClose() }
                    }
                }))
            LaunchedEffect(Unit) { focus.requestFocus() }
            LazyColumn(contentPadding = PaddingValues(top = 10.dp, bottom = 30.dp)) {
                if (result != null) item { Text("= $result", Modifier.padding(14.dp), style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary) }
                if (matches.isNotEmpty()) item { SearchLabel(if (term.isEmpty() && recent.isNotEmpty()) "Recent & suggested" else "Apps") }
                items(matches, key = { it.id }) { app ->
                    SearchRow(app.label, { onApp(app) }) {
                        if (app.icon != null) Image(app.icon, null, Modifier.size(34.dp).clip(RoundedCornerShape(9.dp)))
                        else Icon(Icons.Rounded.Apps, null)
                    }
                }
                if (actions.isNotEmpty()) item { SearchLabel("Device shortcuts") }
                items(actions, key = { "action:" + it.name }) { action ->
                    SearchRow(action.name, { if (openAction(context, action)) onClose() }) {
                        Icon(action.icon, null, tint = MaterialTheme.colorScheme.primary)
                    }
                }
                if (matches.isEmpty() && actions.isEmpty() && result == null) item {
                    Text("No results for “$term”", Modifier.padding(16.dp))
                }
            }
        }
    }
}

@Composable
private fun SearchLabel(text: String) = Text(text, Modifier.padding(start = 8.dp, top = 12.dp, bottom = 5.dp),
    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)

@Composable
private fun SearchRow(title: String, click: () -> Unit, icon: @Composable () -> Unit) {
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(onClick = click)
        .heightIn(min = 48.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(38.dp), contentAlignment = Alignment.Center) { icon() }
        Text(title, Modifier.padding(start = 12.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
