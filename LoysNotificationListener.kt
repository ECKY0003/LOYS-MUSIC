
package com.s22.loys

import android.content.Intent
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class LoysNotificationListener : NotificationListenerService() {

    companion object {
        var controller: MediaController? = null
        var songTitle = "Nothing Playing"
        var artist = "Select a music app"
        var isPlaying = false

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
        val sessions = activeMediaSessions ?: emptyList()

        val session = sessions.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: sessions.firstOrNull()

        controller = session

        val metadata = session?.metadata

        songTitle = metadata?.getString(
            MediaMetadata.METADATA_KEY_TITLE
        ) ?: "Nothing Playing"

        artist = metadata?.getString(
            MediaMetadata.METADATA_KEY_ARTIST
        ) ?: "Select a music app"

        isPlaying =
            session?.playbackState?.state == PlaybackState.STATE_PLAYING

        sendBroadcast(
            Intent(ACTION_UPDATE).setPackage(packageName)
        )
    }
}
