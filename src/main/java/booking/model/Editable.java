package booking.model;

import java.util.List;

//Кнопка «Изменить» в GUI доступна только для объектов, реализующих этот интерфейс
public interface Editable {
    // возвращает список ошибок; пустой список = данные корректны
    List<String> validate();
}
