# Merged into apps that minify (e.g. showcase) — this module is an Android library, not a standalone APK.

-keepattributes SourceFile,LineNumberTable

# Room
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *

# Hilt
-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ComponentSupplier { *; }

# Kotlin serialization (if used)
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.SerializationKt

# MVI
-keep class com.buildkt.mvi.** { *; }
-keep @com.buildkt.mvi.MviScreen class *
