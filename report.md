# Отчёт — Лаб 2, Трекер привычек (Карточка 4)

## Что сделал

1. Выбрал **Карточку 4 — Трекер привычек**.
2. Написал 4 user stories (US-01…US-04).
3. Реализовал модуль на Kotlin:
   - `Habit` — POJO (id, name, cadence, time, archived)
   - `CheckInEntry` — отметка (habitId, date, completed, note)
   - `HabitService` — CRUD + фиксация отметок
   - `StreakCalculator` — текущий / лучший стрик + % успешности
   - `ReminderService` — активные напоминания на сегодня
   - `MainActivity` + RecyclerView — UI: создание привычки, чекбокс выполнения, стрик
4. Прогнал тесты (happy path, edge cases, negative).
5. Нашёл и задокументировал **3 бага** (BUG-01, BUG-02, BUG-03); BUG-03 исправлен.
6. Поднял канбан-доску в GitHub Projects.

## Bug Report

| ID | Метод | Вход | Ожидалось | Факт |
|----|-------|------|-----------|------|
| BUG-01 | `HabitService.checkIn` | Дата в будущем (`today + 1`) | IllegalArgumentException | Отметка принята без проверки |
| BUG-02 | `HabitService.createHabit` | Дубликат id | IllegalArgumentException | Вторая запись тишеперезаписывает первую |
| BUG-03 | `MainActivity.onCreate` | Запуск приложения | Экран открывается | `ClassCastException` Button → MaterialButton; исправлено |

## Канбан

Ссылка на доску: https://github.com/users/verkek/projects/1 (GitHub Projects, шаблон Board)

Колонки: Backlog · Ready · In progress · In review · Done

Карточки: US-01…US-04, BUG-01, BUG-02 + артефакты (код/тесты/APK, Bug Report, User Stories, Отчёт) в Done.
