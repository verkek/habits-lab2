package com.example.habit

import java.time.LocalDate

/**
 * Habit — сущность привычки.
 *
 * @param id              уникальный идентификатор
 * @param name            название привычки
 * @param description     краткое описание
 * @param cadence         периодичность: "DAILY" или "WEEKLY_MON,TUE,..."
 * @param desiredTime     желаемое время выполнения (HH:mm)
 * @param archived        флаг архивирования
 */
data class Habit(
    val id: String,
    val name: String,
    val description: String = "",
    val cadence: String = "DAILY",
    val desiredTime: String = "09:00",
    val archived: Boolean = false
)
