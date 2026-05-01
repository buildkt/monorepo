# Add project specific ProGuard rules here.
# You can control the set of configuration files using the proguardFiles setting in build.gradle.

# Keep line numbers for crash reports
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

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
