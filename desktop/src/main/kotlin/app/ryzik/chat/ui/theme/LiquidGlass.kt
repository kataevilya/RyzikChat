package app.ryzik.chat.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawOutline
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val LocalLiquidGlass = compositionLocalOf { false }

/** Cached rim lighting; never blurs text or intercepts input. */
@Composable
fun glassEdge(modifier: Modifier, shape: Shape): Modifier {
    if (!LocalLiquidGlass.current) return modifier
    return modifier.drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        val rim = Brush.linearGradient(listOf(Color.White.copy(alpha = .65f), Color.White.copy(alpha = .08f), Color.White.copy(alpha = .28f)))
        val sheen = Brush.verticalGradient(listOf(Color.White.copy(alpha = .12f), Color.Transparent))
        onDrawWithContent {
            drawContent()
            drawOutline(outline, sheen)
            drawOutline(outline, rim, style = Stroke(1.dp.toPx()))
        }
    }
}

@Composable
fun GlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    color: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = contentColorFor(color),
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    border: BorderStroke? = null,
    content: @Composable () -> Unit,
) {
    val glass = LocalLiquidGlass.current
    androidx.compose.material3.Surface(
        modifier = glassEdge(modifier, shape), shape = shape,
        color = if (glass && color.alpha > 0f) color.copy(alpha = color.alpha * .82f) else color,
        contentColor = contentColor, tonalElevation = if (glass) 0.dp else tonalElevation,
        shadowElevation = shadowElevation, border = border, content = content,
    )
}

@Composable
fun GlassSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RectangleShape,
    color: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = contentColorFor(color),
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    border: BorderStroke? = null,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) {
    val glass = LocalLiquidGlass.current
    androidx.compose.material3.Surface(
        onClick = onClick, enabled = enabled, modifier = glassEdge(modifier, shape), shape = shape,
        color = if (glass && color.alpha > 0f) color.copy(alpha = color.alpha * .82f) else color,
        contentColor = contentColor, tonalElevation = if (glass) 0.dp else tonalElevation,
        shadowElevation = shadowElevation, border = border, interactionSource = interactionSource, content = content,
    )
}
