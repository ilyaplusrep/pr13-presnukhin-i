package ru.edu.pr10;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

// Бизнес-правила бронирования R1–R5 и вариант 16 (буфер 15 минут, сводка по комнатам)
public class BookingService {
    static final Duration MIN_DURATION = Duration.ofMinutes(15);   // R2: нижняя граница, включена
    static final Duration MAX_DURATION = Duration.ofHours(8);      // R2: верхняя граница, включена
    static final Duration BUFFER = Duration.ofMinutes(15);         // вариант 16, часть А

    private final BookingRepository repo;
    private final Duration minDuration;
    private final Duration maxDuration;
    private final Duration buffer;

    public BookingService(BookingRepository r) {
        this(r, MIN_DURATION, MAX_DURATION, BUFFER);
    }

    // Для пробного изменения правил на защите (пункт 16) без правки констант
    BookingService(BookingRepository r, Duration minDuration, Duration maxDuration, Duration buffer) {
        this.repo = r;
        this.minDuration = minDuration;
        this.maxDuration = maxDuration;
        this.buffer = buffer;
    }

    // TODO 1: координатор — валидация (R1, R2, R5) → доступность (R3, R4) → буфер → создание и сохранение
    public Booking book(String id, String room, LocalDateTime start, LocalDateTime end, LocalDateTime now) {
        validateInterval(start, end, now);

        Booking conflict = findConflict(room, start, end);
        if (conflict != null) {
            throw new IllegalArgumentException("R3: room is not available (conflict with " + conflict.id() + ")");
        }
        Booking tooClose = findWithinBuffer(room, start, end);
        if (tooClose != null) {
            throw new IllegalArgumentException("R3: room is not available (buffer " + describe(buffer)
                    + " to " + tooClose.id() + ")");
        }

        Booking booking = new Booking(id, room, start, end);
        repo.save(booking);
        return booking;
    }

    // TODO 2: только чтение — findByRoom и overlaps, save() не вызывается
    public boolean isAvailable(String room, LocalDateTime start, LocalDateTime end) {
        return findConflict(room, start, end) == null;
    }

    // TODO 3: одна логическая формула, строгие неравенства → касание end == start не конфликт (R3, R4)
    boolean overlaps(Booking b, LocalDateTime start, LocalDateTime end) {
        return start.isBefore(b.end()) && b.start().isBefore(end);
    }

    // Вариант 16, часть Б: число бронирований каждой комнаты, новая структура, репозиторий не меняется
    public Map<String, Integer> addBookingsByRoom() {
        Map<String, Integer> result = new TreeMap<>();
        for (Booking b : repo.findAll()) {
            result.merge(b.roomId(), 1, Integer::sum);
        }
        return result;
    }

    private void validateInterval(LocalDateTime start, LocalDateTime end, LocalDateTime now) {
        if (start == null || end == null || now == null) {
            throw new IllegalArgumentException("start, end and now are required");
        }
        if (!end.isAfter(start)) {                                                     // R1
            throw new IllegalArgumentException("R1: end must be after start");
        }
        Duration duration = Duration.between(start, end);
        if (duration.compareTo(minDuration) < 0 || duration.compareTo(maxDuration) > 0) {   // R2
            throw new IllegalArgumentException("R2: duration must be between " + describe(minDuration)
                    + " and " + describe(maxDuration));
        }
        if (start.isBefore(now)) {                                                     // R5
            throw new IllegalArgumentException("R5: booking cannot start in the past");
        }
    }

    // Цикл по бронированиям комнаты, выход на первом пересечении
    private Booking findConflict(String room, LocalDateTime start, LocalDateTime end) {
        List<Booking> bookings = repo.findByRoom(room);
        for (Booking b : bookings) {
            if (overlaps(b, start, end)) {
                return b;
            }
        }
        return null;
    }

    // Часть А: та же формула R3, но новый интервал расширен на буфер в обе стороны
    private Booking findWithinBuffer(String room, LocalDateTime start, LocalDateTime end) {
        for (Booking b : repo.findByRoom(room)) {
            if (overlaps(b, start.minus(buffer), end.plus(buffer))) {
                return b;
            }
        }
        return null;
    }

    private static String describe(Duration d) {
        long minutes = d.toMinutes();
        return minutes % 60 == 0 && minutes > 0 ? (minutes / 60) + " hours" : minutes + " minutes";
    }
}
