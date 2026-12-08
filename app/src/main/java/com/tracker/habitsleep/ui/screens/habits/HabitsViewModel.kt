package com.tracker.habitsleep.ui.screens.habits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tracker.habitsleep.data.entity.HabitEntity
import com.tracker.habitsleep.data.repository.HabitRepository
import com.tracker.habitsleep.model.Habit
import com.tracker.habitsleep.model.HabitCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class HabitTypeFilter(val title: String) {
    ALL("Все"),
    BUILD("🎯 Привычки"),
    QUIT("🛑 Отказ")
}

data class HabitsUiState(
    val habits: List<Habit> = emptyList(),
    val filteredHabits: List<Habit> = emptyList(),
    val selectedTypeFilter: HabitTypeFilter = HabitTypeFilter.ALL,
    val selectedCategory: HabitCategory = HabitCategory.All,
    val completedCount: Int = 0,
    val totalCount: Int = 0,
    val quitHabitsCount: Int = 0,
    val buildHabitsCount: Int = 0,
    val isAddDialogOpen: Boolean = false,
    val markingPastDateHabit: Habit? = null
)

class HabitsViewModel(private val repository: HabitRepository) : ViewModel() {

    private val _selectedTypeFilter = MutableStateFlow(HabitTypeFilter.ALL)
    private val _selectedCategory = MutableStateFlow(HabitCategory.All)
    private val _isAddDialogOpen = MutableStateFlow(false)
    private val _markingPastDateHabit = MutableStateFlow<Habit?>(null)

    val uiState: StateFlow<HabitsUiState> = combine(
        repository.habitsFlow,
        _selectedTypeFilter,
        _selectedCategory,
        _isAddDialogOpen,
        _markingPastDateHabit
    ) { habits, typeFilter, category, isDialogOpen, pastHabit ->
        val filtered = habits.filter { habit ->
            val matchesType = when (typeFilter) {
                HabitTypeFilter.ALL -> true
                HabitTypeFilter.BUILD -> !habit.isQuitHabit
                HabitTypeFilter.QUIT -> habit.isQuitHabit
            }
            val matchesCategory = if (category == HabitCategory.All) {
                true
            } else {
                habit.category.equals(category.name, ignoreCase = true)
            }
            matchesType && matchesCategory
        }

        val completed = habits.count { it.isCompletedToday }
        val quitCount = habits.count { it.isQuitHabit }
        val buildCount = habits.count { !it.isQuitHabit }

        HabitsUiState(
            habits = habits,
            filteredHabits = filtered,
            selectedTypeFilter = typeFilter,
            selectedCategory = category,
            completedCount = completed,
            totalCount = habits.size,
            quitHabitsCount = quitCount,
            buildHabitsCount = buildCount,
            isAddDialogOpen = isDialogOpen,
            markingPastDateHabit = pastHabit
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HabitsUiState()
    )

    fun selectTypeFilter(typeFilter: HabitTypeFilter) {
        _selectedTypeFilter.value = typeFilter
    }

    fun selectCategory(category: HabitCategory) {
        _selectedCategory.value = category
    }

    fun openAddDialog() {
        _isAddDialogOpen.value = true
    }

    fun closeAddDialog() {
        _isAddDialogOpen.value = false
    }

    fun openMarkPastDateDialog(habit: Habit) {
        _markingPastDateHabit.value = habit
    }

    fun closeMarkPastDateDialog() {
        _markingPastDateHabit.value = null
    }

    fun toggleHabit(habitId: Long, completed: Boolean) {
        viewModelScope.launch {
            repository.setHabitCompletion(habitId, completed = completed)
        }
    }

    fun setHabitCompletionForDate(habitId: Long, date: LocalDate, completed: Boolean) {
        viewModelScope.launch {
            repository.setHabitCompletion(habitId, date = date, completed = completed)
        }
    }

    fun createHabit(title: String, description: String, category: String, colorHex: Long, isQuitHabit: Boolean) {
        viewModelScope.launch {
            repository.insertHabit(
                HabitEntity(
                    title = title,
                    description = description,
                    category = category,
                    colorHex = colorHex,
                    isQuitHabit = isQuitHabit
                )
            )
            _isAddDialogOpen.value = false
        }
    }

    fun deleteHabit(habitId: Long) {
        viewModelScope.launch {
            repository.deleteHabit(habitId)
        }
    }
}
