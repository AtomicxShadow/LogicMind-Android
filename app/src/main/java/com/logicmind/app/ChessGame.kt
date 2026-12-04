package com.logicmind.app

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.Side
import com.github.bhlangonijr.chesslib.Square
import com.github.bhlangonijr.chesslib.move.Move

private val chessPieceValues = mapOf(
    Piece.WHITE_PAWN to 100, Piece.BLACK_PAWN to 100,
    Piece.WHITE_KNIGHT to 320, Piece.BLACK_KNIGHT to 320,
    Piece.WHITE_BISHOP to 335, Piece.BLACK_BISHOP to 335,
    Piece.WHITE_ROOK to 500, Piece.BLACK_ROOK to 500,
    Piece.WHITE_QUEEN to 900, Piece.BLACK_QUEEN to 900,
    Piece.WHITE_KING to 20000, Piece.BLACK_KING to 20000
)

private fun chessEvaluation(board: Board): Int {
    var score = 0
    for (piece in chessPieceValues.keys) {
        val value = chessPieceValues[piece] ?: 0
        val count = board.getPieceLocation(piece).size
        score += if (piece.getPieceSide() == Side.WHITE) value * count else -value * count
    }
    return score
}

private fun chessSearch(board: Board, depth: Int, alphaStart: Int, betaStart: Int): Int {
    if (depth <= 0 || board.isMated() || board.isStaleMate() || board.isDraw()) {
        if (board.isMated()) return if (board.getSideToMove() == Side.WHITE) -100000 - depth else 100000 + depth
        return chessEvaluation(board)
    }
    var alpha = alphaStart
    var beta = betaStart
    val whiteToMove = board.getSideToMove() == Side.WHITE
    var best = if (whiteToMove) Int.MIN_VALUE else Int.MAX_VALUE
    val moves = board.legalMoves().sortedByDescending { move ->
        chessPieceValues[board.getPiece(move.getTo())] ?: 0
    }
    for (move in moves) {
        board.doMove(move)
        val score = chessSearch(board, depth - 1, alpha, beta)
        board.undoMove()
        if (whiteToMove) {
            best = maxOf(best, score)
            alpha = maxOf(alpha, best)
        } else {
            best = minOf(best, score)
            beta = minOf(beta, best)
        }
        if (beta <= alpha) break
    }
    return best
}

private fun chessComputerMove(board: Board, difficulty: String): Move? {
    val legal = board.legalMoves()
    if (legal.isEmpty()) return null
    if (difficulty == "Çok Kolay") return legal.random()
    if (difficulty == "Kolay") {
        val captures = legal.filter { board.getPiece(it.getTo()) != Piece.NONE }
        return (captures.ifEmpty { legal }).random()
    }
    val depth = when (difficulty) { "Normal" -> 1; "Zor" -> 2; else -> 3 }
    val ranked = legal.map { move ->
        board.doMove(move)
        val score = chessSearch(board, depth - 1, Int.MIN_VALUE + 1, Int.MAX_VALUE)
        board.undoMove()
        move to score
    }
    val bestScore = if (board.getSideToMove() == Side.WHITE) ranked.maxOf { it.second } else ranked.minOf { it.second }
    val bestMoves = ranked.filter { it.second == bestScore }.map { it.first }
    return if (difficulty == "Normal" && bestMoves.size > 1) bestMoves.random() else bestMoves.firstOrNull()
}

