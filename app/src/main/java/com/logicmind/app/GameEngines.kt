package com.logicmind.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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

@Composable
internal fun MiniSudoku(difficulty: String, accent: Color) {
    val solution = listOf(1,2,3,4, 3,4,1,2, 2,1,4,3, 4,3,2,1)
    val holeCount = when (difficulty) { "Çok Kolay" -> 5; "Kolay" -> 7; "Normal" -> 9; "Zor" -> 11; else -> 13 }
    val holes = remember(difficulty) { (0..15).shuffled().take(holeCount).toSet() }
    val cells = remember(difficulty) {
        mutableStateListOf<Int>().apply { solution.forEachIndexed { i, value -> add(if (i in holes) 0 else value) } }
    }
    var selected by remember(difficulty) { mutableIntStateOf(-1) }
    val solved = cells.all { it != 0 } &&
        (0..3).all { r -> (0..3).map { cells[r * 4 + it] }.toSet().size == 4 } &&
        (0..3).all { c -> (0..3).map { cells[it * 4 + c] }.toSet().size == 4 } &&
        listOf(0,2,8,10).all { i -> listOf(cells[i],cells[i+1],cells[i+4],cells[i+5]).toSet().size == 4 }
    Text("Mini Sudoku • 4×4", fontWeight = FontWeight.Bold, fontSize = 18.sp)
    Text("Hücre seç, sonra alttan rakamı yerleştir.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .65f))
    Spacer(Modifier.height(10.dp))
    Column(Modifier.fillMaxWidth().aspectRatio(1f).border(2.dp, accent, RoundedCornerShape(8.dp)).padding(2.dp)) {
        for (r in 0..3) Row(Modifier.weight(1f)) {
            for (c in 0..3) {
                val i = r * 4 + c
                Box(
                    Modifier.weight(1f).fillMaxHeight().padding(1.dp)
                        .background(if (selected == i) accent.copy(alpha = .25f) else MaterialTheme.colorScheme.surface, RoundedCornerShape(5.dp))
                        .border(.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = .5f), RoundedCornerShape(5.dp))
                        .clickable { if (i in holes) selected = i },
                    contentAlignment = Alignment.Center
                ) { Text(if (cells[i] == 0) "" else cells[i].toString(), fontSize = 25.sp, fontWeight = FontWeight.Bold,
                    color = if (i in holes) accent else MaterialTheme.colorScheme.onSurface) }
            }
        }
    }
    Spacer(Modifier.height(10.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        (1..4).forEach { n ->
            Button(onClick = { if (selected in holes) cells[selected] = n }, modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 9.dp)) { Text(n.toString(), fontSize = 18.sp) }
        }
        OutlinedButton(onClick = { if (selected in holes) cells[selected] = 0 }, modifier = Modifier.weight(1.1f),
            contentPadding = PaddingValues(vertical = 9.dp)) { Text("Sil", fontSize = 13.sp) }
    }
    Spacer(Modifier.height(8.dp))
    Text(if (solved) "Tebrikler! Bulmacayı tamamladın." else "Boş hücre: " + cells.count { it == 0 },
        color = if (solved) accent else MaterialTheme.colorScheme.onSurface.copy(alpha = .7f), fontWeight = FontWeight.SemiBold)
    TextButton(onClick = { for (i in cells.indices) cells[i] = if (i in holes) 0 else solution[i]; selected = -1 }) { Text("Bulmacayı sıfırla") }
}

@Composable
internal fun LightsOutGame(difficulty: String, accent: Color) {
    val moveCount = when (difficulty) { "Çok Kolay" -> 4; "Kolay" -> 6; "Normal" -> 9; "Zor" -> 13; else -> 17 }
    val board = remember(difficulty) {
        mutableStateListOf<Boolean>().apply {
            repeat(25) { add(false) }
            repeat(moveCount) {
                val i = Random.nextInt(25); val r = i / 5; val c = i % 5
                listOf(i, if (r > 0) i - 5 else -1, if (r < 4) i + 5 else -1,
                    if (c > 0) i - 1 else -1, if (c < 4) i + 1 else -1)
                    .filter { it >= 0 }.forEach { this[it] = !this[it] }
            }
        }
    }
    fun toggle(i: Int) {
        val r = i / 5; val c = i % 5
        listOf(i, if (r > 0) i - 5 else -1, if (r < 4) i + 5 else -1,
            if (c > 0) i - 1 else -1, if (c < 4) i + 1 else -1)
            .filter { it >= 0 }.forEach { board[it] = !board[it] }
    }
    Text("Bütün ışıkları söndür.", fontWeight = FontWeight.Bold, fontSize = 17.sp)
    Text("Açık ışık: " + board.count { it }, color = accent)
    Spacer(Modifier.height(10.dp))
    Column(Modifier.fillMaxWidth().aspectRatio(1f).background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp)).padding(6.dp)) {
        for (r in 0..4) {
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                for (c in 0..4) {
                    val i = r * 5 + c
                    Box(Modifier.weight(1f).fillMaxHeight()
                        .background(if (board[i]) accent else MaterialTheme.colorScheme.background, RoundedCornerShape(8.dp))
                        .clickable { toggle(i) }, contentAlignment = Alignment.Center) {
                        Text(if (board[i]) "●" else "", color = Color.White, fontSize = 20.sp)
                    }
                }
            }
            if (r != 4) Spacer(Modifier.height(5.dp))
        }
    }
    if (board.none { it }) Text("Harika! Tüm ışıklar söndü.", color = accent, fontWeight = FontWeight.Bold)
    TextButton(onClick = { for (i in board.indices) board[i] = false }) { Text("Tahtayı temizle") }
}

