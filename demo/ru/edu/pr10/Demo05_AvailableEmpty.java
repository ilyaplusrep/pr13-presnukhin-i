package ru.edu.pr10;

import java.time.LocalDateTime;

// Пункт 5. isAvailable("R1", 10:00, 11:00) на пустом репозитории → true.
// Код: isAvailable → findConflict → repo.findByRoom(room) даёт пустой список, цикл не выполняется ни разу.
public class Demo05_AvailableEmpty {
    public static void main(String[] args) {
        BookingRepository repo = new BookingRepository();
        BookingService service = new BookingService(repo);
        LocalDateTime start = LocalDateTime.parse("2026-10-01T10:00");
        LocalDateTime end = LocalDateTime.parse("2026-10-01T11:00");

        System.out.println("Пункт 5. isAvailable: свободная комната");
        System.out.println("repo.findByRoom(\"R1\") = " + repo.findByRoom("R1"));
        boolean result = service.isAvailable("R1", start, end);
        System.out.println("isAvailable(\"R1\", 10:00, 11:00) = " + result);
        System.out.println(result ? "ИТОГ: OK — true, нет ни одного бронирования, значит нет конфликтов" : "ИТОГ: FAIL");
    }
}
