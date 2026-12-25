package app.ryzik.chat.ui.home


import app.ryzik.chat.ui.theme.liquidGlassDecoration
import com.kashif_e.backdrop.backdrops.rememberLayerBackdrop
import com.kashif_e.backdrop.backdrops.layerBackdrop
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.platform.LocalDensity
import kotlin.math.roundToInt
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import app.ryzik.chat.ui.theme.GlassSurface as Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.ryzik.chat.RyzikApp

enum class HomeTab(val title: String, val icon: ImageVector, val iconOff: ImageVector) {
    Chats("╨з╨░╤В╤Л", Icons.AutoMirrored.Rounded.Chat, Icons.AutoMirrored.Outlined.Chat),
    Feed("╨Ы╨╡╨╜╤В╨░", Icons.Rounded.Newspaper, Icons.Outlined.Newspaper),
    Contacts("╨Ъ╨╛╨╜╤В╨░╨║╤В╤Л", Icons.Rounded.Contacts, Icons.Outlined.Contacts),
    Profile("╨Я╤А╨╛╤Д╨╕╨╗╤М", Icons.Rounded.AccountCircle, Icons.Outlined.AccountCircle),
    Settings("╨Э╨░╤Б╤В╤А╨╛╨╣╨║╨╕", Icons.Rounded.Settings, Icons.Outlined.Settings),
    RyzikSell("RyzikSell", Icons.Rounded.Storefront, Icons.Rounded.Storefront),
}

/** ╨У╨╗╨░╨▓╨╜╤Л╨╣ ╤Н╨║╤А╨░╨╜: ╨▓╨║╨╗╨░╨┤╨║╨╕ ╨╕ ╨┐╨╗╨░╨▓╨░╤О╤Й╨░╤П ╨╜╨╕╨╢╨╜╤П╤П ╨┐╨░╨╜╨╡╨╗╤М. */
@Composable
fun HomeScreen(tab: HomeTab, onTab: (HomeTab) -> Unit, content: @Composable (HomeTab) -> Unit) {
    val chats by RyzikApp.instance.repo.chats.collectAsState()
    val unread = chats.count { it.unread > 0 && !it.muted && !it.archived }
    BackHandler(enabled = tab != HomeTab.Chats) { onTab(HomeTab.Chats) }
    val settings by RyzikApp.instance.prefs.settings.collectAsState(initial = app.ryzik.chat.data.AppSettings())
    val glassEnabled = settings.liquidGlass && android.os.Build.VERSION.SDK_INT >= 31
    val backdrop = rememberLayerBackdrop()
    var x by rememberSaveable { mutableFloatStateOf(0f) }
    var y by rememberSaveable { mutableFloatStateOf(0f) }
    var panelWidth by remember { mutableFloatStateOf(0f) }
    var panelHeight by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val availableWidth = with(density) { maxWidth.toPx() }
        val availableHeight = with(density) { maxHeight.toPx() }
        val maxX = ((availableWidth - panelWidth) / 2f).coerceAtLeast(0f)
        val minY = -(availableHeight - panelHeight).coerceAtLeast(0f)
        // Screen content stays exactly on its original rendering path when glass is off.
        Box(Modifier.fillMaxSize().then(if (glassEnabled) Modifier.layerBackdrop(backdrop) else Modifier)) {
            val customBg = settings.wallpaperUri
            if (!customBg.isNullOrBlank()) {
                app.ryzik.chat.ui.theme.CustomWallpaper(customBg, Modifier.matchParentSize())
                Box(Modifier.matchParentSize().background(androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.28f)))
            }
            Column(Modifier.fillMaxSize()) {
                if (settings.garland) {
                    Garland(Modifier.fillMaxWidth().padding(top = 2.dp))
                }
                Box(Modifier.fillMaxSize().weight(1f)) {
                    AnimatedContent(tab, label = "tab", transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(120)) }) { t -> content(t) }
                }
            }
        }
        val glassModifier = if (glassEnabled) liquidGlassDecoration(
            Modifier, backdrop, RoundedCornerShape(32.dp),
        ) else Modifier
        NewYearGreetingHost()
        Box(Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(8.dp)
            .offset { IntOffset(x.coerceIn(-maxX, maxX).roundToInt(), y.coerceIn(minY, 0f).roundToInt()) }
            .onSizeChanged { panelWidth = it.width.toFloat(); panelHeight = it.height.toFloat() }
            .pointerInput(maxX, minY) {
                detectDragGesturesAfterLongPress { change, drag ->
                    change.consume()
                    x = (x + drag.x).coerceIn(-maxX, maxX)
                    y = (y + drag.y).coerceIn(minY, 0f)
                }
            }) {
            androidx.compose.material3.Surface(
                modifier = glassModifier,
                shape = RoundedCornerShape(28.dp),
                color = if (glassEnabled) androidx.compose.ui.graphics.Color.Transparent else MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.96f),
                shadowElevation = if (glassEnabled) 0.dp else 10.dp,
                tonalElevation = if (glassEnabled) 0.dp else 2.dp,
            ) {
                // ╤И╨╡╤Б╤В╤М ╨▓╨║╨╗╨░╨┤╨╛╨║: ╤Г╨┐╨╗╨╛╤В╨╜╤П╨╡╨╝ ╨╛╤В╤Б╤В╤Г╨┐╤Л, ╤З╤В╨╛╨▒╤Л ╨┐╨░╨╜╨╡╨╗╤М ╨▓╨╗╨╡╨╖╨░╨╗╨░ ╨╜╨░ ╤Г╨╖╨║╨╕╨╡ ╤Н╨║╤А╨░╨╜╤Л
                Row(Modifier.padding(horizontal = 6.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    HomeTab.entries.forEach { t -> TabItem(t, t == tab, if (t == HomeTab.Chats) unread else 0, glassEnabled) { onTab(t) } }
                }
            }
        }
    }
}

@Composable
private fun TabItem(tab: HomeTab, selected: Boolean, badge: Int, glass: Boolean, onClick: () -> Unit) {
    val bg by animateColorAsState(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh, label = "tabBg")
    val fg by animateColorAsState(if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant, label = "tabFg")
    val scale by animateFloatAsState(if (selected) 1f else 0.92f, spring(Spring.DampingRatioMediumBouncy), label = "tabScale")
    Row(
        Modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(CircleShape)
            .background(if (glass) bg.copy(alpha = if (selected) 0.35f else 0f) else bg)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)
            .height(48.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BadgedBox(badge = { if (badge > 0) Badge { Text(if (badge > 99) "99+" else badge.toString()) } }) {
            AnimatedContent(selected, label = "tabIcon", transitionSpec = { fadeIn() togetherWith fadeOut() }) { s ->
                Icon(if (s) tab.icon else tab.iconOff, tab.title, Modifier.size(24.dp), tint = fg)
            }
        }
        AnimatedVisibility(
            selected,
            enter = expandHorizontally(spring(Spring.DampingRatioLowBouncy, Spring.StiffnessMediumLow)) + fadeIn(),
            exit = shrinkHorizontally() + fadeOut(),
        ) {
            Row {
                Spacer(Modifier.width(8.dp))
                Text(tab.title, color = fg, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Clip)
            }
        }
    }
}
