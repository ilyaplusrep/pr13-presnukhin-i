package ru.edu.pr10;

import java.time.LocalDateTime;
import java.time.LocalTime;

// Пункт 13. Бронь 2026-10-01T16:00 – 2026-10-02T00:00 → duration() = 480 минут.
// LocalDateTime хранит дату, Duration.between считает по абсолютным моментам — переход через полночь корректен.
public class Demo13_Midnight {
    public static void main(String[] args) {
        LocalDateTime now = LocalDateTime.parse("2026-10-01T09:00");
        BookingService service = new BookingService(new BookingRepository());
        Booking b = service.book("B-05", "R1",
                LocalDateTime.parse("2026-10-01T16:00"), LocalDateTime.parse("2026-10-02T00:00"), now);

        System.out.println("Пункт 13. Переход через полночь");
        System.out.println("бронь: " + b);
        System.out.println("duration() = " + b.duration() + " = " + b.duration().toMinutes() + " минут");

        // Для сравнения: только время суток без даты
        LocalTime s = LocalTime.of(16, 0);
        LocalTime e = LocalTime.of(0, 0);
        System.out.println("Если бы хранили LocalTime: end 00:00 isAfter start 16:00 → " + e.isAfter(s)
                + " — R1 ложно отклонила бы бронь");
        System.out.println(b.duration().toMinutes() == 480 ? "ИТОГ: OK — 8 часов, бронь создана" : "ИТОГ: FAIL");
    }
}
