import com.buildkt.conventions.localSetting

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

tasks.generateBuildConfig {
    packageName.set("com.buildkt.pricetrack.desktop")
    // The same setting as the Android app's (see `composition`). By default, the server on this machine
    val apiBaseUrl = localSetting("pricetrack.api.baseUrl", "PRICETRACK_API_BASE_URL") ?: "http://localhost:8080/"
    require(apiBaseUrl.endsWith("/")) { "pricetrack.api.baseUrl must end with '/': $apiBaseUrl" }
    stringFields.put("API_BASE_URL", apiBaseUrl)
}
