package com.owca.logistics.config;

/**
 * Application properties and configuration constants
 */
public class AppProperties {
    
    // Window Configuration
    public static final double WINDOW_WIDTH = 1280;  // Reduced from 1440
    public static final double WINDOW_HEIGHT = 720;  // Reduced from 1080
    public static final double MIN_WINDOW_WIDTH = 800;
    public static final double MIN_WINDOW_HEIGHT = 600; // Reduced from 800
    public static final boolean WINDOW_RESIZABLE = true;
    
    // Application Information
    public static final String APP_TITLE = "OWCA Logistics Management System";
    public static final String APP_VERSION = "1.0.0";
    public static final String APP_AUTHOR = "ZZZ";
    
    // Scene Titles
    public static final String LOGIN_TITLE = "Login - OWCA Logistics";
    public static final String ADMIN_DASHBOARD_TITLE = "Admin Dashboard - OWCA Logistics";
    public static final String COURIER_DASHBOARD_TITLE = "Courier Dashboard - OWCA Logistics";
    
    // File Paths
    public static final String CSS_PATH_LOGIN = "/css/login.css";
    public static final String CSS_PATH_ADMIN = "/css/admin-dashboard.css";
    public static final String CSS_PATH_COURIER = "/css/courier-dashboard.css";
    
    // FXML Paths
    public static final String FXML_LOGIN = "/fxml/LoginView.fxml";
    public static final String FXML_ADMIN_DASHBOARD = "/fxml/AdminDashboardView.fxml";
    public static final String FXML_COURIER_DASHBOARD = "/fxml/CourierDashboardView.fxml";
    public static final String FXML_SHIPMENT_MANAGEMENT = "/fxml/ShipmentManagementView.fxml";
    public static final String FXML_NEW_SHIPMENT = "/fxml/NewShipmentView.fxml";
    public static final String FXML_COURIER_MANAGEMENT = "/fxml/CourierManagementView.fxml";
    
    private AppProperties() {
        // Utility class - prevent instantiation
    }
}