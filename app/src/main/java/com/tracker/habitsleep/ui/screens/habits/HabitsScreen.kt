package com.tracker.habitsleep.ui.screens.habits

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tracker.habitsleep.model.HabitCategory
import com.tracker.habitsleep.ui.components.DailyProgressBar
import com.tracker.habitsleep.ui.components.HabitItemCard
import com.tracker.habitsleep.ui.components.MarkPastDateDialog
import com.tracker.habitsleep.ui.theme.StatusFailed
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitsScreen(
    viewModel: HabitsViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    val todayFormatted = rememberFormattedDate()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.openAddDialog() },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Добавить привычку"
                )
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header: Date and Title
            item {
                Column {
                    Text(
                        text = todayFormatted,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Мои Привычки",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            // Daily Progress Bar
            item {
                DailyProgressBar(
                    completedCount = uiState.completedCount,
                    totalCount = uiState.totalCount
                )
            }

            // Type filter: All / Build / Quit
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                        .padding(4.dp)
                ) {
                    HabitTypeFilter.entries.forEach { filter ->
                        val isSelected = uiState.selectedTypeFilter == filter
                        val count = when (filter) {
                            HabitTypeFilter.ALL -> uiState.totalCount
                            HabitTypeFilter.BUILD -> uiState.buildHabitsCount
                            HabitTypeFilter.QUIT -> uiState.quitHabitsCount
                        }
                        val titleText = when (filter) {
                            HabitTypeFilter.ALL -> "Все ($count)"
                            HabitTypeFilter.BUILD -> "🎯 Привычки ($count)"
                            HabitTypeFilter.QUIT -> "🛑 Отказ ($count)"
                        }

                        val activeBg = when (filter) {
                            HabitTypeFilter.QUIT -> StatusFailed.copy(alpha = 0.22f)
                            else -> MaterialTheme.colorScheme.primaryContainer
                        }

                        val activeTextColor = when (filter) {
                            HabitTypeFilter.QUIT -> StatusFailed
                            else -> MaterialTheme.colorScheme.onPrimaryContainer
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) activeBg else Color.Transparent)
                                .clickable { viewModel.selectTypeFilter(filter) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = titleText,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) activeTextColor else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Categories Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val allCategories = listOf(HabitCategory.All) + HabitCategory.Categories
                    allCategories.forEach { category ->
                        val isSelected = uiState.selectedCategory == category
                        FilterChip(
                            selected = isSelected,
                            onClick = { viewModel.selectCategory(category) },
                            label = {
                                Text(
                                    text = category.name,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color.Transparent,
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                selectedBorderColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
            }

            // Habits List
            if (uiState.filteredHabits.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (uiState.selectedTypeFilter == HabitTypeFilter.QUIT) "🛡️" else "🌱",
                                style = MaterialTheme.typography.headlineLarge
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (uiState.selectedTypeFilter == HabitTypeFilter.QUIT)
                                    "Нет целей по отказу от привычек"
                                else
                                    "Привычек в этой категории нет",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Нажмите + чтобы добавить новую полезную цель или отказ",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(
                    items = uiState.filteredHabits,
                    key = { it.id }
                ) { habit ->
                    HabitItemCard(
                        habit = habit,
                        onToggleCompletion = { isCompleted ->
                            viewModel.toggleHabit(habit.id, isCompleted)
                        },
                        onDeleteHabit = {
                            viewModel.deleteHabit(habit.id)
                        },
                        onMarkPastDate = {
                            viewModel.openMarkPastDateDialog(habit)
                        }
                    )
                }
            }
        }
    }

    if (uiState.isAddDialogOpen) {
        AddEditHabitDialog(
            onDismiss = { viewModel.closeAddDialog() },
            onConfirm = { title, desc, cat, color, isQuit ->
                viewModel.createHabit(title, desc, cat, color, isQuit)
            }
        )
    }

    uiState.markingPastDateHabit?.let { habit ->
        MarkPastDateDialog(
            habit = habit,
            onDismiss = { viewModel.closeMarkPastDateDialog() },
            onSaveStatus = { date, isCompleted ->
                viewModel.setHabitCompletionForDate(habit.id, date, isCompleted)
            }
        )
    }
}

@Composable
private fun rememberFormattedDate(): String {
    val date = LocalDate.now()
    val formatter = DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale("ru"))
    return date.format(formatter).replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale("ru")) else it.toString() }
}
