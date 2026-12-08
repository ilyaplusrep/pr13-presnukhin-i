package ru.edu.pr10;

import java.time.LocalDateTime;

// Пункт 9. book с 14:00–14:00 и 14:00–13:00 → IllegalArgumentException «R1: end must be after start».
// Код: validateInterval — if (!end.isAfter(start)) throw ... Строгое isAfter отсекает и равенство, и обратный порядок.
public class Demo09_BookR1 {
    public static void main(String[] args) {
        LocalDateTime now = LocalDateTime.parse("2026-10-01T09:00");
        String[][] cases = {
                {"2026-10-01T14:00", "2026-10-01T14:00", "end == start"},
                {"2026-10-01T14:00", "2026-10-01T13:00", "end < start"},
        };
        System.out.println("Пункт 9. book: правило R1");
        int ok = 0;
        for (String[] c : cases) {
            BookingRepository repo = new BookingRepository();
            try {
                new BookingService(repo).book("X", "R1", LocalDateTime.parse(c[0]), LocalDateTime.parse(c[1]), now);
                System.out.println("  " + c[2] + ": бронь создана — ОШИБКА");
            } catch (IllegalArgumentException e) {
                System.out.println("  " + c[2] + " (" + c[0].substring(11) + "–" + c[1].substring(11) + "): "
                        + e.getClass().getSimpleName() + ": " + e.getMessage() + ", в репозитории " + repo.findAll().size());
                if (e.getMessage().equals("R1: end must be after start")) {
                    ok++;
                }
            }
        }
        System.out.println(ok == 2 ? "ИТОГ: OK — оба отклонены по R1" : "ИТОГ: FAIL");
    }
}
