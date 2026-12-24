plugins {
    alias(libs.plugins.convention.desktop.application)
}

dependencies {
    implementation(projects.library.designSystem.showcase.shared)

    testImplementation(libs.cmp.ui.test)
}

compose.desktop {
    application {
        mainClass = "com.buildkt.material3.showcase.desktop.MainKt"
    }
}

compose.resources {
    // Otherwise Compose names the package after the checkout folder
    packageOfResClass = "com.buildkt.material3.showcase.desktop.resources"
}
