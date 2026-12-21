package app.ryzik.chat.ui.flux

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.ryzik.chat.RyzikApp
import app.ryzik.chat.ui.theme.ExprColors
import app.ryzik.chat.data.ApiException
import app.ryzik.chat.data.AuthState
import app.ryzik.chat.data.UsernameListing
import app.ryzik.chat.data.UsernameOffer
import app.ryzik.chat.data.UsernamePrices
import app.ryzik.chat.data.userMessage
import app.ryzik.chat.ui.theme.GlassSurface as Surface
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.launch

private val PriceLabels = listOf("3 символа", "4 символа", "5 символов", "6-7 символов", "8 и больше")

/** Карточка «Юзернеймы» на экране FLUX и в настройках. */
@Composable
fun UsernamesCard(modifier: Modifier = Modifier) {
    val repo = RyzikApp.instance.repo
    val auth by repo.auth.collectAsState()
    val me = (auth as? AuthState.LoggedIn)?.me
    var open by remember { mutableStateOf(false) }
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(ExprColors.Card)
            .border(1.dp, ExprColors.BorderSoft, RoundedCornerShape(22.dp))
            .clickable { open = true }.padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(ExprColors.Amber.copy(alpha = 0.12f)).border(1.dp, ExprColors.Amber.copy(alpha = 0.22f), CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Storefront, null, tint = ExprColors.AmberHi, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("RyzikSell", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = ExprColors.Text)
                Text(
                    me?.extraUsernames?.takeIf { it.isNotEmpty() }?.joinToString(", ") { "@$it" }
                        ?: "Маркетплейс никнеймов за FLUX",
                    style = MaterialTheme.typography.bodySmall,
                    color = ExprColors.Text2,
                    maxLines = 2,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("от", style = MaterialTheme.typography.labelSmall, color = ExprColors.Text3)
                FluxAmount(500, iconSize = 15.dp)
            }
        }
    }
    if (open) UsernamesSheet(onDismiss = { open = false })
}

/** Шторка: свои дополнительные юзернеймы и покупка нового за FLUX. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsernamesSheet(onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.Black,
    ) {
        UsernamesContent(Modifier.padding(bottom = 24.dp).navigationBarsPadding())
    }
}

/** Отдельная вкладка RyzikSell: площадка ников — свои ники, маркет и покупка за FLUX. */
@Composable
fun RyzikSellScreen(modifier: Modifier = Modifier) {
    val auth by RyzikApp.instance.repo.auth.collectAsState()
    val me = (auth as? AuthState.LoggedIn)?.me ?: return
    Column(modifier.fillMaxSize().background(Color.Black).statusBarsPadding()) {
        UsernamesContent(
            contentPadding = Modifier.padding(bottom = 110.dp),
            showHeader = false,
        )
    }
}

@Composable
private fun ExprBalancePill(balance: Long) {
    Row(
        Modifier.height(34.dp).clip(CircleShape).background(ExprColors.CardHigh)
            .border(1.dp, ExprColors.Border, CircleShape).padding(start = 9.dp, end = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Bolt, null, tint = ExprColors.Amber, modifier = Modifier.size(13.dp))
        Spacer(Modifier.width(4.dp))
        Text(formatFlux(balance), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = ExprColors.Text)
        Spacer(Modifier.width(4.dp))
        Text("FLUX", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = ExprColors.Text3)
    }
}

@Composable
private fun ExprSegmented(options: List<Pair<String, Int>>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().height(40.dp).clip(RoundedCornerShape(13.dp)).background(ExprColors.Card)
            .border(1.dp, ExprColors.BorderSoft, RoundedCornerShape(13.dp)).padding(3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        options.forEachIndexed { i, (label, count) ->
            val on = i == selected
            Row(
                Modifier.weight(1f).height(34.dp).clip(RoundedCornerShape(10.dp))
                    .background(if (on) ExprColors.CardHigher else Color.Transparent)
                    .clickable { onSelect(i) },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = if (on) ExprColors.Text else Color(0xFF74747C))
                Spacer(Modifier.width(5.dp))
                Box(
                    Modifier.clip(CircleShape).background(Color.White.copy(alpha = if (on) 0.10f else 0.08f)).padding(horizontal = 6.dp, vertical = 1.dp),
                ) {
                    Text(count.toString(), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (on) Color(0xFFD8D8DE) else ExprColors.Text2)
                }
            }
        }
    }
}

