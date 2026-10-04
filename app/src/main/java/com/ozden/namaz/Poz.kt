package com.ozden.namaz

import androidx.compose.ui.geometry.Offset

/**
 * Figürün iskeleti. Noktalar 100×100'lük kutuda, y aşağı doğru; zemin y≈95.
 *
 * A tarafı kişinin sağıdır: yandan görünüşte (yüz sağa, kıbleye) izleyiciye yakın taraf,
 * karşıdan görünüşte ekranın solu. [yon] başın dönüşüdür (derece): 0 izleyiciye bakar,
 * 90 ekranın sağına, -90 soluna, 180 arkasını döner. [egim] başın öne eğilmesidir (0…1.2).
 * iOS'taki Poz.swift ile birebir aynı sayılar.
 */
data class Poz(val p: List<Offset>, val yon: Float, val egim: Float, val etiket: String? = null) {
    operator fun get(e: Eklem) = p[e.ordinal]

    fun etiketli(e: String) = copy(etiket = e)

    /** this'ten hedefe t oranında ara poz. */
    fun ara(hedef: Poz, t: Float) = Poz(
        p.zip(hedef.p) { a, b -> a + (b - a) * t },
        yon + (hedef.yon - yon) * t,
        egim + (hedef.egim - egim) * t,
        hedef.etiket,
    )
}

enum class Eklem {
    BAS, BOYUN, KALCA,
    OMUZ_A, DIRSEK_A, EL_A, KALCA_A, DIZ_A, BILEK_A, PARMAK_A,
    OMUZ_B, DIRSEK_B, EL_B, KALCA_B, DIZ_B, BILEK_B, PARMAK_B,
}

/** Bir tarafın kol ve bacak noktaları. */
data class Taraf(
    val omuz: Offset, val dirsek: Offset, val el: Offset,
    val kalca: Offset, val diz: Offset, val bilek: Offset, val parmak: Offset,
) {
    fun kaydir(dx: Float, dy: Float = 0f): Taraf {
        val k = { q: Offset -> Offset(q.x + dx, q.y + dy) }
        return Taraf(k(omuz), k(dirsek), k(el), k(kalca), k(diz), k(bilek), k(parmak))
    }

    val aynali: Taraf
        get() {
            val a = { q: Offset -> Offset(100 - q.x, q.y) }
            return Taraf(a(omuz), a(dirsek), a(el), a(kalca), a(diz), a(bilek), a(parmak))
        }

    val noktalar get() = listOf(omuz, dirsek, el, kalca, diz, bilek, parmak)
}

enum class PozAdi { AYAKTA, TEKBIR, KIYAM, RUKU, SECDE, OTURUS, SELAM, ABDEST }

private fun n(x: Number, y: Number) = Offset(x.toFloat(), y.toFloat())
private fun t(omuz: Offset, dirsek: Offset, el: Offset, kalca: Offset, diz: Offset, bilek: Offset, parmak: Offset) =
    Taraf(omuz, dirsek, el, kalca, diz, bilek, parmak)

private fun poz(bas: Offset, boyun: Offset, kalca: Offset, a: Taraf, b: Taraf, yon: Number, egim: Number) =
    Poz(listOf(bas, boyun, kalca) + a.noktalar + b.noktalar, yon.toFloat(), egim.toFloat())

/** Yandan: uzak taraf verilmezse yakın tarafın biraz gerisine konur. */
private fun yan(bas: Offset, boyun: Offset, kalca: Offset, a: Taraf, uzak: Taraf? = null, yon: Number = 90, egim: Number = 0) =
    poz(bas, boyun, kalca, a, uzak ?: a.kaydir(-2.5f, -0.5f), yon, egim)

/** Karşıdan: B tarafı verilmezse A'nın aynası olur. */
private fun on(bas: Offset, boyun: Offset, kalca: Offset, a: Taraf, b: Taraf? = null, yon: Number = 0, egim: Number = 0) =
    poz(bas, boyun, kalca, a, b ?: a.aynali, yon, egim)

