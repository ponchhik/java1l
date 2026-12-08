package booking;

import booking.io.CsvFileException;
import booking.io.CsvLoader;
import booking.io.CsvSaver;
import booking.model.Booking;
import booking.model.PastBooking;
import booking.model.RecurringBooking;
import booking.model.SingleBooking;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CsvSaverTest {
    private static final LocalDateTime START = LocalDateTime.of(2026, 10, 5, 10, 0);
    private static final LocalDateTime END = START.plusHours(1);

    @TempDir
    Path dir;

    private List<Booking> saveAndLoad() throws IOException, CsvFileException {
        List<Booking> original = List.of(
                new PastBooking(1, "Альфа", "Иванов И.", START.minusYears(1), END.minusYears(1)),
                new SingleBooking(2, "Бета", "Петрова А.", START, END, "Планёрка"),
                new RecurringBooking(3, "Гамма", "Орлов К.", START, END, Set.of(DayOfWeek.MONDAY)));
        Path file = dir.resolve("out.csv");
        new CsvSaver().save(file, original);
        return new CsvLoader().load(file).bookings();
    }

    @Test
    void savedFileLoadsBackWithSameCount() throws IOException, CsvFileException {
        assertEquals(3, saveAndLoad().size());
    }

    @Test
    void savedFileKeepsTypes() throws IOException, CsvFileException {
        List<String> types = saveAndLoad().stream().map(Booking::csvType).toList();
        assertEquals(List.of("PAST", "SINGLE", "RECURRING"), types);
    }
}
