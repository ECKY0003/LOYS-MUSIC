
package com.s22.loys

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.IBinder

class LoysPlaybackService : Service() {

    companion object {
        const val ACTION_PLAY = "com.s22.loys.PLAY"
        const val ACTION_TOGGLE = "com.s22.loys.TOGGLE"
        const val ACTION_STOP = "com.s22.loys.STOP"

        const val EXTRA_URI = "song_uri"
        const val EXTRA_TITLE = "song_title"
        const val EXTRA_ARTIST = "song_artist"

        private const val CHANNEL_ID = "loys_music_channel"
        private const val NOTIFICATION_ID = 1001
    }

    private var player: MediaPlayer? = null
    private var songTitle = "LOYS Music"
    private var songArtist = "Unknown Artist"
    private var isPlaying = false

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        when (intent?.action) {

            ACTION_PLAY -> {
                val uri = getSongUri(intent)

                if (uri != null) {
                    songTitle = intent.getStringExtra(EXTRA_TITLE)
                        ?: "Unknown Title"

                    songArtist = intent.getStringExtra(EXTRA_ARTIST)
                        ?: "Unknown Artist"

                    startForeground(
                        NOTIFICATION_ID,
                        buildNotification()
                    )

                    playSong(uri)
                }
            }

            ACTION_TOGGLE -> {
                togglePlayback()
            }

            ACTION_STOP -> {
                stopPlayback()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }

        return START_STICKY
    }

    @Suppress("DEPRECATION")
    private fun getSongUri(intent: Intent): Uri? {
        return if (Build.VERSION.SDK_INT >= 33) {
            intent.getParcelableExtra(EXTRA_URI, Uri::class.java)
        } else {
            intent.getParcelableExtra(EXTRA_URI)
        }
    }

    private fun playSong(uri: Uri) {
        try {
            player?.release()
            player = MediaPlayer.create(
                applicationContext,
                uri
            )

            val mediaPlayer = player

            if (mediaPlayer == null) {
                isPlaying = false
                updateNotification()
                return
            }

            mediaPlayer.setOnCompletionListener {
                isPlaying = false
                updateNotification()
            }

            mediaPlayer.start()
            isPlaying = true
            updateNotification()

        } catch (_: Exception) {
            isPlaying = false
            updateNotification()
        }
    }

    private fun togglePlayback() {
        try {
            val mediaPlayer = player ?: return

            if (mediaPlayer.isPlaying) {
                mediaPlayer.pause()
                isPlaying = false
            } else {
                mediaPlayer.start()
                isPlaying = true
            }

            updateNotification()

        } catch (_: Exception) {
            isPlaying = false
        }
    }

    private fun stopPlayback() {
        try {
            player?.stop()
            player?.release()
        } catch (_: Exception) {
        }

        player = null
        isPlaying = false
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "LOYS Music Playback",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Kontrol pemutar musik LOYS"
            }

            val manager = getSystemService(
                NotificationManager::class.java
            )

            manager.createNotificationChannel(channel)
        }
    }

    private fun buildAction(
        action: String,
        title: String,
        icon: Int
    ): Notification.Action {

        val intent = Intent(this, LoysPlaybackService::class.java)
            .setAction(action)

        val pendingIntent = PendingIntent.getService(
            this,
            action.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                PendingIntent.FLAG_IMMUTABLE
        )

        return Notification.Action.Builder(
            icon,
            title,
            pendingIntent
        ).build()
    }

    private fun buildNotification(): Notification {
        val toggleIcon = if (isPlaying) {
            android.R.drawable.ic_media_pause
        } else {
            android.R.drawable.ic_media_play
        }

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }

        return builder
            .setContentTitle(songTitle)
            .setContentText(songArtist)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setOngoing(isPlaying)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .addAction(
                buildAction(
                    ACTION_TOGGLE,
                    if (isPlaying) "Pause" else "Play",
                    toggleIcon
                )
            )
            .addAction(
                buildAction(
                    ACTION_STOP,
                    "Stop",
                    android.R.drawable.ic_menu_close_clear_cancel
                )
            )
            .build()
    }

    private fun updateNotification() {
        val manager = getSystemService(
            NotificationManager::class.java
        )

        manager.notify(
            NOTIFICATION_ID,
            buildNotification()
        )
    }

    override fun onDestroy() {
        stopPlayback()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
