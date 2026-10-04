package com.ozden.namaz

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private val SU_RENGI = Color(0xFF2E9BDB)

/** Namaz sekmesi: abdest, adım adım kılınış, hareketler ve vakitler. */
@Composable
fun NamazEkrani() {
    val g = LocalGezgin.current
    val r = LocalRenk.current
    Sayfa("Namaz") {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            GirisKarti("Abdest", "Namazdan önce abdest nasıl alınır, adım adım.", { g.git(Ekran.Abdest) }) {
                Icon(Icons.Filled.WaterDrop, null, Modifier.size(40.dp), tint = SU_RENGI)
            }
            GirisKarti("Adım adım namaz", "İki rekâtlı bir namazı baştan sona, hareket hareket öğren.", { g.git(Ekran.AdimAdim) }) {
                HareketFiguru(PozAdi.TEKBIR, Modifier.size(84.dp))
            }
            BolumBasligi("Hareketler")
            FigurSecici()
            Sabit.hareketler.chunked(2).forEach { ikili ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ikili.forEach { h -> HareketHucresi(h, Modifier.weight(1f)) { g.git(Ekran.HareketDetay(h.id)) } }
                    if (ikili.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            BolumBasligi("Vakitler ve rekâtlar")
            VakitTablosu()
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun GirisKarti(baslik: String, alt: String, onClick: () -> Unit, gorsel: @Composable () -> Unit) {
    val r = LocalRenk.current
    Kart(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(Modifier.size(84.dp, 70.dp), contentAlignment = Alignment.Center) { gorsel() }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(baslik, style = metinStili(20f, FontWeight.Bold), color = r.yazi)
                Text(alt, style = metinStili(14f), color = r.ikincil)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = r.vurgu)
        }
    }
}

@Composable
private fun HareketHucresi(h: Hareket, modifier: Modifier, onClick: () -> Unit) {
    val r = LocalRenk.current
    Column(
        modifier
            .background(r.kart, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        HareketFiguru(h.poz, Modifier.height(96.dp))
        Text(h.ad, style = metinStili(15f, FontWeight.SemiBold), color = r.yazi)
        Text(h.ozet, style = metinStili(12f), color = r.ikincil, textAlign = TextAlign.Center, minLines = 2)
    }
}

/** Bir hareketin büyük figürü, açıklaması ve okunanları. */
@Composable
fun HareketDetayEkrani(h: Hareket) {
    val g = LocalGezgin.current
    val r = LocalRenk.current
    Sayfa(h.ad, geri = g::geri) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Kart {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    HareketFiguru(h.poz, Modifier.widthIn(max = 240.dp))
                }
                FigurSecici()
                if (h.id == "selam") Ipucu(Icons.Outlined.SwapHoriz, "Baş önce sağa, sonra sola çevrilir; gözler omuza bakar", r.vurgu)
            }
            Kart {
                h.aciklama.forEach { satir ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.padding(top = 8.dp).size(6.dp).background(r.vurgu, CircleShape))
                        Text(satir, style = metinStili(16f), color = r.yazi)
                    }
                }
            }
            if (h.dualar.isNotEmpty() || h.sureler.isNotEmpty()) {
                BolumBasligi("Okunanlar")
                h.dualar.mapNotNull(Veri::dua).forEach { DuaKarti(it) }
                h.sureler.mapNotNull(Veri::sure).forEach { s ->
                    Satir(s.ad, "${s.anlam} · ${s.ayetler.size} âyet · ${s.yer}", { g.git(Ekran.SureDetay(s.no)) }, numara = s.no)
                }
            }
        }
    }
}

@Composable
private fun Ipucu(simge: ImageVector, metin: String, renk: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(simge, null, Modifier.size(18.dp), tint = renk)
        Text(metin, style = metinStili(14f), color = renk)
    }
}

/**
 * Adım adım ekranların ortak iskeleti: ilerleme çubuğu, görsel, kart ve geri/ileri düğmeleri.
 * Yatay kaydırma da adım değiştirir.
 */
@Composable
private fun AdimSayfasi(
    baslik: String, sayi: Int, sira: Int, degistir: (Int) -> Unit,
    eylemler: @Composable () -> Unit = {},
    gorsel: @Composable () -> Unit, kart: @Composable () -> Unit,
) {
    val g = LocalGezgin.current
    val r = LocalRenk.current
    val his = LocalHapticFeedback.current
    fun git(fark: Int) {
        val yeni = sira + fark
        if (yeni in 0 until sayi) { degistir(yeni); his.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
    }
    Sayfa(baslik, geri = g::geri, eylemler = { eylemler() }) {
        Column(
            Modifier
                .fillMaxSize()
                .pointerInput(sira) {
                    var toplam = 0f
                    detectHorizontalDragGestures(
                        onDragStart = { toplam = 0f },
                        onDragEnd = { if (toplam < -80) git(1) else if (toplam > 80) git(-1) },
                    ) { _, d -> toplam += d }
                }
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            LinearProgressIndicator(
                progress = { (sira + 1f) / sayi }, modifier = Modifier.fillMaxWidth(),
                color = r.vurgu, trackColor = r.vurgu.copy(alpha = 0.15f),
            )
            Text("${sira + 1} / $sayi", style = metinStili(13f), color = r.ikincil)
            gorsel()
            AnimatedContent(sira, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "adim") { _ -> kart() }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { git(-1) }, enabled = sira > 0, modifier = Modifier.weight(1f)) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, null)
                    Text("Geri", style = metinStili(16f, FontWeight.SemiBold))
                }
                val son = sira == sayi - 1
                Button(onClick = { if (son) degistir(0) else git(1) }, modifier = Modifier.weight(1f)) {
                    Text(if (son) "Baştan" else "İleri", style = metinStili(16f, FontWeight.SemiBold))
                    Icon(if (son) Icons.Filled.Refresh else Icons.AutoMirrored.Filled.KeyboardArrowRight, null)
                }
            }
        }
    }
}

