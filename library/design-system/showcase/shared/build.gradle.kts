plugins {
    alias(libs.plugins.convention.kmp.compose.library)
}

kotlin {
    android {
        namespace = "com.buildkt.material3.showcase"
    }

    sourceSets {
        commonMain.dependencies {
            implementation(projects.library.designSystem.compose)
        }
    }
}

detekt {
    config.from("detekt.yml")
}
