package com.logicmind.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Night = Color(0xFF11111A)
private val SurfaceDark = Color(0xFF1D1D2A)
private val Violet = Color(0xFF9B87F5)
private val SoftText = Color(0xFFB9B7C9)

data class PuzzleGame(val name: String, val category: String, val icon: String, val description: String)

private val games = listOf(
    PuzzleGame("Sudoku", "Sayı • Mantık", "▦", "Sayıları doğru yerlere yerleştir."),
    PuzzleGame("Nonogram", "Görsel • Mantık", "▤", "İpuçlarından gizli resmi bul."),
    PuzzleGame("2048", "Sayı • Strateji", "₂", "Aynı sayıları birleştir, 2048'e ulaş."),
    PuzzleGame("Lights Out", "Mantık", "◉", "Tüm ışıkları söndür."),
    PuzzleGame("Slitherlink", "Çizgi • Mantık", "⌁", "İpuçlarıyla kapalı bir döngü çiz."),
    PuzzleGame("Mastermind", "Şifre • Mantık", "✳", "Gizli renk dizilimini çöz."),
    PuzzleGame("Tangram", "Şekil • Geometri", "◇", "Parçaları birleştirerek şekli oluştur."),
    PuzzleGame("Kibrit Bulmacası", "Matematik", "╱", "Kibritleri taşıyarak eşitliği düzelt."),
    PuzzleGame("Atın Turu", "Satranç", "♞", "Atı her kareye yalnızca bir kez götür."),
    PuzzleGame("Nehir Geçişi", "Problem Çözme", "↝", "Kurallara uyarak herkesi karşıya geçir."),
    PuzzleGame("Pattern Master", "Desen", "▧", "Sıradaki şekli veya sayıyı tahmin et."),
    PuzzleGame("Labirent", "Uzamsal • Mantık", "⌗", "Çıkışa giden yolu bul."),
    PuzzleGame("Hafıza Kartları", "Hafıza", "▣", "Eşleşen kart çiftlerini bul."),
    PuzzleGame("Binary Puzzle", "İkili Sayı", "01", "0 ve 1 kurallarıyla tabloyu tamamla."),
    PuzzleGame("Logic Grid", "Çıkarım", "▦", "İpuçlarıyla doğru eşleşmeleri bul.")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LogicMindApp() }
    }
}

@Composable
fun LogicMindApp() {
    var selected by remember { mutableStateOf<PuzzleGame?>(null) }
    var query by remember { mutableStateOf("") }
    val visibleGames = games.filter { it.name.contains(query, ignoreCase = true) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Violet,
            background = Night,
            surface = SurfaceDark,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        Scaffold(
            containerColor = Night,
            bottomBar = {
                NavigationBar(containerColor = SurfaceDark) {
                    NavigationBarItem(
                        selected = selected == null,
                        onClick = { selected = null },
                        icon = { Icon(Icons.Default.Extension, contentDescription = null) },
                        label = { Text("Oyunlar") }
                    )
                    NavigationBarItem(
                        selected = selected?.name == "İstatistikler",
                        onClick = { selected = PuzzleGame("İstatistikler", "İlerleme", "▤", "Oyun istatistikleri yakında burada.") },
                        icon = { Icon(Icons.Default.Insights, contentDescription = null) },
                        label = { Text("İstatistik") }
                    )
                    NavigationBarItem(
                        selected = selected?.name == "Ayarlar",
                        onClick = { selected = PuzzleGame("Ayarlar", "Uygulama", "⚙", "Tema ve uygulama ayarları yakında burada.") },
                        icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                        label = { Text("Ayarlar") }
                    )
                }
            }
        ) { padding ->
            if (selected == null) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp)
                ) {
                    Spacer(Modifier.height(24.dp))
                    Text("LOGICMIND", color = Violet, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                    Text("Zihnini çalıştır.", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Text("15 farklı oyun. Tek uygulama. İnternet gerekmez.", color = SoftText, fontSize = 14.sp)
                    Spacer(Modifier.height(20.dp))
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Oyun ara...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Violet,
                            unfocusedBorderColor = SurfaceDark,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                    Spacer(Modifier.height(16.dp))
                    Text("TÜM OYUNLAR", color = SoftText, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                    Spacer(Modifier.height(8.dp))
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 18.dp)
                    ) {
                        items(visibleGames) { game ->
                            GameCard(game = game, onClick = { selected = game })
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    TextButton(onClick = { selected = null }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Oyunlara dön")
                    }
                    Spacer(Modifier.height(32.dp))
                    Text(selected!!.icon, color = Violet, fontSize = 48.sp)
                    Text(selected!!.name, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Text(selected!!.category, color = Violet)
                    Spacer(Modifier.height(16.dp))
                    Text(selected!!.description, color = SoftText, fontSize = 16.sp)
                    Spacer(Modifier.height(24.dp))
                    Text("Bu oyunun oynanabilir sürümü sonraki geliştirme adımında eklenecek.", color = SoftText)
                }
            }
        }
    }
}

@Composable
private fun GameCard(game: PuzzleGame, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .background(SurfaceDark, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(48.dp).background(Color(0xFF302B49), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(game.icon, color = Violet, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(game.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Text(game.category, color = SoftText, fontSize = 12.sp)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = SoftText)
    }
}
