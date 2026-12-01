package com.livingroom.tvlauncher.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build

enum class CoreAppId {
    NETFLIX,
    YOUTUBE,
    STREMIO,
    PRIME_VIDEO,
    SPOTIFY,
    LES_MILLS
}

data class CoreAppSpec(
    val id: CoreAppId,
    val title: String,
    val packageCandidates: List<String>,
    val labelMatchTokens: List<String>
)

data class InstalledAppEntry(
    val label: String,
    val packageName: String
)

object AppCatalog {

    val coreApps: List<CoreAppSpec> = listOf(
        CoreAppSpec(
            id = CoreAppId.NETFLIX,
            title = "Netflix",
            packageCandidates = listOf("com.netflix.ninja"),
            labelMatchTokens = listOf("netflix")
        ),
        CoreAppSpec(
            id = CoreAppId.YOUTUBE,
            title = "YouTube",
            packageCandidates = listOf("com.google.android.youtube.tv", "com.google.android.youtube"),
            labelMatchTokens = listOf("youtube")
        ),
        CoreAppSpec(
            id = CoreAppId.STREMIO,
            title = "Stremio",
            packageCandidates = listOf("com.stremio.one", "com.stremio"),
            labelMatchTokens = listOf("stremio")
        ),
        CoreAppSpec(
            id = CoreAppId.PRIME_VIDEO,
            title = "Prime Video",
            packageCandidates = listOf("com.amazon.amazonvideo.livingroom", "com.amazon.avod.thirdpartyclient"),
            labelMatchTokens = listOf("prime video")
        ),
        CoreAppSpec(
            id = CoreAppId.SPOTIFY,
            title = "Spotify",
            packageCandidates = listOf("com.spotify.tv.android", "com.spotify.music"),
            labelMatchTokens = listOf("spotify")
        ),
        CoreAppSpec(
            id = CoreAppId.LES_MILLS,
            title = "Les Mills+",
            packageCandidates = listOf("com.lesmills.ondemand", "com.lesmills.lmod"),
            labelMatchTokens = listOf("les mills")
        )
    )

    fun launchCoreApp(context: Context, spec: CoreAppSpec): Boolean {
        val pm = context.packageManager
        for (pkg in spec.packageCandidates) {
            if (launchPackage(context, pm, pkg)) return true
        }
        val installed = loadAllInstalledApps(context)
        val matched = installed.firstOrNull { app ->
            val lower = app.label.lowercase()
            spec.labelMatchTokens.any { token -> lower.contains(token) }
        }
        if (matched != null) {
            return launchPackage(context, pm, matched.packageName)
        }
        return false
    }

    fun launchPackage(context: Context, packageName: String): Boolean {
        return launchPackage(context, context.packageManager, packageName)
    }

    private fun launchPackage(context: Context, pm: PackageManager, pkg: String): Boolean {
        val intent = pm.getLeanbackLaunchIntentForPackage(pkg)
            ?: pm.getLaunchIntentForPackage(pkg)
            ?: return false
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun loadAllInstalledApps(context: Context): List<InstalledAppEntry> {
        val pm = context.packageManager
        val selfPkg = context.packageName
        val byPackage = LinkedHashMap<String, InstalledAppEntry>()

        val categories = listOf(
            Intent.CATEGORY_LEANBACK_LAUNCHER,
            Intent.CATEGORY_LAUNCHER
        )
        for (category in categories) {
            val query = Intent(Intent.ACTION_MAIN).addCategory(category)
            val resolved = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(query, PackageManager.ResolveInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(query, 0)
            }
            for (info in resolved) {
                val pkg = info.activityInfo?.packageName ?: continue
                if (pkg == selfPkg || byPackage.containsKey(pkg)) continue
                val label = info.loadLabel(pm)?.toString()?.trim().orEmpty()
                if (label.isNotEmpty()) {
                    byPackage[pkg] = InstalledAppEntry(label = label, packageName = pkg)
                }
            }
        }
        return byPackage.values.sortedBy { it.label.lowercase() }
    }
}
