package com.owca.logistics.controller;

import com.owca.logistics.component.HeaderController;
import com.owca.logistics.component.SidebarController;
import com.owca.logistics.enums.ShipmentStatus;
import com.owca.logistics.model.Shipment;
import com.owca.logistics.repository.IShipmentRepository;
import com.owca.logistics.repository.ShipmentRepository;
import com.owca.logistics.datastore.IDataStoreAdapter;
import com.owca.logistics.datastore.JsonDataStoreAdapter;
import com.owca.logistics.repository.IUserRepository;
import com.owca.logistics.service.AuthenticationService;
import com.owca.logistics.service.IShipmentService;
import com.owca.logistics.service.ShipmentService;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.util.Callback;

import java.util.List;
import java.util.Optional;

public class CourierDashboardController {
    
    @FXML private BorderPane root;
    @FXML private HeaderController headerController;
    @FXML private SidebarController sidebarController;
    
    // Table components
    @FXML private TableView<Shipment> shipmentTable;
    @FXML private TableColumn<Shipment, String> trackingNumberColumn;
    @FXML private TableColumn<Shipment, String> receiverColumn;
    @FXML private TableColumn<Shipment, String> addressColumn;
    @FXML private TableColumn<Shipment, String> statusColumn;
    @FXML private TableColumn<Shipment, Shipment> actionColumn;
    
    private IShipmentService shipmentService;
    private ObservableList<Shipment> shipmentList = FXCollections.observableArrayList();
    private String courierId;

    private ShipmentRepository shipmentRepository;

    
    @FXML
    private void initialize() {
        // Initialize services
        initializeServices();
        
        if (sidebarController != null) {
            sidebarController.setSidebarTitle("Courier Panel");
        }
        
        // Setup table columns
        setupTableColumns();
        
        // Load data
        loadShipments();
        
        // Load CSS after scene is fully initialized
        Platform.runLater(this::loadDashboardCSS);
    }
    
    private void initializeServices() {
        try {
            // Get current courier ID from authentication service
            courierId = AuthenticationService.getInstance(null).getCurrentUser().getUserId();
            
            if (courierId == null || courierId.isEmpty()) {
                throw new IllegalStateException("Courier ID is not set. Please log in first.");
            }

            IDataStoreAdapter<Shipment> shipmentDataStore = new JsonDataStoreAdapter<>();
            shipmentRepository = new ShipmentRepository(shipmentDataStore);
            // Initialize shipment service
            shipmentService = new ShipmentService(shipmentRepository);
            
            System.out.println("✅ Services initialized with courier ID: " + courierId);
        } catch (Exception e) {
            System.err.println("❌ Failed to initialize services: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error", "Failed to initialize services: " + e.getMessage());
        }
    }
    
