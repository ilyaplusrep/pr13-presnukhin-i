package ru.edu.pr10;

import java.time.LocalDateTime;
import java.util.Map;

// Пункт 20. Вариант 16.
// Часть А: BUFFER = 15 минут. В book после проверки пересечения (findConflict, R3) идёт findWithinBuffer —
//   та же overlaps, но к новому интервалу [start − 15 мин, end + 15 мин). Отказ: «R3: room is not available».
// Часть Б: public Map<String, Integer> addBookingsByRoom() — число броней каждой комнаты, только чтение repo.findAll().
public class Demo20_Variant16 {
    public static void main(String[] args) {
        LocalDateTime now = LocalDateTime.parse("2026-10-01T09:00");
        BookingRepository repo = new BookingRepository();
        BookingService service = new BookingService(repo);

        System.out.println("Пункт 20. Вариант 16, часть А: буфер " + BookingService.BUFFER);
        service.book("E-1", "R1", at("11:00"), at("12:00"), now);
        System.out.println("  занято: R1 11:00–12:00");
        int ok = 0;
        ok += attempt(service, "12:05", "13:00", now, false);
        ok += attempt(service, "12:10", "13:00", now, false);
        ok += attempt(service, "12:15", "13:00", now, true);
        ok += attempt(service, "09:00", "10:50", now, false);
        ok += attempt(service, "09:00", "10:45", now, true);

        System.out.println("Часть Б: addBookingsByRoom()");
        System.out.println("  пустой сервис: " + new BookingService(new BookingRepository()).addBookingsByRoom());
        service.book("E-2", "R2", at("10:00"), at("11:00"), now);
        int before = repo.findAll().size();
        Map<String, Integer> byRoom = service.addBookingsByRoom();
        System.out.println("  после броней: " + byRoom + ", размер репозитория до/после вызова: " + before + "/" + repo.findAll().size());
        boolean partB = byRoom.equals(Map.of("R1", 3, "R2", 1)) && before == repo.findAll().size();
        System.out.println(ok == 5 && partB ? "ИТОГ: OK — буфер работает в обе стороны, сводка верная" : "ИТОГ: FAIL");
    }

    private static LocalDateTime at(String hhmm) {
        return LocalDateTime.parse("2026-10-01T" + hhmm);
    }

    private static int attempt(BookingService s, String from, String to, LocalDateTime now, boolean expectOk) {
        boolean created;
        String info;
        try {
            Booking b = s.book("N-" + from, "R1", at(from), at(to), now);
            created = true;
            info = "создано " + b.id();
        } catch (IllegalArgumentException e) {
            created = false;
            info = e.getMessage();
        }
        System.out.println("  " + from + "–" + to + ": " + info + (created == expectOk ? "" : "  ← НЕОЖИДАННО"));
        return created == expectOk ? 1 : 0;
    }
}
