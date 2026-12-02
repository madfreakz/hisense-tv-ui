package com.livingroom.tvlauncher.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.roundToInt

enum class WeatherIconType {
    SUN,
    MOON,
    PARTLY_DAY,
    PARTLY_NIGHT,
    CLOUD,
    FOG,
    RAIN,
    SNOW
}

data class HourlySlot(
    val label: String,
    val icon: WeatherIconType,
    val tempC: Int,
    val precipProb: Int = 0
)

data class DailyForecast(
    val day: String,
    val icon: WeatherIconType,
    val lowC: Int,
    val highC: Int,
    val precipProb: Int = 0
)

data class SfWeatherState(
    val tempC: Int,
    val conditionLabel: String,
    val icon: WeatherIconType,
    val highC: Int,
    val lowC: Int,
    val outlook: String,
    val hourly: List<HourlySlot>,
    val weekly: List<DailyForecast>,
    val feelsLikeC: Int = tempC,
    val humidityPct: Int = 62,
    val windMph: Int = 8,
    val uvIndexMax: Double = 4.0,
    val sunriseLabel: String = "7:06 AM",
    val sunsetLabel: String = "4:52 PM",
    val extendedHourly: List<HourlySlot> = hourly
)

data class SnowDayItem(
    val day: String,
    val inches: Double
)

enum class SnowStatusDot {
    POWDER,
    STORM,
    GROOMED
}

data class SnowpackLevels(
    val base: String,
    val midMountain: String,
    val summit: String,
    val openLifts: Int? = null,
    val totalLifts: Int? = null,
    val openTrails: Int? = null,
    val totalTrails: Int? = null,
    val seasonTotal: String? = null,
    val surfaceConditions: String? = null,
    val summitWindMph: Int? = null,
    val summitGustMph: Int? = null
)

data class PalisadesState(
    val snow24In: Double,
    val snow48In: Double,
    val snow7dIn: Double,
    val summitTempC: Int,
    val statusLabel: String,
    val dotType: SnowStatusDot,
    val fiveDay: List<SnowDayItem>,
    val snowpack: SnowpackLevels = SnowpackLevels("19\"", "27\"", "--")
)

object WeatherParser {

    fun iconForCode(code: Int, isNight: Boolean): Pair<String, WeatherIconType> {
        return when {
            code == 0 -> (if (isNight) "Mostly Clear" else "Sunny") to (if (isNight) WeatherIconType.MOON else WeatherIconType.SUN)
            code <= 2 -> "Partly Cloudy" to (if (isNight) WeatherIconType.PARTLY_NIGHT else WeatherIconType.PARTLY_DAY)
            code == 3 -> "Cloudy" to WeatherIconType.CLOUD
            code == 45 || code == 48 -> "Coastal Fog" to WeatherIconType.FOG
            code in 51..67 -> "Light Rain" to WeatherIconType.RAIN
            code in 71..77 || code == 85 || code == 86 -> "Snow" to WeatherIconType.SNOW
            code in 80..82 -> "Showers" to WeatherIconType.RAIN
            else -> "Partly Cloudy" to WeatherIconType.CLOUD
        }
    }

    fun parseSfJson(jsonText: String, nowMillis: Long = System.currentTimeMillis()): SfWeatherState {
        val root = JSONObject(jsonText)
        val current = root.getJSONObject("current")
        val tempC = current.getDouble("temperature_2m").roundToInt()
        val feelsLikeC = current.optDouble("apparent_temperature", tempC.toDouble()).roundToInt()
        val humidityPct = current.optInt("relative_humidity_2m", 62)
        val code = current.getInt("weather_code")
        val wind = current.optDouble("wind_speed_10m", 8.0).roundToInt()

        val calNow = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val hourNow = calNow.get(Calendar.HOUR_OF_DAY)
        val isNight = hourNow >= 18 || hourNow < 6
        val (condLabel, currentIcon) = iconForCode(code, isNight)

        val hourlyObj = root.getJSONObject("hourly")
        val hTimes = hourlyObj.getJSONArray("time")
        val hTemps = hourlyObj.getJSONArray("temperature_2m")
        val hCodes = hourlyObj.getJSONArray("weather_code")
        val hPops = hourlyObj.optJSONArray("precipitation_probability")

        val isoFmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US)
        val timeShortFmt = SimpleDateFormat("h:mm a", Locale.US)
        var startIdx = 0
        for (i in 0 until hTimes.length()) {
            val tMillis = runCatching { isoFmt.parse(hTimes.getString(i))?.time }.getOrNull() ?: continue
            if (tMillis >= nowMillis) {
                startIdx = i
                break
            }
        }

