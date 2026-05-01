# Consumer ProGuard Rules for Data Module
#
# This file contains ProGuard rules that are merged into the consuming app's ProGuard configuration.
# These rules ensure that data layer implementations, DTOs, and data sources are not obfuscated.
#
# Rules in this file will be automatically included by any module that depends on this library.

# Domain models (pure JVM module :template:domain — rules live here so release R8 still keeps them)
-keep class com.buildkt.feature.domain.** { *; }
-keep interface com.buildkt.feature.domain.repository.** { *; }

# Keep repository implementations
# Example: Keep the repository implementation class
-keep class com.buildkt.feature.data.RepositoryImpl { *; }

# Keep data source interfaces and implementations
-keep interface com.buildkt.feature.data.** { *; }
-keep class com.buildkt.feature.data.cache.** { *; }
-keep class com.buildkt.feature.data.remote.** { *; }

# Keep DTOs (Data Transfer Objects) for serialization
# If using Retrofit, Gson, or similar libraries, these need to be preserved
-keep class com.buildkt.feature.data.**Dto { *; }
-keep class com.buildkt.feature.data.**DTO { *; }

# Preserve annotations used by serialization libraries (Gson, Moshi, etc.)
-keepattributes RuntimeVisibleAnnotations
-keepattributes RuntimeVisibleParameterAnnotations
-keepattributes Signature
-keepattributes *Annotation*

# If using Room database, uncomment the following:
# -keep class * extends androidx.room.RoomDatabase
# -keep @androidx.room.Entity class *
# -keep @androidx.room.Dao interface *

# If using Retrofit, keep service interfaces
# -keep interface com.buildkt.feature.data.remote.**Service { *; }

# If using OkHttp, keep the response models
# -keep class okhttp3.Response { *; }
