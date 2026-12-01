package com.livingroom.tvlauncher.data

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

enum class SolarPhase {
    DAY,
    SUNSET,
    NIGHT
}

object SolarPhaseCalculator {
    private const val SF_LAT = 37.7749
    private const val SF_LON = -122.4194

    fun currentPhase(epochMillis: Long = System.currentTimeMillis()): SolarPhase {
        val tz = TimeZone.getTimeZone("America/Los_Angeles")
        val cal = Calendar.getInstance(tz).apply { timeInMillis = epochMillis }
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val offsetMinutes = tz.getOffset(epochMillis) / 60000.0
        val currentMinutes = cal.get(Calendar.HOUR_OF_DAY) * 60.0 + cal.get(Calendar.MINUTE)

        val window = computeSunriseSunsetMinutes(dayOfYear, offsetMinutes)
            ?: return fallbackPhase(cal.get(Calendar.HOUR_OF_DAY))

        val (sunriseMin, sunsetMin) = window
        return classifyPhase(currentMinutes, sunriseMin, sunsetMin)
    }

    fun classifyPhase(currentMinutes: Double, sunriseMinutes: Double, sunsetMinutes: Double): SolarPhase {
        val sunsetWindowStart = sunsetMinutes - 35.0
        val sunsetWindowEnd = sunsetMinutes + 40.0
        return when {
            currentMinutes in sunsetWindowStart..sunsetWindowEnd -> SolarPhase.SUNSET
            currentMinutes >= (sunriseMinutes + 15.0) && currentMinutes < sunsetWindowStart -> SolarPhase.DAY
            else -> SolarPhase.NIGHT
        }
    }

    private fun computeSunriseSunsetMinutes(dayOfYear: Int, utcOffsetMinutes: Double): Pair<Double, Double>? {
        // NOAA simplified solar position equations
        val gamma = (2.0 * Math.PI / 365.0) * (dayOfYear - 1.0)
        val eqTime = 229.18 * (
            0.000075 +
                0.001868 * cos(gamma) -
                0.032077 * sin(gamma) -
                0.014615 * cos(2.0 * gamma) -
                0.040849 * sin(2.0 * gamma)
            )
        val decl = 0.006918 -
            0.399912 * cos(gamma) +
            0.070257 * sin(gamma) -
            0.006758 * cos(2.0 * gamma) +
            0.000907 * sin(2.0 * gamma) -
            0.002697 * cos(3.0 * gamma) +
            0.00148 * sin(3.0 * gamma)

        val latRad = Math.toRadians(SF_LAT)
        val zenithRad = Math.toRadians(90.833)
        val cosHa = (cos(zenithRad) / (cos(latRad) * cos(decl))) - (tan(latRad) * tan(decl))
        if (cosHa < -1.0 || cosHa > 1.0) return null

        val haDeg = Math.toDegrees(acos(cosHa))
        val sunrise = 720.0 - 4.0 * (SF_LON + haDeg) - eqTime + utcOffsetMinutes
        val sunset = 720.0 - 4.0 * (SF_LON - haDeg) - eqTime + utcOffsetMinutes
        return floor(sunrise) to floor(sunset)
    }

    private fun fallbackPhase(hour24: Int): SolarPhase {
        return when (hour24) {
            in 7..16 -> SolarPhase.DAY
            in 17..19 -> SolarPhase.SUNSET
            else -> SolarPhase.NIGHT
        }
    }
}
