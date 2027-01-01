package com.example.data.local

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "worship_logs")
data class WorshipLogEntity(
    @PrimaryKey val dateKey: String,
    val fajrStatus: String = "NONE",
    val dhuhrStatus: String = "NONE",
    val asrStatus: String = "NONE",
    val maghribStatus: String = "NONE",
    val ishaStatus: String = "NONE",
    val witrDone: Boolean = false,
    val duhaDone: Boolean = false,
    val qiyamDone: Boolean = false,
    val fastingDone: Boolean = false,
    val taraweehDone: Boolean = false,
    val tasbihCount: Int = 0,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "quran_bookmarks")
data class QuranBookmarkEntity(
    @PrimaryKey val bookmarkId: String,
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_adhkar")
data class CustomDhikrEntity(
    @PrimaryKey val dhikrId: String,
    val title: String,
    val arabicText: String,
    val targetCount: Int = 33,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_adhkar")
data class FavoriteDhikrEntity(
    @PrimaryKey val dhikrId: String
)

@Entity(tableName = "favorite_mosques")
data class FavoriteMosqueEntity(
    @PrimaryKey val mosqueId: String,
    val name: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val city: String
)

@Entity(tableName = "memorization_progress")
data class MemorizationProgressEntity(
    @PrimaryKey val surahNumber: Int,
    val memorizedAyahs: Int,
    val totalAyahs: Int,
    val lastReviewedMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "worship_goals")
data class WorshipGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val targetPerWeek: Int,
    val completedThisWeek: Int = 0
)

@Entity(tableName = "cached_surahs")
data class CachedSurahEntity(
    @PrimaryKey val surahNumber: Int,
    val ayahsPayload: String,
    val fetchedAtMillis: Long = System.currentTimeMillis()
)

@Dao
interface MihrabDao {
    @Query("SELECT * FROM worship_logs ORDER BY dateKey DESC")
    fun observeWorshipLogs(): Flow<List<WorshipLogEntity>>

    @Query("SELECT * FROM worship_logs WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getWorshipLog(dateKey: String): WorshipLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorshipLog(log: WorshipLogEntity)

    @Query("SELECT * FROM quran_bookmarks ORDER BY createdAtMillis DESC")
    fun observeBookmarks(): Flow<List<QuranBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(bookmark: QuranBookmarkEntity)

    @Query("DELETE FROM quran_bookmarks WHERE bookmarkId = :id")
    suspend fun deleteBookmark(id: String)

    @Query("SELECT * FROM custom_adhkar ORDER BY createdAtMillis DESC")
    fun observeCustomAdhkar(): Flow<List<CustomDhikrEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomDhikr(dhikr: CustomDhikrEntity)

    @Query("DELETE FROM custom_adhkar WHERE dhikrId = :id")
    suspend fun deleteCustomDhikr(id: String)

    @Query("SELECT dhikrId FROM favorite_adhkar")
    fun observeFavoriteDhikrIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavoriteDhikr(fav: FavoriteDhikrEntity)

    @Query("DELETE FROM favorite_adhkar WHERE dhikrId = :id")
    suspend fun removeFavoriteDhikr(id: String)

    @Query("SELECT * FROM favorite_mosques")
    fun observeFavoriteMosques(): Flow<List<FavoriteMosqueEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavoriteMosque(mosque: FavoriteMosqueEntity)

    @Query("DELETE FROM favorite_mosques WHERE mosqueId = :id")
    suspend fun deleteFavoriteMosque(id: String)

    @Query("SELECT * FROM memorization_progress ORDER BY surahNumber ASC")
    fun observeMemorizationProgress(): Flow<List<MemorizationProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMemorization(progress: MemorizationProgressEntity)

    @Query("SELECT * FROM worship_goals ORDER BY id ASC")
    fun observeWorshipGoals(): Flow<List<WorshipGoalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorshipGoal(goal: WorshipGoalEntity)

    @Query("DELETE FROM worship_goals WHERE id = :id")
    suspend fun deleteWorshipGoal(id: Int)

    @Query("SELECT * FROM cached_surahs WHERE surahNumber = :surahNumber LIMIT 1")
    suspend fun getCachedSurah(surahNumber: Int): CachedSurahEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCachedSurah(surah: CachedSurahEntity)
}

@Database(
    entities = [
        WorshipLogEntity::class,
        QuranBookmarkEntity::class,
        CustomDhikrEntity::class,
        FavoriteDhikrEntity::class,
        FavoriteMosqueEntity::class,
        MemorizationProgressEntity::class,
        WorshipGoalEntity::class,
        CachedSurahEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MihrabDatabase : RoomDatabase() {
    abstract fun mihrabDao(): MihrabDao

    companion object {
        @Volatile
        private var INSTANCE: MihrabDatabase? = null

        fun getInstance(context: Context): MihrabDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MihrabDatabase::class.java,
                    "mihrab_offline.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
