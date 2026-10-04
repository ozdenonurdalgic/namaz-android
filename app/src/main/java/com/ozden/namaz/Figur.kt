package com.ozden.namaz

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private val SU = Color(0xFF2E9BDB)

/**
 * Namaz duruşunu seccade üzerinde gösteren figür. Birden çok poz verilirse
 * (ör. selamda kıble–sağ–kıble–sol) aralarında sürekli gidip gelir.
 */
@Composable
fun Figur(
    pozlar: List<Poz>,
    modifier: Modifier = Modifier,
    onden: Boolean = false,
    kadin: Boolean = false,
    vurgu: Set<Bolge> = emptySet(),
) {
    val renk = LocalRenk.current
    var sira by remember { mutableIntStateOf(0) }
    LaunchedEffect(pozlar) {
        sira = 0
        if (pozlar.size < 2) return@LaunchedEffect
        while (true) {
            // Yana bakış daha uzun tutulur, kıbleye dönüş kısa.
            delay(if (pozlar[sira % pozlar.size].etiket == null) 1000 else 1800)
            sira++
        }
    }
    val hedef = pozlar[sira % pozlar.size]

    // Önceki duruştan yenisine yay (spring) ile geçiş.
    var baslangic by remember { mutableStateOf(hedef) }
    var bitis by remember { mutableStateOf(hedef) }
    val t = remember { Animatable(1f) }
    LaunchedEffect(hedef) {
        if (hedef == bitis) return@LaunchedEffect
        baslangic = baslangic.ara(bitis, t.value)
        bitis = hedef
        t.snapTo(0f)
        t.animateTo(1f, spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessLow))
    }
    val poz = baslangic.ara(bitis, t.value)

    Box(modifier.aspectRatio(1f), contentAlignment = Alignment.TopCenter) {
        Canvas(Modifier.fillMaxSize()) { Cizici(this, poz, onden, kadin, vurgu, renk).ciz() }
        hedef.etiket?.let {
            Text(
                it, style = metinStili(13f, FontWeight.SemiBold), color = renk.vurgu,
                modifier = Modifier
                    .background(renk.vurgu.copy(alpha = 0.12f), RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}

/** Bir hareketin figürü; erkek/kadın ve yandan/karşıdan ayarını kendisi okur. */
@Composable
fun HareketFiguru(poz: PozAdi, modifier: Modifier = Modifier) {
    val a = LocalAyarlar.current
    Figur(PozKutuphanesi.pozlar(poz, a.kadin, a.onden), modifier, a.onden, a.kadin)
}

/** Erkek/kadın ve yandan/karşıdan seçicisi. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FigurSecici(gorunusSec: Boolean = true) {
    val a = LocalAyarlar.current
    @Composable
    fun ikili(sol: String, sag: String, secili: Boolean, sec: (Boolean) -> Unit, modifier: Modifier) {
        SingleChoiceSegmentedButtonRow(modifier) {
            listOf(sol to false, sag to true).forEachIndexed { i, (ad, deger) ->
                SegmentedButton(
                    selected = secili == deger, onClick = { sec(deger) },
                    shape = SegmentedButtonDefaults.itemShape(i, 2),
                    colors = SegmentedButtonDefaults.colors(activeContainerColor = LocalRenk.current.vurgu.copy(alpha = 0.2f)),
                    icon = {},
                ) { Text(ad, style = metinStili(14f)) }
            }
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        ikili("Erkek", "Kadın", a.kadin, { a.kadin = it }, Modifier.weight(1f))
        if (gorunusSec) ikili("Yandan", "Karşıdan", a.onden, { a.onden = it }, Modifier.weight(1f))
    }
}

/** Figürü Canvas'a çizer. Yandan görünüşte uzak kol ve bacak soluk çizilir. iOS'taki Cizici'nin aynısı. */
private class Cizici(
    val d: DrawScope, val poz: Poz, val onden: Boolean, val kadin: Boolean,
    val vurgu: Set<Bolge>, val renk: Renkler,
) {
    private val o = min(d.size.width, d.size.height) / 100f
    private val ana = if (vurgu.isEmpty()) renk.vurgu else lerp(renk.vurgu, renk.kart, 0.7f)
    private val uzak = lerp(renk.vurgu, renk.kart, if (vurgu.isEmpty()) 0.5f else 0.82f)
    private val ortu = if (vurgu.isEmpty()) renk.ortu else lerp(renk.ortu, renk.kart, 0.7f)
    private val govdeK = if (kadin) 17f else 12f
    private val bacakK = if (kadin) 14f else 8.5f
    private val kolK = 6.5f
    private val r = 8 * o

    private fun m(q: Offset) = Offset(d.size.width / 2 + (q.x - 50) * o, d.size.height / 2 + (q.y - 50) * o)
    private fun m(e: Eklem) = m(poz[e])
    private fun ara(a: Eklem, b: Eklem, t: Float) = m(poz[a] + (poz[b] - poz[a]) * t)

    private fun cizgi(noktalar: List<Offset>, kalinlik: Float, renk: Color) {
        val yol = Path().apply {
            moveTo(noktalar[0].x, noktalar[0].y)
            if (noktalar.size == 1) lineTo(noktalar[0].x, noktalar[0].y)
            noktalar.drop(1).forEach { lineTo(it.x, it.y) }
        }
        d.drawPath(yol, renk, style = Stroke(kalinlik * o, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }

    private fun cizgiE(e: List<Eklem>, kalinlik: Float, renk: Color) = cizgi(e.map(::m), kalinlik, renk)
    private fun daire(merkez: Offset, yaricap: Float, renk: Color) = d.drawCircle(renk, yaricap, merkez)

    fun ciz() {
        if (vurgu.isEmpty()) {
            val z = m(Offset(50f, 97.5f))
            d.drawRoundRect(
                renk.vurgu.copy(alpha = 0.22f), Offset(z.x - 38 * o, z.y - 2 * o), Size(76 * o, 4 * o), CornerRadius(2 * o),
            )
        }
        if (onden) {
            bacak(true, ana); bacak(false, ana)
            govde(); bas()
            kol(true, ana, true); kol(false, ana, true)
        } else {
            kol(false, uzak, false)
            if (!kadin) bacak(false, uzak)
            govde(); bacak(true, ana); bas()
            kol(true, ana, true)
        }
        vurgulari()
        gozler()
    }

    private fun kol(a: Boolean, renk: Color, ayir: Boolean) {
        val e = if (a) listOf(Eklem.OMUZ_A, Eklem.DIRSEK_A, Eklem.EL_A) else listOf(Eklem.OMUZ_B, Eklem.DIRSEK_B, Eklem.EL_B)
        if (ayir) cizgiE(e, kolK + 4, this.renk.kart)
        cizgiE(e, kolK, renk)
        daire(m(e[2]), 3.2f * o, renk)
    }

    private fun bacak(a: Boolean, renk: Color) = cizgiE(
        if (a) listOf(Eklem.KALCA_A, Eklem.DIZ_A, Eklem.BILEK_A, Eklem.PARMAK_A)
        else listOf(Eklem.KALCA_B, Eklem.DIZ_B, Eklem.BILEK_B, Eklem.PARMAK_B),
        bacakK, renk,
    )

    private fun govde() {
        cizgiE(listOf(Eklem.OMUZ_A, Eklem.OMUZ_B), kolK + 2, ana)
        cizgiE(listOf(Eklem.KALCA_A, Eklem.KALCA_B), bacakK, ana)
        cizgiE(listOf(Eklem.BOYUN, Eklem.KALCA), govdeK, ana)
    }

    private val yonRad = Math.toRadians(poz.yon.toDouble())
    private val yuzGorunur = cos(yonRad) > -0.35 && poz.egim < 1.1f
    private val yuzMerkezi: Offset
        get() {
            val b = m(Eklem.BAS)
            return Offset(b.x + r * 0.5f * sin(yonRad).toFloat(), b.y + r * (0.05f + 0.25f * poz.egim))
        }

    /** Başörtüsünün içindeki yüz; profilde daralır ki tek büyük göz gibi görünmesin. */
    private fun yuzBoslugu(renk: Color, buyut: Float = 0f) {
        val g = r * (0.66f + buyut) * (0.42f + 0.58f * abs(cos(yonRad)).toFloat())
        val y = r * (0.7f + buyut)
        val c = yuzMerkezi
        d.drawOval(renk, Offset(c.x - g, c.y - y), Size(2 * g, 2 * y))
    }

    private fun bas() {
        val b = m(Eklem.BAS)
        if (kadin) {
            // Başörtüsü: baştan boyna inen yuvarlak uçlu kalın çizgi, içinde yüz.
            cizgiE(listOf(Eklem.BAS, Eklem.BOYUN), 17.5f, ortu)
            if (yuzGorunur) yuzBoslugu(renk.kart)
        } else {
            daire(b, r, ana)
            if (abs(sin(yonRad)) > 0.6 && cos(yonRad) > -0.6) {
                daire(Offset(b.x + r * 0.92f * sin(yonRad).toFloat(), b.y + r * (0.15f + 0.45f * poz.egim)), r * 0.26f, ana)
            }
        }
    }

    /** Gözler başın dönüşüne göre yerleşir: karşıdan iki, profilden bir, arkadan hiç. */
    private fun gozler() {
        if (poz.egim >= 1.1f) return
        val b = m(Eklem.BAS)
        val gozRengi = if (kadin) (if (Bolge.YUZ in vurgu) Color.White else renk.vurgu) else renk.kart
        for (fark in listOf(-32.0, 32.0)) {
            val a = Math.toRadians(poz.yon + fark)
            if (cos(a) <= 0.05) continue
            val x = b.x + r * (if (kadin) 0.64f else 0.78f) * sin(a).toFloat()
            val y = b.y + r * (-0.02f + 0.5f * poz.egim)
            daire(Offset(x, y), r * 0.14f, gozRengi)
        }
    }

    private fun vurgulari() {
        val b = m(Eklem.BAS)
        fun parlat(n: List<Offset>, k: Float) {
            cizgi(n, k + 5, SU.copy(alpha = 0.25f))
            cizgi(n, k, SU)
        }
        for (bolge in vurgu) when (bolge) {
            Bolge.ELLER -> for ((dr, e) in listOf(Eklem.DIRSEK_A to Eklem.EL_A, Eklem.DIRSEK_B to Eklem.EL_B)) {
                parlat(listOf(ara(dr, e, 0.65f), m(e)), kolK + 1)
                daire(m(e), 4.2f * o, SU)
            }
            Bolge.SAG_KOL, Bolge.SOL_KOL -> {
                val (s, dr, e) = if (bolge == Bolge.SAG_KOL) Triple(Eklem.OMUZ_A, Eklem.DIRSEK_A, Eklem.EL_A)
                else Triple(Eklem.OMUZ_B, Eklem.DIRSEK_B, Eklem.EL_B)
                parlat(listOf(ara(s, dr, 0.8f), m(dr), m(e)), kolK + 1.5f)
                daire(m(e), 4.2f * o, SU)
            }
            Bolge.SAG_AYAK, Bolge.SOL_AYAK -> {
                val (dz, bi, p) = if (bolge == Bolge.SAG_AYAK) Triple(Eklem.DIZ_A, Eklem.BILEK_A, Eklem.PARMAK_A)
                else Triple(Eklem.DIZ_B, Eklem.BILEK_B, Eklem.PARMAK_B)
                parlat(listOf(ara(dz, bi, 0.7f), m(bi), m(p)), 7f)
            }
            Bolge.YUZ -> if (kadin) yuzBoslugu(SU, 0.04f) else daire(b, r * 0.95f, SU)
            Bolge.AGIZ -> {
                val y = b.y + r * 0.5f
                parlat(listOf(Offset(yuzMerkezi.x - r * 0.3f, y), Offset(yuzMerkezi.x + r * 0.3f, y)), 2.2f)
            }
            Bolge.BURUN -> {
                val c = Offset(yuzMerkezi.x, b.y + r * 0.22f)
                daire(c, r * 0.45f, SU.copy(alpha = 0.3f))
                daire(c, r * 0.24f, SU)
            }
            Bolge.BAS -> {
                val yr = r * (if (kadin) 1.1f else 1f)
                d.drawArc(
                    SU, 200f, 140f, false, Offset(b.x - yr, b.y - yr), Size(2 * yr, 2 * yr),
                    style = Stroke(3.5f * o, cap = StrokeCap.Round),
                )
            }
            Bolge.KULAK_BOYUN -> {
                val k = r * (if (kadin) 1.1f else 1f)
                daire(Offset(b.x - k, b.y + r * 0.1f), r * 0.3f, SU)
                daire(Offset(b.x + k, b.y + r * 0.1f), r * 0.3f, SU)
                parlat(listOf(ara(Eklem.BAS, Eklem.BOYUN, 0.75f), m(Eklem.BOYUN)), 5f)
            }
        }
    }
}
