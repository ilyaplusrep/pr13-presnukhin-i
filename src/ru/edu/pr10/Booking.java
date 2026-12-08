package ru.edu.pr10;

import java.time.Duration;
import java.time.LocalDateTime;

// Неизменяемое бронирование одной комнаты на интервал [start, end). Только данные, без бизнес-правил.
public record Booking(String id, String roomId, LocalDateTime start, LocalDateTime end) {

    public Duration duration() {
        return Duration.between(start, end);
    }
}