        val extendedHourlyList = mutableListOf<HourlySlot>()
        var maxPop = 0
        val endExtended = minOf(startIdx + 10, hTimes.length())
        for (i in startIdx until endExtended) {
            val parsed = runCatching { isoFmt.parse(hTimes.getString(i)) }.getOrNull()
            val c = Calendar.getInstance()
            if (parsed != null) c.time = parsed
            val hr = c.get(Calendar.HOUR_OF_DAY)
            val label = if (i == startIdx) {
                "Now"
            } else {
                val h12 = if (hr % 12 == 0) 12 else hr % 12
                "$h12 ${if (hr >= 12) "PM" else "AM"}"
            }
            val slotNight = hr >= 18 || hr < 6
            val (_, slotIcon) = iconForCode(hCodes.getInt(i), slotNight)
            val pop = if (hPops != null) hPops.optInt(i, 0) else 0
            if (i < startIdx + 6 && pop > maxPop) maxPop = pop
            extendedHourlyList.add(
                HourlySlot(
                    label = label,
                    icon = slotIcon,
                    tempC = hTemps.getDouble(i).roundToInt(),
                    precipProb = pop
                )
            )
        }
        val hourlyList = extendedHourlyList.take(6)

        val dailyObj = root.getJSONObject("daily")
        val dTimes = dailyObj.getJSONArray("time")
        val dCodes = dailyObj.getJSONArray("weather_code")
        val dMax = dailyObj.getJSONArray("temperature_2m_max")
        val dMin = dailyObj.getJSONArray("temperature_2m_min")
        val dPops = dailyObj.optJSONArray("precipitation_probability_max")
        val dUvs = dailyObj.optJSONArray("uv_index_max")
        val dSunrises = dailyObj.optJSONArray("sunrise")
        val dSunsets = dailyObj.optJSONArray("sunset")

        val hiToday = dMax.getDouble(0).roundToInt()
        val loToday = dMin.getDouble(0).roundToInt()
        val uvMax = dUvs?.optDouble(0, 4.0) ?: 4.0
        val sunriseRaw = dSunrises?.optString(0, "").orEmpty()
        val sunsetRaw = dSunsets?.optString(0, "").orEmpty()
        val sunriseLabel = runCatching { isoFmt.parse(sunriseRaw) }.getOrNull()?.let { timeShortFmt.format(it) } ?: "7:06 AM"
        val sunsetLabel = runCatching { isoFmt.parse(sunsetRaw) }.getOrNull()?.let { timeShortFmt.format(it) } ?: "4:52 PM"

        val (dayCond, _) = iconForCode(dCodes.getInt(0), false)
        val outlook = if (maxPop >= 40) {
            "Chance of rain ($maxPop%) with $wind mph coastal winds."
        } else {
            "$dayCond conditions with $wind mph bay winds."
        }

        val dayFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayShort = SimpleDateFormat("EEE", Locale.US)
        val weeklyList = mutableListOf<DailyForecast>()
        for (i in 0 until minOf(7, dTimes.length())) {
            val dt = runCatching { dayFmt.parse(dTimes.getString(i)) }.getOrNull()
            val dName = if (i == 0) "Today" else if (dt != null) dayShort.format(dt) else "Day"
            val (_, dIcon) = iconForCode(dCodes.getInt(i), false)
            weeklyList.add(
                DailyForecast(
                    day = dName,
                    icon = dIcon,
                    lowC = dMin.getDouble(i).roundToInt(),
                    highC = dMax.getDouble(i).roundToInt(),
                    precipProb = dPops?.optInt(i, 0) ?: 0
                )
            )
        }

