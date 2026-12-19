package com.googsu.boardgame

import androidx.compose.foundation.background
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import android.media.MediaPlayer
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.googsu.boardgame.ui.theme.BoardgameTheme
import java.util.Locale
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BoardgameTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen()
                }
            }
        }
    }
}

@Composable
fun MainScreen() {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf("주사위", "순서", "점수판", "스톱워치", "설정")
    val colors = MaterialTheme.colorScheme
    val holder = rememberSaveableStateHolder()

    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            Modifier.fillMaxWidth().background(colors.surface).padding(horizontal=8.dp, vertical=8.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            tabs.forEachIndexed { index, title ->
                val active = selectedTab == index
                Surface(
                    onClick = { selectedTab = index },
                    modifier = Modifier.weight(if (index == 3) 1.3f else 1f).height(48.dp).semantics { selected = active },
                    color = if (active) colors.primaryContainer else colors.surface,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(title, fontSize=14.sp, fontWeight=if (active) FontWeight.Bold else FontWeight.Medium)
                    }
                }
            }
        }

        holder.SaveableStateProvider(selectedTab) {
            when (selectedTab) {
                0 -> DiceScreen()
                1 -> OrderScreen()
                2 -> ScoreScreen()
                3 -> StopwatchScreen()
                else -> SettingsScreen()
            }
        }
    }
}

// ---------------------------------------------------------------- 순서정하기

