package com.livingroom.tvlauncher.data

import org.junit.Assert.assertEquals
import org.junit.Test

class SolarPhaseCalculatorTest {

    @Test
    fun classifiesDaySunsetAndNightCorrectly() {
        val sunrise = 6 * 60.0 + 45.0
        val sunset = 17 * 60.0 + 15.0

        assertEquals(SolarPhase.DAY, SolarPhaseCalculator.classifyPhase(12 * 60.0, sunrise, sunset))
        assertEquals(SolarPhase.SUNSET, SolarPhaseCalculator.classifyPhase(17 * 60.0 + 10.0, sunrise, sunset))
        assertEquals(SolarPhase.NIGHT, SolarPhaseCalculator.classifyPhase(22 * 60.0, sunrise, sunset))
        assertEquals(SolarPhase.NIGHT, SolarPhaseCalculator.classifyPhase(2 * 60.0, sunrise, sunset))
    }
}
