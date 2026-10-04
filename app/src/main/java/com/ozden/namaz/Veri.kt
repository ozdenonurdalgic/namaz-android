package com.ozden.namaz

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

@Serializable data class Ayet(val no: Int, val arapca: String, val okunus: String, val meal: String)
@Serializable data class Sure(val no: Int, val ad: String, val anlam: String, val yer: String, val ayetler: List<Ayet>)
@Serializable data class NamazDuasi(
    val id: String, val ad: String, val nerede: String, val arapca: String, val okunus: String, val meal: String,
    val not: String? = null,
)
@Serializable data class Metin(val arapca: String, val okunus: String, val meal: String)
@Serializable data class TesbihatMetni(val basi: Metin, val ayetelkursi: Metin, val sonu: Metin)

private val json = Json { ignoreUnknownKeys = true }

/** Paketteki salt okunur veri (namaz-uygulamasi/arac/veri_uret.py üretir). */
object Veri {
    lateinit var sureler: List<Sure>; private set
    lateinit var dualar: List<NamazDuasi>; private set
    lateinit var tesbihat: TesbihatMetni; private set

    fun yukle(context: Context) {
        if (::sureler.isInitialized) return
        fun oku(ad: String) = context.assets.open("$ad.json").bufferedReader().use { it.readText() }
        sureler = json.decodeFromString(oku("sureler"))
        dualar = json.decodeFromString(oku("namaz_dualari"))
        tesbihat = json.decodeFromString(oku("tesbihat"))
    }

    fun dua(id: String) = dualar.firstOrNull { it.id == id }
    fun sure(no: Int) = sureler.firstOrNull { it.no == no }
}

/** Kullanıcının kendi eklediği dua. */
@Serializable data class Dua(
    val id: String = UUID.randomUUID().toString(),
    val baslik: String = "", val arapca: String = "", val okunus: String = "",
    val anlam: String = "", val not: String = "", val tarih: Long = System.currentTimeMillis(),
)

/** Kullanıcı dualarını uygulama klasöründeki dualar.json dosyasında saklar. */
class DuaDepo(context: Context) {
    private val dosya = File(context.filesDir, "dualar.json")
    val dualar = mutableStateListOf<Dua>()

    init {
        runCatching { dualar.addAll(json.decodeFromString<List<Dua>>(dosya.readText())) }
    }

    fun kaydet(dua: Dua) {
        val i = dualar.indexOfFirst { it.id == dua.id }
        if (i >= 0) dualar[i] = dua else dualar.add(0, dua)
        yaz()
    }

    fun sil(id: String) {
        dualar.removeAll { it.id == id }
        yaz()
    }

    fun tasi(from: Int, to: Int) {
        if (from !in dualar.indices || to !in dualar.indices) return
        dualar.add(to, dualar.removeAt(from))
        yaz()
    }

    private fun yaz() {
        runCatching { dosya.writeText(json.encodeToString(dualar.toList())) }
    }
}
