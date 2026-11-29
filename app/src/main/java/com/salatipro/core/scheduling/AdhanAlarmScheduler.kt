package com.salatipro.core.scheduling

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.salatipro.core.calculation.HijriCalendarEngine
import com.salatipro.core.calculation.PrayerTimesCalculator
import com.salatipro.domain.model.AdhanSound
import com.salatipro.domain.model.AlertMode
import com.salatipro.domain.model.AppSettings
import com.salatipro.domain.model.PrayerType
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class AdhanAlarmScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun canScheduleExactAlarms(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else true
    }

    fun scheduleForSettings(settings: AppSettings, sounds: List<AdhanSound>) {
        val zone = runCatching { ZoneId.of(settings.selectedCity.timeZoneId) }.getOrDefault(ZoneId.systemDefault())
        val now = ZonedDateTime.now(zone)
        val soundMap = sounds.associateBy { it.id }

        // Schedule today and tomorrow so rollover is seamless even offline
        for (dayOffset in 0L..1L) {
            val targetDate = LocalDate.now(zone).plusDays(dayOffset)
            val times = PrayerTimesCalculator.calculateForDate(
                date = targetDate,
                latitude = settings.selectedCity.latitude,
                longitude = settings.selectedCity.longitude,
                zoneId = zone,
                method = settings.calculationMethod,
                asrMethod = settings.asrMethod,
                highLatitudeRule = settings.highLatitudeRule,
                manualOffsets = settings.manualOffsets,
                imsakMinutesBeforeFajr = settings.imsakMinutesBeforeFajr
            )

            PrayerType.obligatoryPrayers.forEachIndexed { index, prayer ->
                val config = settings.prayerAlerts[prayer] ?: return@forEachIndexed
                if (config.mode == AlertMode.OFF) return@forEachIndexed

                val triggerZdt = times.timeFor(prayer)
                val reqCodeBase = (dayOffset.toInt() * 100) + (index * 10)
                val sound = soundMap[config.soundId]

                if (triggerZdt.isAfter(now)) {
                    val intent = Intent(context, AdhanAlarmReceiver::class.java).apply {
                        putExtra(AdhanAlarmReceiver.EXTRA_PRAYER_NAME, prayer.arabicName)
                        putExtra(AdhanAlarmReceiver.EXTRA_CITY_NAME, settings.selectedCity.arabicName)
                        putExtra(AdhanAlarmReceiver.EXTRA_ALERT_MODE, config.mode.name)
                        putExtra(AdhanAlarmReceiver.EXTRA_RAW_RES, sound?.rawResName ?: "adhan_default")
                        putExtra(AdhanAlarmReceiver.EXTRA_CUSTOM_URI, sound?.customUri)
                        putExtra(AdhanAlarmReceiver.EXTRA_VOLUME, settings.adhanVolumePercent)
                        putExtra(AdhanAlarmReceiver.EXTRA_VIBRATE, settings.vibrationEnabled && config.vibrate)
                        putExtra(AdhanAlarmReceiver.EXTRA_IS_PRE_ADHAN, false)
                    }
                    scheduleExact(reqCodeBase, triggerZdt.toInstant().toEpochMilli(), intent)
                }

                // Pre-Adhan Reminder
                if (config.preAdhanEnabled && config.preAdhanMinutes > 0) {
                    val preZdt = triggerZdt.minusMinutes(config.preAdhanMinutes.toLong())
                    if (preZdt.isAfter(now)) {
                        val preIntent = Intent(context, AdhanAlarmReceiver::class.java).apply {
                            putExtra(AdhanAlarmReceiver.EXTRA_PRAYER_NAME, prayer.arabicName)
                            putExtra(AdhanAlarmReceiver.EXTRA_CITY_NAME, settings.selectedCity.arabicName)
                            putExtra(AdhanAlarmReceiver.EXTRA_ALERT_MODE, AlertMode.SHORT_ALERT.name)
                            putExtra(AdhanAlarmReceiver.EXTRA_RAW_RES, "pre_adhan_tone")
                            putExtra(AdhanAlarmReceiver.EXTRA_VOLUME, settings.adhanVolumePercent)
                            putExtra(AdhanAlarmReceiver.EXTRA_VIBRATE, settings.vibrationEnabled)
                            putExtra(AdhanAlarmReceiver.EXTRA_IS_PRE_ADHAN, true)
                            putExtra(AdhanAlarmReceiver.EXTRA_PRE_MINUTES, config.preAdhanMinutes)
                        }
                        scheduleExact(reqCodeBase + 1, preZdt.toInstant().toEpochMilli(), preIntent)
                    }
                }
            }

            // Ramadan Suhoor Alert (30 min before Imsak)
            if (HijriCalendarEngine.isRamadan(targetDate, settings.hijriDayOffset) && settings.suhoorAlertEnabled) {
                val suhoorTime = times.imsak.minusMinutes(30)
                if (suhoorTime.isAfter(now)) {
                    val suhoorIntent = Intent(context, AdhanAlarmReceiver::class.java).apply {
                        putExtra(AdhanAlarmReceiver.EXTRA_PRAYER_NAME, "السحور")
                        putExtra(AdhanAlarmReceiver.EXTRA_CITY_NAME, settings.selectedCity.arabicName)
                        putExtra(AdhanAlarmReceiver.EXTRA_ALERT_MODE, AlertMode.SHORT_ALERT.name)
                        putExtra(AdhanAlarmReceiver.EXTRA_RAW_RES, "pre_adhan_tone")
                        putExtra(AdhanAlarmReceiver.EXTRA_VOLUME, settings.adhanVolumePercent)
                        putExtra(AdhanAlarmReceiver.EXTRA_VIBRATE, settings.vibrationEnabled)
                    }
                    scheduleExact(500 + dayOffset.toInt(), suhoorTime.toInstant().toEpochMilli(), suhoorIntent)
                }
            }
        }
    }

    private fun scheduleExact(requestCode: Int, triggerAtMillis: Long, intent: Intent) {
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching {
            if (canScheduleExactAlarms()) {
                val info = AlarmManager.AlarmClockInfo(triggerAtMillis, pi)
                alarmManager.setAlarmClock(info, pi)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            }
        }
    }
}
