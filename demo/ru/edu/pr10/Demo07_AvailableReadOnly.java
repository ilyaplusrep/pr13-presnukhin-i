package ru.edu.pr10;

import java.time.LocalDateTime;

// Пункт 7. isAvailable("R1", 12:00, 13:00) → true, размер репозитория не изменился.
// Код: isAvailable вызывает только repo.findByRoom (чтение), save() в нём нет — это проверка, а не бронирование.
public class Demo07_AvailableReadOnly {
    public static void main(String[] args) {
        BookingRepository repo = new BookingRepository();
        repo.save(new Booking("B-01", "R1",
                LocalDateTime.parse("2026-10-01T10:00"), LocalDateTime.parse("2026-10-01T11:00")));
        BookingService service = new BookingService(repo);

        int before = repo.findAll().size();
        boolean result = service.isAvailable("R1",
                LocalDateTime.parse("2026-10-01T12:00"), LocalDateTime.parse("2026-10-01T13:00"));
        boolean again = service.isAvailable("R1",
                LocalDateTime.parse("2026-10-01T12:00"), LocalDateTime.parse("2026-10-01T13:00"));
        int after = repo.findAll().size();

        System.out.println("Пункт 7. isAvailable: только чтение");
        System.out.println("размер репозитория до:    " + before);
        System.out.println("isAvailable(\"R1\", 12:00, 13:00) = " + result + ", повторно = " + again);
        System.out.println("размер репозитория после: " + after);
        System.out.println(result && again && before == after
                ? "ИТОГ: OK — true, репозиторий не изменился (проверка ≠ бронирование)" : "ИТОГ: FAIL");
    }
}
