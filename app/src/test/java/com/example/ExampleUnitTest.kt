package com.example

import com.example.util.Formatters
import com.example.util.WhoGrowthStandards
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun currencyAndWhoStandardsWorkCorrectly() {
        val idr = Formatters.formatCurrency(1_500_000L, "IDR")
        assertTrue(idr.startsWith("Rp "))

        val hash1 = Formatters.sha256("1234")
        val hash2 = Formatters.sha256("1234")
        assertEquals(hash1, hash2)
        assertTrue(hash1.length == 64)

        val weightStatus = WhoGrowthStandards.evaluateWeightStatus("L", 12.0, 9.6)
        assertTrue(weightStatus.contains("optimal"))
    }
}