@Composable
private fun ExprSearchPill(value: String, onChange: (String) -> Unit, placeholder: String, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth().height(42.dp).clip(RoundedCornerShape(14.dp)).background(ExprColors.Card)
            .border(1.dp, ExprColors.BorderSoft, RoundedCornerShape(14.dp)).padding(horizontal = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Search, null, tint = ExprColors.Text3, modifier = Modifier.size(17.dp))
        Spacer(Modifier.width(8.dp))
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) Text(placeholder, fontSize = 14.sp, color = ExprColors.Text3, maxLines = 1)
            BasicTextField(
                value = value,
                onValueChange = onChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = ExprColors.Text, fontSize = 14.sp),
                cursorBrush = SolidColor(ExprColors.Amber),
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private fun symbolsLabel(n: Int): String {
    val m10 = n % 10
    val m100 = n % 100
    val word = when {
        m10 == 1 && m100 != 11 -> "символ"
        m10 in 2..4 && m100 !in 12..14 -> "символа"
        else -> "символов"
    }
    return "$n $word"
}

@Composable
private fun SectionCard(title: String, subtitle: String? = null, icon: androidx.compose.ui.graphics.vector.ImageVector? = null, content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(ExprColors.Card)
            .border(1.dp, ExprColors.BorderSoft, RoundedCornerShape(22.dp)).padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Box(Modifier.size(36.dp).clip(CircleShape).background(ExprColors.Amber.copy(alpha = 0.11f)).border(1.dp, ExprColors.Amber.copy(alpha = 0.18f), CircleShape), contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = ExprColors.AmberHi, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.width(10.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = ExprColors.Text)
                if (subtitle != null) Text(subtitle, fontSize = 12.sp, color = ExprColors.Text2)
            }
        }
        Spacer(Modifier.height(12.dp))
        content()
    }
}

