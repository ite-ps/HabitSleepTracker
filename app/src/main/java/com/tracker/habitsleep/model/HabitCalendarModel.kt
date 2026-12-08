package com.tracker.habitsleep.model

import java.time.LocalDate
import java.time.YearMonth

enum class DayProgressStatus {
    FULL,       // 100% привычек выполнены
    PARTIAL,    // Часть привычек выполнена
    MISSED,     // День прошел, ничего не выполнено
    FUTURE,     // Будущий день
    EMPTY       // Пустая ячейка сетки календаря
}

data class HabitDayState(
    val habit: Habit,
    val isCompleted: Boolean
)

data class DayProgressDetail(
    val date: LocalDate,
    val dayOfMonth: Int,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
    val isFuture: Boolean,
    val status: DayProgressStatus,
    val completedCount: Int,
    val totalCount: Int,
    val isIndividualCompleted: Boolean? = null,
    val habitStates: List<HabitDayState> = emptyList()
) {
    val completionPercent: Int
        get() = if (totalCount > 0) ((completedCount.toFloat() / totalCount.toFloat()) * 100).toInt() else 0
}

data class MonthSummaryStats(
    val yearMonth: YearMonth,
    val totalDaysInMonth: Int,
    val elapsedDaysInMonth: Int,
    val perfectDaysCount: Int,
    val partialDaysCount: Int,
    val missedDaysCount: Int,
    val successRatePercent: Int,
    val totalCompletionsInMonth: Int,
    val individualCompletedDays: Int = 0,
    val individualMissedDays: Int = 0,
    val isIndividualQuitHabit: Boolean = false
)
