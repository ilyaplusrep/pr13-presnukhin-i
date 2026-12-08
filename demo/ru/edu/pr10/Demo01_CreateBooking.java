package ru.edu.pr10;

import java.time.LocalDateTime;

// Пункт 1. Создание Booking: «B-01», «R1», 2026-10-01T10:00 – 11:00 → R1, 10:00–11:00, 60 минут.
// Код: Booking.java — record (поля id, roomId, start, end), duration() = Duration.between(start, end).
public class Demo01_CreateBooking {
    public static void main(String[] args) {
        Booking b = new Booking("B-01", "R1",
                LocalDateTime.parse("2026-10-01T10:00"), LocalDateTime.parse("2026-10-01T11:00"));

        System.out.println("Пункт 1. Создание Booking");
        System.out.println("toString(): " + b);
        System.out.println("id()       = " + b.id());
        System.out.println("roomId()   = " + b.roomId());
        System.out.println("start()    = " + b.start());
        System.out.println("end()      = " + b.end());
        System.out.println("duration() = " + b.duration() + " = " + b.duration().toMinutes() + " минут");

        boolean ok = b.roomId().equals("R1") && b.duration().toMinutes() == 60;
        System.out.println(ok ? "ИТОГ: OK — комната R1, интервал 10:00–11:00, 60 минут" : "ИТОГ: FAIL");
    }
}
