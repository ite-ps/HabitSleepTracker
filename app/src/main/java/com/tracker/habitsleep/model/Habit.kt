package com.tracker.habitsleep.model

data class Habit(
    val id: Long,
    val title: String,
    val description: String,
    val category: String,
    val colorHex: Long,
    val targetDaysPerWeek: Int,
    val isCompletedToday: Boolean,
    val currentStreak: Int,
    val bestStreak: Int,
    val totalCompletions: Int,
    val isQuitHabit: Boolean = false,
    val missedDaysCount: Int = 0
)
