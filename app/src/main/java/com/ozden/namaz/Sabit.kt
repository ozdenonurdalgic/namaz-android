package com.ozden.namaz

// arac/sabit_uret.py ile iOS kaynağından üretildi; metinler iki uygulamada aynı kalsın.

data class Hareket(
    val id: String, val ad: String, val poz: PozAdi, val ozet: String, val aciklama: List<String>,
    val dualar: List<String> = emptyList(), val sureler: List<Int> = emptyList(),
)

data class Adim(val baslik: String, val poz: PozAdi, val metin: String, val hareket: String? = null)

data class Vakit(val ad: String, val bolumler: List<Pair<String, Int>>) {
    val toplam get() = bolumler.sumOf { it.second }
}

enum class Bolge { ELLER, AGIZ, BURUN, YUZ, SAG_KOL, SOL_KOL, BAS, KULAK_BOYUN, SAG_AYAK, SOL_AYAK }

data class AbdestAdimi(
    val baslik: String, val metin: String, val bolgeler: Set<Bolge> = emptySet(),
    val kez: Int? = null, val farz: Boolean = false,
)

object Sabit {
    val hareketler = listOf(
        Hareket(id = "niyet", ad = "Niyet", poz = PozAdi.AYAKTA,
                ozet = "Kıbleye dönüp ayakta durmak",
                aciklama = listOf("Kıbleye dön, ayakların arasında dört parmak kadar açıklık olsun.",
                           "Hangi namazı kılacağını kalbinden belirle. Dille söylemek güzeldir: “Niyet ettim Allah rızası için bugünkü sabah namazının farzını kılmaya.”",
                           "Gözler secde yerine bakar.")),
        Hareket(id = "tekbir", ad = "İftitah Tekbiri", poz = PozAdi.TEKBIR,
                ozet = "“Allâhü ekber” diyerek namaza başlamak",
                aciklama = listOf("Erkekler ellerini kaldırıp başparmaklarını kulak yumuşaklarına değdirir, avuçlar kıbleye bakar.",
                           "Kadınlar ellerini omuz hizasına kaldırır.",
                           "“Allâhü ekber” (Allah en büyüktür) denir; artık namazdasın.")),
        Hareket(id = "kiyam", ad = "Kıyam", poz = PozAdi.KIYAM,
                ozet = "Ayakta durup okumak",
                aciklama = listOf("Erkekler sağ eli sol elin üstüne koyup göbek altında bağlar.",
                           "Kadınlar ellerini göğüs üzerinde bağlar.",
                           "İlk rekâtta Sübhaneke, Eûzü–Besmele, Fâtiha ve bir sûre okunur. Diğer rekâtlarda Sübhaneke ve Eûzü okunmaz."),
                dualar = listOf("subhaneke", "euzu"), sureler = listOf(1, 108, 112)),
        Hareket(id = "ruku", ad = "Rükû", poz = PozAdi.RUKU,
                ozet = "Eğilip elleri dizlere koymak",
                aciklama = listOf("“Allâhü ekber” diyerek eğil; sırt ve baş düz bir çizgide olsun.",
                           "Eller parmaklar açık olarak diz kapaklarını tutar.",
                           "En az üç kez rükû tesbihi okunur."),
                dualar = listOf("ruku")),
        Hareket(id = "kavme", ad = "Kavme", poz = PozAdi.AYAKTA,
                ozet = "Rükûdan doğrulup bir an durmak",
                aciklama = listOf("“Semiallâhü limen hamideh” diyerek doğrul.",
                           "Tam dikilince “Rabbenâ lekel hamd” de.",
                           "Eller yanlara salınır; bir tesbih süresi kadar durulur."),
                dualar = listOf("kavme")),
        Hareket(id = "secde", ad = "Secde", poz = PozAdi.SECDE,
                ozet = "Alın, burun, eller, dizler ve ayak parmakları yerde",
                aciklama = listOf("“Allâhü ekber” diyerek önce dizler, sonra eller, sonra burun ve alın yere konur.",
                           "Ayak parmakları kıbleye doğru bükülür, dirsekler yerden kalkık durur.",
                           "En az üç kez secde tesbihi okunur. Her rekâtta iki secde vardır."),
                dualar = listOf("secde")),
        Hareket(id = "celse", ad = "Celse", poz = PozAdi.OTURUS,
                ozet = "İki secde arasında kısa oturuş",
                aciklama = listOf("“Allâhü ekber” diyerek secdeden kalkıp otur.",
                           "Bir tesbih süresi kadar oturduktan sonra yine tekbirle ikinci secdeye git.")),
        Hareket(id = "kade", ad = "Ka'de (Oturuş)", poz = PozAdi.OTURUS,
                ozet = "İkinci ve son rekâtta oturup okumak",
                aciklama = listOf("Erkekler sol ayağı yere yatırıp üzerine oturur, sağ ayak dik durur.",
                           "Kadınlar ayaklarını sağ tarafa çıkarıp yere oturur.",
                           "Eller uyluklar üzerindedir. İlk oturuşta yalnız Ettehiyyâtü, son oturuşta Ettehiyyâtü, Salli, Bârik ve Rabbenâ duaları okunur."),
                dualar = listOf("tahiyyat", "salli", "barik", "rabbena")),
        Hareket(id = "selam", ad = "Selam", poz = PozAdi.SELAM,
                ozet = "Başı sağa ve sola çevirerek namazı bitirmek",
                aciklama = listOf("Önce başını sağa çevirip “Esselâmü aleyküm ve rahmetullâh” de, gözler sağ omuza baksın.",
                           "Sonra aynı şekilde sola çevir.",
                           "Namaz bitmiştir; ardından tesbihat yapılır."),
                dualar = listOf("selam")),
    )

