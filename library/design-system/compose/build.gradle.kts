plugins {
    alias(libs.plugins.convention.kmp.compose.library)
}

kotlin {
    android {
        namespace = "com.buildkt.material3"
    }

    sourceSets {
        commonMain.dependencies {
            api(libs.cmp.runtime)
            api(libs.cmp.foundation)
            api(libs.cmp.ui)
            api(libs.cmp.material3)
            api(libs.cmp.material.icons.core)
            api(libs.cmp.material.icons.extended)
            api(libs.cmp.ui.tooling.preview)
            implementation(libs.compose.shimmer)
            implementation(libs.coil.compose)
            implementation(libs.coil.network.okhttp)
            implementation(libs.coil.svg)
        }
        androidMain.dependencies {
            // As api, because Android modules take their androidx Compose versions from here
            api(project.dependencies.platform(libs.androidx.compose.bom))
            api(libs.androidx.activity.compose)
            api(libs.androidx.core.ktx)
            api(libs.androidx.lifecycle.runtime.ktx)
        }
        getByName("desktopTest").dependencies {
            // Skiko's native library for this machine, to decode and draw images
            implementation(compose.desktop.currentOs)
        }
    }
}

dependencies {
    // Renders previews in Android Studio; consumers don't get it
    "androidRuntimeClasspath"(libs.androidx.ui.tooling)
}
