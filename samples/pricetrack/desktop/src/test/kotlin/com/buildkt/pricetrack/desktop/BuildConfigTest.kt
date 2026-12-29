package com.buildkt.pricetrack.desktop

import java.net.URI
import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class BuildConfigTest {

    /** Whatever this machine or CI sets it to. */
    @Test
    fun `the API's address is a URL that paths can be added to`() {
        assertNotNull(URI(BuildConfig.API_BASE_URL).host)
        assertTrue(BuildConfig.API_BASE_URL.endsWith("/"))
    }
}
