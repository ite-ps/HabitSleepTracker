package com.tracker.habitsleep.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tracker.habitsleep.model.DayProgressDetail
import com.tracker.habitsleep.model.DayProgressStatus
import com.tracker.habitsleep.model.Habit
import com.tracker.habitsleep.model.MonthSummaryStats
import com.tracker.habitsleep.ui.theme.AccentTeal
import com.tracker.habitsleep.ui.theme.PrimaryIndigo
import com.tracker.habitsleep.ui.theme.StatusFailed
import com.tracker.habitsleep.ui.theme.StatusPartial
import com.tracker.habitsleep.ui.theme.StatusSuccess
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HabitProgressCalendar(
    currentMonth: YearMonth,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onTodayMonth: () -> Unit,
    habits: List<Habit>,
    selectedHabitId: Long?,
    onSelectHabit: (Long?) -> Unit,
    calendarDays: List<DayProgressDetail>,
    monthSummary: MonthSummaryStats,
    onToggleHabitForDate: (habitId: Long, date: LocalDate, currentStatus: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedDayForDetail by remember { mutableStateOf<DayProgressDetail?>(null) }

    val russianLocale = remember { Locale("ru", "RU") }
    val monthTitle = remember(currentMonth) {
        val formatter = DateTimeFormatter.ofPattern("LLLL yyyy", russianLocale)
        currentMonth.format(formatter).replaceFirstChar { it.uppercase() }
    }

    val selectedHabit = remember(selectedHabitId, habits) {
        habits.firstOrNull { it.id == selectedHabitId }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header: Month Navigation
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Календарь привычек и отказа",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = monthTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onPreviousMonth) {
                        Icon(
                            imageVector = Icons.Default.ChevronLeft,
                            contentDescription = "Предыдущий месяц"
                        )
                    }

                    if (currentMonth != YearMonth.now()) {
                        IconButton(onClick = onTodayMonth) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = "Текущий месяц",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    IconButton(onClick = onNextMonth) {
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Следующий месяц"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Habit Filter Chips (Horizontal Scroll)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // "All habits" chip
                FilterChip(
                    selected = selectedHabitId == null,
                    onClick = { onSelectHabit(null) },
                    label = { Text("✨ Все вместе") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )

                // Individual habits chips
                habits.forEach { habit ->
                    val isSelected = selectedHabitId == habit.id
                    val habitColor = Color(habit.colorHex)
                    val labelPrefix = if (habit.isQuitHabit) "🛑 " else ""
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectHabit(habit.id) },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(habitColor)
                            )
                        },
                        label = {
                            Text(
                                text = "$labelPrefix${habit.title}",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Month Summary Card
            MonthSummaryBanner(
                monthSummary = monthSummary,
                selectedHabit = selectedHabit
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Weekday Headers (Пн, Вт, Ср, Чт, Пт, Сб, Вс)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val weekDays = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")
                weekDays.forEach { day ->
                    Text(
                        text = day,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Calendar Days Grid (7 columns)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val chunkedDays = calendarDays.chunked(7)
                chunkedDays.forEach { weekRow ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        weekRow.forEach { dayInfo ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                            ) {
                                CalendarDayCell(
                                    day = dayInfo,
                                    selectedHabit = selectedHabit,
                                    onClick = {
                                        if (dayInfo.status != DayProgressStatus.EMPTY) {
                                            selectedDayForDetail = dayInfo
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Legend
            CalendarLegend(
                isIndividual = selectedHabitId != null,
                isQuitHabit = selectedHabit?.isQuitHabit == true,
                habitColor = selectedHabit?.let { Color(it.colorHex) }
            )
        }
    }

    // Day Details Dialog
    selectedDayForDetail?.let { day ->
        DayDetailDialog(
            day = day,
            onDismiss = { selectedDayForDetail = null },
            onToggleHabit = { habitId, currentStatus ->
                onToggleHabitForDate(habitId, day.date, currentStatus)
                // Update local selected day
                val updatedStates = day.habitStates.map {
                    if (it.habit.id == habitId) it.copy(isCompleted = !currentStatus) else it
                }
                val newCompletedCount = updatedStates.count { it.isCompleted }
                selectedDayForDetail = day.copy(
                    habitStates = updatedStates,
                    completedCount = newCompletedCount,
                    status = if (day.isFuture) DayProgressStatus.FUTURE
                    else if (newCompletedCount == day.totalCount && day.totalCount > 0) DayProgressStatus.FULL
                    else if (newCompletedCount > 0) DayProgressStatus.PARTIAL
                    else DayProgressStatus.MISSED
                )
            }
        )
    }
}

@Composable
private fun CalendarDayCell(
    day: DayProgressDetail,
    selectedHabit: Habit?,
    onClick: () -> Unit
) {
    if (day.status == DayProgressStatus.EMPTY) {
        Box(modifier = Modifier.fillMaxWidth())
        return
    }

    val isIndividual = selectedHabit != null
    val isQuitHabit = selectedHabit?.isQuitHabit == true
    val habitColor = selectedHabit?.let { Color(it.colorHex) } ?: StatusSuccess

    // Cell styling based on status
    val cellBg: Color
    val contentColor: Color
    val borderColor: Color = if (day.isToday) MaterialTheme.colorScheme.primary else Color.Transparent

    if (isIndividual) {
        val completed = day.isIndividualCompleted == true
        when {
            day.isFuture -> {
                cellBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
            }
            completed -> {
                cellBg = if (isQuitHabit) StatusSuccess else habitColor
                contentColor = Color.White
            }
            else -> {
                cellBg = if (isQuitHabit) StatusFailed.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant
                contentColor = if (isQuitHabit) StatusFailed else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            }
        }
    } else {
        when (day.status) {
            DayProgressStatus.FULL -> {
                cellBg = StatusSuccess
                contentColor = Color.White
            }
            DayProgressStatus.PARTIAL -> {
                cellBg = StatusPartial.copy(alpha = 0.85f)
                contentColor = Color.White
            }
            DayProgressStatus.MISSED -> {
                cellBg = MaterialTheme.colorScheme.surfaceVariant
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            }
            DayProgressStatus.FUTURE -> {
                cellBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
            }
            DayProgressStatus.EMPTY -> {
                cellBg = Color.Transparent
                contentColor = Color.Transparent
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(cellBg)
            .border(
                width = if (day.isToday) 2.dp else 0.dp,
                color = borderColor,
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "${day.dayOfMonth}",
                fontSize = 12.sp,
                fontWeight = if (day.isToday || day.status == DayProgressStatus.FULL) FontWeight.Bold else FontWeight.Medium,
                color = contentColor
            )

            // Mini status indicator
            if (isIndividual) {
                if (!day.isFuture) {
                    if (day.isIndividualCompleted == true) {
                        Icon(
                            imageVector = if (isQuitHabit) Icons.Default.Shield else Icons.Default.Check,
                            contentDescription = if (isQuitHabit) "Воздержался" else "Выполнено",
                            tint = Color.White,
                            modifier = Modifier.size(10.dp)
                        )
                    } else {
                        Text(
                            text = "✕",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = StatusFailed
                        )
                    }
                }
            } else {
                when (day.status) {
                    DayProgressStatus.FULL -> {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Закрыто",
                            tint = Color.White,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                    DayProgressStatus.PARTIAL -> {
                        Text(
                            text = "${day.completedCount}/${day.totalCount}",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    DayProgressStatus.MISSED -> {
                        Text(
                            text = "—",
                            fontSize = 9.sp,
                            color = contentColor
                        )
                    }
                    else -> {}
                }
            }
        }
    }
}

@Composable
private fun MonthSummaryBanner(
    monthSummary: MonthSummaryStats,
    selectedHabit: Habit?
) {
    val isIndividual = selectedHabit != null
    val isQuit = selectedHabit?.isQuitHabit == true

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(14.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = when {
                            isQuit -> "Прогресс воздержания за месяц"
                            isIndividual -> "Прогресс привычки за месяц"
                            else -> "Общий прогресс за месяц"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = when {
                            isQuit -> "${monthSummary.successRatePercent}% чистоты"
                            else -> "${monthSummary.successRatePercent}% выполнено"
                        },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (monthSummary.successRatePercent >= 70) StatusSuccess else MaterialTheme.colorScheme.primary
                    )
                }

                // Metric Counters
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    if (isQuit) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${monthSummary.individualCompletedDays}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = StatusSuccess
                            )
                            Text(text = "Чистых дней", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${monthSummary.individualMissedDays}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = StatusFailed
                            )
                            Text(text = "Срывов", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else if (isIndividual) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${monthSummary.individualCompletedDays}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = StatusSuccess
                            )
                            Text(text = "Закрыто", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${monthSummary.individualMissedDays}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = StatusFailed
                            )
                            Text(text = "Пропущено", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${monthSummary.perfectDaysCount}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = StatusSuccess
                            )
                            Text(text = "Идеально", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${monthSummary.partialDaysCount}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = StatusPartial
                            )
                            Text(text = "Частично", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${monthSummary.missedDaysCount}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(text = "Пропуск", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Linear Progress Bar
            val animatedProgress by animateFloatAsState(
                targetValue = (monthSummary.successRatePercent.toFloat() / 100f).coerceIn(0f, 1f),
                animationSpec = tween(durationMillis = 600),
                label = "calendar_progress"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(PrimaryIndigo, AccentTeal)
                            )
                        )
                )
            }
        }
    }
}

@Composable
private fun CalendarLegend(
    isIndividual: Boolean,
    isQuitHabit: Boolean,
    habitColor: Color?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isIndividual && isQuitHabit) {
            LegendItem(color = StatusSuccess, text = "Чистый день (воздержался)")
            LegendItem(color = StatusFailed.copy(alpha = 0.3f), text = "Срыв (пропуск)")
            LegendItem(color = MaterialTheme.colorScheme.primary, text = "Сегодня", isBorderOnly = true)
        } else if (isIndividual) {
            LegendItem(color = habitColor ?: StatusSuccess, text = "Выполнено")
            LegendItem(color = MaterialTheme.colorScheme.surfaceVariant, text = "Пропущено")
            LegendItem(color = MaterialTheme.colorScheme.primary, text = "Сегодня", isBorderOnly = true)
        } else {
            LegendItem(color = StatusSuccess, text = "100% закрыто")
            LegendItem(color = StatusPartial, text = "Частично")
            LegendItem(color = MaterialTheme.colorScheme.surfaceVariant, text = "Пропущено")
        }
    }
}

@Composable
private fun LegendItem(
    color: Color,
    text: String,
    isBorderOnly: Boolean = false
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(if (isBorderOnly) Color.Transparent else color)
                .border(
                    width = if (isBorderOnly) 1.5.dp else 0.dp,
                    color = color,
                    shape = RoundedCornerShape(3.dp)
                )
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun DayDetailDialog(
    day: DayProgressDetail,
    onDismiss: () -> Unit,
    onToggleHabit: (habitId: Long, currentStatus: Boolean) -> Unit
) {
    val russianLocale = remember { Locale("ru", "RU") }
    val dateFormatted = remember(day.date) {
        val formatter = DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", russianLocale)
        day.date.format(formatter)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = dateFormatted,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = when {
                        day.isFuture -> "Будущий день"
                        day.totalCount == 0 -> "Нет привычек"
                        else -> "Выполнено / Чистых: ${day.completedCount} из ${day.totalCount} (${day.completionPercent}%)"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (day.status == DayProgressStatus.FULL) StatusSuccess else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (day.habitStates.isEmpty()) {
                    Text(
                        text = "В этот день не было привычек.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    day.habitStates.forEach { item ->
                        val habit = item.habit
                        val isQuit = habit.isQuitHabit
                        val habitColor = Color(habit.colorHex)
                        val checkColor = if (isQuit) StatusSuccess else habitColor

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                                .clickable {
                                    onToggleHabit(habit.id, item.isCompleted)
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = item.isCompleted,
                                onCheckedChange = {
                                    onToggleHabit(habit.id, item.isCompleted)
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = checkColor
                                )
                            )

                            Spacer(modifier = Modifier.width(6.dp))

                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(habitColor)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isQuit) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(StatusFailed.copy(alpha = 0.12f))
                                                .padding(horizontal = 4.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = "Отказ",
                                                color = StatusFailed,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(4.dp))
                                    }
                                    Text(
                                        text = habit.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                Text(
                                    text = if (isQuit) {
                                        if (item.isCompleted) "🛡️ Чистый день (воздержались)" else "⚠️ Срыв / Пропуск"
                                    } else {
                                        habit.category
                                    },
                                    fontSize = 11.sp,
                                    color = if (isQuit && item.isCompleted) StatusSuccess
                                    else if (isQuit) StatusFailed
                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Закрыть")
            }
        }
    )
}
