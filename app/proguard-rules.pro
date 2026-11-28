# Smart Mirror Android - R8 / ProGuard Rules

# Preserve generic type signatures and annotations required by Retrofit & Gson
-keepattributes Signature, InnerClasses, EnclosingMethod
-keepattributes *Annotation*
-keepattributes SourceFile, LineNumberTable

# Keep all Retrofit/Gson API response & request DTOs (field names are mapped via reflection)
-keep class de.jendit.smartmirror.data.weather.** { *; }
-keep class de.jendit.smartmirror.data.vgn.** { *; }
-keep class de.jendit.smartmirror.data.news.** { *; }

# Keep Retrofit service interfaces and method signatures
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response
-keep,allowobfuscation,allowshrinking class kotlin.coroutines.Continuation
