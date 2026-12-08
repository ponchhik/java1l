package booking;

import booking.model.Booking;
import booking.model.Editable;
import booking.model.PastBooking;
import booking.model.RecurringBooking;
import booking.model.SingleBooking;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookingModelTest {
    private static final LocalDateTime START = LocalDateTime.of(2026, 10, 5, 10, 0);
    private static final LocalDateTime END = START.plusHours(1);

    @Test
    void pastBookingIsNotEditable() {
        Booking past = new PastBooking(1, "Альфа", "Иванов И.", START, END);
        assertFalse(past instanceof Editable);
    }

    @Test
    void pastBookingRejectsChanges() {
        PastBooking past = new PastBooking(1, "Альфа", "Иванов И.", START, END);
        assertThrows(UnsupportedOperationException.class, () -> past.setRoom("Бета"));
    }

    @Test
    void singleBookingIsEditable() {
        assertInstanceOf(Editable.class, new SingleBooking(2, "Альфа", "Иванов И.", START, END, ""));
    }

    @Test
    void singleBookingWithoutRoomIsInvalid() {
        SingleBooking booking = new SingleBooking(2, " ", "Иванов И.", START, END, "");
        assertFalse(booking.validate().isEmpty());
    }

    @Test
    void recurringBookingWithoutDaysIsInvalid() {
        RecurringBooking booking = new RecurringBooking(3, "Альфа", "Иванов И.", START, END, Set.of());
        assertFalse(booking.validate().isEmpty());
    }

    @Test
    void correctRecurringBookingIsValid() {
        RecurringBooking booking = new RecurringBooking(3, "Альфа", "Иванов И.", START, END, Set.of(DayOfWeek.MONDAY));
        assertTrue(booking.validate().isEmpty());
    }
}
