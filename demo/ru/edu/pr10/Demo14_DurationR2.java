package ru.edu.pr10;

import java.time.Duration;
import java.time.LocalDateTime;

// Пункт 14. Проверка R2 через Duration: 09:00–09:30 комнаты R2 (30 мин) проходит, 13:00–13:14 — нет.
// Границы 15 и 480 минут = MIN_DURATION и MAX_DURATION. В коде сравниваются сами Duration (compareTo),
// потому что toMinutes() отбрасывает секунды: 8 ч 30 с дало бы 480 и прошло бы проверку.
public class Demo14_DurationR2 {
    public static void main(String[] args) {
        LocalDateTime now = LocalDateTime.parse("2026-10-01T09:00");
        System.out.println("Пункт 14. Duration и R2: допустимо от " + BookingService.MIN_DURATION.toMinutes()
                + " до " + BookingService.MAX_DURATION.toMinutes() + " минут включительно");

        String[][] cases = {
                {"R2", "2026-10-01T09:00", "2026-10-01T09:30", "OK"},
                {"R1", "2026-10-01T13:00", "2026-10-01T13:14", "FAIL"},
                {"R1", "2026-10-01T09:00", "2026-10-01T17:00:30", "FAIL"},
        };
        int ok = 0;
        for (String[] c : cases) {
            LocalDateTime start = LocalDateTime.parse(c[1]);
            LocalDateTime end = LocalDateTime.parse(c[2]);
            Duration d = Duration.between(start, end);
            boolean inRange = d.compareTo(BookingService.MIN_DURATION) >= 0 && d.compareTo(BookingService.MAX_DURATION) <= 0;
            String actual;
            try {
                new BookingService(new BookingRepository()).book("X", c[0], start, end, now);
                actual = "OK";
            } catch (IllegalArgumentException e) {
                actual = "FAIL";
            }
            System.out.println("  " + c[0] + " " + c[1].substring(11) + "–" + c[2].substring(11) + ": " + d
                    + ", toMinutes() = " + d.toMinutes() + ", compareTo в диапазоне = " + inRange + " → " + actual);
            if (actual.equals(c[3])) {
                ok++;
            }
        }
        System.out.println(ok == cases.length ? "ИТОГ: OK — 30 мин проходит, 14 мин и 8 ч 30 с отклонены" : "ИТОГ: FAIL");
    }
}
