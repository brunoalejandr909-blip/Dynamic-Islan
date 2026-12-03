package com.example.dynamicisland

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// ---------- Modelo de actividades de la isla ----------

sealed class IslandActivity {
    object None : IslandActivity()
    data class Music(val playing: Boolean, val progress: Float, val title: String, val artist: String) : IslandActivity()
    data class CallIncoming(val name: String) : IslandActivity()
    data class CallActive(val name: String, val seconds: Int) : IslandActivity()
    data class Timer(val remaining: Int, val running: Boolean) : IslandActivity()
    data class Notification(val app: String, val text: String) : IslandActivity()
}

fun formatSeconds(total: Int): String {
    val m = total / 60
    val s = total % 60
    return "%d:%02d".format(m, s)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                DynamicIslandDemo()
            }
        }
    }
}

// ---------- Pantalla principal con el panel de demostración ----------

@Composable
fun DynamicIslandDemo() {
    var activity by remember { mutableStateOf<IslandActivity>(IslandActivity.None) }
    var expanded by remember { mutableStateOf(false) }

    var musicPlaying by remember { mutableStateOf(true) }
    var musicProgress by remember { mutableStateOf(0.2f) }
    var callSeconds by remember { mutableStateOf(0) }
    var timerRemaining by remember { mutableStateOf(300) }
    var timerRunning by remember { mutableStateOf(true) }

    // Música: el progreso avanza mientras se reproduce
    LaunchedEffect(musicPlaying, activity is IslandActivity.Music) {
        while (musicPlaying && activity is IslandActivity.Music) {
            delay(300)
            musicProgress = (musicProgress + 0.004f).coerceAtMost(1f)
            if (musicProgress >= 1f) musicPlaying = false
            activity = IslandActivity.Music(musicPlaying, musicProgress, "Horizonte Claro", "Mara Vidal")
        }
    }
    // Llamada activa: cuenta la duración en tiempo real
    LaunchedEffect(activity is IslandActivity.CallActive) {
        while (activity is IslandActivity.CallActive) {
            delay(1000)
            callSeconds += 1
            activity = IslandActivity.CallActive("Elena", callSeconds)
        }
    }
    // Temporizador: cuenta regresiva real
    LaunchedEffect(timerRunning, activity is IslandActivity.Timer) {
        while (timerRunning && activity is IslandActivity.Timer && timerRemaining > 0) {
            delay(1000)
            timerRemaining = (timerRemaining - 1).coerceAtLeast(0)
            activity = IslandActivity.Timer(timerRemaining, timerRunning)
        }
        if (timerRemaining == 0 && activity is IslandActivity.Timer) {
            timerRunning = false
            activity = IslandActivity.Timer(0, false)
        }
    }
    // Notificación: desaparece sola tras unos segundos
    LaunchedEffect(activity is IslandActivity.Notification) {
        if (activity is IslandActivity.Notification) {
            delay(4000)
            if (activity is IslandActivity.Notification) {
                activity = IslandActivity.None
                expanded = false
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 90.dp, start = 20.dp, end = 20.dp)
        ) {
            Text("Buenas tardes", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text(
                "Modo demostración de la Isla Dinámica",
                color = Color.Gray,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 4.dp, bottom = 28.dp)
            )

            DemoButton("Reproducir música") {
                musicProgress = 0.2f
                musicPlaying = true
                activity = IslandActivity.Music(true, 0.2f, "Horizonte Claro", "Mara Vidal")
                expanded = false
            }
            DemoButton("Llamada entrante") {
                activity = IslandActivity.CallIncoming("Elena")
                expanded = true
            }
            DemoButton("Temporizador (5 min)") {
                timerRemaining = 300
                timerRunning = true
                activity = IslandActivity.Timer(300, true)
                expanded = false
            }
            DemoButton("Notificación") {
                activity = IslandActivity.Notification("Mensajes", "Elena: ¿Llegas a tiempo?")
                expanded = false
            }
            DemoButton("Inactivo") {
                activity = IslandActivity.None
                expanded = false
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 14.dp)
        ) {
            Island(
                activity = activity,
                expanded = expanded,
                onTap = { if (activity !is IslandActivity.None) expanded = !expanded },
                onAcceptCall = {
                    callSeconds = 0
                    activity = IslandActivity.CallActive("Elena", 0)
                    expanded = true
                },
                onDeclineCall = {
                    activity = IslandActivity.None
                    expanded = false
                },
                onEndCall = {
                    activity = IslandActivity.None
                    expanded = false
                },
                onTogglePlay = {
                    musicPlaying = !musicPlaying
                    activity = IslandActivity.Music(musicPlaying, musicProgress, "Horizonte Claro", "Mara Vidal")
                },
                onToggleTimer = {
                    timerRunning = !timerRunning
                    activity = IslandActivity.Timer(timerRemaining, timerRunning)
                },
                onCancelTimer = {
                    activity = IslandActivity.None
                    expanded = false
                }
            )
        }
    }
}

@Composable
fun DemoButton(label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = Color(0xFF1C1C1E),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Text(label, color = Color.White, fontSize = 15.sp, modifier = Modifier.padding(16.dp))
    }
}

// ---------- La isla y sus estados visuales ----------

