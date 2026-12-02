package com.livingroom.tvlauncher.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Locale

class WeatherParserTest {

    @Test
    fun parsesSfCelsiusPayload() {
        val sample = """
            {
              "current": {"temperature_2m": 13.4, "weather_code": 0, "wind_speed_10m": 9.2},
              "hourly": {
                "time": [
                  "2026-11-30T22:00",
                  "2026-11-30T23:00",
                  "2026-12-01T00:00",
                  "2026-12-01T01:00",
                  "2026-12-01T02:00",
                  "2026-12-01T03:00"
                ],
                "temperature_2m": [13.4, 12.1, 11.4, 10.8, 10.1, 9.6],
                "weather_code": [0, 0, 45, 45, 45, 3],
                "precipitation_probability": [5, 5, 10, 10, 15, 20]
              },
              "daily": {
                "time": [
                  "2026-11-30",
                  "2026-12-01",
                  "2026-12-02",
                  "2026-12-03",
                  "2026-12-04",
                  "2026-12-05",
                  "2026-12-06"
                ],
                "weather_code": [0, 2, 0, 2, 61, 2, 0],
                "temperature_2m_max": [17.2, 16.8, 18.1, 15.9, 14.0, 16.2, 18.0],
                "temperature_2m_min": [9.1, 8.9, 9.5, 8.8, 7.9, 8.2, 9.0]
              }
            }
        """.trimIndent()

        val now = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US).parse("2026-11-30T21:45")!!.time
        val state = WeatherParser.parseSfJson(sample, now)

