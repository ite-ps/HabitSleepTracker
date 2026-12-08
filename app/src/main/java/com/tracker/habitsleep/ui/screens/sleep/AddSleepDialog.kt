package com.tracker.habitsleep.ui.screens.sleep

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tracker.habitsleep.model.SleepRecord
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AddSleepDialog(
    initialDate: LocalDate = LocalDate.now(),
    initialRecord: SleepRecord? = null,
    onDismiss: () -> Unit,
    onConfirm: (
        recordId: Long,
        date: LocalDate,
        bedtimeMillis: Long,
        wakeTimeMillis: Long,
        quality: Int,
        notes: String,
        factors: List<String>
    ) -> Unit
) {
    val isEditing = initialRecord != null

    var selectedDate by remember {
        mutableStateOf(
            if (initialRecord != null) {
                try { LocalDate.parse(initialRecord.date) } catch (e: Exception) { initialDate }
            } else {
                initialDate
            }
        )
    }

    val initialBedtimeTime = remember(initialRecord) {
        if (initialRecord != null) {
            Instant.ofEpochMilli(initialRecord.bedtimeMillis)
                .atZone(ZoneId.systemDefault())
                .toLocalTime()
        } else {
            LocalTime.of(23, 0)
        }
    }

    val initialWakeTime = remember(initialRecord) {
        if (initialRecord != null) {
            Instant.ofEpochMilli(initialRecord.wakeTimeMillis)
                .atZone(ZoneId.systemDefault())
                .toLocalTime()
        } else {
            LocalTime.of(7, 0)
        }
    }

    var bedtimeHour by remember { mutableIntStateOf(initialBedtimeTime.hour) }
    var bedtimeMinute by remember { mutableIntStateOf(initialBedtimeTime.minute) }
    var wakeHour by remember { mutableIntStateOf(initialWakeTime.hour) }
    var wakeMinute by remember { mutableIntStateOf(initialWakeTime.minute) }

    var qualityRating by remember { mutableIntStateOf(initialRecord?.qualityRating ?: 4) }
    var notes by remember { mutableStateOf(initialRecord?.notes ?: "") }

    val commonFactors = listOf(
        "Кофеин",
        "Экран перед сном",
        "Спорт",
        "Чтение",
        "Стресс",
        "Свежий воздух",
        "Медитация"
    )
    val selectedFactors = remember {
        mutableStateListOf<String>().apply {
            if (initialRecord != null) {
                addAll(initialRecord.factors)
            }
        }
    }

    var showDatePicker by remember { mutableStateOf(false) }
    var showBedtimePicker by remember { mutableStateOf(false) }
    var showWakePicker by remember { mutableStateOf(false) }

    // Calculate duration in minutes
    val bedtimeLocalTime = LocalTime.of(bedtimeHour, bedtimeMinute)
    val wakeLocalTime = LocalTime.of(wakeHour, wakeMinute)

    val previousDate = selectedDate.minusDays(1)
    val bedtimeDate = if (bedtimeHour >= 12) previousDate else selectedDate

    val bedtimeZone = bedtimeDate.atTime(bedtimeLocalTime).atZone(ZoneId.systemDefault())
    val wakeZone = selectedDate.atTime(wakeLocalTime).atZone(ZoneId.systemDefault())

    val bedtimeMillis = bedtimeZone.toInstant().toEpochMilli()
    val wakeMillis = wakeZone.toInstant().toEpochMilli()

    val durationMinutes = ((wakeMillis - bedtimeMillis) / (1000 * 60)).coerceAtLeast(0)
    val durationHours = durationMinutes / 60
    val durationRemMinutes = durationMinutes % 60

    val today = LocalDate.now()
    val dateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy (EEEE)", Locale("ru"))

    // DatePicker Dialog
    if (showDatePicker) {
        val initialMillis = selectedDate.atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli()
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = initialMillis,
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    val date = Instant.ofEpochMilli(utcTimeMillis).atZone(ZoneId.of("UTC")).toLocalDate()
                    return !date.isAfter(today)
                }
            }
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            selectedDate = Instant.ofEpochMilli(millis)
                                .atZone(ZoneId.of("UTC"))
                                .toLocalDate()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Выбрать")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Отмена")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Time Pickers
    if (showBedtimePicker) {
        val timeState = rememberTimePickerState(initialHour = bedtimeHour, initialMinute = bedtimeMinute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { showBedtimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    bedtimeHour = timeState.hour
                    bedtimeMinute = timeState.minute
                    showBedtimePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBedtimePicker = false }) {
                    Text("Отмена")
                }
            },
            text = { TimePicker(state = timeState) }
        )
    }

    if (showWakePicker) {
        val timeState = rememberTimePickerState(initialHour = wakeHour, initialMinute = wakeMinute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { showWakePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    wakeHour = timeState.hour
                    wakeMinute = timeState.minute
                    showWakePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showWakePicker = false }) {
                    Text("Отмена")
                }
            },
            text = { TimePicker(state = timeState) }
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isEditing) "Редактировать сон" else "Запись сна",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Date Selector Card
                Text(
                    text = "Дата записи сна:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showDatePicker = true },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            val relativeLabel = when (selectedDate) {
                                today -> "Сегодня (ночь с вчера на сегодня)"
                                today.minusDays(1) -> "Вчера"
                                else -> null
                            }
                            if (relativeLabel != null) {
                                Text(
                                    text = relativeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = selectedDate.format(dateFormatter),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Изменить дату",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Calculated Duration Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Длительность сна",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$durationHours ч $durationRemMinutes мин",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Time Pickers Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TimeBox(
                        title = "Отбой",
                        time = String.format("%02d:%02d", bedtimeHour, bedtimeMinute),
                        modifier = Modifier.weight(1f),
                        onClick = { showBedtimePicker = true }
                    )
                    TimeBox(
                        title = "Подъем",
                        time = String.format("%02d:%02d", wakeHour, wakeMinute),
                        modifier = Modifier.weight(1f),
                        onClick = { showWakePicker = true }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Quality Rating
                Text(
                    text = "Качество сна",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    (1..5).forEach { star ->
                        val isSelected = star <= qualityRating
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Оценка $star",
                            tint = if (isSelected) Color(0xFFFFB300) else MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier
                                .size(34.dp)
                                .clickable { qualityRating = star }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Factors / Tags
                Text(
                    text = "Что влияло на сон",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    commonFactors.forEach { factor ->
                        val isSelected = selectedFactors.contains(factor)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                if (isSelected) selectedFactors.remove(factor)
                                else selectedFactors.add(factor)
                            },
                            label = { Text(factor, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color.Transparent,
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Notes input
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Заметки (сны, самочувствие)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        initialRecord?.id ?: 0L,
                        selectedDate,
                        bedtimeMillis,
                        wakeMillis,
                        qualityRating,
                        notes.trim(),
                        selectedFactors.toList()
                    )
                },
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (isEditing) "Сохранить изменения" else "Записать")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

@Composable
private fun TimeBox(
    title: String,
    time: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = time,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
