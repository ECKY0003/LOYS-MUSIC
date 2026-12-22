
package com.s22.loys

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.IBinder

class LoysPlaybackService : Service() {

    companion object {
        const val ACTION_PLAY = "com.s22.loys.PLAY"
        const val ACTION_TOGGLE = "com.s22.loys.TOGGLE"
        const val ACTION_STOP = "com.s22.loys.STOP"

        const val ACTION_STATE_CHANGED =
            "com.s22.loys.LOCAL_STATE_CHANGED"

        const val EXTRA_URI = "song_uri"
        const val EXTRA_TITLE = "song_title"
        const val EXTRA_ARTIST = "song_artist"

        const val EXTRA_IS_PLAYING = "is_playing"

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
                } else {
                    stopSelf()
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

            else -> {
                if (player == null) {
                    stopSelf()
                }
            }
        }

        return START_NOT_STICKY
    }

    @Suppress("DEPRECATION")
    private fun getSongUri(intent: Intent): Uri? {
        return if (Build.VERSION.SDK_INT >= 33) {
            intent.getParcelableExtra(
                EXTRA_URI,
                Uri::class.java
            )
        } else {
            intent.getParcelableExtra(EXTRA_URI)
        }
    }

    private fun playSong(uri: Uri) {
        stopPlayerOnly()

        try {
            val mediaPlayer = MediaPlayer.create(
                applicationContext,
                uri,
                null,
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(
                        AudioAttributes.CONTENT_TYPE_MUSIC
                    )
                    .build(),
                0
            )

            if (mediaPlayer == null) {
                isPlaying = false
                updateNotification()
                broadcastState()
                return
            }

            player = mediaPlayer

            mediaPlayer.setWakeMode(
                applicationContext,
                android.os.PowerManager.PARTIAL_WAKE_LOCK
            )

            mediaPlayer.setOnCompletionListener {
                isPlaying = false
                updateNotification()
                broadcastState()
            }

            mediaPlayer.setOnErrorListener { _, _, _ ->
                isPlaying = false
                stopPlayerOnly()
                updateNotification()
                broadcastState()
                true
            }

            mediaPlayer.start()

            isPlaying = true

            updateNotification()
            broadcastState()

        } catch (_: Exception) {
            stopPlayerOnly()
            isPlaying = false
            updateNotification()
            broadcastState()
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
            broadcastState()

        } catch (_: Exception) {
            isPlaying = false
            updateNotification()
            broadcastState()
        }
    }

    private fun stopPlayerOnly() {
        try {
            player?.setOnCompletionListener(null)
            player?.setOnErrorListener(null)
            player?.stop()
        } catch (_: Exception) {
        }

        try {
            player?.release()
        } catch (_: Exception) {
        }

        player = null
        isPlaying = false
    }

    private fun stopPlayback() {
        stopPlayerOnly()
        broadcastState()
    }

    private fun broadcastState() {
        val intent = Intent(ACTION_STATE_CHANGED).apply {
            setPackage(packageName)
            putExtra(EXTRA_TITLE, songTitle)
            putExtra(EXTRA_ARTIST, songArtist)
            putExtra(EXTRA_IS_PLAYING, isPlaying)
        }

        sendBroadcast(intent)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                CHANNEL_ID,
                "LOYS Music Playback",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Kontrol pemutar musik LOYS"
                setShowBadge(false)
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

        val intent = Intent(
            this,
            LoysPlaybackService::class.java
        ).apply {
            this.action = action
        }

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

        val toggleTitle = if (isPlaying) {
            "Pause"
        } else {
            "Play"
        }

        val openAppIntent = Intent(
            this,
            MainActivity::class.java
        ).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or
                Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val contentPendingIntent = PendingIntent.getActivity(
            this,
            2001,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                PendingIntent.FLAG_IMMUTABLE
        )

        val builder = if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
        ) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }

        return builder
            .setContentTitle(songTitle)
            .setContentText(songArtist)
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentIntent(contentPendingIntent)
            .setOngoing(isPlaying)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setCategory(Notification.CATEGORY_TRANSPORT)
            .addAction(
                buildAction(
                    ACTION_TOGGLE,
                    toggleTitle,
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
