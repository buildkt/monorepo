# BuildKT App ProGuard Rules
# Add project specific ProGuard rules here.

# ---------------------------------
# Keep annotations for reflection
# ---------------------------------
-keepattributes *Annotation*
-keepattributes Signature
-keepattributes SourceFile,LineNumberTable

# ---------------------------------
# Kotlin
# ---------------------------------
-dontwarn kotlin.**
-keep class kotlin.Metadata { *; }
-keepclassmembers class kotlin.Metadata {
    public <methods>;
}

# ---------------------------------
# Coroutines
# ---------------------------------
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.** {
    volatile <fields>;
}

# ---------------------------------
# Room
# ---------------------------------
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.paging.**

# ---------------------------------
# Hilt
# ---------------------------------
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper { *; }

# ---------------------------------
# Navigation Compose
# ---------------------------------
-keepnames class * extends android.os.Parcelable
-keepnames class * extends java.io.Serializable

# ---------------------------------
# Compose
# ---------------------------------
-keep class androidx.compose.runtime.** { *; }
-dontwarn androidx.compose.**

# ---------------------------------
# Domain Models (keep for serialization if needed)
# ---------------------------------
# -keep class com.buildkt.**.domain.** { *; }

# ---------------------------------
# Debugging - Remove for production
# ---------------------------------
# -keepattributes SourceFile,LineNumberTable
# -renamesourcefileattribute SourceFile
