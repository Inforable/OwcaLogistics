package com.owca.logistics.component;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import com.owca.logistics.model.User;
import com.owca.logistics.model.Admin;
import com.owca.logistics.model.Courier;
import com.owca.logistics.service.AuthenticationService;
import com.owca.logistics.config.FXMLSceneManager;
import com.owca.logistics.config.ServiceRegistry;
import com.owca.logistics.App;

public class HeaderController {
    
    @FXML private HBox root;
    @FXML private Label dashboardTitle;
    @FXML private Label usernameLabel;
    @FXML private Label roleLabel;
    @FXML private ImageView profileImage;
    @FXML private Button logoutButton;
    
    private AuthenticationService authService;
    
    @FXML
    private void initialize() {
        // Load CSS after scene is ready
        Platform.runLater(this::loadDashboardCSS);
        
        // Get current user from authentication service
        authService = AuthenticationService.getInstance(null);
        updateUserInfo();
    }
    
    private void loadDashboardCSS() {
        try {
            if (dashboardTitle.getScene() != null) {
                String dashboardCss = getClass().getResource("/css/dashboard.css").toExternalForm();
                dashboardTitle.getScene().getStylesheets().add(dashboardCss);
                System.out.println("Dashboard CSS loaded successfully");
            }
        } catch (Exception e) {
            System.err.println("Failed to load dashboard CSS: " + e.getMessage());
        }
    }
    
    public void setDashboardTitle(String title) {
        dashboardTitle.setText(title);
    }
    
    private void updateUserInfo() {
        User currentUser = authService.getCurrentUser();
        if (currentUser != null) {
            // Set username
            if (currentUser instanceof Admin) {
                Admin admin = (Admin) currentUser;
                usernameLabel.setText(admin.getUsername());
                roleLabel.setText("Administrator");
            } else if (currentUser instanceof Courier) {
                Courier courier = (Courier) currentUser;
                usernameLabel.setText(courier.getFullname());
                roleLabel.setText("Courier");
                
                // Load courier profile picture if available
                if (courier.getProfilPicPath() != null) {
                    try {
                        Image profileImg = new Image(courier.getProfilPicPath());
                        profileImage.setImage(profileImg);
                    } catch (Exception e) {
                        // Keep default image if loading fails
                        System.err.println("Failed to load profile image: " + e.getMessage());
                    }
                }
            }
        }
    }
    
    @FXML
    private void handleLogout() {
        if (ServiceRegistry.getNotificationService() != null) {
            ServiceRegistry.getNotificationService().stopChecking();
        }
        // Logout user
        boolean success = authService.logout();
        if (success) {
            // Navigate back to login
            FXMLSceneManager sceneManager = new FXMLSceneManager(App.getPrimaryStage());
            sceneManager.showLoginView();
        }
    }
}