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
        
    }

    private VBox createForm() {

    }

    private void loadBooks() {
        
    }

    private void addBook() {
        
    }

    private void deleteSelectedBook() {
        
    }

    private void clearForm() {

    }
}
