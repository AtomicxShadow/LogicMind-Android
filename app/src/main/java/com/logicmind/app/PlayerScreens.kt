package com.logicmind.app

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val settingThemeOptions = listOf("Sistem", "Koyu", "Açık", "Mor Gece", "Zümrüt", "Kehribar", "Özel Açık", "Özel Koyu")

@Composable
internal fun PlayerSettingsScreen(
    themeName: String,
    onTheme: (String) -> Unit,
    customLightHue: Float,
    onCustomLightHue: (Float) -> Unit,
    customDarkHue: Float,
    onCustomDarkHue: (Float) -> Unit,
    animationsEnabled: Boolean,
    onAnimationsEnabled: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)) {
        Text("Ayarlar", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Görünüm, renkler ve oyun deneyimi", color = MaterialTheme.colorScheme.onSurface.copy(alpha=.62f), fontSize=13.sp)
        Spacer(Modifier.height(20.dp))
        Text("TEMA", color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold,fontSize=11.sp,letterSpacing=1.5.sp)
        Spacer(Modifier.height(8.dp))
        settingThemeOptions.forEach { name ->
            val swatch = when(name) {
                "Açık" -> Color(0xFF6750A4)
                "Koyu" -> Color(0xFF9AA4B2)
                "Zümrüt" -> Color(0xFF54C7A3)
                "Kehribar" -> Color(0xFFE4AD55)
                "Sistem" -> Color(0xFF8D83A8)
                "Özel Açık" -> Color.hsv(customLightHue, .72f, .78f)
                "Özel Koyu" -> Color.hsv(customDarkHue, .68f, .95f)
                else -> Color(0xFFAD96FF)
            }
            val selected = themeName == name
            val borderColor by animateColorAsState(if(selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha=.15f), tween(180), label="theme-border")
            Row(
                Modifier.fillMaxWidth().padding(vertical=3.dp)
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(13.dp))
                    .clickable { onTheme(name) }
                    .padding(horizontal=12.dp, vertical=10.dp),
                verticalAlignment=Alignment.CenterVertically
            ) {
                Box(Modifier.size(34.dp).clip(CircleShape).background(swatch))
                Spacer(Modifier.width(11.dp))
                Column(Modifier.weight(1f)) {
                    Text(name,fontWeight=if(selected) FontWeight.Bold else FontWeight.Medium,fontSize=14.sp)
                    if(name=="Özel Açık") Text("Açık arka plan • kişisel vurgu rengi",fontSize=10.sp,color=MaterialTheme.colorScheme.onSurface.copy(alpha=.55f),maxLines=1,overflow=TextOverflow.Ellipsis)
                    if(name=="Özel Koyu") Text("Koyu arka plan • kişisel vurgu rengi",fontSize=10.sp,color=MaterialTheme.colorScheme.onSurface.copy(alpha=.55f),maxLines=1,overflow=TextOverflow.Ellipsis)
                }
                Box(Modifier.size(30.dp).clip(CircleShape).background(borderColor.copy(alpha=.16f)),contentAlignment=Alignment.Center) {
                    if(selected) Icon(Icons.Default.Check,null,tint=MaterialTheme.colorScheme.primary,modifier=Modifier.size(18.dp))
                }
            }
        }
        if(themeName=="Özel Açık") {
            Spacer(Modifier.height(12.dp))
            Text("ÖZEL AÇIK TEMA RENGİ",fontWeight=FontWeight.Bold,fontSize=11.sp,color=MaterialTheme.colorScheme.primary)
            Text("Renk tonunu kaydırarak seç.",fontSize=12.sp,color=MaterialTheme.colorScheme.onSurface.copy(alpha=.65f))
            Slider(value=customLightHue,onValueChange=onCustomLightHue,valueRange=0f..360f)
            Row(verticalAlignment=Alignment.CenterVertically) {
                Box(Modifier.size(30.dp).clip(CircleShape).background(Color.hsv(customLightHue,.72f,.78f)))
                Spacer(Modifier.width(8.dp))
                Text("Ton: ${customLightHue.toInt()}°",fontSize=12.sp)
            }
        }
        if(themeName=="Özel Koyu") {
            Spacer(Modifier.height(12.dp))
            Text("ÖZEL KOYU TEMA RENGİ",fontWeight=FontWeight.Bold,fontSize=11.sp,color=MaterialTheme.colorScheme.primary)
            Text("Koyu temanın vurgu rengini belirle.",fontSize=12.sp,color=MaterialTheme.colorScheme.onSurface.copy(alpha=.65f))
            Slider(value=customDarkHue,onValueChange=onCustomDarkHue,valueRange=0f..360f)
            Row(verticalAlignment=Alignment.CenterVertically) {
                Box(Modifier.size(30.dp).clip(CircleShape).background(Color.hsv(customDarkHue,.68f,.95f)))
                Spacer(Modifier.width(8.dp))
                Text("Ton: ${customDarkHue.toInt()}°",fontSize=12.sp)
            }
        }
        Spacer(Modifier.height(22.dp))
        Text("OYUN DENEYİMİ",color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold,fontSize=11.sp,letterSpacing=1.5.sp)
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp)).padding(12.dp),
            verticalAlignment=Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text("Geçiş ve buton animasyonları",fontWeight=FontWeight.SemiBold,fontSize=14.sp)
                Text("Ekran ve kart hareketlerini aç/kapat.",fontSize=11.sp,color=MaterialTheme.colorScheme.onSurface.copy(alpha=.6f))
            }
            Switch(checked=animationsEnabled,onCheckedChange=onAnimationsEnabled)
        }
        Spacer(Modifier.height(22.dp))
        Text("UYGULAMA",color=MaterialTheme.colorScheme.primary,fontWeight=FontWeight.Bold,fontSize=11.sp,letterSpacing=1.5.sp)
        Spacer(Modifier.height(8.dp))
        Text("LogicMind • 0.4.0",fontWeight=FontWeight.SemiBold)
        Text("Tamamen çevrimdışı • Tercihler bu cihazda saklanır.",fontSize=12.sp,color=MaterialTheme.colorScheme.onSurface.copy(alpha=.6f))
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
internal fun PlayerStatsScreen(
    stats: LogicMindStats,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    var askReset by remember { mutableStateOf(false) }
    val tier = when {
        stats.rating < 850 -> "Yeni Başlayan"
        stats.rating < 1000 -> "Gelişen"
        stats.rating < 1150 -> "Orta"
        stats.rating < 1350 -> "İleri"
        stats.rating < 1550 -> "Uzman"
        else -> "Usta"
    }
    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp)) {
        Text("İstatistikler",fontSize=28.sp,fontWeight=FontWeight.Bold)
        Text("Performansına göre güncellenen kişisel derecelendirme",fontSize=12.sp,color=MaterialTheme.colorScheme.onSurface.copy(alpha=.62f))
        Spacer(Modifier.height(16.dp))
        Card(colors=CardDefaults.cardColors(containerColor=MaterialTheme.colorScheme.primaryContainer),shape=RoundedCornerShape(20.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp)) {
                Text("IQ ENDEKSİ",fontSize=11.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=1.8.sp,color=MaterialTheme.colorScheme.onPrimaryContainer)
                Row(verticalAlignment=Alignment.Bottom) {
                    Text(stats.iqIndex.toString(),fontSize=48.sp,fontWeight=FontWeight.ExtraBold,color=MaterialTheme.colorScheme.onPrimaryContainer)
                    Spacer(Modifier.width(10.dp))
                    Text(" / 160",fontSize=14.sp,color=MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha=.7f),modifier=Modifier.padding(bottom=8.dp))
                }
                Text("Elo seviyesi: ${stats.rating} • ${tier}",fontSize=13.sp,fontWeight=FontWeight.SemiBold,color=MaterialTheme.colorScheme.onPrimaryContainer)
                Spacer(Modifier.height(6.dp))
                Text("Bu, oyun performansından türetilen bir zihin puanıdır; klinik veya standart IQ testi sonucu değildir.",
                    fontSize=10.sp,color=MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha=.75f))
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            StatTile("Oyun",stats.gamesPlayed.toString(),Modifier.weight(1f))
            StatTile("Galibiyet",stats.wins.toString(),Modifier.weight(1f))
            StatTile("Başarı",stats.winRate.toString()+"%",Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            StatTile("Beraberlik",stats.draws.toString(),Modifier.weight(1f))
            StatTile("Mağlubiyet",stats.losses.toString(),Modifier.weight(1f))
            StatTile("En iyi seri",stats.bestStreak.toString(),Modifier.weight(1f))
        }
        Spacer(Modifier.height(20.dp))
        Text("KATEGORİ ELO PUANLARI",fontSize=11.sp,fontWeight=FontWeight.Bold,letterSpacing=1.3.sp,color=MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(8.dp))
        val categories = listOf("Mantık","Sayısal","Sözel","Hafıza","Strateji","Uzamsal")
        categories.forEach { category ->
            val rating = stats.categoryRatings[category] ?: 1000
            Row(
                Modifier.fillMaxWidth().padding(vertical=3.dp).background(MaterialTheme.colorScheme.surface,RoundedCornerShape(12.dp)).padding(12.dp),
                verticalAlignment=Alignment.CenterVertically
            ) {
                Text(category,Modifier.weight(1f),fontSize=13.sp,fontWeight=FontWeight.Medium)
                Text(rating.toString(),fontSize=15.sp,fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.primary)
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("SON OYUNLAR",fontSize=11.sp,fontWeight=FontWeight.Bold,letterSpacing=1.3.sp,color=MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(8.dp))
        if(stats.recentGames.isEmpty()) {
            Text("Henüz sonuç kaydedilmedi. Bir oyunu bitirip sonucunu kaydettiğinde burada görünecek.",
                color=MaterialTheme.colorScheme.onSurface.copy(alpha=.65f),fontSize=12.sp)
        } else {
            stats.recentGames.forEach { item ->
                val resultLabel=when(item.result){"win"->"Galibiyet";"loss"->"Mağlubiyet";else->"Beraberlik"}
                val changeText=if(item.ratingChange>=0)"+${item.ratingChange}" else item.ratingChange.toString()
                val date=SimpleDateFormat("dd.MM  HH:mm",Locale("tr","TR")).format(Date(item.playedAt))
                Row(
                    Modifier.fillMaxWidth().padding(vertical=3.dp).background(MaterialTheme.colorScheme.surface,RoundedCornerShape(12.dp)).padding(11.dp),
                    verticalAlignment=Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(item.gameName,fontWeight=FontWeight.SemiBold,fontSize=13.sp,maxLines=1,overflow=TextOverflow.Ellipsis)
                        Text("$resultLabel • ${item.category} • $date",fontSize=10.sp,color=MaterialTheme.colorScheme.onSurface.copy(alpha=.58f),maxLines=1,overflow=TextOverflow.Ellipsis)
                    }
                    Text(changeText,fontWeight=FontWeight.Bold,color=if(item.ratingChange>=0)Color(0xFF37A779) else Color(0xFFE06B6B),fontSize=13.sp)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick={askReset=true},modifier=Modifier.fillMaxWidth()) { Text("İstatistikleri sıfırla") }
        Spacer(Modifier.height(18.dp))
    }
    if(askReset) AlertDialog(
        onDismissRequest={askReset=false},
        title={Text("İstatistikleri sıfırla?")},
        text={Text("IQ endeksi, Elo puanları ve oyun geçmişi bu cihazdan silinecek.")},
        confirmButton={TextButton(onClick={askReset=false;onReset()}){Text("Sıfırla",color=MaterialTheme.colorScheme.error)}},
        dismissButton={TextButton(onClick={askReset=false}){Text("Vazgeç")}}
    )
}

@Composable
private fun StatTile(label:String,value:String,modifier:Modifier=Modifier) {
    Column(modifier.background(MaterialTheme.colorScheme.surface,RoundedCornerShape(13.dp)).padding(11.dp)) {
        Text(value,fontWeight=FontWeight.ExtraBold,fontSize=21.sp,color=MaterialTheme.colorScheme.primary)
        Text(label,fontSize=10.sp,color=MaterialTheme.colorScheme.onSurface.copy(alpha=.6f),maxLines=1,overflow=TextOverflow.Ellipsis)
    }
}
