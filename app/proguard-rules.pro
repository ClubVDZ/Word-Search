# Keep kotlinx.serialization generated serializers.
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.**
-keepclassmembers class **$$serializer { *; }
-keepclasseswithmembers class com.clubvdz.wordsearch.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.clubvdz.wordsearch.**$$serializer { *; }

# Google Mobile Ads SDK handles its own keep rules via consumer ProGuard files.
