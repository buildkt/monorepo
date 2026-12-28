plugins {
    alias(libs.plugins.convention.kmp.data)
}

kotlin {
    android {
        namespace = "com.buildkt.pricetrack.data"
    }

    sourceSets.named("desktopMain") {
        dependencies {
            // Keeps the key that encrypts the session's tokens
            implementation(libs.java.keyring)
        }
    }
}
