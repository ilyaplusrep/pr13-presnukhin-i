package ru.edu.pr10;

import java.time.LocalDateTime;

// Пункт 3. overlaps: 10:00–11:00 и 10:30–11:30 (конфликтная строка sample.csv) → true.
// Оба строгих неравенства формулы R3 истинны: 10:30 < 11:00 и 10:00 < 11:30.
public class Demo03_OverlapsPartial {
    public static void main(String[] args) {
        BookingService service = new BookingService(new BookingRepository());
        Booking existing = new Booking("B-01", "R1",
                LocalDateTime.parse("2026-10-01T10:00"), LocalDateTime.parse("2026-10-01T11:00"));
        LocalDateTime start = LocalDateTime.parse("2026-10-01T10:30");
        LocalDateTime end = LocalDateTime.parse("2026-10-01T11:30");

        boolean left = start.isBefore(existing.end());     // 10:30 < 11:00
        boolean right = existing.start().isBefore(end);    // 10:00 < 11:30
        boolean result = service.overlaps(existing, start, end);

        System.out.println("Пункт 3. overlaps: частичное пересечение");
        System.out.println("существующее: 10:00–11:00, новое: 10:30–11:30");
        System.out.println("start.isBefore(b.end())   10:30 < 11:00 → " + left);
        System.out.println("b.start().isBefore(end)   10:00 < 11:30 → " + right);
        System.out.println("overlaps(...) = " + result + " (общий отрезок 10:30–11:00)");
        System.out.println(result ? "ИТОГ: OK — true, конфликт" : "ИТОГ: FAIL");
    }
}