/** Общее содержимое площадки: список ников, маркет, покупка/продажа за FLUX. */
@Composable
private fun UsernamesContent(contentPadding: Modifier = Modifier, showHeader: Boolean = true, topContent: (@Composable () -> Unit)? = null) {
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

    var tab by remember { mutableStateOf(0) }
    var chip by remember { mutableStateOf(0) }
    val marketForOthers = market.filter { it.resolvedSellerId != me.id }
    val filtered = when (chip) {
        1 -> marketForOthers.filter { it.username.length <= 5 }
        2 -> marketForOthers.filter { it.username.length <= 4 }
        else -> marketForOthers.sortedByDescending { it.listedAt }
    }

    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).then(contentPadding)) {
        topContent?.invoke()
        Row(
            Modifier.fillMaxWidth().padding(start = 18.dp, end = 16.dp, top = 10.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                if (showHeader) "Юзернеймы" else "RyzikSell",
                fontSize = if (showHeader) 28.sp else 31.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-1).sp,
                color = ExprColors.Text,
                modifier = Modifier.weight(1f),
            )
            ExprBalancePill(me.flux)
        }
        if (showHeader) {
            Text(
                "Покупайте свободные ники или ники других пользователей за FLUX. Свои доп. ники можно выставить на продажу.",
                style = MaterialTheme.typography.bodyMedium,
                color = ExprColors.Text2,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp),
            )
        }
        ExprSegmented(
            options = listOf("Маркет" to marketForOthers.size, "Мои ники" to (me.extraUsernames.size + 1)),
            selected = tab,
            onSelect = { tab = it },
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
        )

        if (tab == 0) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp)) {
                ExprSearchPill(
                    value = marketQuery,
                    onChange = { marketQuery = it.filter { c -> c.isLetterOrDigit() || c == '_' }.take(32) },
                    placeholder = "Поиск по маркету",
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf("Все", "Короткие", "Редкие", "Новые").forEachIndexed { i, label ->
                        val on = chip == i
                        Text(
                            label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (on) ExprColors.AmberInk else ExprColors.Text2,
                            modifier = Modifier.clip(CircleShape)
                                .background(if (on) ExprColors.Amber else ExprColors.Card)
                                .border(1.dp, if (on) Color.Transparent else ExprColors.BorderSoft, CircleShape)
                                .clickable { chip = i }
                                .padding(horizontal = 13.dp, vertical = 7.dp),
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                when {
                    marketLoading -> Box(Modifier.fillMaxWidth().padding(28.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                    }
                    marketError != null -> Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(ExprColors.Card)
                            .border(1.dp, ExprColors.BorderSoft, RoundedCornerShape(16.dp)).padding(14.dp),
                    ) {
                        Text(marketError ?: "Ошибка", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        TextButton(onClick = { refreshMarket() }) { Text("Повторить") }
                    }
                    filtered.isEmpty() -> Box(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(ExprColors.Card)
                            .border(1.dp, ExprColors.BorderSoft, RoundedCornerShape(16.dp)).padding(18.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            "пока нет объявлений — можно выставить свой ник первым",
                            color = ExprColors.Text3, style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    else -> {
                        val featured = filtered.first()
                        FeaturedListing(featured, onBuy = { buyMarket = featured })
                        if (filtered.size > 1) {
                            Row(
                                Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    "ЕЩЁ В ПРОДАЖЕ",
                                    fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.35.sp,
                                    color = ExprColors.Text3, modifier = Modifier.weight(1f),
                                )
                                Text(
                                    "${filtered.size - 1} лотов",
                                    fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = ExprColors.Text2,
                                )
                            }
                            filtered.drop(1).forEachIndexed { i, item ->
                                MarketRow(item, last = i == filtered.size - 2) { buyMarket = item }
                            }
                        }
                    }
                }
                if (info != null) Text(info ?: "", color = ExprColors.AmberHi, fontSize = 13.sp, modifier = Modifier.padding(top = 10.dp))
                Spacer(Modifier.height(12.dp))
            }
        } else {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (info != null) Text(info ?: "", color = ExprColors.AmberHi, fontSize = 13.sp)
                SectionCard("Ваши ники", "Основной и дополнительные никнеймы", Icons.Rounded.AlternateEmail) {
                    UsernameRow("@${me.username}", "Основной юзернейм", main = true)
                    me.extraUsernames.forEach { name ->
                        val listed = market.find { it.username.equals(name, true) && it.resolvedSellerId == me.id }
                        UsernameRow(
                            name = "@$name",
                            subtitle = if (listed != null) "На продаже за ${formatFlux(listed.price)} FLUX" else "Дополнительный юзернейм",
                            main = false,
                            onMakeMain = { makeMainTarget = name },
                            onRelease = { releaseTarget = name },
                            onSell = { sellTarget = name },
                            onCancelSale = if (listed != null) { { cancelTarget = name } } else null,
                        )
                    }
                    if (me.extraUsernames.isEmpty()) {
                        Text("Дополнительных ников пока нет.", color = ExprColors.Text3, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
                    }
                    if (me.extraUsernames.size >= prices.max) {
                        Text("Использованы все ${prices.max} слотов.", color = ExprColors.Text3, fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                }

                SectionCard("Купить свободный ник", "Проверьте имя и купите его за FLUX", Icons.Rounded.Search) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it.filter { c -> c.isLetterOrDigit() || c == '_' }.take(32) },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                        label = { Text("Новый юзернейм") }, prefix = { Text("@") },
                        trailingIcon = { if (checking) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) },
                        shape = RoundedCornerShape(14.dp),
                    )
                    check?.let { c ->
                        Spacer(Modifier.height(10.dp))
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                                .background(if (c.available) ExprColors.Green.copy(alpha = 0.08f) else ExprColors.CardHigh)
                                .border(1.dp, if (c.available) ExprColors.Green.copy(alpha = 0.22f) else ExprColors.BorderSoft, RoundedCornerShape(14.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                if (c.available) Icons.Rounded.CheckCircle else Icons.Rounded.AlternateEmail,
                                null,
                                tint = if (c.available) ExprColors.Green else ExprColors.Text2,
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    when {
                                        c.available -> "@${c.username} свободен"
                                        c.reason == "for_sale" -> "@${c.username} продаётся на маркете"
                                        else -> "@${c.username} занят"
                                    },
                                    color = ExprColors.Text,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    if (c.available) "Можно купить за ${formatFlux(c.price)} FLUX" else (c.reason ?: ""),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ExprColors.Text2,
                                )
                            }
                            if (c.available) Button(onClick = { buyTarget = c }, shape = RoundedCornerShape(10.dp)) { Text("Купить") }
                        }
                    }
                }

                SectionCard("Цены за свободные ники", "Чем короче ник — тем дороже", Icons.Rounded.Sell) {
                    prices.prices.forEachIndexed { i, price ->
                        val label = PriceLabels.getOrNull(i) ?: "${i + 3} символов"
                        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(label, modifier = Modifier.weight(1f), color = ExprColors.Text2, fontSize = 13.sp)
                            FluxAmount(price, iconSize = 16.dp, bold = false)
                        }
                        if (i != prices.prices.lastIndex) {
                            Box(Modifier.fillMaxWidth().height(1.dp).background(ExprColors.Divider))
                        }
                    }
                }
            }
        }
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
            }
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
            }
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
                    OutlinedTextField(value = priceText, onValueChange = { priceText = it.filter(Char::isDigit).take(9) }, label = { Text("Цена в FLUX") }, singleLine = true)
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }
                }
            }
        )
    }

    cancelTarget?.let { name ->
        var busy by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { if (!busy) cancelTarget = null },
            confirmButton = {
                Button(enabled = !busy, onClick = {
                    busy = true; error = null
                    scope.launch {
                        runCatching { repo.cancelUsernameListing(name) }
                            .onSuccess { cancelTarget = null; info = "@$name снят с продажи"; refreshMarket() }
                            .onFailure { error = it.userMessage() }
                        busy = false
                    }
                }) { Text(if (busy) "Снимаем..." else "Снять с продажи") }
            },
            dismissButton = { TextButton(onClick = { cancelTarget = null }, enabled = !busy) { Text("Отмена") } },
            title = { Text("Снять @$name с продажи") },
            text = {
                Column {
                    Text("Объявление будет убрано с маркета.")
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }
                }
            }
        )
    }

    makeMainTarget?.let { name ->
        var password by remember { mutableStateOf("") }
        var busy by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { if (!busy) makeMainTarget = null },
            confirmButton = {
                Button(enabled = !busy && password.isNotEmpty(), onClick = {
                    busy = true; error = null
                    scope.launch {
                        runCatching { repo.changeUsername(name, password) }
                            .onSuccess { makeMainTarget = null; info = "Основной ник теперь @$name" }
                            .onFailure { error = it.userMessage() }
                        busy = false
                    }
                }) { Text(if (busy) "Смена..." else "Сделать основным") }
            },
            dismissButton = { TextButton(onClick = { makeMainTarget = null }, enabled = !busy) { Text("Отмена") } },
            title = { Text("Сделать @$name основным") },
            text = {
                Column {
                    Text("Для смены основного ника нужен текущий пароль.")
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Текущий пароль") }, singleLine = true)
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }
                }
            }
        )
    }

    releaseTarget?.let { name ->
        var busy by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { if (!busy) releaseTarget = null },
            confirmButton = {
                Button(enabled = !busy, onClick = {
                    busy = true; error = null
                    scope.launch {
                        runCatching { repo.releaseUsername(name) }
                            .onSuccess { releaseTarget = null; info = "@$name освобождён" }
                            .onFailure { error = it.userMessage() }
                        busy = false
                    }
                }) { Text(if (busy) "Освобождаем..." else "Освободить") }
            },
            dismissButton = { TextButton(onClick = { releaseTarget = null }, enabled = !busy) { Text("Отмена") } },
            title = { Text("Освободить @$name") },
            text = {
                Column {
                    Text("Юзернейм станет свободным. FLUX за покупку не возвращается. Если ник выставлен на продажу — сначала снимите его с продажи.")
                    error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }
                }
            }
        )
    }
}

