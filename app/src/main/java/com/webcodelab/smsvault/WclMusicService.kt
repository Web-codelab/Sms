package com.webcodelab.smsvault

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat

class WclMusicService : Service() {

    private var wakeLock: PowerManager.WakeLock? = null

    companion object {
        const val CHANNEL_ID = "wcl_youtube_music_channel"
        const val EXTRA_TITLE = "extra_song_title"
        const val EXTRA_CHANNEL = "extra_song_channel"

        fun startPlaying(context: Context, title: String, channel: String) {
            try {
                val intent = Intent(context, WclMusicService::class.java).apply {
                    putExtra(EXTRA_TITLE, title)
                    putExtra(EXTRA_CHANNEL, channel)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            } catch (_: Exception) {
            }
        }

        fun stopPlaying(context: Context) {
            try {
                context.stopService(Intent(context, WclMusicService::class.java))
            } catch (_: Exception) {
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        createChannel()
        try {
            val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
            wakeLock = pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "WCL::MusicScreenOffWakeLock")
            wakeLock?.acquire(4 * 60 * 60 * 1000L) // 4 hours max
        } catch (_: Exception) {
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val title = intent?.getStringExtra(EXTRA_TITLE) ?: "WCL YouTube Music"
        val channel = intent?.getStringExtra(EXTRA_CHANNEL) ?: "Background Audio Active"

        try {
            val notification = buildNotification(title, channel)
            ServiceCompat.startForeground(
                this,
                9001,
                notification,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                } else {
                    0
                }
            )
        } catch (_: Exception) {
        }

        return START_STICKY
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                val manager = getSystemService(NotificationManager::class.java)
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "WCL YouTube Background Music",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Keeps YouTube audio playing in the background when screen is off."
                }
                manager?.createNotificationChannel(channel)
            } catch (_: Exception) {
            }
        }
    }

    private fun buildNotification(title: String, channel: String): Notification {
        val tapIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_youtube)
            .setContentTitle("Playing: $title")
            .setContentText(channel)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        try {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
        } catch (_: Exception) {
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
