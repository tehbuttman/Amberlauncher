package com.amberos.launcher.data

import android.app.Activity
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class HomeWidgets(private val activity: Activity, savedState: Bundle?) {
    val host = AppWidgetHost(activity, 1200)
    val manager: AppWidgetManager = AppWidgetManager.getInstance(activity)
    private val prefs = activity.getSharedPreferences("home_widgets", Activity.MODE_PRIVATE)
    var ids by mutableStateOf(prefs.getString("order", "").orEmpty().split(',').mapNotNull { it.toIntOrNull() }.distinct())
        private set
    private var pending = savedState?.getInt("pendingWidget", -1) ?: -1

    init {
        val owned = host.appWidgetIds.toSet()
        saveOrder(ids.filter { it in owned })
        (owned - ids.toSet() - pending).forEach(host::deleteAppWidgetId)
    }

    fun saveState(out: Bundle) = out.putInt("pendingWidget", pending)

    private fun saveOrder(updated: List<Int>) {
        ids = updated
        prefs.edit().putString("order", updated.joinToString(",")).apply()
    }

    fun add(info: AppWidgetProviderInfo) {
        if (pending != -1) return
        pending = host.allocateAppWidgetId()
        try {
            if (manager.bindAppWidgetIdIfAllowed(pending, info.profile, info.provider, null)) {
                configure()
            } else {
                val intent = Intent(AppWidgetManager.ACTION_APPWIDGET_BIND)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pending)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, info.provider)
                    .putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER_PROFILE, info.profile)
                activity.startActivityForResult(intent, BIND)
            }
        } catch (_: RuntimeException) {
            failed()
        }
    }

    private fun configure() {
        val info = manager.getAppWidgetInfo(pending) ?: return failed()
        if (info.configure == null) finish() else {
            try {
                host.startAppWidgetConfigureActivityForResult(activity, pending, 0, CONFIGURE, null)
            } catch (_: Exception) {
                failed()
            }
        }
    }

    fun result(request: Int, result: Int): Boolean {
        if (request != BIND && request != CONFIGURE) return false
        if (pending != -1) {
            if (result != Activity.RESULT_OK) cancel()
            else if (request == BIND) configure() else finish()
        }
        return true
    }

    private fun finish() {
        saveOrder((ids + pending).distinct())
        pending = -1
    }

    private fun cancel() {
        if (pending != -1) host.deleteAppWidgetId(pending)
        pending = -1
    }

    private fun failed() {
        cancel()
        Toast.makeText(activity, "This widget could not be added.", Toast.LENGTH_SHORT).show()
    }

    fun remove(id: Int) {
        saveOrder(ids - id)
        host.deleteAppWidgetId(id)
        prefs.edit().remove("height_$id").apply()
    }

    fun height(id: Int, suggested: Int) = prefs.getInt("height_$id", suggested.coerceIn(116, 300))
    fun resize(id: Int, height: Int) = prefs.edit().putInt("height_$id", height).apply()

    private companion object {
        const val BIND = 4171
        const val CONFIGURE = 4172
    }
}
