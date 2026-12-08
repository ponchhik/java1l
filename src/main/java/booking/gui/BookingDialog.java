package booking.gui;

import booking.model.Booking;
import booking.model.BookingType;
import booking.model.Editable;
import booking.model.RecurringBooking;
import booking.model.SingleBooking;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Диалог добавления и изменения брони
final class BookingDialog extends Dialog<Booking> {
    private static final String ERROR_STYLE = "-fx-text-fill: red;";

    private final int id;
    private final ChoiceBox<BookingType> typeBox = new ChoiceBox<>(
            FXCollections.observableArrayList(BookingType.SINGLE, BookingType.RECURRING));
    private final TextField roomField = new TextField();
    private final TextField employeeField = new TextField();
    private final TextField startField = new TextField();
    private final TextField endField = new TextField();
    private final TextField commentField = new TextField();
    private final Map<DayOfWeek, CheckBox> dayBoxes = new EnumMap<>(DayOfWeek.class);
    private final Label errorLabel = new Label();

    private Booking built;

    // existing == null — добавление новой брони, иначе изменение существующей
    BookingDialog(Window owner, Booking existing, int id) {
        this.id = id;
        initOwner(owner);
        setTitle(existing == null ? "Добавить бронь" : "Изменить бронь #" + id);

        startField.setPromptText(UiFormats.DATE_TIME_EXAMPLE);
        endField.setPromptText(UiFormats.DATE_TIME_EXAMPLE);
        typeBox.setValue(BookingType.SINGLE);
        for (DayOfWeek day : DayOfWeek.values()) {
            dayBoxes.put(day, new CheckBox(day.getDisplayName(TextStyle.SHORT, UiFormats.RU)));
        }
        if (existing != null) {
            fillFrom(existing);
        }

        errorLabel.setStyle(ERROR_STYLE);
        errorLabel.setWrapText(true);

        getDialogPane().setContent(new VBox(10, buildForm(), errorLabel));
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        Button okButton = (Button) getDialogPane().lookupButton(ButtonType.OK);
        okButton.addEventFilter(ActionEvent.ACTION, event -> {
            if (!tryBuild()) event.consume();
        });
        // если нажали ок-создается объект
        setResultConverter(button -> button == ButtonType.OK ? built : null);
    }

    private GridPane buildForm() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.setPadding(new Insets(10));

        FlowPane days = new FlowPane(8, 4);
        days.getChildren().addAll(dayBoxes.values());
        Label commentLabel = new Label("Комментарий:");
        Label daysLabel = new Label("Дни недели:");

        grid.addRow(0, new Label("Тип:"), typeBox);
        grid.addRow(1, new Label("Комната:"), roomField);
        grid.addRow(2, new Label("Сотрудник:"), employeeField);
        grid.addRow(3, new Label("Начало:"), startField);
        grid.addRow(4, new Label("Конец:"), endField);
        grid.addRow(5, commentLabel, commentField);
        grid.addRow(6, daysLabel, days);

        // Поле «Комментарий» — только у обычной брони, «Дни недели» — только у регулярной
        showWhen(typeBox.valueProperty().isEqualTo(BookingType.SINGLE), commentLabel, commentField);
        showWhen(typeBox.valueProperty().isEqualTo(BookingType.RECURRING), daysLabel, days);
        return grid;
    }

    //показываем узлы в зависимости от условия
    private static void showWhen(javafx.beans.binding.BooleanBinding condition, Node... nodes) {
        for (Node node : nodes) {
            node.visibleProperty().bind(condition);
            node.managedProperty().bind(condition);
        }
    }

    //заполнение из существующей брони
    private void fillFrom(Booking b) {
        typeBox.setDisable(true);
        roomField.setText(b.getRoom());
        employeeField.setText(b.getEmployee());
        startField.setText(b.getStart().format(UiFormats.DATE_TIME));
        endField.setText(b.getEnd().format(UiFormats.DATE_TIME));
        if (b instanceof SingleBooking single) {
            typeBox.setValue(BookingType.SINGLE);
            commentField.setText(single.getComment());
        } else if (b instanceof RecurringBooking recurring) {
            typeBox.setValue(BookingType.RECURRING);
            recurring.getDays().forEach(day -> dayBoxes.get(day).setSelected(true));
        }
    }

    // Собирает бронь из полей и проверяет её через Editable.validate()
    private boolean tryBuild() {
        Booking candidate;
        try {
            candidate = buildFromFields();
        } catch (DateTimeParseException ex) {
            errorLabel.setText("Неверный формат даты/времени. Пример: " + UiFormats.DATE_TIME_EXAMPLE);
            return false;
        }
        List<String> problems = candidate instanceof Editable e ? e.validate() : candidate.validateCommon();
        if (!problems.isEmpty()) {
            errorLabel.setText(String.join("\n", problems));
            return false;
        }
        built = candidate;
        return true;
    }

        //сборка объекта из полей
    private Booking buildFromFields() {
        String room = roomField.getText().trim();
        String employee = employeeField.getText().trim();
        LocalDateTime start = LocalDateTime.parse(startField.getText().trim(), UiFormats.DATE_TIME);
        LocalDateTime end = LocalDateTime.parse(endField.getText().trim(), UiFormats.DATE_TIME);

        if (typeBox.getValue() == BookingType.RECURRING) {
            return new RecurringBooking(id, room, employee, start, end, selectedDays());
        }
        return new SingleBooking(id, room, employee, start, end, commentField.getText().trim());
    }

    private Set<DayOfWeek> selectedDays() {
        Set<DayOfWeek> days = EnumSet.noneOf(DayOfWeek.class);
        dayBoxes.forEach((day, box) -> {
            if (box.isSelected()) days.add(day);
        });
        return days;
    }
}
