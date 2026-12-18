package com.amberos.launcher.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

enum class Horizon(val label: String, val sky: Color, val glow: Color, val land: Color) {
    DUSK("Dusk", Color(0xFF221723), Color(0xFFE9945B), Color(0xFF4C2530)),
    TIDE("Tide", Color(0xFF101C32), Color(0xFF67CDDE), Color(0xFF123A4B)),
    IRIS("Iris", Color(0xFF20152D), Color(0xFFC4A1FF), Color(0xFF422B55)),
    INK("OLED", Color.Black, Color.Black, Color.Black);

    companion object {
        fun from(key: String) = entries.firstOrNull { it.name == key } ?: DUSK
    }
}

@Composable
fun HorizonPaper(theme: Horizon, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawRect(Color.Black)
        if (theme == Horizon.INK || w <= 0f || h <= 0f) return@Canvas
        drawRect(Brush.verticalGradient(listOf(theme.sky, theme.land, Color(0xFF09090D))))
        val sun = Offset(w * .82f, h * .27f)
        drawCircle(Brush.radialGradient(listOf(theme.glow.copy(alpha = .43f), Color.Transparent),
            center = sun, radius = w * .65f), radius = w * .65f, center = sun)
        drawCircle(Brush.verticalGradient(listOf(theme.glow.copy(alpha = .92f), theme.glow.copy(alpha = .29f)),
            startY = sun.y - w * .16f, endY = sun.y + w * .16f), radius = w * .16f, center = sun)
        repeat(5) { index ->
            val shift = h * index * .069f
            val ridge = Path().apply {
                moveTo(-w * .12f, h * .46f + shift)
                cubicTo(w * .18f, h * .30f + shift, w * .29f, h * .54f + shift, w * .54f, h * .41f + shift)
                cubicTo(w * .70f, h * .32f + shift, w * .89f, h * .35f + shift, w * 1.11f, h * .23f + shift)
            }
            val outline = Path().apply { addPath(ridge); lineTo(w * 1.11f, h); lineTo(-w * .12f, h); close() }
            drawPath(outline, Brush.verticalGradient(listOf(theme.land, Color(0xFF090A10)), startY = h * .31f + shift, endY = h))
            drawPath(ridge, theme.glow.copy(alpha = .3f - index * .045f), style = Stroke(width = (1.5f - index * .15f).dp.toPx()))
        }
        drawRect(Brush.verticalGradient(listOf(Color.Black.copy(alpha = .20f), Color.Transparent,
            Color.Black.copy(alpha = .55f))))
    }
}

@Composable
fun WallpaperChoices(current: String, choose: (String) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Horizon.entries.forEach { theme ->
            val active = theme == Horizon.from(current)
            Column(Modifier.weight(1f).semantics { selected = active }.clip(RoundedCornerShape(16.dp))
                .clickable { choose(theme.name) }, horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.fillMaxWidth().height(72.dp).clip(RoundedCornerShape(16.dp)).border(
                    if (active) 2.dp else 1.dp, if (active) MaterialTheme.colorScheme.primary else Color.DarkGray, RoundedCornerShape(16.dp))) {
                    HorizonPaper(theme, Modifier.fillMaxSize().padding(2.dp).clip(RoundedCornerShape(14.dp)))
                }
                Text(theme.label, Modifier.padding(vertical = 5.dp), style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
fun PageTabs(page: Int, onPage: (Int) -> Unit) {
    Row(Modifier.padding(bottom = 3.dp).clip(CircleShape).background(Color(0xC8151519)).padding(3.dp),
        verticalAlignment = Alignment.CenterVertically) {
        listOf("Today", "Home", "Library").forEachIndexed { index, title ->
            val active = page == index
            Box(Modifier.semantics { selected = active }.clip(CircleShape)
                .background(if (active) MaterialTheme.colorScheme.primary.copy(alpha = .19f) else Color.Transparent)
                .clickable { onPage(index) }.heightIn(min = 40.dp).padding(horizontal = 17.dp), contentAlignment = Alignment.Center) {
                Text(title, style = MaterialTheme.typography.labelMedium,
                    color = if (active) MaterialTheme.colorScheme.primary else Color(0xFFA9A7AF))
            }
        }
    }
}
