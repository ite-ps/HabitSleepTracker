package com.tracker.habitsleep.ui.screens.habits

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tracker.habitsleep.model.HabitCategory
import com.tracker.habitsleep.ui.theme.HabitColorOptions
import com.tracker.habitsleep.ui.theme.StatusFailed

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddEditHabitDialog(
    onDismiss: () -> Unit,
    onConfirm: (title: String, description: String, category: String, colorHex: Long, isQuitHabit: Boolean) -> Unit
) {
    var isQuitHabit by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(HabitCategory.Categories[0]) }
    var selectedColor by remember { mutableStateOf(HabitColorOptions[0]) }
    var isTitleError by remember { mutableStateOf(false) }

    // Quick templates for bad habits
    val quitTemplates = listOf(
        Pair("Курение", "Отказ от сигарет и вейпа"),
        Pair("Сахар и сладости", "Без сахара, конфет и газировки"),
        Pair("Алкоголь", "Трезвый и осознанный образ жизни"),
        Pair("Залипание в соцсетях", "Без бесконечного скроллинга"),
        Pair("Фастфуд", "Без бургеров, чипсов и джанкфуда"),
        Pair("Кофеин после обеда", "Улучшение засыпания и сна"),
        Pair("Компьютерные игры", "Контроль игрового времени")
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isQuitHabit) "🛑 Отказ от вредной привычки" else "✨ Новая привычка",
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
                // Type selector: Build vs Quit
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (!isQuitHabit) MaterialTheme.colorScheme.primary else Color.Transparent)
                            .clickable {
                                isQuitHabit = false
                                selectedCategory = HabitCategory.Categories[0]
                                selectedColor = HabitColorOptions[0]
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🎯 Формирование",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (!isQuitHabit) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isQuitHabit) StatusFailed else Color.Transparent)
                            .clickable {
                                isQuitHabit = true
                                selectedCategory = HabitCategory.Quit
                                selectedColor = Color(0xFFEF4444)
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🛑 Отказ (бросить)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isQuitHabit) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Quit habits info badge
                if (isQuitHabit) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(StatusFailed.copy(alpha = 0.1f))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "🛡️ Каждый день воздержания увеличивает серию чистых дней. Пропуски фиксируются как срывы.",
                            fontSize = 12.sp,
                            color = StatusFailed,
                            lineHeight = 16.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Быстрые шаблоны:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        quitTemplates.forEach { template ->
                            FilterChip(
                                selected = title == template.first,
                                onClick = {
                                    title = template.first
                                    description = template.second
                                    isTitleError = false
                                },
                                label = { Text(template.first, fontSize = 12.sp) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (it.isNotBlank()) isTitleError = false
                    },
                    label = { Text(if (isQuitHabit) "От чего отказываетесь? *" else "Название привычки *") },
                    placeholder = { Text(if (isQuitHabit) "Например: Курение, Сахар" else "Например: Чтение 20 минут") },
                    singleLine = true,
                    isError = isTitleError,
                    supportingText = {
                        if (isTitleError) {
                            Text("Пожалуйста, введите название")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Описание или цель (необязательно)") },
                    placeholder = { Text(if (isQuitHabit) "Что поможет удержаться от срыва" else "Зачем и когда выполнять") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Категория",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HabitCategory.Categories.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category.name) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Цветовая метка",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    HabitColorOptions.forEach { color ->
                        val isSelected = selectedColor == color
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (isSelected) 3.dp else 0.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = color },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank()) {
                        isTitleError = true
                    } else {
                        onConfirm(
                            title.trim(),
                            description.trim(),
                            selectedCategory.name,
                            (selectedColor.toArgb().toLong() and 0xFFFFFFFFL),
                            isQuitHabit
                        )
                    }
                }
            ) {
                Text(if (isQuitHabit) "Начать отказ" else "Создать")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}