/** Bütün duruşlar: erkek/kadın × yandan/karşıdan. Selam dört pozluk bir döngüdür. */
object PozKutuphanesi {
    fun pozlar(ad: PozAdi, kadin: Boolean, onden: Boolean): List<Poz> = when {
        !onden && !kadin -> yanErkek(ad)
        !onden -> yanKadin(ad)
        !kadin -> onErkek(ad)
        else -> onKadin(ad)
    }

    /** Selam döngüsü: kıble → sağ → kıble → sol. Baş her seferinde önden geçer. */
    private fun selam(oturus: (Number) -> Poz, kible: Number, sag: Number, sol: Number) =
        listOf(oturus(kible), oturus(sag).etiketli("Sağa selam"), oturus(kible), oturus(sol).etiketli("Sola selam"))

    // Yandan

    private val ayakYan = t(n(50, 25), n(51, 40), n(52, 53), n(50, 56), n(50, 75), n(50, 92), n(58, 93))
    private fun ayaktaYan(dirsek: Offset, el: Offset, uzak: Pair<Offset, Offset>? = null): Poz {
        val a = ayakYan.copy(dirsek = dirsek, el = el)
        var b = a.kaydir(-2.5f, -0.5f)
        if (uzak != null) b = b.copy(dirsek = uzak.first, el = uzak.second)
        return yan(n(50, 13), n(50, 21), n(50, 55), a, uzak = b)
    }

    private fun yanErkek(ad: PozAdi): List<Poz> = when (ad) {
        PozAdi.AYAKTA, PozAdi.ABDEST -> listOf(ayaktaYan(n(51, 40), n(52, 53)))
        PozAdi.TEKBIR -> listOf(ayaktaYan(n(56, 31), n(49, 16)))
        PozAdi.KIYAM -> listOf(ayaktaYan(n(54, 39), n(57, 50), uzak = n(52, 39) to n(56, 49)))
        PozAdi.RUKU -> listOf(yan(n(84, 55), n(78, 54), n(44, 55),
            t(n(74, 54), n(62, 63), n(50, 70), n(44, 56), n(46, 74), n(46, 92), n(54, 93)), egim = 0.8))
        PozAdi.SECDE -> listOf(yan(n(67, 88), n(60, 88), n(32, 74),
            t(n(56, 85), n(59, 91), n(63, 95), n(32, 75), n(38, 94), n(20, 93), n(15, 94)), egim = 1))
        PozAdi.OTURUS -> listOf(oturusErkekYan(90))
        PozAdi.SELAM -> selam(::oturusErkekYan, kible = 90, sag = 0, sol = 180)
    }

    /** Sol ayak yatık, üstüne oturulur; sağ ayak dik, parmaklar kıbleye. */
    private fun oturusErkekYan(yon: Number) = yan(n(45, 43), n(44, 51), n(42, 85),
        t(n(44, 55), n(48, 70), n(57, 86), n(42, 86), n(60, 93), n(41, 88), n(43, 95)),
        uzak = t(n(42, 55), n(46, 70), n(55, 86), n(40, 86), n(58, 93), n(43, 94), n(35, 95)),
        yon = yon)

    private fun yanKadin(ad: PozAdi): List<Poz> = when (ad) {
        PozAdi.AYAKTA, PozAdi.ABDEST -> listOf(ayaktaYan(n(51, 40), n(52, 53)))
        PozAdi.TEKBIR -> listOf(ayaktaYan(n(57, 37), n(57, 26)))
        PozAdi.KIYAM -> listOf(ayaktaYan(n(52, 42), n(56, 33), uzak = n(50, 42) to n(55, 34)))
        PozAdi.RUKU -> listOf(yan(n(80, 49), n(75, 50), n(46, 55),
            t(n(72, 51), n(61, 60), n(51, 69), n(46, 56), n(48, 74), n(48, 92), n(56, 93)), egim = 0.7))
        PozAdi.SECDE -> listOf(yan(n(64, 89), n(57, 89), n(30, 81),
            t(n(53, 88), n(55, 94), n(61, 95), n(30, 82), n(37, 94), n(20, 93), n(15, 94)), egim = 1))
        PozAdi.OTURUS -> listOf(oturusKadinYan(90))
        PozAdi.SELAM -> selam(::oturusKadinYan, kible = 90, sag = 0, sol = 180)
    }

