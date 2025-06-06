package com.owca.logistics.controller;

import com.owca.logistics.config.ServiceRegistry;
import com.owca.logistics.component.SidebarController;
import com.owca.logistics.enums.ShipmentStatus;
import com.owca.logistics.model.Shipment;
import com.owca.logistics.service.AuthenticationService;
import com.owca.logistics.service.IShipmentService;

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

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CourierDashboardController {
    
    @FXML private BorderPane root;
    @FXML private SidebarController sidebarController;
    
    // Table components
    @FXML private TableView<Shipment> shipmentTable;
    @FXML private TableColumn<Shipment, String> trackingNumberColumn;
    @FXML private TableColumn<Shipment, String> receiverColumn;
    @FXML private TableColumn<Shipment, String> addressColumn;
    @FXML private TableColumn<Shipment, String> statusColumn;
    @FXML private TableColumn<Shipment, Shipment> actionColumn;
    
    // Pagination controls
    @FXML private Button firstPageBtn;
    @FXML private Button prevPageBtn;
    @FXML private Button nextPageBtn;
    @FXML private Button lastPageBtn;
    @FXML private HBox pageNumbersContainer;
    @FXML private Label pageInfoLabel;
    @FXML private ComboBox<String> itemsPerPageCombo;
    
    private IShipmentService shipmentService;
    private ObservableList<Shipment> allShipments = FXCollections.observableArrayList();
    private ObservableList<Shipment> shipmentList = FXCollections.observableArrayList();
    private String courierId;
    
    // Pagination variables
    private int currentPage = 1;
    private int itemsPerPage = 10;
    private int totalPages = 1;
    private int maxVisiblePageButtons = 5;
    
    @FXML
    private void initialize() {
        System.out.println("🚀 CourierDashboardController initializing...");
        
        // Get services
        shipmentService = ServiceRegistry.getShipmentService();
        
        // Get current courier ID
        AuthenticationService authService = ServiceRegistry.getAuthService();
        if (authService != null && authService.getCurrentUser() != null) {
            courierId = authService.getCurrentUser().getUserId();
            System.out.println("✅ Courier ID: " + courierId);
        } else {
            System.err.println("❌ No authenticated user found");
            courierId = "courier002"; // Fallback for testing
        }
        
        if (sidebarController != null) {
            sidebarController.setSidebarTitle("Courier Panel");
        }
        
        // Setup table
        setupTable();
        
        // Setup pagination if components are available
        if (itemsPerPageCombo != null && pageInfoLabel != null && firstPageBtn != null) {
            setupPagination();
            System.out.println("✅ Pagination setup completed");
        } else {
            System.out.println("⚠️ Pagination components not found, using simple mode");
        }
        
        // Load data
        loadShipments();
        
        // Load CSS
        Platform.runLater(this::loadDashboardCSS);
        
        System.out.println("✅ CourierDashboardController initialization completed");
    }
    
    private void setupTable() {
        if (shipmentTable == null) {
            System.err.println("❌ shipmentTable is null!");
            return;
        }
        
        shipmentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        // Setup basic columns
        trackingNumberColumn.setCellValueFactory(data -> 
            new SimpleStringProperty(data.getValue().getShipmentID()));
        receiverColumn.setCellValueFactory(data -> 
            new SimpleStringProperty(data.getValue().getReceiver()));
        addressColumn.setCellValueFactory(data -> 
            new SimpleStringProperty(data.getValue().getDestAddress()));
        statusColumn.setCellValueFactory(data -> 
            new SimpleStringProperty(data.getValue().getStatus().getDisplayName()));
        
        // Setup action column
        actionColumn.setCellFactory(createActionCellFactory());
        
        // Set items
        shipmentTable.setItems(shipmentList);
        
        System.out.println("✅ Table setup completed");
    }
    
    private Callback<TableColumn<Shipment, Shipment>, TableCell<Shipment, Shipment>> createActionCellFactory() {
        return new Callback<TableColumn<Shipment, Shipment>, TableCell<Shipment, Shipment>>() {
            @Override
            public TableCell<Shipment, Shipment> call(TableColumn<Shipment, Shipment> column) {
                return new TableCell<Shipment, Shipment>() {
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
                                    // Update in both collections
                                    int allIndex = allShipments.indexOf(shipment);
                                    if (allIndex >= 0) {
                                        allShipments.set(allIndex, updatedShipment.get());
                                    }
                                    
                                    int tableIndex = shipmentList.indexOf(shipment);
                                    if (tableIndex >= 0) {
                                        shipmentList.set(tableIndex, updatedShipment.get());
                                    }
                                    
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
        };
    }
    
    private void setupPagination() {
        // Setup items per page options
        itemsPerPageCombo.setItems(FXCollections.observableArrayList("5", "10", "15", "25", "50"));
        itemsPerPageCombo.setValue(String.valueOf(itemsPerPage));
        itemsPerPageCombo.setOnAction(e -> {
            try {
                int newItemsPerPage = Integer.parseInt(itemsPerPageCombo.getValue());
                if (newItemsPerPage != itemsPerPage) {
                    itemsPerPage = newItemsPerPage;
                    currentPage = 1; // Reset to first page
                    updateTableWithPagination();
                }
            } catch (NumberFormatException ex) {
                System.err.println("Invalid items per page value");
            }
        });
        
        // Initial pagination state
        updatePaginationControls();
    }
    
    private void updateTableWithPagination() {
        if (allShipments == null || allShipments.isEmpty()) {
            shipmentList.clear();
            if (shipmentTable != null) {
                shipmentTable.setItems(FXCollections.observableArrayList());
            }
            updatePaginationControls();
            return;
        }
        
        // Calculate total pages
        int totalItems = allShipments.size();
        totalPages = (int) Math.ceil((double) totalItems / itemsPerPage);
        
        // Ensure current page is valid
        if (currentPage > totalPages) {
            currentPage = Math.max(1, totalPages);
        }
        
        // Calculate start and end index for current page
        int startIndex = (currentPage - 1) * itemsPerPage;
        int endIndex = Math.min(startIndex + itemsPerPage, totalItems);
        
        // Create sublist for current page
        List<Shipment> pageItems = new ArrayList<>();
        for (int i = startIndex; i < endIndex; i++) {
            pageItems.add(allShipments.get(i));
        }
        
        // Update table with new data
        shipmentList.clear();
        shipmentList.addAll(pageItems);
        
        if (shipmentTable != null) {
            shipmentTable.setItems(shipmentList);
            shipmentTable.refresh();
        }
        
        // Update pagination controls
        updatePaginationControls();
        
        System.out.println("📊 Table updated: showing " + pageItems.size() + " items on page " + currentPage + " of " + totalPages);
    }
    
    private void updatePaginationControls() {
        // Only update if pagination components are available
        if (pageInfoLabel == null || firstPageBtn == null) {
            return;
        }
        
        // Update page info label
        if (totalPages == 0) {
            pageInfoLabel.setText("No items");
        } else {
            int totalItems = allShipments != null ? allShipments.size() : 0;
            int startItem = ((currentPage - 1) * itemsPerPage) + 1;
            int endItem = Math.min(currentPage * itemsPerPage, totalItems);
            pageInfoLabel.setText(String.format("Showing %d-%d of %d items (Page %d of %d)", 
                startItem, endItem, totalItems, currentPage, totalPages));
        }
        
        // Update navigation buttons
        firstPageBtn.setDisable(currentPage <= 1);
        prevPageBtn.setDisable(currentPage <= 1);
        nextPageBtn.setDisable(currentPage >= totalPages);
        lastPageBtn.setDisable(currentPage >= totalPages);
        
        // Update page number buttons
        if (pageNumbersContainer != null) {
            updatePageNumberButtons();
        }
    }
    
    private void updatePageNumberButtons() {
        pageNumbersContainer.getChildren().clear();
        
        if (totalPages <= 1) {
            return;
        }
        
        // Calculate visible page range
        int startPage = Math.max(1, currentPage - maxVisiblePageButtons / 2);
        int endPage = Math.min(totalPages, startPage + maxVisiblePageButtons - 1);
        
        // Adjust start if we're near the end
        if (endPage - startPage + 1 < maxVisiblePageButtons) {
            startPage = Math.max(1, endPage - maxVisiblePageButtons + 1);
        }
        
        // Add ellipsis if needed at start
        if (startPage > 1) {
            Button pageBtn = createPageButton(1);
            pageNumbersContainer.getChildren().add(pageBtn);
            
            if (startPage > 2) {
                Label ellipsis = new Label("...");
                ellipsis.getStyleClass().add("pagination-ellipsis");
                pageNumbersContainer.getChildren().add(ellipsis);
            }
        }
        
        // Add page number buttons
        for (int i = startPage; i <= endPage; i++) {
            Button pageBtn = createPageButton(i);
            pageNumbersContainer.getChildren().add(pageBtn);
        }
        
        // Add ellipsis if needed at end
        if (endPage < totalPages) {
            if (endPage < totalPages - 1) {
                Label ellipsis = new Label("...");
                ellipsis.getStyleClass().add("pagination-ellipsis");
                pageNumbersContainer.getChildren().add(ellipsis);
            }
            
            Button pageBtn = createPageButton(totalPages);
            pageNumbersContainer.getChildren().add(pageBtn);
        }
    }
    
    private Button createPageButton(int pageNumber) {
        Button button = new Button(String.valueOf(pageNumber));
        button.getStyleClass().add("pagination-page-button");
        
        if (pageNumber == currentPage) {
            button.getStyleClass().add("pagination-page-button-active");
        }
        
        button.setOnAction(e -> {
            currentPage = pageNumber;
            updateTableWithPagination();
        });
        
        return button;
    }
    
    @FXML
    private void goToFirstPage() {
        if (currentPage > 1) {
            currentPage = 1;
            updateTableWithPagination();
        }
    }
    
    @FXML
    private void goToPreviousPage() {
        if (currentPage > 1) {
            currentPage--;
            updateTableWithPagination();
        }
    }
    
    @FXML
    private void goToNextPage() {
        if (currentPage < totalPages) {
            currentPage++;
            updateTableWithPagination();
        }
    }
    
    @FXML
    private void goToLastPage() {
        if (currentPage < totalPages) {
            currentPage = totalPages;
            updateTableWithPagination();
        }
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
                    System.out.println("Dashboard CSS loaded successfully");
                }
            } else {
                System.err.println("Scene not ready yet, CSS will be loaded when scene is set");
            }
        } catch (NullPointerException e) {
            System.err.println("CSS file not found: /css/dashboard.css");
        } catch (Exception e) {
            System.err.println("Error loading CSS: " + e.getMessage());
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
                    System.out.println("Dashboard CSS applied manually");
                }
            } catch (Exception e) {
                System.err.println("Error applying CSS: " + e.getMessage());
            }
        }
    }
    
    @FXML
    private void loadShipments() {
        try {
            System.out.println("🔍 Loading shipments for courier: " + courierId);
            
            List<Shipment> shipments = shipmentService.getShipmentsForCourierDashboard(courierId);
            
            System.out.println("📦 Found " + shipments.size() + " shipments");
            
            if (shipments.isEmpty()) {
                System.out.println("ℹ️  No shipments assigned to this courier yet");
            } else {
                for (Shipment shipment : shipments) {
                    System.out.println("   📋 " + shipment.getShipmentID() + " - " + shipment.getStatus().getDisplayName());
                }
            }
            
            // Update collections
            allShipments.clear();
            allShipments.addAll(shipments);
            
            // Reset to first page and update pagination
            currentPage = 1;
            updateTableWithPagination();
            
            System.out.println("✅ Shipments loaded successfully");
        } catch (Exception e) {
            System.err.println("❌ Failed to load shipments: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to load shipments: " + e.getMessage());
        }
    }
    
    @FXML
    private void refreshData() {
        loadShipments();
        showAlert(Alert.AlertType.INFORMATION, "Success", "Data refreshed!");
    }
}