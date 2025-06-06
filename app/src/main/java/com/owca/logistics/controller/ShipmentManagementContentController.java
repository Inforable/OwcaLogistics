package com.owca.logistics.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.util.Callback;
import javafx.scene.image.ImageView; // Add this import
import javafx.scene.image.Image;     // Add this import

import com.owca.logistics.component.HeaderController;
import com.owca.logistics.datastore.IDataStoreAdapter;
import com.owca.logistics.datastore.JsonDataStoreAdapter;
import com.owca.logistics.model.Shipment;
import com.owca.logistics.model.User;
import com.owca.logistics.model.Parcel;
import com.owca.logistics.repository.IShipmentRepository;
import com.owca.logistics.repository.ShipmentRepository;
import com.owca.logistics.repository.IUserRepository;
import com.owca.logistics.repository.UserRepository;
import com.owca.logistics.repository.IParcelRepository;
import com.owca.logistics.repository.ParcelRepository;
import com.owca.logistics.config.ServiceRegistry;
import com.owca.logistics.service.IShipmentService;
import com.owca.logistics.service.ShipmentService;
import com.owca.logistics.service.IParcelService;
import com.owca.logistics.service.ParcelService;
import com.owca.logistics.service.IAuthenticationService;
import com.owca.logistics.service.AuthenticationService;
import com.owca.logistics.enums.ShipmentStatus;
import com.owca.logistics.enums.ShipmentType;
import com.owca.logistics.config.FXMLSceneManager;
import com.owca.logistics.App;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Predicate;
import java.util.ArrayList;

public class ShipmentManagementContentController {
    // Filter controls
    @FXML private ComboBox<String> statusFilter;
    @FXML private ComboBox<String> typeFilter;
    @FXML private TextField searchField;
    
    // Statistics labels
    @FXML private Label totalShipmentsLabel;
    @FXML private Label pendingShipmentsLabel;
    @FXML private Label inTransitShipmentsLabel;
    @FXML private Label deliveredShipmentsLabel;
    
    // Table and columns
    @FXML private TableView<Shipment> shipmentsTable;
    @FXML private TableColumn<Shipment, String> shipmentIdColumn;
    @FXML private TableColumn<Shipment, String> noResiColumn;
    @FXML private TableColumn<Shipment, String> typeColumn;
    @FXML private TableColumn<Shipment, String> statusColumn;
    @FXML private TableColumn<Shipment, String> senderColumn;
    @FXML private TableColumn<Shipment, String> receiverColumn;
    @FXML private TableColumn<Shipment, String> destinationColumn;
    @FXML private TableColumn<Shipment, String> courierColumn;
    @FXML private TableColumn<Shipment, String> createdDateColumn;
    @FXML private TableColumn<Shipment, String> latestUpdatedDateColumn;
    @FXML private TableColumn<Shipment, Void> actionsColumn;
    
    // Pagination controls
    @FXML private Button firstPageBtn;
    @FXML private Button prevPageBtn;
    @FXML private Button nextPageBtn;
    @FXML private Button lastPageBtn;
    @FXML private HBox pageNumbersContainer;
    @FXML private Label pageInfoLabel;
    @FXML private ComboBox<String> itemsPerPageCombo;
    
    // Services
    private IShipmentService shipmentService;
    private IUserRepository userRepository;
    
    // Data
    private ObservableList<Shipment> allShipments;
    private FilteredList<Shipment> filteredShipments;

    private NavigationController navigationController;

    // Pagination variables
    private int currentPage = 1;
    private int itemsPerPage = 15;
    private int totalPages = 1;
    private int maxVisiblePageButtons = 5;

    @FXML
    private void initialize() {
        // Initialize services
        initializeServices();
        shipmentsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        // Setup UI components
        setupFilters();
        setupTable();
        setupPagination();
        
        // Load data
        loadShipments();
        
        System.out.println("ShipmentManagementController initialized successfully");
    }
    
