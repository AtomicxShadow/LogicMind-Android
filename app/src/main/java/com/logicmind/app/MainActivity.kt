package com.logicmind.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

private data class PuzzleGame(
    val id: String,
    val name: String,
    val category: String,
    val icon: String,
    val description: String,
    val mode: String = "soon"
)

private val gameCatalog = listOf(
    PuzzleGame("sudoku","Sudoku","Sayı • Mantık","▦","Her satır, sütun ve 3×3 kutuda 1–9 rakamlarını birer kez kullan."),
    PuzzleGame("nonogram","Nonogram","Görsel • Mantık","▤","Satır ve sütun ipuçlarını takip ederek gizli resmi ortaya çıkar."),
    PuzzleGame("2048","2048","Sayı • Strateji","₂","Aynı değerli taşları birleştirerek daha büyük sayılara ulaş.","2048"),
    PuzzleGame("lights","Lights Out","Mantık","◉","Bir kareye dokunduğunda kendisi ve komşuları değişir; hepsini söndür."),
    PuzzleGame("slitherlink","Slitherlink","Çizgi • Mantık","⌁","Sayı ipuçlarına göre tek bir kapalı döngü oluştur."),
    PuzzleGame("mastermind","Mastermind","Şifre • Mantık","✳","Gizli renk dizilimini sınırlı denemede çöz."),
    PuzzleGame("tangram","Tangram","Şekil • Geometri","◇","Geometrik parçaları kullanarak hedef şekli tamamla."),
    PuzzleGame("matchsticks","Kibrit Bulmacası","Matematik","╱","Kibritleri taşıyarak verilen matematiksel problemi çöz."),
    PuzzleGame("knight","Atın Turu","Satranç","♞","Satranç atıyla tahtadaki kareleri kurala uygun gez."),
    PuzzleGame("river","Nehir Geçişi","Problem Çözme","↝","Karakterleri kısıtlamalara uyarak nehrin karşısına geçir."),
    PuzzleGame("pattern","Pattern Master","Desen","▧","Sayı ve şekil dizilerindeki gizli kuralı bul."),
    PuzzleGame("maze","Labirent","Uzamsal • Mantık","⌗","Engeller arasından çıkışa ulaş."),
    PuzzleGame("memory","Hafıza Kartları","Hafıza","▣","Kartları açıp eşleşen çiftleri bul."),
    PuzzleGame("binary","Binary Puzzle","İkili Sayı","01","0 ve 1 kullanarak satır ve sütun kurallarını tamamla."),
    PuzzleGame("logicgrid","Logic Grid","Çıkarım","▦","İpuçlarından yararlanarak doğru eşleşmeleri çıkar."),
    PuzzleGame("chess","Satranç","Strateji","♟","Rakibin şahını mat etmek için taşlarını planlı kullan."),
    PuzzleGame("checkers","Dama","Strateji","◈","Rakip taşları alarak tahtada üstünlük kur."),
    PuzzleGame("reversi","Reversi","Strateji","◉","Rakip taşları kendi taşlarının arasına alıp rengi çevir."),
    PuzzleGame("connect4","Dört Taş","Strateji","⊞","Yatay, dikey veya çapraz dört taşı sırala."),
    PuzzleGame("tictactoe","XOX","Strateji","×","Üç sembolü yatay, dikey veya çapraz sıraya getir.","TICTACTOE"),
    PuzzleGame("nim","Nim","Matematik • Strateji","▥","Yığınlardan taş alarak kazanma stratejisini bul."),
    PuzzleGame("hex","Hex","Bağlantı","⬡","Karşılıklı iki kenarı kendi taşlarınla birleştir."),
    PuzzleGame("fifteen","15 Bulmacası","Sıralama","▦","Karışık numaralı taşları doğru sıraya diz."),
    PuzzleGame("peg","Peg Solitaire","Tek Kişilik","●","Taşları birbirinin üzerinden atlayarak mümkün olduğunca azalt."),
    PuzzleGame("mines","Mayın Tarlası","Mantık","✹","Sayı ipuçlarını kullanarak güvenli kareleri aç."),
    PuzzleGame("word","Kelime Avı","Kelime","Aa","Karışık harflerin içinde gizli kelimeleri bul."),
    PuzzleGame("anagram","Anagram","Kelime","A↔","Harfleri yeniden sıralayarak hedef kelimeyi oluştur."),
    PuzzleGame("bridges","Köprüler","Mantık","╫","Adaları sayılarına uygun köprülerle birbirine bağla."),
    PuzzleGame("futoshiki","Futoshiki","Sayı • Mantık","≶","Sayıları eşitsizlik işaretlerine uyarak yerleştir."),
    PuzzleGame("calcudoku","Calcudoku","Sayı • Mantık","＋","Kafeslerdeki işlem hedeflerini sağlayan sayıları bul."),
    PuzzleGame("queens","Sekiz Vezir","Satranç","♛","Vezirleri birbirlerini tehdit etmeyecek şekilde yerleştir."),
    PuzzleGame("kakuro","Kakuro","Sayı • Mantık","∑","Çapraz ipuçlarının toplamını, tekrar etmeyen rakamlarla tamamla."),
    PuzzleGame("killer-sudoku","Killer Sudoku","Sayı • Mantık","▦","Sudoku kurallarını kafes toplamlarıyla birleştir."),
    PuzzleGame("sudoku-x","Sudoku X","Sayı • Mantık","✕","Klasik Sudoku'yu iki ana çapraz çizgi kuralıyla çöz."),
    PuzzleGame("jigsaw-sudoku","Jigsaw Sudoku","Sayı • Mantık","▧","Düzensiz bölgelerde 1–9 rakamlarını tekrarsız yerleştir."),
    PuzzleGame("hitori","Hitori","Sayı • Mantık","◩","Satır ve sütun tekrarlarını kurallara göre karartarak gider."),
    PuzzleGame("akari","Akari","Işık • Mantık","☼","Ampulleri yerleştirerek beyaz kareleri aydınlat."),
    PuzzleGame("kakurasu","Kakurasu","Sayı • Mantık","▤","Satır ve sütun toplamlarını kare seçimleriyle tuttur."),
    PuzzleGame("shikaku","Shikaku","Geometri • Mantık","▣","Sayıların belirttiği alanlarda dikdörtgenler oluştur."),
    PuzzleGame("nurikabe","Nurikabe","Ada • Mantık","▥","Numaralı adaları ayırırken tek parça bir duvar ağı kur."),
    PuzzleGame("star-battle","Star Battle","Uzamsal • Mantık","★","Her satır, sütun ve bölgeye kurala uygun yıldızlar koy."),
    PuzzleGame("hidato","Hidato","Sayı • Mantık","↗","Ardışık sayıları komşu karelerden geçen bir yol ile bağla."),
    PuzzleGame("fillomino","Fillomino","Sayı • Mantık","▦","Her bölgenin alanını içindeki sayıyla eşleştir."),
    PuzzleGame("thermometers","Termometreler","Sayı • Mantık","🌡","Termometreleri kesintisiz doldurarak satır ve sütun ipuçlarını çöz."),
    PuzzleGame("skyscrapers","Gökdelenler","Sayı • Mantık","▥","Dış ipuçlarına göre binaların görünürlük sayılarını tamamla."),
    PuzzleGame("tents","Çadırlar","Izgara • Mantık","△","Her ağaca uygun bir çadır yerleştir ve satır sütun sayılarını tuttur."),
    PuzzleGame("battleships","Amiral Battı Mantık","Izgara • Mantık","▰","Gemi filosunu satır ve sütun toplamlarına göre yerleştir."),
    PuzzleGame("word-ladder","Kelime Merdiveni","Kelime","Aa","Her adımda tek harf değiştirerek başlangıç kelimesinden hedefe ulaş."),
    PuzzleGame("cryptogram","Kriptogram","Şifre • Kelime","⌘","Harflerin yerine geçen sembolleri çözerek mesajı ortaya çıkar."),
    PuzzleGame("binary-calc","İkili İşlem","Matematik","01","İkili sayı sisteminde verilen işlemleri ve dönüşümleri çöz."),
    PuzzleGame("peg-solitaire-europe","Avrupa Peg Solitaire","Tek Kişilik","●","Farklı başlangıç düzenindeki taşları tek taşa indirmeyi dene."),
    PuzzleGame("slant","Slant","Çizgi • Mantık","╱","Her noktadaki sayı koşuluna uyan çapraz çizgiler yerleştir."),
    PuzzleGame("masyu","Masyu","Çizgi • Mantık","◌","Beyaz ve siyah dairelerden geçen tek bir döngü çiz."),
    PuzzleGame("yajilin","Yajilin","Izgara • Mantık","↘","Ok ipuçlarına göre siyah kareleri belirle ve tek döngüyü tamamla."),
    PuzzleGame("lits","LITS","Izgara • Mantık","▰","Her bölgeye bir tetromino yerleştirip geçerli şekil düzeni kur."),
    PuzzleGame("pipelink","Pipelink","Bağlantı • Mantık","╬","Boruları döndürerek kesintisiz bağlantı ağı oluştur."),
    PuzzleGame("numberlink","Numberlink","Bağlantı • Mantık","⑂","Aynı sayı çiftlerini kesişmeyen yollarla birleştir."),
    PuzzleGame("samurai-sudoku","Samuray Sudoku","Sayı • Mantık","▦","Birbirine geçen Sudoku tahtalarının tamamını çöz."),
    PuzzleGame("color-lines","Renk Sıralama","Renk • Strateji","●","Aynı renkten taşları sıralayarak tahtayı düzenle."),
    PuzzleGame("set","SET","Görsel • Mantık","◇","Kartlar arasında her özelliği aynı veya farklı olan üçlüleri bul."),
    PuzzleGame("simon","Simon Hafıza","Hafıza","◉","Giderek uzayan ışık ve ses dizilerini doğru sırayla tekrar et."),
    PuzzleGame("hanoi","Hanoi Kuleleri","Planlama","▤","Diskleri boyut sırasını bozmadan hedef çubuğa taşı."),
    PuzzleGame("chess-mate-one","Tek Hamlede Mat","Satranç • Taktik","♚","Verilen satranç konumunda tek hamlede matı bul."),
    PuzzleGame("chess-fork","Çatal Taktikleri","Satranç • Taktik","♞","Bir taşla aynı anda birden fazla hedefe saldıran hamleyi bul."),
    PuzzleGame("chess-pin","Açmaz Taktikleri","Satranç • Taktik","♝","Rakip taşın hareketini kısıtlayan doğru hamleyi keşfet."),
    PuzzleGame("chess-skewer","Şiş Taktikleri","Satranç • Taktik","♜","Değerli taşın arkasındaki hedefi kazanacağın hamleyi bul."),
    PuzzleGame("chess-endgame","Şah Mat Son Oyunları","Satranç • Taktik","♔","Temel şah ve piyon son oyunlarında doğru planı seç."),
    PuzzleGame("checkmate-patterns","Mat Desenleri","Satranç • Taktik","♛","Klasik mat desenlerini tanı ve doğru devam yolunu seç."),
    PuzzleGame("math-crossword","Matematik Bulmacası","Matematik","＋","İşlem sonuçlarını kesişen boşluklara yerleştir."),
    PuzzleGame("number-sequence","Sayı Dizileri","Matematik • Mantık","∴","Dizideki kuralı çıkar ve eksik sayıyı tamamla."),
    PuzzleGame("spatial-rotation","Şekil Döndürme","Uzamsal • Mantık","⟳","Döndürülmüş şekillerin eşleşmelerini ve yönlerini belirle."),
    PuzzleGame("sokoban","Sokoban","Planlama • Izgara","▣","Kutuları hedef alanlara iterek çıkış düzenini tamamla."),
    PuzzleGame("rush-hour","Rush Hour","Uzamsal • Mantık","▤","Araçları yalnızca kendi yönlerinde kaydırarak kırmızı araca yol aç."),
    PuzzleGame("unblock","Unblock Puzzle","Uzamsal • Mantık","▥","Blokları kaydırarak hedef parçanın çıkış yolunu aç."),
    PuzzleGame("parking-jam","Park Yeri Bulmacası","Uzamsal • Mantık","▦","Araçları çarpıştırmadan otoparktan çıkış yolu oluştur."),
    PuzzleGame("ricochet","Ricochet Robots","Planlama • Izgara","↗","Robotun hedefe ulaşması için en kısa yansıtma rotasını planla."),
    PuzzleGame("mancala","Mancala","Strateji","◉","Tohumları kuyular arasında dağıtarak en iyi hamleleri hesapla."),
    PuzzleGame("go","Go","Strateji • Tahta","碁","Tahta üzerinde alan kontrolü ve taş gruplarıyla strateji kur."),
    PuzzleGame("gomoku","Gomoku","Strateji • Tahta","五","Aynı renkten beş taşı kesintisiz sıraya getir."),
    PuzzleGame("nine-mens-morris","Dokuz Taş","Strateji • Tahta","✣","Üçlü diziler kurarak rakibin taşlarını azalt."),
    PuzzleGame("chinese-checkers","Çin Daması","Strateji • Tahta","✧","Taşlarını sıçratarak yıldız tahtanın karşı ucuna ulaştır."),
    PuzzleGame("dots-and-boxes","Noktalar ve Kutular","Strateji • Çizgi","▦","Çizgileri tamamlayarak rakibinden daha çok kutu kazan."),
    PuzzleGame("battleship-classic","Amiral Battı","Strateji","▰","Gizli gemi filosunun konumlarını mantıklı tahminlerle bul."),
    PuzzleGame("reversi-solo","Reversi Antrenmanı","Strateji","◉","Tahta konumlarında en avantajlı taş çevirme hamlesini seç."),
    PuzzleGame("nim-misere","Misere Nim","Matematik • Strateji","▥","Son taşı alanın kaybettiği Nim varyantında kazanma yolunu bul."),
    PuzzleGame("peg-jump","Atlama Taşları","Tek Kişilik","●","Taşları belirli sıçrama kurallarıyla tahtadan kaldır."),
    PuzzleGame("match-three-logic","Üçlü Eşleştirme","Desen • Mantık","◇","Sınırlı hamlede hedef desenleri ve eşleşmeleri tamamla."),
    PuzzleGame("tile-rotation","Borulu Yol","Uzamsal • Mantık","╬","Parçaları döndürerek başlangıç ve bitiş noktalarını bağla."),
    PuzzleGame("nonconsecutive","Ardışık Olmayan","Sayı • Mantık","≠","Komşu hücrelerde ardışık sayı bulunmaması kuralını uygula."),
    PuzzleGame("skyscrapers-mini","Mini Gökdelenler","Sayı • Mantık","▥","Küçük ızgarada görünür bina ipuçlarını kullanarak sayıları yerleştir."),
    PuzzleGame("rubiks-cube","Rubik Küpü","Uzamsal • Planlama","▦","Renkli yüzleri döndürerek küpün her yüzünü tek renge tamamla."),
    PuzzleGame("rubiks-clock","Rubik Saati","Uzamsal • Planlama","◷","Dişli ve düğme ilişkilerini çözerek tüm saatleri hedef konuma getir."),
    PuzzleGame("shogi","Şogi","Strateji • Tahta","将","Japon satrancında taş düşürme kuralıyla rakip şahı mat et."),
    PuzzleGame("xiangqi","Xiangqi","Strateji • Tahta","象","Çin satrancında taşların özel hareketleriyle rakip generali sıkıştır."),
    PuzzleGame("tafl","Hnefatafl","Strateji • Tahta","♜","Asimetrik Viking masa oyununda kralı güvenli bölgeye ulaştır."),
    PuzzleGame("fox-geese","Tilki ve Kazlar","Strateji • Tahta","♟","Tilki ve kazların farklı hareketleriyle stratejik hedefe ulaş."),
    PuzzleGame("fanorona","Fanorona","Strateji • Tahta","✣","Yaklaşma ve uzaklaşma hamleleriyle rakip taşları ele geçir."),
    PuzzleGame("konane","Konane","Strateji • Tahta","●","Rakip taşların üzerinden atlayarak tahtada son hamleyi yap."),
    PuzzleGame("alquerque","Alquerque","Strateji • Tahta","◈","Taşları çapraz ve düz hareket ettirerek rakip taşları al."),
    PuzzleGame("loopover","Loopover","Döngü • Mantık","↻","Satır ve sütunları kaydırarak karışık renk düzenini çöz."),
    PuzzleGame("make-10","10 Yap","Matematik","＋","Verilen sayıları işlemlerle birleştirerek 10 sonucunu elde et."),
    PuzzleGame("24-game","24 Oyunu","Matematik","24","Dört sayıyı temel işlemlerle birleştirip 24'e ulaş."),
    PuzzleGame("countdown-numbers","Sayı Hedefi","Matematik","∑","Sınırlı sayı ve işlemlerle hedef sayıya en yakın sonucu bul."),
    PuzzleGame("mental-math","Zihinden İşlem","Matematik","＋","Süreli toplama, çıkarma, çarpma ve bölme sorularını çöz."),
    PuzzleGame("prime-path","Asal Sayı Yolu","Sayı • Mantık","ℙ","Yol üzerindeki sayı koşullarını asal sayı kurallarıyla tamamla."),
    PuzzleGame("match-ten","On Eşleştirme","Sayı • Mantık","⑩","Toplamı 10 eden sayı çiftlerini bulup tahtayı temizle."),
    PuzzleGame("color-nonogram","Renkli Nonogram","Görsel • Mantık","▧","Renkli satır ve sütun ipuçlarıyla gizli piksel resmini oluştur."),
    PuzzleGame("n-queens","N Vezir Problemi","Satranç • Matematik","♛","Farklı boyutlardaki tahtalarda birbirini tehdit etmeyen vezirleri yerleştir."),
    PuzzleGame("chess960","Chess960","Satranç • Strateji","♜","Değişken başlangıç diziliminde rok kurallarını gözeterek satranç oyna."),
    PuzzleGame("windoku","Windoku","Sayı • Mantık","▦","Sudoku kurallarına ek dört özel bölgeyi de tekrarsız doldur."),
    PuzzleGame("thermo-sudoku","Termo Sudoku","Sayı • Mantık","🌡","Termometre çizgilerinde rakamların artan sırada olmasını sağla."),
    PuzzleGame("arrow-sudoku","Ok Sudoku","Sayı • Mantık","➜","Okların üzerindeki rakam toplamlarını merkez dairelerle eşleştir."),
    PuzzleGame("sandwich-sudoku","Sandviç Sudoku","Sayı • Mantık","▤","Kenar ipuçlarına göre 1 ve 9 arasındaki sayıların toplamını bul."),
    PuzzleGame("diagonal-sudoku","Çapraz Sudoku","Sayı • Mantık","╳","Ana köşegenlerde de rakamları tekrarsız yerleştir."),
    PuzzleGame("anti-knight-sudoku","At Kuralı Sudoku","Sayı • Mantık","♞","Birbirine at hamlesi uzaklığındaki hücrelerde aynı rakamı kullanma."),
    PuzzleGame("anti-king-sudoku","Şah Kuralı Sudoku","Sayı • Mantık","♚","Yan yana ve çapraz komşu hücrelerde rakamları tekrarlama."),
    PuzzleGame("kropki-sudoku","Kropki Sudoku","Sayı • Mantık","⚫","Komşu hücreler arasındaki nokta işaretlerinden sayı ilişkilerini çıkar."),
    PuzzleGame("consecutive-sudoku","Ardışık Sudoku","Sayı • Mantık","↔","İşaretli komşu hücrelerde ardışık rakamları kullan."),
    PuzzleGame("odd-even-sudoku","Tek Çift Sudoku","Sayı • Mantık","½","İşaretli hücrelerin tek veya çift olma koşulunu uygula."),
    PuzzleGame("xv-sudoku","XV Sudoku","Sayı • Mantık","Ⅹ","X ve V işaretlerinin belirttiği toplam koşullarını çöz."),
    PuzzleGame("color-sudoku","Renkli Sudoku","Sayı • Mantık","▧","Renkli bölgelerin ek tekrar kurallarını takip et."),
    PuzzleGame("killer-kakuro","Killer Kakuro","Sayı • Mantık","∑","Kakuro toplamlarını ek kafes ve tekrar kurallarıyla çöz."),
    PuzzleGame("mathdoku","Mathdoku","Sayı • Mantık","＋","Küçük kare kafeslerindeki aritmetik hedefleri tamamla."),
    PuzzleGame("kakuro-mini","Mini Kakuro","Sayı • Mantık","∑","Küçük tahtada çapraz toplamları farklı rakamlarla tamamla."),
    PuzzleGame("shikaku-mini","Mini Shikaku","Geometri • Mantık","▣","Küçük ızgarayı sayılara uygun dikdörtgenlere ayır."),
    PuzzleGame("word-wheel","Kelime Çarkı","Kelime","◉","Harf çarkından mümkün olduğunca çok geçerli kelime üret."),
    PuzzleGame("word-search-reverse","Ters Kelime Avı","Kelime","Aa","Gizlenmiş kelimeleri yatay, dikey ve çapraz yönlerde bul."),
    PuzzleGame("letter-boxed","Harf Kutusu","Kelime • Mantık","□","Kenarları farklı harfleri art arda kullanarak kelime zinciri kur."),
    PuzzleGame("color-sort","Renk Sıralama","Renk • Mantık","◉","Karışmış renk katmanlarını aynı renkten tüplerde topla."),
    PuzzleGame("reflex-grid","Refleks Izgarası","Refleks • Dikkat","✦","Hedef karesine dokunarak isabet oranını ve tepki tutarlılığını geliştir.")
)

