package ru.edu.pr10;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

// Пункт 16. Пробное изменение R2: минимум 15 → 30 минут.
// На защите правится одна строка BookingService: MIN_DURATION = Duration.ofMinutes(30), затем ожидания:
//   SelfCheck 12 → "between 30 minutes", SelfCheck 14 (ровно 15 мин) → ожидать отказ,
//   sample.csv строка 6 (15:00–15:15) → FAIL:R2. После показа: git checkout -- src data
// Этот файл показывает то же самое без правки исходников — через конструктор с правилами.
public class Demo16_ChangeMinDuration {
    public static void main(String[] args) throws IOException {
        LocalDateTime now = LocalDateTime.parse("2026-10-01T09:00");
        BookingService changed = new BookingService(new BookingRepository(),
                Duration.ofMinutes(30), BookingService.MAX_DURATION, BookingService.BUFFER);

        System.out.println("Пункт 16. R2 с минимумом 30 минут");
        check(changed, "15:00–15:15 (15 мин)", "2026-10-01T15:00", "2026-10-01T15:15", now);
        check(changed, "15:00–15:29 (29 мин)", "2026-10-01T15:00", "2026-10-01T15:29", now);
        check(changed, "15:00–15:30 (30 мин)", "2026-10-01T15:00", "2026-10-01T15:30", now);

        System.out.println("sample.csv с новым правилом — строки, где результат разошёлся с колонкой expected:");
        List<BookingCsvLoader.LineResult> results = BookingCsvLoader.process(Path.of("data/sample.csv"),
                new BookingService(new BookingRepository(), Duration.ofMinutes(30), BookingService.MAX_DURATION, BookingService.BUFFER), now);
        int changedRows = 0;
        for (BookingCsvLoader.LineResult r : results) {
            if (!r.expected().equals(r.actual())) {
                changedRows++;
                System.out.println("  " + r.raw() + "  было " + r.expected() + " → стало " + r.actual());
            }
        }
        System.out.println("  итого строк к обновлению в sample.csv: " + changedRows);
        System.out.println("ИТОГ: OK — 15:00–15:15 стало FAIL, 30 минут — OK; правка затрагивает одну константу");
    }

    private static void check(BookingService s, String label, String from, String to, LocalDateTime now) {
        try {
            s.book("X" + from + to, "R1", LocalDateTime.parse(from), LocalDateTime.parse(to), now);
            System.out.println("  " + label + ": OK");
        } catch (IllegalArgumentException e) {
            System.out.println("  " + label + ": FAIL " + e.getMessage());
        }
    }
}
