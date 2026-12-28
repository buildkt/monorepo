plugins {
    alias(libs.plugins.convention.desktop.application)
}

compose.desktop {
    application {
        mainClass = "com.buildkt.pricetrack.desktop.MainKt"
    }
}

compose.resources {
    // Otherwise Compose names the package after the checkout folder
    packageOfResClass = "com.buildkt.pricetrack.desktop.resources"
}
