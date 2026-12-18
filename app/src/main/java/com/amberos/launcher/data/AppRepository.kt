package com.amberos.launcher.data
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.net.Uri
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
data class AppEntry(
    val label: String,
    val packageName: String,
    val activityName: String,
    val category: String,
    val icon: ImageBitmap?
) {
    val component = ComponentName(packageName, activityName)
    val id: String = component.flattenToString()
}
class AppRepository(private val context: Context) {
    private val packageManager: PackageManager = context.packageManager
    suspend fun loadApps(): List<AppEntry> = withContext(Dispatchers.IO) {
        val launcherIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = packageManager.queryIntentActivities(launcherIntent, 0)
        val selfPackage = context.packageName
        resolveInfos
            .asSequence()
            .filter { it.activityInfo.exported && it.activityInfo.packageName != selfPackage }
            .distinctBy { ComponentName(it.activityInfo.packageName, it.activityInfo.name) }
            .map { info ->
                val pkg = info.activityInfo.packageName
                val activityName = info.activityInfo.name
                val label = info.loadLabel(packageManager)?.toString()?.trim().orEmpty()
                    .ifEmpty { pkg.substringAfterLast('.') }
                val icon = try {
                    val drawable = info.loadIcon(packageManager)
                    drawableToBitmap(drawable, sizePx = 192).asImageBitmap()
                } catch (_: Exception) {
                    null
                }
                AppEntry(
                    label = label,
                    packageName = pkg,
                    activityName = activityName,
                    category = categorizeApp(label, pkg),
                    icon = icon
                )
            }
            .sortedBy { it.label.lowercase() }
            .toList()
    }
    fun launchApp(app: AppEntry): Boolean {
        return try {
            val intent = Intent.makeMainActivity(app.component)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
    fun launchPackage(packageName: String): Boolean {
        return try {
            val intent = packageManager.getLaunchIntentForPackage(packageName)?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            } ?: return false
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
    fun openAppInfo(packageName: String) {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }
    fun uninstallApp(packageName: String) {
        try {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
        }
    }
    fun resolveDefaultDockApps(allApps: List<AppEntry>, pinnedPackages: List<String>): List<AppEntry> {
        if (allApps.isEmpty()) return emptyList()
        val result = mutableListOf<AppEntry>()
        val used = mutableSetOf<String>()
        // Honor user-pinned dock apps first
        for (pin in pinnedPackages) {
            if (result.size >= 4) break
            val found = allApps.firstOrNull { it.id == pin || it.packageName == pin }
            if (found != null && used.add(found.id)) {
                result.add(found)
            }
        }
        // Fill remaining slots with common Samsung Galaxy / Android defaults
        val slotCandidates = listOf(
            listOf("dialer", "phone", "telecom", "incallui"),
            listOf("messaging", "messages", "mms", "sms"),
            listOf("chrome", "sbrowser", "browser", "firefox", "brave", "edge"),
            listOf("camera", "spotify", "music", "youtube")
        )
        for (keywords in slotCandidates) {
            if (result.size >= 4) break
            val match = allApps.firstOrNull { app ->
                app.id !in used && keywords.any { kw ->
                    app.packageName.lowercase().contains(kw) || app.label.lowercase().contains(kw)
                }
            }
            if (match != null && used.add(match.id)) {
                result.add(match)
            }
        }
        // Fallback fill if fewer than 4 matched
        for (app in allApps) {
            if (result.size >= 4) break
            if (used.add(app.id)) {
                result.add(app)
            }
        }
        return result
    }
    private fun drawableToBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap
    }
    private fun categorizeApp(label: String, packageName: String): String {
        val key = "${label.lowercase()} ${packageName.lowercase()}"
        return when {
            key.containsAny("phone", "dialer", "message", "sms", "whatsapp", "telegram", "discord", "slack", "signal", "chat", "mail", "gmail", "outlook", "instagram", "tiktok", "snapchat", "reddit", "facebook", "threads", "x.com", "twitter") -> "Social & Comms"
            key.containsAny("spotify", "music", "youtube", "netflix", "prime", "disney", "hulu", "twitch", "podcast", "audible", "media", "vlc", "plex", "gallery", "photo", "camera") -> "Media & Camera"
            key.containsAny("chrome", "browser", "sbrowser", "firefox", "brave", "edge", "search", "google", "maps", "waze", "uber", "lyft", "weather", "clock", "calendar") -> "Daily & Travel"
            key.containsAny("fitness", "planet", "health", "strava", "nike", "garmin", "samsunghealth", "workout", "gym", "run") -> "Health & Fitness"
            key.containsAny("bank", "chase", "venmo", "paypal", "cash", "wallet", "pay", "robinhood", "coinbase", "amazon", "shop", "target", "walmart") -> "Finance & Shopping"
            key.containsAny("note", "keep", "docs", "drive", "sheets", "slides", "notion", "obsidian", "calc", "calculator", "files", "file", "pdf", "office", "teams", "zoom") -> "Productivity"
            key.containsAny("game", "chess", "roblox", "minecraft", "clash", "brawl", "steam", "epic", "playgames") -> "Games"
            key.containsAny("setting", "system", "security", "store", "galaxy", "goodlock", "device", "vpn", "authenticator", "password") -> "Utilities & System"
            else -> "More Apps"
        }
    }
    private fun String.containsAny(vararg needles: String): Boolean {
        return needles.any { this.contains(it) }
    }
}
