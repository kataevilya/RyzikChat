package app.ryzik.chat.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.ryzik.chat.RyzikApp

enum class HomeTab(val title: String, val icon: ImageVector, val iconOff: ImageVector) {
    Chats("Чаты", Icons.AutoMirrored.Rounded.Chat, Icons.AutoMirrored.Outlined.Chat),
    Contacts("Контакты", Icons.Rounded.Contacts, Icons.Outlined.Contacts),
    Profile("Профиль", Icons.Rounded.AccountCircle, Icons.Outlined.AccountCircle),
    Settings("Настройки", Icons.Rounded.Settings, Icons.Outlined.Settings),
}

/** Stable destinations: bottom navigation on compact windows, rail on larger ones. */
@Composable
fun HomeScreen(tab: HomeTab, onTab: (HomeTab) -> Unit, content: @Composable (HomeTab) -> Unit) {
    val chats by RyzikApp.instance.repo.chats.collectAsState()
    val unread = chats.count { it.unread > 0 && !it.muted && !it.archived }
    BackHandler(enabled = tab != HomeTab.Chats) { onTab(HomeTab.Chats) }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val rail = maxWidth >= 600.dp
        Row(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
            key("rail") { if (rail) {
                NavigationRail(containerColor = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Spacer(Modifier.height(24.dp))
                    HomeTab.entries.forEach { destination ->
                        NavigationRailItem(
                            selected = destination == tab,
                            onClick = { onTab(destination) },
                            icon = { DestinationIcon(destination, destination == tab, if (destination == HomeTab.Chats) unread else 0) },
                            label = { Text(destination.title, maxLines = 1) },
                        )
                        Spacer(Modifier.height(12.dp))
                    }
                }
            } }
            Column(Modifier.weight(1f).fillMaxHeight()) {
                // Keep the same composition slot on resize so text, selection and scrolling survive.
                Box(Modifier.weight(1f).fillMaxWidth()) { content(tab) }
                if (!rail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainerLow, tonalElevation = 0.dp) {
                        HomeTab.entries.forEach { destination ->
                            NavigationBarItem(
                                selected = destination == tab,
                                onClick = { onTab(destination) },
                                icon = { DestinationIcon(destination, destination == tab, if (destination == HomeTab.Chats) unread else 0) },
                                label = { Text(destination.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DestinationIcon(tab: HomeTab, selected: Boolean, unread: Int) {
    BadgedBox(badge = {
        if (unread > 0) Badge { Text(if (unread > 99) "99+" else unread.toString()) }
    }) {
        Icon(if (selected) tab.icon else tab.iconOff, contentDescription = null)
    }
}
