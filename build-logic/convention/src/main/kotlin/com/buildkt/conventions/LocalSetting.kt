package com.buildkt.conventions

import java.util.Properties
import org.gradle.api.Project

/**
 * A setting that isn't in source, such as an endpoint: [property] in the git-ignored `local.properties` at the
 * repository root, else [environmentVariable] (for CI), else `null`.
 */
fun Project.localSetting(property: String, environmentVariable: String): String? {
    val localProperties = Properties()
    rootProject.file("local.properties").takeIf { it.exists() }?.inputStream()?.use { localProperties.load(it) }
    return localProperties.getProperty(property) ?: providers.environmentVariable(environmentVariable).orNull
}
