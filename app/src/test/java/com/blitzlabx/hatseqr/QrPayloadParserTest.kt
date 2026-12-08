package com.blitzlabx.hatseqr

import com.blitzlabx.hatseqr.domain.model.QrPayloadParser
import com.blitzlabx.hatseqr.domain.model.ScanType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QrPayloadParserTest {

    @Test
    fun `parses https url accurately`() {
        val parsed = QrPayloadParser.parse("https://blitz.devs.surf")
        assertEquals(ScanType.URL, parsed.scanType)
        assertEquals("https://blitz.devs.surf", parsed.displayValue)
        assertEquals("https://blitz.devs.surf", parsed.launchTarget)
    }

    @Test
    fun `parses domain without scheme as https url`() {
        val parsed = QrPayloadParser.parse("www.example.com")
        assertEquals(ScanType.URL, parsed.scanType)
        assertEquals("https://www.example.com", parsed.launchTarget)
    }

    @Test
    fun `parses plain text without launch target`() {
        val parsed = QrPayloadParser.parse("Hello from Haste!")
        assertEquals(ScanType.TEXT, parsed.scanType)
        assertEquals("Hello from Haste!", parsed.displayValue)
        assertNull(parsed.launchTarget)
    }

    @Test
    fun `parses wifi qr payload cleanly`() {
        val parsed = QrPayloadParser.parse("WIFI:T:WPA;S:HasteOffice;P:secret123;;")
        assertEquals(ScanType.WIFI, parsed.scanType)
        assertEquals("Wi-Fi: HasteOffice (Pass: secret123)", parsed.displayValue)
    }
}