    private void setupTableColumns() {
        // Setup basic columns
        trackingNumberColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getShipmentID()));
        receiverColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getReceiverName()));
        addressColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDestAddress()));
        statusColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus().getDisplayName()));
        
        // Setup action column
        actionColumn.setCellFactory(createActionCellFactory());
        
        // Set items
        shipmentTable.setItems(shipmentList);
    }
    
    private Callback<TableColumn<Shipment, Shipment>, TableCell<Shipment, Shipment>> createActionCellFactory() {
        return column -> new TableCell<>() {
            private final ComboBox<ShipmentStatus> statusComboBox = new ComboBox<>();
            private final Button saveButton = new Button("Update");
            private final HBox container = new HBox(5);
            
            {
                // Setup components
                container.getChildren().addAll(statusComboBox, saveButton);
                
                saveButton.getStyleClass().add("save-button");
                saveButton.setOnAction(event -> updateShipmentStatus(getItem()));
            }
            
            @Override
            protected void updateItem(Shipment shipment, boolean empty) {
                super.updateItem(shipment, empty);
                
                if (empty || shipment == null) {
                    setGraphic(null);
                } else {
                    // Clear and populate status options based on current status
                    populateStatusOptions(shipment);
                    
                    // Set current status as selected
                    statusComboBox.setValue(shipment.getStatus());
                    
                    setGraphic(container);
                }
            }
            
            private void populateStatusOptions(Shipment shipment) {
                statusComboBox.getItems().clear();
                
                // Add available statuses based on current status
                ShipmentStatus currentStatus = shipment.getStatus();
                
                switch (currentStatus) {
                    case SHIPMENT_AWAITING_COURIER:
                        statusComboBox.getItems().addAll(
                            ShipmentStatus.SHIPMENT_AWAITING_COURIER,
                            ShipmentStatus.SHIPMENT_SHIPPED
                        );
                        break;
                        
                    case SHIPMENT_SHIPPED:
                        statusComboBox.getItems().addAll(
                            ShipmentStatus.SHIPMENT_SHIPPED,
                            ShipmentStatus.SHIPMENT_ARRIVED,
                            ShipmentStatus.SHIPMENT_FAILED
                        );
                        break;
                        
                    default:
                        // For other statuses, only show the current status (can't change)
                        statusComboBox.getItems().add(currentStatus);
                        saveButton.setDisable(true);
                        break;
                }
            }
            
            private void updateShipmentStatus(Shipment shipment) {
                ShipmentStatus newStatus = statusComboBox.getValue();
                if (newStatus != shipment.getStatus()) {
                    try {
                        String message = "Status updated by courier";
                        Optional<Shipment> updatedShipment = shipmentService.updateShipmentStatus(
                            shipment.getShipmentID(), newStatus, message, courierId);
                            
                        if (updatedShipment.isPresent()) {
                            // Update the table with the new shipment data
                            int index = shipmentList.indexOf(shipment);
                            shipmentList.set(index, updatedShipment.get());
                            shipmentTable.refresh();
                            
                            showAlert(Alert.AlertType.INFORMATION, "Success", 
                                "Status updated successfully to: " + newStatus.getDisplayName());
                        } else {
                            showAlert(Alert.AlertType.ERROR, "Update Failed", 
                                "Failed to update status. Please try again.");
                        }
                    } catch (IllegalStateException | IllegalArgumentException e) {
                        showAlert(Alert.AlertType.ERROR, "Error", e.getMessage());
                    }
                }
            }
        };
    }
    
    @FXML
    private void loadShipments() {
        try {
            // Clear existing items
            shipmentList.clear();
            
            // Get shipments for courier dashboard
            List<Shipment> shipments = shipmentService.getShipmentsForCourierDashboard(courierId);
            shipmentList.addAll(shipments);
            
            System.out.println("✅ Loaded " + shipments.size() + " shipments for courier");
        } catch (Exception e) {
            System.err.println("❌ Failed to load shipments: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to load shipments: " + e.getMessage());
        }
    }
    
    @FXML
    private void refreshData() {
        loadShipments();
    }
    
    private void showAlert(String title, String message) {
        showAlert(Alert.AlertType.ERROR, title, message);
    }
    
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    private void loadDashboardCSS() {
        try {
            Scene scene = root.getScene();
            if (scene != null) {
                String cssPath = getClass().getResource("/css/dashboard.css").toExternalForm();
                if (!scene.getStylesheets().contains(cssPath)) {
                    scene.getStylesheets().add(cssPath);
                    System.out.println("✅ Dashboard CSS loaded successfully");
                }
            } else {
                System.err.println("⚠️ Scene not ready yet, CSS will be loaded when scene is set");
            }
        } catch (NullPointerException e) {
            System.err.println("❌ CSS file not found: /css/dashboard.css");
        } catch (Exception e) {
            System.err.println("❌ Error loading CSS: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public void setRoot(BorderPane root) {
        this.root = root;
    }
    
    public void applyStylesheets(Scene scene) {
        if (scene != null) {
            try {
                String cssPath = getClass().getResource("/css/dashboard.css").toExternalForm();
                if (!scene.getStylesheets().contains(cssPath)) {
                    scene.getStylesheets().add(cssPath);
                    System.out.println("✅ Dashboard CSS applied manually");
                }
            } catch (Exception e) {
                System.err.println("❌ Error applying CSS: " + e.getMessage());
            }
        }
    }
}