private val difficulties = listOf("Çok Kolay", "Kolay", "Normal", "Zor", "Çok Zor")
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LogicMindApp() }
    }
}

@Composable
private fun LogicMindApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("logicmind_settings", Context.MODE_PRIVATE) }
    var themeName by remember { mutableStateOf(prefs.getString("theme", "Mor Gece") ?: "Mor Gece") }
    var customLightHue by remember { mutableFloatStateOf(prefs.getFloat("custom_light_hue", 265f)) }
    var customDarkHue by remember { mutableFloatStateOf(prefs.getFloat("custom_dark_hue", 185f)) }
    var animationsEnabled by remember { mutableStateOf(prefs.getBoolean("animations_enabled", true)) }
    var stats by remember { mutableStateOf(PlayerStatsStore.load(context)) }
    var tab by remember { mutableStateOf("Oyunlar") }
    var query by remember { mutableStateOf("") }
    var chosenGame by remember { mutableStateOf<PuzzleGame?>(null) }
    var chosenDifficulty by remember { mutableStateOf("Normal") }
    var playing by remember { mutableStateOf(false) }

    val dark = when (themeName) {
        "Sistem" -> isSystemInDarkTheme()
        "Açık", "Özel Açık" -> false
        else -> true
    }
    val targetAccent = when (themeName) {
        "Zümrüt" -> Color(0xFF54C7A3)
        "Kehribar" -> Color(0xFFE4AD55)
        "Koyu" -> Color(0xFF9AA4B2)
        "Açık" -> Color(0xFF6750A4)
        "Özel Açık" -> Color.hsv(customLightHue, .72f, .78f)
        "Özel Koyu" -> Color.hsv(customDarkHue, .68f, .95f)
        else -> Color(0xFFAD96FF)
    }
    val accent by animateColorAsState(targetValue = targetAccent, animationSpec = tween(260), label = "theme-accent")
    val backgroundColor = when (themeName) {
        "Özel Açık" -> Color(0xFFF8F7FC)
        "Özel Koyu" -> Color.hsv(customDarkHue, .22f, .075f)
        else -> if (dark) Color(0xFF101017) else Color(0xFFF6F3FA)
    }
    val surfaceColor = when (themeName) {
        "Özel Açık" -> Color(0xFFFFFFFF)
        "Özel Koyu" -> Color.hsv(customDarkHue, .25f, .14f)
        else -> if (dark) Color(0xFF1B1B25) else Color.White
    }
    val scheme = if (dark) darkColorScheme(
        primary = accent, secondary = accent, background = backgroundColor,
        surface = surfaceColor, surfaceVariant = surfaceColor.copy(alpha = .82f),
        onBackground = Color(0xFFF5F2FF), onSurface = Color(0xFFF5F2FF),
        onPrimary = Color(0xFF171321), primaryContainer = accent.copy(alpha = .24f),
        onPrimaryContainer = Color(0xFFF5F2FF)
    ) else lightColorScheme(
        primary = accent, secondary = accent, background = backgroundColor,
        surface = surfaceColor, surfaceVariant = Color(0xFFECE8F3),
        onBackground = Color(0xFF1D1B20), onSurface = Color(0xFF1D1B20),
        onPrimary = Color.White, primaryContainer = accent.copy(alpha = .17f),
        onPrimaryContainer = Color(0xFF221B30)
    )

    fun saveTheme(name: String) {
        themeName = name
        prefs.edit().putString("theme", name).apply()
    }
    fun saveLightHue(value: Float) {
        customLightHue = value
        prefs.edit().putFloat("custom_light_hue", value).apply()
    }
    fun saveDarkHue(value: Float) {
        customDarkHue = value
        prefs.edit().putFloat("custom_dark_hue", value).apply()
    }
    fun saveAnimations(enabled: Boolean) {
        animationsEnabled = enabled
        prefs.edit().putBoolean("animations_enabled", enabled).apply()
    }

    MaterialTheme(colorScheme = scheme) {
        val screenKey = when {
            chosenGame != null && playing -> "play-${chosenGame!!.id}"
            chosenGame != null -> "detail-${chosenGame!!.id}"
            tab == "Ayarlar" -> "settings"
            tab == "İstatistik" -> "stats"
            else -> "library"
        }
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    listOf("Oyunlar", "İstatistik", "Ayarlar").forEach { item ->
                        NavigationBarItem(
                            selected = tab == item && chosenGame == null,
                            onClick = { tab = item; chosenGame = null; playing = false },
                            icon = {
                                Icon(
                                    when (item) {
                                        "Oyunlar" -> Icons.Default.Extension
                                        "İstatistik" -> Icons.Default.Insights
                                        else -> Icons.Default.Settings
                                    }, contentDescription = item
                                )
                            },
                            label = { Text(item) }
                        )
                    }
                }
            }
        ) { padding ->
            AnimatedContent(
                targetState = screenKey,
                transitionSpec = {
                    val duration = if (animationsEnabled) 210 else 0
                    fadeIn(tween(duration)) + scaleIn(initialScale = if (animationsEnabled) .985f else 1f, animationSpec = tween(duration)) togetherWith
                        fadeOut(tween(if (animationsEnabled) 130 else 0))
                },
                label = "logicmind-page-transition"
            ) {
                when {
                    chosenGame != null && playing -> {
                        GamePlayScreen(
                            game = chosenGame!!,
                            difficulty = chosenDifficulty,
                            onBack = { playing = false },
                            onRecordResult = { outcome ->
                                stats = PlayerStatsStore.record(
                                    context,
                                    chosenGame!!.name,
                                    chosenGame!!.category,
                                    chosenDifficulty,
                                    outcome
                                )
                                playing = false
                            },
                            accent = accent,
                            modifier = Modifier.padding(padding)
                        )
                    }
                    chosenGame != null -> {
                        GameDetailScreen(
                            game = chosenGame!!,
                            difficulty = chosenDifficulty,
                            onDifficulty = { chosenDifficulty = it },
                            onBack = { chosenGame = null },
                            onPlay = { playing = true },
                            accent = accent,
                            modifier = Modifier.padding(padding)
                        )
                    }
                    tab == "Ayarlar" -> PlayerSettingsScreen(
                        themeName = themeName,
                        onTheme = ::saveTheme,
                        customLightHue = customLightHue,
                        onCustomLightHue = ::saveLightHue,
                        customDarkHue = customDarkHue,
                        onCustomDarkHue = ::saveDarkHue,
                        animationsEnabled = animationsEnabled,
                        onAnimationsEnabled = ::saveAnimations,
                        modifier = Modifier.padding(padding)
                    )
                    tab == "İstatistik" -> PlayerStatsScreen(
                        stats = stats,
                        onReset = {
                            PlayerStatsStore.reset(context)
                            stats = PlayerStatsStore.load(context)
                        },
                        modifier = Modifier.padding(padding)
                    )
                    else -> GameLibrary(
                        query = query,
                        onQuery = { query = it },
                        onGame = { chosenGame = it; chosenDifficulty = "Normal" },
                        onPlay = { chosenGame = it; chosenDifficulty = "Normal"; playing = true },
                        accent = accent,
                        modifier = Modifier.padding(padding)
                    )
                }
            }
        }
    }
}

