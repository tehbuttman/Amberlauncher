package com.amberos.launcher.ui

import android.content.pm.LauncherApps
import android.content.pm.ShortcutInfo
import android.os.Process
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.amberos.launcher.data.AppEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
internal fun AppShortcuts(app: AppEntry, close: () -> Unit) {
    val context = LocalContext.current
    val launcher = remember { context.getSystemService(LauncherApps::class.java) } ?: return
    val shortcuts by produceState<List<ShortcutInfo>>(emptyList(), app.id) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                if (!launcher.hasShortcutHostPermission()) return@runCatching emptyList()
                val query = LauncherApps.ShortcutQuery().setPackage(app.packageName)
                    .setActivity(app.component)
                    .setQueryFlags(LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC)
                launcher.getShortcuts(query, Process.myUserHandle()).orEmpty()
                    .filter { it.isEnabled }.sortedBy { it.rank }.take(4)
            }.getOrDefault(emptyList())
        }
    }
    shortcuts.forEach { shortcut ->
        DropdownMenuItem(text = { Text(shortcut.shortLabel?.toString().orEmpty()) },
            leadingIcon = { Icon(Icons.Rounded.ArrowForward, null) }, onClick = {
                close()
                if (runCatching { launcher.startShortcut(shortcut, null, null) }.isFailure)
                    Toast.makeText(context, "Shortcut unavailable.", Toast.LENGTH_SHORT).show()
            })
    }
    if (shortcuts.isNotEmpty()) HorizontalDivider()
}
