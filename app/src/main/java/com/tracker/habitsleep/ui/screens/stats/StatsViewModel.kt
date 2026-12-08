package com.tracker.habitsleep.ui.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tracker.habitsleep.data.repository.HabitRepository
import com.tracker.habitsleep.data.repository.SleepRepository
import com.tracker.habitsleep.model.DayProgressDetail
import com.tracker.habitsleep.model.DayProgressStatus
import com.tracker.habitsleep.model.Habit
import com.tracker.habitsleep.model.HabitDayState
import com.tracker.habitsleep.model.MonthSummaryStats
import com.tracker.habitsleep.model.SleepRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

data class DayStat(
    val date: LocalDate,
    val dayName: String, // e.g. "Пн"
    val completedHabits: Int,
    val totalHabits: Int,
    val sleepDurationMinutes: Int?,
    val sleepQuality: Int?
) {
    val completionRatio: Float
        get() = if (totalHabits > 0) completedHabits.toFloat() / totalHabits else 0f
}

data class StatsUiState(
    val weeklyStats: List<DayStat> = emptyList(),
    val topStreaks: List<Habit> = emptyList(),
    val habits: List<Habit> = emptyList(),
    val totalHabitCompletions: Int = 0,
    val averageSleepDurationMinutes: Int = 0,
    val averageQuality: Double = 0.0,
    val correlationInsight: String = "",
    // Calendar Month Progress
    val selectedMonth: YearMonth = YearMonth.now(),
    val selectedHabitId: Long? = null,
    val calendarDays: List<DayProgressDetail> = emptyList(),
    val monthSummary: MonthSummaryStats = MonthSummaryStats(
        yearMonth = YearMonth.now(),
        totalDaysInMonth = 30,
        elapsedDaysInMonth = 0,
        perfectDaysCount = 0,
        partialDaysCount = 0,
        missedDaysCount = 0,
        successRatePercent = 0,
        totalCompletionsInMonth = 0,
        isIndividualQuitHabit = false
    )
)

