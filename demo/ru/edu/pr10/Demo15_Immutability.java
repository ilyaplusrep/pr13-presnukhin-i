package ru.edu.pr10;

import java.time.LocalDateTime;

// Пункт 15. start.plusMinutes(15) для 10:00–11:00 → новый объект 10:15, исходный start остался 10:00.
// Неизменяемость: вычисления в проверках (в том числе start.minus(buffer) в части А) не портят данные брони.
public class Demo15_Immutability {
    public static void main(String[] args) {
        Booking b = new Booking("B-01", "R1",
                LocalDateTime.parse("2026-10-01T10:00"), LocalDateTime.parse("2026-10-01T11:00"));
        LocalDateTime start = b.start();
        LocalDateTime later = start.plusMinutes(15);

        System.out.println("Пункт 15. LocalDateTime неизменяем");
        System.out.println("start                  = " + start);
        System.out.println("start.plusMinutes(15)  = " + later);
        System.out.println("start после вызова     = " + start);
        System.out.println("b.start()              = " + b.start());
        System.out.println("тот же объект? start == later → " + (start == later));
        boolean ok = start.equals(LocalDateTime.parse("2026-10-01T10:00")) && later.getMinute() == 15 && start != later;
        System.out.println(ok ? "ИТОГ: OK — plusMinutes вернул новый объект, исходный не изменился" : "ИТОГ: FAIL");
    }
}
