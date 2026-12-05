package com.logicmind.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random

private fun nonogramClues(line: List<Boolean>): List<Int> {
    val result = mutableListOf<Int>()
    var run = 0
    line.forEach { filled ->
        if (filled) run++ else if (run > 0) { result.add(run); run = 0 }
    }
    if (run > 0) result.add(run)
    return result.ifEmpty { listOf(0) }
}

@Composable
internal fun NonogramGame(difficulty: String, accent: Color) {
    val size = when (difficulty) { "Çok Kolay" -> 5; "Kolay" -> 7; "Normal" -> 9; "Zor" -> 11; else -> 13 }
    val solution = remember(size) {
        List(size) { r -> List(size) { c ->
            val x = c - size / 2
            val y = r - size / 2
            kotlin.math.abs(x) + kotlin.math.abs(y) <= size / 2 + (if (size == 9 && r in 2..6) 1 else 0)
        } }
    }
    val rowClues = remember(solution) { solution.map(::nonogramClues) }
    val colClues = remember(solution) { (0 until size).map { c -> nonogramClues((0 until size).map { r -> solution[r][c] }) } }
    val marks = remember(size, difficulty) { mutableStateListOf<Int>().apply { repeat(size * size) { add(0) } } }
    val solved = marks.indices.all { i -> (marks[i] == 1) == solution[i / size][i % size] && marks[i] != 0 }
    Text("Nonogram • Resmi ortaya çıkar", style = MaterialTheme.typography.titleMedium)
    Text("Dolu kareleri işaretle; boş karelere X koy. Satır ve sütun ipuçları ardışık dolu kareleri gösterir.", fontSize = 11.sp,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = .65f))
    Spacer(Modifier.height(10.dp))
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
        Column(Modifier.width(38.dp)) {
            Spacer(Modifier.height(48.dp))
            rowClues.forEach { clue ->
                Box(Modifier.height((260f / size).dp).fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    Text(clue.joinToString(" "), fontSize = 9.sp, color = accent, maxLines = 1)
                }
            }
        }
        Column(Modifier.weight(1f)) {
            Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.Bottom) {
                colClues.forEach { clue ->
                    Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.BottomCenter) {
                        Text(clue.joinToString("\n"), fontSize = 8.sp, lineHeight = 9.sp, color = accent)
                    }
                }
            }
            Column(Modifier.fillMaxWidth().aspectRatio(1f).border(1.dp, accent, RoundedCornerShape(5.dp))) {
                for (r in 0 until size) Row(Modifier.weight(1f)) {
                    for (c in 0 until size) {
                        val i = r * size + c
                        Box(Modifier.weight(1f).fillMaxHeight().padding(.5.dp)
                            .background(when (marks[i]) { 1 -> accent; 2 -> MaterialTheme.colorScheme.surfaceVariant; else -> MaterialTheme.colorScheme.surface })
                            .border(.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = .4f))
                            .clickable { marks[i] = (marks[i] + 1) % 3 },
                            contentAlignment = Alignment.Center) {
                            if (marks[i] == 2) Text("×", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
    Spacer(Modifier.height(8.dp))
    Text(if (solved) "Harika! Gizli resmi doğru tamamladın." else "İşaretlenmemiş hücre: ${marks.count { it == 0 }}",
        color = if (solved) accent else MaterialTheme.colorScheme.onSurface.copy(alpha = .75f))
    Text("Dokun: boş → dolu → X → boş", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .6f))
    TextButton(onClick = { marks.indices.forEach { marks[it] = 0 } }) { Text("Bulmacayı sıfırla") }
}

private data class MazeData(val size: Int, val passages: List<Set<Int>>)

private fun createMaze(size: Int): MazeData {
    val links = List(size * size) { mutableSetOf<Int>() }
    val visited = BooleanArray(size * size)
    val stack = ArrayDeque<Int>()
    val start = 0
    visited[start] = true
    stack.addLast(start)
    while (stack.isNotEmpty()) {
        val current = stack.last()
        val r = current / size
        val c = current % size
        val options = listOf(r - 1 to c, r + 1 to c, r to c - 1, r to c + 1)
            .filter { (rr, cc) -> rr in 0 until size && cc in 0 until size && !visited[rr * size + cc] }
        if (options.isEmpty()) stack.removeLast()
        else {
            val (rr, cc) = options.random()
            val next = rr * size + cc
            links[current].add(next)
            links[next].add(current)
            visited[next] = true
            stack.addLast(next)
        }
    }
    return MazeData(size, links.map { it.toSet() })
}

@Composable
internal fun MazeGame(difficulty: String, accent: Color) {
    val size = when (difficulty) { "Çok Kolay" -> 5; "Kolay" -> 7; "Normal" -> 9; "Zor" -> 11; else -> 13 }
    var mazeSeed by remember(size, difficulty) { mutableIntStateOf(0) }
    val maze = remember(size, difficulty, mazeSeed) { createMaze(size) }
    var current by remember(size, difficulty, mazeSeed) { mutableIntStateOf(0) }
    val visited = remember(size, difficulty, mazeSeed) { mutableStateListOf<Int>().apply { add(0) } }
    val goal = size * size - 1
    Text("Labirent • Çıkışı bul", style = MaterialTheme.typography.titleMedium)
    Text("Sadece açık bağlantılardan ilerleyebilirsin. Başlangıç sol üst, çıkış sağ alt.", fontSize = 11.sp,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = .65f))
    Spacer(Modifier.height(10.dp))
    Column(Modifier.fillMaxWidth().aspectRatio(1f).border(2.dp, accent, RoundedCornerShape(6.dp)).padding(2.dp)) {
        for (r in 0 until size) Row(Modifier.weight(1f)) {
            for (c in 0 until size) {
                val i = r * size + c
                val reachable = i == current || i in maze.passages[current]
                val openUp = r > 0 && (i - size) in maze.passages[i]
                val openDown = r < size - 1 && (i + size) in maze.passages[i]
                val openLeft = c > 0 && (i - 1) in maze.passages[i]
                val openRight = c < size - 1 && (i + 1) in maze.passages[i]
                Box(Modifier.weight(1f).fillMaxHeight().padding(.5.dp)
                    .background(when { i == current -> accent; i == goal -> Color(0xFF3B9B72); i in visited -> accent.copy(alpha = .22f); else -> MaterialTheme.colorScheme.surface })
                    .drawBehind {
                        val stroke = 2.5.dp.toPx()
                        if (!openUp) drawLine(accent, Offset(0f, 0f), Offset(size.width, 0f), strokeWidth = stroke)
                        if (!openDown) drawLine(accent, Offset(0f, size.height), Offset(size.width, size.height), strokeWidth = stroke)
                        if (!openLeft) drawLine(accent, Offset(0f, 0f), Offset(0f, size.height), strokeWidth = stroke)
                        if (!openRight) drawLine(accent, Offset(size.width, 0f), Offset(size.width, size.height), strokeWidth = stroke)
                    }
                    .clickable(enabled = reachable && current != goal) {
                        current = i
                        if (i !in visited) visited.add(i)
                    }, contentAlignment = Alignment.Center) {
                    Text(when (i) { current -> "●"; goal -> "⚑"; 0 -> "S"; else -> "" },
                        fontSize = if (size > 9) 8.sp else 11.sp,
                        color = if (i == current) Color.White else MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
    Text(if (current == goal) "Çıkışı buldun! ${visited.size - 1} hücre ilerledin." else "İlerleme: ${visited.size - 1} adım • Hedefe uzaklık: ${kotlin.math.abs(goal / size - current / size) + kotlin.math.abs(goal % size - current % size)}",
        color = if (current == goal) accent else MaterialTheme.colorScheme.onSurface.copy(alpha = .75f))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { current = 0; visited.clear(); visited.add(0) }, modifier = Modifier.weight(1f)) { Text("Başa dön") }
        Button(onClick = { mazeSeed++; current = 0 }, modifier = Modifier.weight(1f)) { Text("Yeni labirent") }
    }
}

@Composable
internal fun SimonMemoryGame(difficulty: String, accent: Color) {
    val speed = when (difficulty) { "Çok Kolay" -> 850L; "Kolay" -> 700L; "Normal" -> 550L; "Zor" -> 400L; else -> 280L }
    val target = when (difficulty) { "Çok Kolay" -> 6; "Kolay" -> 8; "Normal" -> 10; "Zor" -> 12; else -> 15 }
    val colors = listOf(Color(0xFFE45D5D), Color(0xFF4EAD78), Color(0xFF548CE0), Color(0xFFE0B34F))
    val labels = listOf("Kırmızı", "Yeşil", "Mavi", "Sarı")
    val sequence = remember(difficulty) { mutableStateListOf<Int>() }
    var playbackToken by remember(difficulty) { mutableIntStateOf(0) }
    var started by remember(difficulty) { mutableStateOf(false) }
    var showing by remember(difficulty) { mutableStateOf(false) }
    var active by remember(difficulty) { mutableIntStateOf(-1) }
    var inputIndex by remember(difficulty) { mutableIntStateOf(0) }
    var round by remember(difficulty) { mutableIntStateOf(0) }
    var message by remember(difficulty) { mutableStateOf("Başlat'a dokun ve diziyi takip et.") }

    LaunchedEffect(playbackToken, started) {
        if (started) {
            showing = true
            active = -1
            delay(300)
            for (step in sequence.indices) {
                active = sequence[step]
                delay(speed)
                active = -1
                delay(180)
            }
            showing = false
            inputIndex = 0
            message = "Şimdi aynı sırayla dokun."
        }
    }

    Text("Simon • Diziyi hatırla", style = MaterialTheme.typography.titleMedium)
    Text("Tur: $round / $target • Hız: ${if (speed >= 700) "Yavaş" else if (speed >= 400) "Orta" else "Hızlı"}",
        fontSize = 12.sp, color = accent)
    Text(message, fontSize = 12.sp)
    Spacer(Modifier.height(10.dp))
    Column(Modifier.fillMaxWidth().aspectRatio(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (r in 0..1) Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (c in 0..1) {
                val index = r * 2 + c
                Box(Modifier.weight(1f).fillMaxHeight()
                    .background(if (active == index) colors[index] else colors[index].copy(alpha = .35f), RoundedCornerShape(18.dp))
                    .border(2.dp, if (active == index) Color.White else colors[index], RoundedCornerShape(18.dp))
                    .clickable(enabled = started && !showing && round > 0) {
                        if (sequence.getOrNull(inputIndex) == index) {
                            inputIndex++
                            if (inputIndex == sequence.size) {
                                round++
                                if (round > target) {
                                    started = false
                                    message = "Tebrikler! ${target} turu tamamladın."
                                } else {
                                    sequence.add(Random.nextInt(4))
                                    playbackToken++
                                    message = "Doğru! Yeni dizi geliyor."
                                }
                            }
                        } else {
                            started = false
                            active = -1
                            message = "Dizi bozuldu. ${round} tur tamamladın."
                        }
                    }, contentAlignment = Alignment.Center) {
                    Text(labels[index], color = Color.White, fontSize = 15.sp)
                }
            }
        }
    }
    Button(onClick = {
        sequence.clear()
        sequence.add(Random.nextInt(4))
        round = 1
        inputIndex = 0
        started = true
        message = "Diziyi izle..."
        playbackToken++
    }, modifier = Modifier.fillMaxWidth()) { Text(if (started) "Baştan başlat" else "Başlat") }
    Text("En az ${target} turu hatasız tamamla.", fontSize = 10.sp,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = .6f))
}
