package app.ryzik.chat.ui.feed

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.ryzik.chat.RyzikApp
import app.ryzik.chat.data.PollData
import app.ryzik.chat.data.userMessage
import coil.compose.AsyncImage
import kotlinx.coroutines.launch

/** Создание поста: текст, фото, видео, кружок или опрос; приватность — все или контакты. */
@Composable
fun PostComposer(onDismiss: () -> Unit) {
    val repo = RyzikApp.instance.repo
    val scope = rememberCoroutineScope()
    var type by remember { mutableStateOf("text") }
    var text by remember { mutableStateOf("") }
    var media by remember { mutableStateOf<Uri?>(null) }
    var pollQuestion by remember { mutableStateOf("") }
    var pollOptions by remember { mutableStateOf(listOf("", "")) }
    var contactsOnly by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { if (it != null) media = it }
    val mediaTypes = type == "photo" || type == "video" || type == "circle"
    val canSend = !busy && when (type) {
        "text" -> text.isNotBlank()
        "poll" -> pollQuestion.isNotBlank() && pollOptions.count { it.isNotBlank() } >= 2
        else -> media != null
    }

    fun publish() {
        busy = true
        error = null
        scope.launch {
            val poll = if (type == "poll") {
                PollData(pollQuestion.trim(), pollOptions.map { it.trim() }.filter { it.isNotEmpty() })
            } else null
            runCatching { repo.createPost(type, text.trim(), media, poll, if (contactsOnly) "contacts" else "all") }
                .onSuccess { busy = false; onDismiss() }
                .onFailure { busy = false; error = it.userMessage() }
        }
    }

    BackHandler { if (!busy) onDismiss() }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, "Закрыть") }
            Text(
                "Новый пост",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f).padding(start = 4.dp),
            )
            TextButton(onClick = { publish() }, enabled = canSend) {
                if (busy) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                else Text("Опубликовать")
            }
        }
        Spacer(Modifier.height(8.dp))

        // Тип поста.
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("text" to "Текст", "photo" to "Фото", "video" to "Видео", "circle" to "Кружок", "poll" to "Опрос")
                .forEach { (t, label) -> Chip(label, type == t) { type = t } }
        }
        Spacer(Modifier.height(12.dp))

        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            when (type) {
                "poll" -> {
                    TextField(
                        value = pollQuestion,
                        onValueChange = { pollQuestion = it },
                        placeholder = { Text("Вопрос") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors(),
                    )
                    Spacer(Modifier.height(8.dp))
                    pollOptions.forEachIndexed { i, option ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextField(
                                value = option,
                                onValueChange = { v -> pollOptions = pollOptions.toMutableList().also { it[i] = v } },
                                placeholder = { Text("Вариант ${i + 1}") },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                colors = fieldColors(),
                            )
                            if (pollOptions.size > 2) {
                                IconButton(onClick = { pollOptions = pollOptions.filterIndexed { j, _ -> j != i } }) {
                                    Icon(Icons.Rounded.Close, "Убрать вариант")
                                }
                            }
                        }
                    }
                    TextButton(
                        onClick = { if (pollOptions.size < 10) pollOptions = pollOptions + "" },
                        enabled = pollOptions.size < 10,
                    ) { Text("+ Добавить вариант") }
                }
                else -> TextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text(if (mediaTypes) "Подпись (необязательно)" else "Что нового? Упоминания — @username") },
                    modifier = Modifier.fillMaxWidth().height(160.dp),
                    colors = fieldColors(),
                )
            }

            // Медиа: выбираем фото или видео для публикации.
            if (mediaTypes) {
                Spacer(Modifier.height(12.dp))
                if (media == null) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)) }
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(Icons.Rounded.Add, null, Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Выбрать ${if (type == "photo") "фото" else "видео"}", style = MaterialTheme.typography.bodyMedium)
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(media, null, Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop)
                        Spacer(Modifier.width(12.dp))
                        Text(
                            if (type == "photo") "Фото выбрано" else "Видео выбрано",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        IconButton(onClick = { media = null }) { Icon(Icons.Rounded.Close, "Убрать") }
                    }
                }
            }
        }

        // Приватность: все или только контакты.
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Chip("Все", !contactsOnly) { contactsOnly = false }
            Chip("Контакты", contactsOnly) { contactsOnly = true }
        }
        error?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun Chip(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        label,
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    )
}

@Composable
private fun fieldColors() = TextFieldDefaults.colors(
    focusedIndicatorColor = Color.Transparent,
    unfocusedIndicatorColor = Color.Transparent,
)