private val playableGameIds = gameCatalog.map { it.id }.toSet()

private val fullEngineGameIds = setOf(
    "2048", "tictactoe", "sudoku", "lights", "memory", "mines", "anagram", "binary",
    "checkers", "reversi", "nim", "fifteen", "hanoi", "queens", "connect4", "mastermind",
    "peg", "peg-jump", "word", "pattern", "number-sequence", "mental-math",
    "make-10", "24-game", "color-sort", "reflex-grid"
)

@Composable
private fun GameLibrary(
    query: String,
    onQuery: (String) -> Unit,
    onGame: (PuzzleGame) -> Unit,
    onPlay: (PuzzleGame) -> Unit,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val filtered = gameCatalog.filter { it.name.contains(query, true) || it.category.contains(query, true) }
    val playableCount = gameCatalog.size
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Spacer(Modifier.height(16.dp))
        Text("LOGICMIND", color = accent, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 3.sp)
        Text("Zihnini çalıştır.", fontSize = 28.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        Text(playableCount.toString() + " oyun • başlatılabilir • çevrimdışı",
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = .65f), fontSize = 12.sp)
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = query, onValueChange = onQuery, modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Oyun veya kategori ara...", maxLines = 1, overflow = TextOverflow.Ellipsis) },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { onQuery("") }) { Icon(Icons.Default.Close, "Temizle") } },
            singleLine = true, shape = RoundedCornerShape(16.dp)
        )
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("OYUN KÜTÜPHANESİ", color = accent, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)
            Spacer(Modifier.weight(1f))
            Text(filtered.size.toString() + " oyun", color = MaterialTheme.colorScheme.onSurface.copy(alpha = .6f), fontSize = 12.sp)
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 18.dp)) {
            items(filtered, key = { it.id }) { game ->
                val ready = game.id in fullEngineGameIds
                Row(
                    Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp)).animateContentSize().padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(42.dp).background(accent.copy(alpha = .14f), RoundedCornerShape(13.dp)).clickable { onGame(game) }, contentAlignment = Alignment.Center) {
                        Text(game.icon, color = accent, fontSize = 21.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f).clickable { onGame(game) }, verticalArrangement = Arrangement.Center) {
                        Text(game.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(game.category, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .58f), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(if (ready) "Tam oyun motoru" else "Pratik modu",
                            color = if (ready) accent else MaterialTheme.colorScheme.onSurface.copy(alpha = .45f), fontSize = 9.sp, maxLines = 1)
                    }
                    Spacer(Modifier.width(6.dp))
                    Button(onClick = { onPlay(game) }, contentPadding = PaddingValues(horizontal = 9.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp), shape = RoundedCornerShape(11.dp)) {
                        Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(2.dp)); Text("Oyna", fontSize = 11.sp, maxLines = 1)
                    }
                }
            }
            if (filtered.isEmpty()) item { Text("Bu aramayla eşleşen oyun bulunamadı.", modifier = Modifier.padding(20.dp)) }
        }
    }
}


