package com.livingroom.tvlauncher.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Build

data class WatchNextItem(
    val id: Long,
    val title: String,
    val sourceLabel: String,
    val posterUri: String?,
    val intentUri: String?,
    val packageName: String,
    val progressFraction: Float?
)

object WatchNextRepository {

    private val WATCH_NEXT_URI: Uri = Uri.parse("content://android.media.tv/watch_next_program")

    fun loadWatchNext(context: Context): List<WatchNextItem> {
        return runCatching {
            val pm = context.packageManager
            val projection = arrayOf(
                "_id",
                "title",
                "poster_art_uri",
                "intent_uri",
                "package_name",
                "playback_position_millis",
                "duration_millis",
                "last_engagement_time_utc_millis"
            )
            val items = mutableListOf<WatchNextItem>()
            context.contentResolver.query(
                WATCH_NEXT_URI,
                projection,
                null,
                null,
                "last_engagement_time_utc_millis DESC"
            )?.use { cursor ->
                while (cursor.moveToNext() && items.size < 10) {
                    val id = cursor.getLongOrZero("_id")
                    val title = cursor.getStringOrNull("title")?.trim().orEmpty()
                    val pkg = cursor.getStringOrNull("package_name")?.trim().orEmpty()
                    if (title.isEmpty() || pkg.isEmpty()) continue

                    val poster = cursor.getStringOrNull("poster_art_uri")?.trim()?.takeIf { it.isNotEmpty() }
                    val intentUri = cursor.getStringOrNull("intent_uri")?.trim()?.takeIf { it.isNotEmpty() }
                    val posMs = cursor.getLongOrZero("playback_position_millis")
                    val durMs = cursor.getLongOrZero("duration_millis")
                    val progress = if (durMs > 0L && posMs > 0L) {
                        (posMs.toFloat() / durMs.toFloat()).coerceIn(0.03f, 1f)
                    } else {
                        null
                    }
                    items.add(
                        WatchNextItem(
                            id = id,
                            title = title,
                            sourceLabel = resolveAppLabel(pm, pkg),
                            posterUri = poster,
                            intentUri = intentUri,
                            packageName = pkg,
                            progressFraction = progress
                        )
                    )
                }
            }
            items
        }.getOrDefault(emptyList())
    }

    fun launch(context: Context, item: WatchNextItem): Boolean {
        if (!item.intentUri.isNullOrBlank()) {
            val deepLinked = runCatching {
                val intent = Intent.parseUri(item.intentUri, Intent.URI_INTENT_SCHEME).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
                true
            }.getOrDefault(false)
            if (deepLinked) return true
        }
        return AppCatalog.launchPackage(context, item.packageName)
    }

    private fun resolveAppLabel(pm: PackageManager, pkg: String): String {
        return runCatching {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.getApplicationInfo(pkg, 0)
            }
            pm.getApplicationLabel(info)?.toString()?.trim()?.takeIf { it.isNotEmpty() }
        }.getOrNull() ?: pkg.substringAfterLast('.').replaceFirstChar { it.uppercase() }
    }

    private fun Cursor.getStringOrNull(column: String): String? {
        val idx = getColumnIndex(column)
        return if (idx >= 0 && !isNull(idx)) getString(idx) else null
    }

    private fun Cursor.getLongOrZero(column: String): Long {
        val idx = getColumnIndex(column)
        return if (idx >= 0 && !isNull(idx)) getLong(idx) else 0L
    }
}
