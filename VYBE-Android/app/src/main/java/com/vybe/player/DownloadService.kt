package com.vybe.player

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.yausername.youtubedl_android.YoutubeDL
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Roda o yt-dlp em primeiro plano para o Android nao matar o download com a tela apagada. */
class DownloadService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_CANCEL) {
            try { YoutubeDL.getInstance().destroyProcessById(Downloader.PROCESS_ID) } catch (_: Exception) {}
            DownloadState.add("Download cancelado.")
            return START_NOT_STICKY
        }
        // quem usa startForegroundService precisa chamar startForeground logo, senao o Android derruba o app
        startAsForeground()
        if (DownloadState.running.value) {
            DownloadState.add("Ja existe um download em andamento.")
            return START_NOT_STICKY
        }
        val sync = intent?.action == ACTION_SYNC
        val target = intent?.getStringExtra(EXTRA_URL)?.trim().orEmpty()
        if (!sync && target.isEmpty()) {
            stopSelf()
            return START_NOT_STICKY
        }
        val whole = intent?.getBooleanExtra(EXTRA_WHOLE, false) ?: false
        val subfolder = intent?.getBooleanExtra(EXTRA_SUBFOLDER, true) ?: true
        val format = intent?.getStringExtra(EXTRA_FORMAT) ?: "mp3"
        val quality = intent?.getIntExtra(EXTRA_QUALITY, 192) ?: 192

        scope.launch {
            try {
                val result = Downloader.exclusive {
                    if (sync) Downloader.syncAll(this@DownloadService)
                    else Downloader.download(this@DownloadService, target, whole, subfolder, format, quality)
                }
                if (result == null) DownloadState.add("Ja existe um download em andamento.")
            } finally {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    private fun startAsForeground() {
        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(NotificationChannel(CHANNEL, "Downloads", NotificationManager.IMPORTANCE_LOW))
        }
        val notification: Notification = NotificationCompat.Builder(this, CHANNEL)
            .setContentTitle("VYBE Player")
            .setContentText("Baixando...")
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    companion object {
        const val ACTION_CANCEL = "com.vybe.player.CANCEL"
        const val ACTION_SYNC = "com.vybe.player.SYNC"
        const val EXTRA_URL = "url"
        const val EXTRA_WHOLE = "whole"
        const val EXTRA_SUBFOLDER = "subfolder"
        const val EXTRA_FORMAT = "format"
        const val EXTRA_QUALITY = "quality"
        const val CHANNEL = "downloads"
        private const val NOTIFICATION_ID = 7
    }
}