private fun difficultyDescription(gameId: String, level: String): String {
    return when (gameId) {
        "chess" -> when (level) {
            "Çok Kolay" -> "Rastgele yasal hamleler • Yeni başlayanlar için"
            "Kolay" -> "Öncelikle taş almayı dener • Kısa vadeli oyun"
            "Normal" -> "Taş değerlerini hesaplar • Bir hamlelik değerlendirme"
            "Zor" -> "Rakibin cevabını da hesaba katar • İki katmanlı arama"
            else -> "Daha derin hamle araması • Daha güçlü rakip"
        }
        "sudoku" -> when (level) {
            "Çok Kolay" -> "4×4 tahta • Az boş hücre"
            "Kolay" -> "6×6 tahta • Orta sayıda boş hücre"
            "Normal" -> "9×9 klasik Sudoku"
            "Zor" -> "9×9 • Daha fazla boş hücre"
            else -> "16×16 • Gelişmiş semboller ve yoğun bulmaca"
        }
        "2048" -> when (level) {
            "Çok Kolay" -> "Hedef taş: 128"
            "Kolay" -> "Hedef taş: 512"
            "Normal" -> "Hedef taş: 2048"
            "Zor" -> "Hedef taş: 4096"
            else -> "Hedef taş: 8192"
        }
        "memory" -> when (level) {
            "Çok Kolay" -> "4 çift • 8 kart"
            "Kolay" -> "6 çift • 12 kart"
            "Normal" -> "8 çift • 16 kart"
            "Zor" -> "10 çift • 20 kart"
            else -> "12 çift • 24 kart"
        }
        "nonogram", "color-nonogram" -> when (level) {
            "Çok Kolay" -> "5×5 • Kısa ipuçları"
            "Kolay" -> "7×7 • Daha fazla satır ve sütun"
            "Normal" -> "9×9 • Orta boy resim"
            "Zor" -> "11×11 • Daha yoğun desen"
            else -> "13×13 • En büyük desen"
        }
        "maze" -> when (level) {
            "Çok Kolay" -> "5×5 • Kısa labirent"
            "Kolay" -> "7×7 • Küçük labirent"
            "Normal" -> "9×9 • Orta labirent"
            "Zor" -> "11×11 • Geniş labirent"
            else -> "13×13 • En geniş labirent"
        }
        "simon" -> when (level) {
            "Çok Kolay" -> "6 tur • Yavaş dizi"
            "Kolay" -> "8 tur • Rahat tempo"
            "Normal" -> "10 tur • Orta tempo"
            "Zor" -> "12 tur • Hızlı dizi"
            else -> "15 tur • Çok hızlı dizi"
        }
        "word-search-reverse" -> when (level) {
            "Çok Kolay" -> "6×6 • 3 kelime"
            "Kolay" -> "7×7 • 4 kelime"
            "Normal" -> "8×8 • 5 kelime"
            "Zor" -> "9×9 • 5 kelime"
            else -> "10×10 • 5 kelime"
        }
        "sokoban" -> when (level) {
            "Çok Kolay", "Kolay", "Normal" -> "7×7 • Tek kutu ve hedef"
            else -> "7×7 • İki kutuyu da hedefe taşı"
        }
        "slitherlink" -> when (level) {
            "Çok Kolay", "Kolay" -> "4×4 • Başlangıç döngüsü"
            "Normal" -> "5×5 • Orta boy döngü"
            else -> "6×6 • Geniş döngü"
        }
        "rush-hour" -> when (level) {
            "Çok Kolay" -> "1 engelleyici • Temel kaydırma"
            "Kolay" -> "2 araç • Daha fazla alan kontrolü"
            "Normal" -> "3 araç • Hamle planlama"
            "Zor" -> "4 araç • Sıkışık tahta"
            else -> "5 araç • Uzman seviyesi"
        }
        "lights" -> when (level) {
            "Çok Kolay" -> "Az başlangıç hamlesiyle oluşturulan tahta"
            "Kolay" -> "Düşük karmaşıklıkta ışık düzeni"
            "Normal" -> "Standart 5×5 tahta"
            "Zor" -> "Daha çok başlangıç değişimi"
            else -> "En yoğun başlangıç düzeni"
        }
        else -> "Bu oyunun zorluk ayarı kendi bulmaca/oturum parametreleriyle uygulanır."
    }
}

