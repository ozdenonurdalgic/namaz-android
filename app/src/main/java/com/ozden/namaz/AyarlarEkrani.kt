package com.ozden.namaz

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Tema, font ve yazı boyutu ayarları; canlı önizlemeli. */
@Composable
fun AyarlarEkrani() {
    val a = LocalAyarlar.current
    val r = LocalRenk.current
    val ornek = Veri.sure(112)!!.ayetler[0]
    Sayfa("Ayarlar") {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            BolumBasligi("Önizleme")
            Kart { MetinBlogu(ornek.arapca, ornek.okunus, ornek.meal) }

            BolumBasligi("Tema")
            Kart {
                Tema.entries.chunked(4).forEach { satir ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        satir.forEach { t -> TemaKutusu(t, t == a.tema, Modifier.weight(1f)) { a.tema = t } }
                    }
                }
            }

            BolumBasligi("Arapça yazı")
            Kart {
                ArapcaFont.entries.forEach { f ->
                    SecimSatiri(f.ad, f == a.arapcaFont, { a.arapcaFont = f }) {
                        Text(
                            f.metin("بِسْمِ اللّٰهِ"),
                            style = TextStyle(fontFamily = f.aile, fontSize = (22 * f.olcek).sp, textDirection = TextDirection.Rtl),
                            color = r.yazi,
                        )
                    }
                }
                BoyutSatiri("Arapça boyutu", a.arapcaOlcek) { a.arapcaOlcek = it }
            }

            BolumBasligi("Türkçe yazı")
            Kart {
                MetinFont.entries.forEach { f ->
                    SecimSatiri(f.ad, f == a.metinFont, { a.metinFont = f }, adStili = TextStyle(fontFamily = f.aile, fontSize = 17.sp))
                }
                BoyutSatiri("Yazı boyutu", a.metinOlcek) { a.metinOlcek = it }
            }

            BolumBasligi("Gösterim")
            Kart {
                AnahtarSatiri("Okunuşu göster", a.okunusGoster) { a.okunusGoster = it }
                AnahtarSatiri("Meali göster", a.mealGoster) { a.mealGoster = it }
                AnahtarSatiri("Figür kadın olsun", a.kadin) { a.kadin = it }
                AnahtarSatiri("Figür karşıdan görünsün", a.onden) { a.onden = it }
            }

            Text(
                "Meal: Ezber uygulamasındaki lafzî çeviri. Fontlar: Amiri, KFGQPC Hafs, Scheherazade New, Noto Naskh Arabic, Lateef, Reem Kufi, Lora, Nunito (açık lisanslı).",
                style = metinStili(12f), color = r.ikincil, modifier = Modifier.padding(4.dp),
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun TemaKutusu(t: Tema, secili: Boolean, modifier: Modifier, sec: () -> Unit) {
    val r = LocalRenk.current
    val tr = t.renkler(r.koyu)
    Column(modifier.clickable(onClick = sec), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(tr.zemin, RoundedCornerShape(12.dp))
                .border(if (secili) 3.dp else 1.dp, if (secili) tr.vurgu else r.ikincil.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                .padding(10.dp)
                .background(tr.kart, RoundedCornerShape(6.dp)),
            contentAlignment = Alignment.Center,
        ) { Box(Modifier.size(18.dp).background(tr.vurgu, CircleShape)) }
        Text(t.ad, style = metinStili(12f), color = r.yazi)
    }
}

@Composable
private fun SecimSatiri(
    ad: String, secili: Boolean, sec: () -> Unit,
    adStili: TextStyle? = null, sag: @Composable () -> Unit = {},
) {
    val r = LocalRenk.current
    Row(Modifier.fillMaxWidth().clickable(onClick = sec).padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(ad, style = adStili ?: metinStili(15f), color = r.yazi, modifier = Modifier.weight(1f))
        sag()
        Icon(Icons.Filled.Check, null, Modifier.padding(start = 8.dp).size(20.dp), tint = if (secili) r.vurgu else Color.Transparent)
    }
}

@Composable
private fun BoyutSatiri(ad: String, deger: Float, degistir: (Float) -> Unit) {
    val r = LocalRenk.current
    Column {
        Row {
            Text(ad, style = metinStili(15f), color = r.yazi, modifier = Modifier.weight(1f))
            Text("%${(deger * 100).toInt()}", style = metinStili(15f), color = r.ikincil)
        }
        Slider(deger, { degistir((it * 20).toInt() / 20f) }, valueRange = 0.7f..1.8f)
    }
}

@Composable
private fun AnahtarSatiri(ad: String, acik: Boolean, degistir: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(ad, style = metinStili(16f), color = LocalRenk.current.yazi, modifier = Modifier.weight(1f))
        Switch(acik, degistir)
    }
}
