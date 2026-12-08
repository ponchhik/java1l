package booking.gui;

import java.time.format.DateTimeFormatter;
import java.util.Locale;

// Форматы и подписи, общие для окон программы
final class UiFormats {
    static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    static final String DATE_TIME_EXAMPLE = "05.10.2026 10:00";
    static final Locale RU = Locale.forLanguageTag("ru");

    private UiFormats() { }
}
