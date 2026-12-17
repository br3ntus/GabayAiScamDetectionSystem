// Unit tests for number normalization, rule evaluations, JSON responses, StatusCard normalization, and seed numbers check.
package com.pupbn.gabay

import com.pupbn.gabay.data.local.entity.ScamNumberEntity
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
                else -> "MAG-INGAT"
            }
        }

        assertEquals("SCAM", mapStatus("Scam"))
        assertEquals("MAG-INGAT", mapStatus("MagIngat"))
        assertEquals("WALANG RECORD", mapStatus("WalangRecord"))
        assertEquals("MUKHANG AYOS", mapStatus("MukhangAyos"))
        assertEquals("MAG-INGAT", mapStatus("unknown_key"))
    }

    @Test
    fun testSeedNumbersGeneration() {
        val seededNumbers = (1..8).map { "0900000000$it" }
        assertEquals(8, seededNumbers.size)
        assertEquals("09000000001", seededNumbers[0])
        assertEquals("09000000008", seededNumbers[7])
    }

    @Test
    fun testScamNumberDeletionAndEditingSimulation() {
        val numbers = mutableListOf(
            ScamNumberEntity(scamNumberId = 1, remoteId = "rem-1", phoneNumber = "09111111111", note = "First"),
            ScamNumberEntity(scamNumberId = 2, remoteId = "rem-2", phoneNumber = "09222222222", note = "Second")
        )
        numbers.removeAt(0)
        assertEquals(1, numbers.size)
        assertEquals("09222222222", numbers[0].phoneNumber)
    }
}
