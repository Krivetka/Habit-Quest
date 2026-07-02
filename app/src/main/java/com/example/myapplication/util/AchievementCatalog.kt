package com.example.myapplication.util

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val emoji: String,
    val threshold: Int,
    val kind: Kind
) {
    enum class Kind { COMPLETIONS, LEVEL }
}

object AchievementCatalog {
    val all: List<Achievement> = listOf(
        Achievement("first_step", "Первый шаг", "Отметьте выполнение впервые", "🌱", 1, Achievement.Kind.COMPLETIONS),
        Achievement("committed", "Постоянство", "10 выполнений", "🔥", 10, Achievement.Kind.COMPLETIONS),
        Achievement("habitual", "Привычный", "50 выполнений", "🏆", 50, Achievement.Kind.COMPLETIONS),
        Achievement("legend", "Легенда", "100 выполнений", "👑", 100, Achievement.Kind.COMPLETIONS),
        Achievement("apprentice", "Ученик", "Достигните 2 уровня", "⭐", 2, Achievement.Kind.LEVEL),
        Achievement("adept", "Адепт", "Достигните 5 уровня", "🌟", 5, Achievement.Kind.LEVEL),
        Achievement("master", "Мастер", "Достигните 10 уровня", "💎", 10, Achievement.Kind.LEVEL)
    )

    fun unlocked(totalCompletions: Int, level: Int): List<Achievement> = all.filter { ach ->
        when (ach.kind) {
            Achievement.Kind.COMPLETIONS -> totalCompletions >= ach.threshold
            Achievement.Kind.LEVEL -> level >= ach.threshold
        }
    }
}
