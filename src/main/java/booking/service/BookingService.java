package booking.service;

import booking.model.Booking;
import booking.model.Editable;

import java.util.ArrayList;
import java.util.List;

// Хранение броней и правила их изменения
public final class BookingService {
    private final List<Booking> bookings = new ArrayList<>();

    public List<Booking> getAll() {
        return List.copyOf(bookings);
    }

    public void replaceAll(List<Booking> imported) {
        bookings.clear();
        bookings.addAll(imported);
    }

    public int nextId() {
        return bookings.stream().mapToInt(Booking::getId).max().orElse(0) + 1;
    }

    public void add(Booking booking) {
        requireEditableAndValid(booking);
        if (indexOf(booking.getId()) >= 0) {
            throw new IllegalArgumentException("ID уже занят: " + booking.getId());
        }
        bookings.add(booking);
    }

    public void replace(Booking booking) {
        requireEditableAndValid(booking);
        int index = indexOf(booking.getId());
        if (index < 0) {
            throw new IllegalArgumentException("Бронь не найдена: " + booking.getId());
        }
        if (!(bookings.get(index) instanceof Editable)) {
            throw new IllegalArgumentException("Прошедшую бронь нельзя редактировать");
        }
        bookings.set(index, booking);
    }

    private static void requireEditableAndValid(Booking booking) {
        if (!(booking instanceof Editable editable)) {
            throw new IllegalArgumentException("Добавлять и изменять можно только редактируемые брони");
        }
        List<String> errors = editable.validate();
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException(String.join("; ", errors));
        }
    }

    private int indexOf(int id) {
        for (int i = 0; i < bookings.size(); i++) {
            if (bookings.get(i).getId() == id) return i;
        }
        return -1;
    }
}
