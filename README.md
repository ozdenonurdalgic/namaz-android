# Namaz — Android

iOS sürümünün (`../namaz-uygulamasi`) Kotlin + Jetpack Compose çevirisi. Çevrimdışı, ağ izni yok.

## Derleme
`bash derle.sh` — APK'yı derler (JDK 21). USB ile bağlı bir Android telefon varsa yükleyip açar,
yoksa `app/build/outputs/apk/debug/app-debug.apk` dosyasını telefona atıp kurabilirsin
(bilinmeyen kaynaklardan yükleme izni gerekir).

Minimum Android 8.0 (API 26) · hedef API 35.

## Veri iOS ile ortak
- `app/src/main/assets/*.json` → `../namaz-uygulamasi/arac/veri_uret.py` iki uygulamaya birden yazar.
- `Sabit.kt` (hareketler, adımlar, vakitler, abdest) → `python3 arac/sabit_uret.py` iOS kaynağından üretir.
- `Poz.kt` ve `Figur.kt` iOS'taki `Poz.swift` / `Figur.swift` ile aynı sayıları ve çizim kurallarını kullanır;
  birinde duruş değişirse diğerine de işlenmeli.
