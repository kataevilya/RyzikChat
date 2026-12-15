package app.ryzik.chat.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

/** Целевая дата: 1 января следующего года, 00:00. */
private fun nextNewYearTarget(): Long {
    val year = java.time.Year.now().value + 1
    return java.time.LocalDate.of(year, 1, 1)
        .atStartOfDay(java.time.ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()
}

/** Карточка с обратным отсчётом до Нового года (дни/часы/минуты/секунды). */
@Composable
fun NewYearCountdownCard(modifier: Modifier = Modifier) {
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            now = System.currentTimeMillis()
        }
    }
    val target = remember { nextNewYearTarget() }
    val diff = target - now
    val total = if (diff > 0) diff else 0L
    val days = total / 86400000L
    val hours = (total % 86400000L) / 3600000L
    val minutes = (total % 3600000L) / 60000L
    val seconds = (total % 60000L) / 1000L
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            "До Нового года",
            style = MaterialTheme.typography.titleMedium,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatBox("Дней", days.toString())
            StatBox("Часов", hours.toString())
            StatBox("Мин", minutes.toString())
            StatBox("Сек", seconds.toString())
        }
        if (total == 0L) {
            Text("Поздравляем с Новым годом!", style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun StatBox(label: String, value: String) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, style = MaterialTheme.typography.titleLarge)
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
