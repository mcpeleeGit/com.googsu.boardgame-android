package com.googsu.boardgame

import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import android.view.WindowManager
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.googsu.boardgame.ui.theme.BoardgameTheme
import kotlinx.coroutines.delay
import kotlin.random.Random
import java.util.Locale
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf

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
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        TabRow(
            selectedTabIndex = selectedTab,
            modifier = Modifier.height(64.dp)
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                modifier = Modifier.height(64.dp),
                text = { Text("주사위", fontSize = 20.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                modifier = Modifier.height(64.dp),
                text = { Text("스톱워치", fontSize = 20.sp, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                modifier = Modifier.height(64.dp),
                text = { Text("설정", fontSize = 20.sp, fontWeight = FontWeight.Bold) }
            )
        }
        
        when (selectedTab) {
            0 -> DiceScreen()
            1 -> StopwatchScreen()
            2 -> SettingsScreen()
        }
    }
}

@Composable
fun DiceScreen() {
    var diceCount by remember { mutableIntStateOf(1) }
    var isRolling by remember { mutableStateOf(false) }
    var diceValues by remember { mutableStateOf(listOf(1)) }
    var rotationAngles by remember { mutableStateOf(listOf(0f)) }
    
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
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "주사위 개수",
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { diceCount = (diceCount - 1).coerceAtLeast(1) },
                    enabled = diceCount > 1 && !isRolling,
                    modifier = Modifier.size(56.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("-", fontSize = 28.sp)
                }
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
                ) {
                    Text("+", fontSize = 28.sp)
                }
            }
        }

        Column(
            modifier = Modifier.height(160.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            diceValues
                .take(diceCount)
                .withIndex()
                .chunked(3)
                .forEach { rowDice ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    rowDice.forEach { indexedValue ->
                        DiceView(
                            value = indexedValue.value,
                            rotation = if (isRolling) {
                                diceRotation.value
                            } else {
                                rotationAngles.getOrElse(indexedValue.index) { 0f }
                            },
                            modifier = Modifier.size(if (diceCount <= 2) 140.dp else 72.dp)
                        )
                    }
                }
            }
        }
        
        Button(
            onClick = { isRolling = true },
            enabled = !isRolling,
            modifier = Modifier
                .height(56.dp)
                .width(200.dp)
        ) {
            Text(
                if (isRolling) "굴리는 중..." else "주사위 굴리기",
                fontSize = 20.sp
            )
        }

        Text(
            text = "합계: ${diceValues.take(diceCount).sum()}",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun DiceView(value: Int, rotation: Float, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        rotate(rotation) {
            // 주사위 테두리
            drawRect(
                color = Color.White,
                topLeft = Offset.Zero,
                size = size
            )
            drawRect(
                color = Color.Black,
                topLeft = Offset.Zero,
                size = size,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6f)
            )

            val dotRadius = size.minDimension / 8
            val center = Offset(size.width / 2, size.height / 2)
            
            // 주사위 점 그리기
            when (value) {
                1 -> {
                    drawCircle(Color.Black, dotRadius, center)
                }
                2 -> {
                    drawCircle(Color.Black, dotRadius, Offset(size.width * 0.25f, size.height * 0.25f))
                    drawCircle(Color.Black, dotRadius, Offset(size.width * 0.75f, size.height * 0.75f))
                }
                3 -> {
                    drawCircle(Color.Black, dotRadius, Offset(size.width * 0.25f, size.height * 0.25f))
                    drawCircle(Color.Black, dotRadius, center)
                    drawCircle(Color.Black, dotRadius, Offset(size.width * 0.75f, size.height * 0.75f))
                }
                4 -> {
                    drawCircle(Color.Black, dotRadius, Offset(size.width * 0.25f, size.height * 0.25f))
                    drawCircle(Color.Black, dotRadius, Offset(size.width * 0.75f, size.height * 0.25f))
                    drawCircle(Color.Black, dotRadius, Offset(size.width * 0.25f, size.height * 0.75f))
                    drawCircle(Color.Black, dotRadius, Offset(size.width * 0.75f, size.height * 0.75f))
                }
                5 -> {
                    drawCircle(Color.Black, dotRadius, Offset(size.width * 0.25f, size.height * 0.25f))
                    drawCircle(Color.Black, dotRadius, Offset(size.width * 0.75f, size.height * 0.25f))
                    drawCircle(Color.Black, dotRadius, center)
                    drawCircle(Color.Black, dotRadius, Offset(size.width * 0.25f, size.height * 0.75f))
                    drawCircle(Color.Black, dotRadius, Offset(size.width * 0.75f, size.height * 0.75f))
                }
                6 -> {
                    drawCircle(Color.Black, dotRadius, Offset(size.width * 0.25f, size.height * 0.25f))
                    drawCircle(Color.Black, dotRadius, Offset(size.width * 0.75f, size.height * 0.25f))
                    drawCircle(Color.Black, dotRadius, Offset(size.width * 0.25f, size.height * 0.5f))
                    drawCircle(Color.Black, dotRadius, Offset(size.width * 0.75f, size.height * 0.5f))
                    drawCircle(Color.Black, dotRadius, Offset(size.width * 0.25f, size.height * 0.75f))
                    drawCircle(Color.Black, dotRadius, Offset(size.width * 0.75f, size.height * 0.75f))
                }
            }
        }
    }
}

