package com.ozden.namaz

import android.graphics.Color.TRANSPARENT
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Accessibility
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier

/** Bir sekmenin içinde açılan alt ekranlar. */
sealed interface Ekran {
    data class HareketDetay(val id: String) : Ekran
    data object AdimAdim : Ekran
    data object Abdest : Ekran
    data object AbdestBilgi : Ekran
    data class SureDetay(val no: Int) : Ekran
    data class NamazDuaDetay(val id: String) : Ekran
    data object TesbihatRehberi : Ekran
    data class KullaniciDua(val id: String) : Ekran
    data class DuaDuzenle(val id: String?) : Ekran
}

/** Her sekmenin kendi geri yığını vardır; sekme değişince yığın korunur. */
class Gezgin(private val ayarlar: Ayarlar) {
    val yiginlar = List(5) { mutableStateListOf<Ekran>() }
    private val yigin get() = yiginlar[ayarlar.sekme]
    fun git(e: Ekran) { yigin.add(e) }
    fun geri() { yigin.removeLastOrNull() }
}

val LocalGezgin = staticCompositionLocalOf<Gezgin> { error("Gezgin verilmedi") }
val LocalDuaDepo = staticCompositionLocalOf<DuaDepo> { error("DuaDepo verilmedi") }

class AnaEtkinlik : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Veri.yukle(this)
        val ayarlar = Ayarlar(this)
        val depo = DuaDepo(this)
        setContent { Kok(ayarlar, depo) }
    }

    @Composable
    private fun Kok(ayarlar: Ayarlar, depo: DuaDepo) {
        val renk = ayarlar.tema.renkler(isSystemInDarkTheme())
        LaunchedEffect(renk.koyu) {
            val stil = if (renk.koyu) SystemBarStyle.dark(TRANSPARENT) else SystemBarStyle.light(TRANSPARENT, TRANSPARENT)
            enableEdgeToEdge(stil, stil)
        }
        val sema = (if (renk.koyu) darkColorScheme() else lightColorScheme()).copy(
            primary = renk.vurgu, onPrimary = renk.kart, background = renk.zemin, onBackground = renk.yazi,
            surface = renk.kart, onSurface = renk.yazi, onSurfaceVariant = renk.ikincil,
            surfaceContainer = renk.kart, surfaceContainerHigh = renk.kart, surfaceContainerHighest = renk.zemin,
            secondaryContainer = renk.vurgu.copy(alpha = 0.2f), onSecondaryContainer = renk.yazi,
            outline = renk.ikincil, outlineVariant = renk.ikincil.copy(alpha = 0.3f),
        )
        val gezgin = remember { Gezgin(ayarlar) }
        MaterialTheme(colorScheme = sema) {
            CompositionLocalProvider(
                LocalAyarlar provides ayarlar, LocalRenk provides renk,
                LocalGezgin provides gezgin, LocalDuaDepo provides depo,
            ) {
                val yigin = gezgin.yiginlar[ayarlar.sekme]
                BackHandler(enabled = yigin.isNotEmpty()) { gezgin.geri() }
                Column(Modifier.fillMaxSize()) {
                    Box(Modifier.weight(1f)) {
                        when (val ust = yigin.lastOrNull()) {
                            null -> when (ayarlar.sekme) {
                                0 -> NamazEkrani()
                                1 -> SurelerEkrani()
                                2 -> TesbihatEkrani()
                                3 -> DualarEkrani()
                                else -> AyarlarEkrani()
                            }
                            else -> AltEkran(ust)
                        }
                    }
                    NavigationBar(containerColor = renk.kart) {
                        val sekmeler = listOf(
                            "Namaz" to Icons.Outlined.Accessibility,
                            "Sûreler" to Icons.AutoMirrored.Outlined.MenuBook,
                            "Tesbihat" to Icons.Outlined.TouchApp,
                            "Dualarım" to Icons.Outlined.AutoAwesome,
                            "Ayarlar" to Icons.Outlined.Palette,
                        )
                        sekmeler.forEachIndexed { i, (ad, simge) ->
                            NavigationBarItem(
                                selected = ayarlar.sekme == i,
                                onClick = { if (ayarlar.sekme == i) gezgin.yiginlar[i].clear() else ayarlar.sekme = i },
                                icon = { Icon(simge, null) },
                                label = { Text(ad, style = metinStili(11f)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = renk.vurgu, selectedTextColor = renk.vurgu,
                                    indicatorColor = renk.vurgu.copy(alpha = 0.15f),
                                    unselectedIconColor = renk.ikincil, unselectedTextColor = renk.ikincil,
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AltEkran(e: Ekran) {
    when (e) {
        is Ekran.HareketDetay -> HareketDetayEkrani(Sabit.hareket(e.id))
        Ekran.AdimAdim -> AdimAdimEkrani()
        Ekran.Abdest -> AbdestEkrani()
        Ekran.AbdestBilgi -> AbdestBilgiEkrani()
        is Ekran.SureDetay -> SureDetayEkrani(Veri.sure(e.no)!!)
        is Ekran.NamazDuaDetay -> NamazDuaDetayEkrani(Veri.dua(e.id)!!)
        Ekran.TesbihatRehberi -> TesbihatRehberiEkrani()
        is Ekran.KullaniciDua -> KullaniciDuaEkrani(e.id)
        is Ekran.DuaDuzenle -> DuaDuzenleEkrani(e.id)
    }
}
