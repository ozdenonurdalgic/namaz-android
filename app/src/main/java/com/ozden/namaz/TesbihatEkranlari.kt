package com.ozden.namaz

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ListAlt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private data class Tesbih(val arapca: String, val okunus: String, val meal: String)

private val tesbihler = listOf(
    Tesbih("سُبْحَانَ اللّٰهِ", "Sübhânallah", "Allah'ı tesbih ederim"),
    Tesbih("اَلْحَمْدُ لِلّٰهِ", "Elhamdülillâh", "Hamd Allah'adır"),
    Tesbih("اَللّٰهُ اَكْبَرُ", "Allâhü ekber", "Allah en büyüktür"),
)

/** Namaz tesbihatı: 33'erli sayaç ve serbest zikir sayacı. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TesbihatEkrani() {
    val a = LocalAyarlar.current
    val g = LocalGezgin.current
    val r = LocalRenk.current
    Sayfa("Tesbihat", eylemler = {
        IconButton(onClick = { g.git(Ekran.TesbihatRehberi) }) { Icon(Icons.AutoMirrored.Outlined.ListAlt, "Tesbihat sırası", tint = r.vurgu) }
    }) {
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            listOf("Tesbihat" to false, "Serbest" to true).forEachIndexed { i, (ad, serbest) ->
                SegmentedButton(
                    selected = a.serbestKip == serbest, onClick = { a.serbestKip = serbest },
                    shape = SegmentedButtonDefaults.itemShape(i, 2), icon = {},
                    colors = SegmentedButtonDefaults.colors(activeContainerColor = r.vurgu.copy(alpha = 0.2f)),
                ) { Text(ad, style = metinStili(14f)) }
            }
        }
        if (a.serbestKip) SerbestSayac() else NamazTesbihati()
    }
}

@Composable
private fun NamazTesbihati() {
    val a = LocalAyarlar.current
    val r = LocalRenk.current
    val his = LocalHapticFeedback.current
    val hedef = 33
    // 33'e ulaşınca kısa bir an dolu halkayı gösterip sıradakine geçer.
    LaunchedEffect(a.tesbihSayi) {
        if (a.tesbihSayi >= hedef) {
            delay(350)
            a.tesbihSira += 1
            a.tesbihSayi = 0
        }
    }
    Column(Modifier.fillMaxSize().padding(top = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(3) { i ->
                val op = when { i < a.tesbihSira -> 1f; i == a.tesbihSira -> 0.45f; else -> 0.15f }
                Box(Modifier.weight(1f).height(6.dp).background(r.vurgu.copy(alpha = op), RoundedCornerShape(50)))
            }
        }
        if (a.tesbihSira < 3) {
            val t = tesbihler[a.tesbihSira]
            Spacer(Modifier.weight(1f))
            SayacDugmesi(a.tesbihSayi, hedef, onClick = {
                if (a.tesbihSayi < hedef) {
                    a.tesbihSayi += 1
                    his.performHapticFeedback(if (a.tesbihSayi == hedef) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove)
                }
            }) {
                ArapcaYazi(t.arapca, 34f, ortala = true)
                Text(t.okunus, style = metinStili(18f, FontWeight.SemiBold), color = r.vurgu)
                Text(t.meal, style = metinStili(13f), color = r.ikincil)
            }
            Spacer(Modifier.weight(1f))
        } else {
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Icon(Icons.Filled.Verified, null, Modifier.size(54.dp), tint = r.vurgu)
                Text("Tesbihat tamam", style = metinStili(22f, FontWeight.Bold), color = r.yazi)
                Kart {
                    Text("Ardından okunur", style = metinStili(13f, FontWeight.SemiBold), color = r.ikincil)
                    val s = Veri.tesbihat.sonu
                    MetinBlogu(s.arapca, s.okunus, s.meal, arapcaBoyut = 24f)
                }
                Text("Sonra eller açılıp dua edilir.", style = metinStili(14f), color = r.ikincil)
            }
        }
        OutlinedButton(onClick = { a.tesbihSira = 0; a.tesbihSayi = 0 }, Modifier.padding(bottom = 12.dp)) {
            Icon(Icons.Filled.Refresh, null)
            Text(" Baştan başla", style = metinStili(15f, FontWeight.Medium))
        }
    }
}

@Composable
private fun SerbestSayac() {
    val a = LocalAyarlar.current
    val r = LocalRenk.current
    val his = LocalHapticFeedback.current
    var menu by remember { mutableStateOf(false) }
    var sifirSor by remember { mutableStateOf(false) }
    LaunchedEffect(a.serbestSayi, a.serbestHedef) {
        if (a.serbestHedef > 0 && a.serbestSayi >= a.serbestHedef) {
            delay(350)
            a.serbestTur += 1
            a.serbestSayi = 0
        }
    }
    Column(Modifier.fillMaxSize().padding(top = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box {
                Row(Modifier.clickable { menu = true }.padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.TrackChanges, null, tint = r.vurgu)
                    Text(
                        if (a.serbestHedef == 0) " Hedef: sınırsız" else " Hedef: ${a.serbestHedef}",
                        style = metinStili(15f, FontWeight.Medium), color = r.vurgu,
                    )
                }
                DropdownMenu(menu, { menu = false }) {
                    listOf(33, 99, 100, 500, 1000, 0).forEach { h ->
                        DropdownMenuItem(
                            text = { Text(if (h == 0) "Sınırsız" else "$h", style = metinStili(15f)) },
                            onClick = { a.serbestHedef = h; menu = false },
                        )
                    }
                }
            }
            Spacer(Modifier.weight(1f))
            if (a.serbestTur > 0) Text("${a.serbestTur} tur", style = metinStili(15f), color = r.ikincil)
        }
        Spacer(Modifier.weight(1f))
        SayacDugmesi(a.serbestSayi, a.serbestHedef, onClick = {
            if (a.serbestHedef == 0 || a.serbestSayi < a.serbestHedef) {
                a.serbestSayi += 1
                val bitti = a.serbestHedef > 0 && a.serbestSayi == a.serbestHedef
                his.performHapticFeedback(if (bitti) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove)
            }
        }) {
            Text("Dokun ve say", style = metinStili(15f), color = r.ikincil)
        }
        Spacer(Modifier.weight(1f))
        OutlinedButton(onClick = { sifirSor = true }, Modifier.padding(bottom = 12.dp)) {
            Icon(Icons.Filled.Refresh, null)
            Text(" Sıfırla", style = metinStili(15f, FontWeight.Medium))
        }
    }
    if (sifirSor) {
        AlertDialog(
            onDismissRequest = { sifirSor = false },
            title = { Text("Sayaç sıfırlansın mı?", style = metinStili(18f, FontWeight.SemiBold)) },
            confirmButton = { TextButton({ a.serbestSayi = 0; a.serbestTur = 0; sifirSor = false }) { Text("Sıfırla") } },
            dismissButton = { TextButton({ sifirSor = false }) { Text("Vazgeç") } },
        )
    }
}

/** Büyük dokunma alanlı, ilerleme halkalı sayaç. */
@Composable
private fun SayacDugmesi(sayi: Int, hedef: Int, onClick: () -> Unit, etiket: @Composable () -> Unit) {
    val r = LocalRenk.current
    val kaynak = remember { MutableInteractionSource() }
    val basili by kaynak.collectIsPressedAsState()
    val olcek by animateFloatAsState(if (basili) 0.97f else 1f, tween(100), label = "bas")
    val oran by animateFloatAsState(if (hedef > 0) sayi.toFloat() / hedef else 0f, tween(200), label = "halka")
    Box(
        Modifier
            .widthIn(max = 320.dp)
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .aspectRatio(1f)
            .scale(olcek)
            .background(r.kart, CircleShape)
            .clickable(kaynak, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val k = 14.dp.toPx()
            val tl = Offset(k / 2, k / 2)
            val bo = Size(size.width - k, size.height - k)
            drawArc(r.vurgu.copy(alpha = 0.15f), 0f, 360f, false, tl, bo, style = Stroke(k))
            if (hedef > 0) drawArc(r.vurgu, -90f, 360f * oran, false, tl, bo, style = Stroke(k, cap = StrokeCap.Round))
        }
        Column(
            Modifier.padding(36.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            etiket()
            AnimatedContent(sayi, label = "sayi") {
                Text("$it", fontSize = 64.sp, fontWeight = FontWeight.Bold, color = r.yazi, textAlign = TextAlign.Center)
            }
            if (hedef > 0) Text("/ $hedef", style = metinStili(15f), color = r.ikincil)
        }
    }
}

/** Farzdan sonra okunan tesbihatın sırası ve metinleri. */
@Composable
fun TesbihatRehberiEkrani() {
    val g = LocalGezgin.current
    val r = LocalRenk.current
    @Composable
    fun adim(no: Int, baslik: String, icerik: @Composable () -> Unit) = Kart {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(24.dp).background(r.vurgu.copy(alpha = 0.12f), CircleShape), contentAlignment = Alignment.Center) {
                Text("$no", style = metinStili(13f, FontWeight.Bold), color = r.vurgu)
            }
            Text(baslik, style = metinStili(15f, FontWeight.SemiBold), color = r.yazi)
        }
        icerik()
    }
    Sayfa("Tesbihat sırası", geri = g::geri) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            val t = Veri.tesbihat
            adim(1, "Farzdan sonra") { MetinBlogu(t.basi.arapca, t.basi.okunus, t.basi.meal, arapcaBoyut = 24f) }
            adim(2, "Varsa son sünnet kılınır, ardından Âyetel Kürsî (Bakara 2:255)") {
                MetinBlogu(t.ayetelkursi.arapca, t.ayetelkursi.okunus, t.ayetelkursi.meal, arapcaBoyut = 24f)
            }
            adim(3, "33'er kez") { tesbihler.forEach { MetinBlogu(it.arapca, it.okunus, it.meal, arapcaBoyut = 24f) } }
            adim(4, "Ardından") { MetinBlogu(t.sonu.arapca, t.sonu.okunus, t.sonu.meal, arapcaBoyut = 24f) }
            adim(5, "Eller açılıp dua edilir") {
                Text(
                    "Dua, “Sübhâne rabbike” âyetleriyle (Sâffât 37:180–182) bitirilip eller yüze sürülür.",
                    style = metinStili(15f), color = r.yazi,
                )
            }
        }
    }
}
