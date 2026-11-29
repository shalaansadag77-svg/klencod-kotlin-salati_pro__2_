package com.salatipro.core.audio

import android.content.Context
import android.net.Uri
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

class AdhanAudioPlayer(private val context: Context) {
    private var player: ExoPlayer? = null

    fun playRawResource(
        rawResName: String,
        volumePercent: Int = 85,
        onCompleted: (() -> Unit)? = null
    ) {
        val resId = context.resources.getIdentifier(rawResName, "raw", context.packageName)
        if (resId == 0) {
            onCompleted?.invoke()
            return
        }
        val uri = Uri.parse("android.resource://${context.packageName}/$resId")
        playUri(uri, volumePercent, onCompleted)
    }

    fun playUri(
        uri: Uri,
        volumePercent: Int = 85,
        onCompleted: (() -> Unit)? = null
    ) {
        stop()
        val attrs = AudioAttributes.Builder()
            .setUsage(C.USAGE_ALARM)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        val exo = ExoPlayer.Builder(context).build().apply {
            setAudioAttributes(attrs, true)
            volume = (volumePercent.coerceIn(5, 100)) / 100f
            setMediaItem(MediaItem.fromUri(uri))
            addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(playbackState: Int) {
                    if (playbackState == Player.STATE_ENDED) {
                        onCompleted?.invoke()
                    }
                }
            })
            prepare()
            play()
        }
        player = exo
    }

    fun stop() {
        player?.run {
            stop()
            release()
        }
        player = null
    }
}
