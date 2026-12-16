package app.ryzik.chat.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.ryzik.chat.RyzikApp
import app.ryzik.chat.data.AppSettings
import kotlinx.coroutines.delay
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun NewYearGreetingHost() {
    val repo = RyzikApp.instance.repo
    val settings by repo.prefs.settings.collectAsState(initial = AppSettings())
    var show by remember { mutableStateOf(false) }
    var dismissed by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(settings.newYearGreetingYear, dismissed) {
        while (!dismissed) {
            val now = LocalDateTime.now(ZoneId.systemDefault())
            val year = now.year
            val isMoment = now.monthValue == 12 && now.dayOfMonth == 31 && now.hour == 23 && now.minute == 59
            val already = settings.newYearGreetingYear == year
            if (isMoment && !already) {
                show = true
                repo.prefs.update { it.copy(newYearGreetingYear = year) }
            }
            delay(1000)
        }
    }

    NewYearGreetingOverlay(show = show && !dismissed, onDismiss = { dismissed = true; show = false })
}

@Composable
private fun NewYearGreetingOverlay(show: Boolean, onDismiss: () -> Unit) {
    AnimatedVisibility(visible = show, enter = fadeIn(tween(400)) + scaleIn(initialScale = 0.9f), exit = fadeOut(tween(300))) {
        val t by rememberInfiniteTransition(label = "ny").animateFloat(
            initialValue = 0f, targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
            label = "t",
        )
        val particles = remember {
            List(70) {
                listOf(
                    Random.nextFloat(), // x
                    Random.nextFloat(), // startY
                    0.02f + Random.nextFloat() * 0.03f, // speed
                    4f + Random.nextFloat() * 6f, // size
                    Random.nextFloat(), // drift
                )
            }
        }
        val colors = listOf(Color(0xFFFFD54F), Color(0xFFFF6FAE), Color(0xFF7CFFB2), Color(0xFF7CC4FF), Color.White)
        Box(
            Modifier.fillMaxSize()
                .background(Color(0xCC0A1020))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                particles.forEachIndexed { i, p ->
                    val x = (p[0] * w + sin((t + p[4]) * 6.28f) * 30f + w) % w
                    val y = ((p[1] * h + t * p[2] * h * 18f) % (h + 40f)) - 20f
                    drawCircle(colors[i % colors.size].copy(alpha = 0.9f), radius = p[3], center = Offset(x, y))
                }
            }
            Column(
                Modifier.padding(28.dp).clip(RoundedCornerShape(28.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF2B1A57), Color(0xFFB12D5D), Color(0xFFFFB86B))))
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text("🎆", style = MaterialTheme.typography.displaySmall)
                Spacer(Modifier.height(10.dp))
                Text("с новым годом!", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text("пусть следующий год будет тёплым, удачным и с хорошими людьми рядом", style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.95f), textAlign = TextAlign.Center)
                Spacer(Modifier.height(10.dp))
                Text("нажми, чтобы закрыть", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.8f))
            }
        }
    }
}
