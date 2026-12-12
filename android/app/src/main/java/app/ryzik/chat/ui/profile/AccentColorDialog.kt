package app.ryzik.chat.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import app.ryzik.chat.ui.theme.SeedColors

/** Диалог выбора цвета акцента: пресеты из [SeedColors] плюс ввод своего в HEX (RRGGBB). */
@Composable
fun AccentColorDialog(
    current: Int?,
    onPick: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var hex by remember(current) { mutableStateOf(current?.let { "%06X".format(it and 0xFFFFFF) } ?: "") }
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Text("Цвет акцента", style = MaterialTheme.typography.titleLarge)
            Text(
                "Выберите один из цветов или введите свой в HEX (RRGGBB).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SeedColors.forEachIndexed { i, (color, name) ->
                    val selected = current == color.toArgb()
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(color, color.copy(alpha = 0.6f))))
                            .border(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                shape = CircleShape,
                            )
                            .clickable { onPick(color.toArgb()) },
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = hex,
                onValueChange = { hex = it.filter { c -> c in "0123456789abcdefABCDEF" } },
                label = { Text("Свой цвет (RRGGBB)") },
                singleLine = true,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    if (hex.length == 6 && hex.matches(Regex("[0-9A-Fa-f]{6}"))) {
                        val c = 0xFF000000.toInt() or Integer.parseInt(hex, 16)
                        onPick(c)
                    }
                }) { Text("Применить") }
                TextButton(onClick = onDismiss) { Text("Готово") }
            }
        }
    }
}
