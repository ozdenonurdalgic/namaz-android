package com.ozden.namaz

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Türkçe metin stili; font ve boyut ayarlardan gelir. */
@Composable
fun metinStili(boyut: Float, agirlik: FontWeight = FontWeight.Normal): TextStyle {
    val a = LocalAyarlar.current
    return TextStyle(fontFamily = a.metinFont.aile, fontSize = (boyut * a.metinOlcek).sp, fontWeight = agirlik)
}

/** Sağa yaslı Arapça metin. */
@Composable
fun ArapcaYazi(metin: String, boyut: Float = 28f, ortala: Boolean = false, modifier: Modifier = Modifier) {
    val a = LocalAyarlar.current
    val f = a.arapcaFont
    val s = boyut * a.arapcaOlcek * f.olcek
    Text(
        f.metin(metin),
        modifier = modifier.fillMaxWidth(),
        color = LocalRenk.current.yazi,
        style = TextStyle(
            fontFamily = f.aile, fontSize = s.sp, lineHeight = (s * 1.75f).sp,
            textAlign = if (ortala) TextAlign.Center else TextAlign.Right, textDirection = TextDirection.Rtl,
        ),
    )
}

/** Tema renginde yuvarlak köşeli kart. */
@Composable
fun Kart(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, icerik: @Composable ColumnScope.() -> Unit) {
    val r = LocalRenk.current
    Column(
        modifier
            .fillMaxWidth()
            .background(r.kart, RoundedCornerShape(16.dp))
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = icerik,
    )
}

/** Arapça + okunuş + meal üçlüsü. Okunuş ve meal ayarlardan gizlenebilir. */
@Composable
fun MetinBlogu(arapca: String, okunus: String, meal: String, numara: Int? = null, arapcaBoyut: Float = 28f) {
    val a = LocalAyarlar.current
    val r = LocalRenk.current
    SelectionContainer {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (arapca.isNotBlank()) {
                Row(verticalAlignment = Alignment.Top) {
                    if (numara != null) {
                        Box(
                            Modifier.size(26.dp).background(r.vurgu.copy(alpha = 0.12f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) { Text("$numara", style = metinStili(12f, FontWeight.SemiBold), color = r.vurgu) }
                    }
                    ArapcaYazi(arapca, arapcaBoyut, modifier = Modifier.weight(1f))
                }
            }
            if (a.okunusGoster && okunus.isNotBlank()) {
                Text(okunus, style = metinStili(16f, FontWeight.Medium).copy(fontStyle = FontStyle.Italic), color = r.vurgu)
            }
            if (a.mealGoster && meal.isNotBlank()) {
                Text(meal, style = metinStili(16f), color = r.yazi.copy(alpha = 0.85f))
            }
        }
    }
}

/** Namaz duası kartı: başlık, nerede okunduğu ve metin. */
@Composable
fun DuaKarti(dua: NamazDuasi) {
    val r = LocalRenk.current
    Kart {
        Text(dua.ad, style = metinStili(19f, FontWeight.Bold), color = r.yazi)
        Text(dua.nerede, style = metinStili(13f), color = r.ikincil)
        MetinBlogu(dua.arapca, dua.okunus, dua.meal)
        dua.not?.let {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Outlined.Info, null, Modifier.size(16.dp), tint = r.ikincil)
                Text(it, style = metinStili(13f), color = r.ikincil)
            }
        }
    }
}

@Composable
fun BolumBasligi(metin: String) {
    Text(
        metin.uppercase(java.util.Locale("tr")),
        style = metinStili(13f, FontWeight.SemiBold), color = LocalRenk.current.ikincil,
        modifier = Modifier.fillMaxWidth().padding(start = 4.dp, top = 8.dp),
    )
}

/** Simgeli liste satırı: sûreler, dualar. */
@Composable
fun Satir(
    baslik: String, alt: String, onClick: () -> Unit,
    simge: ImageVector? = null, numara: Int? = null,
) {
    val r = LocalRenk.current
    Row(
        Modifier
            .fillMaxWidth()
            .background(r.kart, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(Modifier.size(40.dp).background(r.vurgu.copy(alpha = 0.12f), RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
            if (simge != null) Icon(simge, null, tint = r.vurgu)
            else Text("${numara ?: ""}", style = metinStili(14f, FontWeight.Bold), color = r.vurgu)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(baslik, style = metinStili(17f, FontWeight.SemiBold), color = r.yazi)
            Text(alt, style = metinStili(12f), color = r.ikincil)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = r.ikincil)
    }
}

/** Ekran iskeleti: başlık çubuğu (geri düğmeli ya da büyük başlıklı) ve tema zemini. */
@Composable
fun Sayfa(
    baslik: String,
    geri: (() -> Unit)? = null,
    eylemler: @Composable RowScope.() -> Unit = {},
    icerik: @Composable ColumnScope.() -> Unit,
) {
    val r = LocalRenk.current
    Column(Modifier.fillMaxSize().background(r.zemin).statusBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (geri != null) {
                IconButton(onClick = geri) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri", tint = r.vurgu) }
                Text(
                    baslik, style = metinStili(18f, FontWeight.SemiBold), color = r.yazi,
                    modifier = Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis,
                )
            } else {
                Spacer(Modifier.width(12.dp))
                Text(baslik, style = metinStili(32f, FontWeight.Bold), color = r.yazi, modifier = Modifier.weight(1f))
            }
            eylemler()
        }
        icerik()
    }
}