@Composable
private fun GameDetailScreen(
    game: PuzzleGame,
    difficulty: String,
    onDifficulty: (String) -> Unit,
    onBack: () -> Unit,
    onPlay: () -> Unit,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)) {
        TextButton(onClick = onBack, contentPadding = PaddingValues(horizontal = 4.dp)) {
            Icon(Icons.Default.ArrowBack, null); Spacer(Modifier.width(5.dp)); Text("Kütüphaneye dön")
        }
        Spacer(Modifier.height(12.dp))
        Text(game.icon, fontSize = 44.sp, color = accent, maxLines = 1)
        Text(game.name, fontSize = 26.sp, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text(game.category, color = accent, fontSize = 13.sp)
        Spacer(Modifier.height(10.dp))
        Text(game.description, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .75f))
        Spacer(Modifier.height(20.dp))
        Text("ZORLUK SEVİYESİ", color = accent, fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 1.2.sp)
        Spacer(Modifier.height(8.dp))
        Text(difficultyDescription(game.id, difficulty), fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = .68f))
        difficulties.forEach { level ->
            Row(
                Modifier.fillMaxWidth().padding(vertical = 3.dp)
                    .background(if (difficulty == level) accent.copy(alpha = .15f) else MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                    .clickable { onDifficulty(level) }.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = difficulty == level, onClick = { onDifficulty(level) })
                Text(level, Modifier.weight(1f), fontWeight = if (difficulty == level) FontWeight.Bold else FontWeight.Normal, fontSize = 14.sp)
                if (difficulty == level) Icon(Icons.Default.Check, null, tint = accent)
            }
        }
        Spacer(Modifier.height(16.dp))
        Button(onClick = onPlay,
            modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(15.dp)) {
            Icon(Icons.Default.PlayArrow, null); Spacer(Modifier.width(7.dp))
            Text("Oyunu başlat")
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun GamePlayScreen(game: PuzzleGame, difficulty: String, onBack: () -> Unit, onRecordResult: (String) -> Unit, accent: Color, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.size(42.dp)) { Icon(Icons.Default.ArrowBack, "Oyundan çık") }
            Column(Modifier.weight(1f)) {
                Text(game.name, fontSize = 19.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Zorluk: " + difficulty, color = accent, fontSize = 11.sp)
            }
        }
        Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
            when (game.id) {
                "nonogram", "color-nonogram" -> NonogramGame(difficulty, accent)
                "maze" -> MazeGame(difficulty, accent)
                "simon" -> SimonMemoryGame(difficulty, accent)
                "word-search-reverse" -> WordSearchGame(difficulty, accent)
                "sokoban" -> SokobanGame(difficulty, accent)
                "slitherlink" -> SlitherlinkGame(difficulty, accent)
                "rush-hour" -> RushHourGame(difficulty, accent)
                "chess" -> ChessGame(difficulty, accent)
                "2048" -> Game2048(difficulty, accent)
                "tictactoe" -> TicTacToe(accent)
                "sudoku" -> DynamicSudokuGame(difficulty, accent)
                "killer-sudoku", "sudoku-x", "jigsaw-sudoku", "samurai-sudoku", "windoku",
                "thermo-sudoku", "arrow-sudoku", "sandwich-sudoku", "diagonal-sudoku",
                "anti-knight-sudoku", "anti-king-sudoku", "kropki-sudoku", "consecutive-sudoku",
                "odd-even-sudoku", "xv-sudoku" -> DynamicSudokuGame(difficulty, accent)
                "binary" -> BinaryPuzzleGame(difficulty, accent)
                "checkers" -> CheckersGame(accent)
                "reversi" -> ReversiGame(accent)
                "lights" -> LightsOutGame(difficulty, accent)
                "memory" -> MemoryGame(difficulty, accent)
                "mines" -> MinesweeperGame(difficulty, accent)
                "anagram" -> AnagramGame(difficulty, accent)
                "nim" -> NimGame(accent)
                "fifteen" -> FifteenPuzzle(accent)
                "hanoi" -> HanoiGame(difficulty, accent)
                "queens" -> QueensGame(accent)
                "connect4" -> ConnectFourGame(accent)
                "mastermind" -> MastermindGame(accent)
                "peg", "peg-jump" -> PegSolitaireGame(accent)
                "word" -> WordQuizGame(accent)
                "pattern", "number-sequence" -> PatternQuizGame(accent)
                "mental-math", "make-10", "24-game" -> MentalMathGame(game.id, accent)
                "color-sort" -> ColorSortGame(difficulty, accent)
                "reflex-grid" -> ReflexGridGame(accent)
                else -> CatalogPracticeGame(game.id, game.name, game.category, difficulty, accent)
            }
            Spacer(Modifier.height(12.dp))
            var showResultDialog by remember(game.id) { mutableStateOf(false) }
            OutlinedButton(onClick = { showResultDialog = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Oturumu bitir ve sonucunu kaydet")
            }
            if (showResultDialog) {
                AlertDialog(
                    onDismissRequest = { showResultDialog = false },
                    title = { Text("Oyun sonucunu kaydet") },
                    text = { Text("Bu sonuç Elo ve IQ endeksine yansıtılacak. Sonucu dürüstçe seçmen puanını daha anlamlı tutar.") },
                    confirmButton = {
                        TextButton(onClick = { showResultDialog = false; onRecordResult("win") }) { Text("Başardım") }
                    },
                    dismissButton = {
                        Row {
                            TextButton(onClick = { showResultDialog = false; onRecordResult("draw") }) { Text("Kısmi") }
                            TextButton(onClick = { showResultDialog = false; onRecordResult("loss") }) { Text("Başaramadım") }
                        }
                    }
                )
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun Game2048(difficulty: String, accent: Color) {
    val targetTile = when (difficulty) { "Çok Kolay" -> 128; "Kolay" -> 512; "Normal" -> 2048; "Zor" -> 4096; else -> 8192 }
    val board = remember(difficulty) { mutableStateListOf<Int>().apply { repeat(16) { add(0) } } }
    var score by remember(difficulty) { mutableIntStateOf(0) }
    fun spawn() {
        val empty = board.indices.filter { board[it] == 0 }
        if (empty.isNotEmpty()) board[empty.random()] = if (Random.nextFloat() < .9f) 2 else 4
    }
    fun reset() {
        for (i in board.indices) board[i] = 0
        score = 0
        spawn(); spawn()
    }
    fun move(direction: String) {
        if (board.any { it >= targetTile }) return
        val before = board.toList()
        val matrix = (0 until 4).map { r -> (0 until 4).map { c -> board[r * 4 + c] }.toMutableList() }.map { it.toMutableList() }.toMutableList()
        for (r in 0..3) {
            val line = when (direction) {
                "Sol" -> matrix[r]
                "Sağ" -> matrix[r].reversed()
                "Yukarı" -> (0..3).map { matrix[it][r] }
                else -> (0..3).map { matrix[3 - it][r] }
            }.filter { it != 0 }.toMutableList()
            var i = 0
            while (i < line.size - 1) {
                if (line[i] == line[i + 1]) {
                    line[i] *= 2
                    score += line[i]
                    line.removeAt(i + 1)
                }
                i++
            }
            while (line.size < 4) line.add(0)
            val output = if (direction == "Sağ" || direction == "Aşağı") line.reversed() else line
            for (c in 0..3) {
                when (direction) {
                    "Sol", "Sağ" -> matrix[r][c] = output[c]
                    "Yukarı" -> matrix[c][r] = output[c]
                    else -> matrix[3 - c][r] = output[c]
                }
            }
        }
        for (i in 0 until 16) board[i] = matrix[i / 4][i % 4]
        if (board.toList() != before) spawn()
    }
    LaunchedEffect(Unit) { if (board.all { it == 0 }) reset() }
    Text("Puan: $score • Hedef: $targetTile", fontSize = 18.sp, fontWeight = FontWeight.Bold)
    if (board.any { it >= targetTile }) Text("Tebrikler! $targetTile hedefine ulaştın.", color = accent, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(12.dp))
    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp)).padding(7.dp)) {
        for (r in 0..3) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (c in 0..3) {
                    val value = board[r * 4 + c]
                    Box(
                        Modifier.weight(1f).aspectRatio(1f).background(
                            if (value == 0) MaterialTheme.colorScheme.background else accent.copy(alpha = (.18f + (value.coerceAtMost(1024) / 1024f) * .65f).coerceAtMost(.85f)),
                            RoundedCornerShape(8.dp)
                        ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (value != 0) Text(value.toString(), fontWeight = FontWeight.ExtraBold,
                            fontSize = when { value >= 16384 -> 11.sp; value >= 4096 -> 13.sp; value >= 1024 -> 16.sp; else -> 22.sp },
                            maxLines = 1, softWrap = false, overflow = TextOverflow.Clip)
                    }
                }
            }
            if (r != 3) Spacer(Modifier.height(6.dp))
        }
    }
    Spacer(Modifier.height(16.dp))
    listOf("Yukarı", "Sol", "Aşağı", "Sağ").chunked(2).forEach { row ->
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            row.forEach { direction ->
                OutlinedButton(onClick = { move(direction) }, enabled = board.none { it >= targetTile }, modifier = Modifier.weight(1f)) { Text(direction) }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
    OutlinedButton(onClick = { reset() }, modifier = Modifier.fillMaxWidth()) {
        Icon(Icons.Default.Refresh, null); Spacer(Modifier.width(6.dp)); Text("Yeniden başlat")
    }
    Text("Taşları birleştirerek 2048'e ulaş. Kontroller ekrandaki yön tuşlarıdır.",
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = .65f), fontSize = 12.sp)
}

