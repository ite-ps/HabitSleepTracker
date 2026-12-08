package com.tracker.habitsleep.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "sleep_records",
    indices = [
        Index(value = ["date"], unique = true)
    ]
)
data class SleepRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String, // Format: YYYY-MM-DD
    val bedtimeMillis: Long,
    val wakeTimeMillis: Long,
    val durationMinutes: Int,
    val qualityRating: Int, // 1 to 5
    val notes: String = "",
    val factors: String = "" // comma-separated factors: e.g., "Кофеин,Гаджеты,Спорт"
)
