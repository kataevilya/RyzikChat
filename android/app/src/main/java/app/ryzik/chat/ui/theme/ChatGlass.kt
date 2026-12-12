package app.ryzik.chat.ui.theme

import androidx.compose.foundation.shape.CornerBasedShape
import com.kashif_e.backdrop.Backdrop
import com.kashif_e.backdrop.drawBackdrop
import com.kashif_e.backdrop.effects.blur
import com.kashif_e.backdrop.effects.lens
import com.kashif_e.backdrop.effects.vibrancy
import com.kashif_e.backdrop.highlight.Highlight
import com.kashif_e.backdrop.shadow.Shadow
import com.kashif_e.backdrop.shadow.InnerShadow

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val LocalChatBackdrop = compositionLocalOf<Backdrop?> { null }
val LocalChatScrolling = compositionLocalOf { false }

/** Sample only the sibling wallpaper/message layer, never the glass itself. */
@Composable
private fun chatGlassEdge(modifier: Modifier, shape: Shape, active: Boolean): Modifier {
    val backdrop = LocalChatBackdrop.current ?: return modifier
    if (!active) return modifier
    val scrolling = LocalChatScrolling.current
    val tint = MaterialTheme.colorScheme.surface.copy(alpha = 0.18f)
    return modifier.drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            if (!scrolling) vibrancy()
            blur(if (scrolling) 8.dp.toPx() else 3.dp.toPx())
            if (!scrolling) lens(16.dp.toPx(), 32.dp.toPx(), depthEffect = true)
        },
        highlight = { if (scrolling) Highlight.Plain else Highlight.Default },
        shadow = { Shadow(radius = 12.dp, color = Color.Black.copy(alpha = 0.18f)) },
        innerShadow = { InnerShadow(radius = 4.dp, alpha = 0.35f) },
        onDrawSurface = { drawRect(tint) },
    )
}

@Composable
fun ChatGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    color: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = contentColorFor(color),
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    border: BorderStroke? = null,
    content: @Composable () -> Unit,
) {
    val glass = LocalChatBackdrop.current != null &&
        shape is CornerBasedShape && color == MaterialTheme.colorScheme.surfaceContainerHigh
    androidx.compose.material3.Surface(
        modifier = chatGlassEdge(modifier, shape, glass), shape = shape,
        color = if (glass) Color.Transparent else color,
        contentColor = contentColor, tonalElevation = if (glass) 0.dp else tonalElevation,
        shadowElevation = if (glass) 0.dp else shadowElevation, border = border, content = content,
    )
}

@Composable
fun ChatGlassSurface(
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
    val glass = LocalChatBackdrop.current != null &&
        shape is CornerBasedShape && color == MaterialTheme.colorScheme.surfaceContainerHigh
    androidx.compose.material3.Surface(
        onClick = onClick, enabled = enabled, modifier = chatGlassEdge(modifier, shape, glass), shape = shape,
        color = if (glass) Color.Transparent else color,
        contentColor = contentColor, tonalElevation = if (glass) 0.dp else tonalElevation,
        shadowElevation = if (glass) 0.dp else shadowElevation, border = border, interactionSource = interactionSource, content = content,
    )
}
