package app.ryzik.chat.ui.feed

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.darkColorScheme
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
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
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
import app.ryzik.chat.ui.components.Avatar
import app.ryzik.chat.ui.components.formatTime
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

/** Долгое нажатие открывает панель реакций. */
private val REACTIONS = listOf("❤️", "👍", "🔥", "😂", "😮", "😢", "😡")

/** Лента постов на весь экран: свайп вверх/вниз, как в клипах ВК или шортсах. */
@Composable
fun FeedScreen(onBack: () -> Unit, onOpenProfile: (String) -> Unit) {
    val repo = RyzikApp.instance.repo
    val feed by repo.feed.collectAsState()
    val loading by repo.feedLoading.collectAsState()
    var composing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { if (feed.isEmpty()) repo.loadFeed() }

    val pagerState = rememberPagerState { feed.size }
    // Почти досвайпили до конца — подгружаем старые посты.
    LaunchedEffect(pagerState, feed.size) {
        snapshotFlow { pagerState.currentPage to feed.size }
            .collect { (page, size) -> if (size > 0 && page >= size - 3) repo.loadOlderFeed() }
    }
    // Новый пост сверху не должен сдвигать текущий, а удалённый — выкидывать за границы.
    var lastFirst by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(feed) {
        val prev = lastFirst
        lastFirst = feed.firstOrNull()?.id
        if (feed.isEmpty()) return@LaunchedEffect
        if (prev != null && prev != lastFirst) {
            val index = feed.indexOfFirst { it.id == prev }
            if (index >= 0 && index != pagerState.currentPage) pagerState.scrollToPage(index)
        }
        if (pagerState.currentPage > feed.size - 1) pagerState.scrollToPage(feed.size - 1)
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        when {
            feed.isEmpty() && loading -> CircularProgressIndicator(
                Modifier.align(Alignment.Center),
                color = Color.White,
            )
            feed.isEmpty() -> Column(
                Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(Icons.Rounded.Newspaper, null, Modifier.size(56.dp), tint = Color.White.copy(alpha = 0.7f))
                Spacer(Modifier.height(12.dp))
                Text("Пока пусто", color = Color.White, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Нажми «карандаш», чтобы опубликовать первый пост",
                    color = Color.White.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            else -> VerticalPager(
                state = pagerState,
                key = { feed[it].id },
                modifier = Modifier.fillMaxSize(),
            ) { page ->
                ShortsPost(feed[page], active = pagerState.currentPage == page, onOpenProfile = onOpenProfile)
            }
        }

        // Верхняя панель поверх ленты.
        Row(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Назад", tint = Color.White) }
            Text(
                "Лента",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f).padding(start = 4.dp),
            )
            IconButton(onClick = { composing = true }) { Icon(Icons.Rounded.Edit, "Написать пост", tint = Color.White) }
        }
    }

    if (composing) PostComposer(onDismiss = { composing = false })
}

/** Один пост на весь экран: контент, оверлеи, реакции и просмотры. */
@Composable
private fun ShortsPost(post: Post, active: Boolean, onOpenProfile: (String) -> Unit) {
    val repo = RyzikApp.instance.repo
    val users by repo.users.collectAsState()
    val myId = repo.myId
    val author = users[post.authorId]
    val scope = rememberCoroutineScope()
    var reacting by remember { mutableStateOf(false) }
    var showViewers by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }

    LaunchedEffect(post.id) { repo.viewPost(post) }

    if (editing) EditPostDialog(post) { editing = false }
    if (deleting) DeletePostDialog(post) { deleting = false }
    if (showViewers) ViewersSheet(post.id) { showViewers = false }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        // Контент на весь экран; долгое нажатие — панель реакций.
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(post.id) { detectTapGestures(onLongPress = { reacting = true }) },
            contentAlignment = Alignment.Center,
        ) {
            when (post.type) {
                "photo" -> AsyncImage(
                    repo.avatarUrl(post.fileId),
                    null,
                    Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit,
                )
                "video", "circle" -> ShortsVideo(repo.avatarUrl(post.fileId), active, post.type == "circle")
                "poll" -> Box(Modifier.fillMaxSize().padding(horizontal = 24.dp), contentAlignment = Alignment.Center) {
                    DarkTheme {
                        PostPoll(
                            poll = post.poll,
                            myVote = post.pollVote,
                            voteCounts = post.pollVoteCounts,
                            onVote = { i -> scope.launch { repo.votePost(post.id, i) } },
                            onUnvote = { scope.launch { repo.unvotePost(post.id) } },
                        )
                    }
                }
                else -> Box(Modifier.fillMaxSize().padding(horizontal = 24.dp), contentAlignment = Alignment.Center) {
                    PostText(post.text, onOpenProfile, Color.White, MaterialTheme.typography.titleLarge)
                }
            }
        }

        // Затемнения сверху и снизу, чтобы текст читался поверх медиа.
        Box(
            Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(110.dp)
                .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.55f), Color.Transparent))),
        )
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(280.dp)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f)))),
        )

        // Нижний блок: автор, подпись, реакции.
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.80f)
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 8.dp, bottom = 16.dp),
        ) {
            Row(
                Modifier.clickable { onOpenProfile(post.authorId) },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Avatar(author?.displayName ?: "…", author?.avatarFileId?.let { repo.avatarUrl(it) }, 36.dp)
                Spacer(Modifier.width(10.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            author?.displayName ?: "…",
                            color = Color.White,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (author?.verified == true) {
                            Spacer(Modifier.width(3.dp))
                            Icon(Icons.Rounded.Verified, null, Modifier.size(14.dp), tint = Color.White)
                        }
                        if (post.privacy == "contacts") {
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.Rounded.Contacts, "Только контакты", Modifier.size(14.dp), tint = Color.White.copy(alpha = 0.8f))
                        }
                    }
                    val time = formatTime(post.createdAt) + if (post.editedAt != null) " · изм." else ""
                    Text(time, color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.labelSmall)
                }
            }

            // Подпись под фото/видео.
            if (post.type != "text" && post.type != "poll" && post.text.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                PostText(post.text, onOpenProfile, Color.White)
            }

            // Панель реакций: появляется по долгому нажатию.
            AnimatedVisibility(reacting) {
                Row(
                    Modifier.padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    REACTIONS.forEach { e ->
                        val chosen = post.myReaction == e
                        Text(
                            e,
                            fontSize = 22.sp,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (chosen) Color.White.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.16f))
                                .clickable {
                                    reacting = false
                                    scope.launch { runCatching { repo.reactPost(post.id, if (chosen) null else e) } }
                                }
                                .padding(8.dp),
                        )
                    }
                }
            }

            // Сводка реакций.
            if (post.reactions.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    post.reactions.take(5).forEach { r ->
                        val chosen = post.myReaction == r.emoji
                        Row(
                            Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (chosen) Color.White.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.16f))
                                .clickable {
                                    scope.launch { runCatching { repo.reactPost(post.id, if (chosen) null else r.emoji) } }
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(r.emoji, style = MaterialTheme.typography.labelMedium)
                            Spacer(Modifier.width(4.dp))
                            Text(r.count.toString(), color = Color.White, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }

        // Правый рельс: реакция, просмотры, меню автора.
        Column(
            Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 10.dp, bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { reacting = !reacting },
            ) {
                Text(post.myReaction ?: "❤️", fontSize = 26.sp)
                val total = post.reactions.sumOf { it.count }
                if (total > 0) Text(total.toString(), color = Color.White, style = MaterialTheme.typography.labelSmall)
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable(enabled = post.authorId == myId) { showViewers = true },
            ) {
                Icon(Icons.Rounded.RemoveRedEye, null, Modifier.size(24.dp), tint = Color.White)
                Text(post.views.toString(), color = Color.White, style = MaterialTheme.typography.labelSmall)
            }
            if (post.authorId == myId) {
                var menu by remember { mutableStateOf(false) }
                Box {
                    IconButton(onClick = { menu = true }) { Icon(Icons.Rounded.MoreVert, "Ещё", tint = Color.White) }
                    DropdownMenu(menu, onDismissRequest = { menu = false }) {
                        if (post.type != "poll") {
                            DropdownMenuItem(
                                text = { Text("Изменить") },
                                leadingIcon = { Icon(Icons.Rounded.Edit, null) },
                                onClick = { menu = false; editing = true },
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Удалить") },
                            leadingIcon = { Icon(Icons.Rounded.Delete, null) },
                            onClick = { menu = false; deleting = true },
                        )
                    }
                }
            }
        }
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
@Composable
private fun DarkTheme(content: @Composable () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = scheme.primary,
            secondary = scheme.secondary,
            tertiary = scheme.tertiary,
        ),
        typography = MaterialTheme.typography,
        shapes = MaterialTheme.shapes,
        content = content,
    )
}

