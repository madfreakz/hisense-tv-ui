package com.livingroom.tvlauncher.data

import android.content.Context
import android.content.Intent
import android.media.tv.TvContract
import android.media.tv.TvInputInfo
import android.media.tv.TvInputManager
import android.provider.Settings

object TvInputHelper {

    fun switchHdmi(context: Context, portNumber: Int): Boolean {
        val mgr = context.getSystemService(Context.TV_INPUT_SERVICE) as? TvInputManager
        val target = mgr?.tvInputList
            ?.filter { it.type == TvInputInfo.TYPE_HDMI }
            ?.sortedBy { it.loadLabel(context)?.toString().orEmpty() }
            ?.let { hdmiList ->
                hdmiList.firstOrNull { info ->
                    val label = info.loadLabel(context)?.toString().orEmpty().lowercase()
                    label.contains("hdmi $portNumber") || label.contains("hdmi$portNumber")
                } ?: hdmiList.getOrNull(portNumber - 1)
            }

        if (target != null) {
            val uri = TvContract.buildChannelUriForPassthroughInput(target.id)
            val intent = Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (runCatching { context.startActivity(intent); true }.getOrDefault(false)) {
                return true
            }
        }

        // Clean fallback to system TV input / source picker on devices blocking third-party passthrough VIEW
        val fallbackIntents = listOf(
            Intent("com.android.tv.action.VIEW_TV_INPUTS"),
            Intent(Settings.ACTION_SETTINGS)
        )
        for (intent in fallbackIntents) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (runCatching { context.startActivity(intent); true }.getOrDefault(false)) {
                return true
            }
        }
        return false
    }

    fun openBluetoothSettings(context: Context): Boolean {
        val candidates = listOf(
            Intent("android.settings.BLUETOOTH_SETTINGS"),
            Intent("com.android.tv.settings.ACCESSORIES"),
            Intent(Settings.ACTION_BLUETOOTH_SETTINGS),
            Intent(Settings.ACTION_SETTINGS)
        )
        for (intent in candidates) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (runCatching { context.startActivity(intent); true }.getOrDefault(false)) {
                return true
            }
        }
        return false
    }

    fun openTvSettings(context: Context): Boolean {
        val intent = Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching { context.startActivity(intent); true }.getOrDefault(false)
    }
}
