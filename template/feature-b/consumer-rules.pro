# Consumer ProGuard Rules for Presentation Module (Feature B)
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
# Example: Keep ViewModel classes and Reducer classes
-keep class com.buildkt.feature.featureName.presentation.** { *; }

# Keep Composable functions (they may be accessed via reflection in some cases)
-keep @androidx.compose.runtime.Composable class *
-keep @androidx.compose.runtime.Composable function *

# Keep Intent, UiState, SideEffect, and Reducer classes used by MVI
-keep class * extends com.buildkt.feature.featureName.presentation.**Intent { *; }
-keep class * extends com.buildkt.feature.featureName.presentation.**UiState { *; }
-keep class * extends com.buildkt.feature.featureName.presentation.**SideEffect { *; }
-keep class * extends com.buildkt.feature.featureName.presentation.**Reducer { *; }

# Preserve annotations used by dependency injection and annotation processors
-keepattributes RuntimeVisibleAnnotations
-keepattributes RuntimeVisibleParameterAnnotations
-keepattributes EnclosingMethod
-keepattributes InnerClasses

# If using Hilt ViewModels, uncomment:
# -keep @dagger.hilt.android.lifecycle.HiltViewModel class * { *; }

# Keep navigation components
-keep class com.buildkt.feature.featureName.navigation.** { *; }

# If using Parcelable for navigation arguments, uncomment:
# -keep class * implements android.os.Parcelable {
#     public static final android.os.Parcelable$Creator *;
# }
