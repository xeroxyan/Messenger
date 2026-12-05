package library;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;
import library.db.DatabaseManager;
import library.ui.Alerts;
import library.ui.BookPane;
import library.ui.LoanPane;
import library.ui.MemberPane;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Main window of the Library System with Books, Members and Loans tabs.
 */
public class LibraryApp extends Application {

    @Override
    public void start(Stage stage) {
        if (!canConnect()) {
            Platform.exit();
            return;
        }

        BookPane bookPane     = new BookPane();
        MemberPane memberPane = new MemberPane();
        LoanPane loanPane     = new LoanPane();

        Tab booksTab   = new Tab("Books", bookPane);
        Tab membersTab = new Tab("Members", memberPane);
        Tab loansTab   = new Tab("Loans", loanPane);

        booksTab.setOnSelectionChanged(event -> {
            if (booksTab.isSelected()) {
                bookPane.refresh();
            }
        });
        membersTab.setOnSelectionChanged(event -> {
            if (membersTab.isSelected()) {
                memberPane.refresh();
            }
        });
        loansTab.setOnSelectionChanged(event -> {
            if (loansTab.isSelected()) {
                loanPane.refresh();
            }
        });

        TabPane tabs = new TabPane(booksTab, membersTab, loansTab);
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        stage.setScene(new Scene(tabs, 900, 600));
        stage.setTitle("Library System");
        stage.show();
    }

    private boolean canConnect() {
        try (Connection con = DatabaseManager.getConnection()) {
            return true;
        } catch (SQLException e) {
            Alerts.showError("Cannot connect to the database.\n"
                    + "Check that MySQL is running, library_db exists "
                    + "and the login in DatabaseManager is correct.\n\n"
                    + "Details: " + e.getMessage());
            return false;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
