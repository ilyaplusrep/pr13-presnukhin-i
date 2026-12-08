package ru.edu.pr10;

import java.time.LocalDateTime;

// Пункт 11. book 2020-01-01T10:00–11:00 при now = 2026-10-01T10:00 → «R5: booking cannot start in the past».
// Код: if (start.isBefore(now)) throw ...; now — параметр, а не LocalDateTime.now(): тест не зависит от часов.
public class Demo11_BookR5 {
    public static void main(String[] args) {
        LocalDateTime now = LocalDateTime.parse("2026-10-01T10:00");
        BookingService service = new BookingService(new BookingRepository());

        System.out.println("Пункт 11. book: правило R5, now = " + now);
        boolean rejected = false;
        try {
            service.book("X", "R1", LocalDateTime.parse("2020-01-01T10:00"), LocalDateTime.parse("2020-01-01T11:00"), now);
            System.out.println("  2020-01-01 10:00–11:00: создано — ОШИБКА");
        } catch (IllegalArgumentException e) {
            rejected = e.getMessage().equals("R5: booking cannot start in the past");
            System.out.println("  2020-01-01 10:00–11:00: " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
        Booking atNow = service.book("Y", "R1", now, now.plusHours(1), now);
        System.out.println("  start == now (10:00–11:00): создано " + atNow.id() + " — isBefore строгий, «сейчас» не прошлое");
        System.out.println(rejected ? "ИТОГ: OK — прошлое отклонено, now передан параметром" : "ИТОГ: FAIL");
    }
}
