package booking.io;

// Общие константы формата
final class CsvFormat {
    static final String DELIMITER = ";";
    static final String DAYS_DELIMITER = ",";
    static final String HEADER = "type;id;room;employee;start;end;extra";
    static final int FIELD_COUNT = 7;

    private CsvFormat() { }
}
