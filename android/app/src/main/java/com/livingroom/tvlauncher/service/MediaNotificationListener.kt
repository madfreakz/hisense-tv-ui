package com.livingroom.tvlauncher.service

import android.service.notification.NotificationListenerService

/**
 * Bound by Android TV when Notification Access is enabled so MediaSessionManager
 * can inspect active Spotify / media playback sessions without Spotify API OAuth.
 */
class MediaNotificationListener : NotificationListenerService()
