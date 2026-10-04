package com.ozden.namaz

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily

private fun r(hex: Long) = Color(0xFF000000L or hex)

/** Bir temanın çözülmüş renkleri. */
data class Renkler(
    val vurgu: Color, val zemin: Color, val kart: Color, val ortu: Color,
    val yazi: Color, val ikincil: Color, val koyu: Boolean,
)

/** iOS'taki temalarla aynı palet. koyu = null: telefonun açık/koyu ayarına uyar. */
enum class Tema(val ad: String, val vurgu: Long, val zemin: Long, val kart: Long, val ortu: Long, val koyu: Boolean?) {
    SISTEM("Sistem", 0x1E7A5A, 0xF2F2F7, 0xFFFFFF, 0x8E5BA8, null),
    KAGIT("Kâğıt", 0x8A5A2B, 0xF5EEDC, 0xFFFAEE, 0x3F6E8C, false),
    ZUMRUT("Zümrüt", 0x1E7A5A, 0xEAF4EE, 0xFFFFFF, 0x8E5BA8, false),
    IZNIK("İznik", 0x1F6F8B, 0xEAF4F6, 0xFFFFFF, 0xB5533C, false),
    GUL("Gül", 0xB0476A, 0xFAEFF1, 0xFFFFFF, 0x5B6FA8, false),
    GECE("Gece", 0xD9B45A, 0x0E1117, 0x1A1F2B, 0x9C7CC8, true),
    LACIVERT("Lacivert", 0x7FB3E6, 0x0F1B2E, 0x18284A, 0xD98BA0, true),
    KAHVE("Kahve", 0xE0A458, 0x1E1612, 0x2B201A, 0x8FB8A0, true);

    fun renkler(sistemKoyu: Boolean): Renkler {
        val k = koyu ?: sistemKoyu
        val (z, kt, v) = if (this == SISTEM && k) Triple(r(0x000000), r(0x1C1C1E), r(0x4CC59A)) else Triple(r(zemin), r(kart), r(vurgu))
        val yazi = if (k) r(0xF2F2F2) else r(0x1C1C1E)
        return Renkler(v, z, kt, r(ortu), yazi, lerp(yazi, z, 0.4f), k)
    }
}

val LocalRenk = staticCompositionLocalOf { Tema.SISTEM.renkler(false) }

/** Arapça metin fontu. Açık tenvin (ٗ ٞ ٖ) işaretleri olmayan fontlarda standart tenvine çevrilir. */
enum class ArapcaFont(val ad: String, val aile: FontFamily, val olcek: Float, val acikTenvin: Boolean) {
    AMIRI_QURAN("Amiri Kur'an", FontFamily(Font(R.font.amiri_quran)), 1f, false),
    HAFS("Hafs (Medine)", FontFamily(Font(R.font.hafs)), 1.1f, true),
    AMIRI("Amiri", FontFamily(Font(R.font.amiri)), 1f, true),
    SCHEHERAZADE("Scheherazade", FontFamily(Font(R.font.scheherazade)), 1.1f, true),
    NOTO("Noto Nesih", FontFamily(Font(R.font.noto_naskh)), 1f, true),
    LATEEF("Lateef", FontFamily(Font(R.font.lateef)), 1.3f, true),
    REEM_KUFI("Reem Kûfî", FontFamily(Font(R.font.reem_kufi)), 0.9f, false),
    SISTEM("Sistem", FontFamily.Default, 1f, false);

    fun metin(s: String): String =
        if (acikTenvin) s else s.replace('ٗ', 'ً').replace('ٞ', 'ٌ').replace('ٖ', 'ٍ')
}

/** Türkçe metin (okunuş, meal, arayüz) fontu. */
enum class MetinFont(val ad: String, val aile: FontFamily) {
    SISTEM("Sistem", FontFamily.Default),
    SERIF("Serif", FontFamily.Serif),
    LORA("Lora", FontFamily(Font(R.font.lora))),
    NUNITO("Nunito", FontFamily(Font(R.font.nunito))),
    DAKTILO("Daktilo", FontFamily.Monospace),
}

/** Kalıcı ayarlar; her alan değişince Compose yeniden çizer ve SharedPreferences'a yazılır. */
class Ayarlar(context: Context) {
    private val sp = context.getSharedPreferences("ayarlar", Context.MODE_PRIVATE)

