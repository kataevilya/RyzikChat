package app.ryzik.chat.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.dp

/** Blur only the scrolling content. Header and input controls remain crisp. */
@Composable
fun Modifier.progressiveEdgeBlur(): Modifier {
    if (!LocalLiquidGlass.current) return this
    val layer = rememberGraphicsLayer()
    val blurred = List(8) { rememberGraphicsLayer() }
    return drawWithContent {
        layer.record { this@drawWithContent.drawContent() }
        val edge = minOf(72.dp.toPx(), size.height / 4f)
        clipRect(top = edge, bottom = size.height - edge) { drawLayer(layer) }
        val steps = blurred.size
        for (i in 0 until steps) {
            val start = edge * i / steps
            val end = edge * (i + 1) / steps
            val strength = 1f - (i + .5f) / steps
            val radius = 14.dp.toPx() * strength * strength
            val band = blurred[i]
            band.record { drawLayer(layer) }
            band.renderEffect = BlurEffect(radius, radius, TileMode.Clamp)
            clipRect(top = start, bottom = end) { drawLayer(band) }
            clipRect(top = size.height - end, bottom = size.height - start) { drawLayer(band) }
        }
        layer.renderEffect = null
    }
}
