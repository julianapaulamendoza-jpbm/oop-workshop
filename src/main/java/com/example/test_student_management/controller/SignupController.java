package com.example.test_student_management.controller;

import com.example.test_student_management.app.StudentApplication;
import com.example.test_student_management.dao.UserDAO;
import com.example.test_student_management.util.DatabaseConnection;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class SignupController {

    @FXML private TextField     usernameField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;
    @FXML private Label         messageLabel;

    @FXML
    private void handleSignup() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        String confirm  = confirmPasswordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            setError("Please fill in all fields.");
            return;
        }
        if (!password.equals(confirm)) {
            setError("Passwords do not match.");
            return;
        }
        if (password.length() < 6) {
            setError("Password must be at least 6 characters.");
            return;
        }

        String sql = "INSERT INTO users (username, password_hash) VALUES (?, ?)";
        try (Connection c  = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, UserDAO.sha256(password));
            ps.executeUpdate();
            messageLabel.setStyle("-fx-text-fill: #4caf50; -fx-font-size: 12px;");
            messageLabel.setText("Account created! Redirecting…");
            StudentApplication.switchScene("login-view.fxml", "Login");
        } catch (Exception e) {
            setError("Error: " + e.getMessage());
        }
    }

    @FXML
    private void goToLogin() throws Exception {
        StudentApplication.switchScene("login-view.fxml", "Login");
    }

    private void setError(String msg) {
        messageLabel.setStyle("-fx-text-fill: #e94560; -fx-font-size: 12px;");
        messageLabel.setText(msg);
    }
}