@Composable
internal fun ChessGame(difficulty: String, accent: Color) {
    val board = remember { Board() }
    var revision by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Square?>(null) }
    var lastMove by remember { mutableStateOf<Pair<Square, Square>?>(null) }
    var thinking by remember { mutableStateOf(false) }
    val legalMoves = remember(revision, selected) {
        board.legalMoves().filter { selected == null || it.getFrom() == selected }
    }
    val targets = if (selected == null) emptySet() else legalMoves.map { it.getTo() }.toSet()
    val gameOver = board.isMated() || board.isStaleMate() || board.isDraw()
    val status = when {
        board.isMated() -> if (board.getSideToMove() == Side.WHITE) "Siyah kazandı • Şah mat" else "Beyaz kazandı • Şah mat"
        board.isStaleMate() -> "Pat • Berabere"
        board.isDraw() -> "Berabere • Beraberlik kuralı"
        board.isKingAttacked() -> "Şah çekildi! • " + if (board.getSideToMove() == Side.WHITE) "Beyazın sırası" else "Siyahın sırası"
        thinking -> "Bilgisayar düşünüyor…"
        board.getSideToMove() == Side.WHITE -> "Senin sıran • Beyaz"
        else -> "Siyahın sırası"
    }

    fun makeMove(move: Move) {
        val from = move.getFrom()
        val to = move.getTo()
        board.doMove(move)
        lastMove = from to to
        selected = null
        revision++
    }

    LaunchedEffect(revision) {
        if (board.getSideToMove() == Side.BLACK && !board.isMated() && !board.isStaleMate() && !board.isDraw()) {
            thinking = true
            val fenSnapshot = board.getFen()
            val reply = withContext(Dispatchers.Default) {
                val searchBoard = Board()
                searchBoard.loadFromFen(fenSnapshot)
                chessComputerMove(searchBoard, difficulty)
            }
            if (reply != null && board.getSideToMove() == Side.BLACK) {
                val aiFrom = reply.getFrom()
                val aiTo = reply.getTo()
                board.doMove(Move(reply.toString(), Side.BLACK))
                lastMove = aiFrom to aiTo
                revision++
            }
            thinking = false
        }
    }

    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Klasik satranç", fontWeight = FontWeight.Bold, fontSize = 19.sp)
        Text(status, color = if (board.isKingAttacked()) Color(0xFFE36A6A) else accent,
            fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Text("Beyaz sen • Siyah bilgisayar • " + difficulty, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .62f), fontSize = 11.sp)
        Spacer(Modifier.height(10.dp))
        Column(Modifier.fillMaxWidth().aspectRatio(1f).border(2.dp, accent, RoundedCornerShape(8.dp)).padding(2.dp)) {
            for (row in 7 downTo 0) {
                Row(Modifier.weight(1f)) {
                    for (col in 0..7) {
                        val square = Square.valueOf(("${'A' + col}" + (row + 1)))
                        val piece = board.getPiece(square)
                        val isLight = (row + col) % 2 == 0
                        val isSelected = selected == square
                        val isTarget = square in targets
                        val isLast = lastMove?.let { square == it.first || square == it.second } == true
                        val base = if (isLight) Color(0xFFE8DCC5) else Color(0xFF789078)
                        val targetColor = when {
                            isSelected -> accent.copy(alpha = .65f)
                            isTarget -> Color(0xFFB5C98B)
                            isLast -> Color(0xFFE4C56A)
                            else -> base
                        }
                        val animated by animateColorAsState(targetColor, tween(130), label = "square")
                        Box(
                            Modifier.weight(1f).fillMaxHeight().background(animated)
                                .clickable(enabled = !thinking && !gameOver) {
                                    if (selected == null) {
                                        if (piece != Piece.NONE && piece.getPieceSide() == Side.WHITE) selected = square
                                    } else {
                                        val candidates = board.legalMoves().filter { it.getFrom() == selected && it.getTo() == square }
                                        val chosen = candidates.firstOrNull { it.getPromotion() == Piece.WHITE_QUEEN }
                                            ?: candidates.firstOrNull()
                                        if (chosen != null) makeMove(chosen)
                                        else if (piece != Piece.NONE && piece.getPieceSide() == Side.WHITE) selected = square
                                        else selected = null
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (piece != Piece.NONE) {
                                Text(piece.getFanSymbol(), fontSize = 30.sp,
                                    color = if (piece.getPieceSide() == Side.WHITE) Color(0xFFFFFEF5) else Color(0xFF20242B),
                                    fontWeight = FontWeight.Bold)
                            } else if (isTarget) {
                                Box(Modifier.size(10.dp).background(Color(0x990F2417), RoundedCornerShape(50)))
                            }
                            if (col == 0) Text((row + 1).toString(), Modifier.align(Alignment.TopStart).padding(2.dp),
                                fontSize = 8.sp, color = if (isLight) Color(0xFF344438) else Color.White)
                            if (row == 0) Text(('a' + col).toString(), Modifier.align(Alignment.BottomEnd).padding(2.dp),
                                fontSize = 8.sp, color = if (isLight) Color(0xFF344438) else Color.White)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(9.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = {
                board.undoMove()
                if (board.getSideToMove() == Side.BLACK) board.undoMove()
                selected = null; lastMove = null; thinking = false; revision++
            }, modifier = Modifier.weight(1f), enabled = revision > 0 && !thinking && !gameOver) { Text("Geri al") }
            Button(onClick = {
                board.loadFromFen(Board().getFen())
                selected = null; lastMove = null; thinking = false; revision++
            }, modifier = Modifier.weight(1f)) { Text("Yeni oyun") }
        }
        Text("Taşa dokun, ardından hedef kareyi seç. Piyon son sıraya ulaşınca otomatik vezire dönüşür.",
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = .62f), fontSize = 10.sp)
        Text("Kurallar: yasal hamleler • şah/mat • pat • rok • geçerken alma • terfi",
            color = accent, fontSize = 10.sp, fontWeight = FontWeight.Medium)
    }
}
