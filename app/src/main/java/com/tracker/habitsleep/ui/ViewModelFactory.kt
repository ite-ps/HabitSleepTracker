package com.tracker.habitsleep.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.tracker.habitsleep.data.repository.HabitRepository
import com.tracker.habitsleep.data.repository.SleepRepository
import com.tracker.habitsleep.ui.screens.habits.HabitsViewModel
import com.tracker.habitsleep.ui.screens.sleep.SleepViewModel
import com.tracker.habitsleep.ui.screens.stats.StatsViewModel

class ViewModelFactory(
    private val habitRepository: HabitRepository,
    private val sleepRepository: SleepRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(HabitsViewModel::class.java) -> {
                HabitsViewModel(habitRepository) as T
            }
            modelClass.isAssignableFrom(SleepViewModel::class.java) -> {
                SleepViewModel(sleepRepository) as T
            }
            modelClass.isAssignableFrom(StatsViewModel::class.java) -> {
                StatsViewModel(habitRepository, sleepRepository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
