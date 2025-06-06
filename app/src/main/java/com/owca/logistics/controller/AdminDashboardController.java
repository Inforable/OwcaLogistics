package com.owca.logistics.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import com.owca.logistics.component.HeaderController;
import com.owca.logistics.component.SidebarController;
import com.owca.logistics.model.Shipment;
import java.io.IOException;

import com.owca.logistics.controller.NavigationController;

public class AdminDashboardController implements NavigationController {
    
    @FXML private HeaderController headerController;
    @FXML private SidebarController sidebarController;
    @FXML private StackPane contentArea;
    @FXML private VBox defaultContent;
    
    // Keep reference to current content controller for navigation
    private ShipmentManagementContentController currentShipmentController;
    
    @FXML
    private void initialize() {
        // Set header title
        if (headerController != null) {
            headerController.setDashboardTitle("👑 Admin Dashboard");
        }
        
        // Set sidebar title
        if (sidebarController != null) {
            sidebarController.setSidebarTitle("Admin Panel");
            sidebarController.setOnNavigationSelected(this::handleSidebarNavigation);
        }
        
        // Load CSS after scene is fully initialized
        Platform.runLater(this::loadDashboardCSS);
        
        System.out.println("Admin Dashboard initialized successfully");
    }
    
    /**
     * Load dashboard CSS
     */
    private void loadDashboardCSS() {
        try {
            Scene scene = contentArea.getScene();
            if (scene != null) {
                String cssPath = getClass().getResource("/css/dashboard.css").toExternalForm();
                if (!scene.getStylesheets().contains(cssPath)) {
                    scene.getStylesheets().add(cssPath);
                    System.out.println("Dashboard CSS loaded successfully");
                }
            } else {
                System.err.println("Scene not available yet for CSS loading");
            }
        } catch (Exception e) {
            System.err.println("Failed to load dashboard CSS: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Handle navigation from sidebar
     * This method is called when a sidebar button is clicked
     */
    private void handleSidebarNavigation(String navItem) {
        System.out.println("📍 Navigating to: " + navItem);
        
        switch (navItem) {
            case "Dashboard":
                showDefaultContent();
                break;
            case "Deliveries":
                showShipmentManagementContent();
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
            case "Parcels":
                showParcelsManagement();
                break;
            case "Notifications":
                showNotifications();
                break;
            case "Settings":
                showSettings();
                break;
            default:
                System.err.println("Unknown navigation item: " + navItem);
                showDefaultContent();
        }
    }
    
    private void showDefaultContent() {
        // Show the default dashboard content
        contentArea.getChildren().clear();
        contentArea.getChildren().add(defaultContent);
        currentShipmentController = null;
    }
    
    /**
     * Load Shipment Management content into the content area
     */
    private void showShipmentManagementContent() {
        try {
            // Load the shipment management content
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ShipmentManagementContent.fxml"));
            Node shipmentContent = loader.load();
            
            // Get controller and set navigation reference
            currentShipmentController = loader.getController();
            currentShipmentController.setNavigationController(this);
            
            // Replace content area
            contentArea.getChildren().clear();
            contentArea.getChildren().add(shipmentContent);
            
            System.out.println("Shipment Management content loaded");
        } catch (IOException e) {
            System.err.println("Failed to load Shipment Management content: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error", "Failed to load Shipment Management");
        }
    }
    
    /**
     * Navigate to shipment details (implements NavigationController)
     */
    @Override
    public void showShipmentDetails(Shipment shipment) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ShipmentDetailContent.fxml"));
            Node detailContent = loader.load();
            
            // Get controller and set shipment data
            ShipmentDetailContentController detailController = loader.getController();
            detailController.setShipment(shipment);
            detailController.setNavigationController(this);
            
            // Replace content area
            contentArea.getChildren().clear();
            contentArea.getChildren().add(detailContent);
            
            System.out.println("Shipment Detail content loaded for: " + shipment.getShipmentID());
        } catch (IOException e) {
            System.err.println("Failed to load Shipment Detail content: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error", "Failed to load Shipment Details");
        }
    }

    /**
     * Navigate to new shipment form (implements NavigationController)
     */
    @Override
    public void showNewShipment() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/NewShipmentContent.fxml"));
            Node newShipmentContent = loader.load();
            
            // Get controller and set navigation reference
            NewShipmentContentController newShipmentController = loader.getController();
            newShipmentController.setNavigationController(this);
            
            // Replace content area
            contentArea.getChildren().clear();
            contentArea.getChildren().add(newShipmentContent);
            
            System.out.println("New Shipment content loaded");
        } catch (IOException e) {
            System.err.println("Failed to load New Shipment content: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error", "Failed to load New Shipment form");
        }
    }

    @Override
    public void showEditShipment(Shipment shipment) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/EditShipmentContent.fxml"));
            Node editShipmentContent = loader.load();
            
            // ✅ Get controller and set shipment + navigation
            EditShipmentContentController editController = loader.getController();
            editController.setNavigationController(this);
            editController.setShipment(shipment); // ✅ Pass the shipment to edit
            
            // Replace content area
            contentArea.getChildren().clear();
            contentArea.getChildren().add(editShipmentContent);
            
            System.out.println("✅ Edit Shipment content loaded for: " + shipment.getShipmentID());
        } catch (IOException e) {
            System.err.println("❌ Failed to load Edit Shipment content: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error", "Failed to load Edit Shipment form");
        }
    }
    
    /**
     * Navigate back to shipment management (implements NavigationController)
     */
    @Override
    public void showShipmentManagement() {
        showShipmentManagementContent();
    }
    
    private void showCourierManagement() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/CourierManagementView.fxml"));
            Node courierView = loader.load();
            
            // Get controller and set navigation reference
            CourierManagementController courierController = loader.getController();
            
            // Replace content area
            contentArea.getChildren().clear();
            contentArea.getChildren().add(courierView);
            
            System.out.println("Courier Management view loaded");
        } catch (IOException e) {
            System.err.println("Failed to load Courier Management view: " + e.getMessage());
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
    
    private void showParcelsManagement() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ParcelManagementView.fxml"));
            Node parcelView = loader.load();
            
            // Get controller and set navigation reference
            ParcelManagementController parcelController = loader.getController();
            
            // Replace content area
            contentArea.getChildren().clear();
            contentArea.getChildren().add(parcelView);
            
            System.out.println("Parcels Management view loaded");
        } catch (IOException e) {
            System.err.println("Failed to load Parcels Management view: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error", "Failed to load Parcels Management");
        }
    }
    
    private void showNotifications() {
        // TODO: Implement notifications content loading
        showAlert("Coming Soon", "Notifications will be available soon!");
    }

    private void showSettings() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/SettingsView.fxml"));
            Node settingsView = loader.load();
            
            // Get controller and set navigation reference
            SettingsController settingsController = loader.getController();
            
            // Replace content area
            contentArea.getChildren().clear();
            contentArea.getChildren().add(settingsView);
            
            System.out.println("Settings view loaded");
        } catch (IOException e) {
            System.err.println("Failed to load Settings view: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error", "Failed to load Settings");
        }
    }
    
    private void showAlert(String title, String message) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}