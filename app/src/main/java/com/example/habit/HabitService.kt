package com.example.habit

import java.time.LocalDate

/**
 * HabitService — управление привычками и фиксация отметок.
 *
 * Намеренно заложенные баги (для Bug Report):
 *  BUG-01: checkIn() не проверяет, что дата не в будущем — можно "отметить" завтрашний день.
 *  BUG-02: createHabit() не проверяет на дубликаты — можно создать два привычки с одинаковым id.
 */
class HabitService {

    private val habits = mutableMapOf<String, Habit>()
    private val checkIns = mutableListOf<CheckInEntry>()

    /** Создать привычку. @throws IllegalArgumentException если id пуст. */
    fun createHabit(habit: Habit) {
        if (habit.id.isBlank()) {
            throw IllegalArgumentException("id cannot be blank")
        }
        // BUG-02: нет проверки на дубликат
        habits[habit.id] = habit
    }

    /** Удалить привычку и все её отметки. */
    fun deleteHabit(habitId: String) {
        habits.remove(habitId)
        checkIns.removeAll { it.habitId == habitId }
    }

    /** Получить привычку по id, или null. */
    fun getHabit(habitId: String): Habit? = habits[habitId]

    /** Списать все неархивные привычки. */
    fun listHabits(): List<Habit> = habits.values.filter { !it.archived }

    /** Зафиксировать отметку. @throws IllegalArgumentException если привычка не существует. */
    fun checkIn(entry: CheckInEntry) {
        if (!habits.containsKey(entry.habitId)) {
            throw IllegalArgumentException("Unknown habit: ${entry.habitId}")
        }
        // BUG-01: нет проверки даты
        checkIns.add(entry)
    }

    /** Получить все отметки по привычке. */
    fun getCheckIns(habitId: String): List<CheckInEntry> =
        checkIns.filter { it.habitId == habitId }

    /** Получить все отметки. */
    fun getAllCheckIns(): List<CheckInEntry> = checkIns.toList()
}
