package com.owca.logistics.controller;

import javafx.fxml.FXML;
import com.owca.logistics.component.HeaderController;
import com.owca.logistics.component.SidebarController;
import com.owca.logistics.config.FXMLSceneManager;
import com.owca.logistics.App;

public class AdminDashboardController {
    
    @FXML private HeaderController headerController;
    @FXML private SidebarController sidebarController;
    
    @FXML
    private void initialize() {
        // Set header title
        if (headerController != null) {
            headerController.setDashboardTitle("👑 Admin Dashboard");
        }
        
        // Set sidebar title
        if (sidebarController != null) {
            sidebarController.setSidebarTitle("Admin Panel");
        }
        
        System.out.println("✅ Admin Dashboard initialized successfully");
    }
    
    @FXML
    private void navigateToShipmentManagement() {
        FXMLSceneManager sceneManager = new FXMLSceneManager(App.getPrimaryStage());
        sceneManager.showShipmentManagement();
    }
    
    @FXML
    private void navigateToCourierManagement() {
        // TODO: Implement courier management
        showAlert("Coming Soon", "Courier Management will be available soon!");
    }
    
    @FXML
    private void navigateToReports() {
        // TODO: Implement reports
        showAlert("Coming Soon", "Reports & Analytics will be available soon!");
    }
    
    private void showAlert(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}