package com.amberos.launcher.ui
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DisplaySettings
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.amberos.launcher.ui.theme.AmberColors
@Composable
fun QuickOverlay(
    visible: Boolean,
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val context = LocalContext.current
    val accent = MaterialTheme.colorScheme.primary
    var torchEnabled by remember { mutableStateOf(false) }
    var brightnessLevel by remember {
        val current = (context as? Activity)?.window?.attributes?.screenBrightness ?: -1f
        mutableFloatStateOf(if (current in 0f..1f) current else 0.72f)
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically(initialOffsetY = { -it / 2 }),
        exit = fadeOut() + slideOutVertically(targetOffsetY = { -it / 2 })
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.88f))
                .pointerInput(Unit) {
                    detectVerticalDragGestures { _, dragAmount ->
                        if (dragAmount < -24f) {
                            onDismiss()
                        }
                    }
                }
                .clickable(onClick = onDismiss)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
                    .clickable(enabled = false) { }
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Control Center",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Quick toggles & system panels",
                            style = MaterialTheme.typography.labelSmall,
                            color = AmberColors.TextSecondary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        IconButton(
                            onClick = {
                                onDismiss()
                                onOpenSettings()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Launcher Settings",
                                tint = accent
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close Control Center",
                                tint = AmberColors.TextSecondary
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
                // Connectivity / Panel 2x2 Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ControlTile(
                        title = "Wi-Fi",
                        subtitle = "Network panel",
                        icon = Icons.Rounded.Wifi,
                        active = false,
                        accent = accent,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            openSystemPanel(
                                context,
                                panelAction = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                    Settings.Panel.ACTION_WIFI
                                } else {
                                    null
                                },
                                fallbackAction = Settings.ACTION_WIFI_SETTINGS
                            )
                        }
                    )
                    ControlTile(
                        title = "Bluetooth",
                        subtitle = "Devices & audio",
                        icon = Icons.Rounded.Bluetooth,
                        active = false,
                        accent = accent,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            openSystemPanel(
                                context,
                                panelAction = null,
                                fallbackAction = Settings.ACTION_BLUETOOTH_SETTINGS
                            )
                        }
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ControlTile(
                        title = "Display",
                        subtitle = "Brightness & OLED",
                        icon = Icons.Rounded.DisplaySettings,
                        active = false,
                        accent = accent,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            openSystemPanel(
                                context,
                                panelAction = null,
                                fallbackAction = Settings.ACTION_DISPLAY_SETTINGS
                            )
                        }
                    )
                    ControlTile(
                        title = "Sound",
                        subtitle = "Volume mixer",
                        icon = Icons.Rounded.VolumeUp,
                        active = false,
                        accent = accent,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            openSystemPanel(
                                context,
                                panelAction = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                    Settings.Panel.ACTION_VOLUME
                                } else {
                                    null
                                },
                                fallbackAction = Settings.ACTION_SOUND_SETTINGS
                            )
                        }
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                // Real Window Brightness Slider
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = AmberColors.FrostedSurface,
                    border = BorderStroke(0.5.dp, AmberColors.HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Brightness6,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Display Brightness",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Text(
                                text = "${(brightnessLevel * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = AmberColors.TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Slider(
                            value = brightnessLevel,
                            onValueChange = { value ->
                                brightnessLevel = value
                                setWindowBrightness(context, value)
                            },
                            valueRange = 0.08f..1f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = accent,
                                inactiveTrackColor = Color.White.copy(alpha = 0.16f)
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                // Quick Shortcuts Row: Flashlight, Camera, Calculator, Settings
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ShortcutCircleButton(
                        label = if (torchEnabled) "On" else "Torch",
                        icon = if (torchEnabled) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                        active = torchEnabled,
                        accent = accent,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val next = !torchEnabled
                            if (toggleTorch(context, next)) {
                                torchEnabled = next
                            }
                        }
                    )
                    ShortcutCircleButton(
                        label = "Camera",
                        icon = Icons.Rounded.CameraAlt,
                        active = false,
                        accent = accent,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            launchIntentSafe(context, Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA))
                            onDismiss()
                        }
                    )
                    ShortcutCircleButton(
                        label = "Calc",
                        icon = Icons.Rounded.Calculate,
                        active = false,
                        accent = accent,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            launchCalculator(context)
                            onDismiss()
                        }
                    )
                    ShortcutCircleButton(
                        label = "Settings",
                        icon = Icons.Rounded.Settings,
                        active = false,
                        accent = accent,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            launchIntentSafe(context, Intent(Settings.ACTION_SETTINGS))
                            onDismiss()
                        }
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                // Swipe-up handle
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onDismiss() }
                        .padding(vertical = 8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 44.dp, height = 4.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.28f))
                    )
                }
            }
        }
    }
}
@Composable
private fun ControlTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    active: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = if (active) accent else AmberColors.FrostedSurface,
        border = BorderStroke(0.5.dp, if (active) accent else AmberColors.HairlineBorder),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(if (active) Color.Black.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.08f))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (active) Color.Black else accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (active) Color.Black else AmberColors.TextPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (active) Color.Black.copy(alpha = 0.72f) else AmberColors.TextSecondary
                )
            }
        }
    }
}
@Composable
private fun ShortcutCircleButton(
    label: String,
    icon: ImageVector,
    active: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (active) accent else AmberColors.FrostedSurface,
        border = BorderStroke(0.5.dp, if (active) accent else AmberColors.HairlineBorder),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) Color.Black else AmberColors.TextPrimary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (active) Color.Black else AmberColors.TextSecondary
            )
        }
    }
}
private fun toggleTorch(context: Context, enabled: Boolean): Boolean {
    return try {
        val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val cameraId = cameraManager.cameraIdList.firstOrNull { id ->
            val chars = cameraManager.getCameraCharacteristics(id)
            chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        } ?: return false
        cameraManager.setTorchMode(cameraId, enabled)
        true
    } catch (_: Exception) {
        false
    }
}
private fun setWindowBrightness(context: Context, brightness: Float) {
    val window = (context as? Activity)?.window ?: return
    val params: WindowManager.LayoutParams = window.attributes
    params.screenBrightness = brightness.coerceIn(0.05f, 1f)
    window.attributes = params
}
private fun openSystemPanel(context: Context, panelAction: String?, fallbackAction: String) {
    val primary = panelAction?.let { Intent(it) }
    if (primary != null && launchIntentSafe(context, primary)) return
    launchIntentSafe(context, Intent(fallbackAction))
}
private fun launchCalculator(context: Context) {
    val intent = Intent(Intent.ACTION_MAIN).apply {
        addCategory(Intent.CATEGORY_APP_CALCULATOR)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    if (!launchIntentSafe(context, intent)) {
        val fallback = context.packageManager.getLaunchIntentForPackage("com.sec.android.app.popupcalculator")
            ?: context.packageManager.getLaunchIntentForPackage("com.google.android.calculator")
        if (fallback != null) {
            fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            launchIntentSafe(context, fallback)
        }
    }
}
private fun launchIntentSafe(context: Context, intent: Intent): Boolean {
    return try {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        true
    } catch (_: Exception) {
        false
    }
}
