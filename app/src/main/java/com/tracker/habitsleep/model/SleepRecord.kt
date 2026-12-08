package com.tracker.habitsleep.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SleepRecord(
    val id: Long,
    val date: String,
    val bedtimeMillis: Long,
    val wakeTimeMillis: Long,
    val durationMinutes: Int,
    val qualityRating: Int, // 1 to 5
    val notes: String,
    val factors: List<String>
) {
    val formattedDuration: String
        get() {
            val hours = durationMinutes / 60
            val minutes = durationMinutes % 60
            return when {
                hours > 0 && minutes > 0 -> "$hours ч $minutes мин"
                hours > 0 -> "$hours ч"
                else -> "$minutes мин"
            }
        }

    val formattedBedtime: String
        get() = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(bedtimeMillis))

    val formattedWakeTime: String
        get() = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(wakeTimeMillis))

    val qualityTitle: String
        get() = when (qualityRating) {
            5 -> "Отличный"
            4 -> "Хороший"
            3 -> "Нормальный"
            2 -> "Плохой"
            1 -> "Ужасный"
            else -> "Не указано"
        }
}
