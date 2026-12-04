package library.ui;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import library.dao.BookDao;
import library.exception.ValidationException;
import library.model.Book;
import library.model.ItemFactory;
import library.model.LibraryItem;
import library.model.Magazine;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.Year;


//Books tab: table of all books and magazines and a form to add or delete them.
public class BookPane extends BorderPane {

    private final BookDao bookDao = new BookDao();
    private final TableView<LibraryItem> table = new TableView<>();

    private final TextField titleField  = new TextField();
    private final TextField authorField = new TextField();
    private final TextField yearField   = new TextField();
    private final ChoiceBox<String> typeBox = new ChoiceBox<>();

    public BookPane() {
        setPadding(new Insets(10));
        setCenter(createTable());
        setBottom(createForm());
        refresh();
    }

    private TableView<LibraryItem> createTable() {
        TableColumn<LibraryItem, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<LibraryItem, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("type"));

        TableColumn<LibraryItem, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleCol.setPrefWidth(220);

        TableColumn<LibraryItem, String> authorCol = new TableColumn<>("Author");
        authorCol.setCellValueFactory(new PropertyValueFactory<>("author"));
        authorCol.setPrefWidth(160);

        TableColumn<LibraryItem, Integer> yearCol = new TableColumn<>("Year");
        yearCol.setCellValueFactory(new PropertyValueFactory<>("year"));

        TableColumn<LibraryItem, Boolean> availableCol = new TableColumn<>("Available");
        availableCol.setCellValueFactory(new PropertyValueFactory<>("available"));

        TableColumn<LibraryItem, Integer> loanDaysCol = new TableColumn<>("Loan days");
        loanDaysCol.setCellValueFactory(new PropertyValueFactory<>("loanDays"));

        table.getColumns().add(idCol);
        table.getColumns().add(typeCol);
        table.getColumns().add(titleCol);
        table.getColumns().add(authorCol);
        table.getColumns().add(yearCol);
        table.getColumns().add(availableCol);
        table.getColumns().add(loanDaysCol);
        table.setPlaceholder(new Label("No books found."));
        return table;
    }

    private VBox createForm() {
        Label heading = new Label("Add New Item");

        Label titleLabel  = new Label("Title:");
        Label authorLabel = new Label("Author:");
        Label yearLabel   = new Label("Year:");
        Label typeLabel   = new Label("Type:");

        typeBox.getItems().addAll(Book.TYPE, Magazine.TYPE);
        typeBox.setValue(Book.TYPE);

        titleField.setPromptText("Enter book title");
        authorField.setPromptText("Enter author name");
        yearField.setPromptText("Enter year");

        GridPane fieldsGrid = new GridPane();
        fieldsGrid.setHgap(10);
        fieldsGrid.setVgap(10);
        fieldsGrid.add(titleLabel, 0, 0);
        fieldsGrid.add(titleField, 1, 0);
        fieldsGrid.add(authorLabel, 0, 1);
        fieldsGrid.add(authorField, 1, 1);
        fieldsGrid.add(yearLabel, 0, 2);
        fieldsGrid.add(yearField, 1, 2);
        fieldsGrid.add(typeLabel, 0, 3);
        fieldsGrid.add(typeBox, 1, 3);

        Button addButton = new Button("Add");
        Button clearButton = new Button("Clear");
        Button deleteButton = new Button("Delete selected");
        Button refreshButton = new Button("Refresh");

        addButton.setOnAction(event -> addBook());
        clearButton.setOnAction(event -> clearForm());
        deleteButton.setOnAction(event -> deleteSelectedBook());
        refreshButton.setOnAction(event -> refresh());

        HBox buttonRow = new HBox(20);
        buttonRow.getChildren().addAll(addButton, clearButton, deleteButton, refreshButton);

        VBox form = new VBox(12);
        form.setPadding(new Insets(15, 0, 0, 0));
        form.getChildren().addAll(heading, fieldsGrid, buttonRow);
        return form;
    }
    public void refresh() {
        try {
            table.setItems(FXCollections.observableArrayList(bookDao.selectAll()));
        } catch (SQLException e) {
            Alerts.showError("Error loading books: " + e.getMessage());
        }
    }

    private void addBook() {
        try {
            LibraryItem item = readItemFromForm();
            int rows = bookDao.insert(item);
            Alerts.showInfo(rows + " item added successfully.");
            clearForm();
            refresh();
        } catch (ValidationException e) {
            Alerts.showError(e.getMessage());
        } catch (SQLException e) {
            Alerts.showError("Error adding item: " + e.getMessage());
        }
    }

    private LibraryItem readItemFromForm() throws ValidationException {
        String title    = titleField.getText().trim();
        String author   = authorField.getText().trim();
        String yearText = yearField.getText().trim();
        String type     = typeBox.getValue();

        if (title.isEmpty() || author.isEmpty()) {
            throw new ValidationException("Title and author cannot be empty.");
        }
        if (title.length() > 100 || author.length() > 60) {
            throw new ValidationException("Title max 100 characters, author max 60 characters.");
        }

        int year;
        try {
            year = Integer.parseInt(yearText);
        } catch (NumberFormatException e) {
            throw new ValidationException("Please enter a valid year.");
        }

        int currentYear = Year.now().getValue();
        if (year < 1000 || year > currentYear) {
            throw new ValidationException("Year must be between 1000 and " + currentYear + ".");
        }

        return ItemFactory.createNew(type, title, author, year);
    }

    private void deleteSelectedBook() {
        LibraryItem selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alerts.showError("Select an item in the table first.");
            return;
        }
        if (!Alerts.confirm("Delete \"" + selected.getTitle() + "\"?")) {
            return;
        }

        try {
            int rows = bookDao.delete(selected.getId());
            if (rows > 0) {
                Alerts.showInfo("Item deleted successfully.");
            } else {
                Alerts.showError("No item found with ID " + selected.getId() + ".");
            }
            refresh();
        } catch (SQLIntegrityConstraintViolationException e) {
            Alerts.showError("Cannot delete \"" + selected.getTitle()
                    + "\": this item has loans in the history.");
        } catch (SQLException e) {
            Alerts.showError("Error deleting item: " + e.getMessage());
        }
    }

    private void clearForm() {
        titleField.clear();
        authorField.clear();
        yearField.clear();
        typeBox.setValue(Book.TYPE);
    }
}
