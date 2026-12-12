package app.ryzik.chat.ui.feed

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.ryzik.chat.RyzikApp
import app.ryzik.chat.data.FeedPage
import app.ryzik.chat.data.PollData
import app.ryzik.chat.data.Post
import app.ryzik.chat.data.userMessage
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

/** Лента постов для десктопа в стиле Flint / ВК-шортс: скругленные карточки, газетная иконка, больше вариантов. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    onBack: () -> Unit,
    onOpenProfile: (String) -> Unit,
    onOpenComments: (String) -> Unit,
) {
    val repo = RyzikApp.instance.repo
    val scope = rememberCoroutineScope()
    val posts by repo.feed.collectAsState(initial = emptyList<Post>())
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    var showComposer by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (posts.isEmpty()) {
            loading = true
            runCatching { repo.loadFeed(before = null, limit = 20) }.onFailure { error = it.userMessage() }
            loading = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("📰 Лента") },
                navigationIcon = { IconButton(onClick = onBack) { Text("←") } },
                actions = {
                    IconButton(onClick = { showComposer = true }) {
                        Text("+", style = MaterialTheme.typography.titleLarge)
                    }
                },
            )
        },
        floatingActionButton = {
            if (!showComposer) {
                FloatingActionButton(
                    onClick = { showComposer = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(50.dp),
                ) {
                    Text("+", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimary)
                }
            }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (error != null) {
                Text("Ошибка: $error", color = MaterialTheme.colorScheme.error)
            }
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = padding,
            ) {
                itemsIndexed(items = posts, key = { _, post -> post.id }) { _, post ->
                    PostCard(
                        post = post,
                        onOpenProfile = onOpenProfile,
                        onVote = { i -> scope.launch { repo.votePost(post.id, i) } },
                        onUnvote = { scope.launch { repo.unvotePost(post.id) } },
                        onOpenComments = onOpenComments,
                    )
                    Spacer(Modifier.height(14.dp))
                }
            }
            if (loading) {
                CircularProgressIndicator(Modifier.fillMaxWidth())
            }
        }
    }

    if (showComposer) {
        PostComposerDialog(
            onDismiss = { showComposer = false },
            onPostCreated = { showComposer = false; scope.launch { repo.loadFeed(before = null, limit = 20) } },
        )
    }
}

/** Карточка поста в ленте (десктоп, стиль Flint). */
@Composable
private fun PostCard(
    post: Post,
    onOpenProfile: (String) -> Unit,
    onVote: (Int) -> Unit,
    onUnvote: () -> Unit,
    onOpenComments: (String) -> Unit,
) {
    val repo = RyzikApp.instance.repo
    Box(
        Modifier
            .fillMaxWidth()
            .border(width = 1.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
            .clip(RoundedCornerShape(28.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .padding(18.dp),
    ) {
        Column(Modifier.fillMaxSize()) {
            // Автор + время
            Row(
                Modifier.clickable { onOpenProfile(post.authorId) }.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AsyncImage(
                    model = repo.avatarUrl(post.authorId),
                    contentDescription = null,
                    modifier = Modifier.size(36.dp).clip(RoundedCornerShape(18.dp)),
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(post.authorId, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        java.time.Instant.ofEpochMilli(post.createdAt).toString(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.weight(1f))
                TextButton(
                    onClick = { onOpenProfile(post.authorId) },
                ) {
                    Text("Профиль", style = MaterialTheme.typography.labelSmall)
                }
            }
            Spacer(Modifier.height(14.dp))

            // Контент
            when (post.type) {
                "poll" -> {
                    if (post.poll != null) {
                        PostPoll(
                            poll = post.poll,
                            myVote = post.pollVote,
                            voteCounts = post.pollVoteCounts,
                            onVote = onVote,
                            onUnvote = onUnvote,
                        )
                    }
                }
                "photo" -> {
                    if (post.fileId != null) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(320.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("📷", style = MaterialTheme.typography.displaySmall)
                        }
                    }
                }
                "video", "circle" -> {
                    Box(
                        Modifier.fillMaxWidth().height(320.dp).background(Color.Black).clip(RoundedCornerShape(24.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("🎥", style = MaterialTheme.typography.displaySmall, color = Color.White)
                    }
                }
                else -> {
                    if (post.text.isNotBlank()) {
                        Text(
                            post.text,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Нижняя панель: просмотры, лайк, комментарии
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("👁 ${post.views}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(Modifier.weight(1f)) {
                    if (post.type != "poll") {
                        TextButton(onClick = {}) {
                            Text("❤", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
                TextButton(
                    onClick = { onOpenComments(post.id) },
                ) {
                    Text("💬 Комментарии", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

/** Опрос: вопрос, варианты с прогресс-барами и голосованием (стиль Flint). */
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
            Column {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(option, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.width(8.dp))
                    Text("$count ($percent%)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(6.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    Box(
                        Modifier
                            .width(((percent / 100f) * 200f).dp)
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                    )
                    if (selected) {
                        Text(
                            "✓",
                            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 8.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

/** Диалог создания поста (десктоп, больше вариантов: текст, опрос, фото, видео). */
@Composable
private fun PostComposerDialog(
    onDismiss: () -> Unit,
    onPostCreated: () -> Unit,
) {
    val repo = RyzikApp.instance.repo
    val scope = rememberCoroutineScope()
    var type by remember { mutableStateOf("text") }
    var text by remember { mutableStateOf("") }
    var pollQuestion by remember { mutableStateOf("") }
    var pollOptions by remember { mutableStateOf(listOf("", "")) }
    var mediaType by remember { mutableStateOf<String?>(null) } // "photo" | "video" | null
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val canSend = !busy && when (type) {
        "text" -> text.isNotBlank()
        "poll" -> pollQuestion.isNotBlank() && pollOptions.count { it.isNotBlank() } >= 2
        "photo", "video" -> mediaType != null
        else -> false
    }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новый пост") },
        text = {
            Column(Modifier.width(460.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val types = listOf("text" to "Текст", "poll" to "Опрос", "photo" to "Фото", "video" to "Видео")
                    types.forEachIndexed { i, (t, label) ->
                        TextButton(
                            onClick = { type = t },
                        ) {
                            if (type == t) {
                                Text("$label ●")
                            } else {
                                Text(label)
                            }
                        }
                        if (i < types.size - 1) Spacer(Modifier.width(4.dp))
                    }
                }
                Spacer(Modifier.height(14.dp))
                when (type) {
                    "text" -> {
                        androidx.compose.material3.TextField(
                            value = text,
                            onValueChange = { text = it },
                            label = { Text("Текст поста") },
                            singleLine = false,
                            maxLines = 6,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    "poll" -> {
                        Column {
                            androidx.compose.material3.TextField(
                                value = pollQuestion,
                                onValueChange = { pollQuestion = it },
                                label = { Text("Вопрос опроса") },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(Modifier.height(10.dp))
                            pollOptions.forEachIndexed { i, option ->
                                Row {
                                    androidx.compose.material3.TextField(
                                        value = option,
                                        onValueChange = { v ->
                                            val list = pollOptions.toMutableList()
                                            list[i] = v
                                            pollOptions = list
                                        },
                                        label = { Text("Вариант ${i + 1}") },
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (pollOptions.size > 2) {
                                        IconButton(onClick = {
                                            val list = pollOptions.toMutableList()
                                            list.removeAt(i)
                                            pollOptions = list
                                        }) {
                                            Text("−")
                                        }
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                            }
                            if (pollOptions.size < 10) {
                                TextButton(onClick = {
                                    pollOptions = pollOptions + ""
                                }) {
                                    Text("+ Добавить вариант")
                                }
                            }
                        }
                    }
                    "photo", "video" -> {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(
                                    width = if (mediaType == type) 2.dp else 1.dp,
                                    color = if (mediaType == type) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(if (type == "photo") "📷 Фото будет добавлено" else "🎥 Видео будет добавлено")
                        }
                        Spacer(Modifier.height(10.dp))
                        Row {
                            TextButton(onClick = { mediaType = type }) {
                                Text("Прикрепить ${if (type == "photo") "фото" else "видео"}")
                            }
                            Spacer(Modifier.width(8.dp))
                            TextButton(onClick = { mediaType = null }) {
                                Text("Убрать")
                            }
                        }
                    }
                }
                if (error != null) {
                    Text(error!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    busy = true
                    error = null
                    val poll = if (type == "poll") {
                        PollData(
                            pollQuestion.trim(),
                            pollOptions.map { it.trim() }.filter { it.isNotEmpty() },
                        )
                    } else null
                    scope.launch {
                        runCatching {
                            repo.createPost(type, text.trim(), poll, "all")
                        }.onSuccess {
                            onPostCreated()
                        }.onFailure { e ->
                            error = e.userMessage()
                            busy = false
                        }
                    }
                },
                enabled = canSend,
            ) {
                if (busy) CircularProgressIndicator(Modifier.size(16.dp)) else Text("Опубликовать")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        },
    )
}
