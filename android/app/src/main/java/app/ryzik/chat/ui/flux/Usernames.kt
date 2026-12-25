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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlternateEmail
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.ryzik.chat.RyzikApp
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

private val PriceLabels = listOf("3 ╤Б╨╕╨╝╨▓╨╛╨╗╨░", "4 ╤Б╨╕╨╝╨▓╨╛╨╗╨░", "5 ╤Б╨╕╨╝╨▓╨╛╨╗╨╛╨▓", "6-7 ╤Б╨╕╨╝╨▓╨╛╨╗╨╛╨▓", "8 ╨╕ ╨▒╨╛╨╗╤М╤И╨╡")

/** ╨Ъ╨░╤А╤В╨╛╤З╨║╨░ ┬л╨о╨╖╨╡╤А╨╜╨╡╨╣╨╝╤Л┬╗ ╨╜╨░ ╤Н╨║╤А╨░╨╜╨╡ FLUX ╨╕ ╨▓ ╨╜╨░╤Б╤В╤А╨╛╨╣╨║╨░╤Е. */
@Composable
fun UsernamesCard(modifier: Modifier = Modifier) {
    val repo = RyzikApp.instance.repo
    val auth by repo.auth.collectAsState()
    val me = (auth as? AuthState.LoggedIn)?.me
    var open by remember { mutableStateOf(false) }
    Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surfaceContainer, modifier = modifier) {
        Row(Modifier.clickable { open = true }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(46.dp).clip(RoundedCornerShape(16.dp)).background(Brush.linearGradient(FluxGradient)), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Storefront, null, tint = Color.White)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("RyzikSell", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    me?.extraUsernames?.takeIf { it.isNotEmpty() }?.joinToString(", ") { "@$it" }
                        ?: "╨Ь╨░╤А╨║╨╡╤В╨┐╨╗╨╡╨╣╤Б ╨╜╨╕╨║╨╜╨╡╨╣╨╝╨╛╨▓ ╨╖╨░ FLUX",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("╨╛╤В", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                FluxAmount(500, iconSize = 15.dp)
            }
        }
    }
    if (open) UsernamesSheet(onDismiss = { open = false })
}

/** ╨и╤В╨╛╤А╨║╨░: ╤Б╨▓╨╛╨╕ ╨┤╨╛╨┐╨╛╨╗╨╜╨╕╤В╨╡╨╗╤М╨╜╤Л╨╡ ╤О╨╖╨╡╤А╨╜╨╡╨╣╨╝╤Л ╨╕ ╨┐╨╛╨║╤Г╨┐╨║╨░ ╨╜╨╛╨▓╨╛╨│╨╛ ╨╖╨░ FLUX. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsernamesSheet(onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        UsernamesContent(Modifier.padding(bottom = 24.dp).navigationBarsPadding())
    }
}

/** ╨Ю╤В╨┤╨╡╨╗╤М╨╜╨░╤П ╨▓╨║╨╗╨░╨┤╨║╨░ RyzikSell: ╨┐╨╗╨╛╤Й╨░╨┤╨║╨░ ╨╜╨╕╨║╨╛╨▓ тАФ ╤Б╨▓╨╛╨╕ ╨╜╨╕╨║╨╕, ╨╝╨░╤А╨║╨╡╤В ╨╕ ╨┐╨╛╨║╤Г╨┐╨║╨░ ╨╖╨░ FLUX. */
@Composable
fun RyzikSellScreen(modifier: Modifier = Modifier) {
    val auth by RyzikApp.instance.repo.auth.collectAsState()
    val me = (auth as? AuthState.LoggedIn)?.me ?: return
    Column(modifier.fillMaxSize()) {
        UsernamesContent(
            contentPadding = Modifier.padding(bottom = 24.dp),
            showHeader = false,
            topContent = {
                RyzikSellHero(
                    balance = me.flux,
                    myCount = me.extraUsernames.size,
                    modifier = Modifier.padding(top = 10.dp, bottom = 4.dp),
                )
            },
        )
    }
}

