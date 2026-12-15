package app.ryzik.chat.ui.feed

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.HowToVote
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import app.ryzik.chat.RyzikApp
import app.ryzik.chat.data.PollData
import app.ryzik.chat.data.Post
import app.ryzik.chat.data.PostViewer
import app.ryzik.chat.data.userMessage
import app.ryzik.chat.ui.components.Avatar
import app.ryzik.chat.ui.components.formatTime
import app.ryzik.chat.ui.home.GiftCalendarCard
import app.ryzik.chat.ui.home.NewYearCountdownCard
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

/** Familiar, readable social timeline with full-width post actions. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(onBack: () -> Unit, onOpenProfile: (String) -> Unit) {
    val repo = RyzikApp.instance.repo
    val feed by repo.feed.collectAsState()
    val loading by repo.feedLoading.collectAsState()
    val loadError by repo.loadError.collectAsState()
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var composing by remember { mutableStateOf(false) }
    var commentsPostId by remember { mutableStateOf<String?>(null) }
    var sharingPost by remember { mutableStateOf<Post?>(null) }

    LaunchedEffect(Unit) { if (feed.isEmpty()) repo.loadFeed() }
    LaunchedEffect(listState, feed.size) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
        }.collect { lastVisible ->
            if (feed.isNotEmpty() && lastVisible >= feed.size - 3) repo.loadOlderFeed()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Лента") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Назад") } },
                actions = { IconButton(onClick = { composing = true }) { Icon(Icons.Rounded.Edit, "Новый пост") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { insets ->
        Column(Modifier.fillMaxSize().padding(insets)) {
            NewYearCountdownCard(
                Modifier.padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 4.dp)
            )
            GiftCalendarCard(
                Modifier.padding(start = 16.dp, top = 0.dp, end = 16.dp, bottom = 4.dp)
            )
            PullToRefreshBox(
                isRefreshing = loading && feed.isNotEmpty(),
                onRefresh = { scope.launch { repo.loadFeed() } },
                modifier = Modifier.fillMaxSize(),
            ) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 136.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                if (feed.isEmpty() && loading) item(key = "loading") {
                    Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(Modifier.size(32.dp))
                    }
                }
                if (feed.isEmpty() && !loading && loadError != null) item(key = "error") {
                    Column(
                        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 64.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(Icons.Rounded.Newspaper, null, Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(12.dp))
                        Text("Не удалось загрузить ленту", style = MaterialTheme.typography.titleLarge)
                        Text(loadError ?: "", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        TextButton(onClick = { repo.retryLoad() }) { Text("Повторить") }
                    }
                }
                if (feed.isEmpty() && !loading && loadError == null) item(key = "empty") {
                    Column(
                        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 64.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(Icons.Rounded.Newspaper, null, Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(12.dp))
                        Text("Лента пока пуста", style = MaterialTheme.typography.titleLarge)
                        Text("Поделитесь новостью, фото или задайте вопрос.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        TextButton(onClick = { composing = true }) { Text("Создать первый пост") }
                    }
                }
                itemsIndexed(feed, key = { _, post -> post.id }) { index, post ->
                    FeedPostCard(
                        post = post,
                        active = listState.firstVisibleItemIndex == index,
                        onOpenProfile = onOpenProfile,
                        onOpenComments = { commentsPostId = it },
                        onShare = { sharingPost = it },
                    )
                }
                if (loading && feed.isNotEmpty()) item(key = "loading-more") {
                    Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(Modifier.size(24.dp))
                    }
                }
                if (!loading && feed.isNotEmpty()) item(key = "end-space") { Spacer(Modifier.height(48.dp)) }
            }
        }
        }
    }
    if (composing) PostComposer(onDismiss = { composing = false })
    commentsPostId?.let { id ->
        val authorId = feed.firstOrNull { it.id == id }?.authorId.orEmpty()
        FeedCommentsSheet(id, authorId) { commentsPostId = null }
    }
    sharingPost?.let { post -> FeedShareSheet(post) { sharingPost = null } }
}

/** One post card groups its author, content, poll and actions into a scannable unit. */
@Composable
private fun FeedPostCard(post: Post, active: Boolean, onOpenProfile: (String) -> Unit, onOpenComments: (String) -> Unit, onShare: (Post) -> Unit) {
    val repo = RyzikApp.instance.repo
    val users by repo.users.collectAsState()
    val author = users[post.authorId]
    val scope = rememberCoroutineScope()
    var menu by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }
    var showViewers by remember { mutableStateOf(false) }
    var savingFavorite by remember { mutableStateOf(false) }
    var savedToFavorites by remember(post.id) { mutableStateOf(false) }
    var actionError by remember { mutableStateOf<String?>(null) }
    val likes = post.reactions.filter { it.emoji == "❤️" }.sumOf { it.count }
    val liked = post.myReaction == "❤️"

    LaunchedEffect(post.id) { runCatching { repo.viewPost(post) } }
    if (editing) EditPostDialog(post) { editing = false }
    if (deleting) DeletePostDialog(post) { deleting = false }
    if (showViewers) ViewersSheet(post.id) { showViewers = false }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(author?.displayName ?: "…", author?.avatarFileId?.let(repo::avatarUrl), 44.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            author?.displayName ?: "…",
                            modifier = Modifier.clickable { onOpenProfile(post.authorId) },
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (author?.verified == true) {
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Rounded.Verified, "Проверенный профиль", Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Text(
                        formatTime(post.createdAt) +
                            (if (post.editedAt != null) " · изменено" else "") +
                            (if (post.privacy == "contacts") " · только контакты" else ""),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    enabled = !savingFavorite && !savedToFavorites,
                    onClick = {
                        savingFavorite = true
                        actionError = null
                        scope.launch {
                            runCatching { repo.savePostToFavorites(post) }
                                .onSuccess { savedToFavorites = true }
                                .onFailure { actionError = it.userMessage() }
                            savingFavorite = false
                        }
                    },
                ) {
                    if (savingFavorite) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    else Icon(
                        Icons.Rounded.Bookmark,
                        if (savedToFavorites) "Сохранено в Избранное" else "В Избранное",
                        tint = if (savedToFavorites) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (post.authorId == repo.myId) {
                    Box {
                        IconButton(onClick = { menu = true }) { Icon(Icons.Rounded.MoreVert, "Действия с постом") }
                        DropdownMenu(menu, onDismissRequest = { menu = false }) {
                            if (post.type != "poll") DropdownMenuItem(
                                text = { Text("Изменить") },
                                leadingIcon = { Icon(Icons.Rounded.Edit, null) },
                                onClick = { menu = false; editing = true },
                            )
                            DropdownMenuItem(
                                text = { Text("Удалить") },
                                leadingIcon = { Icon(Icons.Rounded.Delete, null) },
                                onClick = { menu = false; deleting = true },
                            )
                        }
                    }
                }
            }

            if (post.text.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(post.text, style = MaterialTheme.typography.bodyLarge)
            }

            when (post.type) {
                "photo" -> {
                    Spacer(Modifier.height(12.dp))
                    AsyncImage(
                        model = repo.avatarUrl(post.fileId),
                        contentDescription = "Фото в публикации",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp).aspectRatio(0.9f)
                            .clip(RoundedCornerShape(16.dp)),
                    )
                }
                "video", "circle" -> {
                    Spacer(Modifier.height(12.dp))
                    Box(Modifier.fillMaxWidth().heightIn(max = 420.dp).aspectRatio(if (post.type == "circle") 1f else 0.78f)
                        .clip(RoundedCornerShape(16.dp)).background(Color.Black), contentAlignment = Alignment.Center) {
                        ShortsVideo(repo.avatarUrl(post.fileId), active, post.type == "circle")
                    }
                }
                "poll" -> {
                    Spacer(Modifier.height(12.dp))
                    PostPoll(post)
                }
            }

            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = {
                        scope.launch {
                            actionError = null
                            runCatching { repo.reactPost(post.id, if (liked) null else "❤️") }
                                .onFailure { actionError = it.userMessage() }
                        }
                    }) {
                        Icon(
                            if (liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            "Нравится",
                            tint = if (liked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(likes.toString(), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onOpenComments(post.id) }) {
                        Icon(Icons.Rounded.ChatBubbleOutline, "Комментарии", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(post.comments.toString(), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = { onShare(post) }) { Icon(Icons.Rounded.Share, "Поделиться", tint = MaterialTheme.colorScheme.onSurfaceVariant) }
                Spacer(Modifier.weight(1f))
                if (post.authorId == repo.myId) {
                    Row(Modifier.clickable { showViewers = true }.padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.RemoveRedEye, "Просмотры", Modifier.size(17.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(4.dp))
                        Text(post.views.toString(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            actionError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        }
    }
}

/** A single-choice poll. The server stores a vote and returns live counts to each viewer. */
@Composable
private fun PostPoll(post: Post) {
    val poll = post.poll ?: return
    val repo = RyzikApp.instance.repo
    val scope = rememberCoroutineScope()
    var busy by remember(post.id) { mutableStateOf(false) }
    var error by remember(post.id) { mutableStateOf<String?>(null) }
    val counts = poll.options.indices.map { post.pollVoteCounts.getOrElse(it) { 0 } }
    val total = counts.sum()
    val showResults = post.pollVote != null || post.authorId == repo.myId

    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.HowToVote, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Text("Опрос", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(8.dp))
        Text(poll.question, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        poll.options.forEachIndexed { index, option ->
            val votes = counts[index]
            val selected = post.pollVote == index
            val fraction = if (total == 0) 0f else votes.toFloat() / total
            Row(
                Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(12.dp))
                    .background(if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface)
                    .selectable(
                        selected = selected,
                        enabled = !busy,
                        role = androidx.compose.ui.semantics.Role.RadioButton,
                        onClick = {
                            busy = true
                            error = null
                            scope.launch {
                                runCatching {
                                    if (selected) repo.unvotePost(post.id) else repo.votePost(post.id, index)
                                }
                                    .onFailure { error = it.userMessage() }
                                busy = false
                            }
                        },
                    ).padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(selected = selected, onClick = null, enabled = !busy)
                Spacer(Modifier.width(4.dp))
                Column(Modifier.weight(1f).padding(vertical = 4.dp)) {
                    Text(option, style = MaterialTheme.typography.bodyMedium)
                    if (showResults) {
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { fraction },
                            modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        )
                    }
                }
                if (showResults) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (total == 0) "0%" else "${(fraction * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        if (busy) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = 8.dp))
        error?.let { Text(it, Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        Text(
            if (total == 1) "1 голос" else if (total in 2..4) "$total голоса" else "$total голосов",
            Modifier.padding(start = 4.dp, top = 8.dp),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Видео на весь экран (кружок — кругом по центру): играет само, тап — пауза. */
@Composable
private fun ShortsVideo(url: String?, active: Boolean, circle: Boolean) {
    val context = LocalContext.current
    var paused by remember { mutableStateOf(false) }
    val player = remember(url) {
        ExoPlayer.Builder(context).build().apply {
            if (url != null) setMediaItem(MediaItem.fromUri(url))
            repeatMode = Player.REPEAT_MODE_ALL
            prepare()
        }
    }
    DisposableEffect(player) { onDispose { player.release() } }
    LaunchedEffect(active, paused) { player.playWhenReady = active && !paused }

    Box(
        Modifier.fillMaxSize().clickable { paused = !paused },
        contentAlignment = Alignment.Center,
    ) {
        AndroidView(
            factory = { PlayerView(it).apply { this.player = player; useController = false } },
            modifier = if (circle) {
                Modifier.fillMaxWidth(0.7f).aspectRatio(1f).clip(CircleShape)
            } else {
                Modifier.fillMaxSize()
            },
        )
        if (paused) {
            Icon(
                Icons.Rounded.PlayCircle,
                "Играть",
                Modifier.size(64.dp),
                tint = Color.White.copy(alpha = 0.9f),
            )
        }
    }
}

/** Тёмное оформление для оверлеев поверх медиа. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ViewersSheet(postId: String, onDismiss: () -> Unit) {
    val repo = RyzikApp.instance.repo
    var viewers by remember { mutableStateOf<List<PostViewer>?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(postId) {
        runCatching { repo.postViewers(postId) }
            .onSuccess { viewers = it }
            .onFailure { error = it.userMessage(); viewers = emptyList() }
    }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Text("Просмотры", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
        if (error != null) {
            Text(error!!, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
        }
        val list = viewers
        if (list == null) {
            LinearProgressIndicator(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp))
        } else if (error == null && list.isEmpty()) {
            Text(
                "Пока никто не смотрел",
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            LazyColumn(Modifier.fillMaxWidth().heightIn(max = 420.dp)) {
                items(list, key = { it.user.id }) { v ->
                    Row(
                        Modifier.fillMaxWidth().clickable(onClick = onDismiss).padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Avatar(v.user.displayName, v.user.avatarFileId?.let { repo.avatarUrl(it) }, 36.dp)
                        Spacer(Modifier.width(12.dp))
                        Text(v.user.displayName, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                        Text(formatTime(v.viewedAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

/** Диалог редактирования: текст (или подпись) поста. */
@Composable
private fun EditPostDialog(post: Post, onDismiss: () -> Unit) {
    val repo = RyzikApp.instance.repo
    val scope = rememberCoroutineScope()
    var text by remember { mutableStateOf(post.text) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = { if (!saving) onDismiss() },
        title = { Text("Изменить пост") },
        text = {
            Column {
            TextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text("Текст поста") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )
        
            if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    saving = true
                    error = null
                    scope.launch {
                        runCatching { repo.editPost(post.id, text.trim(), post.privacy) }
                            .onSuccess { onDismiss() }
                            .onFailure { error = it.userMessage(); saving = false }
                    }
                },
                enabled = text.isNotBlank() && !saving,
            ) { if (saving) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !saving) { Text("Отмена") } },
    )
}

/** Подтверждение удаления поста. */
@Composable
private fun DeletePostDialog(post: Post, onDismiss: () -> Unit) {
    val repo = RyzikApp.instance.repo
    val scope = rememberCoroutineScope()
    var deleting by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = { if (!deleting) onDismiss() },
        title = { Text("Удалить пост?") },
        text = { Column { Text("Его не вернуть."); if (error != null) { Spacer(Modifier.height(8.dp)); Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) } } },
                confirmButton = {
            TextButton(
                onClick = {
                    deleting = true
                    error = null
                    scope.launch {
                        runCatching { repo.deletePost(post.id) }
                            .onSuccess { onDismiss() }
                            .onFailure { error = it.userMessage(); deleting = false }
                    }
                },
                enabled = !deleting,
            ) { if (deleting) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("Удалить") }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !deleting) { Text("Отмена") } },
    )
}
