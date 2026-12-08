package ru.edu.pr10;

import java.time.LocalDateTime;

// Пункт 8. book("B-01", "R1", 10:00, 11:00, now = 09:00) → Booking создан, репозиторий +1.
// Порядок в book: validateInterval (R1, R2, R5) → findConflict (R3, R4) → буфер → new Booking → repo.save.
public class Demo08_BookValid {
    public static void main(String[] args) {
        BookingRepository repo = new BookingRepository();
        BookingService service = new BookingService(repo);
        LocalDateTime now = LocalDateTime.parse("2026-10-01T09:00");

        int before = repo.findAll().size();
        Booking b = service.book("B-01", "R1",
                LocalDateTime.parse("2026-10-01T10:00"), LocalDateTime.parse("2026-10-01T11:00"), now);
        int after = repo.findAll().size();

        System.out.println("Пункт 8. book: корректное бронирование");
        System.out.println("now = " + now);
        System.out.println("результат: " + b);
        System.out.println("размер репозитория: " + before + " → " + after);
        System.out.println("findByRoom(\"R1\") = " + repo.findByRoom("R1"));
        System.out.println(b != null && after == before + 1 ? "ИТОГ: OK — Booking создан и сохранён" : "ИТОГ: FAIL");
    }
}