@Composable
fun Island(
    activity: IslandActivity,
    expanded: Boolean,
    onTap: () -> Unit,
    onAcceptCall: () -> Unit,
    onDeclineCall: () -> Unit,
    onEndCall: () -> Unit,
    onTogglePlay: () -> Unit,
    onToggleTimer: () -> Unit,
    onCancelTimer: () -> Unit
) {
    Surface(
        onClick = onTap,
        color = Color.Black,
        shape = RoundedCornerShape(32.dp),
        modifier = Modifier.animateContentSize(animationSpec = tween(400))
    ) {
        AnimatedContent(
            targetState = Pair(activity, expanded),
            transitionSpec = { fadeIn(tween(250)) togetherWith fadeOut(tween(150)) },
            label = "island"
        ) { (act, exp) ->
            when (act) {
                is IslandActivity.None -> CompactIdle()
                is IslandActivity.Music -> if (exp) MusicExpanded(act, onTogglePlay) else MusicCompact(act)
                is IslandActivity.CallIncoming -> CallIncomingView(act, onAcceptCall, onDeclineCall)
                is IslandActivity.CallActive -> CallActiveView(act, onEndCall)
                is IslandActivity.Timer -> if (exp) TimerExpanded(act, onToggleTimer, onCancelTimer) else TimerCompact(act)
                is IslandActivity.Notification -> NotificationView(act)
            }
        }
    }
}

@Composable
fun CompactIdle() {
    Box(modifier = Modifier.width(110.dp).height(34.dp))
}

@Composable
fun AudioBars(playing: Boolean) {
    val transition = rememberInfiniteTransition(label = "bars")
    val h1 by transition.animateFloat(
        4f, 14f,
        infiniteRepeatable(tween(450, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "h1"
    )
    val h2 by transition.animateFloat(
        4f, 14f,
        infiniteRepeatable(tween(450, delayMillis = 120, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "h2"
    )
    val h3 by transition.animateFloat(
        4f, 14f,
        infiniteRepeatable(tween(450, delayMillis = 240, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "h3"
    )
    val heights = if (playing) listOf(h1, h2, h3) else listOf(4f, 4f, 4f)
    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
        heights.forEach { h ->
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(h.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.White)
            )
        }
    }
}

@Composable
fun MusicCompact(m: IslandActivity.Music) {
    Row(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Brush.linearGradient(listOf(Color(0xFFD9A441), Color(0xFF8A4B2E))))
        )
        AudioBars(playing = m.playing)
    }
}

@Composable
fun MusicExpanded(m: IslandActivity.Music, onToggle: () -> Unit) {
    Column(modifier = Modifier.width(300.dp).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFFD9A441), Color(0xFF8A4B2E))))
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(m.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text(m.artist, color = Color.Gray, fontSize = 12.sp)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { m.progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = Color.White,
            trackColor = Color(0xFF3A3A3C)
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = {}) { Icon(Icons.Filled.SkipPrevious, contentDescription = "Anterior", tint = Color.White) }
            IconButton(onClick = onToggle) {
                Icon(
                    if (m.playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = "Reproducir",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            IconButton(onClick = {}) { Icon(Icons.Filled.SkipNext, contentDescription = "Siguiente", tint = Color.White) }
        }
    }
}

@Composable
fun CallIncomingView(c: IslandActivity.CallIncoming, onAccept: () -> Unit, onDecline: () -> Unit) {
    Row(
        modifier = Modifier.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF3A3A3C)))
        Column(modifier = Modifier.weight(1f)) {
            Text(c.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text("Llamada entrante", color = Color.Gray, fontSize = 12.sp)
        }
        IconButton(onClick = onDecline) { Icon(Icons.Filled.CallEnd, contentDescription = "Rechazar", tint = Color(0xFFFF3B30)) }
        IconButton(onClick = onAccept) { Icon(Icons.Filled.Call, contentDescription = "Aceptar", tint = Color(0xFF34C759)) }
    }
}

@Composable
fun CallActiveView(c: IslandActivity.CallActive, onEnd: () -> Unit) {
    Row(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(modifier = Modifier.size(28.dp).clip(CircleShape).background(Color(0xFF3A3A3C)))
        Column {
            Text(c.name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(formatSeconds(c.seconds), color = Color.Gray, fontSize = 11.sp)
        }
        Spacer(modifier = Modifier.width(6.dp))
        IconButton(onClick = onEnd) { Icon(Icons.Filled.CallEnd, contentDescription = "Finalizar", tint = Color(0xFFFF3B30)) }
    }
}

@Composable
fun TimerCompact(t: IslandActivity.Timer) {
    Row(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(Icons.Filled.Timer, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
        Text(formatSeconds(t.remaining), color = Color.White, fontSize = 13.sp)
    }
}

@Composable
fun TimerExpanded(t: IslandActivity.Timer, onToggle: () -> Unit, onCancel: () -> Unit) {
    Column(modifier = Modifier.width(240.dp).padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Filled.Timer, contentDescription = null, tint = Color.White)
            Text(formatSeconds(t.remaining), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            IconButton(onClick = onCancel) { Icon(Icons.Filled.Close, contentDescription = "Cancelar", tint = Color.White) }
            IconButton(onClick = onToggle) {
                Icon(
                    if (t.running) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = "Pausar",
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
fun NotificationView(n: IslandActivity.Notification) {
    Row(
        modifier = Modifier.padding(14.dp).width(280.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(Icons.Filled.Notifications, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
        Column {
            Text(n.app, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(n.text, color = Color.Gray, fontSize = 12.sp)
        }
    }
}
