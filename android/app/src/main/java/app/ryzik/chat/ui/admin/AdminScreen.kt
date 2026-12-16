package app.ryzik.chat.ui.admin

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ryzik.chat.RyzikApp
import app.ryzik.chat.data.Badge
import app.ryzik.chat.data.CalendarGiftDay
import app.ryzik.chat.data.User
import app.ryzik.chat.data.userMessage
import app.ryzik.chat.ui.components.Avatar
import app.ryzik.chat.ui.components.BadgeChip
import app.ryzik.chat.ui.components.BadgeIcons
import app.ryzik.chat.ui.components.parseColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.launch

private val AdminTabs = listOf("Бейджи", "Пользователи", "NFT", "Группы и каналы", "Журнал", "Сервер", "Сезон", "Календарь")

private val BadgeColors = listOf("#FF8A3D", "#6750A4", "#00A3A3", "#2E6BE6", "#43A047", "#E91E63", "#FFB300", "#8D6E63")
private val BadgeEmoji = listOf("⭐", "💎", "🔥", "🏆", "🛠️", "🎨", "🧪", "❤️", "🚀", "👑", "🦊", "🎮")

/** Админ-панель: создание бейджей и выдача их пользователям. Видна только администраторам. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(onBack: () -> Unit, onOpenProfile: (String) -> Unit) {
    val repo = RyzikApp.instance.repo
    val scope = rememberCoroutineScope()
    var badges by remember { mutableStateOf<List<Badge>>(emptyList()) }
    var creating by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var found by remember { mutableStateOf<List<User>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }
    var toDelete by remember { mutableStateOf<Badge?>(null) }
    var tab by remember { mutableStateOf(0) }

    suspend fun reload() { badges = runCatching { repo.badges() }.getOrElse { error = it.userMessage(); badges } }
    LaunchedEffect(Unit) { reload() }
    LaunchedEffect(query) {
        if (query.isBlank()) { found = emptyList(); return@LaunchedEffect }
        delay(300)
        found = try {
            repo.searchUsers(query)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            emptyList()
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("Админ-панель") },
                    navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Назад") } },
                )
                androidx.compose.foundation.lazy.LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 8.dp),
                ) {
                    items(AdminTabs.size) { i ->
                        val sel = tab == i
                        Text(
                            AdminTabs[i],
                            style = MaterialTheme.typography.labelLarge,
                            color = if (sel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.clip(CircleShape)
                                .background(if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh)
                                .clickable { tab = i }
                                .padding(horizontal = 16.dp, vertical = 9.dp),
                        )
                    }
                }
            }
        },
        floatingActionButton = {
            if (tab == 0) ExtendedFloatingActionButton(onClick = { creating = true }, icon = { Icon(Icons.Rounded.Add, null) }, text = { Text("Новый бейдж") })
        },
    ) { padding ->
        when (tab) {
            1 -> { UsersModeration(Modifier.padding(padding), onOpenProfile); return@Scaffold }
            2 -> { NftCreator(Modifier.padding(padding)); return@Scaffold }
            3 -> { ChatsModeration(Modifier.padding(padding)); return@Scaffold }
            4 -> { ModerationLog(Modifier.padding(padding)); return@Scaffold }
            5 -> { ServerUpdates(Modifier.padding(padding)); return@Scaffold }
            6 -> { SeasonAdmin(padding); return@Scaffold }
            7 -> { CalendarGiftsAdmin(Modifier.padding(padding)); return@Scaffold }
        }
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(bottom = 96.dp)) {
            item {
                Text(
                    "Бейджи видны рядом с именем пользователя в чатах и профиле. Выдавать и снимать их можете только вы и другие администраторы.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            }
            item { Text("Бейджи", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) }
            if (badges.isEmpty()) item {
                Text("Пока ни одного. Нажмите «Новый бейдж».", Modifier.padding(horizontal = 16.dp))
            }
            items(badges, key = { it.id }) { b ->
                ListItem(
                    headlineContent = { BadgeChip(b) },
                    supportingContent = { if (b.description.isNotBlank()) Text(b.description) },
                    trailingContent = { IconButton(onClick = { toDelete = b }) { Icon(Icons.Rounded.Delete, "Удалить") } },
                    modifier = Modifier.animateItem(),
                )
            }
            item {
                Text("Выдать бейдж", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 8.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    placeholder = { Text("Найти пользователя") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                )
                Text(
                    "Откройте профиль пользователя и отметьте нужные бейджи.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp),
                )
            }
            items(found, key = { "u" + it.id }) { u ->
                ListItem(
                    headlineContent = { Row(verticalAlignment = Alignment.CenterVertically) { Text(u.displayName); BadgeIcons(u.badges, u.isAdmin, verified = u.verified, emojiStatusStickerFileId = u.emojiStatusStickerFileId) } },
                    supportingContent = { Text("@${u.username}") },
                    leadingContent = { Avatar(u.displayName, repo.avatarUrl(u.avatarFileId), 44.dp) },
                    modifier = Modifier.animateItem().clickable { onOpenProfile(u.id) },
                )
            }
            error?.let { item { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp)) } }
        }
    }

    if (creating) {
        var emoji by remember { mutableStateOf(BadgeEmoji.first()) }
        var title by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var color by remember { mutableStateOf(BadgeColors.first()) }
        AlertDialog(
            onDismissRequest = { creating = false },
            title = { Text("Новый бейдж") },
            text = {
                Column {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        BadgeChip(Badge("preview", emoji, title.ifBlank { "Название" }, description, color))
                    }
                    Spacer(Modifier.height(12.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(BadgeEmoji) { e ->
                            Box(
                                Modifier.size(40.dp).clip(CircleShape)
                                    .background(if (e == emoji) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh)
                                    .clickable { emoji = e },
                                contentAlignment = Alignment.Center,
                            ) { Text(e, fontSize = 20.sp) }
                        }
                    }
                    OutlinedTextField(emoji, { emoji = it.take(8) }, label = { Text("Или свой эмодзи") }, singleLine = true, modifier = Modifier.padding(top = 8.dp))
                    OutlinedTextField(title, { title = it.take(40) }, label = { Text("Название") }, singleLine = true, modifier = Modifier.padding(top = 8.dp))
                    OutlinedTextField(description, { description = it.take(200) }, label = { Text("Описание (необязательно)") }, modifier = Modifier.padding(top = 8.dp))
                    Spacer(Modifier.height(12.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(BadgeColors) { c ->
                            val size by animateDpAsState(if (c == color) 40.dp else 32.dp, spring(Spring.DampingRatioMediumBouncy), label = "c")
                            Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                                Box(Modifier.size(size).clip(CircleShape).background(parseColor(c)).clickable { color = c })
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = title.isNotBlank() && emoji.isNotBlank(), onClick = {
                    creating = false
                    scope.launch {
                        runCatching { repo.createBadge(emoji, title.trim(), description.trim(), color) }.onFailure { error = it.userMessage() }
                        reload()
                    }
                }) { Text("Создать") }
            },
            dismissButton = { TextButton(onClick = { creating = false }) { Text("Отмена") } },
        )
    }

    toDelete?.let { b ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("Удалить бейдж «${b.title}»?") },
            text = { Text("Он пропадёт у всех, кому был выдан.") },
            confirmButton = {
                TextButton(onClick = {
                    toDelete = null
                    scope.launch { runCatching { repo.deleteBadge(b.id) }; reload() }
                }) { Text("Удалить", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Отмена") } },
        )
    }
}


private val DefaultCalendarGifts = listOf(
    CalendarGiftDay(15, "50 Flux", "flux", 50),
    CalendarGiftDay(16, "55 Flux", "flux", 55),
    CalendarGiftDay(17, "100 Flux", "flux", 100),
    CalendarGiftDay(18, "NFT Подарок", "nft", 0),
    CalendarGiftDay(19, "500 Flux", "flux", 500),
    CalendarGiftDay(20, "NFT Ёлка", "nft", 0),
    CalendarGiftDay(21, "750 Flux", "flux", 750),
    CalendarGiftDay(22, "NFT Новогодний колпак", "nft", 0),
    CalendarGiftDay(23, "1000 Flux", "flux", 1000),
    CalendarGiftDay(24, "NFT Снеговик", "nft", 0),
    CalendarGiftDay(25, "1500 Flux", "flux", 1500),
    CalendarGiftDay(26, "NFT Леденец", "nft", 0),
    CalendarGiftDay(27, "2000 Flux", "flux", 2000),
    CalendarGiftDay(28, "NFT Пингвин", "nft", 0),
    CalendarGiftDay(29, "3000 Flux", "flux", 3000),
    CalendarGiftDay(30, "Premium на 2 недели", "premium", 14),
)

@Composable
private fun CalendarGiftsAdmin(modifier: Modifier) {
    val api = RyzikApp.instance.repo.api
    val scope = rememberCoroutineScope()
    var items by remember { mutableStateOf(DefaultCalendarGifts) }
    var error by remember { mutableStateOf<String?>(null) }
    var info by remember { mutableStateOf<String?>(null) }
    var grantDay by remember { mutableStateOf<CalendarGiftDay?>(null) }

    LaunchedEffect(Unit) {
        runCatching { api.adminCalendarGifts() }
            .onSuccess { remote ->
                if (remote.isNotEmpty()) {
                    val byDay = remote.associateBy { it.day }
                    items = DefaultCalendarGifts.map { d -> byDay[d.day]?.copy(name = d.name) ?: d }
                }
            }
            .onFailure { /* сервер может быть не обновлён */ }
    }

    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 32.dp)) {
        item {
            Text(
                "Адвент-календарь 15–30 декабря. Выберите день и пользователя, чтобы выдать подарок.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(horizontal = 16.dp)) }
            info?.let { Text(it, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(horizontal = 16.dp)) }
        }
        items(items, key = { it.day }) { g ->
            Surface(
                shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                        Text("", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                    Spacer(Modifier.size(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(g.name, style = MaterialTheme.typography.titleSmall)
                        val sub = when (g.type) { "premium" -> "Premium"; "nft" -> "NFT"; else -> "FLUX" } +
                            if (g.grantedCount > 0) " · выдано: " else ""
                        Text(sub, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    TextButton(onClick = { grantDay = g }) { Text("Выдать") }
                }
            }
        }
    }

    grantDay?.let { day ->
        CalendarGrantDialog(
            day = day,
            onDismiss = { grantDay = null },
            onConfirm = { user ->
                grantDay = null
                error = null
                info = null
                scope.launch {
                    runCatching { api.grantCalendarGift(user.id, day.day) }
                        .onSuccess {
                            error = null
                            info = "Подарок  выдан @"
                            runCatching { api.adminCalendarGifts() }.onSuccess { remote ->
                                if (remote.isNotEmpty()) {
                                    val byDay = remote.associateBy { it.day }
                                    items = DefaultCalendarGifts.map { d -> byDay[d.day]?.copy(name = d.name) ?: d }
                                }
                            }
                        }
                        .onFailure { info = null; error = it.userMessage() }
                }
            },
        )
    }
}

@Composable
private fun CalendarGrantDialog(day: CalendarGiftDay, onDismiss: () -> Unit, onConfirm: (User) -> Unit) {
    val repo = RyzikApp.instance.repo
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<User>>(emptyList()) }
    var selected by remember { mutableStateOf<User?>(null) }
    var searching by remember { mutableStateOf(false) }
    LaunchedEffect(query) {
        if (query.isBlank()) { results = emptyList(); searching = false; return@LaunchedEffect }
        searching = true
        kotlinx.coroutines.delay(300)
        try {
            results = repo.searchUsers(query.trim())
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (_: Exception) {
            results = emptyList()
        } finally {
            if (kotlinx.coroutines.currentCoroutineContext().isActive) searching = false
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
        title = { Text("Выдать подарок") },
        text = {
            Column {
                Text(" декабря: ", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.size(8.dp))
                if (selected == null) {
                    OutlinedTextField(value = query, onValueChange = { query = it }, label = { Text("Поиск пользователя") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.size(8.dp))
                    if (searching) Text("Поиск...", style = MaterialTheme.typography.bodySmall)
                    LazyColumn(Modifier.heightIn(max = 220.dp)) {
                        items(results, key = { it.id }) { u ->
                            Row(
                                Modifier.fillMaxWidth().clip(androidx.compose.foundation.shape.RoundedCornerShape(12.dp)).clickable { selected = u }.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(Modifier.size(36.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                                    Text((u.displayName.ifBlank { u.username }).take(1).uppercase(), style = MaterialTheme.typography.labelLarge)
                                }
                                Spacer(Modifier.size(8.dp))
                                Column {
                                    Text(u.displayName.ifBlank { u.username }, style = MaterialTheme.typography.bodyMedium)
                                    Text("@", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                } else {
                    Text("Выдать подарок «» пользователю @?", style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            if (selected != null) TextButton(onClick = { onConfirm(selected!!) }) { Text("Выдать") }
        },
        dismissButton = {
            TextButton(onClick = { if (selected != null) selected = null else onDismiss() }) { Text(if (selected != null) "Назад" else "Отмена") }
        },
    )
}
