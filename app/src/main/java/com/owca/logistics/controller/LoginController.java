package com.owca.logistics.controller;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Button;
import javafx.scene.control.Alert;
import com.owca.logistics.config.FXMLSceneManager;
import com.owca.logistics.service.AuthenticationService;
import com.owca.logistics.repository.IUserRepository;
import com.owca.logistics.repository.UserRepository;
import com.owca.logistics.datastore.IDataStoreAdapter;
import com.owca.logistics.datastore.JsonDataStoreAdapter; // Assuming you have this
import com.owca.logistics.enums.UserRole;
import com.owca.logistics.model.User;
import com.owca.logistics.model.Admin;
import com.owca.logistics.model.Courier;
import com.owca.logistics.App;
import java.time.LocalDateTime;

public class LoginController {
    
    @FXML
    private TextField usernameField;
    
    @FXML
    private PasswordField passwordField;
    
    @FXML
    private Button loginButton;
    
    // Service layer - handles authentication logic
    private AuthenticationService authService;
    
    /**
     * Initialize controller - set up services
     */
    @FXML
    private void initialize() {
        // Create data store adapter for User entities
        IDataStoreAdapter<User> dataStoreAdapter = new JsonDataStoreAdapter<>();
        
        // Initialize user repository with the adapter
        IUserRepository userRepository = new UserRepository(dataStoreAdapter);
        
        // Initialize authentication service
        authService = AuthenticationService.getInstance(userRepository);
    }
    
    @FXML
    private void handleLogin() {
        String usernameInput = usernameField.getText().trim();
        String passwordInput = passwordField.getText();
        
        // UI validation
        if (usernameInput.isEmpty()) {
            showAlert("Error", "Please enter a username or full name");
            return;
        }
        
        try {
            User authenticatedUser = null;
            
            // Try admin login first (if password is provided)
            if (!passwordInput.isEmpty()) {
                authenticatedUser = attemptAdminLogin(usernameInput, passwordInput);
            }
            
            // If admin login failed or no password provided, try courier login by fullname
            if (authenticatedUser == null) {
                authenticatedUser = attemptCourierLogin(usernameInput);
            }
            
            if (authenticatedUser != null) {
                handleSuccessfulLogin(authenticatedUser);
            } else {
                showAlert("Login Failed", 
                    "Invalid credentials. Please check your username/password or full name.");
            }
            
        } catch (Exception e) {
            showAlert("Error", "Login failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Attempt admin login using username and password
     */
    private User attemptAdminLogin(String username, String password) {
        try {
            boolean loginSuccess = authService.loginAdmin(username, password);
            if (loginSuccess) {
                User currentUser = authService.getCurrentUser();
                if (currentUser instanceof Admin) {
                    // Update last login time
                    currentUser.setLastLogin(LocalDateTime.now());
                    return currentUser;
                }
            }
        } catch (Exception e) {
            System.err.println("Admin login failed: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Attempt courier login using full name
     */
    private User attemptCourierLogin(String fullname) {
        try {
            boolean loginSuccess = authService.loginCourier(fullname);
            if (loginSuccess) {
                User currentUser = authService.getCurrentUser();
                if (currentUser instanceof Courier) {
                    // Update last login time
                    currentUser.setLastLogin(LocalDateTime.now());
                    return currentUser;
                }
            }
        } catch (Exception e) {
            System.err.println("Courier login failed: " + e.getMessage());
        }
        return null;
    }
    
    /**
     * Handle successful login - navigate to appropriate dashboard
     */
    private void handleSuccessfulLogin(User user) {
        System.out.println("👤 User logged in successfully:");
        System.out.println("  User ID: " + user.getUserId());
        System.out.println("  Full Name: " + user.getFullname());
        System.out.println("  Role: " + user.getRole());
        System.out.println("  Last Login: " + user.getLastLogin());
        
        FXMLSceneManager sceneManager = new FXMLSceneManager(App.getPrimaryStage());
        
        // Navigate based on user role
        switch (user.getRole()) {
            case ADMIN:
                Admin admin = (Admin) user;
                System.out.println("  Admin Username: " + admin.getUsername());
                sceneManager.showAdminDashboard();
                break;
                
            case COURIER:
                Courier courier = (Courier) user;
                System.out.println("  Courier Gender: " + courier.getGender());
                System.out.println("  Courier Birth Date: " + courier.getBirthDate());
                System.out.println("  Profile Pic: " + courier.getProfilPicPath());
                sceneManager.showCourierDashboard();
                break;
                
            default:
                showAlert("Error", "Unknown user role: " + user.getRole());
                return;
        }
        
        // Clear form after successful login
        clearForm();
    }
    
    /**
     * Clear login form
     */
    private void clearForm() {
        usernameField.clear();
        passwordField.clear();
    }
    
    /**
     * Show alert dialog
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}