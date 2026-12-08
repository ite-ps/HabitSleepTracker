package com.tracker.habitsleep.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.tracker.habitsleep.data.entity.SleepRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SleepDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateSleepRecord(record: SleepRecordEntity): Long

    @Update
    suspend fun updateSleepRecord(record: SleepRecordEntity)

    @Delete
    suspend fun deleteSleepRecord(record: SleepRecordEntity)

    @Query("SELECT * FROM sleep_records ORDER BY date DESC")
    fun getAllSleepRecords(): Flow<List<SleepRecordEntity>>

    @Query("SELECT * FROM sleep_records WHERE date = :date LIMIT 1")
    fun getSleepRecordForDate(date: String): Flow<SleepRecordEntity?>

    @Query("SELECT * FROM sleep_records ORDER BY date DESC LIMIT :limit")
    fun getRecentSleepRecords(limit: Int): Flow<List<SleepRecordEntity>>

    @Query("SELECT * FROM sleep_records WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    fun getSleepRecordsInRange(startDate: String, endDate: String): Flow<List<SleepRecordEntity>>

    @Query("SELECT AVG(durationMinutes) FROM sleep_records")
    suspend fun getAverageDurationMinutes(): Double?

    @Query("SELECT AVG(qualityRating) FROM sleep_records")
    suspend fun getAverageQualityRating(): Double?
}
