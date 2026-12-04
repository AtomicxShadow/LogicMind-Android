package com.logicmind.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

private fun sudokuSymbol(value: Int): String =
    if (value <= 9) value.toString() else ('A'.code + value - 10).toChar().toString()

private data class SudokuLayout(val size: Int, val boxRows: Int, val boxCols: Int)

private fun sudokuLayout(difficulty: String) = when (difficulty) {
    "Çok Kolay" -> SudokuLayout(4, 2, 2)
    "Kolay" -> SudokuLayout(6, 2, 3)
    "Normal" -> SudokuLayout(9, 3, 3)
    "Zor" -> SudokuLayout(9, 3, 3)
    else -> SudokuLayout(16, 4, 4)
}

@Composable
internal fun DynamicSudokuGame(difficulty: String, accent: Color) {
    val layout = sudokuLayout(difficulty)
    val n = layout.size
    val solution = remember(difficulty) {
        val rowBands = (0 until layout.boxCols).shuffled()
        val rows = rowBands.flatMap { band -> (0 until layout.boxRows).shuffled().map { band * layout.boxRows + it } }
        val colStacks = (0 until layout.boxRows).shuffled()
        val cols = colStacks.flatMap { stack -> (0 until layout.boxCols).shuffled().map { stack * layout.boxCols + it } }
        val symbols = (1..n).shuffled()
        rows.flatMap { r ->
            cols.map { c ->
                val pattern = (r * layout.boxCols + r / layout.boxRows + c) % n
                symbols[pattern]
            }
        }
    }
    val holeRatio = when (difficulty) {
        "Çok Kolay" -> .25
        "Kolay" -> .36
        "Normal" -> .48
        "Zor" -> .57
        else -> .66
    }
    val holes = remember(difficulty) { (0 until n*n).shuffled().take((n*n*holeRatio).toInt()).toSet() }
    val cells = remember(difficulty) {
        mutableStateListOf<Int>().apply { solution.forEachIndexed { i, v -> add(if (i in holes) 0 else v) } }
    }
    var selected by remember(difficulty) { mutableIntStateOf(-1) }
    var showErrors by remember(difficulty) { mutableStateOf(false) }

    fun isSolved(): Boolean {
        val expected = (1..n).toSet()
        if (cells.any { it == 0 }) return false
        if ((0 until n).any { r -> (0 until n).map { cells[r*n+it] }.toSet() != expected }) return false
        if ((0 until n).any { c -> (0 until n).map { cells[it*n+c] }.toSet() != expected }) return false
        for (r in 0 until n step layout.boxRows) for (c in 0 until n step layout.boxCols) {
            val box = (r until r+layout.boxRows).flatMap { rr -> (c until c+layout.boxCols).map { cc -> cells[rr*n+cc] } }
            if (box.toSet() != expected) return false
        }
        return true
    }
    val solved = isSolved()
    val cellFont = when { n == 16 -> 9.sp; n == 9 -> 13.sp; n == 6 -> 17.sp; else -> 22.sp }
    Text("Sudoku • ${n}×${n}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
    Text(
        when(n) { 4 -> "2×2 bölge • Başlangıç seviyesi"; 6 -> "2×3 bölge • Kolay"; 9 -> "3×3 bölge • Standart"; else -> "4×4 bölge • Çok zor" },
        color = accent, fontSize = 12.sp
    )
    Spacer(Modifier.height(8.dp))
    Text("Boş hücre seç, rakamı yerleştir. 16×16 tahtada A–G harfleri 10–16'yı temsil eder.",
        fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .65f))
    Spacer(Modifier.height(10.dp))
    Column(Modifier.fillMaxWidth().aspectRatio(1f).border(2.dp, accent, RoundedCornerShape(7.dp)).padding(1.dp)) {
        for (r in 0 until n) {
            Row(Modifier.weight(1f)) {
                for (c in 0 until n) {
                    val i = r*n+c
                    val isEditable = i in holes
                    val thickLeft = c % layout.boxCols == 0 && c != 0
                    val thickTop = r % layout.boxRows == 0 && r != 0
                    Box(
                        Modifier.weight(1f).fillMaxHeight()
                            .padding(start = if (thickLeft) 1.5.dp else .35.dp, top = if (thickTop) 1.5.dp else .35.dp, end = .35.dp, bottom = .35.dp)
                            .background(
                                when {
                                    selected == i -> accent.copy(alpha = .30f)
                                    showErrors && isEditable && cells[i] != 0 && cells[i] != solution[i] -> Color(0x55E15D5D)
                                    !isEditable -> MaterialTheme.colorScheme.surface
                                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .35f)
                                },
                                RoundedCornerShape(2.dp)
                            )
                            .clickable { if (isEditable) selected = i },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (cells[i] == 0) "" else sudokuSymbol(cells[i]),
                            fontSize = cellFont,
                            fontWeight = if (isEditable) FontWeight.Bold else FontWeight.Medium,
                            color = if (isEditable) accent else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Clip
                        )
                    }
                }
            }
        }
    }
    Spacer(Modifier.height(10.dp))
    val chunks = (1..n).toList().chunked(if (n > 9) 8 else n)
    chunks.forEach { chunk ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            chunk.forEach { value ->
                OutlinedButton(
                    onClick = { if (selected >= 0) { cells[selected] = value; showErrors = false } },
                    enabled = selected in holes,
                    modifier = Modifier.weight(1f).height(if (n > 9) 34.dp else 40.dp),
                    contentPadding = PaddingValues(0.dp),
                    shape = RoundedCornerShape(7.dp)
                ) { Text(sudokuSymbol(value), fontSize = if (n > 9) 11.sp else 15.sp, maxLines = 1) }
            }
            repeat((if (n > 9) 8 else n) - chunk.size) { Spacer(Modifier.weight(1f)) }
        }
        Spacer(Modifier.height(4.dp))
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        OutlinedButton(onClick = { if (selected in holes) cells[selected] = 0 }, modifier = Modifier.weight(1f)) { Text("Sil") }
        OutlinedButton(onClick = { showErrors = true }, modifier = Modifier.weight(1f)) { Text("Kontrol et") }
        Button(onClick = { if (selected in holes) { cells[selected] = solution[selected]; showErrors = false } },
            enabled = selected in holes, modifier = Modifier.weight(1f)) { Text("İpucu") }
    }
    Spacer(Modifier.height(6.dp))
    Text(
        when {
            solved -> "Mükemmel! Sudoku tamamlandı."
            showErrors && holes.any { cells[it] != 0 && cells[it] != solution[it] } -> "Bazı hücreler çözümle uyuşmuyor."
            else -> "Kalan boş hücre: ${cells.count { it == 0 }}"
        },
        color = if (solved) accent else MaterialTheme.colorScheme.onSurface.copy(alpha = .72f),
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp
    )
    TextButton(onClick = { for (i in cells.indices) cells[i] = if (i in holes) 0 else solution[i]; selected = -1; showErrors = false }) {
        Text("Yeni bulmaca")
    }
}

