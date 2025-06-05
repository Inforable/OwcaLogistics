package com.owca.logistics.controller;

import javafx.fxml.FXML;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import com.owca.logistics.component.HeaderController;
import com.owca.logistics.component.SidebarController;
import com.owca.logistics.config.FXMLSceneManager;
import com.owca.logistics.App;
import java.io.IOException;

public class AdminDashboardController {
    
    @FXML private HeaderController headerController;
    @FXML private SidebarController sidebarController;
    @FXML private StackPane contentArea;
    @FXML private VBox defaultContent;
    
    @FXML
    private void initialize() {
        // Set header title
        if (headerController != null) {
            headerController.setDashboardTitle("👑 Admin Dashboard");
        }
        
        // Set sidebar title
        if (sidebarController != null) {
            sidebarController.setSidebarTitle("Admin Panel");
            
            // ✅ Set up the navigation callback
            sidebarController.setOnNavigationSelected(this::handleSidebarNavigation);
        }
        
        System.out.println("✅ Admin Dashboard initialized successfully");
    }
    
    /**
     * ✅ Handle navigation from sidebar
     * This method is called when a sidebar button is clicked
     */
    private void handleSidebarNavigation(String navItem) {
        System.out.println("📍 Navigating to: " + navItem);
        
        switch (navItem) {
            case "Dashboard":
                showDefaultContent();
                break;
            case "Deliveries":
                showShipmentManagement();
                break;
            case "Couriers":
                showCourierManagement();
                break;
            case "Routes":
                showRouteManagement();
                break;
            case "Vehicles":
                showVehicleManagement();
                break;
            case "Schedule":
                showScheduleManagement();
                break;
            case "Notifications":
                showNotifications();
                break;
            default:
                System.err.println("⚠️ Unknown navigation item: " + navItem);
                showDefaultContent();
        }
    }
    
    private void showDefaultContent() {
        // Show the default dashboard content
        contentArea.getChildren().clear();
        contentArea.getChildren().add(defaultContent);
    }
    
    /**
     * ✅ Load Shipment Management content into the content area
     */
    private void showShipmentManagement() {
        try {
            // Load the shipment management content
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ShipmentManagementContent.fxml"));
            Node shipmentContent = loader.load();
            
            // Replace content area
            contentArea.getChildren().clear();
            contentArea.getChildren().add(shipmentContent);
            
            System.out.println("✅ Shipment Management content loaded");
        } catch (IOException e) {
            System.err.println("❌ Failed to load Shipment Management content: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error", "Failed to load Shipment Management");
        }
    }
    
    private void showCourierManagement() {
        try {
            // Load the courier management content
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/CourierManagementView.fxml"));
            Node courierContent = loader.load();
            
            // Replace content area
            contentArea.getChildren().clear();
            contentArea.getChildren().add(courierContent);
            
            System.out.println("Courier Management content loaded");
        } catch (IOException e) {
            System.err.println("Failed to load Courier Management content: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error", "Failed to load Courier Management");
        }
    }
    
    private void showRouteManagement() {
        // TODO: Implement route management content loading
        showAlert("Coming Soon", "Route Management will be available soon!");
    }
    
    private void showVehicleManagement() {
        // TODO: Implement vehicle management content loading
        showAlert("Coming Soon", "Vehicle Management will be available soon!");
    }
    
    private void showScheduleManagement() {
        // TODO: Implement schedule management content loading
        showAlert("Coming Soon", "Schedule Management will be available soon!");
    }
    
    private void showNotifications() {
        // TODO: Implement notifications content loading
        showAlert("Coming Soon", "Notifications will be available soon!");
    }
    
    private void showAlert(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}