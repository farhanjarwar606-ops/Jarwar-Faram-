package com.example

import com.example.util.CryptoUtil
import com.example.util.CurrencyUtil
import com.example.util.DateUtil
import com.example.util.WeightUtil
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KhataAccountingTest {

    @Test
    fun testWeightConversions() {
        // 1 Mann = 40 Kg
        assertEquals(40.0, WeightUtil.toTotalKg(1.0, 0.0), 0.001)
        assertEquals(420.0, WeightUtil.toTotalKg(10.0, 20.0), 0.001)
        assertEquals(10.5, WeightUtil.toTotalMann(420.0), 0.001)

        val (mann, kg) = WeightUtil.toMannAndKg(420.0)
        assertEquals(10, mann)
        assertEquals(20.0, kg, 0.001)

        val (mannZero, kgZero) = WeightUtil.toMannAndKg(0.0)
        assertEquals(0, mannZero)
        assertEquals(0.0, kgZero, 0.001)
    }

    @Test
    fun testBillAmountCalculation() {
        // 10 Mann 20 Kg at Rs 8000 per Mann
        // 10.5 Mann * 8000 = Rs 84,000
        val totalKg = WeightUtil.toTotalKg(10.0, 20.0)
        val billTotal = WeightUtil.calculateTotalAmount(totalKg, 8000.0)
        assertEquals(84000.0, billTotal, 0.001)

        // 50/50 Gross Splits
        val farmerGross = billTotal * 0.50
        val zamindarGross = billTotal * 0.50
        assertEquals(42000.0, farmerGross, 0.001)
        assertEquals(42000.0, zamindarGross, 0.001)

        // Mazdoori 50/50 Deductions
        val mazdooriTotal = 4000.0
        val farmerMazdooriShare = mazdooriTotal * 0.50
        val zamindarMazdooriShare = mazdooriTotal * 0.50
        assertEquals(2000.0, farmerMazdooriShare, 0.001)
        assertEquals(2000.0, zamindarMazdooriShare, 0.001)

        // Net from Bill
        val farmerNetBill = farmerGross - farmerMazdooriShare
        val zamindarNetBill = zamindarGross - zamindarMazdooriShare
        assertEquals(40000.0, farmerNetBill, 0.001)
        assertEquals(40000.0, zamindarNetBill, 0.001)
    }

    @Test
    fun testCryptoUtilHashing() {
        val password = "SecureFarmPassword123"
        val hash = CryptoUtil.hashSha256(password)
        assertTrue(hash.isNotBlank())
        assertEquals(64, hash.length) // SHA-256 produces 64 hex characters

        // Verification
        assertTrue(CryptoUtil.verify(password, hash))
        assertFalse(CryptoUtil.verify("WrongPassword", hash))
    }

    @Test
    fun testCurrencyFormatting() {
        assertEquals("Rs 84,000", CurrencyUtil.formatRs(84000.0))
        assertEquals("Rs 0", CurrencyUtil.formatRs(0.0))
    }

    @Test
    fun testDateFormatting() {
        val timestamp = 1772345678000L
        val formatted = DateUtil.formatDate(timestamp)
        assertTrue(formatted.isNotBlank())
    }
}
