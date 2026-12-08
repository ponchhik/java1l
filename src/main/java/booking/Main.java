package booking;

import booking.gui.BookingApp;
import javafx.application.Application;

public final class Main {
    private Main() { }

    public static void main(String[] args) {
        Application.launch(BookingApp.class, args);
    }
}
