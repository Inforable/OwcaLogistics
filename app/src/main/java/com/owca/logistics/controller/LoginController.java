package com.owca.logistics.controller;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.Button;
import javafx.scene.control.Alert;
import com.owca.logistics.config.FXMLSceneManager;
import com.owca.logistics.App;

public class LoginController {
    
    @FXML
    private TextField usernameField;
    
    @FXML
    private Button loginButton;
    
    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        
        if (username.isEmpty()) {
            showAlert("Error", "Please enter a username");
            return;
        }
        
        // Simple username-based navigation logic
        if (username.toLowerCase().contains("admin")) {
            // Navigate to admin dashboard
            FXMLSceneManager sceneManager = new FXMLSceneManager(App.getPrimaryStage());
            sceneManager.showAdminDashboard();
        } else {
            // Navigate to courier dashboard
            FXMLSceneManager sceneManager = new FXMLSceneManager(App.getPrimaryStage());
            sceneManager.showCourierDashboard();
        }
        
        System.out.println("User logged in: " + username);
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}