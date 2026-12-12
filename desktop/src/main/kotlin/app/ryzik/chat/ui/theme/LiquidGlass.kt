package app.ryzik.chat.ui.theme

import com.kashif_e.backdrop.Backdrop
import com.kashif_e.backdrop.backdrops.LayerBackdrop
import com.kashif_e.backdrop.backdrops.layerBackdrop
import com.kashif_e.backdrop.drawBackdrop
import com.kashif_e.backdrop.effects.blur
import com.kashif_e.backdrop.effects.lens
import com.kashif_e.backdrop.effects.vibrancy
import com.kashif_e.backdrop.highlight.Highlight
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

val LocalLiquidGlass = compositionLocalOf { false }

val LocalGlassBackdrop = compositionLocalOf<Backdrop?> { null }
val LocalGlassScrolling = compositionLocalOf { false }

/** Only background layers are recorded; glass and readable content stay separate. */
@Composable
fun Modifier.glassSource(backdrop: LayerBackdrop): Modifier =
    if (LocalLiquidGlass.current) layerBackdrop(backdrop) else this

/** Caller owns the sampled backdrop. Scrolling panels use the cheaper blur-only path. */
@Composable
fun Modifier.liquidGlass(backdrop: Backdrop, shape: Shape, scrolling: Boolean = false): Modifier {
    if (!LocalLiquidGlass.current) return this
    val tint = MaterialTheme.colorScheme.surface.copy(alpha = 0.24f)
    return drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            if (!scrolling) vibrancy()
            blur((if (scrolling) 12.dp else 6.dp).toPx())
            if (!scrolling) lens(12.dp.toPx(), 22.dp.toPx())
        },
        highlight = { if (scrolling) Highlight.Plain else Highlight.Ambient },
        onDrawSurface = { drawRect(tint) },
    )
}

/** Never blurs text or intercepts input. */
@Composable
fun glassEdge(modifier: Modifier, shape: Shape): Modifier {
    if (!LocalLiquidGlass.current) return modifier
    val backdrop = LocalGlassBackdrop.current ?: return modifier
    return modifier.liquidGlass(backdrop, shape, LocalGlassScrolling.current)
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
    val glass = LocalLiquidGlass.current && LocalGlassBackdrop.current != null
    androidx.compose.material3.Surface(
        modifier = glassEdge(modifier, shape), shape = shape,
        color = if (glass) color.copy(alpha = 0.12f) else color,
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
    val glass = LocalLiquidGlass.current && LocalGlassBackdrop.current != null
    androidx.compose.material3.Surface(
        onClick = onClick, enabled = enabled, modifier = glassEdge(modifier, shape), shape = shape,
        color = if (glass) color.copy(alpha = 0.12f) else color,
        contentColor = contentColor, tonalElevation = if (glass) 0.dp else tonalElevation,
        shadowElevation = shadowElevation, border = border, interactionSource = interactionSource, content = content,
    )
}