    /** Ayaklar sağ yana çıkarılıp yere oturulur. */
    private fun oturusKadinYan(yon: Number) = yan(n(46, 48), n(45, 56), n(44, 88),
        t(n(45, 60), n(48, 75), n(57, 88), n(44, 89), n(62, 93), n(46, 95), n(39, 95)),
        yon = yon)

    // Karşıdan

    private val ayakOn = t(n(41, 25), n(39, 40), n(39, 54), n(44, 56), n(44, 75), n(44, 92), n(41, 95))
    private fun ayaktaOn(dirsek: Offset, el: Offset) =
        on(n(50, 13), n(50, 21), n(50, 55), ayakOn.copy(dirsek = dirsek, el = el))

    private fun onErkek(ad: PozAdi): List<Poz> = when (ad) {
        PozAdi.AYAKTA -> listOf(ayaktaOn(n(39, 40), n(39, 54)))
        PozAdi.ABDEST -> listOf(ayaktaOn(n(35, 39), n(30, 52)))
        PozAdi.TEKBIR -> listOf(ayaktaOn(n(31, 31), n(37, 14)))
        PozAdi.KIYAM -> listOf(ayaktaOn(n(39, 41), n(47, 51)))
        PozAdi.RUKU -> listOf(on(n(50, 57), n(50, 51), n(50, 45),
            t(n(39, 50), n(38, 62), n(43, 73), n(45, 50), n(44, 74), n(44, 92), n(41, 95)), egim = 1.15))
        PozAdi.SECDE -> listOf(on(n(50, 87), n(50, 81), n(50, 62),
            t(n(40, 79), n(30, 87), n(35, 95), n(45, 63), n(44, 82), n(45, 86), n(45, 88)), egim = 1.2))
        PozAdi.OTURUS -> listOf(oturusErkekOn(0))
        PozAdi.SELAM -> selam(::oturusErkekOn, kible = 0, sag = -80, sol = 80)
    }

    private fun oturusErkekOn(yon: Number) = on(n(50, 40), n(50, 48), n(50, 82),
        t(n(41, 52), n(38, 67), n(42, 85), n(45, 84), n(42, 93), n(44, 94), n(46, 94)), yon = yon)

    private fun onKadin(ad: PozAdi): List<Poz> = when (ad) {
        PozAdi.AYAKTA -> listOf(ayaktaOn(n(39, 40), n(39, 54)))
        PozAdi.ABDEST -> listOf(ayaktaOn(n(35, 39), n(30, 52)))
        PozAdi.TEKBIR -> listOf(ayaktaOn(n(33, 36), n(38, 25)))
        PozAdi.KIYAM -> listOf(ayaktaOn(n(40, 39), n(48, 34)))
        PozAdi.RUKU -> listOf(on(n(50, 54), n(50, 48), n(50, 44),
            t(n(40, 48), n(39, 60), n(43, 71), n(45, 50), n(44, 74), n(44, 92), n(41, 95)), egim = 1.15))
        PozAdi.SECDE -> listOf(on(n(50, 88), n(50, 82), n(50, 70),
            t(n(41, 82), n(35, 93), n(41, 95), n(45, 71), n(44, 85), n(45, 88), n(45, 90)), egim = 1.2))
        PozAdi.OTURUS -> listOf(oturusKadinOn(0))
        PozAdi.SELAM -> selam(::oturusKadinOn, kible = 0, sag = -80, sol = 80)
    }

    /** Ayaklar kişinin sağına (ekranın soluna) çıkar. */
    private fun oturusKadinOn(yon: Number) = on(n(50, 44), n(50, 52), n(50, 86),
        t(n(41, 56), n(38, 71), n(42, 86), n(45, 88), n(37, 93), n(27, 94), n(21, 95)),
        b = t(n(59, 56), n(62, 71), n(58, 86), n(55, 88), n(62, 93), n(42, 95), n(34, 95)),
        yon = yon)
}