        return SfWeatherState(
            tempC = tempC,
            conditionLabel = condLabel,
            icon = currentIcon,
            highC = hiToday,
            lowC = loToday,
            outlook = outlook,
            hourly = hourlyList,
            weekly = weeklyList,
            feelsLikeC = feelsLikeC,
            humidityPct = humidityPct,
            windMph = wind,
            uvIndexMax = uvMax,
            sunriseLabel = sunriseLabel,
            sunsetLabel = sunsetLabel,
            extendedHourly = extendedHourlyList
        )
    }

    fun parsePalisadesJson(jsonText: String, nowMillis: Long = System.currentTimeMillis()): PalisadesState {
        val root = JSONObject(jsonText)
        val current = root.getJSONObject("current")
        val summitC = current.getDouble("temperature_2m").roundToInt()

        val hourlyObj = root.getJSONObject("hourly")
        val hTimes = hourlyObj.getJSONArray("time")
        val hSnow = hourlyObj.getJSONArray("snowfall")

        val isoFmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US)
        var nowIdx = minOf(48, max(0, hTimes.length() - 1))
        for (i in 0 until hTimes.length()) {
            val tMillis = runCatching { isoFmt.parse(hTimes.getString(i))?.time }.getOrNull() ?: continue
            if (tMillis >= nowMillis) {
                nowIdx = i
                break
            }
        }

        var snow24 = 0.0
        var snow48 = 0.0
        for (i in max(0, nowIdx - 24) until nowIdx) {
            snow24 += hSnow.optDouble(i, 0.0)
        }
        for (i in max(0, nowIdx - 48) until nowIdx) {
            snow48 += hSnow.optDouble(i, 0.0)
        }

        val dailyObj = root.getJSONObject("daily")
        val dTimes = dailyObj.getJSONArray("time")
        val dSums = dailyObj.getJSONArray("snowfall_sum")

        var snow7d = 0.0
        for (i in 2 until minOf(9, dSums.length())) {
            snow7d += dSums.optDouble(i, 0.0)
        }

        val dayFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val dayShort = SimpleDateFormat("EEE", Locale.US)
        val fiveDay = mutableListOf<SnowDayItem>()
        for (i in 2 until minOf(7, dTimes.length())) {
            val label = if (i == 2) {
                "Today"
            } else {
                val dt = runCatching { dayFmt.parse(dTimes.getString(i)) }.getOrNull()
                if (dt != null) dayShort.format(dt) else "Day"
            }
            fiveDay.add(SnowDayItem(day = label, inches = dSums.optDouble(i, 0.0)))
        }

        val (statusLabel, dotType) = when {
            snow24 >= 3.0 || snow48 >= 6.0 -> "Fresh Powder" to SnowStatusDot.POWDER
            snow7d >= 6.0 -> "Storm Incoming" to SnowStatusDot.STORM
            else -> "Groomed" to SnowStatusDot.GROOMED
        }

        return PalisadesState(
            snow24In = snow24,
            snow48In = snow48,
            snow7dIn = snow7d,
            summitTempC = summitC,
            statusLabel = statusLabel,
            dotType = dotType,
            fiveDay = if (fiveDay.size == 5) fiveDay else fallbackPalisades().fiveDay
        )
    }

    fun fallbackSf(): SfWeatherState = SfWeatherState(
        tempC = 13,
        conditionLabel = "Mostly Clear",
        icon = WeatherIconType.MOON,
        highC = 17,
        lowC = 9,
        outlook = "Clear tonight with a light breeze near the bay.",
        hourly = listOf(
            HourlySlot("Now", WeatherIconType.MOON, 13),
            HourlySlot("11 PM", WeatherIconType.MOON, 12),
            HourlySlot("12 AM", WeatherIconType.FOG, 11),
            HourlySlot("1 AM", WeatherIconType.FOG, 10),
            HourlySlot("2 AM", WeatherIconType.FOG, 10),
            HourlySlot("3 AM", WeatherIconType.FOG, 9)
        ),
        weekly = listOf(
            DailyForecast("Today", WeatherIconType.MOON, 9, 17),
            DailyForecast("Tue", WeatherIconType.PARTLY_DAY, 9, 17),
            DailyForecast("Wed", WeatherIconType.SUN, 10, 18),
            DailyForecast("Thu", WeatherIconType.PARTLY_DAY, 9, 16),
            DailyForecast("Fri", WeatherIconType.RAIN, 8, 14),
            DailyForecast("Sat", WeatherIconType.PARTLY_DAY, 8, 16),
            DailyForecast("Sun", WeatherIconType.SUN, 9, 18)
        )
    )

    fun fallbackPalisades(): PalisadesState = PalisadesState(
        snow24In = 4.0,
        snow48In = 11.0,
        snow7dIn = 18.0,
        summitTempC = -4,
        statusLabel = "Fresh Powder",
        dotType = SnowStatusDot.POWDER,
        fiveDay = listOf(
            SnowDayItem("Tue", 2.0),
            SnowDayItem("Wed", 0.0),
            SnowDayItem("Thu", 7.0),
            SnowDayItem("Fri", 6.0),
            SnowDayItem("Sat", 3.0)
        )
    )

    fun formatInches(inches: Double): String {
        val formatted = if (inches >= 10.0 || inches == 0.0) {
            inches.roundToInt().toString()
        } else {
            String.format(Locale.US, "%.1f", inches).removeSuffix(".0")
        }
        return "$formatted\""
    }

    fun formatSnowpackDepth(raw: String?): String {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty() || trimmed == "--") return "--"
        val numeric = trimmed.toDoubleOrNull()
        return if (numeric != null) "${numeric.roundToInt()}\"" else trimmed
    }

    fun parsePalisadesSnowpackJson(jsonText: String): SnowpackLevels {
        val root = JSONObject(jsonText)
        val resorts = root.getJSONArray("Resorts")
        if (resorts.length() == 0) return fallbackSnowpack()
        val resort = resorts.getJSONObject(0)
        val snowReport = resort.getJSONObject("SnowReport")
        val baseIn = snowReport.optJSONObject("BaseArea")?.optString("BaseIn", "--")
        val midIn = snowReport.optJSONObject("MidMountainArea")?.optString("BaseIn", "--")
        val summitIn = snowReport.optJSONObject("SummitArea")?.optString("BaseIn", "--")

        val openLifts = if (snowReport.has("TotalOpenLifts") && !snowReport.isNull("TotalOpenLifts")) {
            snowReport.optInt("TotalOpenLifts")
        } else null
        val totalLifts = if (snowReport.has("TotalLifts") && !snowReport.isNull("TotalLifts")) {
            snowReport.optInt("TotalLifts")
        } else null
        val openTrails = if (snowReport.has("TotalOpenTrails") && !snowReport.isNull("TotalOpenTrails")) {
            snowReport.optInt("TotalOpenTrails")
        } else null
        val totalTrails = if (snowReport.has("TotalTrails") && !snowReport.isNull("TotalTrails")) {
            snowReport.optInt("TotalTrails")
        } else null

        val seasonRaw = snowReport.optString("SeasonTotalIn", "").trim()
        val seasonTotal = if (seasonRaw.isNotEmpty() && seasonRaw != "--") {
            formatSnowpackDepth(seasonRaw)
        } else null

        val surfaceRaw = snowReport.optString("BaseConditions", "").trim()
        val surfaceConditions = if (surfaceRaw.isNotEmpty() && surfaceRaw != "--") surfaceRaw else null

        val summitCond = resort.optJSONObject("CurrentConditions")?.optJSONObject("Summit")
        val summitWindMph = if (summitCond != null && summitCond.has("WindStrengthMph") && !summitCond.isNull("WindStrengthMph")) {
            summitCond.optInt("WindStrengthMph")
        } else null
        val summitGustMph = if (summitCond != null && summitCond.has("WindGustsMph") && !summitCond.isNull("WindGustsMph")) {
            summitCond.optInt("WindGustsMph")
        } else null

        return SnowpackLevels(
            base = formatSnowpackDepth(baseIn),
            midMountain = formatSnowpackDepth(midIn),
            summit = formatSnowpackDepth(summitIn),
            openLifts = openLifts,
            totalLifts = totalLifts,
            openTrails = openTrails,
            totalTrails = totalTrails,
            seasonTotal = seasonTotal,
            surfaceConditions = surfaceConditions,
            summitWindMph = summitWindMph,
            summitGustMph = summitGustMph
        )
    }

    fun fallbackSnowpack(): SnowpackLevels = SnowpackLevels(
        base = "19\"",
        midMountain = "27\"",
        summit = "--"
    )
}

