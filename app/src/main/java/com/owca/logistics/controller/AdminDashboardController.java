package com.owca.logistics.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.TableView;
import com.owca.logistics.model.Courier;
import com.owca.logistics.component.HeaderController;
import com.owca.logistics.component.SidebarController;
import com.owca.logistics.component.TopbarController;
import com.owca.logistics.model.Shipment;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import com.owca.logistics.plugin.IAdminDashboardPlugin;
import com.owca.logistics.plugin.PluginManager;
import com.owca.logistics.controller.NavigationController;
import com.owca.logistics.controller.CourierTablePreviewController;

public class AdminDashboardController implements NavigationController {
    
    @FXML private HeaderController headerController;
    @FXML private SidebarController sidebarController;
    @FXML private TopbarController topbarController;
    @FXML private StackPane contentArea;
    @FXML private VBox defaultContent;
    @FXML private StackPane tableCarousel;
    @FXML private StackPane pluginCarousel;

    // ✅ RESPONSIVE CONTROL
    private String currentLayout = "";
    private static final double MOBILE_BREAKPOINT = 768;
    
    // Keep reference to current content controller for navigation
    private ShipmentManagementContentController currentShipmentController;
    @FXML private CourierTablePreviewController courierPreviewController;

    private final List<Node> tableViews = new ArrayList<>();
    private int currentTableIndex = 0;

    private final List<Node> pluginViews = new ArrayList<>();
    private int currentPluginIndex = 0;
    
    @FXML
    private void initialize() {
        // Set header title
        if (headerController != null) {
            headerController.setDashboardTitle("👑 Admin Dashboard");
        }
        
        // SETUP BOTH SIDEBAR AND TOPBAR
        if (sidebarController != null) {
            sidebarController.setSidebarTitle("Admin Panel");
            sidebarController.setOnNavigationSelected(this::handleNavigation);
        }
        
        if (topbarController != null) {
            topbarController.setTopbarTitle("Admin Panel");
            topbarController.setOnNavigationSelected(this::handleNavigation);
        }
        
        // Load CSS after scene is fully initialized
        Platform.runLater(() -> {
            loadDashboardCSS();
            loadTablePreviews();
            loadPluginPreviews();
            setupResponsiveLayout();
        });
        
        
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
                    System.out.println("Dashboard CSS loaded successfully!");
                }
            } else {
                System.err.println("Scene not available yet for CSS loading");
            }
        } catch (Exception e) {
            System.err.println("Failed to load dashboard CSS: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void setupResponsiveLayout() {
        if (contentArea.getScene() != null && contentArea.getScene().getWindow() != null) {
            Stage stage = (Stage) contentArea.getScene().getWindow();
            
            stage.widthProperty().addListener((obs, oldVal, newVal) -> {
                handleResponsiveLayout(newVal.doubleValue());
            });
            
            // Initial check
            handleResponsiveLayout(stage.getWidth());
        } else {
            Platform.runLater(this::setupResponsiveLayout);
        }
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
                    System.out.println("📱 Switched to mobile - showing topbar");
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
                    System.out.println("🖥️ Switched to desktop - showing sidebar");
                }
            }
        });
    }
    
    // ✅ UNIFIED: Handle navigation from both sidebar and topbar
    private void handleNavigation(String navItem) {
        System.out.println("📍 Navigating to: " + navItem);
        
        // ✅ Sync selection between sidebar and topbar
        if (sidebarController != null) {
            sidebarController.selectNavigationItem(navItem);
        }
        if (topbarController != null) {
            topbarController.selectNavigationItem(navItem);
        }
        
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
        loadPluginPreviews();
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

    @FXML
    private void showNextTable() {
        if (!tableViews.isEmpty()) {
            currentTableIndex = (currentTableIndex + 1) % tableViews.size();
            updateTableCarousel();
        }
    }

    @FXML
    private void showPreviousTable() {
        if (!tableViews.isEmpty()) {
            currentTableIndex = (currentTableIndex - 1 + tableViews.size()) % tableViews.size();
            updateTableCarousel();
        }
    }

    @FXML
    private void showNextPlugin() {
        if (!pluginViews.isEmpty()) {
            currentPluginIndex = (currentPluginIndex + 1) % pluginViews.size();
            updatePluginCarousel();
        }
    }

    @FXML
    private void showPreviousPlugin() {
        if (!pluginViews.isEmpty()) {
            currentPluginIndex = (currentPluginIndex - 1 + pluginViews.size()) % pluginViews.size();
            updatePluginCarousel();
        }
    }

    private void updateTableCarousel() {
        tableCarousel.getChildren().setAll(tableViews.get(currentTableIndex));
    }

    private void updatePluginCarousel() {
        if (!pluginViews.isEmpty()) {
            pluginCarousel.getChildren().setAll(pluginViews.get(currentPluginIndex));
        } else {
            pluginCarousel.getChildren().clear(); // Kosongkan carousel jika tidak ada plugin
        }
    }
    private void loadTablePreviews() {
        try {
            FXMLLoader courierLoader = new FXMLLoader(getClass().getResource("/fxml/CourierTablePreview.fxml"));
            Node courierPreviewRoot = courierLoader.load(); // Ini adalah VBox
            CourierTablePreviewController previewController = courierLoader.getController();
            previewController.loadRecentCouriers();

            // Atur column resize policy pada TableView di controller
            previewController.getCourierTable().setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

            tableViews.add(courierPreviewRoot);

           
            FXMLLoader shipmentLoader = new FXMLLoader(getClass().getResource("/fxml/ShipmentTablePreview.fxml"));
            Node shipmentPreviewRoot = shipmentLoader.load();
            ShipmentTablePreviewController shipmentPreviewController = shipmentLoader.getController();
            shipmentPreviewController.loadRecentShipments();
            shipmentPreviewController.getShipmentTable().setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

            tableViews.add(shipmentPreviewRoot);


            FXMLLoader parcelLoader = new FXMLLoader(getClass().getResource("/fxml/ParcelTablePreview.fxml"));
            Node parcelPreviewRoot = parcelLoader.load();
            ParcelTablePreviewController parcelPreviewController = parcelLoader.getController();
            parcelPreviewController.loadRecentParcels();
            parcelPreviewController.getParcelTable().setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

            tableViews.add(parcelPreviewRoot);

            
            currentTableIndex = 0;
            updateTableCarousel();
        } catch (IOException e) {
            System.err.println("Failed to load courier table preview: " + e.getMessage());
        }
    }

    private void loadPluginPreviews() {
        try {
            pluginViews.clear();
            PluginManager.getInstance().loadPlugins();
            List<IAdminDashboardPlugin> plugins = PluginManager.getInstance().getAdminDashboardPlugins();
            for (IAdminDashboardPlugin plugin : plugins) {
                Node pluginUI = plugin.getAdminDashboardUI();
                if (pluginUI != null) {
                    pluginViews.add(pluginUI);
                }
            }
            currentPluginIndex = 0;
            updatePluginCarousel();
            // AdminDashboardController.java
            System.out.println("Jumlah plugin dashboard: " + plugins.size());
            for (IAdminDashboardPlugin plugin : plugins) {
                System.out.println("Plugin dashboard: " + plugin.getDescriptor().getName());
            }
        } catch (Exception e) {
            System.err.println("Failed to load plugin: " + e.getMessage());
        }
    }

}