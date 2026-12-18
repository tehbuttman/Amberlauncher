package com.amberos.launcher.data
import android.content.Context
import android.content.SharedPreferences
import java.time.LocalDate
enum class AccentPreset(val key: String, val label: String, val hex: Long) {
    AMBER("amber", "Amber", 0xFFF0A860),
    BLUE("blue", "Blue", 0xFF5CA8FF),
    EMERALD("emerald", "Emerald", 0xFF4CD69A),
    ROSE("rose", "Rose", 0xFFF4728A),
    WHITE("white", "White", 0xFFF5F5F7);
    companion object {
        fun fromKey(key: String?): AccentPreset {
            return entries.firstOrNull { it.key == key } ?: AMBER
        }
    }
}
data class LauncherState(
    val oledBlack: Boolean = true,
    val wallpaper: String = "DUSK",
    val recentApps: List<String> = emptyList(),
    val accentPreset: AccentPreset = AccentPreset.AMBER,
    val gridColumns: Int = 4,
    val showLabels: Boolean = true,
    val pinnedDockPackages: List<String> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val quickNote: String = "",
    val pfStreakCount: Int = 0,
    val pfLastCheckInDate: String = ""
) {
    val checkedInToday: Boolean
        get() = pfLastCheckInDate == LocalDate.now().toString()
}
class LauncherPrefs(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    fun loadState(): LauncherState {
        val dockRaw = prefs.getString(KEY_DOCK_PACKAGES, "").orEmpty()
        val dockList = if (dockRaw.isBlank()) emptyList() else dockRaw.split(",").filter { it.isNotBlank() }
        return LauncherState(
            wallpaper = prefs.getString("wallpaper", "DUSK") ?: "DUSK",
            recentApps = recent(),
            oledBlack = prefs.getBoolean(KEY_OLED_BLACK, true),
            accentPreset = AccentPreset.fromKey(prefs.getString(KEY_ACCENT, AccentPreset.AMBER.key)),
            gridColumns = prefs.getInt(KEY_GRID_COLUMNS, 4).coerceIn(4, 5),
            showLabels = prefs.getBoolean(KEY_SHOW_LABELS, true),
            pinnedDockPackages = dockList,
            hiddenPackages = prefs.getStringSet(KEY_HIDDEN_PACKAGES, emptySet())?.toSet() ?: emptySet(),
            quickNote = prefs.getString(KEY_QUICK_NOTE, "Tap to jot a quick reminder…").orEmpty(),
            pfStreakCount = prefs.getInt(KEY_PF_STREAK, 0),
            pfLastCheckInDate = prefs.getString(KEY_PF_LAST_DATE, "").orEmpty()
        )
    }
    private fun recent() = prefs.getString("recent", "").orEmpty().split(',').filter { it.isNotEmpty() }

    fun recordLaunch(id: String): List<String> {
        val entries = (listOf(id) + recent()).distinct().take(8)
        prefs.edit().putString("recent", entries.joinToString(",")).apply()
        return entries
    }

    fun setWallpaper(choice: String) = prefs.edit().putString("wallpaper", choice).apply()

    fun setAccent(preset: AccentPreset) {
        prefs.edit().putString(KEY_ACCENT, preset.key).apply()
    }
    fun setGridColumns(columns: Int) {
        prefs.edit().putInt(KEY_GRID_COLUMNS, columns.coerceIn(4, 5)).apply()
    }
    fun setShowLabels(show: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_LABELS, show).apply()
    }
    fun setQuickNote(note: String) {
        prefs.edit().putString(KEY_QUICK_NOTE, note).apply()
    }
    fun pinToDock(app: AppEntry, currentDock: List<String>): List<String> {
        val updated = currentDock.toMutableList()
        updated.removeAll { it == app.id || it == app.packageName }
        updated.add(0, app.id)
        val trimmed = updated.take(4)
        prefs.edit().putString(KEY_DOCK_PACKAGES, trimmed.joinToString(",")).apply()
        return trimmed
    }
    fun hideApp(packageName: String): Set<String> {
        val updated = (prefs.getStringSet(KEY_HIDDEN_PACKAGES, emptySet()) ?: emptySet()).toMutableSet()
        updated.add(packageName)
        prefs.edit().putStringSet(KEY_HIDDEN_PACKAGES, updated).apply()
        return updated
    }
    fun resetHiddenApps(): Set<String> {
        prefs.edit().remove(KEY_HIDDEN_PACKAGES).apply()
        return emptySet()
    }
    fun togglePlanetFitnessCheckIn(): Pair<Int, String> {
        val today = LocalDate.now()
        val yesterday = today.minusDays(1)
        val lastDate = prefs.getString(KEY_PF_LAST_DATE, "").orEmpty()
        val currentStreak = prefs.getInt(KEY_PF_STREAK, 0)
        val (newStreak, newDate) = when (lastDate) {
            today.toString() -> {
                // Undo today's check-in
                Pair((currentStreak - 1).coerceAtLeast(0), "")
            }
            yesterday.toString() -> {
                Pair(currentStreak + 1, today.toString())
            }
            else -> {
                Pair(1, today.toString())
            }
        }
        prefs.edit()
            .putInt(KEY_PF_STREAK, newStreak)
            .putString(KEY_PF_LAST_DATE, newDate)
            .apply()
        return Pair(newStreak, newDate)
    }
    companion object {
        private const val PREFS_NAME = "amberos_launcher_prefs"
        private const val KEY_OLED_BLACK = "oled_black"
        private const val KEY_ACCENT = "accent_preset"
        private const val KEY_GRID_COLUMNS = "grid_columns"
        private const val KEY_SHOW_LABELS = "show_labels"
        private const val KEY_DOCK_PACKAGES = "dock_packages"
        private const val KEY_HIDDEN_PACKAGES = "hidden_packages"
        private const val KEY_QUICK_NOTE = "quick_note"
        private const val KEY_PF_STREAK = "pf_streak_count"
        private const val KEY_PF_LAST_DATE = "pf_last_check_in_date"
    }
}
