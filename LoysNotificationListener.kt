
package com.s22.loys

import android.content.Intent
import android.media.MediaMetadata
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

class LoysNotificationListener : NotificationListenerService() {

    companion object {
        var songTitle = "Nothing Playing"
        var artist = "Select a music app"
        var isPlaying = false

        const val ACTION_UPDATE = "com.s22.loys.MEDIA_UPDATE"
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
