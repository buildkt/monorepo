# Consumer ProGuard Rules for Habit Module
#
# This file contains ProGuard rules that are merged into the consuming app's ProGuard configuration.
# These rules ensure that Compose UI components, ViewModels, and presentation layer classes
# are not obfuscated when the app is minified.
#
# Rules in this file will be automatically included by any module that depends on this library.

# Keep Compose preview functions (they're used during development)
-keep @androidx.compose.ui.tooling.preview.Preview class *
-keep @androidx.compose.ui.tooling.preview.Preview function *

# Keep ViewModels and MVI architecture components
-keep class com.buildkt.feature.habit.presentation.** { *; }

# Keep Composable functions
-keep @androidx.compose.runtime.Composable class *
-keep @androidx.compose.runtime.Composable function *

# Preserve annotations used by dependency injection and annotation processors
-keepattributes RuntimeVisibleAnnotations
-keepattributes RuntimeVisibleParameterAnnotations
-keepattributes EnclosingMethod
-keepattributes InnerClasses
