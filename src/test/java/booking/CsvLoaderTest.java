package booking;

import booking.io.CsvFileException;
import booking.io.CsvLoadException;
import booking.io.CsvLoader;
import booking.io.LoadErrorCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;


class CsvLoaderTest {
    private static final String HEADER = "type;id;room;employee;start;end;extra";
    private static final String GOOD = "SINGLE;1;Альфа;Иванов И.;2026-10-05T10:00;2026-10-05T11:00;Планёрка";

    @TempDir
    Path dir;

    private CsvLoader.LoadResult load(String... rows) throws Exception {
        Path file = dir.resolve("test.csv");
        Files.write(file, (HEADER + "\n" + String.join("\n", rows) + "\n").getBytes(StandardCharsets.UTF_8));
        return new CsvLoader().load(file);
    }

    private LoadErrorCode codeOfSingleError(String badRow) throws Exception {
        List<CsvLoadException> errors = load(badRow).errors();
        assertEquals(1, errors.size());
        return errors.get(0).getCode();
    }

    @Test
    void loadsCorrectRow() throws Exception {
        assertEquals(1, load(GOOD).bookings().size());
    }

    @Test
    void wrongFieldCount() throws Exception {
        assertEquals(LoadErrorCode.WRONG_FIELD_COUNT,
                codeOfSingleError("SINGLE;2;Бета;Петрова А.;2026-10-05T11:00;2026-10-05T12:00"));
    }

    @Test
    void badNumber() throws Exception {
        assertEquals(LoadErrorCode.BAD_NUMBER,
                codeOfSingleError("SINGLE;abc;Бета;Петрова А.;2026-10-05T11:00;2026-10-05T12:00;x"));
    }

    @Test
    void badDateTime() throws Exception {
        assertEquals(LoadErrorCode.BAD_DATE_TIME,
                codeOfSingleError("SINGLE;3;Бета;Петрова А.;вчера;2026-10-05T12:00;x"));
    }

    @Test
    void unknownType() throws Exception {
        assertEquals(LoadErrorCode.UNKNOWN_TYPE,
                codeOfSingleError("WEEKLY;4;Бета;Петрова А.;2026-10-05T11:00;2026-10-05T12:00;"));
    }

    @Test
    void badDayOfWeek() throws Exception {
        assertEquals(LoadErrorCode.BAD_DAY_OF_WEEK,
                codeOfSingleError("RECURRING;5;Бета;Петрова А.;2026-10-05T11:00;2026-10-05T12:00;FUNDAY"));
    }

    @Test
    void endBeforeStartFailsValidation() throws Exception {
        assertEquals(LoadErrorCode.VALIDATION_FAILED,
                codeOfSingleError("SINGLE;6;Бета;Петрова А.;2026-10-05T12:00;2026-10-05T11:00;x"));
    }

    @Test
    void duplicateId() throws Exception {
        List<CsvLoadException> errors = load(GOOD, GOOD).errors();
        assertEquals(LoadErrorCode.DUPLICATE_ID, errors.get(0).getCode());
    }

    @Test
    void errorKnowsLineNumber() throws Exception {
        List<CsvLoadException> errors = load(GOOD, "SINGLE;abc;Б;П;2026-10-05T11:00;2026-10-05T12:00;x").errors();
        assertEquals(3, errors.get(0).getLineNo());
    }

    @Test
    void brokenRowDoesNotStopLoading() throws Exception {
        String other = "SINGLE;7;Гамма;Орлов К.;2026-10-06T10:00;2026-10-06T11:00;";
        assertEquals(2, load(GOOD, "мусор", other).bookings().size());
    }

    @Test
    void missingFileThrowsFileError() {
        CsvFileException ex = assertThrows(CsvFileException.class,
                () -> new CsvLoader().load(dir.resolve("missing.csv")));
        assertEquals(LoadErrorCode.FILE_READ_ERROR, ex.getCode());
    }
}
