package com.clinic.copilot

import com.clinic.copilot.core.session.AppPreferences
import org.junit.Assert.assertEquals
import org.junit.Test

class AppPreferencesUrlTest {

    @Test
    fun normalizeBaseUrl_addsSchemeAndTrailingSlash() {
        assertEquals("http://10.0.2.2:8080/", AppPreferences.normalizeBaseUrl("10.0.2.2:8080"))
        assertEquals("http://192.168.1.50:8080/", AppPreferences.normalizeBaseUrl("http://192.168.1.50:8080"))
        assertEquals("https://api.clinic.tn/", AppPreferences.normalizeBaseUrl("https://api.clinic.tn/"))
        assertEquals(AppPreferences.DEFAULT_GATEWAY_URL, AppPreferences.normalizeBaseUrl("   "))
    }
}
