package ru.edu.pr10;

import java.time.LocalDateTime;

// Пункт 6. isAvailable("R1", 10:30, 11:30) при бронировании 10:00–11:00 → false.
// Код: findConflict — for по repo.findByRoom(room), overlaps к каждому, return на первом пересечении.
public class Demo06_AvailableBusy {
    public static void main(String[] args) {
        BookingRepository repo = new BookingRepository();
        repo.save(new Booking("B-01", "R1",
                LocalDateTime.parse("2026-10-01T10:00"), LocalDateTime.parse("2026-10-01T11:00")));
        repo.save(new Booking("B-02", "R1",
                LocalDateTime.parse("2026-10-01T15:00"), LocalDateTime.parse("2026-10-01T16:00")));
        BookingService service = new BookingService(repo);
        LocalDateTime start = LocalDateTime.parse("2026-10-01T10:30");
        LocalDateTime end = LocalDateTime.parse("2026-10-01T11:30");

        System.out.println("Пункт 6. isAvailable: занятая комната");
        for (Booking b : repo.findByRoom("R1")) {
            System.out.println("  overlaps(" + b.id() + " " + b.start().toLocalTime() + "–" + b.end().toLocalTime()
                    + ", 10:30–11:30) = " + service.overlaps(b, start, end));
        }
        boolean result = service.isAvailable("R1", start, end);
        System.out.println("isAvailable(\"R1\", 10:30, 11:30) = " + result
                + "  (цикл остановился на B-01, до B-02 не дошёл)");
        System.out.println(!result ? "ИТОГ: OK — false, комната занята" : "ИТОГ: FAIL");
    }
}