@Composable
fun StopwatchScreen() {
    val context = LocalContext.current
    val view = LocalView.current
    var isRunning by remember { mutableStateOf(false) }
    var alertSoundEnabled by remember { mutableStateOf(true) }
    var startTime by remember { mutableLongStateOf(0L) }
    var elapsedTime by remember { mutableLongStateOf(0L) }
    val finishChime = remember(context) {
        MediaPlayer.create(context, R.raw.stopwatch_finish_chime).apply {
            isLooping = true
        }
    }
    
    // 깜빡임 애니메이션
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
        onDispose {
            finishChime.release()
        }
    }

    DisposableEffect(isRunning) {
        val window = (view.context as? ComponentActivity)?.window
        if (isRunning) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
    
    // 현재 시간을 밀리초 단위로 업데이트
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
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.alpha(if (shouldBlink) blinkAlpha.value else 1f)
            ) {
                // 분
                Text(
                    text = String.format(Locale.getDefault(), "%02d", minutes),
                    fontSize = 96.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isNearEnd) MaterialTheme.colorScheme.error 
                           else if (shouldBlink) MaterialTheme.colorScheme.tertiary
                           else MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = ":",
                    fontSize = 96.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isNearEnd) MaterialTheme.colorScheme.error 
                           else if (shouldBlink) MaterialTheme.colorScheme.tertiary
                           else MaterialTheme.colorScheme.onBackground
                )
                // 초
                Text(
                    text = String.format(Locale.getDefault(), "%02d", seconds),
                    fontSize = 96.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isNearEnd) MaterialTheme.colorScheme.error 
                           else if (shouldBlink) MaterialTheme.colorScheme.tertiary
                           else MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = ".",
                    fontSize = 96.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isNearEnd) MaterialTheme.colorScheme.error 
                           else if (shouldBlink) MaterialTheme.colorScheme.tertiary
                           else MaterialTheme.colorScheme.onBackground
                )
                // 1/100초
                Text(
                    text = String.format(Locale.getDefault(), "%02d", centiseconds),
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isNearEnd) MaterialTheme.colorScheme.error 
                           else if (shouldBlink) MaterialTheme.colorScheme.tertiary
                           else MaterialTheme.colorScheme.onBackground
                )
            }
            
            Text(
                text = when {
                    isNearEnd -> if (alertSoundEnabled) "1분 경과 - 알림 반복 중" else "1분 경과"
                    shouldBlink -> "1분까지 ${60 - seconds}초 남음"
                    else -> "분:초.1/100초"
                },
                fontSize = 16.sp,
                color = if (isNearEnd) MaterialTheme.colorScheme.error
                        else if (shouldBlink) MaterialTheme.colorScheme.tertiary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 12.dp),
                fontWeight = if (shouldBlink) FontWeight.Bold else FontWeight.Normal
            )
        }
        
        Spacer(modifier = Modifier.height(64.dp))
        
        Row(
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Button(
                onClick = { isRunning = !isRunning },
                modifier = Modifier
                    .width(160.dp)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isNearEnd) MaterialTheme.colorScheme.error
                                   else if (shouldBlink) MaterialTheme.colorScheme.tertiary
                                   else MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    if (isRunning) "정지" else "시작",
                    fontSize = 20.sp
                )
            }
            
            Button(
                onClick = { 
                    isRunning = false
                    elapsedTime = 0
                },
                modifier = Modifier
                    .width(160.dp)
                    .height(56.dp)
            ) {
                Text(
                    "리셋",
                    fontSize = 20.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        "1분 알림음",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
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
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "스톱워치",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "실행 중에는 화면이 꺼지지 않고, 1분이 지나면 알림음이 반복됩니다.",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "주사위",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "1개부터 6개까지 굴릴 수 있고 합계를 바로 확인할 수 있습니다.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

private const val ONE_MINUTE_MS = 60_000L
