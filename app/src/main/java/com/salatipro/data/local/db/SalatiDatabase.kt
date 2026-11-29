package com.salatipro.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        QuranBookmarkEntity::class,
        CachedSurahEntity::class,
        TasbihCounterEntity::class,
        FavoriteDhikrEntity::class,
        FavoriteSurahEntity::class,
        PrayerLogEntity::class,
        FastingLogEntity::class,
        CustomAdhanSoundEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SalatiDatabase : RoomDatabase() {
    abstract fun quranDao(): QuranDao
    abstract fun adhkarDao(): AdhkarDao
    abstract fun prayerLogDao(): PrayerLogDao
    abstract fun customAdhanDao(): CustomAdhanDao

    companion object {
        @Volatile
        private var INSTANCE: SalatiDatabase? = null

        fun getInstance(context: Context): SalatiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SalatiDatabase::class.java,
                    "salati_pro_db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
