package app.ryzik.chat.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.ZoneId

private data class GiftDay(val day: Int, val month: Int, val label: String, val emoji: String)

private val GIFTS = listOf(
    GiftDay(15, 12, "50 Flux", "💰"),
    GiftDay(16, 12, "55 Flux", "💰"),
    GiftDay(17, 12, "100 Flux", "💰"),
    GiftDay(18, 12, "NFT Подарок", "🎁"),
    GiftDay(19, 12, "500 Flux", "💎"),
    GiftDay(20, 12, "NFT Ёлка", "🎄"),
    GiftDay(21, 12, "750 Flux", "💎"),
    GiftDay(22, 12, "NFT Колпак", "🎅"),
    GiftDay(23, 12, "1 000 Flux", "💎"),
    GiftDay(24, 12, "NFT Снеговик", "⛄"),
    GiftDay(25, 12, "1 500 Flux", "🔥"),
    GiftDay(26, 12, "NFT Леденец", "🍭"),
    GiftDay(27, 12, "2 000 Flux", "🔥"),
    GiftDay(28, 12, "NFT Пингвин", "🐧"),
    GiftDay(29, 12, "3 000 Flux", "🚀"),
    GiftDay(30, 12, "Premium 2 недели", "⭐"),
)

/** Новогодний календарь подарков (выдача админами). */
@Composable
fun GiftCalendarCard(modifier: Modifier = Modifier) {
    val today = remember { LocalDate.now(ZoneId.systemDefault()) }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF123524), Color(0xFF1B5E3A), Color(0xFF7A1F2B))
                )
            )
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("🎄 Календарь подарков", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text("выдают админы", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
        }
        Spacer(Modifier.height(10.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(GIFTS) { g ->
                val date = LocalDate.of(today.year, g.month, g.day)
                val isToday = today == date
                val past = today.isAfter(date)
                val bg = when {
                    isToday -> Color(0xFFFFD54F)
                    past -> Color.White.copy(alpha = 0.22f)
                    else -> Color.White.copy(alpha = 0.12f)
                }
                val fg = if (isToday) Color(0xFF3A2A00) else Color.White
                Column(
                    modifier = Modifier
                        .width(92.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(bg)
                        .padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("${g.day} дек", style = MaterialTheme.typography.labelSmall, color = fg.copy(alpha = 0.9f))
                    Spacer(Modifier.height(4.dp))
                    Text(g.emoji, style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(4.dp))
                    Text(g.label, style = MaterialTheme.typography.labelSmall, color = fg, fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal, maxLines = 2)
                    Spacer(Modifier.height(6.dp))
                    Box(
                        Modifier.clip(CircleShape).background(if (isToday) Color(0xFF2E7D32) else Color.White.copy(alpha = 0.18f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            when { isToday -> "сегодня"; past -> "было"; else -> "скоро" },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                        )
                    }
                }
            }
        }
    }
}
