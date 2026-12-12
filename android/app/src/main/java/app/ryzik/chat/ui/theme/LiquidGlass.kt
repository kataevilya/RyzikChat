package app.ryzik.chat.ui.theme

import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeDefaults
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.hazeEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val LocalGlassBackdrop = compositionLocalOf<HazeState?> { null }

/** Capture only background layers: never capture an effect into its own source. */
@Composable
fun Modifier.glassBackdrop(): Modifier {
    val state = LocalGlassBackdrop.current
    return if (state != null && LocalLiquidGlass.current) hazeSource(state) else this
}

@Composable
fun Modifier.frostedGlass(shape: Shape = RectangleShape): Modifier {
    val state = LocalGlassBackdrop.current
    if (!LocalLiquidGlass.current || state == null) return this
    val style = HazeDefaults.style(
        backgroundColor = MaterialTheme.colorScheme.surface,
        tint = HazeTint(MaterialTheme.colorScheme.surface.copy(alpha = 0.44f)),
        blurRadius = 28.dp,
        noiseFactor = 0.08f,
    )
    return clip(shape).hazeEffect(state = state, style = style)
}

val LocalLiquidGlass = compositionLocalOf { false }

/** Cached rim lighting; never blurs text or intercepts input. */
@Composable
fun glassEdge(modifier: Modifier, shape: Shape): Modifier {
    if (!LocalLiquidGlass.current) return modifier
    return modifier.frostedGlass(shape).drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        val rim = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.38f), Color.White.copy(alpha = 0.06f)))
        onDrawWithContent {
            drawContent()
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
        color = if (glass) color.copy(alpha = 0.18f) else color,
        contentColor = contentColor, tonalElevation = if (glass) 0.dp else tonalElevation,
        shadowElevation = if (glass) 6.dp else shadowElevation, border = border, content = content,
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
        color = if (glass) color.copy(alpha = 0.18f) else color,
        contentColor = contentColor, tonalElevation = if (glass) 0.dp else tonalElevation,
        shadowElevation = if (glass) 6.dp else shadowElevation, border = border, interactionSource = interactionSource, content = content,
    )
}
