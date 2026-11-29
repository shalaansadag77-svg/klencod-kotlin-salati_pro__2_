package com.salatipro.di

import android.content.Context
import com.salatipro.core.audio.AdhanAudioPlayer
import com.salatipro.core.location.LocationManagerHelper
import com.salatipro.core.scheduling.AdhanAlarmScheduler
import com.salatipro.core.sensors.CompassSensorManager
import com.salatipro.data.local.assets.LocalAssetDataSource
import com.salatipro.data.local.datastore.SettingsDataStore
import com.salatipro.data.local.db.SalatiDatabase
import com.salatipro.data.repository.AdhanRepositoryImpl
import com.salatipro.data.repository.AdhkarRepositoryImpl
import com.salatipro.data.repository.PrayerLogRepositoryImpl
import com.salatipro.data.repository.QuranRepositoryImpl
import com.salatipro.data.repository.SettingsRepositoryImpl
import com.salatipro.domain.repository.AdhanRepository
import com.salatipro.domain.repository.AdhkarRepository
import com.salatipro.domain.repository.PrayerLogRepository
import com.salatipro.domain.repository.QuranRepository
import com.salatipro.domain.repository.SettingsRepository
import com.salatipro.domain.usecase.CalculatePrayerTimesUseCase
import com.salatipro.domain.usecase.GetNextPrayerUseCase

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database = SalatiDatabase.getInstance(appContext)
    private val dataStore = SettingsDataStore(appContext)
    private val assetDataSource = LocalAssetDataSource(appContext)

    val settingsRepository: SettingsRepository = SettingsRepositoryImpl(dataStore, assetDataSource)
    val quranRepository: QuranRepository = QuranRepositoryImpl(assetDataSource, database.quranDao(), dataStore)
    val adhkarRepository: AdhkarRepository = AdhkarRepositoryImpl(assetDataSource, database.adhkarDao())
    val prayerLogRepository: PrayerLogRepository = PrayerLogRepositoryImpl(database.prayerLogDao())
    val adhanRepository: AdhanRepository = AdhanRepositoryImpl(database.customAdhanDao())

    val calculatePrayerTimesUseCase = CalculatePrayerTimesUseCase()
    val getNextPrayerUseCase = GetNextPrayerUseCase(calculatePrayerTimesUseCase)

    val alarmScheduler = AdhanAlarmScheduler(appContext)
    val audioPlayer = AdhanAudioPlayer(appContext)
    val locationHelper = LocationManagerHelper(appContext)
    val compassManager = CompassSensorManager(appContext)
}
