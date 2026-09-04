package com.buildkt.conventions

import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType

class KotlinDomainPlugin : Plugin<Project> {

    override fun apply(project: Project) {
        val libs = project.extensions.getByType<VersionCatalogsExtension>().named("libs")

        project.plugins.apply("convention.kotlin.library")

        project.dependencies {
            add("implementation", libs.findLibrary("kotlinx.coroutines.core").get())
        }
    }
}
