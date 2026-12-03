package com.example.habit

import java.time.LocalDate

/**
 * StreakCalculator — расчёт стриков и метрик.
 *
 * @param currentStreak  текущий стрик (подряд дней)
 * @param bestStreak     лучший стрик за всё время
 * @param successRate    процент успешности за период (0.0–100.0)
 */
data class StreakResult(
    val currentStreak: Int,
    val bestStreak: Int,
    val successRate: Double
)

/**
 * Расчёт стриков по списку отметок.
 *
 * Логика: идём от сегодняшнего дня назад.
 *  - Если отметка "выполнено" — увеличиваем счётчик.
 *  - Если отметка "пропущено" или её нет — текущий стрик обнуляется.
 *  - Лучший стрик — максимум всех подряд-цепочек.
 */
object StreakCalculator {

    fun calculate(
        habitId: String,
        checkIns: List<CheckInEntry>,
        today: LocalDate = LocalDate.now()
    ): StreakResult {
        if (checkIns.isEmpty()) {
            return StreakResult(0, 0, 0.0)
        }

        // Собираем мапу: дата -> выполнено?
        val byDate = checkIns
            .filter { it.habitId == habitId }
            .associateBy { it.date }

        var current = 0
        var best = 0

        // Идём от today назад, пока не встретим пропуск
        var day = today
        while (true) {
            val entry = byDate[day]
            if (entry != null && entry.completed) {
                current++
                if (current > best) best = current
                day = day.minusDays(1)
            } else {
                break
            }
        }

        // Для лучшего стрика просматриваем всю историю
        val sorted = byDate.entries.sortedBy { it.key }
        var streak = 0
        for ((date, entry) in sorted) {
            if (entry.completed) {
                streak++
                if (streak > best) best = streak
            } else {
                streak = 0
            }
        }

        // Процент успешности
        val total = checkIns.filter { it.habitId == habitId }.size
        val completedCount = checkIns.count { it.habitId == habitId && it.completed }
        val rate = if (total == 0) 0.0 else (completedCount * 100.0) / total

        return StreakResult(current, best, rate)
    }
}
