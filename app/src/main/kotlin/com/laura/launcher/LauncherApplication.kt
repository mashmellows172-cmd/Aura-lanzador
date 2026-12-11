package com.laura.launcher

import android.app.Application
import com.laura.launcher.feature.notifications.MediaMonitor
import com.laura.launcher.feature.notifications.NotificationBridge
import com.laura.launcher.feature.notifications.NotificationRepository
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class LauncherApplication : Application() {
    @Inject
    lateinit var notificationRepository: NotificationRepository

    @Inject
    lateinit var mediaMonitor: MediaMonitor

    override fun onCreate() {
        super.onCreate()
        NotificationBridge.repository = notificationRepository
        NotificationBridge.mediaMonitor = mediaMonitor
    }
}
