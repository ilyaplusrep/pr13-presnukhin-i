package ru.edu.pr10;

import java.io.Console;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.function.Supplier;

public class SelfCheck {
    static final String DATA_FILE = "data/sample.csv";
    static final LocalDateTime NOW = LocalDateTime.parse("2026-10-01T09:00");

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        runUnitChecks();
        System.out.println("Unit: " + passed + "/" + (passed + failed) + " passed");

        int passedBefore = passed;
        int failedBefore = failed;
        runDataChecks(Path.of(DATA_FILE));
        int dataPassed = passed - passedBefore;
        System.out.println("Data-driven: " + dataPassed + "/" + (dataPassed + failed - failedBefore) + " passed");

        if (args.length > 0 && (args[0].equals("-i") || args[0].equals("--interactive"))) {
            runInteractive();
        }
    }

    static LocalDateTime t(String hhmm) {
        return LocalDateTime.parse("2026-10-01T" + hhmm);
    }

    // ---------- Режим 1: 18 базовых unit-проверок + вариант 16 ----------

    private static void runUnitChecks() {
        BookingService plain = new BookingService(new BookingRepository());
        Booking a = new Booking("A", "R1", t("10:00"), t("11:00"));

        // 1–2: Booking
        check("1 Booking: record создан, duration() = 60 минут > 0",
                () -> a.duration().toMinutes() == 60 && !a.duration().isNegative(), () -> a.duration().toString());
        check("2 Booking: id(), roomId(), start(), end() возвращают переданные значения",
                () -> a.id().equals("A") && a.roomId().equals("R1") && a.start().equals(t("10:00")) && a.end().equals(t("11:00")),
                a::toString);

        // 3–6: overlaps (R3, R4)
        check("3 overlaps: 10:00–11:00 и 13:00–14:30 не пересекаются → false",
                () -> !plain.overlaps(a, t("13:00"), t("14:30")), () -> "true");
        check("4 overlaps: 10:00–11:00 и 10:30–11:30 частично → true",
                () -> plain.overlaps(a, t("10:30"), t("11:30")), () -> "false");
        check("5 overlaps: касание 10:00–11:00 и 11:00–12:00 → false (R4)",
                () -> !plain.overlaps(a, t("11:00"), t("12:00")), () -> "true");
        check("6 overlaps: 10:15–10:45 внутри 10:00–11:00 → true",
                () -> plain.overlaps(a, t("10:15"), t("10:45")), () -> "false");

        // 7–9: isAvailable
        check("7 isAvailable: комната без бронирований → true",
                () -> new BookingService(new BookingRepository()).isAvailable("R1", t("10:00"), t("11:00")), () -> "false");
        BookingRepository busyRepo = new BookingRepository();
        busyRepo.save(a);
        BookingService busy = new BookingService(busyRepo);
        check("8 isAvailable: 10:30–11:30 при занятом 10:00–11:00 → false",
                () -> !busy.isAvailable("R1", t("10:30"), t("11:30")), () -> "true");
        check("9 isAvailable: репозиторий не изменился (размер 1 до и после)", () -> {
            int before = busyRepo.findAll().size();
            busy.isAvailable("R1", t("12:00"), t("13:00"));
            busy.isAvailable("R1", t("10:30"), t("11:30"));
            return before == 1 && busyRepo.findAll().size() == 1;
        }, () -> "размер " + busyRepo.findAll().size());

        // 10–18: book
        check("10 book: корректное бронирование → Booking, сохранён в репозитории", () -> {
            BookingRepository repo = new BookingRepository();
            Booking b = new BookingService(repo).book("B-01", "R1", t("10:00"), t("11:00"), NOW);
            return b != null && repo.findByRoom("R1").equals(List.of(b));
        }, () -> "не сохранено");
        expectError("11 book: end <= start → IllegalArgumentException (R1)",
                () -> newService().book("X", "R1", t("14:00"), t("14:00"), NOW), "R1: end must be after start");
        expectError("12 book: длительность 14 минут → IllegalArgumentException (R2)",
                () -> newService().book("X", "R1", t("13:00"), t("13:14"), NOW), "R2: duration must be between 15 minutes and 8 hours");
        expectError("13 book: длительность 9 часов → IllegalArgumentException (R2)",
                () -> newService().book("X", "R1", t("13:00"), t("22:00"), NOW), "R2:");
        check("14 book: ровно 15 минут → успех (граница включена)",
                () -> newService().book("X", "R1", t("15:00"), t("15:15"), NOW) != null, () -> "null");
        check("15 book: ровно 8 часов → успех (граница включена)",
                () -> newService().book("X", "R1", t("09:00"), t("17:00"), NOW) != null, () -> "null");
        expectError("16 book: start в прошлом → IllegalArgumentException (R5)",
                () -> newService().book("X", "R1", t("08:00"), t("10:00"), NOW), "R5: booking cannot start in the past");
        expectError("17 book: конфликт с существующим → IllegalArgumentException (R3)",
                () -> serviceWith(a).book("X", "R1", t("10:30"), t("11:30"), NOW), "R3: room is not available (conflict with A)");
        // Вариант 16 меняет ожидание: касание не пересечение (R4), но зазор 0 < буфера 15 минут
        expectError("18 book: касание 11:00 (R4) → overlaps=false, но отказ по буферу 15 мин (вариант 16)",
                () -> serviceWith(a).book("X", "R1", t("11:00"), t("12:00"), NOW), "buffer 15 minutes to A");

        // Дополнительные
        check("доп: переход через полночь 16:00–00:00 → 480 минут, бронь создана", () -> {
            Booking b = newService().book("M", "R1", t("16:00"), LocalDateTime.parse("2026-10-02T00:00"), NOW);
            return b.duration().toMinutes() == 480;
        }, () -> "не 480");
        check("доп: пересечение через полночь 23:00–01:00 и 00:30–02:00 → true", () -> {
            Booking night = new Booking("N", "R1", LocalDateTime.parse("2026-10-01T23:00"), LocalDateTime.parse("2026-10-02T01:00"));
            return plain.overlaps(night, LocalDateTime.parse("2026-10-02T00:30"), LocalDateTime.parse("2026-10-02T02:00"));
        }, () -> "false");
        expectError("доп: 8 часов 30 секунд → отказ R2 (сравнение Duration, а не toMinutes)",
                () -> newService().book("X", "R1", t("09:00"), t("17:00:30"), NOW), "R2:");
        check("доп: start == now допустимо (R5 строгий isBefore)",
                () -> newService().book("X", "R1", NOW, NOW.plusHours(1), NOW) != null, () -> "null");
        check("доп: отказ не меняет репозиторий (save только после всех проверок)", () -> {
            BookingRepository repo = new BookingRepository();
            repo.save(a);
            try {
                new BookingService(repo).book("X", "R1", t("10:30"), t("11:30"), NOW);
            } catch (IllegalArgumentException ignored) {
                // ожидаемый отказ
            }
            return repo.findAll().size() == 1;
        }, () -> "размер изменился");

        // Вариант 16, часть А: буфер 15 минут
        expectError("А: 11:00–12:00 занято, 12:10–13:00 → отказ «R3: room is not available»",
                () -> serviceWith(new Booking("E", "R1", t("11:00"), t("12:00"))).book("X", "R1", t("12:10"), t("13:00"), NOW),
                "R3: room is not available");
        check("А: 11:00–12:00 занято, 12:15–13:00 (зазор ровно 15) → допустимо",
                () -> serviceWith(new Booking("E", "R1", t("11:00"), t("12:00"))).book("X", "R1", t("12:15"), t("13:00"), NOW) != null,
                () -> "null");
        expectError("А: буфер и перед существующей: 09:00–10:50 при занятом 11:00–12:00 → отказ",
                () -> serviceWith(new Booking("E", "R1", t("11:00"), t("12:00"))).book("X", "R1", t("09:00"), t("10:50"), NOW),
                "buffer 15 minutes");
        check("А: буфер только внутри комнаты: R2 12:00–13:00 при занятой R1 11:00–12:00 → допустимо",
                () -> serviceWith(new Booking("E", "R1", t("11:00"), t("12:00"))).book("X", "R2", t("12:00"), t("13:00"), NOW) != null,
                () -> "null");

        // Вариант 16, часть Б: addBookingsByRoom
        check("Б: пустой репозиторий → пустое отображение, не null", () -> {
            Map<String, Integer> m = newService().addBookingsByRoom();
            return m != null && m.isEmpty();
        }, () -> "null или не пусто");
        check("Б: R1×2, R2×1 → {R1=2, R2=1}", () -> {
            BookingService s = newService();
            s.book("1", "R1", t("10:00"), t("11:00"), NOW);
            s.book("2", "R1", t("13:00"), t("14:00"), NOW);
            s.book("3", "R2", t("10:00"), t("11:00"), NOW);
            return s.addBookingsByRoom().equals(Map.of("R1", 2, "R2", 1));
        }, () -> "другая сводка");
        check("Б: отказанная бронь в сводку не попадает, репозиторий не меняется", () -> {
            BookingRepository repo = new BookingRepository();
            repo.save(a);
            BookingService s = new BookingService(repo);
            try {
                s.book("X", "R1", t("10:30"), t("11:30"), NOW);
            } catch (IllegalArgumentException ignored) {
                // конфликт R3
            }
            Map<String, Integer> m = s.addBookingsByRoom();
            return m.equals(Map.of("R1", 1)) && repo.findAll().size() == 1;
        }, () -> "сводка или репозиторий изменились");
        check("Б: результат — новая структура, её изменение не трогает репозиторий", () -> {
            BookingService s = serviceWith(a);
            s.addBookingsByRoom().put("R9", 100);
            return s.addBookingsByRoom().equals(Map.of("R1", 1));
        }, () -> "сводка изменилась");
    }

    private static BookingService newService() {
        return new BookingService(new BookingRepository());
    }

    private static BookingService serviceWith(Booking existing) {
        BookingRepository repo = new BookingRepository();
        repo.save(existing);
        return new BookingService(repo);
    }

    // ---------- Режим 2: data-driven по sample.csv ----------

    static void runDataChecks(Path file) {
        BookingService service = new BookingService(new BookingRepository());
        List<BookingCsvLoader.LineResult> results;
        try {
            results = BookingCsvLoader.process(file, service, NOW);
        } catch (IOException e) {
            report("data: чтение " + file, false, e.getMessage());
            return;
        }
        int created = 0;
        for (BookingCsvLoader.LineResult r : results) {
            if (r.created()) {
                created++;
            }
            boolean ok = r.expected().isEmpty() || r.expected().equals(r.actual());
            report("data " + r, ok,
                    "ожидалось " + r.expected() + ", получено " + r.actual());
        }
        System.out.println("Итог " + file + ": создано " + created + ", отклонено " + (results.size() - created)
                + ", addBookingsByRoom = " + service.addBookingsByRoom());
    }

    // ---------- Режим 3: путь к CSV с клавиатуры (System.in) ----------

    private static void runInteractive() {
        // В окне консоли — её кодировка, при перенаправленном вводе — UTF-8
        Console console = System.console();
        Charset cs = console != null && console.isTerminal() ? console.charset() : StandardCharsets.UTF_8;
        Scanner scanner = new Scanner(System.in, cs);
        System.out.println();
        System.out.println("Интерактивный режим: тот же BookingService и тот же разбор, что в data-driven. now = " + NOW);
        while (true) {
            System.out.print("Введите путь к CSV-файлу (пусто или exit — выход): ");
            if (!scanner.hasNextLine()) {
                break;
            }
            String path = scanner.nextLine().strip();
            if (path.isEmpty() || path.equals("exit")) {
                break;
            }
            BookingService service = new BookingService(new BookingRepository());
            try {
                List<BookingCsvLoader.LineResult> results = BookingCsvLoader.process(Path.of(path), service, NOW);
                int created = 0;
                for (BookingCsvLoader.LineResult r : results) {
                    System.out.println("  " + r);
                    if (r.created()) {
                        created++;
                    }
                }
                System.out.println("  создано " + created + ", отклонено " + (results.size() - created)
                        + ", addBookingsByRoom = " + service.addBookingsByRoom());
            } catch (IOException e) {
                System.out.println("  Ошибка: " + e.getMessage());
            }
        }
    }

    // ---------- Помощники ----------

    private static void check(String name, Supplier<Boolean> condition, Supplier<String> actual) {
        try {
            boolean ok = condition.get();
            report(name, ok, ok ? "" : "получено " + actual.get());
        } catch (RuntimeException e) {
            report(name, false, "неожиданное исключение " + e);
        }
    }

    private static void expectError(String name, Runnable action, String expectedPart) {
        try {
            action.run();
            report(name, false, "ожидалось IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            boolean ok = e.getMessage() != null && e.getMessage().contains(expectedPart);
            report(name, ok, "ожидалось сообщение с \"" + expectedPart + "\", получено \"" + e.getMessage() + "\"");
        }
    }

    private static void report(String name, boolean ok, String reason) {
        if (ok) {
            passed++;
            System.out.println("PASS " + name);
        } else {
            failed++;
            System.out.println("FAIL " + name + ": " + reason);
        }
    }
}
