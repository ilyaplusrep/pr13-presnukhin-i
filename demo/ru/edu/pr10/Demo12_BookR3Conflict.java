package ru.edu.pr10;

import java.time.LocalDateTime;

// Пункт 12. book R1 10:30–11:30 при занятых 10:00–11:00 и 11:00–12:00 → отказ (IllegalArgumentException).
// Код: book — findConflict(...) != null → throw "R3: room is not available (conflict with <id>)".
// Обе занятые брони кладём через repo.save: через book вторая не прошла бы по буферу варианта 16.
public class Demo12_BookR3Conflict {
    public static void main(String[] args) {
        BookingRepository repo = new BookingRepository();
        repo.save(new Booking("B-01", "R1", LocalDateTime.parse("2026-10-01T10:00"), LocalDateTime.parse("2026-10-01T11:00")));
        repo.save(new Booking("B-02", "R1", LocalDateTime.parse("2026-10-01T11:00"), LocalDateTime.parse("2026-10-01T12:00")));
        BookingService service = new BookingService(repo);
        LocalDateTime now = LocalDateTime.parse("2026-10-01T09:00");

        System.out.println("Пункт 12. book: конфликт R3");
        System.out.println("занято: " + repo.findByRoom("R1"));
        boolean rejected = false;
        try {
            Booking b = service.book("B-03", "R1",
                    LocalDateTime.parse("2026-10-01T10:30"), LocalDateTime.parse("2026-10-01T11:30"), now);
            System.out.println("создано " + b + " — ОШИБКА");
        } catch (IllegalArgumentException e) {
            // так вызывающий код (SelfCheck, CSV-загрузчик) обрабатывает отказ
            System.out.println("отказ: " + e.getMessage());
            rejected = e.getMessage().startsWith("R3: room is not available");
        }
        System.out.println("в репозитории осталось: " + repo.findAll().size());
        System.out.println(rejected && repo.findAll().size() == 2
                ? "ИТОГ: OK — бронь 10:30–11:30 не создана, репозиторий прежний" : "ИТОГ: FAIL");
    }
}
