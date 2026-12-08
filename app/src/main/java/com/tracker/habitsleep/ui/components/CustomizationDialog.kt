package com.tracker.habitsleep.ui.components

import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FormatColorFill
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tracker.habitsleep.data.AppThemeMode
import com.tracker.habitsleep.data.BackgroundType
import com.tracker.habitsleep.data.CustomizationState
import com.tracker.habitsleep.data.ThemePreferences
import java.io.File

// Preset accent colors
val PresetAccentColors = listOf(
    0xFF4F46E5L to "Индиго",
    0xFF0D9488L to "Бирюза",
    0xFF10B981L to "Изумруд",
    0xFF0284C7L to "Океан",
    0xFF8B5CF6L to "Аметист",
    0xFFEC4899L to "Роза",
    0xFFF59E0BL to "Янтарь",
    0xFFEF4444L to "Коралл"
)

@Composable
fun CustomizationDialog(
    customizationState: CustomizationState,
    themePreferences: ThemePreferences,
    onDismissRequest: () -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Activity launcher for choosing custom background image
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val destinationFile = File(context.filesDir, "custom_background.jpg")
                context.contentResolver.openInputStream(it)?.use { input ->
                    destinationFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                themePreferences.setCustomImagePath(destinationFile.absolutePath)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Кастомизация",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = onDismissRequest) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Закрыть",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
            ) {
                // SECTION 1: Тема (Dark / Light / System)
                Text(
                    text = "ТЕМА ОФОРМЛЕНИЯ",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ThemeOptionButton(
                        title = "Тёмная",
                        icon = Icons.Default.DarkMode,
                        isSelected = customizationState.themeMode == AppThemeMode.DARK,
                        modifier = Modifier.weight(1f),
                        onClick = { themePreferences.setThemeMode(AppThemeMode.DARK) }
                    )
                    ThemeOptionButton(
                        title = "Светлая",
                        icon = Icons.Default.LightMode,
                        isSelected = customizationState.themeMode == AppThemeMode.LIGHT,
                        modifier = Modifier.weight(1f),
                        onClick = { themePreferences.setThemeMode(AppThemeMode.LIGHT) }
                    )
                    ThemeOptionButton(
                        title = "Система",
                        icon = Icons.Default.BrightnessAuto,
                        isSelected = customizationState.themeMode == AppThemeMode.SYSTEM,
                        modifier = Modifier.weight(1f),
                        onClick = { themePreferences.setThemeMode(AppThemeMode.SYSTEM) }
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(16.dp))

                // SECTION 2: Акцентный цвет (Dynamic Color vs Custom Color)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "ЦВЕТ СИСТЕМЫ (MATERIAL YOU)",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                "Автоматически брать цвет из обоев системы"
                            } else {
                                "Доступно на Android 12 и выше"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Switch(
                        checked = customizationState.useDynamicColor,
                        onCheckedChange = { enabled ->
                            themePreferences.setUseDynamicColor(enabled)
                        },
                        enabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.primary
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Custom Color Palette (if dynamic color is disabled)
                AnimatedVisibility(visible = !customizationState.useDynamicColor) {
                    Column {
                        Text(
                            text = "Выберите свой акцентный цвет:",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PresetAccentColors.forEach { (colorLong, name) ->
                                val color = Color(colorLong)
                                val isSelected = customizationState.customAccentColor == colorLong

                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                        .border(
                                            width = if (isSelected) 3.dp else 1.dp,
                                            color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            themePreferences.setCustomAccentColor(colorLong)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = name,
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(16.dp))

                // SECTION 3: Фон приложения (Gradients + Custom Photo)
                Text(
                    text = "ФОН ПРИЛОЖЕНИЯ",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Выберите градиент или загрузите собственное фото",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Background presets list
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    BackgroundCard(
                        title = "Без фона",
                        brush = Brush.linearGradient(listOf(Color(0xFF2B324D), Color(0xFF1D2233))),
                        isSelected = customizationState.backgroundType == BackgroundType.NONE,
                        onClick = { themePreferences.setBackgroundType(BackgroundType.NONE) }
                    )

                    BackgroundCard(
                        title = "🌌 Космос",
                        brush = Brush.verticalGradient(listOf(Color(0xFF0B0F19), Color(0xFF2E1065))),
                        isSelected = customizationState.backgroundType == BackgroundType.GRADIENT_COSMIC,
                        onClick = { themePreferences.setBackgroundType(BackgroundType.GRADIENT_COSMIC) }
                    )

                    BackgroundCard(
                        title = "❄️ Сияние",
                        brush = Brush.verticalGradient(listOf(Color(0xFF022C22), Color(0xFF0F2B3B))),
                        isSelected = customizationState.backgroundType == BackgroundType.GRADIENT_AURORA,
                        onClick = { themePreferences.setBackgroundType(BackgroundType.GRADIENT_AURORA) }
                    )

                    BackgroundCard(
                        title = "🌅 Закат",
                        brush = Brush.verticalGradient(listOf(Color(0xFF4C0519), Color(0xFF1E1B4B))),
                        isSelected = customizationState.backgroundType == BackgroundType.GRADIENT_SUNSET,
                        onClick = { themePreferences.setBackgroundType(BackgroundType.GRADIENT_SUNSET) }
                    )

                    BackgroundCard(
                        title = "🌲 Изумруд",
                        brush = Brush.verticalGradient(listOf(Color(0xFF064E3B), Color(0xFF047857))),
                        isSelected = customizationState.backgroundType == BackgroundType.GRADIENT_EMERALD,
                        onClick = { themePreferences.setBackgroundType(BackgroundType.GRADIENT_EMERALD) }
                    )

                    BackgroundCard(
                        title = "⚡ Неон",
                        brush = Brush.linearGradient(listOf(Color(0xFF1F1135), Color(0xFF3B0764))),
                        isSelected = customizationState.backgroundType == BackgroundType.GRADIENT_NEON,
                        onClick = { themePreferences.setBackgroundType(BackgroundType.GRADIENT_NEON) }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Custom photo button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { photoPickerLauncher.launch("image/*") },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (customizationState.backgroundType == BackgroundType.CUSTOM_IMAGE) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            contentColor = if (customizationState.backgroundType == BackgroundType.CUSTOM_IMAGE) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (customizationState.customImagePath != null) "Изменить фото" else "Выбрать фото из галереи",
                            fontSize = 13.sp
                        )
                    }

                    if (customizationState.customImagePath != null) {
                        IconButton(
                            onClick = {
                                themePreferences.setCustomImagePath(null)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Удалить фото",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }

                // Dimming Slider (active when background is enabled)
                AnimatedVisibility(visible = customizationState.backgroundType != BackgroundType.NONE) {
                    Column(modifier = Modifier.padding(top = 16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Затемнение фона для читаемости:",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${(customizationState.backgroundDim * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Slider(
                            value = customizationState.backgroundDim,
                            onValueChange = { themePreferences.setBackgroundDim(it) },
                            valueRange = 0.10f..0.85f,
                            steps = 14,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Spacer(modifier = Modifier.height(12.dp))

                // Reset button
                TextButton(
                    onClick = { themePreferences.resetToDefaults() },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Icon(
                        imageVector = Icons.Default.RestartAlt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Сбросить оформление по умолчанию")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismissRequest,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Готово")
            }
        }
    )
}

@Composable
private fun ThemeOptionButton(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(12.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun BackgroundCard(
    title: String,
    brush: Brush,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(width = 82.dp, height = 70.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(brush)
            .border(
                width = if (isSelected) 2.5.dp else 1.dp,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.2f),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(6.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        if (isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(Color.Black.copy(alpha = 0.6f))
                .padding(horizontal = 4.dp, vertical = 2.dp)
        ) {
            Text(
                text = title,
                fontSize = 10.sp,
                color = Color.White,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}
