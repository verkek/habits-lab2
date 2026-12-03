package com.example.habit

import java.time.LocalDate

/**
 * ReminderService — формирование списка активных напоминаний на сегодня.
 */
object ReminderService {

    /**
     * Вернуть привычки, которые нужно сегодня выполнить,
     * но по которым ещё нет отметки "выполнено".
     */
    fun getTodayReminders(
        habits: List<Habit>,
        checkIns: List<CheckInEntry>,
        today: LocalDate = LocalDate.now()
    ): List<Habit> {
        val completedToday = checkIns
            .filter { it.date == today && it.completed }
            .map { it.habitId }
            .toSet()

        return habits.filter { !it.archived && it.id !in completedToday }
    }
}
