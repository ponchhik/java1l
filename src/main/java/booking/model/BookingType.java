package booking.model;

//Поддерживаемые типы броней: единые коды для CSV и подписи в GUI
public enum BookingType {
    PAST("Прошедшая (только чтение)"),
    SINGLE("Обычная"),
    RECURRING("Регулярная");

    private final String title;

    BookingType(String title) {
        this.title = title;
    }

    public String title() {
        return title;
    }

    @Override
    public String toString() {
        return title;
    }
}
