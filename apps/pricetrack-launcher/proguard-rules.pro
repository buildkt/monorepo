-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *

-keep class dagger.hilt.** { *; }
-keep class javax.inject.** { *; }

-keep class com.buildkt.mvi.** { *; }
-keep @com.buildkt.mvi.MviScreen class *
