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

/** Лента постов для десктопа: вертикальный список с опросами и голосованием. */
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
                title = { Text("Лента") },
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
                    Spacer(Modifier.height(12.dp))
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

/** Карточка поста в ленте (десктоп). */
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
            .border(width = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .padding(16.dp),
    ) {
        Column(Modifier.fillMaxSize()) {
            // Автор
            Row(
                Modifier.clickable { onOpenProfile(post.authorId) }.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AsyncImage(
                    model = repo.avatarUrl(post.authorId),
                    contentDescription = null,
                    modifier = Modifier.size(32.dp).clip(RoundedCornerShape(16.dp)),
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(post.authorId, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        java.time.Instant.ofEpochMilli(post.createdAt).toString(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))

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
                        AsyncImage(
                            model = repo.avatarUrl(post.fileId),
                            contentDescription = null,
                            modifier = Modifier.fillMaxWidth().height(300.dp).clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Fit,
                        )
                    }
                }
                "video", "circle" -> {
                    Box(
                        Modifier.fillMaxWidth().height(300.dp).background(Color.Black).clip(RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("🎥", style = MaterialTheme.typography.displaySmall, color = Color.White)
                    }
                }
                else -> {
                    if (post.text.isNotBlank()) {
                        Text(post.text, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Реакции и комментарии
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
                    Text("💬", style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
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

/** Диалог создания поста (десктоп). */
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
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val canSend = !busy && when (type) {
        "text" -> text.isNotBlank()
        "poll" -> pollQuestion.isNotBlank() && pollOptions.count { it.isNotBlank() } >= 2
        else -> false
    }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Новый пост") },
        text = {
            Column(Modifier.width(400.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    TextButton(
                        onClick = { type = "text" },
                    ) {
                        if (type == "text") {
                            Text("Текст ●")
                        } else {
                            Text("Текст")
                        }
                    }
                    TextButton(
                        onClick = { type = "poll" },
                    ) {
                        if (type == "poll") {
                            Text("Опрос ●")
                        } else {
                            Text("Опрос")
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                when (type) {
                    "text" -> {
                        androidx.compose.material3.TextField(
                            value = text,
                            onValueChange = { text = it },
                            label = { Text("Текст поста") },
                            singleLine = false,
                            maxLines = 5,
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
                            Spacer(Modifier.height(8.dp))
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
                                Spacer(Modifier.height(4.dp))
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
