package com.livingroom.tvlauncher.data

import android.content.Context
import java.util.Calendar
import kotlin.random.Random

enum class BackdropPool {
    SF,
    SKI
}

enum class SeasonMode {
    WINTER,
    NON_WINTER
}

data class BackdropAsset(
    val id: String,
    val pool: BackdropPool,
    val assetPath: String
) {
    val coilModel: String get() = "file:///android_asset/$assetPath"
}

class SeasonalBackdropDeck(
    private val sfAssets: List<BackdropAsset>,
    private val skiAssets: List<BackdropAsset>,
    private val random: Random = Random.Default
) {
    private val queue = ArrayDeque<BackdropAsset>()
    private var lastShownId: String? = null
    private var activeSeason: SeasonMode? = null

    fun currentPool(season: SeasonMode): List<BackdropAsset> {
        return when (season) {
            SeasonMode.WINTER -> sfAssets + skiAssets
            SeasonMode.NON_WINTER -> sfAssets
        }
    }

    fun next(season: SeasonMode): BackdropAsset? {
        if (activeSeason != season) {
            activeSeason = season
            queue.clear()
        }
        if (queue.isEmpty()) {
            refill(season)
        }
        val picked = if (queue.isNotEmpty()) queue.removeFirst() else null
        if (picked != null) {
            lastShownId = picked.id
        }
        return picked
    }

    private fun refill(season: SeasonMode) {
        val shuffled = currentPool(season).toMutableList()
        if (shuffled.isEmpty()) return
        shuffled.shuffle(random)
        if (shuffled.size > 1 && lastShownId != null && shuffled[0].id == lastShownId) {
            val first = shuffled[0]
            shuffled[0] = shuffled[1]
            shuffled[1] = first
        }
        queue.clear()
        queue.addAll(shuffled)
    }

    companion object {
        fun isWinterMonth(monthOneBased: Int): Boolean {
            return monthOneBased >= 11 || monthOneBased <= 4
        }

        fun seasonForCalendar(cal: Calendar = Calendar.getInstance()): SeasonMode {
            val monthOneBased = cal.get(Calendar.MONTH) + 1
            return if (isWinterMonth(monthOneBased)) SeasonMode.WINTER else SeasonMode.NON_WINTER
        }
    }
}

object BackdropRepository {

    fun loadBundledAssets(context: Context): Pair<List<BackdropAsset>, List<BackdropAsset>> {
        val sf = listAssetsInDir(context, "backdrops/sf", BackdropPool.SF)
        val ski = listAssetsInDir(context, "backdrops/ski", BackdropPool.SKI)
        return sf to ski
    }

    private fun listAssetsInDir(
        context: Context,
        dir: String,
        pool: BackdropPool
    ): List<BackdropAsset> {
        val names = runCatching { context.assets.list(dir)?.toList().orEmpty() }.getOrDefault(emptyList())
        return names
            .filter { it.endsWith(".webp", ignoreCase = true) || it.endsWith(".jpg", ignoreCase = true) }
            .sorted()
            .map { filename ->
                BackdropAsset(
                    id = filename.substringBeforeLast('.'),
                    pool = pool,
                    assetPath = "$dir/$filename"
                )
            }
    }
}
