package com.tracker.habitsleep.model

data class HabitCategory(
    val name: String,
    val colorHex: Long
) {
    companion object {
        val All = HabitCategory("Все", 0xFF607D8B)
        val Health = HabitCategory("Здоровье", 0xFF2196F3)
        val Sport = HabitCategory("Спорт", 0xFFFF9800)
        val Mind = HabitCategory("Разум", 0xFF9C27B0)
        val Sleep = HabitCategory("Сон", 0xFF673AB7)
        val Productivity = HabitCategory("Продуктивность", 0xFF4CAF50)
        val Quit = HabitCategory("Отказ", 0xFFEF4444)

        val Categories: List<HabitCategory>
            get() = listOf(
                Health,
                Sport,
                Mind,
                Sleep,
                Productivity,
                Quit
            )
    }
}
