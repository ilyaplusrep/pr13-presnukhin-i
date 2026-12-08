package ru.edu.pr10;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

// Общий разбор CSV для data-driven и интерактивного режимов. Правил здесь нет — их проверяет BookingService.
public final class BookingCsvLoader {

    // Результат одной строки: booking != null — создано (OK), иначе error с причиной (FAIL)
    public record LineResult(int lineNumber, String raw, String expected, Booking booking, String error) {
        public boolean created() {
            return booking != null;
        }

        // OK или FAIL:<правило>; правило берётся из начала сообщения «R1: ...», ошибки разбора — FORMAT
        public String actual() {
            if (created()) {
                return "OK";
            }
            return error.matches("R\\d:.*") ? "FAIL:" + error.substring(0, 2) : "FAIL:FORMAT";
        }

        @Override
        public String toString() {
            return "строка " + lineNumber + ": " + (created()
                    ? "OK " + booking.id() + " " + booking.roomId() + " " + booking.start() + " – " + booking.end()
                    : "FAIL " + error);
        }
    }

    private BookingCsvLoader() {
    }

    // Формат room;start;end, необязательная 4-я колонка expected. Строки «#...» — комментарии.
    public static List<LineResult> process(Path file, BookingService service, LocalDateTime now) throws IOException {
        if (!Files.isRegularFile(file)) {
            throw new IOException("файл не найден: " + file);
        }
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        List<LineResult> results = new ArrayList<>();
        int counter = 0;
        for (int i = 1; i < lines.size(); i++) {          // строка 0 — заголовок room;start;end
            String row = stripComment(lines.get(i));
            if (lines.get(i).strip().startsWith("#")) {
                continue;
            }
            int lineNumber = i + 1;
            String[] fields = row.split(";", -1);
            String expected = fields.length == 4 ? fields[3].strip() : "";
            if (row.isBlank() || (fields.length != 3 && fields.length != 4)) {
                results.add(new LineResult(lineNumber, row, expected, null,
                        "неверный формат: ожидается room;start;end, полей " + (row.isBlank() ? 0 : fields.length)));
                continue;
            }
            counter++;
            String id = String.format("B-%02d", counter);
            try {
                String room = fields[0].strip();
                if (room.isEmpty()) {
                    throw new IllegalArgumentException("пустой идентификатор комнаты");
                }
                LocalDateTime start = LocalDateTime.parse(fields[1].strip());
                LocalDateTime end = LocalDateTime.parse(fields[2].strip());
                Booking booking = service.book(id, room, start, end, now);
                results.add(new LineResult(lineNumber, row, expected, booking, null));
            } catch (DateTimeParseException e) {
                results.add(new LineResult(lineNumber, row, expected, null,
                        "некорректная дата \"" + e.getParsedString() + "\""));
            } catch (IllegalArgumentException e) {
                results.add(new LineResult(lineNumber, row, expected, null, e.getMessage()));
            }
        }
        return results;
    }

    private static String stripComment(String line) {
        int hash = line.indexOf('#');
        return (hash >= 0 ? line.substring(0, hash) : line).strip();
    }
}
