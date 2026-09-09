# Merged into apps that minify — Android library wiring for the electronics flow.

-keepattributes SourceFile,LineNumberTable

-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *

-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.internal.managers.ComponentSupplier { *; }

-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.SerializationKt

-keep class com.buildkt.mvi.** { *; }
-keep @com.buildkt.mvi.MviScreen class *