        assertEquals(13, state.tempC)
        assertEquals("Mostly Clear", state.conditionLabel)
        assertEquals(17, state.highC)
        assertEquals(9, state.lowC)
        assertEquals(6, state.hourly.size)
        assertEquals("Now", state.hourly.first().label)
        assertEquals(7, state.weekly.size)
        assertEquals("Today", state.weekly.first().day)
    }

    @Test
    fun parsesPalisades5DaySnowBreakdown() {
        val hTimes = (0 until 72).joinToString(",") { i ->
            val day = 28 + (i / 24)
            val hr = i % 24
            "\"2026-11-%02dT%02d:00\"".format(day, hr)
        }
        val hSnow = (0 until 72).joinToString(",") { i ->
            if (i in 24..47) "0.2" else "0.0"
        }
        val sample = """
            {
              "current": {"temperature_2m": -4.3},
              "hourly": {
                "time": [$hTimes],
                "snowfall": [$hSnow]
              },
              "daily": {
                "time": [
                  "2026-11-28",
                  "2026-11-29",
                  "2026-11-30",
                  "2026-12-01",
                  "2026-12-02",
                  "2026-12-03",
                  "2026-12-04",
                  "2026-12-05",
                  "2026-12-06"
                ],
                "snowfall_sum": [1.0, 4.8, 2.0, 0.0, 7.0, 6.0, 3.0, 1.0, 0.0]
              }
            }
        """.trimIndent()

        val now = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US).parse("2026-11-30T12:00")!!.time
        val pal = WeatherParser.parsePalisadesJson(sample, now)

        assertEquals(-4, pal.summitTempC)
        assertEquals(5, pal.fiveDay.size)
        assertEquals("Today", pal.fiveDay[0].day)
        assertEquals(2.0, pal.fiveDay[0].inches, 0.01)
        assertEquals(7.0, pal.fiveDay[2].inches, 0.01)
    }

    @Test
    fun parsesPalisadesSnowpackBaseMidSummit() {
        val sample = """
            {
              "Resorts": [
                {
                  "Name": "Palisades Tahoe",
                  "SnowReport": {
                    "BaseConditions": "Machine Groomed Variable Conditions",
                    "SeasonTotalIn": "73",
                    "TotalOpenLifts": 12,
                    "TotalLifts": 39,
                    "TotalOpenTrails": 78,
                    "TotalTrails": 296,
                    "BaseArea": {"Name": "Palisades Base, el. 6200'", "BaseIn": "19"},
                    "MidMountainArea": {"Name": "Palisades Mid-Mountain, el. 8000'", "BaseIn": "27"},
                    "SummitArea": {"Name": "Palisades Siberia Crest, el. 8700'", "BaseIn": "--"}
                  },
                  "CurrentConditions": {
                    "Summit": {
                      "WindStrengthMph": 22,
                      "WindGustsMph": 31
                    }
                  }
                }
              ]
            }
        """.trimIndent()

        val levels = WeatherParser.parsePalisadesSnowpackJson(sample)
        assertEquals("19\"", levels.base)
        assertEquals("27\"", levels.midMountain)
        assertEquals("--", levels.summit)
        assertEquals(12, levels.openLifts)
        assertEquals(39, levels.totalLifts)
        assertEquals(78, levels.openTrails)
        assertEquals(296, levels.totalTrails)
        assertEquals("73\"", levels.seasonTotal)
        assertEquals("Machine Groomed Variable Conditions", levels.surfaceConditions)
        assertEquals(22, levels.summitWindMph)
        assertEquals(31, levels.summitGustMph)
    }

    @Test
    fun parsesExpandedSfWeatherDetailMetrics() {
        val sample = """
            {
              "current": {
                "temperature_2m": 14.2,
                "apparent_temperature": 12.6,
                "relative_humidity_2m": 74,
                "weather_code": 2,
                "wind_speed_10m": 11.4
              },
              "hourly": {
                "time": [
                  "2026-12-01T10:00",
                  "2026-12-01T11:00",
                  "2026-12-01T12:00",
                  "2026-12-01T13:00",
                  "2026-12-01T14:00",
                  "2026-12-01T15:00",
                  "2026-12-01T16:00",
                  "2026-12-01T17:00"
                ],
                "temperature_2m": [14.2, 15.1, 16.0, 16.4, 16.2, 15.5, 14.6, 13.8],
                "weather_code": [2, 2, 0, 0, 0, 2, 2, 3],
                "precipitation_probability": [10, 15, 5, 5, 10, 20, 25, 30]
              },
              "daily": {
                "time": ["2026-12-01", "2026-12-02", "2026-12-03"],
                "weather_code": [2, 0, 61],
                "temperature_2m_max": [16.5, 17.8, 13.9],
                "temperature_2m_min": [9.2, 8.7, 8.1],
                "sunrise": ["2026-12-01T07:06", "2026-12-02T07:07", "2026-12-03T07:08"],
                "sunset": ["2026-12-01T16:51", "2026-12-02T16:51", "2026-12-03T16:51"],
                "uv_index_max": [3.8, 4.1, 2.2],
                "precipitation_probability_max": [25, 10, 75]
              }
            }
        """.trimIndent()

        val now = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US).parse("2026-12-01T09:45")!!.time
        val state = WeatherParser.parseSfJson(sample, now)

        assertEquals(13, state.feelsLikeC)
        assertEquals(74, state.humidityPct)
        assertEquals(11, state.windMph)
        assertEquals(3.8, state.uvIndexMax, 0.01)
        assertEquals("7:06 AM", state.sunriseLabel)
        assertEquals("4:51 PM", state.sunsetLabel)
        assertEquals(6, state.hourly.size)
        assertEquals(8, state.extendedHourly.size)
        assertEquals("Today", state.weekly[0].day)
        assertEquals(75, state.weekly[2].precipProb)
    }

    @Test
    fun parsesOzolioInitAndOpenResponses() {
        val initSample = """
            {
              "session": {"id": "SID_NCNJ0010F334"},
              "outputs": [{"id": "1", "media": "LIVE"}]
            }
        """.trimIndent()
        val parsedInit = PalisadesWebcamRepository.parseInitResponse(initSample)
        assertEquals("SID_NCNJ0010F334" to "1", parsedInit)

        val openSample = """
            {
              "output": {
                "id": "1",
                "state": "Active",
                "source": "https://usw01-smr03-relay.ozolio.com:443/hls-live/playlist.m3u8"
              }
            }
        """.trimIndent()
        val streamUrl = PalisadesWebcamRepository.parseOpenStreamUrl(openSample)
        assertEquals(
            "https://usw01-smr03-relay.ozolio.com:443/hls-live/playlist.m3u8",
            streamUrl
        )
    }
}
