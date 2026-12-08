package ru.edu.pr10;

import java.time.Duration;
import java.time.LocalDateTime;

// Пункт 10. book 13:00–13:14 (14 мин) и 13:00–22:01 (9 ч 1 мин) → «R2: duration must be between 15 minutes and 8 hours».
// Границы включены: ровно 15 минут и ровно 8 часов допустимы. Сравнение — Duration.compareTo с MIN/MAX_DURATION.
public class Demo10_BookR2 {
    public static void main(String[] args) {
        LocalDateTime now = LocalDateTime.parse("2026-10-01T09:00");
        String[][] cases = {
                {"2026-10-01T13:00", "2026-10-01T13:14", "FAIL"},
                {"2026-10-01T13:00", "2026-10-01T22:01", "FAIL"},
                {"2026-10-01T15:00", "2026-10-01T15:15", "OK"},
                {"2026-10-01T16:00", "2026-10-02T00:00", "OK"},
        };
        System.out.println("Пункт 10. book: правило R2 (MIN = " + BookingService.MIN_DURATION
                + ", MAX = " + BookingService.MAX_DURATION + ")");
        int ok = 0;
        for (String[] c : cases) {
            LocalDateTime start = LocalDateTime.parse(c[0]);
            LocalDateTime end = LocalDateTime.parse(c[1]);
            long minutes = Duration.between(start, end).toMinutes();
            String actual;
            try {
                new BookingService(new BookingRepository()).book("X", "R1", start, end, now);
                actual = "OK";
                System.out.println("  " + c[0].substring(11) + "–" + c[1].substring(11) + " (" + minutes + " мин): создано");
            } catch (IllegalArgumentException e) {
                actual = "FAIL";
                System.out.println("  " + c[0].substring(11) + "–" + c[1].substring(11) + " (" + minutes + " мин): " + e.getMessage());
            }
            if (actual.equals(c[2])) {
                ok++;
            }
        }
        System.out.println(ok == cases.length ? "ИТОГ: OK — 14 мин и 9 ч 1 мин отклонены, 15 мин и 8 ч приняты" : "ИТОГ: FAIL");
    }
}
