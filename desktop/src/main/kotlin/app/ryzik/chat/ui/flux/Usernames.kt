package app.ryzik.chat.ui.flux

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import app.ryzik.chat.ui.theme.GlassSurface as Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.ryzik.chat.RyzikApp
import app.ryzik.chat.data.ApiException
import app.ryzik.chat.data.AuthState
import app.ryzik.chat.data.UsernameListing
import app.ryzik.chat.data.UsernameOffer
import app.ryzik.chat.data.UsernamePrices
import app.ryzik.chat.data.userMessage
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.foundation.layout.fillMaxSize
import kotlinx.coroutines.isActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val PriceLabels = listOf("3 символа", "4 символа", "5 символов", "6–7 символов", "8 и больше")

/** Карточка «Юзернеймы» на экране FLUX и в настройках. */
@Composable
fun UsernamesCard(modifier: Modifier = Modifier) {
    val repo = RyzikApp.instance.repo
    val auth by repo.auth.collectAsState()
    val me = (auth as? AuthState.LoggedIn)?.me
    var open by remember { mutableStateOf(false) }
    Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainer, modifier = modifier) {
        Row(Modifier.clickable { open = true }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(Brush.linearGradient(FluxGradient)), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.AlternateEmail, null, tint = Color.White)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("Дополнительные юзернеймы", style = MaterialTheme.typography.titleMedium)
                Text(
                    me?.extraUsernames?.takeIf { it.isNotEmpty() }?.joinToString(", ") { "@$it" }
                        ?: "Ещё несколько @имён для профиля. Чем короче, тем дороже",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )
            }
            Text("от", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(4.dp))
            FluxAmount(500)
        }
    }
    if (open) UsernamesSheet(onDismiss = { open = false })
}

