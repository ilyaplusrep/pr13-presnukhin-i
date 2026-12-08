package ru.edu.pr10;

import java.time.LocalDateTime;

// Пункт 4. overlaps: 10:00–11:00 и 11:00–12:00 → false (R4).
// 11:00 < 11:00 — ложь: isBefore строгий, поэтому касание не пересечение. Отдельной проверки R4 в коде нет.
public class Demo04_OverlapsTouch {
    public static void main(String[] args) {
        BookingService service = new BookingService(new BookingRepository());
        Booking existing = new Booking("B-01", "R1",
                LocalDateTime.parse("2026-10-01T10:00"), LocalDateTime.parse("2026-10-01T11:00"));
        LocalDateTime start = LocalDateTime.parse("2026-10-01T11:00");
        LocalDateTime end = LocalDateTime.parse("2026-10-01T12:00");

        boolean left = start.isBefore(existing.end());     // 11:00 < 11:00
        boolean right = existing.start().isBefore(end);    // 10:00 < 12:00
        boolean result = service.overlaps(existing, start, end);

        System.out.println("Пункт 4. overlaps: граничное касание (R4)");
        System.out.println("существующее: 10:00–11:00, новое: 11:00–12:00");
        System.out.println("start.isBefore(b.end())   11:00 < 11:00 → " + left + "  (строгое неравенство)");
        System.out.println("b.start().isBefore(end)   10:00 < 12:00 → " + right);
        System.out.println("overlaps(...) = " + result);
        System.out.println("Замечание: в варианте 16 book() всё равно откажет такой брони — зазор 0 < буфера 15 минут.");
        System.out.println("Сама формула R3/R4 при этом не меняется, буфер — отдельная проверка (см. Demo20).");
        System.out.println(!result ? "ИТОГ: OK — false, касание не конфликт" : "ИТОГ: FAIL");
    }
}