@Composable
private fun UsernameRow(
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
        Modifier.fillMaxWidth().padding(vertical = 5.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(ExprColors.CardHigh)
            .border(1.dp, ExprColors.BorderSoft, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(38.dp).clip(CircleShape).background(if (main) ExprColors.Amber else ExprColors.CardHigher)
                .border(1.dp, if (main) ExprColors.AmberHi.copy(alpha = 0.5f) else ExprColors.Border, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                name.removePrefix("@").take(1).uppercase(),
                color = if (main) ExprColors.AmberInk else ExprColors.AmberHi,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(name, fontWeight = FontWeight.Bold, fontSize = 15.5.sp, color = ExprColors.Text)
                if (main) {
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.clip(CircleShape).background(ExprColors.Amber).padding(horizontal = 8.dp, vertical = 3.dp)) {
                        Text("основной", fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.5.sp, color = ExprColors.AmberInk)
                    }
                } else if (onCancelSale != null) {
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.clip(CircleShape).background(ExprColors.Amber.copy(alpha = 0.14f)).border(1.dp, ExprColors.Amber.copy(alpha = 0.26f), CircleShape).padding(horizontal = 8.dp, vertical = 3.dp)) {
                        Text("на продаже", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = ExprColors.AmberHi)
                    }
                }
            }
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = ExprColors.Text2)
        }
        if (!main) {
            Box {
                IconButton(onClick = { menu = true }) { Icon(Icons.Rounded.MoreVert, "Действия", tint = ExprColors.Text2) }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }, containerColor = ExprColors.CardHigh) {
                    DropdownMenuItem(text = { Text("Сделать основным", color = ExprColors.Text) }, onClick = { menu = false; onMakeMain() })
                    if (onCancelSale != null) {
                        DropdownMenuItem(text = { Text("Снять с продажи", color = ExprColors.Text) }, onClick = { menu = false; onCancelSale() })
                    } else {
                        DropdownMenuItem(text = { Text("Продать за FLUX", color = ExprColors.Text) }, onClick = { menu = false; onSell() })
                    }
                    DropdownMenuItem(text = { Text("Освободить", color = Color(0xFFE5484D)) }, onClick = { menu = false; onRelease() })
                }
            }
        }
    }
}

