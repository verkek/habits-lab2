# Bug Report — Лаб 2, Трекер привычек

| ID | Модуль и метод | Входные данные | Ожидаемый результат | Фактический результат |
|----|----------------|----------------|---------------------|-----------------------|
| BUG-01 | `HabitService.checkIn` | Отметка с датой `today + 1` (завтра) | Отклонить: дата не может быть в будущем (IllegalArgumentException) | Отметка принимается без проверки, стрик считывается корректно, но данные невалидны |
| BUG-02 | `HabitService.createHabit` | Два `Habit` с одинаковым `id = "x1"` | Отклонить: id уже существует (IllegalArgumentException) | Вторая запись тишеперезаписывает первую, без предупреждения; пользователь теряет данные первой привычки |

## Как воспроизвести

```kotlin
// BUG-01
val svc = HabitService()
svc.createHabit(Habit("h1", "Тест", "", "DAILY", "09:00"))
svc.checkIn(CheckInEntry("h1", LocalDate.now().plusDays(1), true, "завтра"))
// → не бросает исключение

// BUG-02
val svc2 = HabitService()
svc2.createHabit(Habit("x1", "Первый", "", "DAILY", "09:00"))
svc2.createHabit(Habit("x1", "Второй", "", "DAILY", "09:00"))
// → getHabit("x1").name == "Второй"
```
