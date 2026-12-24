plugins {
    alias(libs.plugins.convention.kmp.compose.library)
}

kotlin {
    android {
        namespace = "com.buildkt.material3.showcase"

        // The showcase renders sample content to demo components, like a gallery of previews.
        lint { disable += "HardcodedUiText" }
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.library.designSystem.compose)
        }
    }
}

// The same for the desktop target
lint { disable += "HardcodedUiText" }