@Composable
private fun TicTacToe(accent: Color) {
    val cells = remember { mutableStateListOf("", "", "", "", "", "", "", "", "") }
    var turn by remember { mutableStateOf("X") }
    var result by remember { mutableStateOf("") }
    fun checkWinner(): String {
        val lines = listOf(listOf(0,1,2),listOf(3,4,5),listOf(6,7,8),listOf(0,3,6),listOf(1,4,7),listOf(2,5,8),listOf(0,4,8),listOf(2,4,6))
        for (line in lines) if (cells[line[0]].isNotEmpty() && cells[line[0]] == cells[line[1]] && cells[line[1]] == cells[line[2]]) return cells[line[0]]
        return if (cells.all { it.isNotEmpty() }) "Berabere" else ""
    }
    Text("Sıra: $turn", fontSize = 18.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(14.dp))
    for (r in 0..2) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for (c in 0..2) {
                val index = r * 3 + c
                Box(
                    Modifier.weight(1f).aspectRatio(1f).background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
                        .clickable(enabled = cells[index].isEmpty() && result.isEmpty()) {
                            cells[index] = turn
                            result = checkWinner()
                            turn = if (turn == "X") "O" else "X"
                        },
                    contentAlignment = Alignment.Center
                ) { Text(cells[index], fontSize = 38.sp, fontWeight = FontWeight.Bold, color = accent) }
            }
        }
        if (r != 2) Spacer(Modifier.height(8.dp))
    }
    Spacer(Modifier.height(14.dp))
    if (result.isNotEmpty()) Text(if (result == "Berabere") "Oyun berabere!" else "$result kazandı!", fontSize = 20.sp, fontWeight = FontWeight.Bold)
    OutlinedButton(onClick = { for (i in cells.indices) cells[i] = ""; turn = "X"; result = "" }, modifier = Modifier.fillMaxWidth()) {
        Icon(Icons.Default.Refresh, null); Spacer(Modifier.width(6.dp)); Text("Yeni oyun")
    }
    Text("İki kişi aynı cihazda sırayla oynar.", color = MaterialTheme.colorScheme.onSurface.copy(alpha = .65f), fontSize = 12.sp)
}

@Composable
private fun StatsScreenPlaceholder(modifier: Modifier = Modifier) { PlayerStatsScreen(LogicMindStats(), onReset = {}, modifier = modifier) }
