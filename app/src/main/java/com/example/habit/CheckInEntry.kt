package com.example.habit

import java.time.LocalDate

/**
 * CheckInEntry — отметка о выполнении привычки за конкретный день.
 *
 * @param habitId   идентификатор привычки
 * @param date      дата отметки
 * @param completed выполнено или пропущено
 * @param note      короткая заметка (опционально)
 */
data class CheckInEntry(
    val habitId: String,
    val date: LocalDate,
    val completed: Boolean,
    val note: String = ""
)
