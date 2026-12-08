# Практическая работа №13: Date Time API и проверка пересечения интервалов

Преснухин Илья, ЭФБО-12-25, вариант 16.

Сервис бронирования переговорных комнат `BookingService`. Он создаёт бронь только при выполнении правил R1–R5, а иначе бросает `IllegalArgumentException` с кодом нарушенного правила. Время хранится в `LocalDateTime`, длительность считается через `Duration`, поэтому переход через полночь обрабатывается корректно. Решения по варианту и ответы на вопросы описаны в [DECISIONS.md](DECISIONS.md), отчёт лежит в [REPORT.docx](REPORT.docx).

Пакет `ru.edu.pr10` сохранён по требованию задания (исторический номер).

| Правило | Где в коде | Сообщение |
|---|---|---|
| R1 end > start | `validateInterval`: `!end.isAfter(start)` | `R1: end must be after start` |
| R2 15 мин ≤ длительность ≤ 8 ч | `validateInterval`: `Duration.compareTo(MIN/MAX_DURATION)` | `R2: duration must be between 15 minutes and 8 hours` |
| R3 пересечение | `overlaps`: `start.isBefore(b.end()) && b.start().isBefore(end)` | `R3: room is not available (conflict with <id>)` |
| R4 касание не конфликт | следствие строгих `isBefore` в R3 | — |
| R5 не в прошлом | `validateInterval`: `start.isBefore(now)` | `R5: booking cannot start in the past` |
| Вариант 16, А: буфер 15 мин | `findWithinBuffer`: `overlaps(b, start − 15, end + 15)` | `R3: room is not available (buffer 15 minutes to <id>)` |
| Вариант 16, Б | `addBookingsByRoom()` → `Map<String, Integer>` | — |

## Структура

```
src/ru/edu/pr10/
  Booking.java            record брони + duration()
  BookingRepository.java  save, findByRoom, findAll (findAll добавлен для части Б)
  BookingService.java     book, isAvailable, overlaps (TODO 1–3) + вариант 16
  BookingCsvLoader.java   разбор CSV для data-driven и интерактивного режима
  SelfCheck.java          unit-проверки, data-driven по sample.csv, интерактивный ввод пути
data/sample.csv           room;start;end;expected
diagrams/                 activity.dot/.png, class.dot/.png
```

## Сборка и запуск (Java 21+, без Maven)

Windows:
```
run_selfcheck.bat       проверки
run_interactive.bat     проверки, затем ввод пути к CSV с клавиатуры
```

Вручную:
```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out ru.edu.pr10.SelfCheck                 # проверки
java -cp out ru.edu.pr10.SelfCheck --interactive   # + путь к CSV с System.in (можно -i)
```

`expected` в sample.csv: `OK` — бронь создана; `FAIL:R1` … `FAIL:R5` — отказ по правилу; `FAIL:FORMAT` — строку нельзя разобрать (не 3 поля, дата не в ISO-8601). Строки с `#` — комментарии. Для правила R5 используется момент now = 2026-10-01T09:00.
