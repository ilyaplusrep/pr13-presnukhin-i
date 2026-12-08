package ru.edu.pr10;

import java.io.Console;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

// Пункт 18. Интерактивный режим: путь к CSV вводится с клавиатуры (Scanner(System.in).nextLine()).
// Разбор и правила те же — BookingCsvLoader.process + BookingService, поэтому результат совпадает с data-driven.
public class Demo18_Interactive {
    public static void main(String[] args) {
        Console console = System.console();
        Charset cs = console != null && console.isTerminal() ? console.charset() : StandardCharsets.UTF_8;
        Scanner scanner = new Scanner(System.in, cs);
        LocalDateTime now = LocalDateTime.parse("2026-10-01T09:00");

        System.out.println("Пункт 18. Интерактивный режим");
        while (true) {
            System.out.print("Введите путь к CSV-файлу (например data/sample.csv; пусто — выход): ");
            if (!scanner.hasNextLine()) {
                return;
            }
            String path = scanner.nextLine().strip();
            if (path.isEmpty()) {
                return;
            }
            BookingService service = new BookingService(new BookingRepository());
            try {
                List<BookingCsvLoader.LineResult> results = BookingCsvLoader.process(Path.of(path), service, now);
                int created = 0;
                for (BookingCsvLoader.LineResult r : results) {
                    System.out.println("  " + r);
                    created += r.created() ? 1 : 0;
                }
                System.out.println("  создано " + created + ", отклонено " + (results.size() - created)
                        + ", addBookingsByRoom = " + service.addBookingsByRoom());
                System.out.println("ИТОГ: OK — файл обработан тем же сервисом, что и в data-driven");
            } catch (IOException e) {
                System.out.println("  Ошибка: " + e.getMessage() + " — попробуйте другой путь");
            }
        }
    }
}