@Composable
private fun RyzikSellHero(balance: Long, myCount: Int, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(30.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF1A103F), Color(0xFF5A35D6), Color(0xFF1FA7D8))
                )
            )
            .padding(20.dp)
    ) {
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .size(120.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.06f))
        )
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
                    Text("╨┐╨╛╨║╤Г╨┐╨░╨╣ ╨╕ ╨┐╤А╨╛╨┤╨░╨▓╨░╨╣ ╨╜╨╕╨║╨╕ ╨╖╨░ FLUX", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.86f))
                }
            }
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HeroStat("╨▒╨░╨╗╨░╨╜╤Б", balanceLabel(balance), Modifier.weight(1f))
                HeroStat("╤В╨▓╨╛╨╕ ╨╜╨╕╨║╨╕", myCount.toString(), Modifier.weight(1f))
                HeroStat("╨▓╨░╨╗╤О╤В╨░", "FLUX", Modifier.weight(1f))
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
private fun SectionCard(title: String, subtitle: String? = null, icon: androidx.compose.ui.graphics.vector.ImageVector? = null, content: @Composable () -> Unit) {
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

/** ╨Ю╨▒╤Й╨╡╨╡ ╤Б╨╛╨┤╨╡╤А╨╢╨╕╨╝╨╛╨╡ ╨┐╨╗╨╛╤Й╨░╨┤╨║╨╕: ╤Б╨┐╨╕╤Б╨╛╨║ ╨╜╨╕╨║╨╛╨▓, ╨╝╨░╤А╨║╨╡╤В, ╨┐╨╛╨║╤Г╨┐╨║╨░/╨┐╤А╨╛╨┤╨░╨╢╨░ ╨╖╨░ FLUX. */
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
            marketError = if (msg.contains("404") || msg.contains("Not Found", true)) "╨Ь╨░╤А╨║╨╡╤В ╨╜╨╕╨║╨╜╨╡╨╣╨╝╨╛╨▓ ╨┐╨╛╤П╨▓╨╕╤В╤Б╤П ╨┐╨╛╤Б╨╗╨╡ ╨╛╨▒╨╜╨╛╨▓╨╗╨╡╨╜╨╕╤П ╤Б╨╡╤А╨▓╨╡╤А╨░" else msg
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

    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).then(contentPadding), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        topContent?.invoke()
        if (showHeader) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("╨о╨╖╨╡╤А╨╜╨╡╨╣╨╝╤Л", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                FluxAmount(me.flux)
            }
            Text(
                "╨Я╨╛╨║╤Г╨┐╨░╨╣╤В╨╡ ╤Б╨▓╨╛╨▒╨╛╨┤╨╜╤Л╨╡ ╨╜╨╕╨║╨╕ ╨╕╨╗╨╕ ╨╜╨╕╨║╨╕ ╨┤╤А╤Г╨│╨╕╤Е ╨┐╨╛╨╗╤М╨╖╨╛╨▓╨░╤В╨╡╨╗╨╡╨╣ ╨╖╨░ FLUX. ╨б╨▓╨╛╨╕ ╨┤╨╛╨┐. ╨╜╨╕╨║╨╕ ╨╝╨╛╨╢╨╜╨╛ ╨▓╤Л╤Б╤В╨░╨▓╨╕╤В╤М ╨╜╨░ ╨┐╤А╨╛╨┤╨░╨╢╤Г.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        SectionCard("╨Т╨░╤И╨╕ ╨╜╨╕╨║╨╕", "╨Ю╤Б╨╜╨╛╨▓╨╜╨╛╨╣ ╨╕ ╨┤╨╛╨┐╨╛╨╗╨╜╨╕╤В╨╡╨╗╤М╨╜╤Л╨╡ ╨╜╨╕╨║╨╜╨╡╨╣╨╝╤Л", Icons.Rounded.AlternateEmail) {
            UsernameRow("@${me.username}", "╨Ю╤Б╨╜╨╛╨▓╨╜╨╛╨╣ ╤О╨╖╨╡╤А╨╜╨╡╨╣╨╝", main = true)
            me.extraUsernames.forEach { name ->
                val listed = market.find { it.username.equals(name, true) && it.resolvedSellerId == me.id }
                UsernameRow(
                    name = "@$name",
                    subtitle = if (listed != null) "╨Э╨░ ╨┐╤А╨╛╨┤╨░╨╢╨╡ ╨╖╨░ ${listed.price} FLUX" else "╨Ф╨╛╨┐╨╛╨╗╨╜╨╕╤В╨╡╨╗╤М╨╜╤Л╨╣ ╤О╨╖╨╡╤А╨╜╨╡╨╣╨╝",
                    main = false,
                    onMakeMain = { makeMainTarget = name },
                    onRelease = { releaseTarget = name },
                    onSell = { sellTarget = name },
                    onCancelSale = if (listed != null) { { cancelTarget = name } } else null,
                )
            }
            if (me.extraUsernames.isEmpty()) {
                Text("╨Ф╨╛╨┐╨╛╨╗╨╜╨╕╤В╨╡╨╗╤М╨╜╤Л╤Е ╨╜╨╕╨║╨╛╨▓ ╨┐╨╛╨║╨░ ╨╜╨╡╤В.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
            if (me.extraUsernames.size >= prices.max) {
                Text("╨Ш╤Б╨┐╨╛╨╗╤М╨╖╨╛╨▓╨░╨╜╤Л ╨▓╤Б╨╡ ${prices.max} ╤Б╨╗╨╛╤В╨╛╨▓.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
            }
        }

        SectionCard("╨Ъ╤Г╨┐╨╕╤В╤М ╤Б╨▓╨╛╨▒╨╛╨┤╨╜╤Л╨╣ ╨╜╨╕╨║", "╨Я╤А╨╛╨▓╨╡╤А╤М╤В╨╡ ╨╕╨╝╤П ╨╕ ╨║╤Г╨┐╨╕╤В╨╡ ╨╡╨│╨╛ ╨╖╨░ FLUX", Icons.Rounded.Search) {
            OutlinedTextField(
                value = query, onValueChange = { query = it.filter { c -> c.isLetterOrDigit() || c == '_' }.take(32) },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                label = { Text("╨Э╨╛╨▓╤Л╨╣ ╤О╨╖╨╡╤А╨╜╨╡╨╣╨╝") }, prefix = { Text("@") },
                trailingIcon = { if (checking) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) },
                shape = RoundedCornerShape(16.dp),
            )
            check?.let { c ->
                Spacer(Modifier.height(10.dp))
                Surface(shape = RoundedCornerShape(16.dp), color = if (c.available) Color(0xFF2FBF71).copy(alpha = 0.10f) else MaterialTheme.colorScheme.surfaceContainerHigh, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (c.available) Icons.Rounded.CheckCircle else Icons.Rounded.AlternateEmail,
                            null,
                            tint = if (c.available) Color(0xFF2FBF71) else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                when {
                                    c.available -> "@${c.username} ╤Б╨▓╨╛╨▒╨╛╨┤╨╡╨╜"
                                    c.reason == "for_sale" -> "@${c.username} ╨┐╤А╨╛╨┤╨░╤С╤В╤Б╤П ╨╜╨░ ╨╝╨░╤А╨║╨╡╤В╨╡"
                                    else -> "@${c.username} ╨╖╨░╨╜╤П╤В"
                                },
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(if (c.available) "╨Ь╨╛╨╢╨╜╨╛ ╨║╤Г╨┐╨╕╤В╤М ╨╖╨░ ${c.price} FLUX" else (c.reason ?: ""), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (c.available) Button(onClick = { buyTarget = c }) { Text("╨Ъ╤Г╨┐╨╕╤В╤М") }
                    }
                }
            }
        }

        SectionCard("╨Ь╨░╤А╨║╨╡╤В ╨╜╨╕╨║╨╛╨▓", "╨Э╨╕╨║╨╕, ╨║╨╛╤В╨╛╤А╤Л╨╡ ╨┐╤А╨╛╨┤╨░╤О╤В ╨┤╤А╤Г╨│╨╕╨╡ ╨┐╨╛╨╗╤М╨╖╨╛╨▓╨░╤В╨╡╨╗╨╕", Icons.Rounded.Storefront) {
            OutlinedTextField(
                value = marketQuery, onValueChange = { marketQuery = it.filter { c -> c.isLetterOrDigit() || c == '_' }.take(32) },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                label = { Text("╨Я╨╛╨╕╤Б╨║ ╨┐╨╛ ╨╝╨░╤А╨║╨╡╤В╤Г") }, prefix = { Text("@") },
                shape = RoundedCornerShape(16.dp),
            )
            Spacer(Modifier.height(10.dp))
            val marketForOthers = market.filter { it.resolvedSellerId != me.id }
            when {
                marketLoading -> Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.Center) { CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp) }
                marketError != null -> {
                    Text(marketError ?: "╨Ю╤И╨╕╨▒╨║╨░", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    TextButton(onClick = { refreshMarket() }) { Text("╨Я╨╛╨▓╤В╨╛╤А╨╕╤В╤М") }
                }
                marketForOthers.isEmpty() -> {
                    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.45f)).padding(16.dp), contentAlignment = Alignment.Center) {
                        Text("╨┐╨╛╨║╨░ ╨╜╨╡╤В ╨╛╨▒╤К╤П╨▓╨╗╨╡╨╜╨╕╨╣ тАФ ╨╝╨╛╨╢╨╜╨╛ ╨▓╤Л╤Б╤В╨░╨▓╨╕╤В╤М ╤Б╨▓╨╛╨╣ ╨╜╨╕╨║ ╨┐╨╡╤А╨▓╤Л╨╝", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                    }
                }
                else -> marketForOthers.forEach { item -> MarketRow(item, onBuy = { buyMarket = item }) }
            }
        }

        SectionCard("╨ж╨╡╨╜╤Л ╨╖╨░ ╤Б╨▓╨╛╨▒╨╛╨┤╨╜╤Л╨╡ ╨╜╨╕╨║╨╕", "╨з╨╡╨╝ ╨║╨╛╤А╨╛╤З╨╡ ╨╜╨╕╨║ тАФ ╤В╨╡╨╝ ╨┤╨╛╤А╨╛╨╢╨╡", Icons.Rounded.Sell) {
            prices.prices.forEachIndexed { i, price ->
                val label = PriceLabels.getOrNull(i) ?: "${i + 3} ╤Б╨╕╨╝╨▓╨╛╨╗╨╛╨▓"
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
                            .onSuccess { ok = true; info = "╨в╨╡╨┐╨╡╤А╤М ╨▓╨░╤И ╨╜╨╕╨║: @${c.username}"; query = ""; check = null }
                            .onFailure { error = it.userMessage() }
                        busy = false
                    }
                }) { Text(if (busy) "╨Я╨╛╨║╤Г╨┐╨║╨░..." else "╨Ъ╤Г╨┐╨╕╤В╤М ╨╖╨░ ${c.price}") }
            },
            dismissButton = { TextButton(onClick = { buyTarget = null }, enabled = !busy) { Text(if (ok) "╨У╨╛╤В╨╛╨▓╨╛" else "╨Ю╤В╨╝╨╡╨╜╨░") } },
            title = { Text(if (ok) "╨Э╨╕╨║ ╨║╤Г╨┐╨╗╨╡╨╜" else "╨Ъ╤Г╨┐╨╕╤В╤М @${c.username}") },
            text = {
                Column {
                    Text(if (ok) "╨о╨╖╨╡╤А╨╜╨╡╨╣╨╝ @${c.username} ╨┤╨╛╨▒╨░╨▓╨╗╨╡╨╜ ╨▓ ╨▓╨░╤И ╨┐╤А╨╛╤Д╨╕╨╗╤М." else "╨Э╨╕╨║ @${c.username} ╨▒╤Г╨┤╨╡╤В ╨┤╨╛╨▒╨░╨▓╨╗╨╡╨╜ ╨║ ╨▓╨░╤И╨╡╨╝╤Г ╨┐╤А╨╛╤Д╨╕╨╗╤О. ╨Х╨│╨╛ ╨╝╨╛╨╢╨╜╨╛ ╨▒╤Г╨┤╨╡╤В ╤Б╨┤╨╡╨╗╨░╤В╤М ╨╛╤Б╨╜╨╛╨▓╨╜╤Л╨╝ ╨┐╨╛╨╖╨╢╨╡.")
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
                            .onSuccess { ok = true; info = "╨Т╤Л ╨║╤Г╨┐╨╕╨╗╨╕ @${item.username}"; refreshMarket() }
                            .onFailure { error = it.userMessage() }
                        busy = false
                    }
                }) { Text(if (busy) "╨Я╨╛╨║╤Г╨┐╨║╨░..." else "╨Ъ╤Г╨┐╨╕╤В╤М ╨╖╨░ ${item.price}") }
            },
            dismissButton = { TextButton(onClick = { buyMarket = null }, enabled = !busy) { Text(if (ok) "╨У╨╛╤В╨╛╨▓╨╛" else "╨Ю╤В╨╝╨╡╨╜╨░") } },
            title = { Text(if (ok) "╨Э╨╕╨║ ╨║╤Г╨┐╨╗╨╡╨╜" else "╨Ъ╤Г╨┐╨╕╤В╤М @${item.username}") },
            text = {
                Column {
                    Text(if (ok) "╨о╨╖╨╡╤А╨╜╨╡╨╣╨╝ @${item.username} ╤В╨╡╨┐╨╡╤А╤М ╨▓╨░╤И." else "╨Т╤Л ╨┐╨╛╨║╤Г╨┐╨░╨╡╤В╨╡ @${item.username} ╤Г ${item.resolvedSellerDisplayName.ifBlank { item.resolvedSellerUsername }} ╨╖╨░ ${item.price} FLUX.")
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
                    if (p <= 0) { error = "╨г╨║╨░╨╢╨╕╤В╨╡ ╤Ж╨╡╨╜╤Г ╨▓ FLUX"; return@Button }
                    busy = true; error = null
                    scope.launch {
                        runCatching { repo.listUsernameForSale(name, p) }
                            .onSuccess { sellTarget = null; info = "@$name ╨▓╤Л╤Б╤В╨░╨▓╨╗╨╡╨╜ ╨╜╨░ ╨┐╤А╨╛╨┤╨░╨╢╤Г ╨╖╨░ $p FLUX"; refreshMarket() }
                            .onFailure { error = it.userMessage() }
                        busy = false
                    }
                }) { Text(if (busy) "╨б╨╛╤Е╤А╨░╨╜╤П╨╡╨╝..." else "╨Т╤Л╤Б╤В╨░╨▓╨╕╤В╤М") }
            },
            dismissButton = { TextButton(onClick = { sellTarget = null }, enabled = !busy) { Text("╨Ю╤В╨╝╨╡╨╜╨░") } },
            title = { Text("╨Я╤А╨╛╨┤╨░╤В╤М @$name") },
            text = {
                Column {
                    Text("╨Ф╤А╤Г╨│╨╕╨╡ ╨┐╨╛╨╗╤М╨╖╨╛╨▓╨░╤В╨╡╨╗╨╕ ╤Б╨╝╨╛╨│╤Г╤В ╨║╤Г╨┐╨╕╤В╤М ╤Н╤В╨╛╤В ╨╜╨╕╨║ ╨╖╨░ FLUX.")
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = priceText, onValueChange = { priceText = it.filter(Char::isDigit).take(9) }, label = { Text("╨ж╨╡╨╜╨░ ╨▓ FLUX") }, singleLine = true)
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
                            .onSuccess { cancelTarget = null; info = "@$name ╤Б╨╜╤П╤В ╤Б ╨┐╤А╨╛╨┤╨░╨╢╨╕"; refreshMarket() }
                            .onFailure { error = it.userMessage() }
                        busy = false
                    }
                }) { Text(if (busy) "╨б╨╜╨╕╨╝╨░╨╡╨╝..." else "╨б╨╜╤П╤В╤М ╤Б ╨┐╤А╨╛╨┤╨░╨╢╨╕") }
            },
            dismissButton = { TextButton(onClick = { cancelTarget = null }, enabled = !busy) { Text("╨Ю╤В╨╝╨╡╨╜╨░") } },
            title = { Text("╨б╨╜╤П╤В╤М @$name ╤Б ╨┐╤А╨╛╨┤╨░╨╢╨╕") },
            text = {
                Column {
                    Text("╨Ю╨▒╤К╤П╨▓╨╗╨╡╨╜╨╕╨╡ ╨▒╤Г╨┤╨╡╤В ╤Г╨▒╤А╨░╨╜╨╛ ╤Б ╨╝╨░╤А╨║╨╡╤В╨░.")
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
                            .onSuccess { makeMainTarget = null; info = "╨Ю╤Б╨╜╨╛╨▓╨╜╨╛╨╣ ╨╜╨╕╨║ ╤В╨╡╨┐╨╡╤А╤М @$name" }
                            .onFailure { error = it.userMessage() }
                        busy = false
                    }
                }) { Text(if (busy) "╨б╨╝╨╡╨╜╨░..." else "╨б╨┤╨╡╨╗╨░╤В╤М ╨╛╤Б╨╜╨╛╨▓╨╜╤Л╨╝") }
            },
            dismissButton = { TextButton(onClick = { makeMainTarget = null }, enabled = !busy) { Text("╨Ю╤В╨╝╨╡╨╜╨░") } },
            title = { Text("╨б╨┤╨╡╨╗╨░╤В╤М @$name ╨╛╤Б╨╜╨╛╨▓╨╜╤Л╨╝") },
            text = {
                Column {
                    Text("╨Ф╨╗╤П ╤Б╨╝╨╡╨╜╤Л ╨╛╤Б╨╜╨╛╨▓╨╜╨╛╨│╨╛ ╨╜╨╕╨║╨░ ╨╜╤Г╨╢╨╡╨╜ ╤В╨╡╨║╤Г╤Й╨╕╨╣ ╨┐╨░╤А╨╛╨╗╤М.")
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("╨в╨╡╨║╤Г╤Й╨╕╨╣ ╨┐╨░╤А╨╛╨╗╤М") }, singleLine = true)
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
                            .onSuccess { releaseTarget = null; info = "@$name ╨╛╤Б╨▓╨╛╨▒╨╛╨╢╨┤╤С╨╜" }
                            .onFailure { error = it.userMessage() }
                        busy = false
                    }
                }) { Text(if (busy) "╨Ю╤Б╨▓╨╛╨▒╨╛╨╢╨┤╨░╨╡╨╝..." else "╨Ю╤Б╨▓╨╛╨▒╨╛╨┤╨╕╤В╤М") }
            },
            dismissButton = { TextButton(onClick = { releaseTarget = null }, enabled = !busy) { Text("╨Ю╤В╨╝╨╡╨╜╨░") } },
            title = { Text("╨Ю╤Б╨▓╨╛╨▒╨╛╨┤╨╕╤В╤М @$name") },
            text = {
                Column {
                    Text("╨о╨╖╨╡╤А╨╜╨╡╨╣╨╝ ╤Б╤В╨░╨╜╨╡╤В ╤Б╨▓╨╛╨▒╨╛╨┤╨╜╤Л╨╝. FLUX ╨╖╨░ ╨┐╨╛╨║╤Г╨┐╨║╤Г ╨╜╨╡ ╨▓╨╛╨╖╨▓╤А╨░╤Й╨░╨╡╤В╤Б╤П. ╨Х╤Б╨╗╨╕ ╨╜╨╕╨║ ╨▓╤Л╤Б╤В╨░╨▓╨╗╨╡╨╜ ╨╜╨░ ╨┐╤А╨╛╨┤╨░╨╢╤Г тАФ ╤Б╨╜╨░╤З╨░╨╗╨░ ╤Б╨╜╨╕╨╝╨╕╤В╨╡ ╨╡╨│╨╛ ╤Б ╨┐╤А╨╛╨┤╨░╨╢╨╕.")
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
                        Text("╨╛╤Б╨╜╨╛╨▓╨╜╨╛╨╣", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                } else if (onCancelSale != null) {
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.clip(CircleShape).background(Color(0xFFFFA726).copy(alpha = 0.18f)).padding(horizontal = 8.dp, vertical = 3.dp)) {
                        Text("╨╜╨░ ╨┐╤А╨╛╨┤╨░╨╢╨╡", style = MaterialTheme.typography.labelSmall, color = Color(0xFFEF6C00))
                    }
                }
            }
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (!main) {
            Box {
                IconButton(onClick = { menu = true }) { Icon(Icons.Rounded.MoreVert, "╨Ф╨╡╨╣╤Б╤В╨▓╨╕╤П") }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(text = { Text("╨б╨┤╨╡╨╗╨░╤В╤М ╨╛╤Б╨╜╨╛╨▓╨╜╤Л╨╝") }, onClick = { menu = false; onMakeMain() })
                    if (onCancelSale != null) {
                        DropdownMenuItem(text = { Text("╨б╨╜╤П╤В╤М ╤Б ╨┐╤А╨╛╨┤╨░╨╢╨╕") }, onClick = { menu = false; onCancelSale() })
                    } else {
                        DropdownMenuItem(text = { Text("╨Я╤А╨╛╨┤╨░╤В╤М ╨╖╨░ FLUX") }, onClick = { menu = false; onSell() })
                    }
                    DropdownMenuItem(text = { Text("╨Ю╤Б╨▓╨╛╨▒╨╛╨┤╨╕╤В╤М") }, onClick = { menu = false; onRelease() })
                }
            }
        }
    }
}

@Composable
private fun MarketRow(item: UsernameListing, onBuy: () -> Unit) {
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
                val seller = item.resolvedSellerDisplayName.ifBlank { item.resolvedSellerUsername }.ifBlank { "╨Я╨╛╨╗╤М╨╖╨╛╨▓╨░╤В╨╡╨╗╤М" }
                Text("╨Я╤А╨╛╨┤╨░╨▓╨╡╤Ж: $seller", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Box(Modifier.clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                    FluxAmount(item.price, iconSize = 14.dp)
                }
                Spacer(Modifier.height(8.dp))
                Button(onClick = onBuy, shape = RoundedCornerShape(12.dp)) { Text("╨Ъ╤Г╨┐╨╕╤В╤М") }
            }
        }
    }
}
