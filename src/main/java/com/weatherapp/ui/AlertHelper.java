package com.weatherapp.ui;

import javafx.scene.control.Alert;

public final class AlertHelper {

    private AlertHelper() {
    }

    public static void warning(String title, String message) {
        show(Alert.AlertType.WARNING, title, message);
    }

    public static void error(String title, String message) {
        show(Alert.AlertType.ERROR, title, message);
    }

    private static void show(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle("Погода");
        alert.setHeaderText(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
}