    private inline fun <reified E : Enum<E>> oku(ad: String, varsayilan: E): E =
        runCatching { enumValueOf<E>(sp.getString(ad, null) ?: varsayilan.name) }.getOrDefault(varsayilan)

    private var _tema by mutableStateOf(oku("tema", Tema.SISTEM))
    var tema: Tema
        get() = _tema
        set(v) { _tema = v; sp.edit().putString("tema", v.name).apply() }

    private var _arapcaFont by mutableStateOf(oku("arapcaFont", ArapcaFont.AMIRI_QURAN))
    var arapcaFont: ArapcaFont
        get() = _arapcaFont
        set(v) { _arapcaFont = v; sp.edit().putString("arapcaFont", v.name).apply() }

    private var _metinFont by mutableStateOf(oku("metinFont", MetinFont.SISTEM))
    var metinFont: MetinFont
        get() = _metinFont
        set(v) { _metinFont = v; sp.edit().putString("metinFont", v.name).apply() }

    private var _arapcaOlcek by mutableFloatStateOf(sp.getFloat("arapcaOlcek", 1f))
    var arapcaOlcek: Float
        get() = _arapcaOlcek
        set(v) { _arapcaOlcek = v; sp.edit().putFloat("arapcaOlcek", v).apply() }

    private var _metinOlcek by mutableFloatStateOf(sp.getFloat("metinOlcek", 1f))
    var metinOlcek: Float
        get() = _metinOlcek
        set(v) { _metinOlcek = v; sp.edit().putFloat("metinOlcek", v).apply() }

    private var _okunusGoster by mutableStateOf(sp.getBoolean("okunusGoster", true))
    var okunusGoster: Boolean
        get() = _okunusGoster
        set(v) { _okunusGoster = v; sp.edit().putBoolean("okunusGoster", v).apply() }

    private var _mealGoster by mutableStateOf(sp.getBoolean("mealGoster", true))
    var mealGoster: Boolean
        get() = _mealGoster
        set(v) { _mealGoster = v; sp.edit().putBoolean("mealGoster", v).apply() }

    private var _kadin by mutableStateOf(sp.getBoolean("kadin", false))
    var kadin: Boolean
        get() = _kadin
        set(v) { _kadin = v; sp.edit().putBoolean("kadin", v).apply() }

    private var _onden by mutableStateOf(sp.getBoolean("onden", false))
    var onden: Boolean
        get() = _onden
        set(v) { _onden = v; sp.edit().putBoolean("onden", v).apply() }

    private var _sekme by mutableIntStateOf(sp.getInt("sekme", 0))
    var sekme: Int
        get() = _sekme
        set(v) { _sekme = v; sp.edit().putInt("sekme", v).apply() }

    // Tesbihat sayaçları
    private var _tesbihSira by mutableIntStateOf(sp.getInt("tesbihSira", 0))
    var tesbihSira: Int
        get() = _tesbihSira
        set(v) { _tesbihSira = v; sp.edit().putInt("tesbihSira", v).apply() }

    private var _tesbihSayi by mutableIntStateOf(sp.getInt("tesbihSayi", 0))
    var tesbihSayi: Int
        get() = _tesbihSayi
        set(v) { _tesbihSayi = v; sp.edit().putInt("tesbihSayi", v).apply() }

    private var _serbestSayi by mutableIntStateOf(sp.getInt("serbestSayi", 0))
    var serbestSayi: Int
        get() = _serbestSayi
        set(v) { _serbestSayi = v; sp.edit().putInt("serbestSayi", v).apply() }

    private var _serbestHedef by mutableIntStateOf(sp.getInt("serbestHedef", 33))
    var serbestHedef: Int
        get() = _serbestHedef
        set(v) { _serbestHedef = v; sp.edit().putInt("serbestHedef", v).apply() }

    private var _serbestTur by mutableIntStateOf(sp.getInt("serbestTur", 0))
    var serbestTur: Int
        get() = _serbestTur
        set(v) { _serbestTur = v; sp.edit().putInt("serbestTur", v).apply() }

    private var _serbestKip by mutableStateOf(sp.getBoolean("serbestKip", false))
    var serbestKip: Boolean
        get() = _serbestKip
        set(v) { _serbestKip = v; sp.edit().putBoolean("serbestKip", v).apply() }
}

val LocalAyarlar = staticCompositionLocalOf<Ayarlar> { error("Ayarlar verilmedi") }
