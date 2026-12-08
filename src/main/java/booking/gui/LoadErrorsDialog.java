package booking.gui;

import booking.io.CsvLoadException;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Window;

import java.util.List;
import java.util.function.Function;

//Итог загрузки с пропущенными строками: номер строки, код ошибки, описание и подробности
final class LoadErrorsDialog extends Dialog<Void> {

    LoadErrorsDialog(Window owner, int loaded, List<CsvLoadException> errors) {
        initOwner(owner);
        setTitle("Загрузка завершена");
        setHeaderText("Загружено записей: " + loaded + ". Пропущено битых строк: " + errors.size());

        TableView<CsvLoadException> table = new TableView<>(FXCollections.observableArrayList(errors));
        table.getColumns().add(column("Строка", 70, ex -> String.valueOf(ex.getLineNo())));
        table.getColumns().add(column("Код", 170, ex -> ex.getCode().name()));
        table.getColumns().add(column("Описание", 200, ex -> ex.getCode().getTitle()));
        table.getColumns().add(column("Подробности", 330, Throwable::getMessage));
        table.setPrefSize(800, 300);

        getDialogPane().setContent(table);
        getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        setResizable(true);
    }

    private static TableColumn<CsvLoadException, String> column(
            String title, double width, Function<CsvLoadException, String> value) {
        TableColumn<CsvLoadException, String> c = new TableColumn<>(title);
        c.setPrefWidth(width);
        c.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value.apply(cell.getValue())));
        return c;
    }
}