private fun createColorSortPuzzle(colorCount: Int): List<List<Int>> {
    val tubes = MutableList(colorCount + 2) { mutableListOf<Int>() }
    repeat(colorCount) { color -> repeat(4) { tubes[color].add(color) } }
    repeat(colorCount * 100) {
        val sources = tubes.indices.filter { tubes[it].isNotEmpty() }
        if (sources.isNotEmpty()) {
            val from = sources.random()
            val color = tubes[from].last()
            val targets = tubes.indices.filter { it != from && tubes[it].size < 4 && (tubes[it].isEmpty() || tubes[it].last() == color) }
            if (targets.isNotEmpty()) {
                val to = targets.random()
                tubes[to].add(tubes[from].removeAt(tubes[from].lastIndex))
            }
        }
    }
    return tubes.map { it.toList() }
}

@Composable
internal fun ColorSortGame(difficulty: String, accent: Color) {
    val colorCount = when(difficulty) { "Çok Kolay" -> 3; "Kolay" -> 4; "Normal" -> 5; "Zor" -> 6; else -> 7 }
    val colors = listOf(Color(0xFFE66A68),Color(0xFF4D9DE0),Color(0xFF56B88A),Color(0xFFE6B84D),Color(0xFFAB7BD6),Color(0xFFE58AB7),Color(0xFF6FCAD0))
    var tubes by remember(difficulty) { mutableStateOf(createColorSortPuzzle(colorCount)) }
    var selected by remember(difficulty) { mutableIntStateOf(-1) }
    var moves by remember(difficulty) { mutableIntStateOf(0) }
    val complete = tubes.all { it.isEmpty() || (it.size == 4 && it.distinct().size == 1) }
    Text("Renkleri tüplere ayır.",fontWeight=FontWeight.Bold,fontSize=17.sp)
    Text("Bir tüp seç, sonra rengi aynı olan veya boş tüpe taşı.",fontSize=11.sp,
        color=MaterialTheme.colorScheme.onSurface.copy(alpha=.65f))
    Text("Hamle: ${moves} • Renk: ${colorCount}",color=accent,fontSize=12.sp)
    Spacer(Modifier.height(12.dp))
    Column(Modifier.fillMaxWidth().height(330.dp).verticalScroll(rememberScrollState()),
        verticalArrangement=Arrangement.spacedBy(10.dp)) {
        tubes.indices.toList().chunked(5).forEach { rowTubes ->
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                rowTubes.forEach { index ->
                    val tube=tubes[index]
                    val visibleTube=tube.reversed()
                    Column(
                        Modifier.weight(1f).height(145.dp)
                            .background(if(selected==index)accent.copy(alpha=.13f) else MaterialTheme.colorScheme.surface,RoundedCornerShape(12.dp))
                            .border(if(selected==index)2.dp else 1.dp,if(selected==index)accent else MaterialTheme.colorScheme.outline.copy(alpha=.25f),RoundedCornerShape(12.dp))
                            .clickable {
                                if(selected==-1) { if(tubes[index].isNotEmpty())selected=index }
                                else if(selected==index) selected=-1
                                else {
                                    val from=tubes[selected].toMutableList()
                                    val to=tubes[index].toMutableList()
                                    if(from.isNotEmpty() && to.size<4 && (to.isEmpty() || to.last()==from.last())) {
                                        to.add(from.removeAt(from.lastIndex))
                                        val updated=tubes.map { it.toMutableList() }.toMutableList()
                                        updated[selected]=from;updated[index]=to
                                        tubes=updated.map { it.toList() };moves++
                                    }
                                    selected=-1
                                }
                            },
                        horizontalAlignment=Alignment.CenterHorizontally,
                        verticalArrangement=Arrangement.Bottom
                    ) {
                        repeat(4) { slot ->
                            val colorValue=visibleTube.getOrNull(slot)
                            Box(Modifier.fillMaxWidth(.78f).weight(1f)
                                .padding(vertical=1.dp)
                                .background(colorValue?.let { colors[it] } ?: MaterialTheme.colorScheme.background.copy(alpha=.4f),RoundedCornerShape(5.dp)))
                        }
                        Text("Tüp ${index+1}",fontSize=9.sp,maxLines=1)
                    }
                }
                repeat(5-rowTubes.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
    if(complete) Text("Tebrikler! Renkleri ayırdın.",color=accent,fontWeight=FontWeight.Bold)
    TextButton(onClick={tubes=createColorSortPuzzle(colorCount);selected=-1;moves=0}){Text("Yeniden başlat")}
}

@Composable
internal fun ReflexGridGame(accent: Color) {
    var target by remember { mutableIntStateOf(Random.nextInt(9)) }
    var hits by remember { mutableIntStateOf(0) }
    var misses by remember { mutableIntStateOf(0) }
    var rounds by remember { mutableIntStateOf(0) }
    var last by remember { mutableStateOf("Parlayan kareye olabildiğince hızlı dokun.") }
    Text("Refleks Izgarası",fontWeight=FontWeight.Bold,fontSize=18.sp)
    Text("Doğru: ${hits} • Kaçırılan: ${misses} • Tur: ${rounds}",color=accent,fontSize=13.sp)
    Spacer(Modifier.height(10.dp))
    Column(Modifier.fillMaxWidth().aspectRatio(1f),verticalArrangement=Arrangement.spacedBy(7.dp)) {
        for(r in 0..2) Row(Modifier.weight(1f),horizontalArrangement=Arrangement.spacedBy(7.dp)) {
            for(c in 0..2) {
                val i=r*3+c
                Box(Modifier.weight(1f).fillMaxHeight()
                    .background(if(i==target)accent else MaterialTheme.colorScheme.surface,RoundedCornerShape(14.dp))
                    .clickable {
                        rounds++
                        if(i==target) { hits++;last="İsabet! Yeni hedefe geç." }
                        else { misses++;last="Bu kare değildi. Devam et." }
                        target=Random.nextInt(9)
                    },contentAlignment=Alignment.Center) {
                    if(i==target) Text("TAP",color=Color.White,fontWeight=FontWeight.ExtraBold,fontSize=18.sp)
                }
            }
        }
    }
    Spacer(Modifier.height(10.dp))
    Text(last,color=MaterialTheme.colorScheme.onSurface.copy(alpha=.75f),fontSize=12.sp)
    Text("İsabet oranı: ${if(rounds==0)0 else (hits*100/rounds)}%",color=accent,fontWeight=FontWeight.SemiBold)
    TextButton(onClick={target=Random.nextInt(9);hits=0;misses=0;rounds=0;last="Parlayan kareye dokun."}){Text("Sıfırla")}
}



@Composable
internal fun CatalogPracticeGame(
    gameId: String,
    gameName: String,
    category: String,
    difficulty: String,
    accent: Color
) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(gameName, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text("Temel pratik modu • ${category}", color = accent, fontSize = 11.sp)
        Spacer(Modifier.height(6.dp))
        Text("Bu katalog kaydı için ortak antrenman motoru kullanılıyor. Oyunun özel kuralları ayrı bir güncellemede derinleştirilebilir.",
            fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .58f))
        Spacer(Modifier.height(12.dp))
        when {
            category.contains("Kelime", true) -> AnagramGame(difficulty, accent)
            category.contains("Sayı", true) || category.contains("Matematik", true) -> PatternQuizGame(accent)
            category.contains("Hafıza", true) -> MemoryGame(difficulty, accent)
            category.contains("Strateji", true) || category.contains("Tahta", true) || category.contains("Satranç", true) -> ConnectFourGame(accent)
            else -> VisualRuleGame(gameId, accent)
        }
    }
}

@Composable
private fun VisualRuleGame(gameId: String, accent: Color) {
    val shapes = listOf("●", "◆", "▲", "■", "✦", "⬟")
    var round by remember(gameId) { mutableIntStateOf(0) }
    var target by remember(gameId) { mutableIntStateOf(Random.nextInt(16)) }
    var baseShape by remember(gameId) { mutableIntStateOf(Random.nextInt(shapes.size)) }
    var targetShape by remember(gameId) { mutableIntStateOf((baseShape + 1) % shapes.size) }
    var correct by remember(gameId) { mutableIntStateOf(0) }
    var wrong by remember(gameId) { mutableIntStateOf(0) }
    var feedback by remember(gameId) { mutableStateOf("Diğerlerinden farklı olan şekli bul.") }
    Text("Görsel kural • Farklı olanı bul", fontSize = 16.sp, fontWeight = FontWeight.Bold)
    Text("Tur: ${round + 1} • Doğru: ${correct} • Hata: ${wrong}", color = accent, fontSize = 12.sp)
    Spacer(Modifier.height(10.dp))
    Column(Modifier.fillMaxWidth().aspectRatio(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (r in 0..3) Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (c in 0..3) {
                val i = r * 4 + c
                val isTarget = i == target
                Box(Modifier.weight(1f).fillMaxHeight()
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(10.dp))
                    .clickable {
                        if (isTarget) {
                            correct++
                            feedback = "Doğru! Yeni desen hazır."
                        } else {
                            wrong++
                            feedback = "Bu şekil normal gruptaydı. Tekrar dene."
                        }
                        if (isTarget) {
                            round++
                            target = Random.nextInt(16)
                            baseShape = Random.nextInt(shapes.size)
                            targetShape = (baseShape + Random.nextInt(1, shapes.size)) % shapes.size
                        }
                    }, contentAlignment = Alignment.Center) {
                    Text(shapes[if (isTarget) targetShape else baseShape], fontSize = 25.sp,
                        color = if (isTarget) accent else MaterialTheme.colorScheme.onSurface.copy(alpha = .8f))
                }
            }
        }
    }
    Spacer(Modifier.height(8.dp))
    Text(feedback, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .7f))
    TextButton(onClick = {
        round = 0; correct = 0; wrong = 0; target = Random.nextInt(16)
        baseShape = Random.nextInt(shapes.size); targetShape = (baseShape + 1) % shapes.size
        feedback = "Yeni desen başladı."
    }) { Text("Yeniden başlat") }
}
