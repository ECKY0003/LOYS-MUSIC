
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

        const val ACTION_UPDATE = "com.s22.loys.MEDIA_UPDATE"

        fun playPause() {
            val controls = controller?.transportControls ?: return
            if (isPlaying) controls.pause() else controls.play()
        }

        fun next() {
            controller?.transportControls?.skipToNext()
        }

        fun previous() {
            controller?.transportControls?.skipToPrevious()
        }
    }

    private var registeredController: MediaController? = null

    private val mediaCallback = object : MediaController.Callback() {

        override fun onMetadataChanged(metadata: MediaMetadata?) {
            updateMusic()
        }

        override fun onPlaybackStateChanged(state: PlaybackState?) {
            updateMusic()
        }

        override fun onSessionDestroyed() {
            registeredController = null
            updateMusic()
        }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        updateMusic()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        updateMusic()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        updateMusic()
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
                "com.google.android.apps.youtube.music",
                "com.spotify.music"
            )

            val session =
                sessions.firstOrNull {
                    it.packageName in preferredPackages &&
                    it.playbackState?.state == PlaybackState.STATE_PLAYING
                }
                ?: sessions.firstOrNull {
                    it.playbackState?.state == PlaybackState.STATE_PLAYING
                }
                ?: sessions.firstOrNull {
                    it.packageName in preferredPackages
                }
                ?: sessions.firstOrNull()

            if (registeredController?.sessionToken != session?.sessionToken) {
                registeredController?.unregisterCallback(mediaCallback)
                registeredController = session

                registeredController?.registerCallback(mediaCallback)
            }

            controller = session

            val metadata = session?.metadata

            songTitle = metadata?.getString(
                MediaMetadata.METADATA_KEY_TITLE
            ) ?: "Nothing Playing"

            artist = metadata?.getString(
                MediaMetadata.METADATA_KEY_ARTIST
            ) ?: "Select a music app"

            albumArt =
                metadata?.getBitmap(
                    MediaMetadata.METADATA_KEY_ALBUM_ART
                ) ?: metadata?.getBitmap(
                    MediaMetadata.METADATA_KEY_ART
                )

            currentApp = when (session?.packageName) {
                "com.google.android.apps.youtube.music" -> "YouTube Music"
                "com.spotify.music" -> "Spotify"
                else -> session?.packageName ?: ""
            }

            isPlaying =
                session?.playbackState?.state ==
                    PlaybackState.STATE_PLAYING

        } catch (e: SecurityException) {
            registeredController?.unregisterCallback(mediaCallback)
            registeredController = null
            controller = null
            songTitle = "Media Access Required"
            artist = "Enable notification access"
            albumArt = null
            currentApp = ""
            isPlaying = false
        }

        sendBroadcast(
            Intent(ACTION_UPDATE).setPackage(packageName)
        )
    }

    override fun onDestroy() {
        registeredController?.unregisterCallback(mediaCallback)
        registeredController = null
        super.onDestroy()
    }
}
