// Unit tests for number normalization, rule evaluations, JSON responses, and StatusCard state normalization in Gabay.
package com.pupbn.gabay

import org.junit.Assert.assertEquals
import org.junit.Test

class GabayUnitTests {

    @Test
    fun testPhoneNumberNormalization() {
        val raw1 = "+63 917-123-4567"
        val normalized1 = normalizePhoneNumber(raw1)
        assertEquals("09171234567", normalized1)

        val raw2 = "639171234567"
        val normalized2 = normalizePhoneNumber(raw2)
        assertEquals("09171234567", normalized2)
    }

    private fun normalizePhoneNumber(raw: String): String {
        var cleaned = raw.replace(Regex("[\\s\\-\\(\\)]"), "")
        if (cleaned.startsWith("+63")) {
            cleaned = "0" + cleaned.substring(3)
        } else if (cleaned.startsWith("63") && cleaned.length == 12) {
            cleaned = "0" + cleaned.substring(2)
        }
        return cleaned
    }

    @Test
    fun testGeminiJsonExtraction() {
        val rawAiOutput = "```json\n{\"label\":\"Scam\",\"reason_fil\":\"Humihingi ng OTP ang mensahe.\"}\n```"
        val cleanedJson = rawAiOutput.replace("```json", "").replace("```", "").trim()
        assertEquals("{\"label\":\"Scam\",\"reason_fil\":\"Humihingi ng OTP ang mensahe.\"}", cleanedJson)
    }

    @Test
    fun testStatusCardKeyNormalization() {
        fun mapStatus(key: String): String {
            val normalized = key.lowercase().replace(Regex("[\\s-]"), "")
            return when (normalized) {
                "scam" -> "SCAM"
                "magingat" -> "MAG-INGAT"
                "walangrecord" -> "WALANG RECORD"
                "mukhangayos" -> "MUKHANG AYOS"
                else -> "MAG-INGAT" // Unrecognized key must show MAG-INGAT, never MUKHANG AYOS
            }
        }

        assertEquals("SCAM", mapStatus("Scam"))
        assertEquals("SCAM", mapStatus("scam"))
        assertEquals("MAG-INGAT", mapStatus("MagIngat"))
        assertEquals("MAG-INGAT", mapStatus("mag-ingat"))
        assertEquals("WALANG RECORD", mapStatus("WalangRecord"))
        assertEquals("WALANG RECORD", mapStatus("WALANG RECORD"))
        assertEquals("WALANG RECORD", mapStatus("walang-record"))
        assertEquals("MUKHANG AYOS", mapStatus("MukhangAyos"))
        assertEquals("MUKHANG AYOS", mapStatus("mukhangayos"))
        assertEquals("MAG-INGAT", mapStatus("unknown_key"))
        assertEquals("MAG-INGAT", mapStatus(""))
    }
}
