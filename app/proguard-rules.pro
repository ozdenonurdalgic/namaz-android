# kotlinx.serialization: @Serializable sınıflarının üreteçleri korunmalı
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class com.ozden.kelimemeal.** {
    *** Companion;
}
-keepclasseswithmembers class com.ozden.kelimemeal.** {
    kotlinx.serialization.KSerializer serializer(...);
}
