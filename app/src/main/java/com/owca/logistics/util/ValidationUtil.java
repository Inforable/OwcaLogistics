package com.owca.logistics.util;

import javafx.scene.control.TextField;

public class ValidationUtil {
    // Validation utility implementation
    public static void addNumberValidation(TextField field) {
        field.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.isEmpty()) {
                return;
            }
            
            if (!newValue.matches("\\d*(\\.\\d*)?")) {
                field.setText(oldValue);
            }
        });
    }

    public static void addTextLengthValidation(TextField field, int minLength, int maxLength) {
        field.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.length() < minLength || newValue.length() > maxLength) {
                field.setText(oldValue);
            }
        });
    }
}
