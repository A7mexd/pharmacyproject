package com.pharmacy;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class MainApp extends Application {

    private static final String APP_TITLE = "Smart Pharmacy Management System";
    private static final String STYLESHEET = "/com/pharmacy/css/style.css";

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle(APP_TITLE);
        showLoginView();
        primaryStage.show();
    }

    public static void showLoginView() {
        switchScene("/com/pharmacy/fxml/login.fxml", 460, 520, false, 460, 520);
    }

    public static void showMainLayout() {
        switchScene("/com/pharmacy/fxml/main_layout.fxml", 1200, 760, true, 960, 640);
    }

    private static void switchScene(String fxmlPath, double width, double height,
                                    boolean resizable, double minWidth, double minHeight) {
        try {
            Parent root = FXMLLoader.load(Objects.requireNonNull(MainApp.class.getResource(fxmlPath)));
            Scene scene = new Scene(root, width, height);
            scene.getStylesheets().add(Objects.requireNonNull(MainApp.class.getResource(STYLESHEET)).toExternalForm());

            primaryStage.setResizable(resizable);
            primaryStage.setMinWidth(minWidth);
            primaryStage.setMinHeight(minHeight);
            primaryStage.setScene(scene);
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load view: " + fxmlPath, e);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
