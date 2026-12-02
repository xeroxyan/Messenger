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
import library.model.Book;

import java.sql.SQLException;
import java.time.Year;

// Books tab: table of all books and a form to add or delete a book.

public class BookPane extends BorderPane {

    private final BookDao bookDao = new BookDao();
    private final TableView<Book> table = new TableView<>();

    private final TextField titleField  = new TextField();
    private final TextField authorField = new TextField();
    private final TextField yearField   = new TextField();

    public BookPane() {
        setPadding(new Insets(10));
        setCenter(createTable());
        setBottom(createForm());
        loadBooks();
    }
private TableView<Book> createTable() {
        TableColumn<Book, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Book, String> titleCol = new TableColumn<>("Title");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleCol.setPrefWidth(220);

        TableColumn<Book, String> authorCol = new TableColumn<>("Author");
        authorCol.setCellValueFactory(new PropertyValueFactory<>("author"));
        authorCol.setPrefWidth(160);

        TableColumn<Book, Integer> yearCol = new TableColumn<>("Year");
        yearCol.setCellValueFactory(new PropertyValueFactory<>("year"));

        TableColumn<Book, Boolean> availableCol = new TableColumn<>("Available");
        availableCol.setCellValueFactory(new PropertyValueFactory<>("available"));

        table.getColumns().add(idCol);
        table.getColumns().add(titleCol);
        table.getColumns().add(authorCol);
        table.getColumns().add(yearCol);
        table.getColumns().add(availableCol);
        table.setPlaceholder(new Label("No books found."));
        return table;
    }

    private VBox createForm() {
        Label heading = new Label("Add New Book");

        Label titleLabel  = new Label("Title:");
        Label authorLabel = new Label("Author:");
        Label yearLabel   = new Label("Year:");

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

        Button addButton = new Button("Add");
        Button clearButton = new Button("Clear");
        Button deleteButton = new Button("Delete selected");
        Button refreshButton = new Button("Refresh");

        addButton.setOnAction(event -> addBook());
        clearButton.setOnAction(event -> clearForm());
        deleteButton.setOnAction(event -> deleteSelectedBook());
        refreshButton.setOnAction(event -> loadBooks());

        HBox buttonRow = new HBox(20);
        buttonRow.getChildren().addAll(addButton, clearButton, deleteButton, refreshButton);

        VBox form = new VBox(12);
        form.setPadding(new Insets(15, 0, 0, 0));
        form.getChildren().addAll(heading, fieldsGrid, buttonRow);
        return form;
    }

    private void loadBooks() {
        try {
            table.setItems(FXCollections.observableArrayList(bookDao.selectAll()));
        } catch (SQLException e) {
            Alerts.showError("Error loading books: " + e.getMessage());
        }
    }

    private void addBook() {
        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String yearText = yearField.getText().trim();

        if (title.isEmpty() || author.isEmpty()) {
            Alerts.showError("Title and author cannot be empty.");
            return;
        }
        if (title.length() > 100 || author.length() > 60) {
            Alerts.showError("Title max 100 characters, author max 60 characters.");
            return;
        }

        int year;
        try {
            year = Integer.parseInt(yearText);
        } catch (NumberFormatException e) {
            Alerts.showError("Please enter a valid year.");
            return;
        }
        if (year < 1000 || year > Year.now().getValue()) {
            Alerts.showError("Year must be between 1000 and " + Year.now().getValue() + ".");
            return;
        }

        try {
            int rows = bookDao.insertBook(new Book(title, author, year));
            Alerts.showInfo(rows + " book added successfully.");
            clearForm();
            loadBooks();
        } catch (SQLException e) {
            Alerts.showError("Error adding book: " + e.getMessage());
        }
    }

    private void deleteSelectedBook() {
        Book selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alerts.showError("Select a book in the table first.");
            return;
        }
        if (!Alerts.confirm("Delete \"" + selected.getTitle() + "\"?")) {
            return;
        }

        try {
            int rows = bookDao.deleteBook(selected.getId());
            if (rows > 0) {
                Alerts.showInfo("Book deleted successfully.");
            } else {
                Alerts.showError("No book found with ID " + selected.getId() + ".");
            }
            loadBooks();
        } catch (SQLException e) {
            Alerts.showError("Error deleting book: " + e.getMessage());
        }
    }

    private void clearForm() {
        titleField.clear();
        authorField.clear();
        yearField.clear();
    }
}
