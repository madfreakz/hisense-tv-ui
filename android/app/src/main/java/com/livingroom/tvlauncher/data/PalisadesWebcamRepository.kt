package com.livingroom.tvlauncher.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class PalisadesWebcam(
    val name: String,
    val meta: String,
    val oid: String
)

object PalisadesWebcamRepository {

    val webcams: List<PalisadesWebcam> = listOf(
        PalisadesWebcam("Palisades Base Area", "el. 6,200 ft · Village & KT-22 Base", "EMB_ZIGI00000147"),
        PalisadesWebcam("High Camp", "el. 8,200 ft · Upper Mountain", "EMB_EIFC0000015B"),
        PalisadesWebcam("Top of Siberia Express", "el. 8,700 ft · Siberia Crest", "EMB_OBCE00000ECB"),
        PalisadesWebcam("Far East Top", "Red Dog / Far East Ridge", "EMB_EMST000001C4"),
        PalisadesWebcam("Alpine Lodge Base Area", "el. 6,950 ft · Alpine Base", "EMB_VPAY0000014C"),
        PalisadesWebcam("Alpine Race", "Alpine Meadows Slopes", "EMB_KIYV000003C2"),
        PalisadesWebcam("Alpine Chalet", "Alpine Meadows Mid-Mountain", "EMB_FPOI000010AB")
    )

    private const val DOC_PARAM =
        "https%3A%2F%2Fwww.palisadestahoe.com%2Fmountain-information%2Fwebcams"

    private val client = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .build()

    fun posterUrl(oid: String, cacheBust: Long): String {
        return "https://relay.ozolio.com/pub.api?cmd=poster&oid=$oid&_t=$cacheBust"
    }

    fun embedReferer(oid: String): String {
        return "https://relay.ozolio.com/pub.api?cmd=embed&oid=$oid"
    }

    fun parseInitResponse(jsonText: String): Pair<String, String>? {
        return runCatching {
            val root = JSONObject(jsonText)
            val sid = root.optJSONObject("session")?.optString("id")?.trim().orEmpty()
            val outputs = root.optJSONArray("outputs")
            if (sid.isEmpty() || outputs == null || outputs.length() == 0) return null
            val outId = outputs.getJSONObject(0).optString("id").trim()
            if (outId.isEmpty()) return null
            sid to outId
        }.getOrNull()
    }

    fun parseOpenStreamUrl(jsonText: String): String? {
        return runCatching {
            val root = JSONObject(jsonText)
            val src = root.optJSONObject("output")?.optString("source")?.trim().orEmpty()
            src.takeIf { it.startsWith("http") }
        }.getOrNull()
    }

    suspend fun resolveLiveHlsUrl(oid: String): String? = withContext(Dispatchers.IO) {
        val referer = embedReferer(oid)
        val initUrl = "https://relay.ozolio.com/ses.api?cmd=init&oid=$oid&ver=5&channel=0&control=0&document=$DOC_PARAM"
        val initJson = fetchText(initUrl, referer) ?: return@withContext null
        val (sid, outId) = parseInitResponse(initJson) ?: return@withContext null
        val openUrl = "https://relay.ozolio.com/ses.api?cmd=open&oid=$sid&output=$outId&format=M3U8&profile=0"
        val openJson = fetchText(openUrl, referer) ?: return@withContext null
        parseOpenStreamUrl(openJson)
    }

    private fun fetchText(url: String, referer: String): String? {
        return runCatching {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0")
                .header("Referer", referer)
                .build()
            client.newCall(req).execute().use { res ->
                if (res.isSuccessful) res.body?.string() else null
            }
        }.getOrNull()
    }
}
