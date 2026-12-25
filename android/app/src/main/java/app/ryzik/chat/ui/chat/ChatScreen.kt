package app.ryzik.chat.ui.chat

import app.ryzik.chat.ui.theme.progressiveEdgeBlur

import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.HideImage
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.WavingHand
import app.ryzik.chat.notify.Notifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.ButtonDefaults
import kotlinx.coroutines.delay
import app.ryzik.chat.ui.components.formatDuration
import app.ryzik.chat.ui.chats.subscribersText
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CropSquare
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Call
import androidx.core.content.ContextCompat
import android.content.pm.PackageManager
import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.InsertDriveFile
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Photo
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.SmallFloatingActionButton
import app.ryzik.chat.ui.theme.ChatGlassSurface as Surface
import app.ryzik.chat.ui.theme.LocalChatBackdrop
import androidx.compose.runtime.CompositionLocalProvider
import com.kashif_e.backdrop.backdrops.rememberLayerBackdrop
import com.kashif_e.backdrop.backdrops.layerBackdrop
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ryzik.chat.RyzikApp
import app.ryzik.chat.data.AppSettings
import app.ryzik.chat.data.AuthState
import app.ryzik.chat.data.SendStatus
import app.ryzik.chat.data.UiMessage
import app.ryzik.chat.data.Readers
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import app.ryzik.chat.data.userMessage
import app.ryzik.chat.ui.components.Avatar
import app.ryzik.chat.ui.components.VerifiedMark
import app.ryzik.chat.ui.stories.StreakBadge
import app.ryzik.chat.ui.stories.StreakInfoDialog
import app.ryzik.chat.ui.components.BadgeIcons
import app.ryzik.chat.ui.components.TypingDots
import app.ryzik.chat.ui.components.formatDay
import app.ryzik.chat.ui.components.formatLastSeen
import app.ryzik.chat.ui.components.isSameDay
import app.ryzik.chat.ui.theme.wallpaperColors
import app.ryzik.chat.ui.theme.WallpaperBackground
import app.ryzik.chat.ui.theme.WallpaperPicker
import app.ryzik.chat.ui.ai.AiAssistantSheet
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch
import app.ryzik.chat.ui.flux.FluxIcon
import app.ryzik.chat.ui.flux.formatFlux

