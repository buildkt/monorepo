package com.buildkt.conventions

import com. vanniktech.maven.publish.MavenPublishBaseExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure

/**
 * Publishes a library to Maven Central, signed, with the shared buildkt POM.
 *
 * Coordinates come from Gradle properties, so a library family keeps its group and version in one
 * `gradle.properties` next to its modules (see `library/mvi/gradle.properties`):
 * - `GROUP`: Maven group ID
 * - `VERSION_NAME`: version, bumped once per release for the whole family
 *
 * The artifact ID is the module name. Each module sets its own POM `name` and `description`:
 *
 * ```kotlin
 * mavenPublishing {
 *     pom {
 *         name = "MVI Core Library"
 *         description = "..."
 *     }
 * }
 * ```
 */
class PublishingPlugin : Plugin<Project> {

    override fun apply(project: Project) = with(project) {
        pluginManager.apply("com.vanniktech.maven.publish")

        group = requiredProperty("GROUP")
        version = requiredProperty("VERSION_NAME")

        extensions.configure<MavenPublishBaseExtension> {
            publishToMavenCentral()
            signAllPublications()

            coordinates(groupId = group.toString(), artifactId = name, version = version.toString())

            pom {
                inceptionYear.set("2025")
                url.set("https://github.com/buildkt/mvi/")
                licenses {
                    license {
                        name.set("The Apache License, Version 2.0")
                        url.set("https://www.apache.org/licenses/LICENSE-2.0.txt")
                        distribution.set("repo")
                    }
                }
                developers {
                    developer {
                        id.set("buildkt")
                        name.set("Matias Del Bel")
                        email.set("matiasdelbel@gmail.com")
                        organization.set("build kt")
                        organizationUrl.set("https://github.com/buildkt/")
                    }
                }
                scm {
                    url.set("https://github.com/buildkt/mvi/")
                    connection.set("scm:git:git://github.com/buildkt/mvi.git")
                    developerConnection.set("scm:git:ssh://git@github.com/buildkt/mvi.git")
                }
            }
        }
    }

    private fun Project.requiredProperty(name: String): String =
        checkNotNull(findProperty(name)?.toString()?.takeIf { it.isNotBlank() }) {
            "$path applies convention.publishing but the Gradle property '$name' is not set. " +
                "Add it to the gradle.properties of the library family (for example library/mvi/gradle.properties)."
        }
}
