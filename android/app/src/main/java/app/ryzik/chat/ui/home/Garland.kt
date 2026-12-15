package app.ryzik.chat.ui.home

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.sin

/** Новогодняя гирлянда (управляется настройкой). */
@Composable
fun Garland(modifier: Modifier = Modifier) {
    val t by rememberInfiniteTransition(label = "garland").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse",
    )
    val colors = listOf(
        Color(0xFFFF5252), Color(0xFFFFD740), Color(0xFF69F0AE),
        Color(0xFF40C4FF), Color(0xFFFF80AB), Color(0xFFB388FF),
    )
    Canvas(modifier.fillMaxWidth().height(28.dp)) {
        val w = size.width
        val h = size.height
        val mid = h * 0.45f
        val wire = Path().apply {
            moveTo(0f, mid - 4f)
            quadraticBezierTo(w * 0.25f, h * 0.95f, w * 0.5f, mid)
            quadraticBezierTo(w * 0.75f, h * 0.95f, w, mid - 4f)
        }
        drawPath(wire, Color(0xFF6D7A6D), style = Stroke(width = 2f))
        val count = 18
        for (i in 0 until count) {
            val x = w * (i + 0.5f) / count
            val y = mid + sin((i / count.toFloat()) * Math.PI.toFloat()) * (h * 0.35f)
            val c = colors[i % colors.size]
            val pulse = 0.45f + 0.55f * ((if (i % 2 == 0) t else 1f - t))
            drawCircle(c.copy(alpha = 0.25f * pulse), radius = 9f, center = Offset(x, y + 4f))
            drawCircle(c.copy(alpha = 0.85f * pulse), radius = 5f, center = Offset(x, y + 4f))
            drawCircle(Color.White.copy(alpha = 0.5f * pulse), radius = 1.8f, center = Offset(x - 1.5f, y + 2.5f))
        }
    }
}