/** İki rekâtlı namazı sayfa sayfa gösterir; figür adımlar arasında hareket eder. */
@Composable
fun AdimAdimEkrani() {
    val g = LocalGezgin.current
    val r = LocalRenk.current
    var sira by rememberSaveable { mutableIntStateOf(0) }
    val adim = Sabit.adimlar[sira]
    AdimSayfasi("Adım adım", Sabit.adimlar.size, sira, { sira = it }, gorsel = {
        HareketFiguru(adim.poz, Modifier.widthIn(max = 280.dp))
        FigurSecici()
    }) {
        Kart {
            Text(adim.baslik, style = metinStili(22f, FontWeight.Bold), color = r.yazi)
            Text(adim.metin, style = metinStili(17f), color = r.yazi)
            adim.hareket?.let { id ->
                Text(
                    "Ayrıntı ve okunanlar ›", style = metinStili(15f, FontWeight.SemiBold), color = r.vurgu,
                    modifier = Modifier.clickable { g.git(Ekran.HareketDetay(id)) },
                )
            }
        }
    }
}

/** Abdesti sayfa sayfa gösterir; yıkanan yer figürde su rengiyle vurgulanır. */
@Composable
fun AbdestEkrani() {
    val g = LocalGezgin.current
    val r = LocalRenk.current
    val a = LocalAyarlar.current
    var sira by rememberSaveable { mutableIntStateOf(0) }
    val adim = Sabit.abdestAdimlari[sira]
    AdimSayfasi(
        "Abdest", Sabit.abdestAdimlari.size, sira, { sira = it },
        eylemler = { IconButton(onClick = { g.git(Ekran.AbdestBilgi) }) { Icon(Icons.Outlined.Info, "Farzlar ve bozan şeyler", tint = r.vurgu) } },
        gorsel = {
            Box(Modifier.widthIn(max = 260.dp), contentAlignment = Alignment.TopEnd) {
                Figur(PozKutuphanesi.pozlar(PozAdi.ABDEST, a.kadin, true), onden = true, kadin = a.kadin, vurgu = adim.bolgeler)
                adim.kez?.let {
                    Row(
                        Modifier.background(SU_RENGI, RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Filled.WaterDrop, null, Modifier.size(16.dp), tint = Color.White)
                        Text("$it kez", style = metinStili(15f, FontWeight.Bold), color = Color.White)
                    }
                }
            }
            FigurSecici(gorunusSec = false)
        },
    ) {
        Kart {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(adim.baslik, style = metinStili(22f, FontWeight.Bold), color = r.yazi)
                if (adim.farz) {
                    Text(
                        "FARZ", style = metinStili(11f, FontWeight.ExtraBold), color = r.vurgu,
                        modifier = Modifier.border(1.5.dp, r.vurgu, RoundedCornerShape(50)).padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
            Text(adim.metin, style = metinStili(17f), color = r.yazi)
        }
    }
}

/** Abdestin farzları ve abdesti bozan başlıca şeyler. */
@Composable
fun AbdestBilgiEkrani() {
    val g = LocalGezgin.current
    val r = LocalRenk.current
    @Composable
    fun liste(baslik: String, maddeler: List<String>, simge: ImageVector) = Kart {
        Text(baslik, style = metinStili(18f, FontWeight.Bold), color = r.yazi)
        maddeler.forEach { m ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(simge, null, Modifier.size(20.dp), tint = r.vurgu)
                Text(m, style = metinStili(15f), color = r.yazi)
            }
        }
    }
    Sayfa("Abdest bilgisi", geri = g::geri) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            liste("Abdestin farzları", Sabit.farzlar, Icons.Filled.CheckCircle)
            liste("Abdesti bozan başlıca şeyler", Sabit.bozanlar, Icons.Outlined.Cancel)
            Text(
                "Farzlardan biri eksik kalırsa abdest olmaz. Diğer adımlar sünnettir; onları da yapmak abdesti tamamlar.",
                style = metinStili(13f), color = r.ikincil, modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VakitTablosu() {
    val r = LocalRenk.current
    Kart {
        Sabit.vakitler.forEachIndexed { i, v ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(v.ad, style = metinStili(17f, FontWeight.Bold), color = r.yazi, modifier = Modifier.weight(1f))
                Text("${v.toplam} rekât", style = metinStili(13f, FontWeight.SemiBold), color = r.vurgu)
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                v.bolumler.forEach { (ad, rekat) ->
                    Text(
                        "$ad $rekat", style = metinStili(13f, FontWeight.Medium), color = r.yazi,
                        modifier = Modifier
                            .background(r.vurgu.copy(alpha = if (ad == "Farz") 0.25f else 0.1f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }
            if (i < Sabit.vakitler.lastIndex) Box(Modifier.fillMaxWidth().height(1.dp).background(r.ikincil.copy(alpha = 0.2f)))
        }
    }
    Kart {
        Sabit.vakitNotlari.forEach { Ipucu(Icons.Outlined.Lightbulb, it, r.ikincil) }
    }
}
