package com.owca.logistics.controller;

import com.owca.logistics.config.ServiceRegistry;
import com.owca.logistics.component.SidebarController;
import com.owca.logistics.component.TopbarController;
import com.owca.logistics.enums.ShipmentStatus;
import com.owca.logistics.model.Shipment;
import com.owca.logistics.model.Notification;
import com.owca.logistics.service.AuthenticationService;
import com.owca.logistics.service.INotificationService;
import com.owca.logistics.service.IShipmentService;

import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Text;  
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Callback;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class CourierDashboardController {
    
    @FXML private BorderPane root;
    @FXML private SidebarController sidebarController;
    @FXML private TopbarController topbarController;
    
    // RESPONSIVE CONTROL
    private String currentLayout = "";
    private static final double MOBILE_BREAKPOINT = 768;

    @FXML private ComboBox<String> statusFilter;
    @FXML private TextField searchField;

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
    @FXML private Label totalShipmentsLabel;
    @FXML private Label idleShipmentsLabel;
    @FXML private Label deliveredShipmentsLabel;
    @FXML private Label failedShipmentsLabel;
    @FXML private HBox pageNumbersContainer;
    @FXML private Label pageInfoLabel;
    @FXML private ComboBox<String> itemsPerPageCombo;
    
    private IShipmentService shipmentService;
    // ✅ BETTER SOLUTION: Store ComboBox references in a map
    private Map<Shipment, ComboBox<ShipmentStatus>> statusComboBoxMap = new HashMap<>();
    private ObservableList<Shipment> allShipments = FXCollections.observableArrayList();
    private ObservableList<Shipment> shipmentList = FXCollections.observableArrayList();
    private String courierId;
    private FilteredList<Shipment> filteredShipments;
    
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
            courierId = "CR0002"; // Fallback for testing
        }
        
        if (sidebarController != null) {
            sidebarController.setSidebarTitle("Courier Panel");
            sidebarController.setOnNavigationSelected(this::handleNavigation);
        }

        if (topbarController != null) {
            topbarController.setTopbarTitle("Courier Panel"); 
            topbarController.setOnNavigationSelected(this::handleNavigation);
        }
        
        // Setup table
        setupTable();

        setupFilters();

        filteredShipments = new FilteredList<>(allShipments, p -> true);
        shipmentTable.setItems(filteredShipments);
        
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
        Platform.runLater(this::setupResponsiveLayout);
        
        setupNotificationListener();
    }

    private void setupResponsiveLayout() {
        if (root.getScene() != null && root.getScene().getWindow() != null) {
            Stage stage = (Stage) root.getScene().getWindow();
            
            stage.widthProperty().addListener((obs, oldVal, newVal) -> {
                handleResponsiveLayout(newVal.doubleValue());
            });
            
            // Initial check
            handleResponsiveLayout(stage.getWidth());
        } else {
            Platform.runLater(this::setupResponsiveLayout);
        }
    }

    private void setupNotificationListener() {
        INotificationService notificationService = ServiceRegistry.getNotificationService();
        if (notificationService == null) return;

        System.out.println("Notif jalan");
        notificationService.latestNotificationProperty().addListener((obs, oldNotif, newNotif) -> {
            if (newNotif != null) {
                showToastNotification(newNotif);
                System.out.println("harusnya muncul");
            }
            else System.out.println("Emang gada notif ae");
        });
    }

    private void handleResponsiveLayout(double width) {
        Platform.runLater(() -> {
            String newLayout = width <= MOBILE_BREAKPOINT ? "mobile" : "desktop";
            
            if (!newLayout.equals(currentLayout)) {
                currentLayout = newLayout;
                
                if (newLayout.equals("mobile")) {
                    // Show topbar, hide sidebar
                    if (sidebarController != null && sidebarController.sidebarRoot != null) {
                        sidebarController.sidebarRoot.setVisible(false);
                        sidebarController.sidebarRoot.setManaged(false);
                    }
                    if (topbarController != null && topbarController.topbarRoot != null) {
                        topbarController.topbarRoot.setVisible(true);
                        topbarController.topbarRoot.setManaged(true);
                    }
                    System.out.println("📱 Courier Dashboard: Switched to mobile - showing topbar");
                } else {
                    // Show sidebar, hide topbar
                    if (sidebarController != null && sidebarController.sidebarRoot != null) {
                        sidebarController.sidebarRoot.setVisible(true);
                        sidebarController.sidebarRoot.setManaged(true);
                    }
                    if (topbarController != null && topbarController.topbarRoot != null) {
                        topbarController.topbarRoot.setVisible(false);
                        topbarController.topbarRoot.setManaged(false);
                    }
                    System.out.println("🖥️ Courier Dashboard: Switched to desktop - showing sidebar");
                }
            }
        });
    }

    private void handleNavigation(String navItem) {
        System.out.println("📍 Courier Navigation: " + navItem);
        
        // ✅ Sync selection between sidebar and topbar
        if (sidebarController != null) {
            sidebarController.selectNavigationItem(navItem);
        }
        if (topbarController != null) {
            topbarController.selectNavigationItem(navItem);
        }
        
        // ✅ For courier, probably only Dashboard is available
        // But you can add more cases if needed
        switch (navItem) {
            case "Dashboard":
                // Already showing dashboard
                break;
            default:
                System.out.println("⚠️ Navigation item not available for courier: " + navItem);
                // Stay on dashboard
        }
    }

    private void showToastNotification(Notification notification) {
        System.out.println("Tes Notification: " + notification.getTitle() + " - " + notification.getMessage());
        Stage toastStage = new Stage();
        toastStage.initOwner(root.getScene().getWindow());
        toastStage.setResizable(false);
        toastStage.initStyle(StageStyle.TRANSPARENT);

        StackPane rootPane = new StackPane();
        rootPane.setStyle("-fx-background-radius: 8; -fx-background-color: rgba(23, 23, 23, 0.85); -fx-padding: 15px;");
        
        Text text = new Text(notification.getTitle() + "\n" + notification.getMessage());
        text.setFill(Color.WHITE);
        rootPane.getChildren().add(text);

        Scene scene = new Scene(rootPane);
        scene.setFill(Color.TRANSPARENT);
        toastStage.setScene(scene);

        // Atur posisi di pojok kanan atas
        javafx.geometry.Rectangle2D screenBounds = javafx.stage.Screen.getPrimary().getVisualBounds();
        toastStage.setX(screenBounds.getMaxX() - 350 - 10);
        toastStage.setY(screenBounds.getMinY() + 10);
        
        toastStage.show();

        // Transisi untuk menghilangkan popup setelah beberapa detik
        PauseTransition delay = new PauseTransition(Duration.seconds(7));
        delay.setOnFinished(event -> toastStage.close());
        delay.play();
    }
    
    private void setupFilters() {
        // Setup status filter
        statusFilter.setItems(FXCollections.observableArrayList(
            "All Status", "PENDING", "PROCESSING", "AWAITING COURIER", 
            "SHIPPED", "ARRIVED", "FAILED"
        ));
        statusFilter.setValue("All Status");
        
        // Add listeners
        statusFilter.setOnAction(e -> applyFilters());
        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilters());
    }

    private void applyFilters() {
        if (filteredShipments == null) return;
        
        filteredShipments.setPredicate(shipment -> {
            // Status filter
            if (!statusFilter.getValue().equals("All Status")) {
                if (!shipment.getStatus().getDisplayName().contains(statusFilter.getValue())) {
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

    private void setupTable() {
        if (shipmentTable == null) {
            System.err.println("❌ shipmentTable is null!");
            return;
        }
        
        shipmentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        // Setup basic columns
        trackingNumberColumn.setCellValueFactory(data -> 
            new SimpleStringProperty(data.getValue().getNoResi()));
        receiverColumn.setCellValueFactory(data -> 
            new SimpleStringProperty(data.getValue().getReceiver()));
        addressColumn.setCellValueFactory(data -> 
            new SimpleStringProperty(data.getValue().getDestAddress()));
    
        // ✅ Status column shows just the status display name as text
        statusColumn.setCellValueFactory(data -> 
            new SimpleStringProperty(data.getValue().getStatus().getDisplayName()));
        statusColumn.setCellFactory(column -> new TableCell<Shipment, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label statusLabel = new Label(status);
                    switch (status) {
                        case "PENDING":
                            statusLabel.getStyleClass().add("status-pending");
                            break;
                        case "PROCESSING":
                            statusLabel.getStyleClass().add("status-processing");
                            break;
                        case "AWAITING COURIER":
                            statusLabel.getStyleClass().add("status-awaiting-courier");
                            break;
                        case "SHIPPED":
                            statusLabel.getStyleClass().add("status-shipped");
                            break;
                        case "ARRIVED":
                            statusLabel.getStyleClass().add("status-arrived");
                            break;
                        case "FAILED":
                            statusLabel.getStyleClass().add("status-failed");
                            break;
                        default:
                            break;
                    }
                    setGraphic(statusLabel);
                    setText(null);
                }
            }
        });
    
        // ✅ Action column has ComboBox + Update button
        actionColumn.setCellValueFactory(data -> 
            new SimpleObjectProperty<>(data.getValue()));
        actionColumn.setCellFactory(createActionCellFactory());
        
        // Set items
        shipmentTable.setItems(shipmentList);
        
        System.out.println("✅ Table setup completed");
    }
    
    // ✅ UPDATED: Action column with ComboBox and Update button
    private Callback<TableColumn<Shipment, Shipment>, TableCell<Shipment, Shipment>> createActionCellFactory() {
        return column -> new TableCell<Shipment, Shipment>() {
            private final ComboBox<ShipmentStatus> statusComboBox = new ComboBox<>();
            private final Button saveButton = new Button("Update");
            private final HBox container = new HBox(5);
            
            {
                // Setup ComboBox to show display names
                statusComboBox.setPrefWidth(150);
                
                // ✅ Custom cell factory to show display names in dropdown
                statusComboBox.setCellFactory(listView -> new ListCell<ShipmentStatus>() {
                    @Override
                    protected void updateItem(ShipmentStatus status, boolean empty) {
                        super.updateItem(status, empty);
                        if (empty || status == null) {
                            setText(null);
                        } else {
                            setText(status.getDisplayName()); // Show display name
                        }
                    }
                });
                
                // ✅ Custom button cell to show display name when selected
                statusComboBox.setButtonCell(new ListCell<ShipmentStatus>() {
                    @Override
                    protected void updateItem(ShipmentStatus status, boolean empty) {
                        super.updateItem(status, empty);
                        if (empty || status == null) {
                            setText(null);
                        } else {
                            setText(status.getDisplayName()); // Show display name
                        }
                    }
                });

                statusComboBox.getStyleClass().add("text-sm");
                statusComboBox.getStyleClass().addAll("custom-combo-box, filter-combo-box");
                
                // Setup button
                saveButton.getStyleClass().addAll("action-button", "btn-medium");
                saveButton.setOnAction(event -> updateShipmentStatus(getItem()));
                
                // Setup container
                container.getChildren().addAll(statusComboBox, saveButton);
                container.setStyle("-fx-alignment: center-left;");
            }
            
            @Override
            protected void updateItem(Shipment shipment, boolean empty) {
                super.updateItem(shipment, empty);
                
                if (empty || shipment == null) {
                    setGraphic(null);
                    setText(null);
                    // Remove from map if exists
                    statusComboBoxMap.entrySet().removeIf(entry -> entry.getValue() == statusComboBox);
                } else {
                    // Store ComboBox reference for this shipment
                    statusComboBoxMap.put(shipment, statusComboBox);
                    
                    // Clear and populate status options based on current status
                    populateStatusOptions(shipment);
                    
                    // Set current status as selected
                    statusComboBox.setValue(shipment.getStatus());
                    
                    // Enable/disable button based on whether shipment can be updated
                    boolean canUpdate = canUpdateShipmentStatus(shipment);
                    saveButton.setDisable(!canUpdate);
                    
                    setGraphic(container);
                    setText(null);
                }
            }
            
            private void populateStatusOptions(Shipment shipment) {
                statusComboBox.getItems().clear();
                
                // Add available statuses based on current status
                ShipmentStatus currentStatus = shipment.getStatus();
                
                switch (currentStatus) {
                    case SHIPMENT_PENDING:
                        statusComboBox.getItems().addAll(
                            ShipmentStatus.SHIPMENT_PENDING,
                            ShipmentStatus.SHIPMENT_PROCESSING
                        );
                        break;
                    case SHIPMENT_AWAITING_COURIER:
                        statusComboBox.getItems().addAll(
                            ShipmentStatus.SHIPMENT_AWAITING_COURIER,
                            ShipmentStatus.SHIPMENT_SHIPPED
                        );
                        break;
                    case SHIPMENT_PROCESSING:
                        statusComboBox.getItems().addAll(
                            ShipmentStatus.SHIPMENT_PROCESSING,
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
                        // For other statuses, only show the current status (read-only)
                        statusComboBox.getItems().add(currentStatus);
                        statusComboBox.setDisable(true);
                        break;
                }
                
                // Enable/disable ComboBox based on available options
                if (statusComboBox.getItems().size() <= 1) {
                    statusComboBox.setDisable(true);
                } else {
                    statusComboBox.setDisable(false);
                }
            }
            
            private boolean canUpdateShipmentStatus(Shipment shipment) {
                ShipmentStatus currentStatus = shipment.getStatus();
                return currentStatus != ShipmentStatus.SHIPMENT_ARRIVED &&
                        currentStatus != ShipmentStatus.SHIPMENT_FAILED;  // cuma 2 doang yg gbs diubah kurir jdnya ya gini ae biar optimized
            }

            private String getStatusMessage(ShipmentStatus status) {
                switch (status) {
                    case SHIPMENT_PENDING:
                        return "Waiting for courier confirmation";
                    case SHIPMENT_PROCESSING:
                        return "Couries has confirmed, processing shipment";
                    case SHIPMENT_AWAITING_COURIER:
                        return "Waiting for courier to pick up shipment";
                    case SHIPMENT_SHIPPED:
                        return "Courier has picked up shipment, shipment in transit";
                    case SHIPMENT_ARRIVED:
                        return "Shipment has arrived at destination";
                    case SHIPMENT_FAILED:
                        return "Shipment failed to deliver";
                    default:
                        return "Unknown status";
                }
            }
            
            private void updateShipmentStatus(Shipment shipment) {
                // Get the new status from the ComboBox
                ShipmentStatus newStatus = statusComboBox.getValue();
                
                if (newStatus != null && newStatus != shipment.getStatus()) {
                    try {
                        String message = getStatusMessage(newStatus);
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
                } else {
                    showAlert(Alert.AlertType.WARNING, "No Change", 
                        "Please select a different status before updating.");
                }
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
        if (filteredShipments == null || filteredShipments.isEmpty()) {
            shipmentList.clear();
            if (shipmentTable != null) {
                shipmentTable.setItems(FXCollections.observableArrayList());
            }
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
                    System.out.println("Dashboard CSS loaded successfully!!");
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

            updateStats(shipments);
            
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

    private void updateStats(List<Shipment> shipments) {
        int total = shipments.size();
        int idle = (int) shipments.stream().filter(s -> (s.getStatus() == ShipmentStatus.SHIPMENT_AWAITING_COURIER || s.getStatus() == ShipmentStatus.SHIPMENT_PROCESSING)).count();
        int delivered = (int) shipments.stream().filter(s -> s.getStatus() == ShipmentStatus.SHIPMENT_ARRIVED).count();
        int failed = (int) shipments.stream().filter(s -> s.getStatus() == ShipmentStatus.SHIPMENT_FAILED).count();
        totalShipmentsLabel.setText(String.valueOf(total));
        idleShipmentsLabel.setText(String.valueOf(idle));
        deliveredShipmentsLabel.setText(String.valueOf(delivered));
        failedShipmentsLabel.setText(String.valueOf(failed));
        System.out.println("Stats updated: Total=" + total + ", Idle=" + idle + ", Delivered=" + delivered + ", Failed=" + failed);
    }
}