package ru.edu.pr10;

import java.time.LocalDateTime;

// Пункт 2. overlaps: 10:00–11:00 и 13:00–14:30 комнаты R1 → false.
// Код: BookingService.overlaps — start.isBefore(b.end()) && b.start().isBefore(end).
public class Demo02_OverlapsSeparate {
    public static void main(String[] args) {
        BookingService service = new BookingService(new BookingRepository());
        Booking existing = new Booking("B-01", "R1",
                LocalDateTime.parse("2026-10-01T10:00"), LocalDateTime.parse("2026-10-01T11:00"));
        LocalDateTime start = LocalDateTime.parse("2026-10-01T13:00");
        LocalDateTime end = LocalDateTime.parse("2026-10-01T14:30");

        boolean left = start.isBefore(existing.end());     // 13:00 < 11:00 ?
        boolean right = existing.start().isBefore(end);    // 10:00 < 14:30 ?
        boolean result = service.overlaps(existing, start, end);

        System.out.println("Пункт 2. overlaps: раздельные интервалы");
        System.out.println("существующее: 10:00–11:00, новое: 13:00–14:30");
        System.out.println("start.isBefore(b.end())   13:00 < 11:00 → " + left);
        System.out.println("b.start().isBefore(end)   10:00 < 14:30 → " + right);
        System.out.println(left + " && " + right + " = " + (left && right));
        System.out.println("overlaps(...) = " + result);
        System.out.println(!result ? "ИТОГ: OK — false, интервалы не пересекаются" : "ИТОГ: FAIL");
    }
}
