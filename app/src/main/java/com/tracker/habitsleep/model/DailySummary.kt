package com.tracker.habitsleep.model

data class DailySummary(
    val date: String,
    val completedHabitsCount: Int,
    val totalHabitsCount: Int,
    val sleepDurationMinutes: Int?,
    val sleepQuality: Int?
) {
    val completionPercentage: Float
        get() = if (totalHabitsCount > 0) completedHabitsCount.toFloat() / totalHabitsCount else 0f
}
