package com.buildkt.habittrack.composition.dependencies

import android.content.Context
import androidx.annotation.XmlRes
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.test.platform.app.InstrumentationRegistry
import com.buildkt.habittrack.composition.R
import kotlin.test.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.xmlpull.v1.XmlPullParser

/**
 * What Android's backup leaves out. A wrong path would do nothing, without an error. That the rest is restored can only
 * be tested on a device: see the README.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36]) // The newest SDK Robolectric 4.16 emulates
class BackupRulesTest {

    private val context: Context = InstrumentationRegistry.getInstrumentation().targetContext

    /** Each rule: the tag it is in, its own, and the file it is about. */
    private fun rules(@XmlRes id: Int): List<Triple<String, String, String>> = buildList {
        context.resources.getXml(id).use { parser ->
            val parents = ArrayDeque<String>()
            while (parser.next() != XmlPullParser.END_DOCUMENT) {
                when (parser.eventType) {
                    XmlPullParser.START_TAG -> {
                        parser.getAttributeValue(null, "path")?.let { path ->
                            assertEquals("file", parser.getAttributeValue(null, "domain"))
                            add(Triple(parents.last(), parser.name, context.filesDir.resolve(path).path))
                        }
                        parents.addLast(parser.name)
                    }
                    XmlPullParser.END_TAG -> parents.removeLast()
                }
            }
        }
    }

    @Test
    fun `only the running timer is left out`() {
        val timerFile = context.preferencesDataStoreFile(LocalModule.TIMER_NAME).path

        assertEquals(
            listOf(
                Triple("cloud-backup", "exclude", timerFile),
                Triple("device-transfer", "exclude", timerFile),
            ),
            rules(R.xml.habittrack_data_extraction_rules),
        )
        assertEquals(
            listOf(Triple("full-backup-content", "exclude", timerFile)),
            rules(R.xml.habittrack_backup_rules),
        )
    }
}
