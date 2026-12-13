package app.ryzik.chat.ui.feed

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.ryzik.chat.RyzikApp
import app.ryzik.chat.data.Chat
import app.ryzik.chat.data.Post
import app.ryzik.chat.data.userMessage
import app.ryzik.chat.ui.components.Avatar
import kotlinx.coroutines.launch

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun FeedShareSheet(post: Post, onDismiss: () -> Unit) {
    val repo = RyzikApp.instance.repo
    val chats by repo.chats.collectAsState()
    val scope = rememberCoroutineScope()
    var sendingTo by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val targets = chats.filter { it.type == "direct" && !it.peerBlocked }

    fun send(chat: Chat, favorite: Boolean = false) {
        if (sendingTo != null) return
        sendingTo = chat.id
        error = null
        scope.launch {
            runCatching {
                if (favorite) repo.savePostToFavorites(post) else repo.sharePostToChat(post, chat.id)
            }.onSuccess { onDismiss() }
                .onFailure { error = it.userMessage() }
            sendingTo = null
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.fillMaxWidth().heightIn(max = 680.dp).navigationBarsPadding()) {
            Text("Поделиться постом", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
            ) {
                Column(Modifier.padding(14.dp)) {
                    Text(
                        post.text.ifBlank { when (post.type) { "photo" -> "Фото"; "video", "circle" -> "Видео"; "poll" -> post.poll?.question.orEmpty(); else -> "Пост из ленты" } },
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("Пост будет отправлен как сообщение в выбранный чат", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            val saved = repo.savedChat()
            if (saved != null) {
                ListItem(
                    headlineContent = { Text("Избранное") },
                    supportingContent = { Text("Сохранить пост для себя") },
                    leadingContent = { Avatar("Избранное", null, 42.dp, saved = true) },
                    trailingContent = {
                        if (sendingTo == saved.id) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        else Icon(Icons.Rounded.Bookmark, null, tint = MaterialTheme.colorScheme.primary)
                    },
                    modifier = Modifier.clickable(enabled = sendingTo == null) { send(saved, favorite = true) },
                )
            }
            Text("Личные чаты", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
            if (targets.isEmpty()) {
                Text("Пока нет личных чатов для отправки", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 20.dp, vertical = 20.dp))
            } else {
                LazyColumn(Modifier.fillMaxWidth().heightIn(max = 420.dp)) {
                    items(targets, key = { it.id }) { chat ->
                        val peer = repo.peerOf(chat)
                        ListItem(
                            headlineContent = { Text(peer?.displayName ?: repo.chatTitle(chat), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            supportingContent = { Text(if (peer?.online == true) "В сети" else "Отправить в личные сообщения", maxLines = 1) },
                            leadingContent = { Avatar(peer?.displayName ?: repo.chatTitle(chat), repo.avatarUrl(peer?.avatarFileId), 42.dp) },
                            trailingContent = {
                                if (sendingTo == chat.id) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                                else Icon(Icons.Rounded.Share, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            },
                            modifier = Modifier.clickable(enabled = sendingTo == null) { send(chat) },
                        )
                    }
                }
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) }
            Spacer(Modifier.height(20.dp))
        }
    }
}