    private void initializeServices() {
        try {
            // Initialize shipment service with all 4 required parameters
            shipmentService = ServiceRegistry.getShipmentService();
            
            System.out.println("Services initialized successfully");
        } catch (Exception e) {
            System.err.println("Failed to initialize services: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void setupFilters() {
        // Setup status filter
        statusFilter.setItems(FXCollections.observableArrayList(
            "All Status", "PENDING", "PROCESSING", "AWAITING_COURIER", 
            "SHIPPED", "ARRIVED", "FAILED"
        ));
        statusFilter.setValue("All Status");
        
        // Setup type filter
        typeFilter.setItems(FXCollections.observableArrayList(
            "All Types", "DOMESTIC", "INTERNATIONAL"
        ));
        typeFilter.setValue("All Types");
        
        // Add listeners
        statusFilter.setOnAction(e -> applyFilters());
        typeFilter.setOnAction(e -> applyFilters());
        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());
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
    
    private void setupTable() {
        // Setup simplified column cell value factories
        shipmentIdColumn.setCellValueFactory(new PropertyValueFactory<>("shipmentID"));
        
        destinationColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(truncateText(cellData.getValue().getDestAddress(), 35)));
        
        typeColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getType().toString()));
            
        statusColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(formatStatus(cellData.getValue().getStatus())));
            
        createdDateColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getCreatedDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))));
        
        latestUpdatedDateColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(
                cellData.getValue().getLatestUpdatedDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))));
        
        // Setup actions column (fixed diamond operator)
        setupActionsColumn();
        
        // Style status column
        setupStatusColumnStyling();
    }
    
    private void setupActionsColumn() {
        Callback<TableColumn<Shipment, Void>, TableCell<Shipment, Void>> cellFactory = 
            new Callback<TableColumn<Shipment, Void>, TableCell<Shipment, Void>>() {
            @Override
            public TableCell<Shipment, Void> call(final TableColumn<Shipment, Void> param) {
                return new TableCell<Shipment, Void>() {
                    private final Button detailsBtn = createIconButton("/images/eye.png");
                    private final Button editBtn = createIconButton("/images/edit-button.png");
                    private final Button deleteBtn = createIconButton("/images/delete-button.png");
                    private final HBox buttonsContainer = new HBox(5);
                    
                    {
                        buttonsContainer.getChildren().addAll(detailsBtn, editBtn, deleteBtn);
                        buttonsContainer.setAlignment(javafx.geometry.Pos.CENTER);
                    }
                    
                    @Override
                    public void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        
                        if (empty || getIndex() < 0 || getTableView() == null || 
                            getTableView().getItems() == null || 
                            getIndex() >= getTableView().getItems().size()) {
                            setGraphic(null);
                            detailsBtn.setOnAction(null);
                            editBtn.setOnAction(null);
                            deleteBtn.setOnAction(null);
                        } else {
                            // Get the actual shipment from current table items
                            ObservableList<Shipment> items = getTableView().getItems();
                            int currentIndex = getIndex();
                            
                            if (currentIndex >= 0 && currentIndex < items.size()) {
                                Shipment shipment = items.get(currentIndex);
                                
                                // Set up event handlers with the correct shipment
                                detailsBtn.setOnAction(e -> {
                                    if (shipment != null) {
                                        handleViewShipmentDetails(shipment);
                                    }
                                });
                                
                                editBtn.setOnAction(e -> {
                                    if (shipment != null) {
                                        handleEditShipment(shipment);
                                    }
                                });
                                
                                deleteBtn.setOnAction(e -> {
                                    if (shipment != null) {
                                        handleDeleteShipment(shipment);
                                    }
                                });
                                
                                setGraphic(buttonsContainer);
                            } else {
                                setGraphic(null);
                            }
                        }
                    }
                };
            }
        };
        actionsColumn.setCellFactory(cellFactory);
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
            switch (iconPath) {
                case "/images/eye.png":
                    button.setText("👁");
                    break;
                case "/images/edit-button.png":
                    button.setText("✏");
                    break;
                case "/images/delete-button.png":
                    button.setText("🗑");
                    break;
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

    /**
     * Set navigation controller reference
     */
    public void setNavigationController(NavigationController navigationController) {
        this.navigationController = navigationController;
    }

    private void handleViewShipmentDetails(Shipment shipment) {
        try {
            System.out.println("📋 Loading details for shipment: " + shipment.getShipmentID());
            
            if (navigationController != null) {
                navigationController.showShipmentDetails(shipment);
            } else {
                System.err.println("NavigationController not set!");
                showAlert("Error", "Navigation not available");
            }
            
        } catch (Exception e) {
            System.err.println("Failed to load shipment details: " + e.getMessage());
            showAlert("Error", "Failed to load shipment details: " + e.getMessage());
        }
    }
    
    private void setupStatusColumnStyling() {
        statusColumn.setCellFactory(column -> new TableCell<Shipment, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status);
                    // Add status-based styling
                    getStyleClass().removeAll("status-pending", "status-processing", "status-shipped", 
                                            "status-delivered", "status-failed");
                    
                    if (status.contains("PENDING")) {
                        getStyleClass().add("status-pending");
                    } else if (status.contains("PROCESSING") || status.contains("AWAITING")) {
                        getStyleClass().add("status-processing");
                    } else if (status.contains("SHIPPED")) {
                        getStyleClass().add("status-shipped");
                    } else if (status.contains("ARRIVED")) {
                        getStyleClass().add("status-delivered");
                    } else if (status.contains("FAILED")) {
                        getStyleClass().add("status-failed");
                    }
                }
            }
        });
    }
    
    private void loadShipments() {
        try {
            List<Shipment> shipments = shipmentService.getAllShipments();
            allShipments = FXCollections.observableArrayList(shipments);
            
            // Setup filtered list
            filteredShipments = new FilteredList<>(allShipments, p -> true);
            
            // Update pagination after loading data
            currentPage = 1;
            updateTableWithPagination();
            updateStatistics();
            
            System.out.println("Loaded " + shipments.size() + " shipments");
        } catch (Exception e) {
            System.err.println("Failed to load shipments: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error", "Failed to load shipments: " + e.getMessage());
        }
    }
    
    private void updateTableWithPagination() {
        if (filteredShipments == null || filteredShipments.isEmpty()) {
            shipmentsTable.setItems(FXCollections.observableArrayList());
            updatePaginationControls();
            return;
        }
        
        // Calculate total pages
        int totalItems = filteredShipments.size();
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
            pageItems.add(filteredShipments.get(i));
        }
        
        // Update table with new data
        ObservableList<Shipment> pageData = FXCollections.observableArrayList(pageItems);
        shipmentsTable.setItems(pageData);
        
        // Force refresh the table to properly update cell factories
        shipmentsTable.refresh();
        
        // Update pagination controls
        updatePaginationControls();
    }
    
    private void updatePaginationControls() {
        // Update page info label
        if (totalPages == 0) {
            pageInfoLabel.setText("No items");
        } else {
            int totalItems = filteredShipments != null ? filteredShipments.size() : 0;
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
        if (allShipments == null) return;
        
        int total = allShipments.size();
        int pending = (int) allShipments.stream().filter(s -> s.getStatus() == ShipmentStatus.SHIPMENT_PENDING).count();
        int inTransit = (int) allShipments.stream().filter(s -> 
            s.getStatus() == ShipmentStatus.SHIPMENT_SHIPPED || 
            s.getStatus() == ShipmentStatus.SHIPMENT_PROCESSING ||
            s.getStatus() == ShipmentStatus.SHIPMENT_AWAITING_COURIER).count();
        int delivered = (int) allShipments.stream().filter(s -> s.getStatus() == ShipmentStatus.SHIPMENT_ARRIVED).count();
        
        totalShipmentsLabel.setText(String.valueOf(total));
        pendingShipmentsLabel.setText(String.valueOf(pending));
        inTransitShipmentsLabel.setText(String.valueOf(inTransit));
        deliveredShipmentsLabel.setText(String.valueOf(delivered));
    }
    
    private void applyFilters() {
        if (filteredShipments == null) return;
        
        filteredShipments.setPredicate(shipment -> {
            // Status filter
            if (!statusFilter.getValue().equals("All Status")) {
                if (!shipment.getStatus().toString().contains(statusFilter.getValue())) {
                    return false;
                }
            }
            
            // Type filter
            if (!typeFilter.getValue().equals("All Types")) {
                if (!shipment.getType().toString().equals(typeFilter.getValue())) {
                    return false;
                }
            }
            
            // Search filter
            String searchText = searchField.getText();
            if (searchText != null && !searchText.isEmpty()) {
                String lowerCaseFilter = searchText.toLowerCase();
                return shipment.getShipmentID().toLowerCase().contains(lowerCaseFilter) ||
                       shipment.getNoResi().toLowerCase().contains(lowerCaseFilter) ||
                       shipment.getSender().toLowerCase().contains(lowerCaseFilter) ||
                       shipment.getReceiver().toLowerCase().contains(lowerCaseFilter);
            }
            
            return true;
        });
        
        // Reset to first page and update pagination after filtering
        currentPage = 1;
        updateTableWithPagination();
    }
    
    // Event handlers
    @FXML
    private void handleNewShipment() {
        try {
            System.out.println("📋 Loading new shipment form");
            
            if (navigationController != null) {
                navigationController.showNewShipment();
            } else {
                System.err.println("NavigationController not set!");
                showAlert("Error", "Navigation not available");
            }
            
        } catch (Exception e) {
            System.err.println("Failed to navigate to new shipment: " + e.getMessage());
            showAlert("Error", "Failed to load new shipment form: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleRefresh() {
        loadShipments();
        showAlert("Success", "Shipments refreshed successfully!");
    }
    
    @FXML
    private void handleSearch() {
        applyFilters();
    }
    
    @FXML
    private void handleClearFilters() {
        statusFilter.setValue("All Status");
        typeFilter.setValue("All Types");
        searchField.clear();
        applyFilters();
    }
    
    private void handleViewShipment(Shipment shipment) {
        // TODO: Navigate to shipment details view
        showAlert("Info", "Viewing shipment: " + shipment.getShipmentID());
    }
    
    @FXML
    private void handleEditShipment(Shipment shipment) {
        try {
            System.out.println("✏️ Loading edit form for shipment: " + shipment.getShipmentID());
            
            if (navigationController != null) {
                navigationController.showEditShipment(shipment);
            } else {
                System.err.println("❌ NavigationController not set!");
                showAlert("Error", "Navigation not available");
            }
            
        } catch (Exception e) {
            System.err.println("❌ Failed to load edit shipment form: " + e.getMessage());
            showAlert("Error", "Failed to load edit form: " + e.getMessage());
        }
    }
    
    private void handleDeleteShipment(Shipment shipment) {
        // Check if shipment can be deleted
        if (shipment.getStatus() != ShipmentStatus.SHIPMENT_PENDING) {
            showAlert("Cannot Delete", 
                "Only pending shipments can be deleted.\n" +
                "Current status: " + formatStatus(shipment.getStatus()) + "\n\n" +
                "Once a shipment is being processed, it cannot be deleted to maintain data integrity.");
            return;
        }
        
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Delete");
        confirmAlert.setHeaderText("Delete Pending Shipment");
        confirmAlert.setContentText(
            "Are you sure you want to delete shipment " + shipment.getShipmentID() + "?\n\n" +
            "This action will:\n" +
            "• Remove the shipment from the system\n" +
            "• Reset all associated parcels to registered status\n" +
            "• Cannot be undone\n\n" +
            "Status: " + formatStatus(shipment.getStatus()));
        
        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    // Implement actual delete functionality
                    boolean deleteSuccess = shipmentService.deleteShipment(shipment.getShipmentID());
                    
                    if (deleteSuccess) {
                        // Remove from local collections
                        allShipments.remove(shipment);
                        
                        // Update statistics
                        updateStatistics();
                        
                        showAlert("Success", "Shipment " + shipment.getShipmentID() + " deleted successfully!");
                        System.out.println("Deleted shipment: " + shipment.getShipmentID());
                    } else {
                        showAlert("Error", "Failed to delete shipment. Please try again.");
                    }
                    
                } catch (IllegalStateException e) {
                    // Handle business rule violations
                    showAlert("Cannot Delete", e.getMessage());
                } catch (Exception e) {
                    System.err.println("Failed to delete shipment: " + e.getMessage());
                    e.printStackTrace();
                    showAlert("Error", "Failed to delete shipment: " + e.getMessage());
                }
            }
        });
    }
    
    // Utility methods
    private String formatStatus(ShipmentStatus status) {
        return status.toString().replace("SHIPMENT_", "").replace("_", " ");
    }
    
    private String truncateText(String text, int maxLength) {
        if (text == null) return "";
        return text.length() > maxLength ? text.substring(0, maxLength) + "..." : text;
    }
    
    private String getCourierName(String courierId) {
        if (courierId == null || courierId.isEmpty()) {
            return "Unassigned";
        }
        
        try {
            return userRepository.findCourierById(courierId)
                .map(User::getFullname)
                .orElse("Unknown");
        } catch (Exception e) {
            return "Unknown";
        }
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}