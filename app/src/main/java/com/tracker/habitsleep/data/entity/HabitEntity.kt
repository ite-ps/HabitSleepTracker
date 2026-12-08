package com.tracker.habitsleep.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val category: String = "Общее",
    val colorHex: Long = 0xFF4CAF50,
    val targetDaysPerWeek: Int = 7,
    val createdAt: Long = System.currentTimeMillis(),
    val isArchived: Boolean = false,
    val isQuitHabit: Boolean = false
)
