package com.tracker.habitsleep.ui.screens.sleep

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tracker.habitsleep.data.repository.SleepRepository
import com.tracker.habitsleep.model.SleepRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class SleepUiState(
    val records: List<SleepRecord> = emptyList(),
    val todayRecord: SleepRecord? = null,
    val selectedDate: LocalDate = LocalDate.now(),
    val selectedDateRecord: SleepRecord? = null,
    val averageDurationMinutes: Int = 0,
    val averageQuality: Double = 0.0,
    val isAddDialogOpen: Boolean = false,
    val editingRecord: SleepRecord? = null,
    val dialogDate: LocalDate = LocalDate.now()
) {
    val formattedAvgDuration: String
        get() {
            val hours = averageDurationMinutes / 60
            val minutes = averageDurationMinutes % 60
            return if (hours > 0) "$hours ч $minutes мин" else "$minutes мин"
        }
}

class SleepViewModel(private val repository: SleepRepository) : ViewModel() {

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    private val _isAddDialogOpen = MutableStateFlow(false)
    private val _editingRecord = MutableStateFlow<SleepRecord?>(null)
    private val _dialogDate = MutableStateFlow(LocalDate.now())

    val uiState: StateFlow<SleepUiState> = combine(
        repository.allSleepRecords,
        _selectedDate,
        _isAddDialogOpen,
        _editingRecord,
        _dialogDate
    ) { records, selectedDate, isDialogOpen, editingRec, dialogDate ->
        val todayStr = LocalDate.now().toString()
        val todayRec = records.firstOrNull { it.date == todayStr }
        val selectedDateStr = selectedDate.toString()
        val selectedRec = records.firstOrNull { it.date == selectedDateStr }

        val avgDuration = if (records.isNotEmpty()) {
            records.map { it.durationMinutes }.average().toInt()
        } else 0

        val avgQuality = if (records.isNotEmpty()) {
            records.map { it.qualityRating }.average()
        } else 0.0

        SleepUiState(
            records = records,
            todayRecord = todayRec,
            selectedDate = selectedDate,
            selectedDateRecord = selectedRec,
            averageDurationMinutes = avgDuration,
            averageQuality = avgQuality,
            isAddDialogOpen = isDialogOpen,
            editingRecord = editingRec,
            dialogDate = dialogDate
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SleepUiState()
    )

    fun selectDate(date: LocalDate) {
        val today = LocalDate.now()
        _selectedDate.value = if (date.isAfter(today)) today else date
    }

    fun selectPreviousDay() {
        _selectedDate.value = _selectedDate.value.minusDays(1)
    }

    fun selectNextDay() {
        val next = _selectedDate.value.plusDays(1)
        if (!next.isAfter(LocalDate.now())) {
            _selectedDate.value = next
        }
    }

    fun openAddDialog(date: LocalDate = _selectedDate.value) {
        val dateStr = date.toString()
        val existing = uiState.value.records.firstOrNull { it.date == dateStr }
        _dialogDate.value = date
        _editingRecord.value = existing
        _isAddDialogOpen.value = true
    }

    fun openEditDialog(record: SleepRecord) {
        val date = try {
            LocalDate.parse(record.date)
        } catch (e: Exception) {
            LocalDate.now()
        }
        _dialogDate.value = date
        _editingRecord.value = record
        _isAddDialogOpen.value = true
    }

    fun closeAddDialog() {
        _isAddDialogOpen.value = false
        _editingRecord.value = null
    }

    fun saveSleepRecord(
        recordId: Long = 0,
        date: LocalDate,
        bedtimeMillis: Long,
        wakeTimeMillis: Long,
        quality: Int,
        notes: String,
        factors: List<String>
    ) {
        viewModelScope.launch {
            // Find if existing record ID exists for date if recordId is 0
            val resolvedId = if (recordId > 0) {
                recordId
            } else {
                uiState.value.records.firstOrNull { it.date == date.toString() }?.id ?: 0L
            }

            repository.saveSleepRecord(
                date = date,
                bedtimeMillis = bedtimeMillis,
                wakeTimeMillis = wakeTimeMillis,
                qualityRating = quality,
                notes = notes,
                factors = factors,
                id = resolvedId
            )
            _isAddDialogOpen.value = false
            _editingRecord.value = null
        }
    }

    fun deleteRecord(record: SleepRecord) {
        viewModelScope.launch {
            repository.deleteSleepRecord(record.id, record.date)
        }
    }
}
