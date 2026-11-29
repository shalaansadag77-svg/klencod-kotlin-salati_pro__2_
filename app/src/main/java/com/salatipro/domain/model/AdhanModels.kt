package com.salatipro.domain.model

import kotlinx.serialization.Serializable

enum class AlertMode(val arabicName: String, val englishName: String) {
    FULL_ADHAN("أذان كامل", "Full Adhan"),
    SHORT_ALERT("تنبيه مختصر", "Short Alert"),
    SILENT_NOTIFICATION("إشعار صامت", "Silent Notification"),
    OFF("متوقف", "Off")
}

@Serializable
data class AdhanSound(
    val id: String,
    val arabicName: String,
    val englishName: String,
    val muezzinArabic: String,
    val rawResName: String? = null,
    val customUri: String? = null,
    val isFajrSpecial: Boolean = false,
    val isUserImported: Boolean = false
)

@Serializable
data class PrayerAlertConfig(
    val prayerType: PrayerType,
    val mode: AlertMode = AlertMode.FULL_ADHAN,
    val soundId: String = "adhan_default",
    val preAdhanMinutes: Int = 10,
    val preAdhanEnabled: Boolean = false,
    val vibrate: Boolean = true
)
