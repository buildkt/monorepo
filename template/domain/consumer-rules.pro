# Consumer ProGuard Rules for Domain Module
# 
# This file contains ProGuard rules that are merged into the consuming app's ProGuard configuration.
# These rules ensure that domain models, interfaces, and public APIs are not obfuscated when the app
# is minified, allowing proper runtime behavior.
#
# Rules in this file will be automatically included by any module that depends on this library.

# Keep domain model classes (data classes)
# Example: Keep all public constructors and fields of domain models
-keep class com.buildkt.feature.domain.** { *; }

# Keep repository interfaces to ensure implementations can be found via reflection (if needed)
-keep interface com.buildkt.feature.domain.repository.** { *; }

# Keep use case classes if they're used with dependency injection frameworks
# Example: Keep use case classes for Hilt/Dagger injection
-keep class com.buildkt.feature.domain.usecase.** { *; }

# Preserve annotations used by serialization or reflection libraries
-keepattributes RuntimeVisibleAnnotations
-keepattributes RuntimeVisibleParameterAnnotations

# If you use Kotlin data classes with reflection, uncomment:
# -keepclassmembers class * {
#     <fields>;
# }
