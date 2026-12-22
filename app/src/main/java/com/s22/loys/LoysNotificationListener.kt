
package com.s22.loys

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class LoysNotificationListener : NotificationListenerService() {

    companion object {

        var controller: MediaController? = null

        var songTitle = "Nothing Playing"
        var artist = "Select a music app"
        var isPlaying = false
        var albumArt: Bitmap? = null
        var currentApp = ""

        const val ACTION_UPDATE =
            "com.s22.loys.MEDIA_UPDATE"

        private const val YOUTUBE_MUSIC =
            "com.google.android.apps.youtube.music"

        private const val SPOTIFY =
            "com.spotify.music"

        fun playPause() {

            val controls = controller?.transportControls ?: return

            if (isPlaying) {
                controls.pause()
            } else {
                controls.play()
            }
        }

        fun next() {
            controller?.transportControls?.skipToNext()
        }

        fun previous() {
            controller?.transportControls?.skipToPrevious()
        }
    }

    private var registeredController: MediaController? = null

    private val mediaCallback =
        object : MediaController.Callback() {

            override fun onMetadataChanged(
                metadata: MediaMetadata?
            ) {
                updateMusic()
            }

            override fun onPlaybackStateChanged(
                state: PlaybackState?
            ) {
                updateMusic()
            }

            override fun onSessionDestroyed() {

                registeredController?.unregisterCallback(
                    this
                )

                registeredController = null

                updateMusic()
            }
        }

    override fun onListenerConnected() {
        super.onListenerConnected()
        updateMusic()
    }

    override fun onNotificationPosted(
        sbn: StatusBarNotification?
    ) {
        updateMusic()
    }

    override fun onNotificationRemoved(
        sbn: StatusBarNotification?
    ) {
        updateMusic()
    }

    override fun onListenerDisconnected() {

        registeredController?.unregisterCallback(
            mediaCallback
        )

        registeredController = null
        controller = null

        songTitle = "Nothing Playing"
        artist = "Select a music app"
        albumArt = null
        currentApp = ""
        isPlaying = false

        sendUpdateBroadcast()

        super.onListenerDisconnected()
    }

    private fun updateMusic() {

        try {

            val manager = getSystemService(
                Context.MEDIA_SESSION_SERVICE
            ) as MediaSessionManager

            val sessions = manager.getActiveSessions(
                ComponentName(
                    this,
                    LoysNotificationListener::class.java
                )
            )

            val preferredPackages = listOf(
                YOUTUBE_MUSIC,
                SPOTIFY
            )

            // Cari aplikasi pilihan yang sedang memutar musik.
            val preferredPlaying = sessions.firstOrNull {
                it.packageName in preferredPackages &&
                    isSessionPlaying(it)
            }

            // Jika tidak ada, gunakan sesi lain yang sedang bermain.
            val anyPlaying = sessions.firstOrNull {
                isSessionPlaying(it)
            }

            // Jika tidak ada yang bermain, pertahankan sesi pilihan.
            val preferredSession = sessions.firstOrNull {
                it.packageName in preferredPackages
            }

            // Pilihan terakhir adalah sesi media aktif lainnya.
            val session = preferredPlaying
                ?: anyPlaying
                ?: preferredSession
                ?: sessions.firstOrNull()

            // Perbarui callback ketika sesi berganti.
            if (
                registeredController?.sessionToken !=
                session?.sessionToken
            ) {

                registeredController?.unregisterCallback(
                    mediaCallback
                )

                registeredController = session

                registeredController?.registerCallback(
                    mediaCallback
                )
            }

            controller = session

            val metadata = session?.metadata

            songTitle = metadata?.getString(
                MediaMetadata.METADATA_KEY_TITLE
            )?.takeIf {
                it.isNotBlank()
            } ?: "Nothing Playing"

            artist = metadata?.getString(
                MediaMetadata.METADATA_KEY_ARTIST
            )?.takeIf {
                it.isNotBlank()
            } ?: metadata?.getString(
                MediaMetadata.METADATA_KEY_ALBUM_ARTIST
            ) ?: "Unknown Artist"

            albumArt = metadata?.getBitmap(
                MediaMetadata.METADATA_KEY_ALBUM_ART
            ) ?: metadata?.getBitmap(
                MediaMetadata.METADATA_KEY_ART
            ) ?: metadata?.getBitmap(
                MediaMetadata.METADATA_KEY_DISPLAY_ICON
            )

            currentApp = when (session?.packageName) {

                YOUTUBE_MUSIC -> "YouTube Music"

                SPOTIFY -> "Spotify"

                else -> session?.packageName ?: ""
            }

            isPlaying = session?.let {
                isSessionPlaying(it)
            } ?: false

        } catch (_: SecurityException) {

            clearMediaState(
                "Media Access Required",
                "Enable notification access"
            )

        } catch (_: Exception) {

            clearMediaState(
                "Media Unavailable",
                "Waiting for media session"
            )
        }

        sendUpdateBroadcast()
    }

    private fun isSessionPlaying(
        session: MediaController
    ): Boolean {

        val state = session.playbackState?.state

        return state == PlaybackState.STATE_PLAYING ||
            state == PlaybackState.STATE_BUFFERING
    }

    private fun clearMediaState(
        title: String,
        description: String
    ) {

        registeredController?.unregisterCallback(
            mediaCallback
        )

        registeredController = null
        controller = null

        songTitle = title
        artist = description
        albumArt = null
        currentApp = ""
        isPlaying = false
    }

    private fun sendUpdateBroadcast() {

        sendBroadcast(
            Intent(ACTION_UPDATE).setPackage(packageName)
        )
    }

    override fun onDestroy() {

        registeredController?.unregisterCallback(
            mediaCallback
        )

        registeredController = null
        controller = null

        super.onDestroy()
    }
}
