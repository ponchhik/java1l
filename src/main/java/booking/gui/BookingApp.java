package booking.gui;

import booking.io.CsvLoadException;
import booking.io.CsvLoader;
import booking.io.CsvSaver;
import booking.model.Booking;
import booking.model.Editable;
import booking.service.BookingService;
import javafx.application.Application;
import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.SelectionMode;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

// Главное окно: таблица броней и кнопки «Загрузить», «Сохранить», «Добавить», «Изменить»
public final class BookingApp extends Application {
    private static final String CSV_DESCRIPTION = "CSV-файлы";
    private static final String CSV_MASK = "*.csv";

    private final BookingService service = new BookingService();
    private final CsvLoader loader = new CsvLoader();
    private final CsvSaver saver = new CsvSaver();

    private final ObservableList<Booking> items = FXCollections.observableArrayList();
    private final TableView<Booking> table = new TableView<>(items);
    //идет ли фоновая операция
    private final BooleanProperty busy = new SimpleBooleanProperty(false);

    //окно
    private Stage stage;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;

        table.getSelectionModel().setSelectionMode(SelectionMode.SINGLE);
        table.getColumns().add(column("ID", 60, b -> String.valueOf(b.getId())));
        table.getColumns().add(column("Тип", 170, Booking::typeTitle));
        table.getColumns().add(column("Комната", 110, Booking::getRoom));
        table.getColumns().add(column("Сотрудник", 150, Booking::getEmployee));
        table.getColumns().add(column("Начало", 130, b -> b.getStart().format(UiFormats.DATE_TIME)));
        table.getColumns().add(column("Конец", 130, b -> b.getEnd().format(UiFormats.DATE_TIME)));
        table.getColumns().add(column("Дополнительно", 220, Booking::extraText));

        Button loadButton = new Button("Загрузить из CSV");
        Button saveButton = new Button("Сохранить в CSV");
        Button addButton = new Button("Добавить");
        Button editButton = new Button("Изменить");

        loadButton.setOnAction(e -> onLoad());
        saveButton.setOnAction(e -> onSave());
        addButton.setOnAction(e -> onAdd());
        editButton.setOnAction(e -> onEdit());

        loadButton.disableProperty().bind(busy);
        saveButton.disableProperty().bind(busy);
        addButton.disableProperty().bind(busy);
        // «Изменить» доступна только если выбрана строка, чей объект реализует Editable
        editButton.disableProperty().bind(Bindings.createBooleanBinding(
                () -> busy.get() || !(table.getSelectionModel().getSelectedItem() instanceof Editable),
                busy, table.getSelectionModel().selectedItemProperty()));

        HBox buttons = new HBox(8, loadButton, saveButton, addButton, editButton);
        buttons.setPadding(new Insets(8));

        BorderPane root = new BorderPane();
        root.setTop(buttons);
        root.setCenter(table);

        primaryStage.setTitle("Бронирование переговорных");
        primaryStage.setScene(new Scene(root, 1000, 450));
        primaryStage.show();
    }
    //колонки
    private static TableColumn<Booking, String> column(String title, double width, Function<Booking, String> value) {
        TableColumn<Booking, String> c = new TableColumn<>(title);
        c.setPrefWidth(width);
        c.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value.apply(cell.getValue())));
        return c;
    }

    // Загрузка и сохранение
    private void onLoad() {
        File file = csvChooser("Загрузить из CSV").showOpenDialog(stage);
        if (file == null) return;
        Path path = file.toPath();

        Task<CsvLoader.LoadResult> task = new Task<>() {
            @Override
            protected CsvLoader.LoadResult call() throws CsvLoadException {
                return loader.load(path);
            }
        };
        runInBackground(task, this::onLoaded, this::showLoadFailure);
    }

    private void onLoaded(CsvLoader.LoadResult result) {
        service.replaceAll(result.bookings());
        refresh();
        if (result.errors().isEmpty()) {
            showInfo("Загрузка завершена", "Загружено записей: " + result.bookings().size());
        } else {
            new LoadErrorsDialog(stage, result.bookings().size(), result.errors()).showAndWait();
        }
    }

    // Ошибки загрузки показываются по коду: заголовок — описание кода, текст — подробности
    private void showLoadFailure(Throwable error) {
        if (error instanceof CsvLoadException ex) {
            showError(ex.getCode().name() + ": " + ex.getCode().getTitle(), ex.getMessage());
        } else {
            showError("Не удалось загрузить файл", String.valueOf(error.getMessage()));
        }
    }

    //Делает снимок до запуска фона
    private void onSave() {
        File file = csvChooser("Сохранить в CSV").showSaveDialog(stage);
        if (file == null) return;
        Path path = file.toPath();
        List<Booking> snapshot = service.getAll();

        Task<Integer> task = new Task<>() {
            @Override
            protected Integer call() throws IOException {
                saver.save(path, snapshot);
                return snapshot.size();
            }
        };
        runInBackground(task,
                count -> showInfo("Сохранение", "Сохранено записей: " + count),
                error -> showError("Не удалось сохранить файл", String.valueOf(error.getMessage())));
    }

    private <T> void runInBackground(Task<T> task, Consumer<T> onSuccess, Consumer<Throwable> onFailure) {
        busy.set(true);
        task.setOnSucceeded(e -> {
            busy.set(false);
            onSuccess.accept(task.getValue());
        });
        task.setOnFailed(e -> {
            busy.set(false);
            onFailure.accept(task.getException());
        });
        Thread thread = new Thread(task, "csv-io");
        thread.setDaemon(true);
        thread.start();
    }

    private static FileChooser csvChooser(String title) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(CSV_DESCRIPTION, CSV_MASK));
        File dataDir = new File("data");
        if (dataDir.isDirectory()) chooser.setInitialDirectory(dataDir);
        return chooser;
    }

    //добавление и изменение

    // Через «Добавить» создаются только редактируемые типы
    private void onAdd() {
        new BookingDialog(stage, null, service.nextId()).showAndWait().ifPresent(created -> {
            try {
                service.add(created);
                refresh();
            } catch (IllegalArgumentException ex) {
                showError("Не удалось добавить бронь", ex.getMessage());
            }
        });
    }

    private void onEdit() {
        Booking selected = table.getSelectionModel().getSelectedItem();
        if (!(selected instanceof Editable)) {
            showError("Изменение невозможно", "Эту запись нельзя изменять");
            return;
        }
        int row = table.getSelectionModel().getSelectedIndex();
        new BookingDialog(stage, selected, selected.getId()).showAndWait().ifPresent(changed -> {
            try {
                service.replace(changed);
                refresh();
                table.getSelectionModel().select(row);
            } catch (IllegalArgumentException ex) {
                showError("Не удалось изменить бронь", ex.getMessage());
            }
        });
    }
// Обновление таблицы
    private void refresh() {
        items.setAll(service.getAll());
    }

    // Диалоги
    private void showError(String header, String text) {
        showAlert(Alert.AlertType.ERROR, header, text);
    }

    private void showInfo(String header, String text) {
        showAlert(Alert.AlertType.INFORMATION, header, text);
    }

    private void showAlert(Alert.AlertType type, String header, String text) {
        Alert alert = new Alert(type, text, ButtonType.OK);
        alert.initOwner(stage);
        alert.setHeaderText(header);
        alert.showAndWait();
    }
}
