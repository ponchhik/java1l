package booking;

import booking.model.Booking;
import booking.model.PastBooking;
import booking.model.SingleBooking;
import booking.service.BookingService;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BookingServiceTest {
    private static final LocalDateTime START = LocalDateTime.of(2026, 10, 5, 10, 0);
    private static final LocalDateTime END = START.plusHours(1);

    private static Booking single(int id) {
        return new SingleBooking(id, "Альфа", "Иванов И.", START, END, "");
    }

    @Test
    void addRejectsReadOnlyBooking() {
        BookingService service = new BookingService();
        assertThrows(IllegalArgumentException.class,
                () -> service.add(new PastBooking(1, "Альфа", "Иванов И.", START, END)));
    }

    @Test
    void addRejectsDuplicateId() {
        BookingService service = new BookingService();
        service.add(single(1));
        assertThrows(IllegalArgumentException.class, () -> service.add(single(1)));
    }

    @Test
    void replaceRejectsReadOnlyBooking() {
        BookingService service = new BookingService();
        service.replaceAll(List.of(new PastBooking(1, "Альфа", "Иванов И.", START, END)));
        assertThrows(IllegalArgumentException.class, () -> service.replace(single(1)));
    }

    @Test
    void nextIdIsMaxPlusOne() {
        BookingService service = new BookingService();
        service.replaceAll(List.of(single(3), single(7)));
        assertEquals(8, service.nextId());
    }
}
