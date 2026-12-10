plugins {
    alias(libs.plugins.convention.desktop.application)
}

dependencies {
    implementation(projects.samples.pricetrack.feature.supermarketList)
}

compose.desktop {
    application {
        mainClass = "com.buildkt.pricetrack.desktop.MainKt"
    }
}
