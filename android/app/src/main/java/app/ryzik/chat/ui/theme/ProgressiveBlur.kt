package app.ryzik.chat.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.unit.dp

/** A single blurred copy blended over the sharp content with a continuous mask. */
@Composable
fun Modifier.progressiveEdgeBlur(top: Boolean = true): Modifier {
    if (!LocalLiquidGlass.current) return this
    val source = rememberGraphicsLayer()
    val blurred = rememberGraphicsLayer()
    val masked = rememberGraphicsLayer()
    return drawWithContent {
        if (size.height <= 0f || size.width <= 0f) return@drawWithContent
        source.record { this@drawWithContent.drawContent() }
        blurred.record { drawLayer(source) }
        val radius = 10.dp.toPx()
        blurred.renderEffect = BlurEffect(radius, radius, TileMode.Clamp)
        val edge = minOf(64.dp.toPx(), size.height / 4f) / size.height
        val mask = Brush.verticalGradient(
            0f to if (top) Color.Black else Color.Transparent,
            edge to Color.Transparent,
            (1f - edge) to Color.Transparent,
            1f to Color.Black,
        )
        masked.record {
            drawLayer(blurred)
            drawRect(mask, blendMode = BlendMode.DstIn)
        }
        drawLayer(source)
        drawLayer(masked)
    }
}
