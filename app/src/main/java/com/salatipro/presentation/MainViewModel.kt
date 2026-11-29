package com.salatipro.presentation

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.salatipro.core.audio.AdhanForegroundService
import com.salatipro.core.calculation.HijriCalendarEngine
import com.salatipro.core.calculation.QiblaCalculator
import com.salatipro.core.permissions.PermissionHelper
import com.salatipro.core.permissions.SystemReadinessStatus
import com.salatipro.core.sensors.CompassReading
import com.salatipro.core.util.BackupManager
import com.salatipro.core.widget.PrayerTimesWidgetProvider
import com.salatipro.di.AppContainer
import com.salatipro.domain.model.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZonedDateTime

data class HomeUiState(
    val settings: AppSettings = AppSettings(),
    val todayTimes: PrayerTimesDay? = null,
    val nextPrayer: NextPrayerInfo? = null,
    val hijriDate: HijriDate = HijriCalendarEngine.gregorianToHijri(LocalDate.now()),
    val gregorianDate: LocalDate = LocalDate.now(),
    val isRamadan: Boolean = false,
    val duaOfTheDay: DhikrItem? = null,
    val readiness: SystemReadinessStatus = SystemReadinessStatus(true, true, false, false),
    val locationStatusMessage: String? = null
)

class MainViewModel(
    private val container: AppContainer,
    private val appContext: Context
) : ViewModel() {

    val settings: StateFlow<AppSettings> = container.settingsRepository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    val allSounds: StateFlow<List<AdhanSound>> = container.adhanRepository.allSounds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarks: StateFlow<List<QuranBookmark>> = container.quranRepository.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteSurahs: StateFlow<List<Int>> = container.quranRepository.favoriteSurahNumbers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val readingProgress: StateFlow<ReadingProgress> = container.quranRepository.readingProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReadingProgress())

    val tasbihCounters: StateFlow<List<TasbihCounter>> = container.adhkarRepository.tasbihCounters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteDhikrIds: StateFlow<List<String>> = container.adhkarRepository.favoriteDhikrIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayPrayerLog: StateFlow<PrayerLogEntry> = container.prayerLogRepository
        .observeTodayPrayerLog(LocalDate.now().toString())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PrayerLogEntry(LocalDate.now().toString()))

    val recentPrayerLogs: StateFlow<List<PrayerLogEntry>> = container.prayerLogRepository.recentPrayerLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val fastingLogs: StateFlow<List<FastingLogEntry>> = container.prayerLogRepository.fastingLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val compassReading: StateFlow<CompassReading> = container.compassManager.observeAzimuth()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CompassReading())

    private val _worldCities = MutableStateFlow<List<CityInfo>>(emptyList())
    val worldCities: StateFlow<List<CityInfo>> = _worldCities.asStateFlow()

    private val _surahs = MutableStateFlow<List<SurahMeta>>(emptyList())
    val surahs: StateFlow<List<SurahMeta>> = _surahs.asStateFlow()

    private val _dhikrCategories = MutableStateFlow<List<DhikrCategory>>(emptyList())
    val dhikrCategories: StateFlow<List<DhikrCategory>> = _dhikrCategories.asStateFlow()

    private val _allAdhkar = MutableStateFlow<List<DhikrItem>>(emptyList())
    val allAdhkar: StateFlow<List<DhikrItem>> = _allAdhkar.asStateFlow()

    private val _asmaUlHusna = MutableStateFlow<List<AsmaAllah>>(emptyList())
    val asmaUlHusna: StateFlow<List<AsmaAllah>> = _asmaUlHusna.asStateFlow()

    private val _homeState = MutableStateFlow(HomeUiState())
    val homeState: StateFlow<HomeUiState> = _homeState.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    init {
        loadStaticAssets()
        startLiveCountdownTicker()
    }

    private fun loadStaticAssets() {
        viewModelScope.launch {
            _worldCities.value = container.settingsRepository.getWorldCities()
            _surahs.value = container.quranRepository.getAllSurahs()
            _dhikrCategories.value = container.adhkarRepository.getCategories()
            _allAdhkar.value = container.adhkarRepository.getAllItems()
            _asmaUlHusna.value = container.adhkarRepository.getAsmaUlHusna()
            container.adhkarRepository.ensureDefaultTasbihCounters()
        }
    }

    private fun startLiveCountdownTicker() {
        viewModelScope.launch {
            while (true) {
                val currentSettings = settings.value
                val now = ZonedDateTime.now()
                val (today, next) = container.getNextPrayerUseCase(currentSettings, now)
                val todayDate = LocalDate.now()
                val hijri = HijriCalendarEngine.gregorianToHijri(todayDate, currentSettings.hijriDayOffset)
                val adhkar = _allAdhkar.value
                val dua = if (adhkar.isNotEmpty()) adhkar[todayDate.dayOfYear % adhkar.size] else null

                _homeState.value = HomeUiState(
                    settings = currentSettings,
                    todayTimes = today,
                    nextPrayer = next,
                    hijriDate = hijri,
                    gregorianDate = todayDate,
                    isRamadan = hijri.month == 9,
                    duaOfTheDay = dua,
                    readiness = PermissionHelper.checkReadiness(appContext),
                    locationStatusMessage = _homeState.value.locationStatusMessage
                )
                delay(1000L)
            }
        }
    }

    fun refreshReadiness() {
        _homeState.update { it.copy(readiness = PermissionHelper.checkReadiness(appContext)) }
    }

    fun clearStatusBanner() { _statusBanner.value = null }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch {
            container.settingsRepository.update(transform)
            val updated = container.settingsRepository.settings.first()
            val sounds = container.adhanRepository.allSounds.first()
            container.alarmScheduler.scheduleForSettings(updated, sounds)
            PrayerTimesWidgetProvider.updateAllWidgets(appContext)
        }
    }

    fun detectCurrentLocation() {
        viewModelScope.launch {
            _homeState.update { it.copy(locationStatusMessage = "جاري تحديد الموقع...") }
            val result = container.locationHelper.getCurrentCity()
            result.onSuccess { city ->
                updateSettings { it.copy(selectedCity = city, useGpsLocation = true) }
                _homeState.update { it.copy(locationStatusMessage = "تم التحديث عبر GPS: ${city.arabicName}") }
            }.onFailure { err ->
                _homeState.update { it.copy(locationStatusMessage = err.message ?: "تعذر تحديد الموقع") }
            }
        }
    }

    fun selectManualCity(city: CityInfo) {
        updateSettings { it.copy(selectedCity = city, useGpsLocation = false) }
        _homeState.update { it.copy(locationStatusMessage = "مدينة مختارة يدوياً: ${city.arabicName}") }
    }

    fun qiblaBearing(): Double {
        val city = settings.value.selectedCity
        return QiblaCalculator.calculateQiblaDirection(city.latitude, city.longitude)
    }

    fun distanceToKaabaKm(): Double {
        val city = settings.value.selectedCity
        return QiblaCalculator.distanceToKaabaKm(city.latitude, city.longitude)
    }

    // ---- Quran Actions ----
    suspend fun loadSurahAyahs(surahNumber: Int): Result<List<Ayah>> =
        container.quranRepository.getSurahAyahs(surahNumber)

    fun saveReadingProgress(surahNumber: Int, ayahNumber: Int, surahName: String) {
        viewModelScope.launch {
            container.quranRepository.saveReadingProgress(
                ReadingProgress(surahNumber, ayahNumber, surahName, System.currentTimeMillis())
            )
        }
    }

    fun addQuranBookmark(surahNumber: Int, ayahNumber: Int, surahName: String) {
        viewModelScope.launch {
            container.quranRepository.addBookmark(QuranBookmark(surahNumber = surahNumber, ayahNumber = ayahNumber, surahName = surahName))
            _statusBanner.value = "تمت إضافة علامة مرجعية: $surahName (آية $ayahNumber)"
        }
    }

    fun deleteQuranBookmark(bookmark: QuranBookmark) {
        viewModelScope.launch { container.quranRepository.deleteBookmark(bookmark) }
    }

    fun toggleFavoriteSurah(surahNumber: Int) {
        viewModelScope.launch {
            val isFav = favoriteSurahs.value.contains(surahNumber)
            container.quranRepository.toggleFavoriteSurah(surahNumber, isFav)
        }
    }

    // ---- Adhkar & Tasbih ----
    fun toggleFavoriteDhikr(id: String) {
        viewModelScope.launch {
            val isFav = favoriteDhikrIds.value.contains(id)
            container.adhkarRepository.toggleFavoriteDhikr(id, isFav)
        }
    }

    fun incrementTasbih(counter: TasbihCounter) {
        viewModelScope.launch { container.adhkarRepository.incrementTasbih(counter) }
    }

    fun resetTasbih(counter: TasbihCounter) {
        viewModelScope.launch { container.adhkarRepository.resetTasbih(counter) }
    }

    fun addCustomTasbih(title: String, goal: Int) {
        if (title.isBlank()) return
        viewModelScope.launch { container.adhkarRepository.addCustomTasbih(title, goal) }
    }

    fun deleteTasbih(counter: TasbihCounter) {
        viewModelScope.launch { container.adhkarRepository.deleteTasbih(counter) }
    }

    // ---- Prayer & Fasting Logs ----
    fun togglePrayerLogged(prayer: PrayerType) {
        viewModelScope.launch {
            val cur = todayPrayerLog.value
            val updated = when (prayer) {
                PrayerType.FAJR -> cur.copy(fajr = !cur.fajr)
                PrayerType.DHUHR -> cur.copy(dhuhr = !cur.dhuhr)
                PrayerType.ASR -> cur.copy(asr = !cur.asr)
                PrayerType.MAGHRIB -> cur.copy(maghrib = !cur.maghrib)
                PrayerType.ISHA -> cur.copy(isha = !cur.isha)
                else -> cur
            }
            container.prayerLogRepository.upsertPrayerLog(updated)
        }
    }

    fun toggleFastingToday() {
        viewModelScope.launch {
            val todayIso = LocalDate.now().toString()
            val existing = fastingLogs.value.find { it.dateIso == todayIso }
            val updated = FastingLogEntry(todayIso, fasted = !(existing?.fasted ?: false))
            container.prayerLogRepository.upsertFastingLog(updated)
        }
    }

    // ---- Adhan Audio & Test ----
    fun previewSound(sound: AdhanSound) {
        val vol = settings.value.adhanVolumePercent
        if (!sound.customUri.isNullOrBlank()) {
            container.audioPlayer.playUri(android.net.Uri.parse(sound.customUri), vol)
        } else {
            container.audioPlayer.playRawResource(sound.rawResName ?: "adhan_default", vol)
        }
    }

    fun stopPreview() {
        container.audioPlayer.stop()
    }

    fun importUserAdhanSound(name: String, uri: String) {
        viewModelScope.launch {
            container.adhanRepository.addUserSound(name, uri)
            _statusBanner.value = "تمت إضافة ملف الأذان: $name"
        }
    }

    fun deleteUserAdhanSound(id: String) {
        viewModelScope.launch { container.adhanRepository.removeUserSound(id) }
    }

    fun testAdhanForegroundService() {
        val s = settings.value
        val intent = Intent(appContext, AdhanForegroundService::class.java).apply {
            action = AdhanForegroundService.ACTION_PLAY
            putExtra(AdhanForegroundService.EXTRA_TITLE, "اختبار نظام الأذان — صلاتي برو")
            putExtra(AdhanForegroundService.EXTRA_BODY, "نظام الأذان يعمل بنجاح (${s.selectedCity.arabicName})")
            putExtra(AdhanForegroundService.EXTRA_RAW_RES, "adhan_default")
            putExtra(AdhanForegroundService.EXTRA_VOLUME, s.adhanVolumePercent)
            putExtra(AdhanForegroundService.EXTRA_VIBRATE, s.vibrationEnabled)
        }
        ContextCompat.startForegroundService(appContext, intent)
    }

    fun playQuranSurahAudio(surahNumber: Int) {
        val padded = surahNumber.toString().padStart(3, '0')
        val url = "https://server8.mp3quran.net/afs/$padded.mp3"
        container.audioPlayer.playUri(android.net.Uri.parse(url), settings.value.adhanVolumePercent)
        _statusBanner.value = "جاري تشغيل التلاوة (الشيخ مشاري العفاسي)..."
    }

    // ---- Backup ----
    fun exportBackupJson(): String = BackupManager.exportSettingsJson(settings.value)

    fun importBackupJson(raw: String): Boolean {
        val parsed = BackupManager.importSettingsJson(raw)
        return parsed.fold(
            onSuccess = { restored ->
                viewModelScope.launch { container.settingsRepository.replace(restored) }
                _statusBanner.value = "تمت استعادة الإعدادات بنجاح"
                true
            },
            onFailure = {
                _statusBanner.value = "ملف النسخة الاحتياطية غير صالح"
                false
            }
        )
    }

    override fun onCleared() {
        container.audioPlayer.stop()
        super.onCleared()
    }
}

class MainViewModelFactory(
    private val container: AppContainer,
    private val appContext: Context
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return MainViewModel(container, appContext) as T
    }
}
