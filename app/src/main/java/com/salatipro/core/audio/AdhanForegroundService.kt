package com.salatipro.core.audio

import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import com.salatipro.MainActivity
import com.salatipro.R
import com.salatipro.core.notifications.NotificationHelper

class AdhanForegroundService : Service() {

    private lateinit var audioPlayer: AdhanAudioPlayer

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannels(this)
        audioPlayer = AdhanAudioPlayer(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopPlaybackAndSelf()
            return START_NOT_STICKY
        }

        val title = intent?.getStringExtra(EXTRA_TITLE) ?: "حان الآن موعد الصلاة"
        val body = intent?.getStringExtra(EXTRA_BODY) ?: "صلاتي برو"
        val rawResName = intent?.getStringExtra(EXTRA_RAW_RES) ?: "adhan_default"
        val customUri = intent?.getStringExtra(EXTRA_CUSTOM_URI)
        val volume = intent?.getIntExtra(EXTRA_VOLUME, 85) ?: 85
        val vibrate = intent?.getBooleanExtra(EXTRA_VIBRATE, true) ?: true

        val openAppIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = PendingIntent.getService(
            this, 1,
            Intent(this, AdhanForegroundService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, NotificationHelper.CHANNEL_ADHAN)
            .setSmallIcon(R.drawable.ic_notification_mosque)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setContentIntent(openAppIntent)
            .addAction(0, "إيقاف الأذان", stopIntent)
            .setOngoing(true)
            .build()

        startForeground(NOTIFICATION_ID, notification)

        if (vibrate) triggerVibration()

        if (!customUri.isNullOrBlank()) {
            audioPlayer.playUri(Uri.parse(customUri), volume) { stopPlaybackAndSelf() }
        } else {
            audioPlayer.playRawResource(rawResName, volume) { stopPlaybackAndSelf() }
        }

        return START_NOT_STICKY
    }

    private fun triggerVibration() {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 400, 200, 400), -1))
        }
    }

    private fun stopPlaybackAndSelf() {
        audioPlayer.stop()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        audioPlayer.stop()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_PLAY = "com.salatipro.ACTION_PLAY_ADHAN"
        const val ACTION_STOP = "com.salatipro.ACTION_STOP_ADHAN"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_BODY = "extra_body"
        const val EXTRA_RAW_RES = "extra_raw_res"
        const val EXTRA_CUSTOM_URI = "extra_custom_uri"
        const val EXTRA_VOLUME = "extra_volume"
        const val EXTRA_VIBRATE = "extra_vibrate"
        private const val NOTIFICATION_ID = 7001
    }
}
