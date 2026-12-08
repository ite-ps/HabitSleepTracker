package com.tracker.habitsleep.data

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppThemeMode(val title: String) {
    SYSTEM("Системная"),
    LIGHT("Светлая"),
    DARK("Тёмная")
}

enum class BackgroundType(val title: String) {
    NONE("Без фона"),
    GRADIENT_COSMIC("Космос"),
    GRADIENT_AURORA("Северное сияние"),
    GRADIENT_SUNSET("Закат"),
    GRADIENT_EMERALD("Изумруд"),
    GRADIENT_NEON("Неон"),
    CUSTOM_IMAGE("Своё фото")
}

data class CustomizationState(
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val useDynamicColor: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
    val customAccentColor: Long = 0xFF4F46E5L,
    val backgroundType: BackgroundType = BackgroundType.NONE,
    val customImagePath: String? = null,
    val backgroundDim: Float = 0.40f
)

class ThemePreferences(private val context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("app_theme_prefs", Context.MODE_PRIVATE)

    private val _customizationState = MutableStateFlow(loadCustomizationState())
    val customizationState: StateFlow<CustomizationState> = _customizationState.asStateFlow()

    // Backward compatibility for themeMode
    val themeMode: StateFlow<AppThemeMode>
        get() = MutableStateFlow(_customizationState.value.themeMode).asStateFlow()

    private fun loadCustomizationState(): CustomizationState {
        val savedTheme = prefs.getString(KEY_THEME, AppThemeMode.DARK.name)
        val mode = try {
            AppThemeMode.valueOf(savedTheme ?: AppThemeMode.DARK.name)
        } catch (e: Exception) {
            AppThemeMode.DARK
        }

        val defaultDynamic = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        val dynamicColor = prefs.getBoolean(KEY_DYNAMIC_COLOR, defaultDynamic)
        val accentColor = prefs.getLong(KEY_ACCENT_COLOR, 0xFF4F46E5L)

        val savedBg = prefs.getString(KEY_BACKGROUND_TYPE, BackgroundType.NONE.name)
        val bgType = try {
            BackgroundType.valueOf(savedBg ?: BackgroundType.NONE.name)
        } catch (e: Exception) {
            BackgroundType.NONE
        }

        val imagePath = prefs.getString(KEY_CUSTOM_IMAGE_PATH, null)
        val dim = prefs.getFloat(KEY_BACKGROUND_DIM, 0.40f)

        return CustomizationState(
            themeMode = mode,
            useDynamicColor = dynamicColor,
            customAccentColor = accentColor,
            backgroundType = bgType,
            customImagePath = imagePath,
            backgroundDim = dim
        )
    }

    fun setThemeMode(mode: AppThemeMode) {
        prefs.edit().putString(KEY_THEME, mode.name).apply()
        _customizationState.value = _customizationState.value.copy(themeMode = mode)
    }

    fun setUseDynamicColor(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DYNAMIC_COLOR, enabled).apply()
        _customizationState.value = _customizationState.value.copy(useDynamicColor = enabled)
    }

    fun setCustomAccentColor(colorHex: Long) {
        prefs.edit()
            .putLong(KEY_ACCENT_COLOR, colorHex)
            .putBoolean(KEY_DYNAMIC_COLOR, false) // disabling dynamic color when custom is selected
            .apply()
        _customizationState.value = _customizationState.value.copy(
            customAccentColor = colorHex,
            useDynamicColor = false
        )
    }

    fun setBackgroundType(type: BackgroundType) {
        prefs.edit().putString(KEY_BACKGROUND_TYPE, type.name).apply()
        _customizationState.value = _customizationState.value.copy(backgroundType = type)
    }

    fun setCustomImagePath(path: String?) {
        prefs.edit().putString(KEY_CUSTOM_IMAGE_PATH, path).apply()
        _customizationState.value = _customizationState.value.copy(
            customImagePath = path,
            backgroundType = if (path != null) BackgroundType.CUSTOM_IMAGE else BackgroundType.NONE
        )
    }

    fun setBackgroundDim(dim: Float) {
        val clamped = dim.coerceIn(0.05f, 0.90f)
        prefs.edit().putFloat(KEY_BACKGROUND_DIM, clamped).apply()
        _customizationState.value = _customizationState.value.copy(backgroundDim = clamped)
    }

    fun resetToDefaults() {
        val defaultDynamic = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        prefs.edit()
            .putString(KEY_THEME, AppThemeMode.DARK.name)
            .putBoolean(KEY_DYNAMIC_COLOR, defaultDynamic)
            .putLong(KEY_ACCENT_COLOR, 0xFF4F46E5L)
            .putString(KEY_BACKGROUND_TYPE, BackgroundType.NONE.name)
            .remove(KEY_CUSTOM_IMAGE_PATH)
            .putFloat(KEY_BACKGROUND_DIM, 0.40f)
            .apply()

        _customizationState.value = CustomizationState(
            themeMode = AppThemeMode.DARK,
            useDynamicColor = defaultDynamic,
            customAccentColor = 0xFF4F46E5L,
            backgroundType = BackgroundType.NONE,
            customImagePath = null,
            backgroundDim = 0.40f
        )
    }

    companion object {
        private const val KEY_THEME = "key_app_theme_mode"
        private const val KEY_DYNAMIC_COLOR = "key_use_dynamic_color"
        private const val KEY_ACCENT_COLOR = "key_custom_accent_color"
        private const val KEY_BACKGROUND_TYPE = "key_background_type"
        private const val KEY_CUSTOM_IMAGE_PATH = "key_custom_image_path"
        private const val KEY_BACKGROUND_DIM = "key_background_dim"
    }
}
