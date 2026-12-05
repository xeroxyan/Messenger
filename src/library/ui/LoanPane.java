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
import library.dao.LoanDao;
import library.dao.MemberDao;
import library.exception.ItemNotAvailableException;
import library.exception.ValidationException;
import library.model.LibraryItem;
import library.model.Loan;
import library.model.Member;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Loans tab: list of loans with filter and search, issuing and returning items.
 * Overdue loans are shown in red.
 */
public class LoanPane extends BorderPane {

    private static final String FILTER_ALL     = "All";
    private static final String FILTER_ACTIVE  = "Active";
    private static final String FILTER_OVERDUE = "Overdue";

    private final LoanDao loanDao     = new LoanDao();
    private final BookDao bookDao     = new BookDao();
    private final MemberDao memberDao = new MemberDao();

    private final TableView<Loan> table = new TableView<>();
    private final ChoiceBox<String> filterBox = new ChoiceBox<>();
    private final TextField searchField = new TextField();

    private final ComboBox<LibraryItem> itemBox = new ComboBox<>();
    private final ComboBox<Member> memberBox = new ComboBox<>();

    public LoanPane() {
        setPadding(new Insets(10));
        setTop(createFilterBar());
        setCenter(createTable());
        setBottom(createForm());
        refresh();
    }

    private HBox createFilterBar() {
        filterBox.getItems().addAll(FILTER_ALL, FILTER_ACTIVE, FILTER_OVERDUE);
        filterBox.setValue(FILTER_ALL);
        filterBox.setOnAction(event -> loadLoans());

        searchField.setPromptText("Book title or member name");
        searchField.setPrefWidth(220);
        searchField.setOnAction(event -> loadLoans());

        Button searchButton = new Button("Search");
        searchButton.setOnAction(event -> loadLoans());

        HBox bar = new HBox(10, new Label("Show:"), filterBox,
                new Label("Search:"), searchField, searchButton);
        bar.setPadding(new Insets(0, 0, 10, 0));
        return bar;
    }

    private TableView<Loan> createTable() {
        TableColumn<Loan, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Loan, String> bookCol = new TableColumn<>("Book");
        bookCol.setCellValueFactory(new PropertyValueFactory<>("bookTitle"));
        bookCol.setPrefWidth(200);

        TableColumn<Loan, String> memberCol = new TableColumn<>("Member");
        memberCol.setCellValueFactory(new PropertyValueFactory<>("memberName"));
        memberCol.setPrefWidth(150);

        TableColumn<Loan, LocalDate> loanDateCol = new TableColumn<>("Loan date");
        loanDateCol.setCellValueFactory(new PropertyValueFactory<>("loanDate"));

        TableColumn<Loan, LocalDate> dueDateCol = new TableColumn<>("Due date");
        dueDateCol.setCellValueFactory(new PropertyValueFactory<>("dueDate"));

        TableColumn<Loan, LocalDate> returnDateCol = new TableColumn<>("Returned");
        returnDateCol.setCellValueFactory(new PropertyValueFactory<>("returnDate"));

        table.getColumns().add(idCol);
        table.getColumns().add(bookCol);
        table.getColumns().add(memberCol);
        table.getColumns().add(loanDateCol);
        table.getColumns().add(dueDateCol);
        table.getColumns().add(returnDateCol);
        table.setPlaceholder(new Label("No loans found."));

        table.setRowFactory(tv -> new TableRow<Loan>() {
            @Override
            protected void updateItem(Loan loan, boolean empty) {
                super.updateItem(loan, empty);
                if (loan != null && !empty && loan.isOverdue()) {
                    setStyle("-fx-background-color: #f8d7da;");
                } else {
                    setStyle("");
                }
            }
        });
        return table;
    }

