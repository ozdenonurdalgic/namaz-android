package com.ozden.namaz

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.StickyNote2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Kullanıcının kendi dua defteri: ekle, düzenle, sil, sırala. */
@Composable
fun DualarEkrani() {
    val g = LocalGezgin.current
    val r = LocalRenk.current
    val depo = LocalDuaDepo.current
    var arama by rememberSaveable { mutableStateOf("") }
    var sirala by rememberSaveable { mutableStateOf(false) }
    val a = arama.trim()
    val liste = if (a.isEmpty()) depo.dualar.toList() else depo.dualar.filter { d ->
        listOf(d.baslik, d.okunus, d.anlam, d.not).any { it.contains(a, ignoreCase = true) }
    }
    Sayfa("Dualarım", eylemler = {
        if (depo.dualar.size > 1) TextButton({ sirala = !sirala; arama = "" }) { Text(if (sirala) "Bitti" else "Sırala", style = metinStili(15f)) }
        IconButton(onClick = { g.git(Ekran.DuaDuzenle(null)) }) { Icon(Icons.Outlined.Add, "Dua ekle", tint = r.vurgu) }
    }) {
        if (depo.dualar.isEmpty()) {
            Column(
                Modifier.fillMaxSize().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            ) {
                Icon(Icons.Outlined.MenuBook, null, Modifier.size(48.dp), tint = r.ikincil)
                Text("Henüz dua yok", style = metinStili(20f, FontWeight.Bold), color = r.yazi)
                Text(
                    "Öğrenmek istediğin duaları buraya ekle. Arapça, okunuş ve anlamını yazabilirsin.",
                    style = metinStili(15f), color = r.ikincil, textAlign = TextAlign.Center,
                )
                Button({ g.git(Ekran.DuaDuzenle(null)) }) { Text("Dua ekle", style = metinStili(16f, FontWeight.SemiBold)) }
            }
            return@Sayfa
        }
        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (!sirala) item {
                OutlinedTextField(
                    arama, { arama = it }, Modifier.fillMaxWidth(),
                    placeholder = { Text("Dualarda ara", style = metinStili(16f)) },
                    leadingIcon = { Icon(Icons.Outlined.Search, null) },
                    singleLine = true, shape = RoundedCornerShape(14.dp), textStyle = metinStili(16f),
                )
            }
            itemsIndexed(liste, key = { _, d -> d.id }) { i, d ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(r.kart, RoundedCornerShape(14.dp))
                        .clickable(enabled = !sirala) { g.git(Ekran.KullaniciDua(d.id)) }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(d.baslik.ifBlank { "Adsız dua" }, style = metinStili(17f, FontWeight.SemiBold), color = r.yazi)
                        val ozet = d.anlam.ifBlank { d.okunus }
                        if (ozet.isNotBlank()) Text(ozet, style = metinStili(13f), color = r.ikincil, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                    if (sirala) {
                        IconButton({ depo.tasi(i, i - 1) }, enabled = i > 0) { Icon(Icons.Outlined.KeyboardArrowUp, "Yukarı") }
                        IconButton({ depo.tasi(i, i + 1) }, enabled = i < liste.lastIndex) { Icon(Icons.Outlined.KeyboardArrowDown, "Aşağı") }
                    }
                }
            }
        }
    }
}

@Composable
fun KullaniciDuaEkrani(id: String) {
    val g = LocalGezgin.current
    val r = LocalRenk.current
    val d = LocalDuaDepo.current.dualar.firstOrNull { it.id == id }
    Sayfa(d?.baslik?.ifBlank { "Adsız dua" } ?: "", geri = g::geri, eylemler = {
        GorunumMenusu()
        if (d != null) IconButton({ g.git(Ekran.DuaDuzenle(id)) }) { Icon(Icons.Outlined.Edit, "Düzenle", tint = r.vurgu) }
    }) {
        if (d == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Dua silindi", style = metinStili(17f), color = r.ikincil) }
            return@Sayfa
        }
        Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Kart {
                Text(d.baslik.ifBlank { "Adsız dua" }, style = metinStili(22f, FontWeight.Bold), color = r.yazi)
                MetinBlogu(d.arapca, d.okunus, d.anlam)
            }
            if (d.not.isNotBlank()) Kart {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.StickyNote2, null, Modifier.size(16.dp), tint = r.ikincil)
                    Text("Not", style = metinStili(13f, FontWeight.SemiBold), color = r.ikincil)
                }
                Text(d.not, style = metinStili(15f), color = r.yazi)
            }
        }
    }
}

/** Yeni dua ekleme ve düzenleme formu. id null ise yeni dua. */
@Composable
fun DuaDuzenleEkrani(id: String?) {
    val g = LocalGezgin.current
    val r = LocalRenk.current
    val a = LocalAyarlar.current
    val depo = LocalDuaDepo.current
    val eski = remember(id) { depo.dualar.firstOrNull { it.id == id } }
    var dua by remember(id) { mutableStateOf(eski ?: Dua()) }
    var silSor by remember { mutableStateOf(false) }
    val bos = listOf(dua.baslik, dua.arapca, dua.okunus, dua.anlam).all { it.isBlank() }

    Sayfa(if (eski == null) "Yeni dua" else "Düzenle", geri = g::geri, eylemler = {
        TextButton({ depo.kaydet(dua); g.geri() }, enabled = !bos) { Text("Kaydet", style = metinStili(16f, FontWeight.SemiBold)) }
    }) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).imePadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            @Composable
            fun alan(etiket: String, deger: String, satir: Int, stil: TextStyle = metinStili(16f), degistir: (String) -> Unit) =
                OutlinedTextField(
                    deger, degistir, Modifier.fillMaxWidth(), label = { Text(etiket, style = metinStili(14f)) },
                    minLines = satir, textStyle = stil.copy(color = r.yazi), shape = RoundedCornerShape(12.dp),
                )
            alan("Başlık", dua.baslik, 1) { dua = dua.copy(baslik = it) }
            alan(
                "Arapça (isteğe bağlı)", dua.arapca, 2,
                TextStyle(fontFamily = a.arapcaFont.aile, fontSize = 24.sp, textAlign = TextAlign.Right, textDirection = TextDirection.Rtl),
            ) { dua = dua.copy(arapca = it) }
            alan("Okunuş", dua.okunus, 2) { dua = dua.copy(okunus = it) }
            alan("Anlamı", dua.anlam, 3) { dua = dua.copy(anlam = it) }
            alan("Not (kaynak, ne zaman okunur…)", dua.not, 1) { dua = dua.copy(not = it) }
            if (eski != null) {
                TextButton({ silSor = true }, Modifier.fillMaxWidth()) {
                    Text("Duayı sil", style = metinStili(16f), color = androidx.compose.ui.graphics.Color(0xFFD03B3B))
                }
            }
        }
    }
    if (silSor) {
        AlertDialog(
            onDismissRequest = { silSor = false },
            title = { Text("Bu dua silinsin mi?", style = metinStili(18f, FontWeight.SemiBold)) },
            confirmButton = {
                TextButton({
                    depo.sil(dua.id); silSor = false
                    g.geri(); g.geri()
                }) { Text("Sil") }
            },
            dismissButton = { TextButton({ silSor = false }) { Text("Vazgeç") } },
        )
    }
}
