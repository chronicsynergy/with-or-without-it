# Keep kotlinx.serialization generated serializers
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt

-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.chronicsynergy.withorwithoutit.**$$serializer { *; }
-keepclassmembers class com.chronicsynergy.withorwithoutit.** {
    *** Companion;
}
-keepclasseswithmembers class com.chronicsynergy.withorwithoutit.** {
    kotlinx.serialization.KSerializer serializer(...);
}
