package com.googsu.boardgame

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.random.Random

@Composable
fun DiceScreen() {
    var values by rememberSaveable { mutableStateOf(listOf(1)) }
    var history by rememberSaveable { mutableStateOf(listOf<Int>()) }
    var target by remember { mutableStateOf<List<Int>?>(null) }
    val progress = remember { Animatable(0f) }
    val rolling = target != null
    val palette = MaterialTheme.colorScheme

    LaunchedEffect(target) {
        val result = target ?: return@LaunchedEffect
        progress.animateTo(1f, tween(880, easing = LinearEasing))
        values = result
        history = (listOf(result.sum()) + history).take(10)
        target = null
        progress.snapTo(0f)
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (n in 1..6) {
                val active = values.size == n
                Surface(
                    onClick = { values = List(n) { values.getOrElse(it) { 1 } } },
                    enabled = !rolling,
                    modifier = Modifier.weight(1f).height(48.dp).semantics { contentDescription = "주사위 ${n}개" },
                    shape = RoundedCornerShape(14.dp),
                    color = if (active) palette.primary else palette.surface
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(n.toString(), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
            }
        }

        val trim = Color(0xFFFFDC92)
        Column(
            Modifier.fillMaxWidth().background(
                Brush.verticalGradient(listOf(Color(0xFF206C58), Color(0xFF093C34))),
                RoundedCornerShape(26.dp)
            ).padding(8.dp).border(1.dp,trim.copy(alpha=.56f),RoundedCornerShape(19.dp)).padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(if (rolling) "굴리는 중…" else "합계  ${values.sum()}점", color=trim, fontSize=26.sp, fontWeight=FontWeight.Bold)
            BoxWithConstraints(Modifier.fillMaxWidth().height(224.dp), contentAlignment = Alignment.Center) {
                val columns = if (values.size == 4) 2 else minOf(3,values.size)
                val edge = minOf(maxWidth / columns, if (values.size > 3) 110.dp else 190.dp)
                Column(horizontalAlignment=Alignment.CenterHorizontally) {
                    values.indices.chunked(columns).forEach { indices ->
                        Row {
                            for (i in indices) {
                                DiceCube(values[i],target?.get(i) ?: values[i],i,
                                    progress = { if (rolling) progress.value else 0f },
                                    modifier = Modifier.size(edge).semantics {
                                        contentDescription = if (rolling) "굴리는 중" else "${i+1}번 주사위 ${values[i]}점"
                                    })
                            }
                        }
                    }
                }
            }
            Text(if (rolling) " " else if (values.size == 1) "주사위 1개" else values.joinToString("  +  "), color=Color.White, fontSize=17.sp)
        }

        Button(
            onClick = { target = List(values.size) { Random.nextInt(1,7) } },
            enabled = !rolling,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(18.dp)
        ) { Text(if (rolling) "굴리는 중…" else "주사위 굴리기", fontSize=19.sp, fontWeight=FontWeight.Bold) }

        Card(colors = CardDefaults.cardColors(containerColor = palette.surface), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement=Arrangement.spacedBy(10.dp)) {
                Text("최근 기록",fontWeight=FontWeight.Bold, fontSize=18.sp)
                if (history.isEmpty()) {
                    Text("굴린 주사위의 합계를 최근 10회까지 표시합니다.",color=palette.onSurfaceVariant)
                } else {
                    val avg = String.format(Locale.getDefault(),"%.1f",history.average())
                    Text("${history.size}회 평균 ${avg}점   ·   최고 ${history.max()}점",color=palette.primary,fontWeight=FontWeight.Bold)
                    Text(history.joinToString("  ·  "),color=palette.onSurfaceVariant)
                }
            }
        }
    }
}
