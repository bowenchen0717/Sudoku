# ProGuard / R8 Advanced Optimization Rules for Google Play Release Builds
# Maximum Optimization & Obfuscation Strategy

# =============================================================================
# 1. Advanced R8 Optimization & Repackaging Flags
# =============================================================================
-optimizationpasses 5
-allowaccessmodification
-repackageclasses ''
-dontusemixedcaseclassnames
-verbose

# Strip debug logging calls in production release builds to maximize code shrinking
-assumenosideeffects class android.util.Log {
    public static *** v(...);
    public static *** d(...);
    public static *** i(...);
}

# =============================================================================
# 2. Attributes & Annotations Preservation
# =============================================================================
-keepattributes Signature,InnerClasses,EnclosingMethod,*Annotation*
-keepattributes RuntimeVisibleAnnotations,RuntimeInvisibleAnnotations,RuntimeVisibleParameterAnnotations,RuntimeInvisibleParameterAnnotations,AnnotationDefault
-dontwarn sun.misc.Unsafe
-dontwarn java.lang.invoke.**

# Keep elements explicitly annotated with @Keep or @androidx.annotation.Keep
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep <fields>;
    @androidx.annotation.Keep <methods>;
}

# =============================================================================
# 3. AndroidX Room Persistence Library (Targeted Rules)
# =============================================================================
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }
-keepclassmembers class * {
    @androidx.room.* <fields>;
    @androidx.room.* <methods>;
}
-keep class * extends androidx.room.RoomDatabase { *; }
-keep class *_Impl { *; }
-dontwarn androidx.room.paging.**

# =============================================================================
# 4. Moshi JSON Deserialization & Codegen (Targeted Rules)
# =============================================================================
-keep class * extends com.squareup.moshi.JsonAdapter
-keep @com.squareup.moshi.JsonClass class * { *; }
-keepclassmembers class * {
    @com.squareup.moshi.Json <fields>;
}
-dontwarn com.squareup.moshi.**

# =============================================================================
# 5. Retrofit & OkHttp Networking (Targeted Rules)
# =============================================================================
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}
-dontwarn retrofit2.**
-dontwarn okhttp3.**
-dontwarn okio.**

# =============================================================================
# 6. Jetpack Compose, ViewModels & Kotlin Serialization
# =============================================================================
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}
-keepclassmembers class * {
    @kotlinx.serialization.SerialName <fields>;
}
-keepattributes *kotlin.Metadata*