/** Шторка: свои дополнительные юзернеймы и покупка нового за FLUX. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsernamesSheet(onDismiss: () -> Unit) {
    val repo = RyzikApp.instance.repo
    val scope = rememberCoroutineScope()
    val auth by repo.auth.collectAsState()
    val me = (auth as? AuthState.LoggedIn)?.me ?: return
    var query by remember { mutableStateOf("") }
    var check by remember { mutableStateOf<UsernameOffer?>(null) }
    var checking by remember { mutableStateOf(false) }
    var buying by remember { mutableStateOf<UsernameOffer?>(null) }
    var makeMain by remember { mutableStateOf<String?>(null) }
    var release by remember { mutableStateOf<String?>(null) }
    var info by remember { mutableStateOf<String?>(null) }
    var prices by remember { mutableStateOf(UsernamePrices()) }
    LaunchedEffect(Unit) { runCatching { repo.api.usernamePrices() }.onSuccess { prices = it } }

    LaunchedEffect(query) {
        check = null
        if (query.length < 3) { checking = false; return@LaunchedEffect }
        checking = true
        delay(350)
        check = runCatching { repo.api.checkUsername(query) }.getOrElse { UsernameOffer(query, false, 0, it.userMessage()) }
        checking = false
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp).navigationBarsPadding()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Юзернеймы", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                FluxAmount(me.flux)
            }
            Text(
                "По дополнительным юзернеймам вас находят в поиске, они видны в профиле. Входить нужно по основному.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp),
            )

            // Свои юзернеймы
            UsernameRow("@${me.username}", "Основной, по нему вы входите", main = true)
            me.extraUsernames.forEach { name ->
                UsernameRow("@$name", "Дополнительный", main = false, onMakeMain = { makeMain = name }, onRelease = { release = name })
            }
            info?.let { Text(it, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp)) }

            // Покупка
            Text("Купить новый", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 20.dp, bottom = 8.dp))
            OutlinedTextField(
                query, { v -> query = v.removePrefix("@").filter { it in 'a'..'z' || it in 'A'..'Z' || it.isDigit() || it == '_' }.take(32) },
                label = { Text("Юзернейм") }, prefix = { Text("@") }, singleLine = true, shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(8.dp))
            val c = check
            when {
                query.isNotEmpty() && query.length < 3 -> Text("Минимум 3 символа", color = MaterialTheme.colorScheme.onSurfaceVariant)
                checking -> Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Проверяем…", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                c != null && c.available -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.CheckCircle, null, tint = Color(0xFF2FBF71), modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("@${c.username} свободен", modifier = Modifier.weight(1f))
                    Button(onClick = { buying = c }, shape = RoundedCornerShape(16.dp)) {
                        Text("Купить за ${formatFlux(c.price)}")
                    }
                }
                c != null -> Text(c.reason, color = MaterialTheme.colorScheme.error)
            }

            // Цены
            Text("Цены", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 20.dp, bottom = 4.dp))
            Text(
                "Можно купить до ${prices.max}. Сейчас у вас ${me.extraUsernames.size}.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            PriceLabels.zip(prices.prices).forEach { (label, price) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(label, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FluxAmount(price, iconSize = 16.dp, bold = false)
                }
            }
        }
    }

    buying?.let { c ->
        var busy by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { if (!busy) buying = null },
            shape = RoundedCornerShape(28.dp),
            title = { Text("Купить @${c.username}?") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FluxAmount(c.price)
                    Text("Юзернейм появится в профиле. Его можно сделать основным или освободить, но FLUX за него не возвращаются.", style = MaterialTheme.typography.bodyMedium)
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                Button(enabled = !busy, onClick = {
                    busy = true
                    scope.launch {
                        runCatching { repo.buyUsername(c.username) }
                            .onSuccess { buying = null; query = ""; info = "@${c.username} теперь ваш"; Confetti.fire() }
                            .onFailure { error = it.userMessage() }
                        busy = false
                    }
                }) {
                    if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                    else Text("Купить")
                }
            },
            dismissButton = { TextButton(enabled = !busy, onClick = { buying = null }) { Text("Отмена") } },
        )
    }

    makeMain?.let { name ->
        var password by remember { mutableStateOf("") }
        var busy by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { if (!busy) makeMain = null },
            shape = RoundedCornerShape(28.dp),
            title = { Text("Сделать @$name основным?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Входить нужно будет с @$name, а @${me.username} останется дополнительным.", style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(
                        password, { password = it }, label = { Text("Текущий пароль") }, singleLine = true, shape = RoundedCornerShape(16.dp),
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    )
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                TextButton(enabled = !busy && password.isNotEmpty(), onClick = {
                    busy = true; error = null
                    scope.launch {
                        runCatching { repo.changeUsername(name, password) }
                            .onSuccess { makeMain = null; info = "Теперь основной юзернейм — @$name" }
                            .onFailure { error = if (it is ApiException && it.code == "bad_credentials") "Неверный пароль" else it.userMessage() }
                        busy = false
                    }
                }) { Text(if (busy) "Сохраняем…" else "Сделать основным") }
            },
            dismissButton = { TextButton(enabled = !busy, onClick = { makeMain = null }) { Text("Отмена") } },
        )
    }

    release?.let { name ->
        var busy by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { if (!busy) release = null },
            shape = RoundedCornerShape(28.dp),
            title = { Text("Освободить @$name?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Юзернейм пропадёт из профиля, и его сможет занять кто угодно. FLUX не вернутся.")
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                TextButton(enabled = !busy, onClick = {
                    busy = true
                    scope.launch {
                        runCatching { repo.releaseUsername(name) }
                            .onSuccess { release = null; info = "@$name освобождён" }
                            .onFailure { error = it.userMessage() }
                        busy = false
                    }
                }) { Text("Освободить", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(enabled = !busy, onClick = { release = null }) { Text("Отмена") } },
        )
    }
}

@Composable
private fun UsernameRow(name: String, subtitle: String, main: Boolean, onMakeMain: () -> Unit = {}, onRelease: () -> Unit = {}) {
    var menu by remember { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(name, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            Text(subtitle, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (!main) Box {
            IconButton(onClick = { menu = true }) { Icon(Icons.Rounded.MoreVert, "Действия") }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(text = { Text("Сделать основным") }, onClick = { menu = false; onMakeMain() })
                DropdownMenuItem(text = { Text("Освободить", color = MaterialTheme.colorScheme.error) }, onClick = { menu = false; onRelease() })
            }
        }
    }
}

// ---------- RyzikSell: вкладка (покупка/продажа ников за FLUX) ----------

@Composable
private fun RyzikSellHero(balance: Long, myCount: Int, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(30.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF1A103F), Color(0xFF5A35D6), Color(0xFF1FA7D8))))
            .padding(20.dp)
    ) {
        Box(Modifier.align(Alignment.TopEnd).size(120.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.06f)))
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(52.dp).clip(RoundedCornerShape(18.dp))
                        .background(Brush.linearGradient(listOf(Color(0xFFFFC86B), Color(0xFFFF6FAE)))),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Storefront, null, tint = Color.White, modifier = Modifier.size(28.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("RyzikSell", style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.ExtraBold)
                    Text("Покупка и продажа ников за FLUX", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.86f))
                }
            }
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HeroStat("Баланс", balanceLabel(balance), Modifier.weight(1f))
                HeroStat("Мои ники", myCount.toString(), Modifier.weight(1f))
                HeroStat("Валюта", "FLUX", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun HeroStat(title: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.12f)).padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(title, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.75f))
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

private fun balanceLabel(v: Long): String = when {
    v >= 1_000_000 -> String.format("%.1fM", v / 1_000_000.0)
    v >= 10_000 -> String.format("%.1fK", v / 1_000.0)
    else -> v.toString()
}

@Composable
private fun SellSectionCard(title: String, subtitle: String? = null, icon: androidx.compose.ui.graphics.vector.ImageVector? = null, content: @Composable () -> Unit) {
    Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainer, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    Box(Modifier.size(34.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                        Icon(icon, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
fun RyzikSellScreen(modifier: Modifier = Modifier) {
    val repo = RyzikApp.instance.repo
    val scope = rememberCoroutineScope()
    val auth by repo.auth.collectAsState()
    val me = (auth as? AuthState.LoggedIn)?.me ?: return
    var query by remember { mutableStateOf("") }
    var checking by remember { mutableStateOf(false) }
    var check by remember { mutableStateOf<UsernameOffer?>(null) }
    var pricesState by remember { mutableStateOf(UsernamePrices()) }
    var buyTarget by remember { mutableStateOf<UsernameOffer?>(null) }
    var makeMainTarget by remember { mutableStateOf<String?>(null) }
    var releaseTarget by remember { mutableStateOf<String?>(null) }
    var sellTarget by remember { mutableStateOf<String?>(null) }
    var cancelTarget by remember { mutableStateOf<String?>(null) }
    var buyMarket by remember { mutableStateOf<UsernameListing?>(null) }
    var info by remember { mutableStateOf<String?>(null) }
    val prices = pricesState

    var marketQuery by remember { mutableStateOf("") }
    var market by remember { mutableStateOf<List<UsernameListing>>(emptyList()) }
    var marketLoading by remember { mutableStateOf(false) }
    var marketError by remember { mutableStateOf<String?>(null) }
    var marketRefresh by remember { mutableStateOf(0) }
    fun refreshMarket() { marketRefresh++ }

    LaunchedEffect(Unit) { runCatching { repo.api.usernamePrices() }.onSuccess { pricesState = it } }

    LaunchedEffect(query) {
        check = null
        if (query.length < 3) { checking = false; return@LaunchedEffect }
        checking = true
        try {
            delay(350)
            check = repo.api.checkUsername(query)
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            check = UsernameOffer(query, false, 0, e.userMessage())
        } finally {
            if (kotlinx.coroutines.currentCoroutineContext().isActive) checking = false
        }
    }

    LaunchedEffect(marketQuery, marketRefresh) {
        marketLoading = true
        marketError = null
        try {
            delay(300)
            market = repo.usernameMarket(marketQuery.trim())
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            market = emptyList()
            val msg = e.userMessage()
            marketError = if (msg.contains("404") || msg.contains("Not Found", true)) "Маркет никнеймов появится после обновления сервера" else msg
        } finally {
            if (kotlinx.coroutines.currentCoroutineContext().isActive) marketLoading = false
        }
    }

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RyzikSellHero(me.flux, me.extraUsernames.size, Modifier.padding(top = 10.dp))

        SellSectionCard("Ваши ники", "Основной и дополнительные никнеймы", Icons.Rounded.AlternateEmail) {
            SellUsernameRow("@${me.username}", "Основной юзернейм", main = true)
            me.extraUsernames.forEach { name ->
                val listed = market.find { it.username.equals(name, true) && it.resolvedSellerId == me.id }
                SellUsernameRow(
                    name = "@$name",
                    subtitle = if (listed != null) "На продаже за ${listed.price} FLUX" else "Дополнительный юзернейм",
                    main = false,
                    onMakeMain = { makeMainTarget = name },
                    onRelease = { releaseTarget = name },
                    onSell = { sellTarget = name },
                    onCancelSale = if (listed != null) { { cancelTarget = name } } else null,
                )
            }
            if (me.extraUsernames.isEmpty()) {
                Text("Дополнительных ников пока нет.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
            if (me.extraUsernames.size >= prices.max) {
                Text("Использованы все ${prices.max} слотов.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
            }
        }

        SellSectionCard("Купить свободный ник", "Проверьте имя и купите его за FLUX", Icons.Rounded.Search) {
            OutlinedTextField(
                value = query, onValueChange = { query = it.filter { c -> c.isLetterOrDigit() || c == '_' }.take(32) },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                label = { Text("Новый юзернейм") }, prefix = { Text("@") },
                trailingIcon = { if (checking) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) },
                shape = RoundedCornerShape(16.dp),
            )
            check?.let { c ->
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (c.available) Color(0xFF2FBF71).copy(alpha = 0.10f) else MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (c.available) Icons.Rounded.CheckCircle else Icons.Rounded.AlternateEmail, null,
                            tint = if (c.available) Color(0xFF2FBF71) else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                when {
                                    c.available -> "@${c.username} свободен"
                                    c.reason == "for_sale" -> "@${c.username} продаётся на маркете"
                                    else -> "@${c.username} занят"
                                },
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(if (c.available) "Можно купить за ${c.price} FLUX" else (c.reason ?: ""), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (c.available) Button(onClick = { buyTarget = c }) { Text("Купить") }
                    }
                }
            }
        }

        SellSectionCard("Маркет ников", "Ники, которые продают другие пользователи", Icons.Rounded.Storefront) {
            OutlinedTextField(
                value = marketQuery, onValueChange = { marketQuery = it.filter { c -> c.isLetterOrDigit() || c == '_' }.take(32) },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                label = { Text("Поиск по маркету") }, prefix = { Text("@") },
                shape = RoundedCornerShape(16.dp),
            )
            Spacer(Modifier.height(10.dp))
            val marketForOthers = market.filter { it.resolvedSellerId != me.id }
            when {
                marketLoading -> Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.Center) { CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp) }
                marketError != null -> {
                    Text(marketError ?: "Ошибка", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    TextButton(onClick = { refreshMarket() }) { Text("Повторить") }
                }
                marketForOthers.isEmpty() -> {
                    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.45f)).padding(16.dp), contentAlignment = Alignment.Center) {
                        Text("пока нет объявлений — можно выставить свой ник первым", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    }
                }
                else -> marketForOthers.forEach { item -> SellMarketRow(item, onBuy = { buyMarket = item }) }
            }
        }

        SellSectionCard("Цены за свободные ники", "Чем короче ник — тем дороже", Icons.Rounded.Sell) {
            prices.prices.forEachIndexed { i, price ->
                val label = PriceLabels.getOrNull(i) ?: "${i + 3} символов"
                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(label, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FluxAmount(price, iconSize = 16.dp, bold = false)
                }
                if (i != prices.prices.lastIndex) {
                    Box(Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)))
                }
            }
        }

        info?.let { Text(it, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 4.dp)) }
    }

    buyTarget?.let { c ->
        var busy by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }
        var ok by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { if (!busy) buyTarget = null },
            confirmButton = {
                Button(enabled = !busy && !ok, onClick = {
                    busy = true; error = null
                    scope.launch {
                        runCatching { repo.buyUsername(c.username) }
                            .onSuccess { ok = true; info = "Теперь ваш ник: @${c.username}"; query = ""; check = null }
                            .onFailure { error = it.userMessage() }
                        busy = false
                    }
                }) { Text(if (busy) "Покупка..." else "Купить за ${c.price}") }
            },
            dismissButton = { TextButton(onClick = { buyTarget = null }, enabled = !busy) { Text(if (ok) "Готово" else "Отмена") } },
            title = { Text(if (ok) "Ник куплен" else "Купить @${c.username}") },
            text = {
                Column {
                    Text(if (ok) "Юзернейм @${c.username} добавлен в ваш профиль." else "Ник @${c.username} будет добавлен к вашему профилю. Его можно будет сделать основным позже.")
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }
                }
            },
        )
    }

    buyMarket?.let { item ->
        var busy by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }
        var ok by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { if (!busy) buyMarket = null },
            confirmButton = {
                Button(enabled = !busy && !ok, onClick = {
                    busy = true; error = null
                    scope.launch {
                        runCatching { repo.buyUsernameFromMarket(item.username, item.price) }
                            .onSuccess { ok = true; info = "Вы купили @${item.username}"; refreshMarket() }
                            .onFailure { error = it.userMessage() }
                        busy = false
                    }
                }) { Text(if (busy) "Покупка..." else "Купить за ${item.price}") }
            },
            dismissButton = { TextButton(onClick = { buyMarket = null }, enabled = !busy) { Text(if (ok) "Готово" else "Отмена") } },
            title = { Text(if (ok) "Ник куплен" else "Купить @${item.username}") },
            text = {
                Column {
                    Text(if (ok) "Юзернейм @${item.username} теперь ваш." else "Вы покупаете @${item.username} у ${item.resolvedSellerDisplayName.ifBlank { item.resolvedSellerUsername }} за ${item.price} FLUX.")
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }
                }
            },
        )
    }

    sellTarget?.let { name ->
        var priceText by remember { mutableStateOf("1000") }
        var busy by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { if (!busy) sellTarget = null },
            confirmButton = {
                Button(enabled = !busy, onClick = {
                    val p = priceText.toLongOrNull() ?: 0L
                    if (p <= 0) { error = "Укажите цену в FLUX"; return@Button }
                    busy = true; error = null
                    scope.launch {
                        runCatching { repo.listUsernameForSale(name, p) }
                            .onSuccess { sellTarget = null; info = "@$name выставлен на продажу за $p FLUX"; refreshMarket() }
                            .onFailure { error = it.userMessage() }
                        busy = false
                    }
                }) { Text(if (busy) "Сохраняем..." else "Выставить") }
            },
            dismissButton = { TextButton(onClick = { sellTarget = null }, enabled = !busy) { Text("Отмена") } },
            title = { Text("Продать @$name") },
            text = {
                Column {
                    Text("Другие пользователи смогут купить этот ник за FLUX.")
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = priceText, onValueChange = { priceText = it.filter(Char::isDigit).take(9) }, label = { Text("Цена в FLUX") }, singleLine = true, shape = RoundedCornerShape(16.dp))
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }
                }
            },
        )
    }

    cancelTarget?.let { name ->
        var busy by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { if (!busy) cancelTarget = null },
            confirmButton = {
                TextButton(enabled = !busy, onClick = {
                    busy = true; error = null
                    scope.launch {
                        runCatching { repo.cancelUsernameListing(name) }
                            .onSuccess { cancelTarget = null; info = "@$name снят с продажи"; refreshMarket() }
                            .onFailure { error = it.userMessage() }
                        busy = false
                    }
                }) { Text(if (busy) "Снимаем..." else "Снять с продажи", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { cancelTarget = null }, enabled = !busy) { Text("Отмена") } },
            title = { Text("Снять @$name с продажи?") },
            text = {
                Column {
                    Text("Ник вернётся в ваш профиль и исчезнет с маркета.")
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }
                }
            },
        )
    }

    makeMainTarget?.let { name ->
        var password by remember { mutableStateOf("") }
        var busy by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { if (!busy) makeMainTarget = null },
            shape = RoundedCornerShape(28.dp),
            title = { Text("Сделать @$name основным?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Текущий основной ник станет дополнительным, а @$name — основным.", style = MaterialTheme.typography.bodyMedium)
                    OutlinedTextField(
                        password, { password = it }, label = { Text("Пароль аккаунта") }, singleLine = true, shape = RoundedCornerShape(16.dp),
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    )
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                TextButton(enabled = !busy && password.isNotEmpty(), onClick = {
                    busy = true; error = null
                    scope.launch {
                        runCatching { repo.changeUsername(name, password) }
                            .onSuccess { makeMainTarget = null; info = "Теперь основной ник — @$name" }
                            .onFailure { error = if (it is ApiException && it.code == "bad_credentials") "Неверный пароль" else it.userMessage() }
                        busy = false
                    }
                }) { Text(if (busy) "Меняем..." else "Сделать основным") }
            },
            dismissButton = { TextButton(enabled = !busy, onClick = { makeMainTarget = null }) { Text("Отмена") } },
        )
    }

    releaseTarget?.let { name ->
        var busy by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { if (!busy) releaseTarget = null },
            shape = RoundedCornerShape(28.dp),
            title = { Text("Освободить @$name?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Юзернейм станет свободным. FLUX за покупку не возвращается. Если ник выставлен на продажу — сначала снимите его с продажи.")
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                }
            },
            confirmButton = {
                TextButton(enabled = !busy, onClick = {
                    busy = true
                    scope.launch {
                        runCatching { repo.releaseUsername(name) }
                            .onSuccess { releaseTarget = null; info = "@$name освобождён" }
                            .onFailure { error = it.userMessage() }
                        busy = false
                    }
                }) { Text(if (busy) "Освобождаем..." else "Освободить", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(enabled = !busy, onClick = { releaseTarget = null }) { Text("Отмена") } },
        )
    }
}

@Composable
private fun SellUsernameRow(
    name: String,
    subtitle: String,
    main: Boolean,
    onMakeMain: () -> Unit = {},
    onRelease: () -> Unit = {},
    onSell: () -> Unit = {},
    onCancelSale: (() -> Unit)? = null,
) {
    var menu by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().padding(vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.55f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(38.dp).clip(CircleShape).background(Brush.linearGradient(FluxGradient)), contentAlignment = Alignment.Center) {
            Text(name.removePrefix("@").take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(name, fontWeight = FontWeight.SemiBold)
                if (main) {
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer).padding(horizontal = 8.dp, vertical = 3.dp)) {
                        Text("основной", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                } else if (onCancelSale != null) {
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.clip(CircleShape).background(Color(0xFFFFA726).copy(alpha = 0.18f)).padding(horizontal = 8.dp, vertical = 3.dp)) {
                        Text("на продаже", style = MaterialTheme.typography.labelSmall, color = Color(0xFFEF6C00))
                    }
                }
            }
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (!main) {
            Box {
                IconButton(onClick = { menu = true }) { Icon(Icons.Rounded.MoreVert, "Действия") }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(text = { Text("Сделать основным") }, onClick = { menu = false; onMakeMain() })
                    if (onCancelSale != null) {
                        DropdownMenuItem(text = { Text("Снять с продажи") }, onClick = { menu = false; onCancelSale() })
                    } else {
                        DropdownMenuItem(text = { Text("Продать за FLUX") }, onClick = { menu = false; onSell() })
                    }
                    DropdownMenuItem(text = { Text("Освободить") }, onClick = { menu = false; onRelease() })
                }
            }
        }
    }
}

@Composable
private fun SellMarketRow(item: UsernameListing, onBuy: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.6f),
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(listOf(Color(0xFF00BFA5), Color(0xFF2F7BFF)))), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.ShoppingBag, null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("@${item.username}", fontWeight = FontWeight.Bold)
                val seller = item.resolvedSellerDisplayName.ifBlank { item.resolvedSellerUsername }.ifBlank { "Пользователь" }
                Text("Продавец: $seller", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Box(Modifier.clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                    FluxAmount(item.price, iconSize = 14.dp)
                }
                Spacer(Modifier.height(8.dp))
                Button(onClick = onBuy, shape = RoundedCornerShape(12.dp)) { Text("Купить") }
            }
        }
    }
}
