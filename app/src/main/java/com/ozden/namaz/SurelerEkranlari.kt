package com.ozden.namaz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FormatSize
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/** Sûreler ve dualar sekmesi: namaz duaları, Fâtiha ve Amme cüzü. */
@Composable
fun SurelerEkrani() {
    val g = LocalGezgin.current
    var arama by rememberSaveable { mutableStateOf("") }
    val a = arama.trim()
    val sureler = if (a.isEmpty()) Veri.sureler else Veri.sureler.filter {
        it.ad.contains(a, ignoreCase = true) || it.anlam.contains(a, ignoreCase = true) || "${it.no}" == a
    }
    Sayfa("Sûreler") {
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                OutlinedTextField(
                    arama, { arama = it }, Modifier.fillMaxWidth(),
                    placeholder = { Text("Sûre ara", style = metinStili(16f)) },
                    leadingIcon = { Icon(Icons.Outlined.Search, null) },
                    singleLine = true, shape = RoundedCornerShape(14.dp), textStyle = metinStili(16f),
                )
            }
            if (a.isEmpty()) {
                item { BolumBasligi("Namaz duaları") }
                items(Veri.dualar, key = { it.id }) { d ->
                    Satir(d.ad, d.nerede, { g.git(Ekran.NamazDuaDetay(d.id)) }, simge = Icons.Outlined.VolunteerActivism)
                }
                item { BolumBasligi("Fâtiha ve Amme cüzü") }
            }
            items(sureler, key = { it.no }) { s ->
                Satir(s.ad, "${s.anlam} · ${s.ayetler.size} âyet · ${s.yer}", { g.git(Ekran.SureDetay(s.no)) }, numara = s.no)
            }
        }
    }
}

@Composable
fun NamazDuaDetayEkrani(d: NamazDuasi) {
    val g = LocalGezgin.current
    Sayfa(d.ad, geri = g::geri, eylemler = { GorunumMenusu() }) {
        Box(Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) { DuaKarti(d) }
    }
}

@Composable
fun SureDetayEkrani(s: Sure) {
    val g = LocalGezgin.current
    val r = LocalRenk.current
    val besmele = Veri.sure(1)!!.ayetler[0]
    Sayfa(s.ad, geri = g::geri, eylemler = { GorunumMenusu() }) {
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Kart {
                    Text(s.ad, style = metinStili(26f, FontWeight.Bold), color = r.yazi, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    Text(
                        "${s.anlam} · ${s.yer} · ${s.ayetler.size} âyet", style = metinStili(13f), color = r.ikincil,
                        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
                    )
                    if (s.no != 1) {
                        HorizontalDivider(color = r.ikincil.copy(alpha = 0.2f))
                        MetinBlogu(besmele.arapca, besmele.okunus, besmele.meal, arapcaBoyut = 26f)
                    }
                }
            }
            items(s.ayetler, key = { it.no }) { ay -> Kart { MetinBlogu(ay.arapca, ay.okunus, ay.meal, numara = ay.no) } }
        }
    }
}

/** Okuma ekranlarında okunuş/meal gösterimi ve Arapça boyutu için hızlı menü. */
@Composable
fun GorunumMenusu() {
    val a = LocalAyarlar.current
    var acik by remember { mutableStateOf(false) }
    IconButton(onClick = { acik = true }) { Icon(Icons.Outlined.FormatSize, "Görünüm", tint = LocalRenk.current.vurgu) }
    DropdownMenu(acik, { acik = false }) {
        DropdownMenuItem(
            text = { Text("Okunuşu göster", style = metinStili(15f)) },
            leadingIcon = { Checkbox(a.okunusGoster, null) }, onClick = { a.okunusGoster = !a.okunusGoster },
        )
        DropdownMenuItem(
            text = { Text("Meali göster", style = metinStili(15f)) },
            leadingIcon = { Checkbox(a.mealGoster, null) }, onClick = { a.mealGoster = !a.mealGoster },
        )
        HorizontalDivider()
        DropdownMenuItem(text = { Text("Arapçayı büyüt", style = metinStili(15f)) }, onClick = { a.arapcaOlcek = minOf(a.arapcaOlcek + 0.1f, 2f) })
        DropdownMenuItem(text = { Text("Arapçayı küçült", style = metinStili(15f)) }, onClick = { a.arapcaOlcek = maxOf(a.arapcaOlcek - 0.1f, 0.6f) })
    }
}
