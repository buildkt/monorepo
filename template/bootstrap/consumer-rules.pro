# Consumer ProGuard Rules for Bootstrap Module
#
# This file contains ProGuard rules that are merged into the consuming app's ProGuard configuration.
# The bootstrap module aggregates domain, data, and presentation modules, so it typically
# re-exports their public APIs. These rules ensure the aggregated APIs are preserved.
#
# Rules in this file will be automatically included by any module that depends on this library.

# Keep all public APIs exposed by this bootstrap module
-keep class com.buildkt.feature.bootstrap.** { *; }

# Preserve navigation components if exposed
-keep class com.buildkt.feature.bootstrap.navigation.** { *; }

# Preserve annotations used by dependency injection (Hilt/Dagger)
-keepattributes RuntimeVisibleAnnotations
-keepattributes RuntimeVisibleParameterAnnotations
-keepattributes EnclosingMethod
-keepattributes InnerClasses

# Keep classes annotated with @HiltAndroidApp or @AndroidEntryPoint
# -keep @dagger.hilt.android.lifecycle.HiltViewModel class * { *; }
# -keep @dagger.hilt.android.AndroidEntryPoint class * { *; }
