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
import javafx.scene.image.ImageView; // ✅ Add this import
import javafx.scene.image.Image;     // ✅ Add this import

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
    
    // Services
    private IShipmentService shipmentService;
    private IUserRepository userRepository;
    
    // Data
    private ObservableList<Shipment> allShipments;
    private FilteredList<Shipment> filteredShipments;

    private NavigationController navigationController;

    @FXML
    private void initialize() {
        // Initialize services
        initializeServices();
        
        // Setup UI components
        setupFilters();
        setupTable();
        
        // Load data
        loadShipments();
        
        System.out.println("✅ ShipmentManagementController initialized successfully");
    }
    
    private void initializeServices() {
        try {
            // Initialize data adapters
            IDataStoreAdapter<Shipment> shipmentAdapter = new JsonDataStoreAdapter<>();
            IDataStoreAdapter<User> userAdapter = new JsonDataStoreAdapter<>();
            IDataStoreAdapter<Parcel> parcelAdapter = new JsonDataStoreAdapter<>();
            
            // Initialize repositories
            IShipmentRepository shipmentRepository = new ShipmentRepository(shipmentAdapter);
            userRepository = new UserRepository(userAdapter);
            IParcelRepository parcelRepository = new ParcelRepository(parcelAdapter);
            
            // ✅ Initialize services with proper dependencies
            IParcelService parcelService = new ParcelService(parcelRepository);
            IAuthenticationService authService = AuthenticationService.getInstance(userRepository);
            
            // ✅ Initialize shipment service with all 4 required parameters
            shipmentService = new ShipmentService(shipmentRepository, parcelService, userRepository, authService);
            
            System.out.println("✅ Services initialized successfully");
        } catch (Exception e) {
            System.err.println("❌ Failed to initialize services: " + e.getMessage());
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
        
        // Setup actions column (simplified)
        setupActionsColumn();
        
        // Style status column
        setupStatusColumnStyling();
    }
    
    private void setupActionsColumn() {
        Callback<TableColumn<Shipment, Void>, TableCell<Shipment, Void>> cellFactory = new Callback<>() {
            @Override
            public TableCell<Shipment, Void> call(final TableColumn<Shipment, Void> param) {
                return new TableCell<>() {
                    // ✅ Create buttons with ImageView icons instead of text
                    private final Button detailsBtn = createIconButton("/images/eye.png");
                    private final Button editBtn = createIconButton("/images/edit-button.png");
                    private final Button deleteBtn = createIconButton("/images/delete-button.png");
                    
                    {
                        detailsBtn.setOnAction(e -> handleViewShipmentDetails(getTableView().getItems().get(getIndex())));
                        editBtn.setOnAction(e -> handleEditShipment(getTableView().getItems().get(getIndex())));
                        deleteBtn.setOnAction(e -> handleDeleteShipment(getTableView().getItems().get(getIndex())));
                        
                        // detailsBtn.getStyleClass().add("details-button");
                        // editBtn.getStyleClass().add("edit-button");
                        // deleteBtn.getStyleClass().add("delete-button");
                    }
                    
                    @Override
                    public void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            HBox buttons = new HBox(5);
                            buttons.getChildren().addAll(detailsBtn, editBtn, deleteBtn);
                            setGraphic(buttons);
                        }
                    }
                };
            }
        };
        actionsColumn.setCellFactory(cellFactory);
    }
    
    /**
     * ✅ Helper method to create button with icon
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
            System.err.println("❌ Failed to load icon: " + iconPath);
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
        
        // ✅ Remove default button styling
        button.setStyle(
            "-fx-background-color: transparent; " +
            "-fx-border-color: transparent; " +
            "-fx-padding: 4px; " +
            "-fx-cursor: hand;"
        );
        
        return button;
    }

    /**
     * ✅ Set navigation controller reference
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
                System.err.println("❌ NavigationController not set!");
                showAlert("Error", "Navigation not available");
            }
            
        } catch (Exception e) {
            System.err.println("❌ Failed to load shipment details: " + e.getMessage());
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
            SortedList<Shipment> sortedShipments = new SortedList<>(filteredShipments);
            sortedShipments.comparatorProperty().bind(shipmentsTable.comparatorProperty());
            
            shipmentsTable.setItems(sortedShipments);
            
            // Update statistics
            updateStatistics();
            
            System.out.println("✅ Loaded " + shipments.size() + " shipments");
        } catch (Exception e) {
            System.err.println("❌ Failed to load shipments: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error", "Failed to load shipments: " + e.getMessage());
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
    }
    
    // Event handlers
    @FXML
    private void handleNewShipment() {
        try {
            System.out.println("📋 Loading new shipment form");
            
            if (navigationController != null) {
                navigationController.showNewShipment();
            } else {
                System.err.println("❌ NavigationController not set!");
                showAlert("Error", "Navigation not available");
            }
            
        } catch (Exception e) {
            System.err.println("❌ Failed to navigate to new shipment: " + e.getMessage());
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
        // ✅ Check if shipment can be deleted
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
                    // ✅ Implement actual delete functionality
                    boolean deleteSuccess = shipmentService.deleteShipment(shipment.getShipmentID());
                    
                    if (deleteSuccess) {
                        // Remove from local collections
                        allShipments.remove(shipment);
                        
                        // Update statistics
                        updateStatistics();
                        
                        showAlert("Success", "Shipment " + shipment.getShipmentID() + " deleted successfully!");
                        System.out.println("✅ Deleted shipment: " + shipment.getShipmentID());
                    } else {
                        showAlert("Error", "Failed to delete shipment. Please try again.");
                    }
                    
                } catch (IllegalStateException e) {
                    // Handle business rule violations
                    showAlert("Cannot Delete", e.getMessage());
                } catch (Exception e) {
                    System.err.println("❌ Failed to delete shipment: " + e.getMessage());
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