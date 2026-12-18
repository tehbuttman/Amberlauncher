package com.amberos.launcher.ui

import android.appwidget.AppWidgetProviderInfo
import android.os.Build
import android.os.Bundle
import android.util.SizeF
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.amberos.launcher.data.HomeWidgets
import com.amberos.launcher.ui.theme.AmberColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetPicker(widgets: HomeWidgets, onClose: () -> Unit) {
    val context = LocalContext.current
    val providers by produceState<List<Pair<AppWidgetProviderInfo, String>>?>(null, widgets) {
        value = withContext(Dispatchers.IO) {
            widgets.manager.installedProviders.filter {
                it.widgetCategory and AppWidgetProviderInfo.WIDGET_CATEGORY_HOME_SCREEN != 0
            }.map { it to it.loadLabel(context.packageManager).toString() }.sortedBy { it.second.lowercase() }
        }
    }
    var query by remember { mutableStateOf("") }
    ModalBottomSheet(onDismissRequest = onClose, containerColor = Color(0xFF171619),
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().fillMaxHeight(.82f).padding(horizontal = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Add a widget", Modifier.weight(1f), style = MaterialTheme.typography.headlineMedium)
                IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, "Close") }
            }
            OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth().padding(vertical = 10.dp),
                singleLine = true, placeholder = { Text("Find widgets") }, shape = RoundedCornerShape(18.dp))
            val matches = providers.orEmpty().filter { it.second.contains(query, true) || it.first.provider.packageName.contains(query, true) }
            if (providers == null) CircularProgressIndicator(Modifier.padding(20.dp))
            else if (matches.isEmpty()) Text("No matching widgets", Modifier.padding(vertical = 18.dp))
            LazyColumn(contentPadding = PaddingValues(bottom = 28.dp)) {
                items(matches) { (info, title) ->
                    val appLabel = remember(info) {
                        val pm = context.packageManager
                        runCatching { pm.getApplicationInfo(info.provider.packageName, 0).loadLabel(pm).toString() }
                            .getOrDefault(info.provider.packageName)
                    }
                    ListItem(headlineContent = { Text(title) }, supportingContent = { Text(appLabel) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.clickable { onClose(); widgets.add(info) })
                    HorizontalDivider(color = AmberColors.HairlineBorder)
                }
            }
        }
    }
}

@Composable
fun HostedWidget(widgets: HomeWidgets, id: Int) {
    val info = widgets.manager.getAppWidgetInfo(id)
    val density = LocalDensity.current
    val suggested = with(density) { (info?.minHeight ?: 0).toDp().value.toInt() }
    var height by remember(id) { mutableIntStateOf(widgets.height(id, suggested)) }
    var menu by remember { mutableStateOf(false) }
    val context = LocalContext.current
    Surface(shape = RoundedCornerShape(24.dp), color = Color(0xDB181719),
        border = BorderStroke(1.dp, AmberColors.HairlineBorder)) {
        Column {
            Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(info?.loadLabel(context.packageManager)?.toString() ?: "Widget unavailable",
                    Modifier.weight(1f), style = MaterialTheme.typography.labelMedium)
                Box {
                    IconButton(onClick = { menu = true }) { Icon(Icons.Rounded.MoreVert, "Widget options") }
                    DropdownMenu(menu, { menu = false }) {
                        listOf(116 to "Compact", 200 to "Medium", 300 to "Tall").forEach { (size, label) ->
                            DropdownMenuItem(text = { Text(label) }, onClick = { height = size; widgets.resize(id, size); menu = false })
                        }
                        DropdownMenuItem(text = { Text("Remove widget") }, onClick = { menu = false; widgets.remove(id) })
                    }
                }
            }
            if (info != null) BoxWithConstraints(Modifier.fillMaxWidth().height(height.dp)) {
                val widthDp = maxWidth.value.toInt().coerceAtLeast(1)
                val provider = info.provider
                key(id, provider) {
                    AndroidView(factory = { widgets.host.createView(it, id, info) }, modifier = Modifier.fillMaxSize(),
                        update = { view ->
                            val padX = with(density) { (view.paddingLeft + view.paddingRight).toDp().value }
                            val padY = with(density) { (view.paddingTop + view.paddingBottom).toDp().value }
                            if (Build.VERSION.SDK_INT >= 31) {
                                view.updateAppWidgetSize(Bundle(), listOf(SizeF((widthDp - padX).coerceAtLeast(1f), (height - padY).coerceAtLeast(1f))))
                            } else {
                                @Suppress("DEPRECATION")
                                view.updateAppWidgetSize(Bundle(), widthDp, height, widthDp, height)
                            }
                        })
                }
            }
        }
    }
}
