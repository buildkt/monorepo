package com.buildkt.conventions

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import org.gradle.testfixtures.ProjectBuilder

class LocalSettingTest {

    private val root: File = createTempDirectory("local-setting").toFile()
    private val project = ProjectBuilder.builder().withProjectDir(root).build()

    /** Set on every machine, so it stands in for the CI variable. */
    private val variable = "PATH"

    @AfterTest
    fun tearDown() {
        root.deleteRecursively()
    }

    @Test
    fun `local properties win over the environment`() {
        root.resolve("local.properties").writeText("api.url=https://example.com/")

        assertEquals("https://example.com/", project.localSetting("api.url", variable))
    }

    @Test
    fun `without the property the environment is used`() {
        root.resolve("local.properties").writeText("sdk.dir=/sdk")

        assertEquals(System.getenv(variable), project.localSetting("api.url", variable))
    }

    @Test
    fun `a setting nobody made is null`() = assertNull(project.localSetting("api.url", "BUILDKT_NOT_SET"))
}