    private VBox createForm() {
        Label heading = new Label("Issue Item");

        itemBox.setPromptText("Choose available item");
        itemBox.setPrefWidth(300);
        memberBox.setPromptText("Choose member");
        memberBox.setPrefWidth(300);
        keepPromptText(itemBox);
        keepPromptText(memberBox);

        GridPane fieldsGrid = new GridPane();
        fieldsGrid.setHgap(10);
        fieldsGrid.setVgap(10);
        fieldsGrid.add(new Label("Item:"), 0, 0);
        fieldsGrid.add(itemBox, 1, 0);
        fieldsGrid.add(new Label("Member:"), 0, 1);
        fieldsGrid.add(memberBox, 1, 1);

        Button issueButton   = new Button("Issue");
        Button returnButton  = new Button("Return selected");
        Button refreshButton = new Button("Refresh");

        issueButton.setOnAction(event -> issueItem());
        returnButton.setOnAction(event -> returnSelectedLoan());
        refreshButton.setOnAction(event -> refresh());

        HBox buttonRow = new HBox(20, issueButton, returnButton, refreshButton);

        VBox form = new VBox(12, heading, fieldsGrid, buttonRow);
        form.setPadding(new Insets(15, 0, 0, 0));
        return form;
    }


    private <T> void keepPromptText(ComboBox<T> box) {
        box.setButtonCell(new ListCell<T>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? box.getPromptText() : item.toString());
            }
        });
    }

    public void refresh() {
        loadLoans();
        loadChoices();
    }

    private void loadLoans() {
        try {
            List<Loan> loans;
            switch (filterBox.getValue()) {
                case FILTER_ACTIVE:
                    loans = loanDao.selectActive();
                    break;
                case FILTER_OVERDUE:
                    loans = loanDao.selectOverdue();
                    break;
                default:
                    loans = loanDao.selectAll();
            }
            table.setItems(FXCollections.observableArrayList(filterBySearch(loans)));
        } catch (SQLException e) {
            Alerts.showError("Error loading loans: " + e.getMessage());
        }
    }

    private List<Loan> filterBySearch(List<Loan> loans) {
        String text = searchField.getText().trim().toLowerCase();
        if (text.isEmpty()) {
            return loans;
        }

        List<Loan> result = new ArrayList<>();
        for (Loan loan : loans) {
            if (loan.getBookTitle().toLowerCase().contains(text)
                    || loan.getMemberName().toLowerCase().contains(text)) {
                result.add(loan);
            }
        }
        return result;
    }

    private void loadChoices() {
        try {
            List<LibraryItem> available = new ArrayList<>();
            for (LibraryItem item : bookDao.selectAll()) {
                if (item.isAvailable()) {
                    available.add(item);
                }
            }
            itemBox.setItems(FXCollections.observableArrayList(available));
            memberBox.setItems(FXCollections.observableArrayList(memberDao.selectAll()));
        } catch (SQLException e) {
            Alerts.showError("Error loading books and members: " + e.getMessage());
        }
    }

    private void issueItem() {
        LibraryItem item = itemBox.getValue();
        Member member = memberBox.getValue();
        if (item == null || member == null) {
            Alerts.showError("Choose an item and a member first.");
            return;
        }

        try {
            LocalDate dueDate = loanDao.issueLoan(item.getId(), member.getId());
            Alerts.showInfo("\"" + item.getTitle() + "\" issued to " + member.getName()
                    + ". Return by " + dueDate + ".");
            itemBox.setValue(null);
            memberBox.setValue(null);
            refresh();
        } catch (ValidationException | ItemNotAvailableException e) {
            Alerts.showError(e.getMessage());
            refresh();
        } catch (SQLException e) {
            Alerts.showError("Error issuing item: " + e.getMessage());
        }
    }

    private void returnSelectedLoan() {
        Loan selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alerts.showError("Select a loan in the table first.");
            return;
        }
        if (selected.isReturned()) {
            Alerts.showError("This loan has already been returned.");
            return;
        }

        try {
            int fine = loanDao.returnLoan(selected.getId());
            if (fine > 0) {
                Alerts.showInfo("\"" + selected.getBookTitle() + "\" returned late. Fine: " + fine + " sum.");
            } else {
                Alerts.showInfo("\"" + selected.getBookTitle() + "\" returned on time.");
            }
            refresh();
        } catch (ValidationException e) {
            Alerts.showError(e.getMessage());
        } catch (SQLException e) {
            Alerts.showError("Error returning item: " + e.getMessage());
        }
    }
}
