package ru.edu.pr10;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

// Пункт 17. Data-driven: чтение data/sample.csv через BookingCsvLoader.process.
// Разбор: пропуск заголовка (цикл с i = 1), split(";", -1), LocalDateTime.parse, catch DateTimeParseException.
// Базовые 10 строк методички: 5 OK / 5 FAIL без буфера; в варианте 16 касание 11:00 отклоняется → 4 OK / 6 FAIL.
public class Demo17_DataDriven {
    public static void main(String[] args) throws IOException {
        LocalDateTime now = LocalDateTime.parse("2026-10-01T09:00");
        BookingService service = new BookingService(new BookingRepository());
        List<BookingCsvLoader.LineResult> results = BookingCsvLoader.process(Path.of("data/sample.csv"), service, now);

        System.out.println("Пункт 17. Data-driven режим, now = " + now);
        int created = 0;
        int matched = 0;
        for (BookingCsvLoader.LineResult r : results) {
            System.out.println("  " + r + "   [expected " + r.expected() + "]");
            created += r.created() ? 1 : 0;
            matched += r.expected().equals(r.actual()) ? 1 : 0;
        }
        System.out.println("создано " + created + ", отклонено " + (results.size() - created)
                + ", совпало с expected " + matched + "/" + results.size());
        System.out.println("addBookingsByRoom = " + service.addBookingsByRoom());
        System.out.println(matched == results.size() ? "ИТОГ: OK — все строки дали ожидаемый результат" : "ИТОГ: FAIL");
    }
}
