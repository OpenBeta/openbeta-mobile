-keepattributes SourceFile,LineNumberTable

-dontwarn org.slf4j.impl.StaticLoggerBinder

-keep class * implements io.ktor.client.HttpClientEngineContainer { <init>(); }

-keep enum io.openbeta.data.climb.Type { *; }
-keep enum io.openbeta.data.tick.TickStyle { *; }
-keep enum io.openbeta.data.tick.AttemptType { *; }
-keep enum io.openbeta.features.imageviewer.Source { *; }
-keep enum io.openbeta.features.gallery.Source { *; }
-keep enum io.openbeta.features.area.edit.EditAreaContentType { *; }
-keep enum io.openbeta.features.climb.edit.EditClimbContentType { *; }

# MapLibre Native rules - keep JNI methods and native classes
-keep class org.maplibre.android.** { *; }
-keepclassmembers class org.maplibre.android.** { *; }
-keep class com.mapbox.mapboxsdk.** { *; }
-keepclassmembers class com.mapbox.mapboxsdk.** { *; }

# Keep native methods
-keepclasseswithmembernames class * {
    native <methods>;
}
