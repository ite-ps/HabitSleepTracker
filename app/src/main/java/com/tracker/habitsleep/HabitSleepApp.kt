package com.tracker.habitsleep

import android.app.Application
import com.tracker.habitsleep.data.AppDatabase
import com.tracker.habitsleep.data.ThemePreferences
import com.tracker.habitsleep.data.repository.HabitRepository
import com.tracker.habitsleep.data.repository.SleepRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class HabitSleepApp : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob())

    val themePreferences by lazy { ThemePreferences(this) }
    val database by lazy { AppDatabase.getDatabase(this, applicationScope) }
    val habitRepository by lazy { HabitRepository(database.habitDao()) }
    val sleepRepository by lazy { SleepRepository(database.sleepDao()) }
}
