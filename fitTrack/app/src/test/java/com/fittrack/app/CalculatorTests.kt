package com.fittrack.app

import com.fittrack.app.utils.*
import org.junit.Assert.*
import org.junit.Test

class CalorieCalculatorTest {

    @Test
    fun `calories are zero for zero steps`() {
        val cal = CalorieCalculator.calculate(steps = 0)
        assertEquals(0f, cal, 0.001f)
    }

    @Test
    fun `calories increase with steps`() {
        val cal100  = CalorieCalculator.calculate(steps = 100)
        val cal1000 = CalorieCalculator.calculate(steps = 1000)
        assertTrue(cal1000 > cal100)
    }

    @Test
    fun `heavier person burns more calories`() {
        val light = CalorieCalculator.calculate(steps = 5000, weightKg = 60f)
        val heavy = CalorieCalculator.calculate(steps = 5000, weightKg = 90f)
        assertTrue(heavy > light)
    }

    @Test
    fun `running burns more than walking same steps`() {
        val walking = CalorieCalculator.calculate(steps = 5000, met = 3.5f, weightKg = 70f)
        val running = CalorieCalculator.calculate(steps = 5000, met = 7.0f, weightKg = 70f)
        assertTrue(running > walking)
    }
}

class DistanceCalculatorTest {

    @Test
    fun `zero steps yields zero distance`() {
        assertEquals(0f, DistanceCalculator.fromSteps(0), 0.001f)
    }

    @Test
    fun `10000 steps at default stride is approximately 7_6km`() {
        val dist = DistanceCalculator.fromSteps(10_000, 0.762f)
        assertEquals(7620f, dist, 1f)
    }

    @Test
    fun `stride length estimation is reasonable`() {
        val stride = DistanceCalculator.estimatedStrideLength(170f)
        assertTrue(stride in 0.6f..0.85f)
    }

    @Test
    fun `format under 1km shows metres`() {
        val result = DistanceCalculator.format(500f)
        assertTrue(result.contains("m") && !result.contains("km"))
    }

    @Test
    fun `format over 1km shows kilometres`() {
        val result = DistanceCalculator.format(2500f)
        assertTrue(result.contains("km"))
    }
}

class PaceCalculatorTest {

    @Test
    fun `zero distance returns zero pace`() {
        assertEquals(0, PaceCalculator.secPerKm(60_000L, 0f))
    }

    @Test
    fun `1km in 10 minutes is 600 sec per km`() {
        val pace = PaceCalculator.secPerKm(
            elapsedMs  = 10 * 60 * 1000L,
            distanceM  = 1000f
        )
        assertEquals(600, pace)
    }

    @Test
    fun `format produces MM colon SS`() {
        val formatted = PaceCalculator.format(375) // 6:15
        assertEquals("6:15", formatted)
    }

    @Test
    fun `format zero returns dashes`() {
        assertEquals("--:--", PaceCalculator.format(0))
    }
}
