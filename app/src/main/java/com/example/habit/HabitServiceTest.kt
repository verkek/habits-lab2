package com.example.habit

import java.time.LocalDate

/**
 * Тестовый драйвер: happy path + edge cases + негативное тестирование.
 *
 * Запуск: javac HabitServiceTest.kt && java HabitServiceTest
 * (или через JUnit / Gradle)
 */
class HabitServiceTest {

    fun runAll() {
        println("=== Лаб 2: Трекер привычек — тесты ===")
        println()

        // ─── Happy Path ───
        happyPath()

        // ─── Edge Cases ───
        edgeCases()

        // ─── Негативное тестирование (намеренные баги) ───
        negativeTests()

        println()
        println("=== Все сценарии пройдены ===")
    }

    private fun happyPath() {
        println("[HAPPY] createHabit + checkIn + streaks")
        val svc = HabitService()

        val habit = Habit("h1", "Утренняя пробежка", "Бегать 30 минут", "DAILY", "07:00")
        svc.createHabit(habit)
        assert(svc.getHabit("h1") != null, "привычка создана")

        val today = LocalDate.now()
        svc.checkIn(CheckInEntry("h1", today, true, "Пробежал 5 км"))
        assert(svc.getCheckIns("h1").size == 1, "отметка добавлена")

        val result = StreakCalculator.calculate("h1", svc.getAllCheckIns(), today)
        assert(result.currentStreak == 1, "текущий стрик = 1")
        assert(result.bestStreak == 1, "лучший стрик = 1")
        assert(result.successRate == 100.0, "успешность = 100%")

        val reminders = ReminderService.getTodayReminders(svc.listHabits(), svc.getAllCheckIns(), today)
        assert(reminders.isEmpty(), "напоминаний нет — привычка выполнена")

        println("  OK")
    }

    private fun edgeCases() {
        println("[EDGE] пустая корзина / одна отметка / архивная привычка")
        val svc = HabitService()
        val habit = Habit("h2", "Чтение", "", "DAILY", "21:00")
        svc.createHabit(habit)

        // Пустые отметки
        val empty = StreakCalculator.calculate("h2", svc.getAllCheckIns())
        assert(empty.currentStreak == 0, "пустой стрик = 0")
        assert(empty.bestStreak == 0, "пустой лучший = 0")

        // Одна отметка "пропущено"
        val today = LocalDate.now()
        svc.checkIn(CheckInEntry("h2", today, false, "Занят"))
        val result = StreakCalculator.calculate("h2", svc.getAllCheckIns(), today)
        assert(result.currentStreak == 0, "пропущенный день обнуляет стрик")

        // Архивная привычка не в напоминаниях
        val archived = Habit("h3", "Архив", "", "DAILY", "09:00", archived = true)
        svc.createHabit(archived)
        val reminders = ReminderService.getTodayReminders(svc.listHabits(), svc.getAllCheckIns(), today)
        assert(reminders.none { it.id == "h3" }, "архив не в напоминаниях")

        println("  OK")
    }

    private fun negativeTests() {
        println("[NEGATIVE] намеренные баги")

        // BUG-01: отметка в будущем
        val svc = HabitService()
        val h = Habit("h1", "Тест", "", "DAILY", "09:00")
        svc.createHabit(h)
        val tomorrow = LocalDate.now().plusDays(1)
        val entry = CheckInEntry("h1", tomorrow, true, "Отметил завтра")
        svc.checkIn(entry)  // ← не должно быть, но код пропускает
        val count = svc.getCheckIns("h1").size
        assert(count == 1, "BUG-01: отметка в будущем не отклонена (факт: $count)")
        println("  BUG-01 подтверждён: дата в будущем принимается без ошибки")

        // BUG-02: дубликат id
        val svc2 = HabitService()
        val h2 = Habit("x1", "Первый", "", "DAILY", "09:00")
        svc2.createHabit(h2)
        val h3 = Habit("x1", "Второй (дубль)", "", "DAILY", "09:00")
        svc2.createHabit(h3)  // ← перепишет, не сообщит
        val retrieved = svc2.getHabit("x1")
        assert(retrieved != null && retrieved.name == "Второй (дубль)", "BUG-02: дубликат тишеперезаписал")
        println("  BUG-02 подтверждён: дубликат id перепишет без предупреждения")
    }

    private fun assert(condition: Boolean, message: String) {
        if (!condition) throw AssertionError("FAIL: $message")
        println("  $message")
    }

    companion object {
        @JvmStatic
        fun main(args: Array<String>) {
            HabitServiceTest().runAll()
        }
    }
}