@Composable
private fun FeaturedListing(item: UsernameListing, onBuy: () -> Unit) {
    val seller = item.resolvedSellerDisplayName.ifBlank { item.resolvedSellerUsername }.ifBlank { "Пользователь" }
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF18181B), Color(0xFF0F0F11))))
            .border(1.dp, ExprColors.Border, RoundedCornerShape(24.dp))
            .padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.clip(CircleShape).background(ExprColors.Amber).padding(horizontal = 9.dp, vertical = 4.dp),
            ) { Text("РЕДКИЙ", fontSize = 9.5.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 0.9.sp, color = ExprColors.AmberInk) }
            Spacer(Modifier.weight(1f))
            Text("ВЫБОР RYZIKSELL", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.15.sp, color = ExprColors.Text3)
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "@${item.username}",
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.9).sp,
            color = ExprColors.Text,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Продавец: $seller · ${symbolsLabel(item.username.length)}",
            fontSize = 12.5.sp,
            color = ExprColors.Text2,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("ЦЕНА", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.1.sp, color = ExprColors.Text3)
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Bolt, null, tint = ExprColors.Amber, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(formatFlux(item.price), fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = ExprColors.Text)
                    Spacer(Modifier.width(4.dp))
                    Text("FLUX", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = ExprColors.Text3)
                }
            }
            Row(
                Modifier.height(42.dp).clip(CircleShape).background(ExprColors.Amber).clickable(onClick = onBuy).padding(horizontal = 22.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) { Text("Купить", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ExprColors.AmberInk) }
        }
    }
}

@Composable
private fun MarketRow(item: UsernameListing, last: Boolean = true, onBuy: () -> Unit) {
    val seller = item.resolvedSellerDisplayName.ifBlank { item.resolvedSellerUsername }.ifBlank { "Пользователь" }
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(42.dp).clip(CircleShape).background(ExprColors.CardHigh)
                    .border(1.dp, ExprColors.Border, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    item.username.take(1).uppercase(),
                    color = ExprColors.AmberHi,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("@${item.username}", fontWeight = FontWeight.Bold, fontSize = 15.5.sp, color = ExprColors.Text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "Продавец: $seller",
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 12.sp,
                    color = ExprColors.Text2,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Bolt, null, tint = ExprColors.Amber, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(3.dp))
                    Text(formatFlux(item.price), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ExprColors.Text)
                }
                Spacer(Modifier.height(5.dp))
                Box(
                    Modifier.clip(CircleShape).background(ExprColors.Amber).clickable(onClick = onBuy).padding(horizontal = 15.dp, vertical = 6.dp),
                ) { Text("Купить", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ExprColors.AmberInk) }
            }
        }
        if (!last) Box(Modifier.fillMaxWidth().height(1.dp).background(ExprColors.Divider))
    }
}
