import re
I="/Users/kemal/islami ogrenme/namaz-uygulamasi/Namaz/Model/"
nm=open(I+"Namaz.swift").read(); ab=open(I+"Abdest.swift").read()
STR=re.compile(r'"(?:[^"\\]|\\.)*"')
def snake(n): return re.sub(r'([A-Z])',r'_\1',n).upper()
POZ={"ayakta","tekbir","kiyam","ruku","secde","oturus","selam","abdest"}
BOL={"eller","agiz","burun","yuz","sagKol","solKol","bas","kulakBoyun","sagAyak","solAyak"}
def blok(src, bas):
    i=src.index(bas)+len(bas)-1  # at '['
    d=0; j=i; ins=False
    while True:
        c=src[j]
        if c=='"' and src[j-1]!='\\': ins=not ins
        elif not ins:
            if c=='[': d+=1
            elif c==']':
                d-=1
                if d==0: return src[i:j+1]
        j+=1
def kt(s):
    s=re.sub(r'\("([^"]*)", (\d+)\)', r'"\1" to \2', s)
    out=[]; last=0
    for m in STR.finditer(s):
        out.append(('k',s[last:m.start()])); out.append(('s',m.group())); last=m.end()
    out.append(('k',s[last:]))
    res=""
    for t,x in out:
        if t=='s': res+=x.replace('$','\\$'); continue
        x=re.sub(r'\b(\w+): ', r'\1 = ', x)
        def en(m):
            n=m.group(1)
            if n in POZ: return "PozAdi."+n.upper()
            if n in BOL: return "Bolge."+snake(n)
            return m.group(0)
        x=re.sub(r'(?<![\w"])\.([a-z]\w*)', en, x)
        x=x.replace('[','listOf(').replace(']',')')
        res+=x
    res=res.replace('bolgeler = listOf(','bolgeler = setOf(')
    return res
parcalar={
 "hareketler": blok(nm,"static let hepsi: [Hareket] = ["),
 "adimlar": blok(nm,"static let ikiRekat: [Adim] = ["),
 "vakitler": blok(nm,"static let hepsi: [Vakit] = ["),
 "vakitNotlari": blok(nm,"static let notlar: [String] = ["),
 "abdestAdimlari": blok(ab,"static let adimlar: [AbdestAdimi] = ["),
 "farzlar": blok(ab,"static let farzlar = ["),
 "bozanlar": blok(ab,"static let bozanlar = ["),
}
k='''package com.ozden.namaz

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
'''
for ad,b in parcalar.items():
    k+=f"    val {ad} = {kt(b)}\n\n"
k=k.rstrip()+"\n\n    fun hareket(id: String) = hareketler.first { it.id == id }\n}\n"
k=re.sub(r'listOf\(\n', 'listOf(\n', k)
open("/Users/kemal/islami ogrenme/namaz-android/app/src/main/java/com/ozden/namaz/Sabit.kt","w").write(k)