class WeatherRepository(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(7, TimeUnit.SECONDS)
        .readTimeout(7, TimeUnit.SECONDS)
        .build()

    private val prefs by lazy {
        context.getSharedPreferences("weather_cache_v1", Context.MODE_PRIVATE)
    }

    fun loadCachedSf(): SfWeatherState {
        val raw = prefs.getString(KEY_SF, null) ?: return WeatherParser.fallbackSf()
        return runCatching { WeatherParser.parseSfJson(raw) }.getOrDefault(WeatherParser.fallbackSf())
    }

    fun loadCachedPalisades(): PalisadesState {
        val raw = prefs.getString(KEY_PALISADES, null) ?: return WeatherParser.fallbackPalisades()
        return runCatching { WeatherParser.parsePalisadesJson(raw) }.getOrDefault(WeatherParser.fallbackPalisades())
    }

    fun loadCachedSnowpack(): SnowpackLevels {
        val raw = prefs.getString(KEY_SNOWPACK, null) ?: return WeatherParser.fallbackSnowpack()
        return runCatching { WeatherParser.parsePalisadesSnowpackJson(raw) }.getOrDefault(WeatherParser.fallbackSnowpack())
    }

    suspend fun fetchLiveSf(): SfWeatherState? = withContext(Dispatchers.IO) {
        val body = getString(SF_URL) ?: return@withContext null
        runCatching {
            val parsed = WeatherParser.parseSfJson(body)
            prefs.edit().putString(KEY_SF, body).apply()
            parsed
        }.getOrNull()
    }

    suspend fun fetchLivePalisades(): PalisadesState? = withContext(Dispatchers.IO) {
        val body = getString(PALISADES_URL) ?: return@withContext null
        runCatching {
            val parsed = WeatherParser.parsePalisadesJson(body)
            prefs.edit().putString(KEY_PALISADES, body).apply()
            parsed
        }.getOrNull()
    }

    suspend fun fetchLiveSnowpack(): SnowpackLevels? = withContext(Dispatchers.IO) {
        val body = getString(SNOWPACK_URL) ?: return@withContext null
        runCatching {
            val parsed = WeatherParser.parsePalisadesSnowpackJson(body)
            prefs.edit().putString(KEY_SNOWPACK, body).apply()
            parsed
        }.getOrNull()
    }

    private fun getString(url: String): String? {
        return runCatching {
            val req = Request.Builder().url(url).build()
            client.newCall(req).execute().use { res ->
                if (res.isSuccessful) res.body?.string() else null
            }
        }.getOrNull()
    }

    companion object {
        private const val KEY_SF = "sf_json"
        private const val KEY_PALISADES = "pal_json"
        private const val KEY_SNOWPACK = "pal_snowpack_json"

        private const val SF_URL =
            "https://api.open-meteo.com/v1/forecast?latitude=37.7749&longitude=-122.4194&current=temperature_2m,apparent_temperature,relative_humidity_2m,weather_code,wind_speed_10m&hourly=temperature_2m,weather_code,precipitation_probability&daily=weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset,uv_index_max,precipitation_probability_max&temperature_unit=celsius&wind_speed_unit=mph&timezone=America%2FLos_Angeles&forecast_days=7"

        private const val PALISADES_URL =
            "https://api.open-meteo.com/v1/forecast?latitude=39.1969&longitude=-120.2356&elevation=2500&current=temperature_2m,weather_code,snowfall&hourly=snowfall&daily=snowfall_sum,temperature_2m_max,temperature_2m_min&temperature_unit=celsius&precipitation_unit=inch&timezone=America%2FLos_Angeles&past_days=2&forecast_days=7"

        private const val SNOWPACK_URL =
            "https://mtnpowder.com/feed/v3.json?bearer_token=J3UPpMHLH8kcnMvn2GrdCqhQZNBqOplx8lN-6goKyqE&resortId[]=61"
    }
}
