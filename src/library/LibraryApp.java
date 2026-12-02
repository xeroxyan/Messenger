package library;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;
import library.ui.BookPane;

/**
 * Main window of the Library System.
 * Members and Loans tabs will be added later.
 */
public class LibraryApp extends Application {

    @Override
    public void start(Stage stage) {
        Tab booksTab = new Tab("Books", new BookPane());
        booksTab.setClosable(false);

        TabPane tabs = new TabPane(booksTab);

        stage.setScene(new Scene(tabs, 800, 500));
        stage.setTitle("Library System");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
