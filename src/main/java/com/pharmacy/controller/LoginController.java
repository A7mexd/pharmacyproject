package com.pharmacy.controller;

import com.pharmacy.MainApp;
import com.pharmacy.config.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password.");
            return;
        }

        // TODO: Replace with UserDAO after Role 1 finishes DB
        if ("admin".equals(username) && "1234".equals(password)) {
            SessionManager.login("admin", "System Administrator", SessionManager.ROLE_ADMIN);
            MainApp.showMainLayout();
        } else if ("cashier".equals(username) && "1234".equals(password)) {
            SessionManager.login("cashier", "Pharmacist Cashier", SessionManager.ROLE_CASHIER);
            MainApp.showMainLayout();
        } else {
            showError("Invalid username or password.");
        }
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }
}