@Composable
internal fun MemoryGame(difficulty: String, accent: Color) {
    val pairCount = when (difficulty) { "Çok Kolay" -> 4; "Kolay" -> 6; else -> 8 }
    val icons = listOf("★","◆","●","▲","♥","☀","♣","♫")
    val cards = remember(difficulty) { (0 until pairCount).flatMap { listOf(it,it) }.shuffled() }
    val opened = remember(difficulty) { mutableStateListOf<Int>() }
    val matched = remember(difficulty) { mutableStateListOf<Int>() }
    var moves by remember(difficulty) { mutableIntStateOf(0) }
    Text("Eşleşen çiftleri bul.", fontWeight = FontWeight.Bold, fontSize = 17.sp)
    Text("Bulunan: " + matched.size / 2 + " / " + pairCount + "   Hamle: " + moves, color = accent, fontSize = 13.sp)
    Spacer(Modifier.height(10.dp))
    Column(Modifier.fillMaxWidth().aspectRatio(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        for (r in 0 until pairCount / 2) {
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                for (c in 0..3) {
                    val i = r * 4 + c
                    val visible = i in opened || i in matched
                    Box(Modifier.weight(1f).fillMaxHeight()
                        .background(if (visible) accent.copy(alpha = .16f) else MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                        .border(1.dp, accent.copy(alpha = .25f), RoundedCornerShape(12.dp))
                        .clickable {
                            if (i !in matched && i !in opened) {
                                if (opened.size == 2) opened.clear()
                                opened.add(i)
                                if (opened.size == 2) {
                                    moves++
                                    if (cards[opened[0]] == cards[opened[1]]) { matched.add(opened[0]); matched.add(opened[1]) }
                                }
                            }
                        }, contentAlignment = Alignment.Center) {
                        Text(if (visible) icons[cards[i]] else "?", fontSize = 25.sp, color = accent, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
    if (matched.size == pairCount * 2) Text("Tebrikler! Tüm çiftleri buldun.", color = accent, fontWeight = FontWeight.Bold)
    TextButton(onClick = { opened.clear(); matched.clear(); moves = 0 }) { Text("Yeniden başlat") }
}

@Composable
internal fun MinesweeperGame(difficulty: String, accent: Color) {
    val bombCount = when (difficulty) { "Çok Kolay" -> 4; "Kolay" -> 6; "Normal" -> 8; "Zor" -> 10; else -> 12 }
    var bombs by remember(difficulty) { mutableStateOf<Set<Int>?>(null) }
    val revealed = remember(difficulty) { mutableStateListOf<Boolean>().apply { repeat(36) { add(false) } } }
    val flags = remember(difficulty) { mutableStateListOf<Boolean>().apply { repeat(36) { add(false) } } }
    var flagMode by remember(difficulty) { mutableStateOf(false) }
    var lost by remember(difficulty) { mutableStateOf(false) }
    var won by remember(difficulty) { mutableStateOf(false) }
    fun neighbors(i: Int): List<Int> {
        val r = i / 6; val c = i % 6
        val result = mutableListOf<Int>()
        for (rr in maxOf(0,r-1)..minOf(5,r+1)) for (cc in maxOf(0,c-1)..minOf(5,c+1)) {
            val n = rr * 6 + cc
            if (n != i) result.add(n)
        }
        return result
    }
    fun tap(i: Int) {
        if (lost || won || revealed[i]) return
        if (flagMode) { flags[i] = !flags[i]; return }
        if (flags[i]) return
        if (bombs == null) bombs = (0 until 36).filter { it != i }.shuffled().take(bombCount).toSet()
        if (i in bombs!!) { lost = true; revealed[i] = true; return }
        revealed[i] = true
        if ((0 until 36).filter { it !in bombs!! }.all { revealed[it] }) won = true
    }
    Text("Mayınlara basmadan güvenli kareleri aç.", fontWeight = FontWeight.Bold, fontSize = 15.sp)
    Text("Mayın: " + bombCount + " • Bayrak: " + flags.count { it }, color = accent, fontSize = 12.sp)
    Spacer(Modifier.height(10.dp))
    Column(Modifier.fillMaxWidth().aspectRatio(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        for (r in 0..5) {
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (c in 0..5) {
                    val i = r * 6 + c
                    val isBomb = bombs?.contains(i) == true
                    val number = if (revealed[i] && !isBomb) neighbors(i).count { bombs?.contains(it) == true } else 0
                    Box(Modifier.weight(1f).fillMaxHeight()
                        .background(if (revealed[i] && isBomb) Color(0xFFB94747) else if (revealed[i]) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.surface, RoundedCornerShape(6.dp))
                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = .3f), RoundedCornerShape(6.dp))
                        .clickable { tap(i) }, contentAlignment = Alignment.Center) {
                        Text(when { flags[i] -> "⚑"; !revealed[i] -> ""; isBomb -> "✹"; number == 0 -> ""; else -> number.toString() },
                            fontWeight = FontWeight.Bold, fontSize = 17.sp, color = accent)
                    }
                }
            }
        }
    }
    Spacer(Modifier.height(8.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { flagMode = !flagMode }, modifier = Modifier.weight(1f)) { Text(if (flagMode) "Bayrak açık" else "Bayrak modu", maxLines = 1) }
        OutlinedButton(onClick = { for (i in 0 until 36) { revealed[i] = false; flags[i] = false }; bombs = null; lost = false; won = false; flagMode = false },
            modifier = Modifier.weight(1f)) { Text("Yeni oyun", maxLines = 1) }
    }
    if (lost) Text("Mayına bastın. Yeni oyun başlat.", color = Color(0xFFE06B6B), fontWeight = FontWeight.Bold)
    if (won) Text("Harika! Tüm güvenli kareleri açtın.", color = accent, fontWeight = FontWeight.Bold)
}

@Composable
internal fun AnagramGame(difficulty: String, accent: Color) {
    val words = listOf("KALEM","KAPI","ELMA","BULUT","KITAP","DENIZ","OYUN","ZEKA")
    var word by remember(difficulty) { mutableStateOf(words.random()) }
    var letters by remember(difficulty) { mutableStateOf(word.toList().shuffled()) }
    val chosen = remember(difficulty) { mutableStateListOf<Int>() }
    var checked by remember(difficulty) { mutableStateOf(false) }
    val answer = chosen.joinToString("") { letters[it].toString() }
    Text("Harfleri doğru sıraya diz.", fontWeight = FontWeight.Bold, fontSize = 17.sp)
    Text("Karışık: " + letters.joinToString(" "), color = accent, fontSize = 16.sp)
    Spacer(Modifier.height(10.dp))
    Text("Cevabın: " + if (answer.isEmpty()) "—" else answer, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(10.dp))
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        letters.indices.toList().chunked(4).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                row.forEach { i ->
                    Button(onClick = { if (!checked && i !in chosen) chosen.add(i) }, enabled = !checked && i !in chosen,
                        modifier = Modifier.weight(1f), contentPadding = PaddingValues(vertical = 8.dp)) { Text(letters[i].toString(), fontSize = 18.sp) }
                }
                repeat(4-row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
    Spacer(Modifier.height(8.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(onClick = { chosen.clear(); checked = false }, modifier = Modifier.weight(1f)) { Text("Temizle") }
        Button(onClick = { checked = true }, enabled = chosen.size == word.length && !checked, modifier = Modifier.weight(1f)) { Text("Kontrol et") }
    }
    if (checked) Text(if (answer == word) "Doğru!" else "Doğru kelime: " + word, color = accent, fontWeight = FontWeight.Bold)
    TextButton(onClick = { word = words.filter { it != word }.random(); letters = word.toList().shuffled(); chosen.clear(); checked = false }) { Text("Yeni kelime") }
}

@Composable
internal fun NimGame(accent: Color) {
    val piles = remember { mutableStateListOf(3,4,5) }
    var chosenPile by remember { mutableIntStateOf(0) }
    var takeCount by remember { mutableIntStateOf(1) }
    var status by remember { mutableStateOf("Bir yığın seç. Son taşı alan kazanır.") }
    var finished by remember { mutableStateOf(false) }
    fun computerMove() {
        val xor = piles.fold(0) { acc, value -> acc xor value }
        val index = if (xor != 0) piles.indices.firstOrNull { piles[it] > 0 && (piles[it] xor xor) < piles[it] }
            else piles.indices.firstOrNull { piles[it] > 0 }
        if (index != null) {
            val remove = if (xor != 0) piles[index] - (piles[index] xor xor) else 1
            piles[index] = (piles[index] - remove.coerceAtLeast(1)).coerceAtLeast(0)
        }
        if (piles.all { it == 0 }) { status = "Bilgisayar son taşı aldı. Kaybettin."; finished = true }
        else status = "Bilgisayar oynadı. Sıra sende."
    }
    Text("Yığınlardan 1–3 taş al. Son taşı alan kazanır.", fontWeight = FontWeight.Bold, fontSize = 14.sp)
    Spacer(Modifier.height(10.dp))
    piles.forEachIndexed { index, count ->
        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)
            .background(if (chosenPile == index) accent.copy(alpha = .15f) else MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
            .clickable { chosenPile = index; takeCount = 1 }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Yığın " + (index+1), Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
            Text("● ".repeat(count).trim(), color = accent, maxLines = 1, fontSize = 13.sp)
            Text("  " + count, fontWeight = FontWeight.Bold)
        }
    }
    Text("Alınacak taş: " + takeCount, color = accent)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        (1..3).forEach { n -> OutlinedButton(onClick = { takeCount = n }, enabled = piles[chosenPile] >= n, modifier = Modifier.weight(1f)) { Text(n.toString()) } }
    }
    Button(onClick = {
        piles[chosenPile] = (piles[chosenPile] - takeCount).coerceAtLeast(0)
        if (piles.all { it == 0 }) { status = "Kazandın! Son taşı sen aldın."; finished = true } else computerMove()
    }, enabled = !finished && piles[chosenPile] >= takeCount, modifier = Modifier.fillMaxWidth()) { Text("Taşları al") }
    Text(status, color = if (status.startsWith("Kazandın")) accent else MaterialTheme.colorScheme.onSurface.copy(alpha = .75f))
    TextButton(onClick = { piles[0]=3; piles[1]=4; piles[2]=5; chosenPile=0; takeCount=1; finished=false; status="Bir yığın seç. Son taşı alan kazanır." }) { Text("Yeniden başlat") }
}

@Composable
internal fun FifteenPuzzle(accent: Color) {
    val board = remember {
        mutableStateListOf<Int>().apply {
            addAll((1..15).toList() + 0)
            var blank = 15
            repeat(100) {
                val options = listOf(blank-4, blank+4, if (blank%4>0) blank-1 else -1, if (blank%4<3) blank+1 else -1).filter { it in 0..15 }
                val next = options.random()
                this[blank] = this[next]; this[next] = 0; blank = next
            }
        }
    }
    var moves by remember { mutableIntStateOf(0) }
    val solved = board == ((1..15).toList() + 0)
    Text("Taşları 1’den 15’e sırala.", fontWeight = FontWeight.Bold, fontSize = 16.sp)
    Text("Hamle: " + moves, color = accent)
    Spacer(Modifier.height(8.dp))
    Column(Modifier.fillMaxWidth().aspectRatio(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        for (r in 0..3) Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            for (c in 0..3) {
                val i = r*4+c; val value = board[i]
                Box(Modifier.weight(1f).fillMaxHeight()
                    .background(if (value==0) MaterialTheme.colorScheme.background else accent.copy(alpha=.16f), RoundedCornerShape(8.dp))
                    .border(1.dp, accent.copy(alpha=.25f), RoundedCornerShape(8.dp))
                    .clickable {
                        val blank = board.indexOf(0)
                        if ((i/4==blank/4 && kotlin.math.abs(i-blank)==1) || (i%4==blank%4 && kotlin.math.abs(i-blank)==4)) {
                            board[blank]=value; board[i]=0; moves++
                        }
                    }, contentAlignment = Alignment.Center) {
                    Text(if (value==0) "" else value.toString(), fontSize = 21.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
    if (solved) Text("Tamamlandı! " + moves + " hamlede çözdün.", color = accent, fontWeight = FontWeight.Bold)
    TextButton(onClick = {
        for (i in 0 until 16) board[i]=i+1
        board[15]=0
        repeat(100) {
            val blank=board.indexOf(0)
            val options=listOf(blank-4,blank+4,if(blank%4>0)blank-1 else -1,if(blank%4<3)blank+1 else -1).filter { it in 0..15 }
            val next=options.random(); board[blank]=board[next]; board[next]=0
        }
        moves=0
    }) { Text("Karıştır") }
}

@Composable
internal fun HanoiGame(difficulty: String, accent: Color) {
    val disks = when (difficulty) { "Çok Kolay","Kolay" -> 3; "Normal" -> 4; "Zor" -> 5; else -> 6 }
    var rods by remember(difficulty) { mutableStateOf(listOf((disks downTo 1).toList(), emptyList(), emptyList())) }
    var selected by remember(difficulty) { mutableIntStateOf(-1) }
    var moves by remember(difficulty) { mutableIntStateOf(0) }
    val done = rods[2].size == disks
    Text("Diskleri üçüncü çubuğa taşı. Büyük disk küçüğün üstüne gelemez.", fontWeight = FontWeight.Bold, fontSize = 14.sp)
    Text("Hamle: " + moves, color = accent)
    Spacer(Modifier.height(10.dp))
    Row(Modifier.fillMaxWidth().height(220.dp), horizontalArrangement = Arrangement.spacedBy(7.dp), verticalAlignment = Alignment.Bottom) {
        rods.forEachIndexed { rodIndex, rod ->
            Column(Modifier.weight(1f).fillMaxHeight()
                .background(if (selected==rodIndex) accent.copy(alpha=.12f) else MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                .clickable {
                    if (selected == -1) { if (rod.isNotEmpty()) selected = rodIndex }
                    else if (selected == rodIndex) selected = -1
                    else {
                        val disk = rods[selected].lastOrNull()
                        val top = rod.lastOrNull()
                        if (disk != null && (top == null || disk < top)) {
                            val updated=rods.toMutableList()
                            updated[selected]=rods[selected].dropLast(1); updated[rodIndex]=rod+disk
                            rods=updated; moves++
                        }
                        selected=-1
                    }
                }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                Box(Modifier.width(5.dp).weight(1f).background(MaterialTheme.colorScheme.outline.copy(alpha=.45f)))
                rod.forEach { disk ->
                    Box(Modifier.fillMaxWidth(.35f + disk.toFloat()/(disks+1)*.6f).height(19.dp).padding(vertical=1.dp)
                        .background(accent.copy(alpha=.3f + disk.toFloat()/(disks+1)*.6f), RoundedCornerShape(6.dp)),
                        contentAlignment = Alignment.Center) { Text(disk.toString(), fontSize=10.sp, fontWeight=FontWeight.Bold) }
                }
                Text("Çubuk " + (rodIndex+1), modifier=Modifier.padding(5.dp), fontSize=10.sp, maxLines=1)
            }
        }
    }
    Text(if (done) "Tebrikler! Kule tamamlandı." else "Önce kaynak, sonra hedef çubuğa dokun.", color=if(done) accent else MaterialTheme.colorScheme.onSurface.copy(alpha=.7f))
    TextButton(onClick={ rods=listOf((disks downTo 1).toList(),emptyList(),emptyList()); selected=-1; moves=0 }) { Text("Yeniden başlat") }
}

@Composable
internal fun QueensGame(accent: Color) {
    val queens = remember { mutableStateListOf<Int>() }
    fun safe(): Boolean {
        for (i in queens.indices) for (j in i+1 until queens.size) {
            val a=queens[i]; val b=queens[j]
            if (a/8==b/8 || a%8==b%8 || kotlin.math.abs(a/8-b/8)==kotlin.math.abs(a%8-b%8)) return false
        }
        return true
    }
    Text("8 veziri birbirini tehdit etmeyecek şekilde yerleştir.", fontWeight=FontWeight.Bold, fontSize=14.sp)
    Text("Yerleştirilen: " + queens.size + " / 8", color=accent)
    Spacer(Modifier.height(8.dp))
    Column(Modifier.fillMaxWidth().aspectRatio(1f).border(1.dp,accent,RoundedCornerShape(5.dp))) {
        for (r in 0..7) Row(Modifier.weight(1f)) {
            for (c in 0..7) {
                val i=r*8+c
                Box(Modifier.weight(1f).fillMaxHeight()
                    .background(if((r+c)%2==0) MaterialTheme.colorScheme.surface else accent.copy(alpha=.16f))
                    .clickable { if(i in queens) queens.remove(i) else if(queens.size<8) queens.add(i) },
                    contentAlignment=Alignment.Center) { if(i in queens) Text("♛",color=accent,fontSize=22.sp) }
            }
        }
    }
    if(queens.size==8 && safe()) Text("Başardın! Sekiz vezir güvenli.",color=accent,fontWeight=FontWeight.Bold)
    else if(!safe()) Text("Bazı vezirler birbirini tehdit ediyor.",color=Color(0xFFE06B6B),fontSize=12.sp)
    TextButton(onClick={ queens.clear() }) { Text("Tahtayı temizle") }
}

@Composable
internal fun ConnectFourGame(accent: Color) {
    val board=remember { mutableStateListOf<Int>().apply { repeat(42){add(0)} } }
    var turn by remember { mutableIntStateOf(1) }
    var result by remember { mutableIntStateOf(0) }
    var moves by remember { mutableIntStateOf(0) }
    fun four(i:Int,p:Int):Boolean {
        val r=i/7; val c=i%7
        val dirs=listOf(0 to 1,1 to 0,1 to 1,1 to -1)
        return dirs.any { (dr,dc) ->
            var total=1
            for(sign in listOf(-1,1)) {
                var rr=r+dr*sign; var cc=c+dc*sign
                while(rr in 0..5 && cc in 0..6 && board[rr*7+cc]==p) { total++; rr+=dr*sign; cc+=dc*sign }
            }
            total>=4
        }
    }
    Text("İki kişi sırayla oynayın. Dört taşı hizala.",fontWeight=FontWeight.Bold,fontSize=14.sp)
    Text(if(result==0) "Sıra: Oyuncu "+turn else if(result==3) "Berabere!" else "Oyuncu "+result+" kazandı!",color=accent,fontWeight=FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    Column(Modifier.fillMaxWidth().aspectRatio(7f/6f).background(accent.copy(alpha=.16f),RoundedCornerShape(12.dp)).padding(5.dp)) {
        for(r in 0..5) {
            Row(Modifier.weight(1f),horizontalArrangement=Arrangement.spacedBy(4.dp)) {
                for(c in 0..6) {
                    val i=r*7+c
                    Box(Modifier.weight(1f).fillMaxHeight().background(MaterialTheme.colorScheme.background,CircleShape)
                        .clickable(enabled=result==0) {
                            val target=(5 downTo 0).firstOrNull { board[it*7+c]==0 }
                            if(target!=null) {
                                val placed=target*7+c; board[placed]=turn; moves++
                                if(four(placed,turn)) result=turn else if(moves==42) result=3 else turn=if(turn==1)2 else 1
                            }
                        },contentAlignment=Alignment.Center) {
                        if(board[i]!=0) Box(Modifier.fillMaxSize(.78f).background(if(board[i]==1)accent else Color(0xFFE06B6B),CircleShape))
                    }
                }
            }
            if(r!=5) Spacer(Modifier.height(4.dp))
        }
    }
    TextButton(onClick={ for(i in board.indices)board[i]=0;turn=1;result=0;moves=0 }) { Text("Yeni oyun") }
}

@Composable
internal fun MastermindGame(accent: Color) {
    val palette=listOf(Color(0xFFE05B5B),Color(0xFF4D9CE0),Color(0xFF55B987),Color(0xFFE3B44D),Color(0xFFAC78D4),Color(0xFFDB83B4))
    var secret by remember { mutableStateOf(List(4){Random.nextInt(6)}) }
    val guess=remember { mutableStateListOf(0,1,2,3) }
    var feedback by remember { mutableStateOf("Dört rengi bul. Her daireye dokunarak değiştir.") }
    var attempts by remember { mutableIntStateOf(0) }
    var solved by remember { mutableStateOf(false) }
    Text("Gizli dört renkli dizilimi çöz.",fontWeight=FontWeight.Bold,fontSize=15.sp)
    Text("Deneme: "+attempts+" / 8",color=accent)
    Spacer(Modifier.height(12.dp))
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(10.dp)) {
        guess.indices.forEach { i ->
            Box(Modifier.weight(1f).aspectRatio(1f).background(palette[guess[i]],CircleShape)
                .clickable { if(!solved)guess[i]=(guess[i]+1)%palette.size },contentAlignment=Alignment.Center) {
                Text("↻",color=Color.White,fontSize=20.sp)
            }
        }
    }
    Spacer(Modifier.height(10.dp))
    Button(onClick={
        if(!solved && attempts<8) {
            val exact=guess.indices.count { guess[it]==secret[it] }
            val common=(0..5).sumOf { color -> minOf(guess.count{it==color},secret.count{it==color}) }
            attempts++
            feedback=exact.toString()+" doğru yerde • "+(common-exact)+" doğru renk yanlış yerde"
            if(exact==4){solved=true;feedback="Şifreyi çözdün!"}
            else if(attempts>=8){solved=true;feedback="Deneme bitti. Gizli kod: "+secret.joinToString(""){(it+1).toString()}}
        }
    },enabled=!solved,modifier=Modifier.fillMaxWidth()){Text("Tahmini kontrol et")}
    Text(feedback,color=accent,fontSize=13.sp)
    TextButton(onClick={secret=List(4){Random.nextInt(6)};for(i in guess.indices)guess[i]=i%6;attempts=0;solved=false;feedback="Yeni şifre hazır."}){Text("Yeni şifre")}
}

@Composable
internal fun PegSolitaireGame(accent: Color) {
    val valid=(0..6).flatMap { r -> (0..6).map { c -> r*7+c } }.filter { it/7 in 2..4 || it%7 in 2..4 }.toSet()
    val pegs=remember { mutableStateListOf<Boolean>().apply { repeat(49){add(it in valid && it!=24)} } }
    var selected by remember { mutableIntStateOf(-1) }
    val remaining=valid.count { pegs[it] }
    Text("Bir taşın üzerinden atlayıp onu kaldır. Tek taş bırak.",fontWeight=FontWeight.Bold,fontSize=14.sp)
    Text("Kalan taş: "+remaining,color=accent)
    Spacer(Modifier.height(8.dp))
    Column(Modifier.fillMaxWidth().aspectRatio(1f),verticalArrangement=Arrangement.spacedBy(3.dp)) {
        for(r in 0..6) Row(Modifier.weight(1f),horizontalArrangement=Arrangement.spacedBy(3.dp)) {
            for(c in 0..6) {
                val i=r*7+c
                if(i in valid) Box(Modifier.weight(1f).fillMaxHeight()
                    .background(if(selected==i)accent.copy(alpha=.3f) else MaterialTheme.colorScheme.surface,RoundedCornerShape(7.dp))
                    .clickable {
                        if(selected==-1){if(pegs[i])selected=i}
                        else {
                            val sr=selected/7;val sc=selected%7;val dr=r-sr;val dc=c-sc
                            val middle=(sr+dr/2)*7+sc+dc/2
                            if(!pegs[i] && ((kotlin.math.abs(dr)==2 && dc==0)||(kotlin.math.abs(dc)==2 && dr==0)) && pegs[middle]) {
                                pegs[selected]=false;pegs[middle]=false;pegs[i]=true;selected=-1
                            } else if(pegs[i])selected=i else selected=-1
                        }
                    },contentAlignment=Alignment.Center) { Text(if(pegs[i])"●" else "",color=accent,fontSize=20.sp) }
                else Spacer(Modifier.weight(1f).fillMaxHeight())
            }
        }
    }
    if(remaining==1)Text("Başardın! Tek taş kaldı.",color=accent,fontWeight=FontWeight.Bold)
    TextButton(onClick={for(i in pegs.indices)pegs[i]=i in valid && i!=24;selected=-1}){Text("Yeniden başlat")}
}

@Composable
internal fun WordQuizGame(accent: Color) {
    val questions=listOf(
        Triple("Hangisi bir gezegen adıdır?",listOf("Mars","Sirius","Andromeda","Kutupyıldızı"),"Mars"),
        Triple("'Yanıt' kelimesinin eş anlamlısı nedir?",listOf("Soru","Cevap","Örnek","Sessizlik"),"Cevap"),
        Triple("'Kitap' kelimesinin çoğulu hangisidir?",listOf("Kitaplar","Kitapçı","Kitaplık","Kitapsız"),"Kitaplar"),
        Triple("Hangisi bir mevsim değildir?",listOf("İlkbahar","Yaz","Muson","Sonbahar"),"Muson"),
        Triple("'Hızlı' kelimesinin zıt anlamlısı nedir?",listOf("Çabuk","Atik","Yavaş","Seri"),"Yavaş")
    )
    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var chosen by remember { mutableStateOf("") }
    var checked by remember { mutableStateOf(false) }
    val q=questions[index%questions.size]
    Text("Kelime ve genel kültür mini testi",fontWeight=FontWeight.Bold,fontSize=16.sp)
    Text("Soru "+(index%questions.size+1)+" / "+questions.size+" • Puan: "+score,color=accent)
    Spacer(Modifier.height(12.dp))
    Text(q.first,fontWeight=FontWeight.SemiBold,fontSize=18.sp)
    Spacer(Modifier.height(10.dp))
    q.second.forEach { choice ->
        Button(onClick={chosen=choice;checked=true;if(choice==q.third)score++},enabled=!checked,
            modifier=Modifier.fillMaxWidth().padding(vertical=3.dp),
            colors=ButtonDefaults.buttonColors(containerColor=if(checked && choice==q.third)accent else MaterialTheme.colorScheme.secondaryContainer)) {
            Text(choice,color=MaterialTheme.colorScheme.onSecondaryContainer,maxLines=1,overflow=TextOverflow.Ellipsis)
        }
    }
    if(checked)Text(if(chosen==q.third)"Doğru cevap!" else "Doğru cevap: "+q.third,color=accent,fontWeight=FontWeight.Bold)
    Button(onClick={index++;chosen="";checked=false;if(index%questions.size==0)score=0},enabled=checked,modifier=Modifier.fillMaxWidth()){Text("Sonraki soru")}
}

@Composable
internal fun PatternQuizGame(accent: Color) {
    val questions=listOf(
        Triple("2, 4, 6, 8, ?",listOf("9","10","11","12"),"10"),
        Triple("1, 1, 2, 3, 5, ?",listOf("6","7","8","9"),"8"),
        Triple("3, 6, 12, 24, ?",listOf("36","42","48","54"),"48"),
        Triple("20, 18, 15, 11, ?",listOf("8","7","6","5"),"6"),
        Triple("1, 4, 9, 16, ?",listOf("20","24","25","36"),"25")
    )
    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var answered by remember { mutableStateOf(false) }
    var correct by remember { mutableStateOf(false) }
    val q=questions[index%questions.size]
    Text("Dizideki sıradaki sayıyı bul.",fontWeight=FontWeight.Bold,fontSize=16.sp)
    Text("Puan: "+score,color=accent)
    Spacer(Modifier.height(18.dp))
    Text(q.first,fontSize=27.sp,fontWeight=FontWeight.ExtraBold,color=accent)
    Spacer(Modifier.height(14.dp))
    q.second.forEach { option ->
        OutlinedButton(onClick={if(!answered){answered=true;correct=option==q.third;if(correct)score++}},
            enabled=!answered,modifier=Modifier.fillMaxWidth().padding(vertical=3.dp)){Text(option,fontSize=17.sp)}
    }
    if(answered)Text(if(correct)"Doğru!" else "Doğru cevap: "+q.third,color=accent,fontWeight=FontWeight.Bold)
    Button(onClick={index++;answered=false;correct=false;if(index%questions.size==0)score=0},enabled=answered,modifier=Modifier.fillMaxWidth()){Text("Sonraki soru")}
}

@Composable
internal fun MentalMathGame(gameId: String, accent: Color) {
    val questions=when(gameId){
        "make-10"->listOf(Triple("6 + 4",listOf("8","9","10","12"),"10"),Triple("15 - 5",listOf("8","9","10","11"),"10"))
        "24-game"->listOf(Triple("6 × 4",listOf("18","20","24","28"),"24"),Triple("30 - 6",listOf("20","22","24","26"),"24"))
        else->listOf(Triple("17 + 8",listOf("23","24","25","26"),"25"),Triple("9 × 7",listOf("56","63","72","81"),"63"),Triple("81 ÷ 9",listOf("7","8","9","10"),"9"))
    }
    var index by remember(gameId){mutableIntStateOf(0)}
    var score by remember(gameId){mutableIntStateOf(0)}
    var answered by remember(gameId){mutableStateOf(false)}
    var correct by remember(gameId){mutableStateOf(false)}
    val q=questions[index%questions.size]
    Text("İşlemi zihinden çöz.",fontWeight=FontWeight.Bold,fontSize=16.sp)
    Text("Puan: "+score,color=accent)
    Spacer(Modifier.height(18.dp))
    Text(q.first,fontSize=32.sp,fontWeight=FontWeight.ExtraBold,color=accent)
    Spacer(Modifier.height(12.dp))
    q.second.forEach { option ->
        OutlinedButton(onClick={if(!answered){answered=true;correct=option==q.third;if(correct)score++}},
            enabled=!answered,modifier=Modifier.fillMaxWidth().padding(vertical=3.dp)){Text(option,fontSize=18.sp)}
    }
    if(answered)Text(if(correct)"Doğru cevap!" else "Doğru cevap: "+q.third,color=accent,fontWeight=FontWeight.Bold)
    Button(onClick={index++;answered=false;correct=false;if(index%questions.size==0)score=0},enabled=answered,modifier=Modifier.fillMaxWidth()){Text("Sonraki soru")}
}
