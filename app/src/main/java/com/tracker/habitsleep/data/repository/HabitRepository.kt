package com.tracker.habitsleep.data.repository

import com.tracker.habitsleep.data.dao.HabitDao
import com.tracker.habitsleep.data.entity.HabitEntity
import com.tracker.habitsleep.data.entity.HabitLogEntity
import com.tracker.habitsleep.model.Habit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

class HabitRepository(private val habitDao: HabitDao) {

    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    val habitsFlow: Flow<List<Habit>> = combine(
        habitDao.getAllActiveHabits(),
        habitDao.getAllLogs()
    ) { entities, logs ->
        val today = LocalDate.now()
        val todayStr = today.format(dateFormatter)
        val logsByHabit = logs.groupBy { it.habitId }

        entities.map { entity ->
            val habitLogs = logsByHabit[entity.id] ?: emptyList()
            val completedDates = habitLogs
                .filter { it.isCompleted }
                .map { it.date }
                .toSet()

            val isCompletedToday = completedDates.contains(todayStr)
            val currentStreak = calculateCurrentStreak(completedDates)
            val bestStreak = calculateBestStreak(completedDates)

            val createdDate = try {
                Instant.ofEpochMilli(entity.createdAt)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
            } catch (e: Exception) {
                today
            }
            val daysSinceCreation = (ChronoUnit.DAYS.between(createdDate, today) + 1).toInt().coerceAtLeast(1)
            val missedDays = (daysSinceCreation - completedDates.size).coerceAtLeast(0)

            Habit(
                id = entity.id,
                title = entity.title,
                description = entity.description,
                category = entity.category,
                colorHex = entity.colorHex,
                targetDaysPerWeek = entity.targetDaysPerWeek,
                isCompletedToday = isCompletedToday,
                currentStreak = currentStreak,
                bestStreak = bestStreak,
                totalCompletions = completedDates.size,
                isQuitHabit = entity.isQuitHabit,
                missedDaysCount = missedDays
            )
        }
    }

    fun getAllLogs(): Flow<List<HabitLogEntity>> = habitDao.getAllLogs()

    suspend fun insertHabit(habit: HabitEntity): Long = habitDao.insertHabit(habit)

    suspend fun updateHabit(habit: HabitEntity) = habitDao.updateHabit(habit)

    suspend fun deleteHabit(habitId: Long) {
        val habit = habitDao.getHabitById(habitId)
        if (habit != null) {
            habitDao.deleteHabit(habit)
        }
    }

    suspend fun setHabitCompletion(habitId: Long, date: LocalDate = LocalDate.now(), completed: Boolean) {
        val dateStr = date.format(dateFormatter)
        if (completed) {
            habitDao.insertLog(
                HabitLogEntity(
                    habitId = habitId,
                    date = dateStr,
                    isCompleted = true
                )
            )
        } else {
            habitDao.deleteLog(habitId, dateStr)
        }
    }

    suspend fun toggleHabitCompletionForDate(habitId: Long, date: LocalDate, currentCompleted: Boolean) {
        setHabitCompletion(habitId, date, !currentCompleted)
    }

    private fun calculateCurrentStreak(completedDates: Set<String>): Int {
        val today = LocalDate.now()
        val todayStr = today.format(dateFormatter)
        val yesterdayStr = today.minusDays(1).format(dateFormatter)

        val startsToday = completedDates.contains(todayStr)
        val startsYesterday = completedDates.contains(yesterdayStr)

        if (!startsToday && !startsYesterday) {
            return 0
        }

        var streak = 0
        var checkDate = if (startsToday) today else today.minusDays(1)

        while (completedDates.contains(checkDate.format(dateFormatter))) {
            streak++
            checkDate = checkDate.minusDays(1)
        }

        return streak
    }

    private fun calculateBestStreak(completedDates: Set<String>): Int {
        if (completedDates.isEmpty()) return 0
        val sortedDates = completedDates
            .map { LocalDate.parse(it, dateFormatter) }
            .sorted()

        var maxStreak = 1
        var currentStreak = 1

        for (i in 1 until sortedDates.size) {
            if (sortedDates[i] == sortedDates[i - 1].plusDays(1)) {
                currentStreak++
                if (currentStreak > maxStreak) {
                    maxStreak = currentStreak
                }
            } else if (sortedDates[i] != sortedDates[i - 1]) {
                currentStreak = 1
            }
        }
        return maxStreak
    }
}