@Composable
fun OrderScreen() {
    var playerCount by remember { mutableIntStateOf(4) }
    val names = remember { mutableStateListOf<String>() }
    var order by remember { mutableStateOf<List<Int>>(emptyList()) }

    LaunchedEffect(playerCount) {
        while (names.size < playerCount) names.add("플레이어 ${names.size + 1}")
        while (names.size > playerCount) names.removeAt(names.lastIndex)
        order = emptyList()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("플레이 순서 정하기", fontSize = 18.sp, fontWeight = FontWeight.Bold)

        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { playerCount = (playerCount - 1).coerceAtLeast(2) },
                enabled = playerCount > 2,
                modifier = Modifier.size(52.dp),
                contentPadding = PaddingValues(0.dp)
            ) { Text("-", fontSize = 26.sp) }
            Text(
                "${playerCount}명",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(72.dp),
                textAlign = TextAlign.Center
            )
            OutlinedButton(
                onClick = { playerCount = (playerCount + 1).coerceAtMost(8) },
                enabled = playerCount < 8,
                modifier = Modifier.size(52.dp),
                contentPadding = PaddingValues(0.dp)
            ) { Text("+", fontSize = 26.sp) }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(names) { index, name ->
                val rank = order.indexOf(index)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (rank == 0) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (rank >= 0) "${rank + 1}번" else "-",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(52.dp),
                            textAlign = TextAlign.Center
                        )
                        OutlinedTextField(
                            value = name,
                            onValueChange = { names[index] = it },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Button(
            onClick = { order = (0 until playerCount).shuffled() },
            modifier = Modifier.height(56.dp).fillMaxWidth()
        ) {
            Text(if (order.isEmpty()) "순서 정하기" else "다시 섞기", fontSize = 20.sp)
        }

        if (order.isNotEmpty()) {
            Text(
                text = "선플레이어: ${names.getOrElse(order.first()) { "" }}",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

// ---------------------------------------------------------------- 점수판

private data class PlayerScore(val name: String, val score: Int)

@Composable
fun ScoreScreen() {
    val players = remember {
        mutableStateListOf(
            PlayerScore("플레이어 1", 0),
            PlayerScore("플레이어 2", 0),
            PlayerScore("플레이어 3", 0),
            PlayerScore("플레이어 4", 0)
        )
    }
    val leaderScore = players.maxOfOrNull { it.score } ?: 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            "점수판",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            itemsIndexed(players) { index, player ->
                val isLeader = player.score == leaderScore && leaderScore > 0
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isLeader) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = player.name,
                                onValueChange = { players[index] = player.copy(name = it) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${player.score}점",
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(84.dp),
                                textAlign = TextAlign.End
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(-5, -1, 1, 5, 10).forEach { delta ->
                                OutlinedButton(
                                    onClick = {
                                        players[index] = player.copy(score = player.score + delta)
                                    },
                                    modifier = Modifier.weight(1f).height(44.dp),
                                    contentPadding = PaddingValues(0.dp)
                                ) {
                                    Text(if (delta > 0) "+$delta" else "$delta", fontSize = 16.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(
                onClick = {
                    if (players.size < 8) players.add(PlayerScore("플레이어 ${players.size + 1}", 0))
                },
                enabled = players.size < 8,
                contentPadding = PaddingValues(2.dp),
                modifier = Modifier.weight(1f).height(52.dp)
            ) { Text("인원 추가", fontSize = 16.sp) }
            OutlinedButton(
                onClick = { if (players.size > 2) players.removeAt(players.lastIndex) },
                enabled = players.size > 2,
                contentPadding = PaddingValues(2.dp),
                modifier = Modifier.weight(1f).height(52.dp)
            ) { Text("인원 삭제", fontSize = 16.sp) }
            Button(
                onClick = {
                    for (i in players.indices) players[i] = players[i].copy(score = 0)
                },
                contentPadding = PaddingValues(2.dp),
                modifier = Modifier.weight(1f).height(52.dp)
            ) { Text("점수 초기화", fontSize = 16.sp) }
        }
    }
}

// ---------------------------------------------------------------- 스톱워치

@Composable
fun StopwatchScreen() {
    val context = LocalContext.current
    val view = LocalView.current
    var isRunning by remember { mutableStateOf(false) }
    var alertSoundEnabled by remember { mutableStateOf(true) }
    var startTime by remember { mutableLongStateOf(0L) }
    var elapsedTime by remember { mutableLongStateOf(0L) }
    val finishChime = remember(context) {
        MediaPlayer.create(context, R.raw.stopwatch_finish_chime).apply { isLooping = true }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "blink")
    val blinkAlpha = infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blink alpha"
    )

    DisposableEffect(Unit) {
        onDispose { finishChime.release() }
    }

    DisposableEffect(isRunning) {
        val window = (view.context as? ComponentActivity)?.window
        if (isRunning) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose { window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

    LaunchedEffect(isRunning) {
        if (isRunning) {
            startTime = System.currentTimeMillis() - elapsedTime
            while (isRunning) {
                elapsedTime = System.currentTimeMillis() - startTime
                delay(10)
            }
        }
    }

    val isAlerting = isRunning && alertSoundEnabled && elapsedTime >= ONE_MINUTE_MS

    LaunchedEffect(isAlerting) {
        if (isAlerting) {
            if (!finishChime.isPlaying) {
                finishChime.seekTo(0)
                finishChime.start()
            }
        } else if (finishChime.isPlaying) {
            finishChime.pause()
            finishChime.seekTo(0)
        }
    }

    val centiseconds = (elapsedTime / 10) % 100
    val seconds = (elapsedTime / 1000) % 60
    val minutes = elapsedTime / 60000
    val shouldBlink = isRunning && elapsedTime in 55_000L until ONE_MINUTE_MS
    val isNearEnd = elapsedTime >= ONE_MINUTE_MS
    val timeColor = when {
        isNearEnd -> MaterialTheme.colorScheme.error
        shouldBlink -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.onBackground
    }

    Column(
        modifier = Modifier
            .fillMaxSize().verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.alpha(if (shouldBlink) blinkAlpha.value else 1f)
        ) {
            Text(
                text = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds),
                fontSize = 62.sp,
                fontWeight = FontWeight.Bold,
                color = timeColor
            )
            Text(
                text = "." + String.format(Locale.getDefault(), "%02d", centiseconds),
                fontSize = 36.sp,
                fontWeight = FontWeight.Medium,
                color = timeColor
            )
        }

        Text(
            text = when {
                isNearEnd -> if (alertSoundEnabled) "1분 경과 - 알림 반복 중" else "1분 경과"
                shouldBlink -> "1분까지 ${60 - seconds}초 남음"
                else -> "1분 알림 스톱워치"
            },
            fontSize = 16.sp,
            color = when {
                isNearEnd -> MaterialTheme.colorScheme.error
                shouldBlink -> MaterialTheme.colorScheme.tertiary
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.padding(top = 12.dp),
            fontWeight = if (shouldBlink) FontWeight.Bold else FontWeight.Normal
        )

        Spacer(modifier = Modifier.height(56.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Button(
                onClick = { isRunning = !isRunning },
                modifier = Modifier.weight(1f).height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        isNearEnd -> MaterialTheme.colorScheme.error
                        shouldBlink -> MaterialTheme.colorScheme.tertiary
                        else -> MaterialTheme.colorScheme.primary
                    }
                )
            ) { Text(if (isRunning) "정지" else "시작", fontSize = 20.sp) }

            OutlinedButton(
                onClick = {
                    isRunning = false
                    elapsedTime = 0
                },
                modifier = Modifier.weight(1f).height(56.dp)
            ) { Text("초기화", fontSize = 20.sp) }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("1분 알림음", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "1분이 지나면 선택한 소리를 반복 재생",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = alertSoundEnabled,
                    onCheckedChange = { alertSoundEnabled = it }
                )
            }
        }
    }
}

// ---------------------------------------------------------------- 설정

@Composable
fun SettingsScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize().verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "도구 사용법",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        val features = listOf(
            "주사위" to "1개부터 6개까지 굴리고 합계와 최근 기록·평균을 확인할 수 있습니다.",
            "순서정하기" to "2명부터 8명까지 이름을 적고 플레이 순서 정하기.",
            "점수판" to "플레이어별 점수를 -5부터 +10까지 버튼으로 빠르게 더하고 뺍니다. 1위는 색으로 표시됩니다.",
            "스톱워치" to "실행 중에는 화면이 꺼지지 않고, 55초부터 깜빡이며 1분이 지나면 알림음이 반복됩니다."
        )

        features.forEach { (title, description) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text(
                        description,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
        }
    }
}

private const val ONE_MINUTE_MS = 60_000L
