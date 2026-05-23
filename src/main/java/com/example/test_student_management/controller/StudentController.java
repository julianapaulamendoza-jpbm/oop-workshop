package com.example.test_student_management.controller;

import com.example.test_student_management.app.StudentApplication;
import com.example.test_student_management.dao.LostFoundDAO;
import com.example.test_student_management.dao.StudentDAO;
import com.example.test_student_management.model.LostFoundItem;
import com.example.test_student_management.model.Student;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

import java.net.URL;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class StudentController implements Initializable {

    // ── Students tab ─────────────────────────────────────────
    @FXML private TableView<Student>               studentTable;
    @FXML private TableColumn<Student, String>     colStudentNumber;
    @FXML private TableColumn<Student, String>     colFirstName;
    @FXML private TableColumn<Student, String>     colLastName;
    @FXML private TableColumn<Student, String>     colCourse;
    @FXML private TableColumn<Student, String>     colYearLevel;
    @FXML private TableColumn<Student, String>     colEmail;
    @FXML private TableColumn<Student, String>     colPhone;
    @FXML private TableColumn<Student, Void>       colActions;
    @FXML private TextField                        searchField;

    // ── Lost & Found tab ─────────────────────────────────────
    @FXML private TableView<LostFoundItem>             lostFoundTable;
    @FXML private TableColumn<LostFoundItem, String>   lfColId;
    @FXML private TableColumn<LostFoundItem, String>   lfColItemName;
    @FXML private TableColumn<LostFoundItem, String>   lfColCategory;
    @FXML private TableColumn<LostFoundItem, String>   lfColStatus;
    @FXML private TableColumn<LostFoundItem, String>   lfColLocation;
    @FXML private TableColumn<LostFoundItem, String>   lfColReportedBy;
    @FXML private TableColumn<LostFoundItem, String>   lfColReportedAt;
    @FXML private TableColumn<LostFoundItem, Void>     lfColActions;
    @FXML private ComboBox<String>                     statusFilter;

    private final StudentDAO   studentDAO   = new StudentDAO();
    private final LostFoundDAO lostFoundDAO = new LostFoundDAO();

    private ObservableList<Student>       studentData   = FXCollections.observableArrayList();
    private ObservableList<LostFoundItem> lostFoundData = FXCollections.observableArrayList();

    private static final DateTimeFormatter DT_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    // ─────────────────────────────────────────────────────────
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupStudentTable();
        loadStudents();
        setupLostFoundTable();
        loadLostFoundItems(null);
        statusFilter.setItems(FXCollections.observableArrayList(
                "All", "lost", "found", "claimed"));
        statusFilter.setValue("All");
    }

    // ══════════════════════════════════════════════════════════
    //  STUDENTS
    // ══════════════════════════════════════════════════════════
    private void setupStudentTable() {
        colStudentNumber.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getStudentNumber()));
        colFirstName.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getFirstName()));
        colLastName.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getLastName()));
        colCourse.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getCourse()));
        colYearLevel.setCellValueFactory(d ->
                new SimpleStringProperty(String.valueOf(d.getValue().getYearLevel())));
        colEmail.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getEmail()));
        colPhone.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getPhone()));

        colActions.setCellFactory(col -> new TableCell<>() {
            private final Button editBtn   = new Button("Edit");
            private final Button deleteBtn = new Button("Delete");
            private final HBox   box       = new HBox(6, editBtn, deleteBtn);

            {
                editBtn.setStyle("-fx-background-color:#0f3460;-fx-text-fill:white;" +
                        "-fx-cursor:hand;-fx-border-radius:4;-fx-background-radius:4;");
                deleteBtn.setStyle("-fx-background-color:#e94560;-fx-text-fill:white;" +
                        "-fx-cursor:hand;-fx-border-radius:4;-fx-background-radius:4;");
                editBtn.setOnAction(e -> {
                    Student s = getTableView().getItems().get(getIndex());
                    openEditStudentDialog(s);
                });
                deleteBtn.setOnAction(e -> {
                    Student s = getTableView().getItems().get(getIndex());
                    confirmAndDelete(s);
                });
            }

            @Override
            protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });

        studentTable.setItems(studentData);
    }

    private void loadStudents() {
        try {
            studentData.setAll(studentDAO.findAll());
        } catch (SQLException e) {
            showError("Failed to load students: " + e.getMessage());
        }
    }

    @FXML
    private void handleSearch() {
        String q = searchField.getText().toLowerCase();
        try {
            List<Student> all = studentDAO.findAll();
            if (q.isBlank()) {
                studentData.setAll(all);
            } else {
                studentData.setAll(all.stream()
                        .filter(s -> s.getStudentNumber().toLowerCase().contains(q)
                                  || s.getFirstName().toLowerCase().contains(q)
                                  || s.getLastName().toLowerCase().contains(q))
                        .toList());
            }
        } catch (SQLException e) {
            showError("Search error: " + e.getMessage());
        }
    }

    @FXML
    private void openAddStudentDialog() {
        showStudentDialog(null);
    }

    private void openEditStudentDialog(Student s) {
        showStudentDialog(s);
    }

    private void showStudentDialog(Student existing) {
        Dialog<Student> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Add Student" : "Edit Student");

        ButtonType saveBtn = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField snField   = new TextField(existing != null ? existing.getStudentNumber() : "");
        TextField fnField   = new TextField(existing != null ? existing.getFirstName()     : "");
        TextField lnField   = new TextField(existing != null ? existing.getLastName()      : "");
        TextField crField   = new TextField(existing != null ? existing.getCourse()        : "");
        TextField ylField   = new TextField(existing != null ? String.valueOf(existing.getYearLevel()) : "");
        TextField emField   = new TextField(existing != null ? existing.getEmail()         : "");
        TextField phField   = new TextField(existing != null ? existing.getPhone()         : "");

        grid.addRow(0, new Label("Student No:"), snField);
        grid.addRow(1, new Label("First Name:"), fnField);
        grid.addRow(2, new Label("Last Name:"),  lnField);
        grid.addRow(3, new Label("Course:"),     crField);
        grid.addRow(4, new Label("Year Level:"), ylField);
        grid.addRow(5, new Label("Email:"),      emField);
        grid.addRow(6, new Label("Phone:"),      phField);

        dialog.getDialogPane().setContent(grid);
        dialog.setResultConverter(bt -> {
            if (bt == saveBtn) {
                Student s = existing != null ? existing : new Student();
                if (existing != null) s.setId(existing.getId());
                s.setStudentNumber(snField.getText().trim());
                s.setFirstName(fnField.getText().trim());
                s.setLastName(lnField.getText().trim());
                s.setCourse(crField.getText().trim().toUpperCase());
                try { s.setYearLevel(Integer.parseInt(ylField.getText().trim())); }
                catch (NumberFormatException ex) { s.setYearLevel(1); }
                s.setEmail(emField.getText().trim());
                s.setPhone(phField.getText().trim());
                return s;
            }
            return null;
        });

        Optional<Student> result = dialog.showAndWait();
        result.ifPresent(s -> {
            try {
                if (existing == null) studentDAO.insert(s);
                else                  studentDAO.update(s);
                loadStudents();
            } catch (SQLException e) {
                showError("Save error: " + e.getMessage());
            }
        });
    }

    private void confirmAndDelete(Student s) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete " + s.getFirstName() + " " + s.getLastName() + "?",
                ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                try {
                    studentDAO.delete(s.getId());
                    loadStudents();
                } catch (SQLException e) {
                    showError("Delete error: " + e.getMessage());
                }
            }
        });
    }

    // ══════════════════════════════════════════════════════════
    //  LOST & FOUND
    // ══════════════════════════════════════════════════════════
    private void setupLostFoundTable() {
        lfColId.setCellValueFactory(d ->
                new SimpleStringProperty(String.valueOf(d.getValue().getId())));
        lfColItemName.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getItemName()));
        lfColCategory.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getCategory()));
        lfColStatus.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getStatus().toUpperCase()));
        lfColLocation.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getLocation()));
        lfColReportedBy.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getReportedBy()));
        lfColReportedAt.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getReportedAt().format(DT_FMT)));

        lfColActions.setCellFactory(col -> new TableCell<>() {
            private final Button claimBtn  = new Button("Claim");
            private final Button deleteBtn = new Button("Delete");
            private final HBox   box       = new HBox(6, claimBtn, deleteBtn);

            {
                claimBtn.setStyle("-fx-background-color:#0f3460;-fx-text-fill:white;" +
                        "-fx-cursor:hand;-fx-border-radius:4;-fx-background-radius:4;");
                deleteBtn.setStyle("-fx-background-color:#e94560;-fx-text-fill:white;" +
                        "-fx-cursor:hand;-fx-border-radius:4;-fx-background-radius:4;");

                claimBtn.setOnAction(e -> {
                    LostFoundItem item = getTableView().getItems().get(getIndex());
                    openClaimDialog(item);
                });
                deleteBtn.setOnAction(e -> {
                    LostFoundItem item = getTableView().getItems().get(getIndex());
                    confirmAndDeleteItem(item);
                });
            }

            @Override
            protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                if (!empty) {
                    LostFoundItem item = getTableView().getItems().get(getIndex());
                    claimBtn.setDisable("claimed".equals(item.getStatus()));
                }
                setGraphic(empty ? null : box);
            }
        });

        lostFoundTable.setItems(lostFoundData);
    }

    private void loadLostFoundItems(String status) {
        try {
            if (status == null || "All".equals(status)) {
                lostFoundData.setAll(lostFoundDAO.findAll());
            } else {
                lostFoundData.setAll(lostFoundDAO.findByStatus(status));
            }
        } catch (SQLException e) {
            showError("Failed to load items: " + e.getMessage());
        }
    }

    @FXML
    private void handleStatusFilter() {
        loadLostFoundItems(statusFilter.getValue());
    }

    @FXML
    private void openAddItemDialog() {
        Dialog<LostFoundItem> dialog = new Dialog<>();
        dialog.setTitle("Report Lost / Found Item");

        ButtonType saveBtn = new ButtonType("Report", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        TextField     nameField     = new TextField();
        TextArea      descField     = new TextArea();
        descField.setPrefRowCount(3);
        ComboBox<String> catBox     = new ComboBox<>(FXCollections.observableArrayList(
                "Electronics", "Clothing", "ID/Cards", "Books", "Accessories", "Others"));
        ComboBox<String> statusBox  = new ComboBox<>(FXCollections.observableArrayList(
                "lost", "found"));
        statusBox.setValue("lost");
        TextField     locField      = new TextField();
        TextField     reporterField = new TextField();

        grid.addRow(0, new Label("Item Name:"),   nameField);
        grid.addRow(1, new Label("Description:"), descField);
        grid.addRow(2, new Label("Category:"),    catBox);
        grid.addRow(3, new Label("Status:"),      statusBox);
        grid.addRow(4, new Label("Location:"),    locField);
        grid.addRow(5, new Label("Reported By\n(Student No):"), reporterField);

        dialog.getDialogPane().setContent(grid);
        dialog.setResultConverter(bt -> {
            if (bt == saveBtn) {
                LostFoundItem item = new LostFoundItem();
                item.setItemName(nameField.getText().trim());
                item.setDescription(descField.getText().trim());
                item.setCategory(catBox.getValue() != null ? catBox.getValue() : "Others");
                item.setStatus(statusBox.getValue());
                item.setLocation(locField.getText().trim());
                item.setReportedBy(reporterField.getText().trim());
                return item;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(item -> {
            try {
                lostFoundDAO.insert(item);
                loadLostFoundItems(statusFilter.getValue());
            } catch (SQLException e) {
                showError("Report error: " + e.getMessage());
            }
        });
    }

    private void openClaimDialog(LostFoundItem item) {
        TextInputDialog input = new TextInputDialog();
        input.setTitle("Claim Item");
        input.setHeaderText("Claim: " + item.getItemName());
        input.setContentText("Enter claimant's student number:");
        input.showAndWait().ifPresent(sn -> {
            try {
                lostFoundDAO.claimItem(item.getId(), sn.trim());
                loadLostFoundItems(statusFilter.getValue());
            } catch (SQLException e) {
                showError("Claim error: " + e.getMessage());
            }
        });
    }

    private void confirmAndDeleteItem(LostFoundItem item) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete \"" + item.getItemName() + "\"?",
                ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                try {
                    lostFoundDAO.delete(item.getId());
                    loadLostFoundItems(statusFilter.getValue());
                } catch (SQLException e) {
                    showError("Delete error: " + e.getMessage());
                }
            }
        });
    }

    // ══════════════════════════════════════════════════════════
    //  SHARED
    // ══════════════════════════════════════════════════════════
    @FXML
    private void handleLogout() throws Exception {
        StudentApplication.switchScene("login-view.fxml", "Login");
    }

    private void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait();
    }
}
