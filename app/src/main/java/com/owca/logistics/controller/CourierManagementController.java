package com.owca.logistics.controller;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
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
import javafx.scene.control.Tooltip;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class CourierManagementController {
    
    // FXML Components - Remove inactive couriers label
    @FXML private TextField searchField;
    @FXML private ComboBox<String> genderFilter;
    @FXML private ComboBox<String> statusFilter;
    @FXML private Label totalCouriersLabel;
    // Removed activeCouriersLabel and inactiveCouriersLabel
    
    @FXML private TableView<Courier> courierTable;
    @FXML private TableColumn<Courier, String> courierIdColumn;
    @FXML private TableColumn<Courier, ImageView> photoColumn;
    @FXML private TableColumn<Courier, String> nameColumn;
    @FXML private TableColumn<Courier, String> genderColumn;
    @FXML private TableColumn<Courier, LocalDate> dobColumn;
    @FXML private TableColumn<Courier, String> statusColumn;
    @FXML private TableColumn<Courier, Void> actionsColumn;

    // Pagination controls
    @FXML private Button firstPageBtn;
    @FXML private Button prevPageBtn;
    @FXML private Button nextPageBtn;
    @FXML private Button lastPageBtn;
    @FXML private HBox pageNumbersContainer;
    @FXML private Label pageInfoLabel;
    @FXML private ComboBox<String> itemsPerPageCombo;

    private ICourierService courierService;
    private ObservableList<Courier> courierList = FXCollections.observableArrayList();
    private FilteredList<Courier> filteredCouriers;
    
    // Pagination variables
    private int currentPage = 1;
    private int itemsPerPage = 10;
    private int totalPages = 1;
    private int maxVisiblePageButtons = 5;
    
    // Store all couriers for pagination
    private ObservableList<Courier> allCouriers = FXCollections.observableArrayList();

    // Store original unfiltered data for proper counting
    private ObservableList<Courier> originalCouriers = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        // Get services from registry
        courierService = ServiceRegistry.getCourierService();
        
        // Setup filter ComboBoxes
        setupFilters();
        
        // Setup table columns
        setupTableColumns();
        
        // Setup pagination
        setupPagination();
        
        // Set table column resize policy
        courierTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        // Setup filtered list for search
        filteredCouriers = new FilteredList<>(allCouriers, p -> true);
        
        // Setup search and filter functionality
        setupSearchAndFilters();
        
        // Load data from repository
        loadCouriersFromRepository();
        
        System.out.println("✅ CourierManagementController initialized successfully");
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
    
    private void setupFilters() {
        // Setup Gender filter
        genderFilter.getItems().addAll("All Genders", "MALE", "FEMALE");
        genderFilter.setValue("All Genders");
        
        // Setup Status filter with Active as default - only show Active and All Status options
        statusFilter.getItems().addAll("All Status", "Active");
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
            private final Button actionButton = createIconButton("/images/delete-button.png");
            private final HBox container = new HBox(5);
            
            {
                container.setAlignment(javafx.geometry.Pos.CENTER);
                container.getChildren().addAll(editButton, actionButton);
                
                editButton.setTooltip(new Tooltip("Edit Courier"));
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                
                if (empty || getIndex() < 0 || getTableView() == null || 
                    getTableView().getItems() == null || 
                    getIndex() >= getTableView().getItems().size()) {
                    setGraphic(null);
                    editButton.setOnAction(null);
                    actionButton.setOnAction(null);
                } else {
                    // Get the actual courier from current table items
                    ObservableList<Courier> items = getTableView().getItems();
                    int currentIndex = getIndex();
                    
                    if (currentIndex >= 0 && currentIndex < items.size()) {
                        Courier courier = items.get(currentIndex);
                        
                        // Set up event handlers with the correct courier
                        editButton.setOnAction(event -> {
                            if (courier != null) {
                                showEditCourierDialog(courier);
                            }
                        });
                        
                        actionButton.setOnAction(event -> {
                            if (courier != null) {
                                if (courier.isActive()) {
                                    showDeleteConfirmationDialog(courier);
                                } else {
                                    showRehireConfirmationDialog(courier);
                                }
                            }
                        });
                        
                        // Configure buttons based on courier status
                        if (courier.isActive()) {
                            editButton.setDisable(false);
                            editButton.setOpacity(1.0);
                            
                            // Set delete icon for active couriers
                            try {
                                ImageView icon = new ImageView(new Image(getClass().getResourceAsStream("/images/delete-button.png")));
                                icon.setFitWidth(16);
                                icon.setFitHeight(16);
                                icon.setPreserveRatio(true);
                                actionButton.setGraphic(icon);
                                actionButton.setText(""); // Remove any text
                            } catch (Exception e) {
                                actionButton.setText("🗑"); // Fallback emoji
                            }
                            actionButton.setTooltip(new Tooltip("Delete Courier"));
                        } else {
                            editButton.setDisable(true);
                            editButton.setOpacity(0.4);
                            
                            // Set rehire/undo icon for inactive couriers
                            try {
                                // Try multiple possible rehire/undo icon paths
                                ImageView icon = null;
                                String iconPath = 
                                    "/images/rotate-ccw.png"
                                ;
                                
                                try {
                                    icon = new ImageView(new Image(getClass().getResourceAsStream(iconPath)));
                                } catch (Exception ignored) {
                                    // Try next icon
                                }
                                
                                if (icon != null) {
                                    icon.setFitWidth(16);
                                    icon.setFitHeight(16);
                                    icon.setPreserveRatio(true);
                                    actionButton.setGraphic(icon);
                                    actionButton.setText(""); // Remove any text
                                } else {
                                    // Fallback to emoji if no icon found
                                    actionButton.setGraphic(null);
                                    actionButton.setText("↺"); // Undo/refresh emoji
                                }
                            } catch (Exception e) {
                                actionButton.setGraphic(null);
                                actionButton.setText("↺"); // Fallback undo emoji
                            }
                            actionButton.setTooltip(new Tooltip("Rehire Courier"));
                        }
                        
                        setGraphic(container);
                    } else {
                        setGraphic(null);
                    }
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
        // Clear and reload data based on status filter
        allCouriers.clear();
        
        String selectedStatus = statusFilter.getValue();
        
        if ("All Status".equals(selectedStatus)) {
            // Show all couriers (active and inactive)
            allCouriers.addAll(originalCouriers);
        } else {
            // Show only active couriers (default)
            List<Courier> activeCouriers = originalCouriers.stream()
                .filter(Courier::isActive)
                .collect(java.util.stream.Collectors.toList());
            allCouriers.addAll(activeCouriers);
        }
        
        // Recreate filtered list with new base data
        filteredCouriers = new FilteredList<>(allCouriers, p -> true);
        
        // Apply text and gender filters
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
            
            return matchesSearch && matchesGender;
        });
        
        // Reset to first page and update pagination after filtering
        currentPage = 1;
        updateTableWithPagination();
    }
    
    private void loadCouriersFromRepository() {
        try {
            // Clear both collections
            allCouriers.clear();
            originalCouriers.clear();
            
            List<Courier> couriers = courierService.getAllCouriers();
            
            // Store original data for counting
            originalCouriers.addAll(couriers);
            
            // Filter to show only active couriers by default
            List<Courier> activeCouriers = couriers.stream()
                .filter(Courier::isActive)
                .collect(java.util.stream.Collectors.toList());
            
            allCouriers.addAll(activeCouriers);
            
            // Setup filtered list
            filteredCouriers = new FilteredList<>(allCouriers, p -> true);
            
            // Update pagination after loading data
            currentPage = 1;
            updateTableWithPagination();
            
            System.out.println("Loaded " + activeCouriers.size() + " active couriers from repository");
        } catch (Exception e) {
            System.err.println("Failed to load couriers: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to load couriers: " + e.getMessage());
        }
    }
    
    private void updateTableWithPagination() {
        if (filteredCouriers == null || filteredCouriers.isEmpty()) {
            courierTable.setItems(FXCollections.observableArrayList());
            updatePaginationControls();
            updateStatistics();
            return;
        }
        
        // Calculate total pages
        int totalItems = filteredCouriers.size();
        totalPages = (int) Math.ceil((double) totalItems / itemsPerPage);
        
        // Ensure current page is valid
        if (currentPage > totalPages) {
            currentPage = Math.max(1, totalPages);
        }
        
        // Calculate start and end index for current page
        int startIndex = (currentPage - 1) * itemsPerPage;
        int endIndex = Math.min(startIndex + itemsPerPage, totalItems);
        
        // Create sublist for current page
        List<Courier> pageItems = new ArrayList<>();
        for (int i = startIndex; i < endIndex; i++) {
            pageItems.add(filteredCouriers.get(i));
        }
        
        // Update table with new data
        ObservableList<Courier> pageData = FXCollections.observableArrayList(pageItems);
        courierTable.setItems(pageData);
        
        // Force refresh the table to properly update cell factories
        courierTable.refresh();
        
        // Update pagination controls and statistics
        updatePaginationControls();
        updateStatistics();
    }
    
    private void updatePaginationControls() {
        // Update page info label
        if (totalPages == 0) {
            pageInfoLabel.setText("No items");
        } else {
            int totalItems = filteredCouriers != null ? filteredCouriers.size() : 0;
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
        updatePageNumberButtons();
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
    
    private void updateStatistics() {
        // Count total active couriers from original data (not filtered data)
        long activeCouriers = originalCouriers.stream().filter(Courier::isActive).count();
        
        // Always show count of active couriers as "Total Couriers"
        totalCouriersLabel.setText(String.valueOf(activeCouriers));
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
                    
                    // Reload from repository to get fresh data
                    loadCouriersFromRepository();
                    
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
                        // Reload from repository to get fresh data
                        loadCouriersFromRepository();
                        
                        System.out.println("✅ Updated courier: " + result.get().getFullname());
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
                        // Reload from repository to get fresh data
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
        System.out.println("✅ Refreshed courier list");
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