    val adimlar = listOf(
        Adim(baslik = "Niyet", poz = PozAdi.AYAKTA, metin = "Kıbleye dön ve niyet et.", hareket = "niyet"),
        Adim(baslik = "İftitah tekbiri", poz = PozAdi.TEKBIR, metin = "Ellerini kaldırıp “Allâhü ekber” de.", hareket = "tekbir"),
        Adim(baslik = "1. rekât – Kıyam", poz = PozAdi.KIYAM, metin = "Ellerini bağla. Sübhaneke, Eûzü–Besmele, Fâtiha ve bir sûre oku.", hareket = "kiyam"),
        Adim(baslik = "Rükû", poz = PozAdi.RUKU, metin = "Tekbirle eğil, 3 kez “Sübhâne rabbiyel azîm” de.", hareket = "ruku"),
        Adim(baslik = "Kavme", poz = PozAdi.AYAKTA, metin = "“Semiallâhü limen hamideh” diyerek doğrul, “Rabbenâ lekel hamd” de.", hareket = "kavme"),
        Adim(baslik = "1. secde", poz = PozAdi.SECDE, metin = "Tekbirle secdeye var, 3 kez “Sübhâne rabbiyel a'lâ” de.", hareket = "secde"),
        Adim(baslik = "Celse", poz = PozAdi.OTURUS, metin = "Tekbirle kalkıp kısa bir an otur.", hareket = "celse"),
        Adim(baslik = "2. secde", poz = PozAdi.SECDE, metin = "Tekbirle tekrar secdeye var, 3 kez secde tesbihi.", hareket = "secde"),
        Adim(baslik = "2. rekât – Kıyam", poz = PozAdi.KIYAM, metin = "Tekbirle ayağa kalk. Besmele, Fâtiha ve bir sûre oku.", hareket = "kiyam"),
        Adim(baslik = "Rükû", poz = PozAdi.RUKU, metin = "Tekbirle eğil, 3 kez rükû tesbihi.", hareket = "ruku"),
        Adim(baslik = "Kavme", poz = PozAdi.AYAKTA, metin = "Doğrul: “Semiallâhü limen hamideh – Rabbenâ lekel hamd.”", hareket = "kavme"),
        Adim(baslik = "1. secde", poz = PozAdi.SECDE, metin = "Tekbirle secde, 3 kez secde tesbihi.", hareket = "secde"),
        Adim(baslik = "Celse", poz = PozAdi.OTURUS, metin = "Kısa oturuş.", hareket = "celse"),
        Adim(baslik = "2. secde", poz = PozAdi.SECDE, metin = "İkinci secde, 3 kez secde tesbihi.", hareket = "secde"),
        Adim(baslik = "Son oturuş", poz = PozAdi.OTURUS, metin = "Otur; Ettehiyyâtü, Salli, Bârik ve Rabbenâ dualarını oku.", hareket = "kade"),
        Adim(baslik = "Selam", poz = PozAdi.SELAM, metin = "Önce sağa, sonra sola selam ver. Namaz tamam.", hareket = "selam"),
    )

    val vakitler = listOf(
        Vakit(ad = "Sabah", bolumler = listOf("Sünnet" to 2, "Farz" to 2)),
        Vakit(ad = "Öğle", bolumler = listOf("İlk sünnet" to 4, "Farz" to 4, "Son sünnet" to 2)),
        Vakit(ad = "İkindi", bolumler = listOf("Sünnet" to 4, "Farz" to 4)),
        Vakit(ad = "Akşam", bolumler = listOf("Farz" to 3, "Sünnet" to 2)),
        Vakit(ad = "Yatsı", bolumler = listOf("İlk sünnet" to 4, "Farz" to 4, "Son sünnet" to 2, "Vitir" to 3)),
    )

