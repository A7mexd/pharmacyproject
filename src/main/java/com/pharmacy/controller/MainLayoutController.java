package com.pharmacy.controller;

import com.pharmacy.MainApp;
import com.pharmacy.config.SessionManager;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

public class MainLayoutController {

    private static final String ACTIVE_CLASS = "nav-btn-active";

    @FXML
    private Button posBtn;

    @FXML
    private Button inventoryBtn;

    @FXML
    private Button suppliersBtn;

    @FXML
    private Button reportsBtn;

    @FXML
    private Button usersBtn;

    @FXML
    private Label userNameLabel;

    @FXML
    private Label userRoleLabel;

    @FXML
    private StackPane contentArea;

    private List<Button> navButtons;

    @FXML
    public void initialize() {
        navButtons = List.of(posBtn, inventoryBtn, suppliersBtn, reportsBtn, usersBtn);

        userNameLabel.setText(SessionManager.getFullName());
        userRoleLabel.setText(SessionManager.getRole());

        if (!SessionManager.isAdmin()) {
            hideButton(suppliersBtn);
            hideButton(reportsBtn);
            hideButton(usersBtn);
        }

        showPos();
    }

    @FXML
    private void showPos() {
        loadView("pos.fxml", posBtn);
    }

    @FXML
    private void showInventory() {
        loadView("inventory.fxml", inventoryBtn);
    }

    @FXML
    private void showSuppliers() {
        if (SessionManager.isAdmin()) {
            loadView("suppliers.fxml", suppliersBtn);
        }
    }

    @FXML
    private void showReports() {
        if (SessionManager.isAdmin()) {
            loadView("reports.fxml", reportsBtn);
        }
    }

    @FXML
    private void showUsers() {
        if (SessionManager.isAdmin()) {
            loadView("users.fxml", usersBtn);
        }
    }

    @FXML
    private void handleLogout() {
        SessionManager.logout();
        MainApp.showLoginView();
    }

    private void loadView(String fxmlFile, Button activeButton) {
        String path = "/com/pharmacy/fxml/" + fxmlFile;
        try {
            Parent view = FXMLLoader.load(Objects.requireNonNull(getClass().getResource(path)));
            contentArea.getChildren().setAll(view);
            setActiveButton(activeButton);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load view: " + path, e);
        }
    }

    private void setActiveButton(Button activeButton) {
        for (Button btn : navButtons) {
            btn.getStyleClass().remove(ACTIVE_CLASS);
        }
        activeButton.getStyleClass().add(ACTIVE_CLASS);
    }

    private void hideButton(Button button) {
        button.setVisible(false);
        button.setManaged(false);
    }
}