val QuickReactions = listOf("тЭдя╕П", "ЁЯСН", "ЁЯШВ", "ЁЯФе", "ЁЯШо", "ЁЯШв", "ЁЯОЙ", "ЁЯСО", "ЁЯЩП", "ЁЯдЭ")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    chatId: String,
    onBack: () -> Unit,
    onOpenInfo: () -> Unit,
    onOpenMedia: (String) -> Unit,
    onOpenProfile: (String) -> Unit = {},
    onOpenChat: (String) -> Unit = {},
    onOpenComments: (String) -> Unit = {},
) {
    val app = RyzikApp.instance
    val repo = app.repo
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val chats by repo.chats.collectAsState()
    val chat = chats.firstOrNull { it.id == chatId }
    val messages by repo.messagesOf(chatId).collectAsState()
    val users by repo.users.collectAsState()
    val typing by repo.typing.collectAsState()
    val readStates by repo.readStates.collectAsState()
    val auth by repo.auth.collectAsState()
    val settings by app.prefs.settings.collectAsState(initial = AppSettings())
    val myId = (auth as? AuthState.LoggedIn)?.me?.id
    var streakInfo by remember { mutableStateOf(false) }
    if (streakInfo && chat != null) StreakInfoDialog(chat, myId) { streakInfo = false }

    var input by remember { mutableStateOf("") }
    var replyTo by remember { mutableStateOf<UiMessage?>(null) }
    var showAi by remember { mutableStateOf(false) }
    var showWallpaperPicker by remember { mutableStateOf(false) }
    val chatWallpapers by app.prefs.chatWallpapers.collectAsState(initial = emptyMap())
    val chatWallpaperUris by app.prefs.chatWallpaperUris.collectAsState(initial = emptyMap())
    var editing by remember { mutableStateOf<UiMessage?>(null) }
    var menuFor by remember { mutableStateOf<UiMessage?>(null) }
    var forwarding by remember { mutableStateOf<UiMessage?>(null) }
    var showAttach by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var showStickers by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val openedAt = remember { System.currentTimeMillis() }
    var lastTypingSent by remember { mutableLongStateOf(0L) }

    // ╨У╨╛╨╗╨╛╤Б╨╛╨▓╤Л╨╡ ╨╕ ╨║╨▓╨░╨┤╤А╨░╤В╨╕╨║╨╕
    val premium = (auth as? AuthState.LoggedIn)?.me?.isPremium == true
    val voiceLimit = if (premium) 30 * 60_000L else 10 * 60_000L
    val squareLimit = if (premium) 120_000L else 60_000L
    var recordMode by remember { mutableStateOf("voice") }
    val voiceRecorder = remember { VoiceRecorder(context) }
    val squareRecorder = remember { SquareRecorder(context) }
    var recordingVoice by remember { mutableStateOf(false) }
    var voiceLevel by remember { mutableFloatStateOf(0f) }
    var voiceElapsed by remember { mutableLongStateOf(0L) }
    var dragX by remember { mutableFloatStateOf(0f) }
    val cancelDistance = 120f * context.resources.displayMetrics.density
    squareRecorder.onReady = { f, duration ->
        val (w, h) = videoSize(f)
        repo.sendRecorded(chatId, f, "square", "video/mp4", duration, width = w, height = h, replyTo = replyTo?.id)
        replyTo = null
    }
    fun finishVoice(send: Boolean) {
        if (!recordingVoice) return
        recordingVoice = false
        if (send) {
            voiceRecorder.stop()?.let { r ->
                repo.sendRecorded(chatId, r.file, "voice", "audio/mp4", r.durationMs, waveform = r.waveform, replyTo = replyTo?.id)
                replyTo = null
            }
        } else voiceRecorder.cancel()
    }
    LaunchedEffect(recordingVoice) {
        while (recordingVoice) {
            voiceLevel = voiceRecorder.level()
            voiceElapsed = voiceRecorder.elapsed()
            if (voiceElapsed >= voiceLimit) finishVoice(true)
            delay(100)
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            if (voiceRecorder.isRecording) voiceRecorder.cancel()
            InlinePlayer.stop()
        }
    }
    val recordPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {}
    fun hasPermission(p: String) = ContextCompat.checkSelfPermission(context, p) == PackageManager.PERMISSION_GRANTED

    // ╨Ч╨▓╨╛╨╜╨║╨╕
    var pendingCallVideo by remember { mutableStateOf<Boolean?>(null) }
    val callPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { res ->
        val video = pendingCallVideo ?: return@rememberLauncherForActivityResult
        pendingCallVideo = null
        val peerId = chat?.let { repo.peerOf(it) }?.id ?: return@rememberLauncherForActivityResult
        if (res[Manifest.permission.RECORD_AUDIO] == true) app.calls.startCall(peerId, video && res[Manifest.permission.CAMERA] == true)
        else error = "╨Ф╨╗╤П ╨╖╨▓╨╛╨╜╨║╨░ ╨╜╤Г╨╢╨╡╨╜ ╨┤╨╛╤Б╤В╤Г╨┐ ╨║ ╨╝╨╕╨║╤А╨╛╤Д╨╛╨╜╤Г"
    }
    fun startCall(video: Boolean) {
        val peerId = chat?.let { repo.peerOf(it) }?.id ?: return
        val needed = buildList {
            add(Manifest.permission.RECORD_AUDIO)
            if (video) add(Manifest.permission.CAMERA)
        }
        if (needed.all { hasPermission(it) }) app.calls.startCall(peerId, video)
        else { pendingCallVideo = video; callPermission.launch(needed.toTypedArray()) }
    }

    DisposableEffect(chatId) {
        Notifier.clearChat(context, chatId)
        repo.openChatId = chatId
        onDispose { if (repo.openChatId == chatId) repo.openChatId = null }
    }
    LaunchedEffect(chatId) {
        launch { repo.sendErrors.collect { (c, msg) -> if (c == chatId) error = msg } }
        val c = repo.chat(chatId) ?: runCatching { repo.loadChat(chatId) }.onFailure { error = it.userMessage() }.getOrNull()
        // ╨б╨╛╨╛╨▒╤Й╨╡╨╜╨╕╤П ╨│╤А╤Г╨┐╨┐╤Л ╨╖╨░╤И╨╕╤Д╤А╨╛╨▓╨░╨╜╤Л ╨┤╨╗╤П ╤Г╤З╨░╤Б╤В╨╜╨╕╨║╨╛╨▓: ╨┤╨╛ ╨▓╤Б╤В╤Г╨┐╨╗╨╡╨╜╨╕╤П ╨╕╤Е ╨╜╨╡ ╨┐╨╛╨║╨░╨╖╨░╤В╤М.
        if (!(c?.type == "group" && c.myRole == null)) runCatching { repo.loadLatest(chatId) }.onFailure { error = it.userMessage() }
    }
    LaunchedEffect(messages.lastOrNull()?.id) { repo.markRead(chatId) }

    val listState = rememberLazyListState()
    val reversed = remember(messages) { messages.asReversed() }

    // ╨Я╨╛╨┤╨│╤А╤Г╨╖╨║╨░ ╤Б╤В╨░╤А╤Л╤Е ╤Б╨╛╨╛╨▒╤Й╨╡╨╜╨╕╨╣ ╨┐╤А╨╕ ╨┐╤А╨╛╨║╤А╤Г╤В╨║╨╡ ╨▓╨▓╨╡╤А╤Е
    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0 }
            .distinctUntilChanged()
            .filter { it >= reversed.size - 5 }
            .collect { runCatching { repo.loadOlder(chatId) }.onFailure { error = it.userMessage() } }
    }
    // ╨Э╨╛╨▓╨╛╨╡ ╤Б╨▓╨╛╤С ╤Б╨╛╨╛╨▒╤Й╨╡╨╜╨╕╨╡ тАФ ╨┐╤А╤Л╨│╨░╨╡╨╝ ╨▓╨╜╨╕╨╖
    LaunchedEffect(messages.lastOrNull()?.id) {
        val last = messages.lastOrNull() ?: return@LaunchedEffect
        if (last.senderId == myId || listState.firstVisibleItemIndex <= 2) listState.animateScrollToItem(0)
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(10)) { uris: List<Uri> ->
        uris.forEachIndexed { i, uri -> repo.sendFile(chatId, uri, if (i == 0) input else "", replyTo = replyTo?.id) }
        if (uris.isNotEmpty()) { input = ""; replyTo = null }
    }
    val wallpaperPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) scope.launch { runCatching { repo.setWallpaper(chatId, uri) }.onFailure { error = it.userMessage() } }
    }
    val localWallpaperPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            scope.launch { app.prefs.setChatWallpaperUri(chatId, uri.toString()) }
        }
    }
    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris: List<Uri> ->
        uris.forEach { repo.sendFile(chatId, it, "", asType = "file", replyTo = replyTo?.id) }
        if (uris.isNotEmpty()) replyTo = null
    }

    val title = chat?.let { repo.chatTitle(it) } ?: ""
    val peer = chat?.let { repo.peerOf(it) }?.let { users[it.id] ?: it }
    val typingHere = typing[chatId].orEmpty().keys.filter { it != myId }
    val othersRead = (readStates[chatId].orEmpty().filterKeys { it != myId }.values.maxOrNull() ?: 0L).coerceAtLeast(chat?.othersReadSeq ?: 0L)

    fun send() {
        val text = input.trim()
        if (text.isEmpty()) return
        val e = editing
        if (e != null) {
            scope.launch { runCatching { repo.editMessage(e, text) }.onFailure { error = it.userMessage() } }
            editing = null
        } else {
            repo.sendText(chatId, text, replyTo?.id)
            replyTo = null
        }
        input = ""
    }

    // ╨Ю╨▒╨╛╨╕ ╤Н╤В╨╛╨│╨╛ ╤З╨░╤В╨░ (╨║╨░╨║ ╨▓ Telegram) ╨╕╨╗╨╕ ╨╛╨▒╤Й╨╕╨╡ ╨╕╨╖ ╨╜╨░╤Б╤В╤А╨╛╨╡╨║.
    val wallpaperIndex = chatWallpapers[chatId] ?: settings.wallpaper
    val localWallpaperUri = chatWallpaperUris[chatId]
    val wallpaper = wallpaperColors(wallpaperIndex)
    val density = LocalDensity.current
    var topH by remember { mutableIntStateOf(0) }
    var bottomH by remember { mutableIntStateOf(0) }
    val topDp = with(density) { topH.toDp() }
    val bottomDp = with(density) { bottomH.toDp() }
    val barPrefs = remember { context.getSharedPreferences("contact_bar", Context.MODE_PRIVATE) }
    var contactBarHidden by remember(chatId) { mutableStateOf(barPrefs.getBoolean(chatId, false)) }

    if (showStickers) {
        StickerSheet(chatId, replyTo?.id, onSent = { showStickers = false; replyTo = null }, onDismiss = { showStickers = false })
    }

    if (showWallpaperPicker) {
        WallpaperPicker(
            current = wallpaperIndex,
            onPick = { i ->
                scope.launch {
                    app.prefs.setChatWallpaper(chatId, i)
                    app.prefs.setChatWallpaperUri(chatId, null)
                    if (chat?.wallpaperFileId != null) runCatching { repo.setWallpaper(chatId, null) }.onFailure { error = it.userMessage() }
                }
            },
            onPickAll = { i ->
                scope.launch {
                    app.prefs.update { it.copy(wallpaper = i, wallpaperUri = null) }
                    app.prefs.clearChatWallpapers()
                    if (chat?.wallpaperFileId != null) runCatching { repo.setWallpaper(chatId, null) }.onFailure { error = it.userMessage() }
                }
                showWallpaperPicker = false
            },
            onUpload = {
                showWallpaperPicker = false
                wallpaperPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onRemove = {
                scope.launch {
                    app.prefs.setChatWallpaper(chatId, null)
                    app.prefs.setChatWallpaperUri(chatId, null)
                    if (chat?.wallpaperFileId != null) runCatching { repo.setWallpaper(chatId, null) }.onFailure { error = it.userMessage() }
                }
                showWallpaperPicker = false
            },
            onDismiss = { showWallpaperPicker = false },
            customUri = localWallpaperUri,
            onPickCustom = {
                showWallpaperPicker = false
                localWallpaperPicker.launch(arrayOf("image/*"))
            },
            onClearCustom = {
                scope.launch { app.prefs.setChatWallpaperUri(chatId, null) }
                showWallpaperPicker = false
            },
        )
    }

    if (showAi) {
        AiAssistantSheet(text = input, onApply = { input = it }, onDismiss = { showAi = false })
    }

    val chatBackdrop = rememberLayerBackdrop()
    CompositionLocalProvider(
        LocalChatBackdrop provides if (settings.liquidGlass && android.os.Build.VERSION.SDK_INT >= 31) chatBackdrop else null,
    ) {
        Box(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize().then(if (settings.liquidGlass) Modifier.layerBackdrop(chatBackdrop) else Modifier)) {
                WallpaperBackground(wallpaperIndex, Modifier.matchParentSize())
                if (!localWallpaperUri.isNullOrBlank()) {
                    coil.compose.AsyncImage(
                        model = localWallpaperUri,
                        contentDescription = null,
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface.copy(alpha = 0.20f)))
                } else {
                    chat?.wallpaperFileId?.let { wp ->
                        coil.compose.AsyncImage(
                            model = repo.avatarUrl(wp),
                            contentDescription = null,
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface.copy(alpha = 0.28f)))
                    }
                }
                    Box(Modifier.fillMaxSize()) {
                        LazyColumn(
                            state = listState,
                            reverseLayout = true,
                            modifier = Modifier.fillMaxSize().progressiveEdgeBlur(),
                            contentPadding = PaddingValues(top = topDp + 8.dp, bottom = bottomDp + 8.dp),
                        ) {
                            if (reversed.isEmpty()) {
                                item(key = "hello") { EmptyChat(chat?.type == "saved", chat?.type == "channel") }
                            }
                            items(reversed.size, key = { reversed[it].id }, contentType = { reversed[it].type }) { i ->
                                val m = reversed[i]
                                val older = reversed.getOrNull(i + 1)
                                val newer = reversed.getOrNull(i - 1)
                                val mine = m.senderId == myId
                                val firstInGroup = older == null || older.senderId != m.senderId || !isSameDay(older.createdAt, m.createdAt) || m.createdAt - older.createdAt > 5 * 60_000
                                val lastInGroup = newer == null || newer.senderId != m.senderId || !isSameDay(newer.createdAt, m.createdAt) || newer.createdAt - m.createdAt > 5 * 60_000
                                // ╨Я╨╛╤Б╤В ╨║╨░╨╜╨░╨╗╨░ ╨┐╨╛╨┐╨░╨╗ ╨╜╨░ ╤Н╨║╤А╨░╨╜ тАФ ╨╖╨░╤Б╤З╨╕╤В╤Л╨▓╨░╨╡╨╝ ╨┐╤А╨╛╤Б╨╝╨╛╤В╤А.
                                if (chat?.type == "channel" && m.status == SendStatus.Sent && !m.deleted) LaunchedEffect(m.id) { repo.markViewed(chatId, m.id) }
                                val avatarSlot: (@Composable () -> Unit)? =
                                    if (chat?.type == "group") { { SenderAvatar(users[m.senderId], m.senderId, onOpenProfile, onOpenChat) } } else null
                                val commentsSlot: (@Composable () -> Unit)? =
                                    if (chat?.type == "channel" && chat.discussionId != null && !m.deleted && m.status == SendStatus.Sent) {
                                        { CommentsButton(m.comments) { onOpenComments(m.id) } }
                                    } else null
                                Column(Modifier.animateItem()) {
                                    if (older == null || !isSameDay(older.createdAt, m.createdAt)) DateChip(m.createdAt)
                                    val replied = m.replyTo?.let { id -> messages.firstOrNull { it.id == id } }
                                    MessageBubble(
                                        msg = m,
                                        mine = mine,
                                        sender = users[m.senderId],
                                        showName = chat?.type == "group" && firstInGroup,
                                        firstInGroup = firstInGroup,
                                        lastInGroup = lastInGroup,
                                        read = settings.showReadReceipts && m.status == SendStatus.Sent && (chat?.type == "saved" || othersRead >= m.seq),
                                        replied = replied,
                                        repliedSender = replied?.let { users[it.senderId]?.displayName },
                                        forwardedName = m.forwardedFrom?.let { users[it]?.displayName ?: "╨┐╨╛╨╗╤М╨╖╨╛╨▓╨░╤В╨╡╨╗╤П" },
                                        myId = myId,
                                        style = BubbleStyle(settings.textSize, settings.bubbleRadius, settings.bigEmoji, settings.swipeToReply, settings.animations),
                                        animateIn = m.createdAt > openedAt,
                                        autoDownload = settings.autoDownload,
                                        users = users,
                                        onLongPress = { menuFor = m },
                                        onDoubleTap = { if (!m.deleted && m.status == SendStatus.Sent) scope.launch { runCatching { repo.react(m, settings.quickReaction) }.onFailure { error = it.userMessage() } } },
                                        onReply = { if (m.status == SendStatus.Sent) { editing = null; replyTo = m } },
                                        onOpenMedia = { onOpenMedia(m.id) },
                                        onReactionClick = { emoji -> scope.launch { runCatching { repo.react(m, emoji) }.onFailure { error = it.userMessage() } } },
                                        onReplyClick = { id ->
                                            val idx = reversed.indexOfFirst { it.id == id }
                                            if (idx >= 0) scope.launch { listState.animateScrollToItem(idx) }
                                        },
                                        onRetry = { repo.retry(m) },
                                        avatar = avatarSlot,
                                        footer = commentsSlot,
                                        adminTools = chat?.isService == true && (auth as? AuthState.LoggedIn)?.me?.isAdmin == true,
                                    )
                                }
                            }
                        }

                        // ╨Ъ╨╜╨╛╨┐╨║╨░ ┬л╨▓╨╜╨╕╨╖┬╗
                        val showDown by remember { derivedStateOf { listState.firstVisibleItemIndex > 3 } }
                        val unread = chat?.unread ?: 0
                        androidx.compose.animation.AnimatedVisibility(
                            showDown,
                            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = bottomDp + 12.dp),
                            enter = scaleIn(spring(Spring.DampingRatioMediumBouncy)) + fadeIn(),
                            exit = scaleOut() + fadeOut(),
                        ) {
                            BadgedBox(badge = { if (unread > 0) Badge { Text(unread.toString()) } }) {
                                SmallFloatingActionButton(onClick = { scope.launch { listState.animateScrollToItem(0) } }) {
                                    Icon(Icons.Rounded.KeyboardArrowDown, "╨Т╨╜╨╕╨╖")
                                }
                            }
                        }

                        androidx.compose.animation.AnimatedVisibility(
                            error != null,
                            modifier = Modifier.align(Alignment.TopCenter).padding(top = topDp + 8.dp),
                            enter = slideInVertically() + fadeIn(),
                            exit = slideOutVertically() + fadeOut(),
                        ) {
                            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.errorContainer, onClick = { error = null }) {
                                Text(error.orEmpty(), Modifier.padding(horizontal = 16.dp, vertical = 10.dp), color = MaterialTheme.colorScheme.onErrorContainer)
                            }
                        }
                    }

            } // End of sampled content; glass controls remain outside the captured layer.

                // ╨Т╨╡╤А╤Е╨╜╤П╤П ╨┐╨░╨╜╨╡╨╗╤М: ╨╛╤В╨┤╨╡╨╗╤М╨╜╤Л╨╡ ┬л╨┐╨╗╨░╨▓╨░╤О╤Й╨╕╨╡┬╗ ╨║╨╜╨╛╨┐╨║╨░ ╨╜╨░╨╖╨░╨┤, ╨┐╨╗╨░╤И╨║╨░ ╤Б ╨╜╨░╨╖╨▓╨░╨╜╨╕╨╡╨╝ ╨╕ ╨░╨▓╨░╤В╨░╤А.
                Column(
                    Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .onSizeChanged { topH = it.height }
                        .background(Brush.verticalGradient(listOf(wallpaper.first().copy(alpha = 0.92f), wallpaper.first().copy(alpha = 0f))))
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        FloatingCircle(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "╨Э╨░╨╖╨░╨┤") }
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            onClick = onOpenInfo,
                            shape = RoundedCornerShape(26.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shadowElevation = 4.dp,
                            modifier = Modifier.weight(1f).height(52.dp),
                        ) {
                            Row(Modifier.padding(start = 16.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
                                        if (chat?.verified == true && peer == null) VerifiedMark(16.dp, Modifier.padding(start = 4.dp))
                                        if (peer != null) BadgeIcons(peer.badges, peer.isAdmin, 16.dp, peer.isPremium, peer.emojiStatus, peer.verified, peer.emojiStatusStickerFileId)
                                        StreakBadge(chat?.streak, Modifier.padding(start = 6.dp), onClick = { streakInfo = true })
                                    }
                                AnimatedContent(
                                    targetState = when {
                                        typingHere.isNotEmpty() && settings.showTyping -> "typing"
                                        else -> "status"
                                    },
                                    label = "subtitle",
                                    transitionSpec = { (slideInVertically { it } + fadeIn()) togetherWith (slideOutVertically { -it } + fadeOut()) },
                                ) { s ->
                                    if (s == "typing") Row(verticalAlignment = Alignment.CenterVertically) {
                                        val who = if (chat?.type == "group") typingHere.firstOrNull()?.let { users[it]?.displayName }?.let { "$it " } ?: "" else ""
                                        Text("${who}╨┐╨╡╤З╨░╤В╨░╨╡╤В", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                        Spacer(Modifier.width(4.dp))
                                        TypingDots(MaterialTheme.colorScheme.primary, 4.dp)
                                    } else Text(
                                        when {
                                            chat?.isService == true -> "╨╛╤Д╨╕╤Ж╨╕╨░╨╗╤М╨╜╤Л╨╣ ╤З╨░╤В"
                                            chat?.type == "direct" && peer?.isBot == true -> "╨▒╨╛╤В"
                                            else -> when (chat?.type) {
                                            "saved" -> "╤В╨╛╨╗╤М╨║╨╛ ╨┤╨╗╤П ╨▓╨░╤Б"
                                            "group" -> "╤Г╤З╨░╤Б╤В╨╜╨╕╨║╨╛╨▓: ${chat.members.size}"
                                            "channel" -> subscribersText(chat.memberCount ?: 0)
                                            else -> peer?.let { formatLastSeen(it.online, it.lastSeen, it.activityStatus) } ?: ""
                                            }
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (peer?.online == true) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                }
                                if (chat?.type == "direct" && peer != null && !peer.isBot && !chat.peerBlocked && peer.callPrivacy != "nobody") {
                                    IconButton(onClick = { startCall(false) }) { Icon(Icons.Rounded.Call, "╨Ч╨▓╨╛╨╜╨╛╨║", tint = MaterialTheme.colorScheme.primary) }
                                } else Spacer(Modifier.width(12.dp))
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Box {
                            Surface(
                                onClick = { showMenu = true },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shadowElevation = 4.dp,
                                modifier = Modifier.size(52.dp),
                            ) {
                                Box(Modifier.padding(3.dp)) {
                                    Avatar(
                                        title,
                                        repo.avatarUrl(if (chat?.type == "direct") peer?.avatarFileId else chat?.avatarFileId),
                                        46.dp,
                                        online = peer?.online == true,
                                        saved = chat?.type == "saved",
                                        service = chat?.isService == true,
                                    )
                                }
                            }
                            DropdownMenu(showMenu, onDismissRequest = { showMenu = false }) {
                                DropdownMenuItem(
                                    text = { Text(if (chat?.type == "direct") "╨Я╤А╨╛╤Д╨╕╨╗╤М" else "╨Ш╨╜╤Д╨╛╤А╨╝╨░╤Ж╨╕╤П") },
                                    leadingIcon = { Icon(Icons.Rounded.Info, null) },
                                    onClick = { showMenu = false; onOpenInfo() },
                                )
                                if (chat?.type == "direct" && peer != null && !peer.isBot && !chat.peerBlocked && peer.callPrivacy != "nobody") {
                                    DropdownMenuItem(
                                        text = { Text("╨Т╨╕╨┤╨╡╨╛╨╖╨▓╨╛╨╜╨╛╨║") },
                                        leadingIcon = { Icon(Icons.Rounded.Videocam, null) },
                                        onClick = { showMenu = false; startCall(true) },
                                    )
                                }
                                val canWallpaper = chat != null && !chat.isService &&
                                    (chat.type == "direct" || chat.type == "saved" || chat.myRole == "owner" || chat.myRole == "admin")
                                if (canWallpaper) {
                                    DropdownMenuItem(
                                        text = { Text("╨Ю╨▒╨╛╨╕ ╤З╨░╤В╨░") },
                                        leadingIcon = { Icon(Icons.Rounded.Wallpaper, null) },
                                        onClick = {
                                            showMenu = false
                                            showWallpaperPicker = true
                                        },
                                    )
                                    if (chat?.wallpaperFileId != null) DropdownMenuItem(
                                        text = { Text("╨г╨▒╤А╨░╤В╤М ╨╛╨▒╨╛╨╕") },
                                        leadingIcon = { Icon(Icons.Rounded.HideImage, null) },
                                        onClick = {
                                            showMenu = false
                                            scope.launch {
                                                app.prefs.setChatWallpaper(chatId, null)
                                                runCatching { repo.setWallpaper(chatId, null) }.onFailure { error = it.userMessage() }
                                            }
                                        },
                                    )
                                }
                                if (chat != null) {
                                    DropdownMenuItem(
                                        text = { Text(if (chat.muted) "╨Т╨║╨╗╤О╤З╨╕╤В╤М ╨╖╨▓╤Г╨║" else "╨С╨╡╨╖ ╨╖╨▓╤Г╨║╨░") },
                                        leadingIcon = { Icon(if (chat.muted) Icons.Rounded.Notifications else Icons.Rounded.NotificationsOff, null) },
                                        onClick = { showMenu = false; scope.launch { runCatching { repo.setMuted(chatId, !chat.muted) }.onFailure { error = it.userMessage() } } },
                                    )
                                    DropdownMenuItem(
                                        text = { Text(if (chat.pinned) "╨Ю╤В╨║╤А╨╡╨┐╨╕╤В╤М ╤З╨░╤В" else "╨Ч╨░╨║╤А╨╡╨┐╨╕╤В╤М ╤З╨░╤В") },
                                        leadingIcon = { Icon(Icons.Rounded.PushPin, null) },
                                        onClick = { showMenu = false; scope.launch { runCatching { repo.setPinned(chatId, !chat.pinned) }.onFailure { error = it.userMessage() } } },
                                    )
                                }
                                if (chat?.type == "direct" && peer != null && !peer.isService) {
                                    DropdownMenuItem(
                                        text = { Text(if (chat.peerBlocked) "╨а╨░╨╖╨▒╨╗╨╛╨║╨╕╤А╨╛╨▓╨░╤В╤М" else "╨Ч╨░╨▒╨╗╨╛╨║╨╕╤А╨╛╨▓╨░╤В╤М", color = if (chat.peerBlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error) },
                                        leadingIcon = { Icon(Icons.Rounded.Block, null, tint = if (chat.peerBlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error) },
                                        onClick = {
                                            showMenu = false
                                            scope.launch { runCatching { repo.setBlocked(peer.id, !chat.peerBlocked) }.onFailure { error = it.userMessage() } }
                                        },
                                    )
                                }
                                if (chat?.type == "channel" && chat.myRole != null && chat.myRole != "owner" && !chat.isService) {
                                    DropdownMenuItem(
                                        text = { Text("╨Ю╤В╨┐╨╕╤Б╨░╤В╤М╤Б╤П") },
                                        leadingIcon = { Icon(Icons.AutoMirrored.Rounded.ExitToApp, null) },
                                        onClick = {
                                            showMenu = false
                                            scope.launch { runCatching { repo.leave(chatId) }.onSuccess { onBack() }.onFailure { error = it.userMessage() } }
                                        },
                                    )
                                }
                            }
                        }
                    }
                    // ╨Э╨╛╨▓╤Л╨╣ ╤Б╨╛╨▒╨╡╤Б╨╡╨┤╨╜╨╕╨║ ╨╜╨╡ ╨▓ ╨║╨╛╨╜╤В╨░╨║╤В╨░╤Е: ╨┐╤А╨╡╨┤╨╗╨░╨│╨░╨╡╨╝ ╨┤╨╛╨▒╨░╨▓╨╕╤В╤М ╨╕╨╗╨╕ ╨╖╨░╨▒╨╗╨╛╨║╨╕╤А╨╛╨▓╨░╤В╤М.
                    val showContactBar = chat?.type == "direct" && peer != null && !peer.isService && !peer.isBot &&
                        !chat.peerIsContact && !chat.peerBlocked && !contactBarHidden
                    AnimatedVisibility(showContactBar, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                        Surface(
                            shape = RoundedCornerShape(26.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shadowElevation = 4.dp,
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        ) {
                            Row(Modifier.padding(horizontal = 4.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                TextButton(
                                    onClick = { peer?.let { p -> scope.launch { runCatching { repo.setContact(p.id, true) }.onFailure { error = it.userMessage() } } } },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Rounded.PersonAdd, null, Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("╨Ф╨╛╨▒╨░╨▓╨╕╤В╤М ╨║╨╛╨╜╤В╨░╨║╤В", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                TextButton(
                                    onClick = { peer?.let { p -> scope.launch { runCatching { repo.setBlocked(p.id, true) }.onFailure { error = it.userMessage() } } } },
                                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Rounded.Block, null, Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("╨Ч╨░╨▒╨╗╨╛╨║╨╕╤А╨╛╨▓╨░╤В╤М", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                IconButton(onClick = { contactBarHidden = true; barPrefs.edit().putBoolean(chatId, true).apply() }) {
                                    Icon(Icons.Rounded.Close, "╨б╨║╤А╤Л╤В╤М", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                    // ╨Ч╨░╨║╤А╨╡╨┐╨╗╤С╨╜╨╜╨╛╨╡ ╤Б╨╛╨╛╨▒╤Й╨╡╨╜╨╕╨╡: ╨╜╨░╨╢╨░╤В╨╕╨╡ ╨┐╤А╨╛╨║╤А╤Г╤З╨╕╨▓╨░╨╡╤В ╨║ ╨╜╨╡╨╝╤Г.
                    val pinnedNow = chat?.pinnedMessage
                    var pinnedShown by remember { mutableStateOf(pinnedNow) }
                    if (pinnedNow != null) pinnedShown = pinnedNow
                    AnimatedVisibility(pinnedNow != null, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                        pinnedShown?.let { pm ->
                            val local = messages.firstOrNull { it.id == pm.id }
                            val preview = remember(pm.id, pm.editedAt, local?.content) {
                                local?.content?.let { repo.previewText(local.type, it) } ?: repo.previewOf(pm)
                            }
                            Surface(
                                onClick = {
                                    scope.launch {
                                        var idx = reversed.indexOfFirst { it.id == pm.id }
                                        var tries = 0
                                        var loadFailed = false
                                        while (idx < 0 && tries < 20 && repo.canLoadMore(chatId)) {
                                            val loaded = runCatching { repo.loadOlder(chatId) }.onFailure { error = it.userMessage() }.isSuccess
                                            if (!loaded) { loadFailed = true; break }
                                            idx = repo.messagesOf(chatId).value.asReversed().indexOfFirst { it.id == pm.id }
                                            tries++
                                        }
                                        if (idx >= 0) listState.animateScrollToItem(idx) else if (!loadFailed) error = "╨б╨╛╨╛╨▒╤Й╨╡╨╜╨╕╨╡ ╨╜╨╡ ╨╜╨░╨╣╨┤╨╡╨╜╨╛"
                                    }
                                },
                                shape = RoundedCornerShape(26.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shadowElevation = 4.dp,
                                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            ) {
                                Row(Modifier.padding(start = 16.dp, end = 4.dp, top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.width(3.dp).height(32.dp).clip(RoundedCornerShape(2.dp)).background(MaterialTheme.colorScheme.primary))
                                    Spacer(Modifier.width(10.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text("╨Ч╨░╨║╤А╨╡╨┐╨╗╤С╨╜╨╜╨╛╨╡ ╤Б╨╛╨╛╨▒╤Й╨╡╨╜╨╕╨╡", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                        Text(preview, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    if (chat?.canPin == true) {
                                        IconButton(onClick = { scope.launch { runCatching { repo.pinMessage(chatId, null) }.onFailure { error = it.userMessage() } } }) {
                                            Icon(Icons.Rounded.Close, "╨Ю╤В╨║╤А╨╡╨┐╨╕╤В╤М", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    } else {
                                        Icon(Icons.Rounded.PushPin, null, Modifier.padding(12.dp).size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }

                // ╨Э╨╕╨╢╨╜╤П╤П ╨┐╨░╨╜╨╡╨╗╤М: ╨╛╤В╨┤╨╡╨╗╤М╨╜╤Л╨╡ ╨║╨╜╨╛╨┐╨║╨░ ╨▓╨╗╨╛╨╢╨╡╨╜╨╕╨╣, ╨┐╨╛╨╗╨╡ ╨▓╨▓╨╛╨┤╨░ ╨╕ ╨║╨╜╨╛╨┐╨║╨░ ╨╛╤В╨┐╤А╨░╨▓╨║╨╕.
                Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().onSizeChanged { bottomH = it.height }) {
                val canPost = chat == null || (chat.type != "channel" && (chat.myRole != null || chat.type == "direct" || chat.type == "saved")) ||
                    chat.myRole == "owner" || chat.myRole == "admin"
                if (chat?.peerBlocked == true) {
                    BlockedBar(onUnblock = {
                        peer?.let { p -> scope.launch { runCatching { repo.setBlocked(p.id, false) }.onFailure { error = it.userMessage() } } }
                    })
                } else if (chat?.banned == true) {
                    ModerationBar(
                        "╨з╨░╤В ╨╖╨░╨▒╨╗╨╛╨║╨╕╤А╨╛╨▓╨░╨╜ ╨╝╨╛╨┤╨╡╤А╨░╤Ж╨╕╨╡╨╣" + chat.banReason.takeIf { it.isNotBlank() }?.let { ". ╨Я╤А╨╕╤З╨╕╨╜╨░: $it" }.orEmpty(),
                    )
                } else if (canPost && (auth as? AuthState.LoggedIn)?.me?.restrictedUntil != null) {
                    val meNow = (auth as AuthState.LoggedIn).me
                    ModerationBar(
                        "╨Р╨║╨║╨░╤Г╨╜╤В ╨╛╨│╤А╨░╨╜╨╕╤З╨╡╨╜: ╨┐╨╕╤Б╨░╤В╤М ╤Б╨╛╨╛╨▒╤Й╨╡╨╜╨╕╤П ╨┐╨╛╨║╨░ ╨╜╨╡╨╗╤М╨╖╤П" + meNow.restrictReason.takeIf { it.isNotBlank() }?.let { ". ╨Я╤А╨╕╤З╨╕╨╜╨░: $it" }.orEmpty(),
                    )
                } else if (!canPost && chat != null) {
                    ChannelBar(
                        subscribed = chat.myRole != null,
                        joinText = if (chat.type == "group") "╨Т╤Б╤В╤Г╨┐╨╕╤В╤М ╨▓ ╨│╤А╤Г╨┐╨┐╤Г" else "╨Я╨╛╨┤╨┐╨╕╤Б╨░╤В╤М╤Б╤П",
                        muted = chat.muted,
                        onSubscribe = { scope.launch { runCatching { repo.subscribe(chatId); repo.loadLatest(chatId) }.onFailure { error = it.userMessage() } } },
                        onToggleMute = { scope.launch { runCatching { repo.setMuted(chatId, !chat.muted) }.onFailure { error = it.userMessage() } } },
                    )
                } else
                // ╨Я╨░╨╜╨╡╨╗╤М ╨╛╤В╨▓╨╡╤В╨░/╤А╨╡╨┤╨░╨║╤В╨╕╤А╨╛╨▓╨░╨╜╨╕╤П
                Box {
                    Column(Modifier.navigationBarsPadding().imePadding().padding(horizontal = 8.dp, vertical = 6.dp)) {
                        val meNow = (auth as? AuthState.LoggedIn)?.me
                        // ╨С╨╛╤В: ╨║╨╜╨╛╨┐╨║╨░ ┬л╨Э╨░╤З╨░╤В╤М┬╗ ╨▓ ╨┐╤Г╤Б╤В╨╛╨╝ ╤З╨░╤В╨╡ ╨╕ ╨║╨╜╨╛╨┐╨║╨╕ ╨╡╨│╨╛ ╨║╨╛╨╝╨░╨╜╨┤ ╨╜╨░╨┤ ╨┐╨╛╨╗╨╡╨╝ ╨▓╨▓╨╛╨┤╨░.
                        if (chat?.type == "direct" && peer?.isBot == true) {
                            if (messages.none { it.senderId == myId }) {
                                Button(
                                    onClick = { repo.sendText(chatId, "/start") },
                                    shape = RoundedCornerShape(22.dp),
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                                ) { Text("╨Э╨░╤З╨░╤В╤М") }
                            } else if (peer.botCommands.isNotEmpty()) {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                                ) {
                                    items(peer.botCommands, key = { it.command }) { c ->
                                        Surface(
                                            onClick = { repo.sendText(chatId, "/" + c.command) },
                                            shape = RoundedCornerShape(16.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            shadowElevation = 2.dp,
                                        ) {
                                            Column(Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                                                Text("/" + c.command, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                                if (c.description.isNotBlank()) Text(
                                                    c.description, style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (chat?.type == "direct" && peer != null && peer.messagePrice > 0 && meNow?.isAdmin != true) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                            ) {
                                Row(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    FluxIcon(18.dp)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "╨б╨╛╨╛╨▒╤Й╨╡╨╜╨╕╨╡ ╤Б╤В╨╛╨╕╤В ${peer.messagePrice} FLUX, ╨╡╤Б╨╗╨╕ ╨▓╨░╤Б ╨╜╨╡╤В ╨▓ ╨║╨╛╨╜╤В╨░╨║╤В╨░╤Е ╤Г ${peer.displayName}. ╨г ╨▓╨░╤Б ${formatFlux(meNow?.flux ?: 0)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                        AnimatedVisibility(replyTo != null || editing != null, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                            val target = editing ?: replyTo
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shadowElevation = 4.dp,
                                modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                            ) {
                            Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(if (editing != null) Icons.Rounded.Edit else Icons.AutoMirrored.Rounded.Reply, null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(12.dp))
                                if (target != null) {
                                    ReplyQuote(
                                        name = if (editing != null) "╨а╨╡╨┤╨░╨║╤В╨╕╤А╨╛╨▓╨░╨╜╨╕╨╡" else users[target.senderId]?.displayName ?: "",
                                        text = target.content?.let { previewOf(target.type, it.text, it.file) } ?: "",
                                        accent = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                IconButton(onClick = { if (editing != null) input = ""; replyTo = null; editing = null }) {
                                    Icon(Icons.Rounded.Close, "╨Ю╤В╨╝╨╡╨╜╨░")
                                }
                            }
                            }
                        }
                        // AI ╨┐╨╛╤П╨▓╨╗╤П╨╡╤В╤Б╤П, ╨║╨╛╨│╨┤╨░ ╤В╨╡╨║╤Б╤В╨░ ╤Г╨╢╨╡ ╤В╤А╨╕ ╤Б╤В╤А╨╛╨║╨╕ (╨╕╨╗╨╕ ╨╛╨╜ ╤Б╨╛╨▓╤Б╨╡╨╝ ╨┤╨╗╨╕╨╜╨╜╤Л╨╣).
                        val aiEligible = input.lines().size >= 3 || input.length >= 180
                        AnimatedVisibility(aiEligible && !recordingVoice, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                            Row(Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.clickable { showAi = true },
                                ) {
                                    Row(Modifier.padding(horizontal = 14.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("тЬи", fontSize = 17.sp)
                                        Spacer(Modifier.width(7.dp))
                                        Text("AI-╨┐╨╛╨╝╨╛╤Й╨╜╨╕╨║", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                    }
                                }
                            }
                        }
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                            Box {
                                FloatingCircle(onClick = { showAttach = true }) { Icon(Icons.Rounded.AttachFile, "╨Я╤А╨╕╨║╤А╨╡╨┐╨╕╤В╤М") }
                                DropdownMenu(showAttach, onDismissRequest = { showAttach = false }) {
                                    DropdownMenuItem(
                                        text = { Text("╨д╨╛╤В╨╛ ╨╕╨╗╨╕ ╨▓╨╕╨┤╨╡╨╛") },
                                        leadingIcon = { Icon(Icons.Rounded.Photo, null) },
                                        onClick = {
                                            showAttach = false
                                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                                        },
                                    )
                                    DropdownMenuItem(
                                        text = { Text("╨д╨░╨╣╨╗") },
                                        leadingIcon = { Icon(Icons.AutoMirrored.Rounded.InsertDriveFile, null) },
                                        onClick = { showAttach = false; filePicker.launch(arrayOf("*/*")) },
                                    )
                                    DropdownMenuItem(
                                        text = { Text("╨б╤В╨╕╨║╨╡╤А╤Л") },
                                        leadingIcon = { Icon(Icons.Rounded.EmojiEmotions, null) },
                                        onClick = { showAttach = false; showStickers = true },
                                    )
                                }
                            }
                            Spacer(Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(26.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                shadowElevation = 4.dp,
                                modifier = Modifier.weight(1f),
                            ) {
                            if (recordingVoice) {
                                VoiceRecordingBar(voiceElapsed, dragX, cancelDistance, Modifier.fillMaxWidth().height(52.dp))
                            } else TextField(
                                value = input,
                                onValueChange = {
                                    input = it
                                    val now = System.currentTimeMillis()
                                    if (it.isNotBlank() && now - lastTypingSent > 3000) {
                                        lastTypingSent = now
                                        repo.sendTyping(chatId)
                                    }
                                },
                                placeholder = { Text("╨б╨╛╨╛╨▒╤Й╨╡╨╜╨╕╨╡") },
                                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp, max = 160.dp),
                                shape = RoundedCornerShape(26.dp),
                                colors = TextFieldDefaults.colors(
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                ),
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Sentences,
                                    imeAction = if (settings.sendByEnter) ImeAction.Send else ImeAction.Default,
                                ),
                                keyboardActions = KeyboardActions(onSend = { send() }),
                                singleLine = settings.sendByEnter,
                                maxLines = 6,
                            )
                            }
                            Spacer(Modifier.width(6.dp))
                            AnimatedContent(
                                targetState = input.isNotBlank(),
                                label = "send",
                                transitionSpec = { (scaleIn(spring(Spring.DampingRatioMediumBouncy)) + fadeIn()) togetherWith (scaleOut() + fadeOut()) },
                            ) { canSend ->
                                if (canSend) FilledIconButton(onClick = { send() }, modifier = Modifier.size(52.dp)) {
                                    Icon(if (editing != null) Icons.Rounded.Check else Icons.AutoMirrored.Rounded.Send, "╨Ю╤В╨┐╤А╨░╨▓╨╕╤В╤М")
                                } else RecordButton(
                                    mode = recordMode,
                                    recording = recordingVoice || squareRecorder.active,
                                    level = voiceLevel,
                                    onTap = { recordMode = if (recordMode == "voice") "square" else "voice" },
                                    onStart = {
                                        val perms = if (recordMode == "voice") listOf(Manifest.permission.RECORD_AUDIO)
                                        else listOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
                                        if (!perms.all { hasPermission(it) }) {
                                            recordPermission.launch(perms.toTypedArray())
                                            false
                                        } else if (recordMode == "voice") {
                                            InlinePlayer.stop()
                                            recordingVoice = voiceRecorder.start()
                                            if (!recordingVoice) error = "╨Э╨╡ ╤Г╨┤╨░╨╗╨╛╤Б╤М ╨▓╨║╨╗╤О╤З╨╕╤В╤М ╨╝╨╕╨║╤А╨╛╤Д╨╛╨╜"
                                            recordingVoice
                                        } else {
                                            InlinePlayer.stop()
                                            squareRecorder.begin()
                                            true
                                        }
                                    },
                                    onDrag = { dragX = it },
                                    onEnd = { cancel ->
                                        dragX = 0f
                                        if (recordMode == "voice") finishVoice(!cancel)
                                        else {
                                            if (!cancel && squareRecorder.elapsed() < 800) error = "╨Ф╨╡╤А╨╢╨╕╤В╨╡ ╨║╨╜╨╛╨┐╨║╤Г, ╨┐╨╛╨║╨░ ╨╕╨┤╤С╤В ╨╖╨░╨┐╨╕╤Б╤М ╨║╨▓╨░╨┤╤А╨░╤В╨╕╨║╨░"
                                            squareRecorder.finish(send = !cancel)
                                        }
                                    },
                                    cancelDistance = cancelDistance,
                                )
                            }
                        }
                    }
                }
            }
        }

    } // Chat glass scope

    if (squareRecorder.active) {
        SquareRecordingOverlay(squareRecorder, squareLimit, (-dragX / cancelDistance).coerceIn(0f, 1f))
    }

    // ╨Ь╨╡╨╜╤О ╤Б╨╛╨╛╨▒╤Й╨╡╨╜╨╕╤П
    menuFor?.let { m ->
        val mine = m.senderId == myId
        ModalBottomSheet(onDismissRequest = { menuFor = null }, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
            // ╨Я╤Г╨╜╨║╤В╨╛╨▓ ╨╝╨╜╨╛╨│╨╛: ╨╜╨░ ╨╜╨╕╨╖╨║╨╛╨╝ ╤Н╨║╤А╨░╨╜╨╡ ╤Б╨┐╨╕╤Б╨╛╨║ ╨┐╤А╨╛╨║╤А╤Г╤З╨╕╨▓╨░╨╡╤В╤Б╤П, ╨░ ╨╜╨╡ ╨╛╨▒╤А╨╡╨╖╨░╨╡╤В╤Б╤П.
            Column(Modifier.verticalScroll(rememberScrollState())) {
                if (!m.deleted && m.status == SendStatus.Sent) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(bottom = 8.dp),
                    ) {
                        items(QuickReactions) { e ->
                            val selected = m.reactions.any { it.userId == myId && it.emoji == e }
                            Box(
                                Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh)
                                    .clickable {
                                        menuFor = null
                                        scope.launch { runCatching { repo.react(m, e) }.onFailure { error = it.userMessage() } }
                                    },
                                contentAlignment = Alignment.Center,
                            ) { Text(e, fontSize = 24.sp) }
                        }
                    }
                    HorizontalDivider()
                }
                if (m.status == SendStatus.Failed) {
                    SheetItem("╨Ю╤В╨┐╤А╨░╨▓╨╕╤В╤М ╨╡╤Й╤С ╤А╨░╨╖", Icons.Rounded.Refresh) { menuFor = null; repo.retry(m) }
                }
                // ╨Ъ╤В╨╛ ╨┐╨╛╤Б╤В╨░╨▓╨╕╨╗ ╤А╨╡╨░╨║╤Ж╨╕╨╕.
                if (m.reactions.isNotEmpty()) {
                    var showReactors by remember(m.id) { mutableStateOf(false) }
                    SheetItem(
                        "╨а╨╡╨░╨║╤Ж╨╕╨╕: ${m.reactions.size} ┬╖ " + m.reactions.groupBy { it.emoji }.entries.joinToString(" ") { (e, l) -> if (l.size > 1) "$e ${l.size}" else e },
                        Icons.Rounded.FavoriteBorder,
                    ) { showReactors = !showReactors }
                    if (showReactors) {
                        LaunchedEffect(m.id) {
                            m.reactions.map { it.userId }.filter { users[it] == null }.distinct().forEach { id ->
                                runCatching { repo.loadUser(id) }.onFailure { error = it.userMessage() }
                            }
                        }
                        Column(Modifier.heightIn(max = 280.dp).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
                            m.reactions.forEach { r ->
                                val u = users[r.userId]
                                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Avatar(u?.displayName ?: "?", repo.avatarUrl(u?.avatarFileId), 32.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Text(if (r.userId == myId) "╨Т╤Л" else u?.displayName ?: "тАж", Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(r.emoji, fontSize = 20.sp)
                                }
                            }
                        }
                    }
                    HorizontalDivider()
                }
                // ╨б╨▓╨╛╤С ╤Б╨╛╨╛╨▒╤Й╨╡╨╜╨╕╨╡: ╨║╤В╨╛ ╨╡╨│╨╛ ╨┐╤А╨╛╤З╨╕╤В╨░╨╗.
                if (mine && !m.deleted && m.status == SendStatus.Sent && chat != null && chat.type != "saved") {
                    var readers by remember(m.id) { mutableStateOf<Readers?>(null) }
                    var readersFailed by remember(m.id) { mutableStateOf(false) }
                    var showReaders by remember(m.id) { mutableStateOf(false) }
                    LaunchedEffect(m.id) {
                        runCatching { repo.api.readers(m.id) }
                            .onSuccess { readers = it }
                            .onFailure { readersFailed = true; error = it.userMessage() }
                    }
                    val r = readers
                    SheetItem(
                        when {
                            readersFailed && r == null -> "╨Э╨╡ ╤Г╨┤╨░╨╗╨╛╤Б╤М ╨╖╨░╨│╤А╤Г╨╖╨╕╤В╤М"
                            r == null -> "╨Ч╨░╨│╤А╤Г╨╖╨║╨░..."
                            r.count == 0 -> "╨Э╨╕╨║╤В╨╛ ╨╜╨╡ ╨┐╤А╨╛╤З╨╕╤В╨░╨╗"
                            chat.type == "direct" -> "╨Я╤А╨╛╤З╨╕╤В╨░╨╜╨╛"
                            else -> "╨Я╤А╨╛╤З╨╕╤В╨░╨╗╨╕: ${r.count}"
                        },
                        Icons.Rounded.DoneAll,
                    ) { if (r != null && r.count > 0 && chat.type != "direct") showReaders = !showReaders }
                    if (showReaders && r != null) {
                        Column(Modifier.heightIn(max = 280.dp).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
                            r.users.forEach { u ->
                                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Avatar(u.displayName, repo.avatarUrl(u.avatarFileId), 32.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Text(u.displayName, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            if (r.count > r.users.size) Text("╨╕ ╨╡╤Й╤С ${r.count - r.users.size}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    HorizontalDivider()
                }
                if (!m.deleted && m.status == SendStatus.Sent) {
                    SheetItem("╨Ю╤В╨▓╨╡╤В╨╕╤В╤М", Icons.AutoMirrored.Rounded.Reply) { menuFor = null; editing = null; replyTo = m }
                }
                if (!m.deleted && m.status == SendStatus.Sent && m.commentOf == null && chat?.canPin == true) {
                    val isPinned = chat.pinnedMessage?.id == m.id
                    SheetItem(if (isPinned) "╨Ю╤В╨║╤А╨╡╨┐╨╕╤В╤М" else "╨Ч╨░╨║╤А╨╡╨┐╨╕╤В╤М", Icons.Rounded.PushPin) {
                        menuFor = null
                        scope.launch { runCatching { repo.pinMessage(chatId, if (isPinned) null else m.id) }.onFailure { error = it.userMessage() } }
                    }
                }
                if (!m.content?.text.isNullOrEmpty()) {
                    SheetItem("╨Ъ╨╛╨┐╨╕╤А╨╛╨▓╨░╤В╤М ╤В╨╡╨║╤Б╤В", Icons.Rounded.ContentCopy) {
                        menuFor = null
                        copy(context, m.content!!.text)
                    }
                }
                if (mine && !m.deleted && m.status == SendStatus.Sent && m.content != null) {
                    SheetItem("╨Ш╨╖╨╝╨╡╨╜╨╕╤В╤М", Icons.Rounded.Edit) {
                        menuFor = null
                        replyTo = null
                        editing = m
                        input = m.content.text
                    }
                }
                if (!m.deleted && m.content != null && m.status == SendStatus.Sent) {
                    if (chat?.type != "saved") {
                        SheetItem("╨Т ╨Ш╨╖╨▒╤А╨░╨╜╨╜╨╛╨╡", Icons.Rounded.Bookmark) { menuFor = null; repo.saveToFavorites(m) }
                    }
                    SheetItem("╨Я╨╡╤А╨╡╤Б╨╗╨░╤В╤М", Icons.Rounded.Share) { menuFor = null; forwarding = m }
                }
                val me = (auth as? AuthState.LoggedIn)?.me
                val canDelete = mine || me?.isAdmin == true || chat?.myRole == "owner" || (chat?.type == "channel" && chat.myRole == "admin") ||
                    chat?.members?.any { it.user.id == myId && it.role == "owner" } == true
                if (!m.deleted && canDelete) {
                    SheetItem("╨г╨┤╨░╨╗╨╕╤В╤М", Icons.Rounded.Delete, danger = true) {
                        menuFor = null
                        scope.launch { runCatching { repo.deleteMessage(m) }.onFailure { error = it.userMessage() } }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    forwarding?.let { m ->
        ModalBottomSheet(onDismissRequest = { forwarding = null }) {
            Text("╨Я╨╡╤А╨╡╤Б╨╗╨░╤В╤М ╨▓тАж", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp))
            LazyColumn(Modifier.heightIn(max = 480.dp)) {
                items(chats, key = { it.id }) { c ->
                    ListItem(
                        headlineContent = { Text(repo.chatTitle(c)) },
                        leadingContent = {
                            Avatar(repo.chatTitle(c), repo.avatarUrl(if (c.type == "direct") repo.peerOf(c)?.avatarFileId else c.avatarFileId), 40.dp, saved = c.type == "saved")
                        },
                        modifier = Modifier.clickable {
                            forwarding = null
                            repo.forward(m, c.id)
                        },
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SheetItem(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, danger: Boolean = false, onClick: () -> Unit) {
    val color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    ListItem(
        headlineContent = { Text(text, color = color) },
        leadingContent = { Icon(icon, null, tint = color) },
        modifier = Modifier.clickable(onClick = onClick),
    )
}

@Composable
private fun DateChip(t: Long) {
    Box(Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
        Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.9f)) {
            Text(formatDay(t), style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
        }
    }
}

/** ╨Я╨╗╨░╤И╨║╨░ ╨▓╨╝╨╡╤Б╤В╨╛ ╨┐╨╛╨╗╤П ╨▓╨▓╨╛╨┤╨░: ╤З╨░╤В ╨╖╨░╨▒╨╗╨╛╨║╨╕╤А╨╛╨▓╨░╨╜ ╨╕╨╗╨╕ ╨░╨║╨║╨░╤Г╨╜╤В ╨╛╨│╤А╨░╨╜╨╕╤З╨╡╨╜. */
@Composable
private fun ModerationBar(text: String) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.errorContainer,
        modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Gavel, null, tint = MaterialTheme.colorScheme.onErrorContainer)
            Spacer(Modifier.width(12.dp))
            Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onErrorContainer)
        }
    }
}

@Composable
private fun EmptyChat(saved: Boolean, channel: Boolean = false) {
    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
        Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.9f)) {
            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                app.ryzik.chat.ui.components.EmptyIcon(if (saved) Icons.Rounded.Bookmark else if (channel) Icons.Rounded.Campaign else Icons.Rounded.WavingHand)
                Spacer(Modifier.height(8.dp))
                Text(if (saved) "╨Ш╨╖╨▒╤А╨░╨╜╨╜╨╛╨╡" else if (channel) "╨Т ╨║╨░╨╜╨░╨╗╨╡ ╨┐╨╛╨║╨░ ╨╜╨╡╤В ╨┐╨╛╤Б╤В╨╛╨▓" else "╨Я╨╛╨║╨░ ╤В╨╕╤Е╨╛", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    when {
                        saved -> "╨Я╨╡╤А╨╡╤Б╤Л╨╗╨░╨╣╤В╨╡ ╤Б╤О╨┤╨░ ╤Б╨╛╨╛╨▒╤Й╨╡╨╜╨╕╤П, ╤Д╨╛╤В╨╛ ╨╕ ╤Д╨░╨╣╨╗╤Л, ╤З╤В╨╛╨▒╤Л ╨╜╨╡ ╨┐╨╛╤В╨╡╤А╤П╤В╤М."
                        channel -> "╨Ч╨┤╨╡╤Б╤М ╨┐╨╛╤П╨▓╤П╤В╤Б╤П ╨┐╨╛╤Б╤В╤Л, ╨│╨╛╨╗╨╛╤Б╨╛╨▓╤Л╨╡ ╨╕ ╨║╨▓╨░╨┤╤А╨░╤В╨╕╨║╨╕ ╨▓╨╗╨░╨┤╨╡╨╗╤М╤Ж╨░ ╨║╨░╨╜╨░╨╗╨░."
                        else -> "╨Э╨░╨┐╨╕╤И╨╕╤В╨╡ ╨┐╨╡╤А╨▓╤Л╨╝! ╨б╨╛╨╛╨▒╤Й╨╡╨╜╨╕╤П ╨╖╨░╤Й╨╕╤Й╨╡╨╜╤Л ╤Б╨║╨▓╨╛╨╖╨╜╤Л╨╝ ╤И╨╕╤Д╤А╨╛╨▓╨░╨╜╨╕╨╡╨╝."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

private fun copy(context: Context, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("message", text))
}

/** ╨Ъ╤А╤Г╨│╨╗╨░╤П ┬л╨┐╨╗╨░╨▓╨░╤О╤Й╨░╤П┬╗ ╨║╨╜╨╛╨┐╨║╨░ ╤Б ╤В╨╡╨╜╤М╤О. */
@Composable
private fun FloatingCircle(onClick: () -> Unit, content: @Composable () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shadowElevation = 4.dp,
        modifier = Modifier.size(52.dp),
    ) { Box(contentAlignment = Alignment.Center) { content() } }
}

/** ╨Т╨╝╨╡╤Б╤В╨╛ ╨┐╨╛╨╗╤П ╨▓╨▓╨╛╨┤╨░, ╨╡╤Б╨╗╨╕ ╤Б╨╛╨▒╨╡╤Б╨╡╨┤╨╜╨╕╨║ ╨╖╨░╨▒╨╗╨╛╨║╨╕╤А╨╛╨▓╨░╨╜. */
@Composable
private fun BlockedBar(onUnblock: () -> Unit) {
    Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 8.dp, vertical = 6.dp)) {
        Surface(shape = RoundedCornerShape(26.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh, shadowElevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(start = 20.dp, end = 4.dp, top = 2.dp, bottom = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Block, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("╨Я╨╛╨╗╤М╨╖╨╛╨▓╨░╤В╨╡╨╗╤М ╨╖╨░╨▒╨╗╨╛╨║╨╕╤А╨╛╨▓╨░╨╜", Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = onUnblock) { Text("╨а╨░╨╖╨▒╨╗╨╛╨║╨╕╤А╨╛╨▓╨░╤В╤М") }
            }
        }
    }
}

@Composable
private fun ChannelBar(subscribed: Boolean, joinText: String, muted: Boolean, onSubscribe: () -> Unit, onToggleMute: () -> Unit) {
    Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 8.dp, vertical = 6.dp)) {
        Surface(shape = RoundedCornerShape(26.dp), color = MaterialTheme.colorScheme.surfaceContainerHigh, shadowElevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
            AnimatedContent(subscribed, label = "sub", transitionSpec = { (scaleIn(spring(Spring.DampingRatioMediumBouncy)) + fadeIn()) togetherWith fadeOut() }) { sub ->
                if (!sub) {
                    Button(onClick = onSubscribe, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Icon(Icons.Rounded.Add, null)
                        Spacer(Modifier.width(8.dp))
                        Text(joinText)
                    }
                } else {
                    TextButton(onClick = onToggleMute, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Icon(if (muted) Icons.Rounded.Notifications else Icons.Rounded.NotificationsOff, null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (muted) "╨Т╨║╨╗╤О╤З╨╕╤В╤М ╨╖╨▓╤Г╨║" else "╨Т╤Л╨║╨╗╤О╤З╨╕╤В╤М ╨╖╨▓╤Г╨║")
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceRecordingBar(elapsed: Long, dragX: Float, cancelDistance: Float, modifier: Modifier) {
    val t = rememberInfiniteTransition(label = "hint")
    val nudge by t.animateFloat(0f, -10f, infiniteRepeatable(tween(700), RepeatMode.Reverse), label = "nudge")
    val cancelP = (-dragX / cancelDistance).coerceIn(0f, 1f)
    Row(modifier.padding(start = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        RecordingDot()
        Spacer(Modifier.width(8.dp))
        Text(formatDuration(elapsed), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.weight(1f))
        Text(
            "тА╣ ╨Т╨╗╨╡╨▓╨╛ тАФ ╨╛╤В╨╝╨╡╨╜╨░",
            color = if (cancelP > 0.6f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.graphicsLayer {
                translationX = dragX * 0.6f + nudge * density
                alpha = 1f - cancelP * 0.5f
            },
        )
        Spacer(Modifier.width(12.dp))
    }
}

/**
 * ╨Ъ╨╜╨╛╨┐╨║╨░ ╨╖╨░╨┐╨╕╤Б╨╕: ╨╜╨░╨╢╨░╤В╨╕╨╡ ╨┐╨╡╤А╨╡╨║╨╗╤О╤З╨░╨╡╤В ┬л╨│╨╛╨╗╨╛╤Б╨╛╨▓╨╛╨╡┬╗ тЖФ ┬л╨║╨▓╨░╨┤╤А╨░╤В╨╕╨║┬╗,
 * ╤Г╨┤╨╡╤А╨╢╨░╨╜╨╕╨╡ ╨╖╨░╨┐╨╕╤Б╤Л╨▓╨░╨╡╤В, ╨╛╤В╨┐╤Г╤Б╨║╨░╨╜╨╕╨╡ ╨╛╤В╨┐╤А╨░╨▓╨╗╤П╨╡╤В, ╤Б╨▓╨░╨╣╨┐ ╨▓╨╗╨╡╨▓╨╛ ╨╛╤В╨╝╨╡╨╜╤П╨╡╤В.
 */
@Composable
private fun RecordButton(
    mode: String,
    recording: Boolean,
    level: Float,
    onTap: () -> Unit,
    onStart: () -> Boolean,
    onDrag: (Float) -> Unit,
    onEnd: (cancel: Boolean) -> Unit,
    cancelDistance: Float,
) {
    val tap by rememberUpdatedState(onTap)
    val start by rememberUpdatedState(onStart)
    val drag by rememberUpdatedState(onDrag)
    val end by rememberUpdatedState(onEnd)
    val haptic = LocalHapticFeedback.current
    val scale by animateFloatAsState(if (recording) 1.5f else 1f, spring(Spring.DampingRatioMediumBouncy), label = "rec")
    val pulse by animateFloatAsState(if (recording) 1f + level * 0.6f else 1f, label = "pulse")
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(52.dp)) {
        if (recording) {
            Box(
                Modifier
                    .size(52.dp)
                    .graphicsLayer { scaleX = scale * pulse; scaleY = scale * pulse }
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
            )
        }
        Box(
            Modifier
                .size(52.dp)
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        var released = false
                        withTimeoutOrNull(250) {
                            waitForUpOrCancellation()
                            released = true
                        }
                        if (released) { tap(); return@awaitEachGesture }
                        if (!start()) { waitForUpOrCancellation(); return@awaitEachGesture }
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        var cancelled = false
                        while (true) {
                            val ev = awaitPointerEvent()
                            val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                            if (!ch.pressed) break
                            val dx = (ch.position.x - down.position.x).coerceAtMost(0f)
                            drag(dx)
                            ch.consume()
                            if (dx < -cancelDistance) { cancelled = true; break }
                        }
                        end(cancelled)
                        if (cancelled) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            waitForUpOrCancellation()
                        }
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            AnimatedContent(
                mode,
                label = "mode",
                transitionSpec = { (scaleIn(spring(Spring.DampingRatioMediumBouncy)) + fadeIn()) togetherWith (scaleOut() + fadeOut()) },
            ) { m ->
                Icon(
                    if (m == "voice") Icons.Rounded.Mic else Icons.Rounded.CropSquare,
                    if (m == "voice") "╨У╨╛╨╗╨╛╤Б╨╛╨▓╨╛╨╡" else "╨Ъ╨▓╨░╨┤╤А╨░╤В╨╕╨║",
                    tint = MaterialTheme.colorScheme.onPrimary,
                )
            }
        }
    }
}