class StatsViewModel(
    private val habitRepository: HabitRepository,
    private val sleepRepository: SleepRepository
) : ViewModel() {

    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    private val russianLocale = Locale("ru", "RU")

    private val _selectedMonth = MutableStateFlow(YearMonth.now())
    private val _selectedHabitId = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<StatsUiState> = combine(
        habitRepository.habitsFlow,
        habitRepository.getAllLogs(),
        sleepRepository.allSleepRecords,
        _selectedMonth,
        _selectedHabitId
    ) { habits, logs, sleepRecords, selectedMonth, selectedHabitId ->
        val today = LocalDate.now()
        val last7Days = (6 downTo 0).map { today.minusDays(it.toLong()) }

        val sleepByDate = sleepRecords.associateBy { it.date }
        val logsByDate = logs.groupBy { it.date }
        val logsByHabitAndDate = logs.associateBy { Pair(it.habitId, it.date) }

        // Weekly 7-day stats
        val weeklyStats = last7Days.map { date ->
            val dateStr = date.format(dateFormatter)
            val dayName = date.dayOfWeek.getDisplayName(TextStyle.SHORT, russianLocale)
                .replaceFirstChar { it.uppercase() }

            val completed = logsByDate[dateStr]?.count { it.isCompleted } ?: 0
            val sleepRec = sleepByDate[dateStr]

            DayStat(
                date = date,
                dayName = dayName,
                completedHabits = completed,
                totalHabits = habits.size,
                sleepDurationMinutes = sleepRec?.durationMinutes,
                sleepQuality = sleepRec?.qualityRating
            )
        }

        val topStreaks = habits
            .filter { it.currentStreak > 0 }
            .sortedByDescending { it.currentStreak }
            .take(5)

        val totalCompletions = logs.count { it.isCompleted }

        val avgDuration = if (sleepRecords.isNotEmpty()) {
            sleepRecords.map { it.durationMinutes }.average().toInt()
        } else 0

        val avgQuality = if (sleepRecords.isNotEmpty()) {
            sleepRecords.map { it.qualityRating }.average()
        } else 0.0

        val insight = generateInsight(weeklyStats, sleepRecords)

        // Construct Month Calendar
        val firstDayOfMonth = selectedMonth.atDay(1)
        val daysInMonth = selectedMonth.lengthOfMonth()
        val emptyDaysBefore = firstDayOfMonth.dayOfWeek.value - 1 // Monday = 1 -> 0 padding

        val calendarDays = mutableListOf<DayProgressDetail>()

        // Preceding empty padding days
        for (i in 0 until emptyDaysBefore) {
            calendarDays.add(
                DayProgressDetail(
                    date = firstDayOfMonth.minusDays((emptyDaysBefore - i).toLong()),
                    dayOfMonth = 0,
                    isCurrentMonth = false,
                    isToday = false,
                    isFuture = false,
                    status = DayProgressStatus.EMPTY,
                    completedCount = 0,
                    totalCount = 0
                )
            )
        }

        var perfectDays = 0
        var partialDays = 0
        var missedDays = 0
        var indCompletedDays = 0
        var indMissedDays = 0
        var monthTotalCompletions = 0
        var elapsedDays = 0

        val selectedHabit = habits.firstOrNull { it.id == selectedHabitId }
        val isSelectedQuit = selectedHabit?.isQuitHabit == true

        for (day in 1..daysInMonth) {
            val date = selectedMonth.atDay(day)
            val dateStr = date.format(dateFormatter)
            val isToday = date == today
            val isFuture = date.isAfter(today)

            val habitStates = habits.map { h ->
                val log = logsByHabitAndDate[Pair(h.id, dateStr)]
                HabitDayState(habit = h, isCompleted = log?.isCompleted == true)
            }

            val completedCount = habitStates.count { it.isCompleted }
            val totalCount = habits.size
            monthTotalCompletions += completedCount

            val isIndCompleted = if (selectedHabitId != null) {
                habitStates.firstOrNull { it.habit.id == selectedHabitId }?.isCompleted == true
            } else null

            val status = when {
                isFuture -> DayProgressStatus.FUTURE
                selectedHabitId != null -> {
                    if (isIndCompleted == true) DayProgressStatus.FULL else DayProgressStatus.MISSED
                }
                completedCount == totalCount && totalCount > 0 -> DayProgressStatus.FULL
                completedCount > 0 -> DayProgressStatus.PARTIAL
                else -> DayProgressStatus.MISSED
            }

            if (!isFuture) {
                elapsedDays++
                if (selectedHabitId != null) {
                    if (isIndCompleted == true) indCompletedDays++ else indMissedDays++
                } else {
                    when (status) {
                        DayProgressStatus.FULL -> perfectDays++
                        DayProgressStatus.PARTIAL -> partialDays++
                        DayProgressStatus.MISSED -> missedDays++
                        else -> {}
                    }
                }
            }

            calendarDays.add(
                DayProgressDetail(
                    date = date,
                    dayOfMonth = day,
                    isCurrentMonth = true,
                    isToday = isToday,
                    isFuture = isFuture,
                    status = status,
                    completedCount = completedCount,
                    totalCount = totalCount,
                    isIndividualCompleted = isIndCompleted,
                    habitStates = habitStates
                )
            )
        }

        // Trailing empty padding days to complete 7-columns row
        val remainder = calendarDays.size % 7
        if (remainder != 0) {
            val emptyAfter = 7 - remainder
            for (i in 1..emptyAfter) {
                calendarDays.add(
                    DayProgressDetail(
                        date = selectedMonth.atEndOfMonth().plusDays(i.toLong()),
                        dayOfMonth = 0,
                        isCurrentMonth = false,
                        isToday = false,
                        isFuture = true,
                        status = DayProgressStatus.EMPTY,
                        completedCount = 0,
                        totalCount = 0
                    )
                )
            }
        }

        val successRate = if (selectedHabitId != null) {
            if (elapsedDays > 0) ((indCompletedDays.toFloat() / elapsedDays.toFloat()) * 100).toInt() else 0
        } else {
            val maxPossible = elapsedDays * habits.size
            if (maxPossible > 0) ((monthTotalCompletions.toFloat() / maxPossible.toFloat()) * 100).toInt() else 0
        }

        val monthSummary = MonthSummaryStats(
            yearMonth = selectedMonth,
            totalDaysInMonth = daysInMonth,
            elapsedDaysInMonth = elapsedDays,
            perfectDaysCount = perfectDays,
            partialDaysCount = partialDays,
            missedDaysCount = missedDays,
            successRatePercent = successRate,
            totalCompletionsInMonth = monthTotalCompletions,
            individualCompletedDays = indCompletedDays,
            individualMissedDays = indMissedDays,
            isIndividualQuitHabit = isSelectedQuit
        )

        StatsUiState(
            weeklyStats = weeklyStats,
            topStreaks = topStreaks,
            habits = habits,
            totalHabitCompletions = totalCompletions,
            averageSleepDurationMinutes = avgDuration,
            averageQuality = avgQuality,
            correlationInsight = insight,
            selectedMonth = selectedMonth,
            selectedHabitId = selectedHabitId,
            calendarDays = calendarDays,
            monthSummary = monthSummary
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StatsUiState()
    )

    fun selectPreviousMonth() {
        _selectedMonth.value = _selectedMonth.value.minusMonths(1)
    }

    fun selectNextMonth() {
        _selectedMonth.value = _selectedMonth.value.plusMonths(1)
    }

    fun selectCurrentMonth() {
        _selectedMonth.value = YearMonth.now()
    }

    fun selectHabit(habitId: Long?) {
        _selectedHabitId.value = habitId
    }

    fun toggleHabitForDate(habitId: Long, date: LocalDate, currentStatus: Boolean) {
        viewModelScope.launch {
            habitRepository.toggleHabitCompletionForDate(habitId, date, currentStatus)
        }
    }

    private fun generateInsight(weeklyStats: List<DayStat>, sleepRecords: List<SleepRecord>): String {
        if (weeklyStats.all { it.completedHabits == 0 } && sleepRecords.isEmpty()) {
            return "Продолжайте отмечать привычки и сон — здесь появятся персональные инсайты о вашей продуктивности!"
        }

        val goodSleepDays = weeklyStats.filter { (it.sleepDurationMinutes ?: 0) >= 420 }
        val lowSleepDays = weeklyStats.filter { (it.sleepDurationMinutes ?: 0) in 1..419 }

        if (goodSleepDays.isNotEmpty() && lowSleepDays.isNotEmpty()) {
            val avgGood = goodSleepDays.map { it.completedHabits }.average()
            val avgLow = lowSleepDays.map { it.completedHabits }.average()
            if (avgGood > avgLow) {
                val diffPercent = ((avgGood - avgLow) / (if (avgLow > 0) avgLow else 1.0) * 100).toInt()
                return "В дни с полноценным сном (от 7 часов) вы закрываете на $diffPercent% больше привычек!"
            }
        }

        return "Стабильный сон от 7-8 часов напрямую увеличивает концентрацию и помогает удерживать серии привычек."
    }
}
