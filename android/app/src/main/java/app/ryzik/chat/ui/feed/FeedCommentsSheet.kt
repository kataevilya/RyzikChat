package app.ryzik.chat.ui.feed

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import app.ryzik.chat.RyzikApp
import app.ryzik.chat.data.PostComment
import app.ryzik.chat.data.userMessage
import app.ryzik.chat.ui.components.Avatar
import app.ryzik.chat.ui.components.formatTime
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun FeedCommentsSheet(postId: String, postAuthorId: String, onDismiss: () -> Unit) {
    val repo = RyzikApp.instance.repo
    val users by repo.users.collectAsState()
    val scope = rememberCoroutineScope()
    var comments by remember(postId) { mutableStateOf<List<PostComment>>(emptyList()) }
    var totalCount by remember(postId) { mutableStateOf(0) }
    var input by remember(postId) { mutableStateOf("") }
    var photo by remember(postId) { mutableStateOf<android.net.Uri?>(null) }
    var loading by remember(postId) { mutableStateOf(true) }
    var sending by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var loadError by remember(postId) { mutableStateOf<String?>(null) }
    val canPin = postAuthorId == repo.myId
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { photo = it }

    fun upsert(comment: PostComment) {
        val old = comments.firstOrNull { it.id == comment.id }
        if (old == null) totalCount += 1
        val next = if (old == null) comments + comment else comments.map { if (it.id == comment.id) comment else it }
        comments = next.sortedWith(compareByDescending<PostComment> { it.isPinned }.thenByDescending { it.createdAt })
    }

    suspend fun loadComments() {
        loading = true
        loadError = null
        runCatching { repo.postComments(postId) }
            .onSuccess { page -> comments = page.comments; totalCount = page.count }
            .onFailure { loadError = it.userMessage() }
        loading = false
    }

    LaunchedEffect(postId) { loadComments() }
    LaunchedEffect(postId) {
        repo.postCommentEvents.collect { comment -> if (comment.postId == postId) upsert(comment) }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier.fillMaxWidth().fillMaxHeight(0.88f).imePadding().navigationBarsPadding(),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Комментарии", style = MaterialTheme.typography.titleLarge)
                    Text(
                        totalCount.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, "Закрыть") }
            }
            when {
                loading -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                comments.isEmpty() && loadError != null -> Box(
                    Modifier.weight(1f).fillMaxWidth().padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Не удалось загрузить комментарии", style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(8.dp))
                        Text(loadError ?: "", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(12.dp))
                        TextButton(onClick = { scope.launch { loadComments() } }) {
                            Text("Повторить")
                        }
                    }
                }
                comments.isEmpty() -> Box(
                    Modifier.weight(1f).fillMaxWidth().padding(24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Пока нет комментариев. Напишите первым.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                else -> LazyColumn(
                    Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(comments, key = { it.id }) { comment ->
                        val author = comment.user ?: users[comment.userId]
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Avatar(
                                author?.displayName ?: comment.userId,
                                author?.avatarFileId?.let(repo::avatarUrl),
                                36.dp,
                            )
                            Spacer(Modifier.width(10.dp))
                            Surface(
                                Modifier.weight(1f),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                            ) {
                                Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            author?.displayName ?: "Пользователь",
                                            style = MaterialTheme.typography.labelLarge,
                                            modifier = Modifier.weight(1f),
                                            maxLines = 1,
                                        )
                                        Text(
                                            formatTime(comment.createdAt),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    if (comment.isPinned) {
                                        Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.PushPin, null, Modifier.size(13.dp), tint = MaterialTheme.colorScheme.primary)
                                            Spacer(Modifier.width(4.dp))
                                            Text("Закреплено автором", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                    if (comment.text.isNotBlank()) {
                                        Text(comment.text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
                                    }
                                    comment.fileId?.let { fileId ->
                                        Spacer(Modifier.height(8.dp))
                                        AsyncImage(
                                            model = repo.avatarUrl(fileId),
                                            contentDescription = "Фото в комментарии",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp).clip(RoundedCornerShape(12.dp)),
                                        )
                                    }
                                    Row(
                                        Modifier.fillMaxWidth().padding(top = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        IconButton(
                                            onClick = {
                                                scope.launch {
                                                    runCatching { repo.likePostComment(postId, comment.id, !comment.liked) }
                                                        .onSuccess(::upsert)
                                                        .onFailure { error = it.userMessage() }
                                                }
                                            },
                                            modifier = Modifier.size(34.dp),
                                        ) {
                                            Icon(
                                                if (comment.liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                                "Нравится комментарий",
                                                Modifier.size(18.dp),
                                                tint = if (comment.liked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        Text(comment.likes.toString(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Spacer(Modifier.weight(1f))
                                        if (canPin) {
                                            IconButton(
                                                onClick = {
                                                    scope.launch {
                                                        runCatching { repo.pinPostComment(postId, comment.id, !comment.isPinned) }
                                                            .onSuccess(::upsert)
                                                            .onFailure { error = it.userMessage() }
                                                    }
                                                },
                                                modifier = Modifier.size(34.dp),
                                            ) {
                                                Icon(
                                                    Icons.Rounded.PushPin,
                                                    if (comment.isPinned) "Открепить" else "Закрепить",
                                                    Modifier.size(18.dp),
                                                    tint = if (comment.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            error?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp))
            }
            photo?.let { uri ->
                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = uri,
                        contentDescription = "Фото для комментария",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(56.dp).clip(RoundedCornerShape(10.dp)),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Фото прикреплено", Modifier.weight(1f), style = MaterialTheme.typography.labelMedium)
                    IconButton(onClick = { photo = null }) { Icon(Icons.Rounded.Close, "Убрать фото") }
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    enabled = !sending,
                    onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                ) { Icon(Icons.Rounded.AddPhotoAlternate, "Добавить фото", tint = MaterialTheme.colorScheme.onSurfaceVariant) }
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it.take(2000) },
                    placeholder = { Text("Написать комментарий") },
                    shape = RoundedCornerShape(22.dp),
                    maxLines = 4,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    enabled = (input.isNotBlank() || photo != null) && !sending,
                    onClick = {
                        val text = input.trim()
                        val selectedPhoto = photo
                        sending = true
                        error = null
                        scope.launch {
                            runCatching {
                                val fileId = selectedPhoto?.let { repo.uploadPostCommentPhoto(it) }
                                repo.sendPostComment(postId, text, fileId)
                            }.onSuccess {
                                upsert(it)
                                input = ""
                                photo = null
                            }.onFailure { error = it.userMessage() }
                            sending = false
                        }
                    },
                ) {
                    if (sending) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    else Icon(Icons.AutoMirrored.Rounded.Send, "Отправить комментарий", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
