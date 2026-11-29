package com.salatipro.data.local.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface QuranDao {
    @Query("SELECT * FROM quran_bookmarks ORDER BY createdAtMillis DESC")
    fun observeBookmarks(): Flow<List<QuranBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: QuranBookmarkEntity)

    @Delete
    suspend fun deleteBookmark(bookmark: QuranBookmarkEntity)

    @Query("SELECT * FROM cached_surahs WHERE surahNumber = :surahNumber")
    suspend fun getCachedSurah(surahNumber: Int): CachedSurahEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun cacheSurah(entity: CachedSurahEntity)

    @Query("SELECT surahNumber FROM favorite_surahs")
    fun observeFavoriteSurahs(): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavoriteSurah(entity: FavoriteSurahEntity)

    @Query("DELETE FROM favorite_surahs WHERE surahNumber = :surahNumber")
    suspend fun removeFavoriteSurah(surahNumber: Int)
}

@Dao
interface AdhkarDao {
    @Query("SELECT * FROM tasbih_counters ORDER BY id ASC")
    fun observeTasbihCounters(): Flow<List<TasbihCounterEntity>>

    @Query("SELECT COUNT(*) FROM tasbih_counters")
    suspend fun countTasbih(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasbih(counter: TasbihCounterEntity)

    @Update
    suspend fun updateTasbih(counter: TasbihCounterEntity)

    @Delete
    suspend fun deleteTasbih(counter: TasbihCounterEntity)

    @Query("SELECT dhikrId FROM favorite_adhkar")
    fun observeFavoriteDhikrIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavoriteDhikr(entity: FavoriteDhikrEntity)

    @Query("DELETE FROM favorite_adhkar WHERE dhikrId = :id")
    suspend fun removeFavoriteDhikr(id: String)
}

@Dao
interface PrayerLogDao {
    @Query("SELECT * FROM prayer_logs ORDER BY dateIso DESC LIMIT 30")
    fun observeRecentPrayerLogs(): Flow<List<PrayerLogEntity>>

    @Query("SELECT * FROM prayer_logs WHERE dateIso = :dateIso")
    fun observePrayerLog(dateIso: String): Flow<PrayerLogEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPrayerLog(entry: PrayerLogEntity)

    @Query("SELECT * FROM fasting_logs ORDER BY dateIso DESC LIMIT 40")
    fun observeFastingLogs(): Flow<List<FastingLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFastingLog(entry: FastingLogEntity)
}

@Dao
interface CustomAdhanDao {
    @Query("SELECT * FROM custom_adhan_sounds ORDER BY arabicName ASC")
    fun observeCustomSounds(): Flow<List<CustomAdhanSoundEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomSound(sound: CustomAdhanSoundEntity)

    @Query("DELETE FROM custom_adhan_sounds WHERE id = :id")
    suspend fun deleteCustomSound(id: String)
}
