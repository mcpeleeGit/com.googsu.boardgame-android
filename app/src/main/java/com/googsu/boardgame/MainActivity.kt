package com.googsu.boardgame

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
import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.googsu.boardgame.ui.theme.BoardgameTheme
import java.util.Locale
import kotlin.random.Random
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
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("주사위", "순서정하기", "점수판", "스톱워치", "설정")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            modifier = Modifier.height(64.dp),
            edgePadding = 8.dp
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    modifier = Modifier.height(64.dp),
                    text = { Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
                )
            }
        }

        when (selectedTab) {
            0 -> DiceScreen()
            1 -> OrderScreen()
            2 -> ScoreScreen()
            3 -> StopwatchScreen()
            else -> SettingsScreen()
        }
    }
}

// ---------------------------------------------------------------- 주사위

@Composable
fun DiceScreen() {
    var diceCount by remember { mutableIntStateOf(1) }
    var isRolling by remember { mutableStateOf(false) }
    var diceValues by remember { mutableStateOf(listOf(1)) }
    var rotationAngles by remember { mutableStateOf(listOf(0f)) }
    // 최근 굴림 기록 (합계 기준, 최신순 최대 10개) — googsu.com 주사위 페이지의 통계와 같은 개념
    val rollHistory = remember { mutableStateListOf<Int>() }

    val infiniteTransition = rememberInfiniteTransition(label = "dice")
    val diceRotation = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dice rotation"
    )

    LaunchedEffect(isRolling) {
        if (isRolling) {
            delay(1000)
            diceValues = List(diceCount) { Random.nextInt(1, 7) }
            rotationAngles = List(diceCount) { Random.nextFloat() * 360f }
            rollHistory.add(0, diceValues.sum())
            while (rollHistory.size > 10) rollHistory.removeAt(rollHistory.lastIndex)
            isRolling = false
        }
    }

    LaunchedEffect(diceCount) {
        diceValues = List(diceCount) { index -> diceValues.getOrElse(index) { 1 } }
        rotationAngles = List(diceCount) { index -> rotationAngles.getOrElse(index) { 0f } }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("주사위 개수", fontSize = 20.sp, fontWeight = FontWeight.Medium)
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { diceCount = (diceCount - 1).coerceAtLeast(1) },
                    enabled = diceCount > 1 && !isRolling,
                    modifier = Modifier.size(56.dp),
                    contentPadding = PaddingValues(0.dp)
                ) { Text("-", fontSize = 28.sp) }
                Text(
                    "${diceCount}개",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(72.dp),
                    textAlign = TextAlign.Center
                )
                OutlinedButton(
                    onClick = { diceCount = (diceCount + 1).coerceAtMost(6) },
                    enabled = diceCount < 6 && !isRolling,
                    modifier = Modifier.size(56.dp),
                    contentPadding = PaddingValues(0.dp)
                ) { Text("+", fontSize = 28.sp) }
            }
        }

        Column(
            modifier = Modifier.height(160.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            diceValues.take(diceCount).withIndex().chunked(3).forEach { rowDice ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    rowDice.forEach { indexedValue ->
                        DiceView(
                            value = indexedValue.value,
                            rotation = if (isRolling) diceRotation.value
                            else rotationAngles.getOrElse(indexedValue.index) { 0f },
                            modifier = Modifier.size(if (diceCount <= 2) 140.dp else 72.dp)
                        )
                    }
                }
            }
        }

        Button(
            onClick = { isRolling = true },
            enabled = !isRolling,
            modifier = Modifier.height(56.dp).width(200.dp)
        ) {
            Text(if (isRolling) "굴리는 중..." else "주사위 굴리기", fontSize = 20.sp)
        }

        Text(
            text = "합계: ${diceValues.take(diceCount).sum()}",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )

        if (rollHistory.isNotEmpty()) {
            val average = rollHistory.average()
            Text(
                text = "최근 ${rollHistory.size}회 평균 ${String.format(Locale.getDefault(), "%.1f", average)} · 최고 ${rollHistory.max()}",
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = rollHistory.joinToString(" · "),
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun DiceView(value: Int, rotation: Float, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        rotate(rotation) {
            drawRect(color = Color.White, topLeft = Offset.Zero, size = size)
            drawRect(
                color = Color.Black,
                topLeft = Offset.Zero,
                size = size,
                style = Stroke(width = 6f)
            )
            val dotRadius = size.minDimension / 8
            val center = Offset(size.width / 2, size.height / 2)
            val left = size.width * 0.25f
            val right = size.width * 0.75f
            val top = size.height * 0.25f
            val middle = size.height * 0.5f
            val bottom = size.height * 0.75f
            val pipColor = if (value == 1) Color(0xFFD32F2F) else Color.Black
            val pips = when (value) {
                1 -> listOf(center)
                2 -> listOf(Offset(left, top), Offset(right, bottom))
                3 -> listOf(Offset(left, top), center, Offset(right, bottom))
                4 -> listOf(
                    Offset(left, top), Offset(right, top),
                    Offset(left, bottom), Offset(right, bottom)
                )
                5 -> listOf(
                    Offset(left, top), Offset(right, top), center,
                    Offset(left, bottom), Offset(right, bottom)
                )
                else -> listOf(
                    Offset(left, top), Offset(right, top),
                    Offset(left, middle), Offset(right, middle),
                    Offset(left, bottom), Offset(right, bottom)
                )
            }
            pips.forEach { drawCircle(pipColor, dotRadius, it) }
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
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("선플레이어와 순서를 무작위로 정합니다", fontSize = 18.sp, fontWeight = FontWeight.Medium)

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
                        else MaterialTheme.colorScheme.surfaceVariant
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
            .padding(24.dp),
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
                        else MaterialTheme.colorScheme.surfaceVariant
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
                modifier = Modifier.weight(1f).height(52.dp)
            ) { Text("플레이어 추가", fontSize = 16.sp) }
            OutlinedButton(
                onClick = { if (players.size > 2) players.removeAt(players.lastIndex) },
                enabled = players.size > 2,
                modifier = Modifier.weight(1f).height(52.dp)
            ) { Text("플레이어 삭제", fontSize = 16.sp) }
            Button(
                onClick = {
                    for (i in players.indices) players[i] = players[i].copy(score = 0)
                },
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
            .fillMaxSize()
            .padding(24.dp),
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
                fontSize = 88.sp,
                fontWeight = FontWeight.Bold,
                color = timeColor
            )
            Text(
                text = "." + String.format(Locale.getDefault(), "%02d", centiseconds),
                fontSize = 56.sp,
                fontWeight = FontWeight.Medium,
                color = timeColor
            )
        }

        Text(
            text = when {
                isNearEnd -> if (alertSoundEnabled) "1분 경과 - 알림 반복 중" else "1분 경과"
                shouldBlink -> "1분까지 ${60 - seconds}초 남음"
                else -> "분:초.1/100초"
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
                modifier = Modifier.width(160.dp).height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        isNearEnd -> MaterialTheme.colorScheme.error
                        shouldBlink -> MaterialTheme.colorScheme.tertiary
                        else -> MaterialTheme.colorScheme.primary
                    }
                )
            ) { Text(if (isRunning) "정지" else "시작", fontSize = 20.sp) }

            Button(
                onClick = {
                    isRunning = false
                    elapsedTime = 0
                },
                modifier = Modifier.width(160.dp).height(56.dp)
            ) { Text("리셋", fontSize = 20.sp) }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("1분 알림음", fontSize = 18.sp, fontWeight = FontWeight.Medium)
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
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "앱 설정",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        val features = listOf(
            "주사위" to "1개부터 6개까지 굴리고 합계와 최근 기록·평균을 확인할 수 있습니다.",
            "순서정하기" to "2명부터 8명까지 이름을 적고 선플레이어와 순서를 무작위로 정합니다.",
            "점수판" to "플레이어별 점수를 -5부터 +10까지 버튼으로 빠르게 더하고 뺍니다. 1위는 색으로 표시됩니다.",
            "스톱워치" to "실행 중에는 화면이 꺼지지 않고, 55초부터 깜빡이며 1분이 지나면 알림음이 반복됩니다."
        )

        features.forEach { (title, description) ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(title, fontSize = 18.sp, fontWeight = FontWeight.Medium)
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
