package booking.model;

import java.time.LocalDateTime;


// Прошедшая бронь — «архивная» запись, только для чтения
public final class PastBooking extends Booking {

    public PastBooking(int id, String room, String employee, LocalDateTime start, LocalDateTime end) {
        super(id, room, employee, start, end);
    }

    private static UnsupportedOperationException readOnly() {
        return new UnsupportedOperationException("Прошедшая бронь доступна только для чтения");
    }

    @Override public void setRoom(String room) { throw readOnly(); }
    @Override public void setEmployee(String employee) { throw readOnly(); }
    @Override public void setStart(LocalDateTime start) { throw readOnly(); }
    @Override public void setEnd(LocalDateTime end) { throw readOnly(); }

    @Override public String csvType() { return BookingType.PAST.name(); }
    @Override public String typeTitle() { return BookingType.PAST.title(); }
    @Override public String extraCsv() { return ""; }
    @Override public String extraText() { return ""; }
}
