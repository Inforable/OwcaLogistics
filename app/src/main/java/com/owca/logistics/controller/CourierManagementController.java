package com.owca.logistics.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.owca.logistics.config.ServiceRegistry;
import com.owca.logistics.model.Courier;
import com.owca.logistics.model.Shipment;
import com.owca.logistics.enums.ShipmentStatus;
import com.owca.logistics.service.ICourierService;
import com.owca.logistics.service.IShipmentService;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class CourierManagementController {
    
    // FXML Components
    @FXML private TextField searchField;
    @FXML private ComboBox<String> genderFilter;
    @FXML private ComboBox<String> statusFilter;
    @FXML private Label totalCouriersLabel;
    @FXML private Label activeCouriersLabel;
    @FXML private Label inactiveCouriersLabel;
    
    @FXML private TableView<Courier> courierTable;
    @FXML private TableColumn<Courier, String> courierIdColumn;
    @FXML private TableColumn<Courier, ImageView> photoColumn;
    @FXML private TableColumn<Courier, String> nameColumn;
    @FXML private TableColumn<Courier, String> genderColumn;
    @FXML private TableColumn<Courier, LocalDate> dobColumn;
    @FXML private TableColumn<Courier, String> statusColumn;
    @FXML private TableColumn<Courier, Void> actionsColumn;

    private ICourierService courierService;
    private ObservableList<Courier> courierList = FXCollections.observableArrayList();
    private FilteredList<Courier> filteredCouriers;
    
    @FXML
    private void initialize() {
        // Get services from registry
        courierService = ServiceRegistry.getCourierService();
        
        // Setup filter ComboBoxes
        setupFilters();
        
        // Setup table columns
        setupTableColumns();
        
        // Set table column resize policy
        courierTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        // Setup filtered list for search
        filteredCouriers = new FilteredList<>(courierList, p -> true);
        courierTable.setItems(filteredCouriers);
        
        // Setup search and filter functionality
        setupSearchAndFilters();
        
        // Load data from repository
        loadCouriersFromRepository();
        
        // Apply initial filter after loading data
        applyFilters();
        
        System.out.println("✅ CourierManagementController initialized successfully");
    }
    
    private void setupFilters() {
        // Setup Gender filter
        genderFilter.getItems().addAll("All Genders", "MALE", "FEMALE");
        genderFilter.setValue("All Genders");
        
        // Setup Status filter with Active as default
        statusFilter.getItems().addAll("All Status", "Active", "Inactive");
        statusFilter.setValue("Active"); // Default to Active only
        
        // Add listeners for filter changes
        genderFilter.valueProperty().addListener((observable, oldValue, newValue) -> applyFilters());
        statusFilter.valueProperty().addListener((observable, oldValue, newValue) -> applyFilters());
    }
    
    private void setupTableColumns() {
        // Setup basic columns
        courierIdColumn.setCellValueFactory(new PropertyValueFactory<>("userId"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("fullname"));
        genderColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getGender().toString()));
        dobColumn.setCellValueFactory(new PropertyValueFactory<>("birthDate"));
        
        // Setup status column with custom styling
        statusColumn.setCellValueFactory(data -> 
            new SimpleStringProperty(data.getValue().isActive() ? "Active" : "Inactive"));
        statusColumn.setCellFactory(column -> new TableCell<Courier, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label statusLabel = new Label(status);
                    if ("Active".equals(status)) {
                        statusLabel.getStyleClass().add("status-active");
                    } else {
                        statusLabel.getStyleClass().add("status-inactive");
                    }
                    setGraphic(statusLabel);
                    setText(null);
                }
            }
        });
        
        // Setup action buttons column
        setupActionsColumn();
    }
    
    private void setupActionsColumn() {
        actionsColumn.setCellFactory(param -> new TableCell<Courier, Void>() {
            private final Button editButton = new Button("Edit");
            private final Button actionButton = new Button();
            
            {
                // Set button sizes
                editButton.setPrefWidth(50);
                editButton.setMaxWidth(50);
                editButton.setMinWidth(50);
                editButton.setPrefHeight(28);
                editButton.setMinHeight(28);
                
                actionButton.setPrefWidth(60);
                actionButton.setMaxWidth(60);
                actionButton.setMinWidth(60);
                actionButton.setPrefHeight(28);
                actionButton.setMinHeight(28);
                
                editButton.setOnAction(event -> {
                    Courier courier = getTableView().getItems().get(getIndex());
                    showEditCourierDialog(courier);
                });
                
                actionButton.setOnAction(event -> {
                    Courier courier = getTableView().getItems().get(getIndex());
                    if (courier.isActive()) {
                        showDeleteConfirmationDialog(courier);
                    } else {
                        showRehireConfirmationDialog(courier);
                    }
                });
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Courier courier = (Courier) getTableRow().getItem();
                    if (courier != null) {
                        // Configure buttons based on courier status
                        if (courier.isActive()) {
                            // Active courier: Enable Edit, Show Delete
                            editButton.setDisable(false);
                            editButton.getStyleClass().clear();
                            editButton.getStyleClass().addAll("action-button", "edit-action");
                            
                            actionButton.setText("Delete");
                            actionButton.getStyleClass().clear();
                            actionButton.getStyleClass().addAll("action-button", "delete-action");
                        } else {
                            // Inactive courier: Disable Edit, Show Rehire
                            editButton.setDisable(true);
                            editButton.getStyleClass().clear();
                            editButton.getStyleClass().addAll("action-button", "edit-action-disabled");
                            
                            actionButton.setText("Rehire");
                            actionButton.getStyleClass().clear();
                            actionButton.getStyleClass().addAll("action-button", "rehire-action");
                        }
                        
                        HBox container = new HBox(5);
                        container.setAlignment(javafx.geometry.Pos.CENTER);
                        container.getChildren().addAll(editButton, actionButton);
                        setGraphic(container);
                    }
                }
            }
        });
    }
    
    private void setupSearchAndFilters() {
        // Setup search filter
        searchField.textProperty().addListener((observable, oldValue, newValue) -> applyFilters());
    }
    
    private void applyFilters() {
        filteredCouriers.setPredicate(courier -> {
            // Text search filter
            String searchText = searchField.getText();
            boolean matchesSearch = true;
            
            if (searchText != null && !searchText.isEmpty()) {
                String lowerCaseFilter = searchText.toLowerCase();
                matchesSearch = courier.getUserId().toLowerCase().contains(lowerCaseFilter) ||
                               courier.getFullname().toLowerCase().contains(lowerCaseFilter) ||
                               courier.getGender().toString().toLowerCase().contains(lowerCaseFilter);
            }
            
            // Gender filter
            String selectedGender = genderFilter.getValue();
            boolean matchesGender = true;
            
            if (selectedGender != null && !"All Genders".equals(selectedGender)) {
                matchesGender = courier.getGender().toString().equals(selectedGender);
            }
            
            // Status filter
            String selectedStatus = statusFilter.getValue();
            boolean matchesStatus = true;
            
            if (selectedStatus != null && !"All Status".equals(selectedStatus)) {
                boolean isActive = "Active".equals(selectedStatus);
                matchesStatus = courier.isActive() == isActive;
            }
            
            return matchesSearch && matchesGender && matchesStatus;
        });
        
        updateStatistics();
    }
    
    private void loadCouriersFromRepository() {
        try {
            courierList.clear();
            List<Courier> couriers = courierService.getAllCouriers();
            courierList.addAll(couriers);
            updateStatistics();
            
            System.out.println("✅ Loaded " + couriers.size() + " couriers from repository");
        } catch (Exception e) {
            System.err.println("❌ Failed to load couriers: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to load couriers: " + e.getMessage());
        }
    }
    
    private void updateStatistics() {
        int total = filteredCouriers.size();
        long active = filteredCouriers.stream().mapToLong(c -> c.isActive() ? 1 : 0).sum();
        long inactive = total - active;
        
        totalCouriersLabel.setText(String.valueOf(total));
        activeCouriersLabel.setText(String.valueOf(active));
        inactiveCouriersLabel.setText(String.valueOf(inactive));
    }
    
    @FXML
    private void showAddCourierDialog() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/components/CourierDialog.fxml"));
            BorderPane dialogPane = loader.load();
            
            Stage dialogStage = new Stage();
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initStyle(StageStyle.UNDECORATED);
            dialogStage.setScene(new Scene(dialogPane));
            dialogStage.setTitle("Add New Courier");
            
            CourierDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setAddMode(true);
            controller.setCourierSaveHandler(courier -> {
                try {
                    Courier addedCourier = courierService.addNewCourier(
                        courier.getUserId(),
                        courier.getFullname(),
                        courier.getGender(), 
                        courier.getProfilPicPath(),
                        courier.getBirthDate()
                    );
                    
                    courierList.add(addedCourier);
                    updateStatistics();
                    System.out.println("✅ Added new courier: " + addedCourier.getFullname());
                    showAlert(Alert.AlertType.INFORMATION, "Success", "Courier added successfully!");
                    return true;
                } catch (Exception e) {
                    System.err.println("❌ Failed to add courier: " + e.getMessage());
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to add courier: " + e.getMessage());
                    return false;
                }
            });
            
            dialogStage.showAndWait();
            
        } catch (IOException e) {
            System.err.println("❌ Failed to open add dialog: " + e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to open dialog: " + e.getMessage());
        }
    }
    
    private void showEditCourierDialog(Courier courier) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/components/CourierDialog.fxml"));
            BorderPane dialogPane = loader.load();
            
            Stage dialogStage = new Stage();
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initStyle(StageStyle.UNDECORATED);
            dialogStage.setScene(new Scene(dialogPane));
            dialogStage.setTitle("Edit Courier");
            
            CourierDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setCourier(courier);
            controller.setAddMode(false);
            controller.setCourierSaveHandler(updatedCourier -> {
                try {
                    Optional<Courier> result = courierService.updateCourier(
                        courier.getUserId(),
                        updatedCourier.getFullname(),
                        updatedCourier.getGender(),
                        updatedCourier.getProfilPicPath(),
                        updatedCourier.getBirthDate(),
                        courier.isActive()
                    );
                    
                    if (result.isPresent()) {
                        Courier updated = result.get();
                        int index = courierList.indexOf(courier);
                        courierList.set(index, updated);
                        courierTable.refresh();
                        updateStatistics();
                        System.out.println("✅ Updated courier: " + updated.getFullname());
                        showAlert(Alert.AlertType.INFORMATION, "Success", "Courier updated successfully!");
                        return true;
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Error", "Failed to update courier: Courier not found");
                        return false;
                    }
                } catch (Exception e) {
                    System.err.println("❌ Failed to update courier: " + e.getMessage());
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to update courier: " + e.getMessage());
                    return false;
                }
            });
            
            dialogStage.showAndWait();
            
        } catch (IOException e) {
            System.err.println("❌ Failed to open edit dialog: " + e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to open dialog: " + e.getMessage());
        }
    }
    
    private void showDeleteConfirmationDialog(Courier courier) {
        try {
            // Check if courier has active shipments
            List<Shipment> activeShipments = ServiceRegistry.getShipmentService()
                .getShipmentsByCourier(courier.getUserId())
                .stream()
                .filter(s -> s.getStatus() != ShipmentStatus.SHIPMENT_ARRIVED && 
                           s.getStatus() != ShipmentStatus.SHIPMENT_FAILED)
                .collect(java.util.stream.Collectors.toList());
            
            String message = "Are you sure you want to deactivate this courier?";
            if (!activeShipments.isEmpty()) {
                message += "\n\nWarning: This courier has " + activeShipments.size() + 
                          " active shipment(s). All active shipments will be marked as FAILED and can be reassigned to other couriers.";
            }
            
            Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
            confirmAlert.setTitle("Confirm Courier Deactivation");
            confirmAlert.setHeaderText("Deactivate Courier: " + courier.getFullname());
            confirmAlert.setContentText(message);
            
            confirmAlert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        // First, handle the shipments
                        if (!activeShipments.isEmpty()) {
                            handleCourierShipmentsOnDeactivation(courier.getUserId(), activeShipments);
                        }
                        
                        // Then deactivate the courier
                        boolean success = courierService.softDeleteCourier(courier.getUserId());
                        if (success) {
                            loadCouriersFromRepository();
                            
                            String successMessage = "Courier deactivated successfully!";
                            if (!activeShipments.isEmpty()) {
                                successMessage += "\n" + activeShipments.size() + " shipment(s) have been marked as failed and are now available for reassignment.";
                            }
                            
                            showAlert(Alert.AlertType.INFORMATION, "Success", successMessage);
                            System.out.println("✅ Deleted courier: " + courier.getFullname());
                        } else {
                            showAlert(Alert.AlertType.ERROR, "Error", "Failed to deactivate courier");
                        }
                    } catch (Exception ex) {
                        System.err.println("❌ Failed to deactivate courier: " + ex.getMessage());
                        showAlert(Alert.AlertType.ERROR, "Error", "Failed to deactivate courier: " + ex.getMessage());
                    }
                }
            });
            
        } catch (Exception e) {
            System.err.println("❌ Failed to open delete dialog: " + e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to open dialog: " + e.getMessage());
        }
    }
    
    private void showRehireConfirmationDialog(Courier courier) {
        try {
            Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
            confirmAlert.setTitle("Confirm Courier Rehire");
            confirmAlert.setHeaderText("Rehire Courier: " + courier.getFullname());
            confirmAlert.setContentText("Are you sure you want to rehire this courier? This will reactivate the courier and they will be able to take deliveries again.");
            
            confirmAlert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    try {
                        // Reactivate the courier by updating their status
                        Optional<Courier> result = courierService.updateCourier(
                            courier.getUserId(),
                            courier.getFullname(),
                            courier.getGender(),
                            courier.getProfilPicPath(),
                            courier.getBirthDate(),
                            true // Set active to true
                        );
                        
                        if (result.isPresent()) {
                            loadCouriersFromRepository();
                            System.out.println("✅ Rehired courier: " + courier.getFullname());
                            showAlert(Alert.AlertType.INFORMATION, "Success", "Courier rehired successfully!");
                        } else {
                            showAlert(Alert.AlertType.ERROR, "Error", "Failed to rehire courier");
                        }
                    } catch (Exception ex) {
                        System.err.println("❌ Failed to rehire courier: " + ex.getMessage());
                        showAlert(Alert.AlertType.ERROR, "Error", "Failed to rehire courier: " + ex.getMessage());
                    }
                }
            });
            
        } catch (Exception e) {
            System.err.println("❌ Failed to open rehire dialog: " + e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to open dialog: " + e.getMessage());
        }
    }
    
    private void handleCourierShipmentsOnDeactivation(String courierId, List<Shipment> activeShipments) {
        try {
            IShipmentService shipmentService = ServiceRegistry.getShipmentService();
            
            for (Shipment shipment : activeShipments) {
                // Update shipment status to FAILED
                shipmentService.updateShipmentStatus(shipment.getShipmentID(), ShipmentStatus.SHIPMENT_FAILED);
                
                // Clear the assigned courier
                shipmentService.unassignCourier(shipment.getShipmentID());
                
                System.out.println("📦 Shipment " + shipment.getShipmentID() + " marked as FAILED and unassigned from courier " + courierId);
            }
            
            System.out.println("✅ Successfully handled " + activeShipments.size() + " shipments for deactivated courier");
            
        } catch (Exception e) {
            System.err.println("❌ Failed to handle courier shipments: " + e.getMessage());
            throw new RuntimeException("Failed to process courier shipments during deactivation", e);
        }
    }
    
    @FXML
    private void handleSearch() {
        // Search is handled automatically by the FilteredList
        System.out.println("🔍 Search triggered with: " + searchField.getText());
        System.out.println("   Gender filter: " + genderFilter.getValue());
        System.out.println("   Status filter: " + statusFilter.getValue());
    }
    
    @FXML
    private void handleClearSearch() {
        searchField.clear();
        genderFilter.setValue("All Genders");
        statusFilter.setValue("Active"); // Reset to default Active filter
        System.out.println("🧹 All filters cleared, status reset to Active");
    }
    
    @FXML
    private void handleRefresh() {
        loadCouriersFromRepository();
        // Keep current filter settings on refresh
        System.out.println("✅ Refreshed courier list with current filters");
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}