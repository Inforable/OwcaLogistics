package com.owca.logistics.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.owca.logistics.config.ServiceRegistry;
import com.owca.logistics.model.Courier;
import com.owca.logistics.service.ICourierService;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class CourierManagementController {
    
    // FXML Components - Updated to match new FXML structure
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
        // Setup basic columns to match new FXML structure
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
            private final Button editButton = createIconButton("/images/edit-button.png");
            private final Button actionButton = createIconButton("/images/delete-button.png"); // Will change icon based on status
            private final HBox container = new HBox(5);
            
            {
                // Set container alignment
                container.setAlignment(javafx.geometry.Pos.CENTER);
                container.getChildren().addAll(editButton, actionButton);
                
                // Add tooltips
                editButton.setTooltip(new Tooltip("Edit Courier"));
                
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
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    Courier courier = (Courier) getTableRow().getItem();
                    
                    // Configure buttons based on courier status
                    if (courier.isActive()) {
                        // Active courier: Enable Edit, Show Delete icon
                        editButton.setDisable(false);
                        editButton.setOpacity(1.0);
                        
                        // Set delete icon
                        try {
                            ImageView icon = new ImageView(new Image(getClass().getResourceAsStream("/images/delete-button.png")));
                            icon.setFitWidth(16);
                            icon.setFitHeight(16);
                            icon.setPreserveRatio(true);
                            actionButton.setGraphic(icon);
                        } catch (Exception e) {
                            actionButton.setText("Delete");
                        }
                        actionButton.setTooltip(new Tooltip("Delete Courier"));
                    } else {
                        // Inactive courier: Disable Edit, Show Rehire icon
                        editButton.setDisable(true);
                        editButton.setOpacity(0.4);
                        
                        // Set rehire icon (use a different icon like refresh or check)
                        try {
                            ImageView icon = new ImageView(new Image(getClass().getResourceAsStream("/images/rehire-button.png")));
                            icon.setFitWidth(16);
                            icon.setFitHeight(16);
                            icon.setPreserveRatio(true);
                            actionButton.setGraphic(icon);
                        } catch (Exception e) {
                            actionButton.setText("Rehire");
                        }
                        actionButton.setTooltip(new Tooltip("Rehire Courier"));
                    }
                    
                    setGraphic(container);
                }
            }
        });
    }
    
    /**
     * Helper method to create button with icon
     */
    private Button createIconButton(String iconPath) {
        Button button = new Button();
        try {
            ImageView icon = new ImageView(new Image(getClass().getResourceAsStream(iconPath)));
            icon.setFitWidth(16);  // Default size - adjust if needed
            icon.setFitHeight(16);
            icon.setPreserveRatio(true);
            button.setGraphic(icon);
        } catch (Exception e) {
            System.err.println("Failed to load icon: " + iconPath);
            // Fallback to text if icon fails to load
            if (iconPath.contains("edit")) {
                button.setText("Edit");
            } else if (iconPath.contains("delete")) {
                button.setText("Delete");
            } else if (iconPath.contains("rehire")) {
                button.setText("Rehire");
            }
        }
        
        // Remove default button styling
        button.setStyle(
            "-fx-background-color: transparent; " +
            "-fx-border-color: transparent; " +
            "-fx-padding: 4px; " +
            "-fx-cursor: hand;"
        );
        
        return button;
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
            
            System.out.println("Loaded " + couriers.size() + " couriers from repository");
        } catch (Exception e) {
            System.err.println("Failed to load couriers: " + e.getMessage());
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
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/components/DeleteDialog.fxml"));
            VBox dialogPane = loader.load();
            
            Stage dialogStage = new Stage();
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initStyle(StageStyle.UNDECORATED);
            dialogStage.setScene(new Scene(dialogPane));
            dialogStage.setTitle("Delete Courier");
            
            Button cancelButton = (Button) dialogPane.lookup("#cancelButton");
            Button deleteButton = (Button) dialogPane.lookup("#deleteButton");
            
            cancelButton.setOnAction(e -> dialogStage.close());
            deleteButton.setOnAction(e -> {
                try {
                    boolean success = courierService.softDeleteCourier(courier.getUserId());
                    if (success) {
                        // Remove from list or refresh to show updated status
                        loadCouriersFromRepository();
                        dialogStage.close();
                        System.out.println("✅ Deleted courier: " + courier.getFullname());
                        showAlert(Alert.AlertType.INFORMATION, "Success", "Courier deactivated successfully!");
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete courier");
                    }
                } catch (Exception ex) {
                    System.err.println("❌ Failed to delete courier: " + ex.getMessage());
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to delete courier: " + ex.getMessage());
                }
            });
            
            dialogStage.showAndWait();
            
        } catch (IOException e) {
            System.err.println("❌ Failed to open delete dialog: " + e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to open dialog: " + e.getMessage());
        }
    }
    
    private void showRehireConfirmationDialog(Courier courier) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/components/DeleteDialog.fxml"));
            VBox dialogPane = loader.load();
            
            Stage dialogStage = new Stage();
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initStyle(StageStyle.UNDECORATED);
            dialogStage.setScene(new Scene(dialogPane));
            dialogStage.setTitle("Rehire Courier");
            
            // Update dialog text for rehire
            Label titleLabel = (Label) dialogPane.lookup(".dialog-title");
            if (titleLabel != null) {
                titleLabel.setText("✅ Confirm Rehire");
            }
            
            Label messageLabel = (Label) dialogPane.getChildren().get(1);
            messageLabel.setText("Are you sure you want to rehire this courier? This will reactivate the courier and they will be able to take deliveries again.");
            
            Button cancelButton = (Button) dialogPane.lookup("#cancelButton");
            Button actionButton = (Button) dialogPane.lookup("#deleteButton");
            
            // Update button text and style
            actionButton.setText("Rehire Courier");
            actionButton.getStyleClass().clear();
            actionButton.getStyleClass().add("primary-button");
            
            cancelButton.setOnAction(e -> dialogStage.close());
            actionButton.setOnAction(e -> {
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
                        dialogStage.close();
                        System.out.println("✅ Rehired courier: " + courier.getFullname());
                        showAlert(Alert.AlertType.INFORMATION, "Success", "Courier rehired successfully!");
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Error", "Failed to rehire courier");
                    }
                } catch (Exception ex) {
                    System.err.println("❌ Failed to rehire courier: " + ex.getMessage());
                    showAlert(Alert.AlertType.ERROR, "Error", "Failed to rehire courier: " + ex.getMessage());
                }
            });
            
            dialogStage.showAndWait();
            
        } catch (IOException e) {
            System.err.println("❌ Failed to open rehire dialog: " + e.getMessage());
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to open dialog: " + e.getMessage());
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