    val vakitNotlari = listOf(
        "3 ve 4 rekâtlı namazlarda 2. rekâttan sonra ilk oturuş yapılır, yalnız Ettehiyyâtü okunup tekbirle kalkılır.",
        "Farzların 3. ve 4. rekâtlarında yalnız Fâtiha okunur; sünnetlerde Fâtiha'ya bir sûre eklenir.",
        "İkindi ve yatsının ilk sünnetlerinde ilk oturuşta Salli ve Bârik de okunur; 3. rekâtta Sübhaneke ile başlanır.",
        "Vitir namazının 3. rekâtında Fâtiha ve sûreden sonra tekbir alınır, eller bağlanıp Kunut duaları okunur.",
    )

    val abdestAdimlari = listOf(
        AbdestAdimi(baslik = "Niyet ve besmele",
                    metin = "Kalbinden niyet et: “Niyet ettim Allah rızası için abdest almaya.” Eûzü–Besmele çekip başla."),
        AbdestAdimi(baslik = "Eller", metin = "Ellerini bileklere kadar yıka. Parmak aralarını ovuştur, yüzük varsa oynat.",
                    bolgeler = setOf(Bolge.ELLER), kez = 3),
        AbdestAdimi(baslik = "Ağız", metin = "Sağ avucunla ağzına su alıp iyice çalkala.",
                    bolgeler = setOf(Bolge.AGIZ), kez = 3),
        AbdestAdimi(baslik = "Burun", metin = "Sağ avucunla burnuna su çek, sol elinle temizle.",
                    bolgeler = setOf(Bolge.BURUN), kez = 3),
        AbdestAdimi(baslik = "Yüz", metin = "Alında saçın bittiği yerden çene altına, bir kulak yumuşağından ötekine kadar yüzünü yıka.",
                    bolgeler = setOf(Bolge.YUZ), kez = 3, farz = true),
        AbdestAdimi(baslik = "Sağ kol", metin = "Sağ kolunu dirseğinle birlikte yıka; kuru yer kalmasın.",
                    bolgeler = setOf(Bolge.SAG_KOL), kez = 3, farz = true),
        AbdestAdimi(baslik = "Sol kol", metin = "Sol kolunu dirseğinle birlikte yıka.",
                    bolgeler = setOf(Bolge.SOL_KOL), kez = 3, farz = true),
        AbdestAdimi(baslik = "Baş", metin = "Ellerini ıslatıp sağ elinin içiyle başının en az dörtte birini mesh et (ıslak elle sıvazla).",
                    bolgeler = setOf(Bolge.BAS), kez = 1, farz = true),
        AbdestAdimi(baslik = "Kulaklar ve boyun", metin = "Şehadet parmaklarınla kulakların içini, başparmaklarınla arkasını; ellerinin dışıyla boynunu mesh et.",
                    bolgeler = setOf(Bolge.KULAK_BOYUN), kez = 1),
        AbdestAdimi(baslik = "Sağ ayak", metin = "Sağ ayağını topuğunla birlikte yıka. Sol elinin serçe parmağıyla parmak aralarını ov.",
                    bolgeler = setOf(Bolge.SAG_AYAK), kez = 3, farz = true),
        AbdestAdimi(baslik = "Sol ayak", metin = "Sol ayağını topuğunla birlikte aynı şekilde yıka.",
                    bolgeler = setOf(Bolge.SOL_AYAK), kez = 3, farz = true),
        AbdestAdimi(baslik = "Kelime-i şehadet",
                    metin = "Abdest bitti. Kıbleye dönüp “Eşhedü en lâ ilâhe illallâh ve eşhedü enne Muhammeden abdühû ve rasûlüh” demek güzeldir."),
    )

    val farzlar = listOf(
        "Yüzü bir kez yıkamak",
        "Kolları dirseklerle birlikte bir kez yıkamak",
        "Başın dörtte birini mesh etmek",
        "Ayakları topuklarla birlikte bir kez yıkamak",
    )

    val bozanlar = listOf(
        "Tuvalet ihtiyacı gidermek; önden ya da arkadan herhangi bir şey çıkması (yel dahil)",
        "Vücuttan kan, irin gibi bir şeyin çıkıp akması",
        "Ağız dolusu kusmak",
        "Uyumak (yaslanarak ya da uzanarak)",
        "Bayılmak, aklın gitmesi, sarhoşluk",
        "Rükûlu, secdeli bir namazda yanındakilerin duyacağı kadar gülmek",
    )

    fun hareket(id: String) = hareketler.first { it.id == id }
}
