package library.ui;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import library.dao.MemberDao;
import library.exception.ValidationException;
import library.model.Member;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

/**
 * Members tab: table of members with search and a form to add, edit or delete them.
 */
public class MemberPane extends BorderPane {

    private final MemberDao memberDao = new MemberDao();
    private final TableView<Member> table = new TableView<>();

    private final TextField searchField = new TextField();
    private final TextField nameField   = new TextField();
    private final TextField emailField  = new TextField();

    public MemberPane() {
        setPadding(new Insets(10));
        setTop(createSearchBar());
        setCenter(createTable());
        setBottom(createForm());
        refresh();
    }

    private HBox createSearchBar() {
        searchField.setPromptText("Search by name or email");
        searchField.setPrefWidth(250);

        Button searchButton = new Button("Search");
        Button showAllButton = new Button("Show all");

        searchButton.setOnAction(event -> searchMembers());
        searchField.setOnAction(event -> searchMembers());
        showAllButton.setOnAction(event -> {
            searchField.clear();
            refresh();
        });

        HBox bar = new HBox(10, new Label("Search:"), searchField, searchButton, showAllButton);
        bar.setPadding(new Insets(0, 0, 10, 0));
        return bar;
    }

    private TableView<Member> createTable() {
        TableColumn<Member, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Member, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameCol.setPrefWidth(220);

        TableColumn<Member, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
        emailCol.setPrefWidth(220);

        table.getColumns().add(idCol);
        table.getColumns().add(nameCol);
        table.getColumns().add(emailCol);
        table.setPlaceholder(new Label("No members found."));

        // clicking a row copies it into the form so it can be edited
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, member) -> {
            if (member != null) {
                nameField.setText(member.getName());
                emailField.setText(member.getEmail());
            }
        });
        return table;
    }

    private VBox createForm() {
        Label heading = new Label("Member Details");

        nameField.setPromptText("Enter full name");
        emailField.setPromptText("Enter email (optional)");

        GridPane fieldsGrid = new GridPane();
        fieldsGrid.setHgap(10);
        fieldsGrid.setVgap(10);
        fieldsGrid.add(new Label("Name:"), 0, 0);
        fieldsGrid.add(nameField, 1, 0);
        fieldsGrid.add(new Label("Email:"), 0, 1);
        fieldsGrid.add(emailField, 1, 1);

        Button addButton    = new Button("Add");
        Button updateButton = new Button("Update selected");
        Button deleteButton = new Button("Delete selected");
        Button clearButton  = new Button("Clear");

        addButton.setOnAction(event -> addMember());
        updateButton.setOnAction(event -> updateSelectedMember());
        deleteButton.setOnAction(event -> deleteSelectedMember());
        clearButton.setOnAction(event -> clearForm());

        HBox buttonRow = new HBox(20, addButton, updateButton, deleteButton, clearButton);

        VBox form = new VBox(12, heading, fieldsGrid, buttonRow);
        form.setPadding(new Insets(15, 0, 0, 0));
        return form;
    }

    public void refresh() {
        try {
            table.setItems(FXCollections.observableArrayList(memberDao.selectAll()));
        } catch (SQLException e) {
            Alerts.showError("Error loading members: " + e.getMessage());
        }
    }

    private void searchMembers() {
        String text = searchField.getText().trim();
        if (text.isEmpty()) {
            refresh();
            return;
        }
        try {
            table.setItems(FXCollections.observableArrayList(memberDao.search(text)));
        } catch (SQLException e) {
            Alerts.showError("Error searching members: " + e.getMessage());
        }
    }

    private void addMember() {
        try {
            Member member = readMemberFromForm(0);
            int rows = memberDao.insert(member);
            Alerts.showInfo(rows + " member added successfully.");
            clearForm();
            refresh();
        } catch (ValidationException e) {
            Alerts.showError(e.getMessage());
        } catch (SQLException e) {
            Alerts.showError("Error adding member: " + e.getMessage());
        }
    }

    private void updateSelectedMember() {
        Member selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alerts.showError("Select a member in the table first.");
            return;
        }

        try {
            Member member = readMemberFromForm(selected.getId());
            int rows = memberDao.update(member);
            if (rows > 0) {
                Alerts.showInfo("Member updated successfully.");
            } else {
                Alerts.showError("No member found with ID " + selected.getId() + ".");
            }
            clearForm();
            refresh();
        } catch (ValidationException e) {
            Alerts.showError(e.getMessage());
        } catch (SQLException e) {
            Alerts.showError("Error updating member: " + e.getMessage());
        }
    }

    // reads the form fields, checks them and builds a Member
    private Member readMemberFromForm(int id) throws ValidationException {
        String name  = nameField.getText().trim();
        String email = emailField.getText().trim();

        if (name.isEmpty()) {
            throw new ValidationException("Name cannot be empty.");
        }
        if (name.length() > 60 || email.length() > 60) {
            throw new ValidationException("Name and email can be max 60 characters.");
        }
        if (!email.isEmpty() && !email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new ValidationException("Please enter a valid email, for example name@mail.uz.");
        }

        return new Member(id, name, email.isEmpty() ? null : email);
    }

    private void deleteSelectedMember() {
        Member selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alerts.showError("Select a member in the table first.");
            return;
        }
        if (!Alerts.confirm("Delete member \"" + selected.getName() + "\"?")) {
            return;
        }

        try {
            int rows = memberDao.delete(selected.getId());
            if (rows > 0) {
                Alerts.showInfo("Member deleted successfully.");
            } else {
                Alerts.showError("No member found with ID " + selected.getId() + ".");
            }
            clearForm();
            refresh();
        } catch (SQLIntegrityConstraintViolationException e) {
            // the member is used in the loans table (foreign key)
            Alerts.showError("Cannot delete \"" + selected.getName()
                    + "\": this member has loans in the history.");
        } catch (SQLException e) {
            Alerts.showError("Error deleting member: " + e.getMessage());
        }
    }

    private void clearForm() {
        nameField.clear();
        emailField.clear();
        table.getSelectionModel().clearSelection();
    }
}
