package com.tracker.habitsleep.data.repository

import com.tracker.habitsleep.data.dao.SleepDao
import com.tracker.habitsleep.data.entity.SleepRecordEntity
import com.tracker.habitsleep.model.SleepRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class SleepRepository(private val sleepDao: SleepDao) {

    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    val allSleepRecords: Flow<List<SleepRecord>> = sleepDao.getAllSleepRecords().map { list ->
        list.map { it.toModel() }
    }

    fun getSleepRecordForDate(date: LocalDate): Flow<SleepRecord?> {
        val dateStr = date.format(dateFormatter)
        return sleepDao.getSleepRecordForDate(dateStr).map { it?.toModel() }
    }

    fun getRecentRecords(limit: Int = 7): Flow<List<SleepRecord>> {
        return sleepDao.getRecentSleepRecords(limit).map { list ->
            list.map { it.toModel() }
        }
    }

    suspend fun saveSleepRecord(
        date: LocalDate,
        bedtimeMillis: Long,
        wakeTimeMillis: Long,
        qualityRating: Int,
        notes: String = "",
        factors: List<String> = emptyList(),
        id: Long = 0
    ): Long {
        val durationMinutes = ((wakeTimeMillis - bedtimeMillis) / (1000 * 60)).toInt().coerceAtLeast(0)
        val entity = SleepRecordEntity(
            id = id,
            date = date.format(dateFormatter),
            bedtimeMillis = bedtimeMillis,
            wakeTimeMillis = wakeTimeMillis,
            durationMinutes = durationMinutes,
            qualityRating = qualityRating,
            notes = notes,
            factors = factors.joinToString(",")
        )
        return sleepDao.insertOrUpdateSleepRecord(entity)
    }

    suspend fun deleteSleepRecord(recordId: Long, date: String) {
        val entity = SleepRecordEntity(
            id = recordId,
            date = date,
            bedtimeMillis = 0,
            wakeTimeMillis = 0,
            durationMinutes = 0,
            qualityRating = 0
        )
        sleepDao.deleteSleepRecord(entity)
    }

    suspend fun getAverageDurationMinutes(): Double? = sleepDao.getAverageDurationMinutes()

    suspend fun getAverageQualityRating(): Double? = sleepDao.getAverageQualityRating()

    private fun SleepRecordEntity.toModel(): SleepRecord {
        val factorsList = if (factors.isBlank()) emptyList() else factors.split(",").map { it.trim() }
        return SleepRecord(
            id = id,
            date = date,
            bedtimeMillis = bedtimeMillis,
            wakeTimeMillis = wakeTimeMillis,
            durationMinutes = durationMinutes,
            qualityRating = qualityRating,
            notes = notes,
            factors = factorsList
        )
    }
}