/** Текст поста: @упоминания подсвечиваются и открывают профиль. */
@Composable
private fun PostText(
    text: String,
    onOpenProfile: (String) -> Unit,
    color: Color = Color.Unspecified,
    style: TextStyle = MaterialTheme.typography.bodyLarge,
) {
    val repo = RyzikApp.instance.repo
    val scope = rememberCoroutineScope()
    val linkColor = MaterialTheme.colorScheme.primary
    val annotated = buildAnnotatedString {
        val regex = Regex("@\\w+")
        var last = 0
        for (m in regex.findAll(text)) {
            append(text.substring(last, m.range.first))
            val username = m.value.substring(1)
            withLink(
                LinkAnnotation.Clickable(username, TextLinkStyles(SpanStyle(color = linkColor, fontWeight = FontWeight.Medium))) {
                    scope.launch {
                        val user = runCatching { repo.searchUsers(username) }.getOrNull()
                            ?.firstOrNull { it.username.equals(username, ignoreCase = true) }
                        if (user != null) onOpenProfile(user.id)
                    }
                },
            ) { append(m.value) }
            last = m.range.last + 1
        }
        append(text.substring(last))
    }
    Text(annotated, style = style, color = color)
}

/** Опрос: вопрос, варианты с подсчётом голосов и возможность проголосовать. */
@Composable
private fun PostPoll(
    poll: PollData?,
    myVote: Int?,
    voteCounts: List<Int>,
    onVote: (Int) -> Unit,
    onUnvote: () -> Unit,
) {
    if (poll == null) return
    val total = voteCounts.sum()
    Column {
        Text(poll.question, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(12.dp))
        poll.options.forEachIndexed { index, option ->
            val count = if (index < voteCounts.size) voteCounts[index] else 0
            val selected = myVote == index
            val percent = if (total > 0) (count * 100 / total) else 0
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable(onClick = { if (selected) onUnvote() else onVote(index) })
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    option,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant),
                )
                Row(
                    Modifier.padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("$count ($percent%)", style = MaterialTheme.typography.labelMedium)
                    if (selected) {
                        Text(
                            "✓",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(start = 4.dp),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
        }
    }
}

/** Кто посмотрел: список видит только автор поста. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ViewersSheet(postId: String, onDismiss: () -> Unit) {
    val repo = RyzikApp.instance.repo
    var viewers by remember { mutableStateOf<List<PostViewer>?>(null) }
    LaunchedEffect(postId) { viewers = runCatching { repo.postViewers(postId) }.getOrDefault(emptyList()) }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Text("Просмотры", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
        val list = viewers
        if (list == null) {
            LinearProgressIndicator(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp))
        } else if (list.isEmpty()) {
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
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Изменить пост") },
        text = {
            TextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text("Текст поста") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onDismiss()
                    scope.launch { runCatching { repo.editPost(post.id, text.trim(), post.privacy) } }
                },
                enabled = text.isNotBlank(),
            ) { Text("Сохранить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}

/** Подтверждение удаления поста. */
@Composable
private fun DeletePostDialog(post: Post, onDismiss: () -> Unit) {
    val repo = RyzikApp.instance.repo
    val scope = rememberCoroutineScope()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Удалить пост?") },
        text = { Text("Его не вернуть.") },
        confirmButton = {
            TextButton(onClick = {
                onDismiss()
                scope.launch { runCatching { repo.deletePost(post.id) } }
            }) { Text("Удалить") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отмена") } },
    )
}
