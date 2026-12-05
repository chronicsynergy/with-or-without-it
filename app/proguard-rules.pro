# R8 / ProGuard retention rules for WITH_OR_WITHOUT_IT Release builds (`ENG-M5`, `isMinifyEnabled = true`)
# Retains kotlinx.serialization `@Serializable` models (`com.chronicsynergy.withorwithoutit.**` and
# `com.google.firebase.ai.**`) and Firebase BoM 35.2.0 runtime/reflection entrypoints.

-keepattributes *Annotation*, InnerClasses, Signature, RuntimeVisibleAnnotations
-dontnote kotlinx.serialization.AnnotationsKt

# kotlinx.serialization runtime & generated serializers (R8 full mode)
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}

-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static <1>$Companion Companion;
}

-if @kotlinx.serialization.Serializable class ** {
    static **$* *;
}
-keepnames class <2>$$<3>

-if @kotlinx.serialization.Serializable class **
-keep class <1>$$serializer { *; }

-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    !static <fields>;
}

-keep @kotlinx.serialization.Serializable class com.chronicsynergy.withorwithoutit.** { *; }
-keep,includedescriptorclasses class com.chronicsynergy.withorwithoutit.**$$serializer { *; }
-keepclassmembers class com.chronicsynergy.withorwithoutit.** {
    *** Companion;
    static *** INSTANCE;
}
-keepclasseswithmembers class com.chronicsynergy.withorwithoutit.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keepclassmembers enum com.chronicsynergy.withorwithoutit.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Google Firebase BoM 35.2.0 (`firebase-ai`, `firebase-appcheck`, `firebase-firestore`, `firebase-config`)
-if @kotlinx.serialization.Serializable class com.google.firebase.**
-keep,allowobfuscation class <1> { *; }

-keep @androidx.annotation.Keep class com.google.firebase.** { *; }
-keep class * implements com.google.firebase.components.ComponentRegistrar {
    <init>();
    java.util.List getComponents();
}
-keep class com.google.firebase.provider.FirebaseInitProvider { *; }
-keep class com.google.firebase.FirebaseApp { *; }
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.appcheck.** { *; }
-keep class com.google.firebase.firestore.FirebaseFirestore { *; }
-keep class com.google.firebase.remoteconfig.FirebaseRemoteConfig { *; }
