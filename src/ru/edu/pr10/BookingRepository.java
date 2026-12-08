package ru.edu.pr10;

import java.util.ArrayList;
import java.util.List;

// Хранилище бронирований. Наружу отдаются только неизменяемые копии списка.
public class BookingRepository {
    private final List<Booking> data = new ArrayList<>();

    public void save(Booking b) {
        data.add(b);
    }

    public List<Booking> findByRoom(String r) {
        return data.stream().filter(x -> x.roomId().equals(r)).toList();
    }

    // Добавлен для части Б варианта 16: сводке по комнатам нужны все бронирования, только чтение
    public List<Booking> findAll() {
        return List.copyOf(data);
    }
}
