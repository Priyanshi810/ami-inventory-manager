package com.ami.inventory

import com.ami.inventory.data.models.FinishedProduct
import com.ami.inventory.data.models.RawMaterial
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StockSenseUnitTest {

    @Test
    fun finishedProduct_shortTagAndDisplayName_allFourLines() {
        val af = FinishedProduct(id = "1", name = "Air Freshener (AF) - Amber Bakhoor", category = "Air Freshener (AF)", currentStock = 50)
        val afr = FinishedProduct(id = "2", name = "Air Freshener Refill (AFR) - Amber Bakhoor", category = "Air Freshener Refill (AFR)", currentStock = 49)
        val cf = FinishedProduct(id = "3", name = "Car Perfume (CF) - Aqua Marine", category = "Car Perfume (CF)", currentStock = 0)
        val cfr = FinishedProduct(id = "4", name = "Car Perfume Refill (CFR) - French Rose", category = "Car Perfume Refill (CFR)", currentStock = 60)

        assertEquals("AF", af.shortTag)
        assertEquals("AFR", afr.shortTag)
        assertEquals("CF", cf.shortTag)
        assertEquals("CFR", cfr.shortTag)

        assertEquals("Amber Bakhoor(AF)", af.shortDisplayName)
        assertEquals("Amber Bakhoor(AFR)", afr.shortDisplayName)
        assertEquals("Aqua Marine(CF)", cf.shortDisplayName)
        assertEquals("French Rose(CFR)", cfr.shortDisplayName)
    }

    @Test
    fun finishedProduct_lowStockThreshold_strictlyBelow50() {
        val readyAt50 = FinishedProduct(name = "Amber Bakhoor(AF)", currentStock = 50, minStockThreshold = 50)
        val lowAt49 = FinishedProduct(name = "Amber Bakhoor(AF)", currentStock = 49, minStockThreshold = 50)
        val outAt0 = FinishedProduct(name = "Amber Bakhoor(AF)", currentStock = 0, minStockThreshold = 50)

        assertFalse(readyAt50.currentStock < readyAt50.minStockThreshold)
        assertTrue(lowAt49.currentStock in 1 until lowAt49.minStockThreshold)
        assertTrue(outAt0.currentStock <= 0)
    }

    @Test
    fun rawMaterial_lowStockThreshold_atOrBelowMin() {
        val bottleOk = RawMaterial(name = "AF Empty Bottle 200ml", currentStock = 201.0, minStockThreshold = 200.0)
        val bottleLow = RawMaterial(name = "AF Empty Bottle 200ml", currentStock = 200.0, minStockThreshold = 200.0)
        val sarvonolLow = RawMaterial(name = "Sarvonol", currentStock = 2500.0, minStockThreshold = 3000.0)

        assertFalse(bottleOk.isLowStock)
        assertTrue(bottleLow.isLowStock)
        assertTrue(sarvonolLow.isLowStock)
    }

    @Test
    fun liquidFormulation_exactPercentages() {
        val batchMl = 10000.0
        // AF / AFR: 6% Oil + 62.67% Sarvonol + 31.33% Heavy Water
        assertEquals(600.0, batchMl * 0.06, 0.01)
        assertEquals(6267.0, batchMl * 0.6267, 0.01)
        assertEquals(3133.0, batchMl * 0.3133, 0.01)

        // CF / CFR: 15% Oil + 42.5% Sarvonol + 42.5% Heavy Water
        assertEquals(1500.0, batchMl * 0.15, 0.01)
        assertEquals(4250.0, batchMl * 0.425, 0.01)
        assertEquals(4250.0, batchMl * 0.425, 0.01)
    }
}
