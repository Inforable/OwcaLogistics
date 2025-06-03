package com.owca.logistics.controller;

import com.owca.logistics.App;
import com.owca.logistics.config.FXMLSceneManager;
import com.owca.logistics.datastore.IDataStoreAdapter;
import com.owca.logistics.datastore.JsonDataStoreAdapter;
import com.owca.logistics.model.Admin;
import com.owca.logistics.model.Courier;
import com.owca.logistics.model.User;
import com.owca.logistics.repository.IUserRepository;
import com.owca.logistics.repository.UserRepository;
import com.owca.logistics.service.AuthenticationService;
import java.time.LocalDateTime;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class LoginController {
    @FXML private VBox selectionPane;
    @FXML private VBox courierPane, adminPane;
    @FXML private TextField fullNameField, userField;
    @FXML private PasswordField passField;

    private AuthenticationService authService;

    @FXML
    private void initialize() {
        // setup service
        IDataStoreAdapter<User> adapter = new JsonDataStoreAdapter<>();
        IUserRepository repo = new UserRepository(adapter);
        authService = AuthenticationService.getInstance(repo);

        // initial view state
        selectionPane.setVisible(true);
        courierPane.setVisible(false);
        adminPane.setVisible(false);
    }

    @FXML
    private void onCourierSelect() {
        selectionPane.setVisible(false);
        courierPane.setVisible(true);
    }

    @FXML
    private void onAdminSelect() {
        selectionPane.setVisible(false);
        adminPane.setVisible(true);
    }

    @FXML
    private void onBackToSelection() {
        // Hide both forms and show selection
        courierPane.setVisible(false);
        adminPane.setVisible(false);
        selectionPane.setVisible(true);
        
        // Clear any entered data
        fullNameField.clear();
        userField.clear();
        passField.clear();
    }

    @FXML
    private void onCourierLogin() {
        String fullname = fullNameField.getText().trim();
        if (fullname.isEmpty()) {
            showAlert("Error", "Please enter full name");
            return;
        }
        boolean ok = authService.loginCourier(fullname);
        if (ok) {
            navigateToDashboard(authService.getCurrentUser());
        } else {
            showAlert("Login Failed", "Courier not found");
        }
    }

    @FXML
    private void onAdminLogin() {
        String username = userField.getText().trim();
        String password = passField.getText();
        if (username.isEmpty() || password.isEmpty()) {
            showAlert("Error", "Username and password are required");
            return;
        }
        boolean ok = authService.loginAdmin(username, password);
        if (ok) {
            navigateToDashboard(authService.getCurrentUser());
        } else {
            showAlert("Login Failed", "Invalid admin credentials");
        }
    }

    private void navigateToDashboard(User user) {
        // Debug info
        System.out.println("\n👤 User logged in successfully:");
        System.out.println("  userConcreteType: " + user.getUserConcreteType());
        System.out.println("  User ID         : " + user.getUserId());
        System.out.println("  Full Name       : " + user.getFullname());
        System.out.println("  Role            : " + user.getRole());
        System.out.println("  Last Login (pre): " + user.getLastLogin());

        // update lastLogin timestamp
        user.setLastLogin(LocalDateTime.now());
        System.out.println("  Last Login (now):  " + user.getLastLogin());

        // Navigate
        FXMLSceneManager mgr = new FXMLSceneManager(App.getPrimaryStage());
        if (user instanceof Admin) {
            Admin admin = (Admin) user;
            System.out.println("  Admin Username:    " + admin.getUsername());
            mgr.showAdminDashboard();
        } else {
            Courier c = (Courier) user;
            System.out.println("  Courier Gender   : " + c.getGender());
            System.out.println("  Courier BirthDate: " + c.getBirthDate());
            System.out.println("  Profile Pic Path : " + c.getProfilPicPath());
            mgr.showCourierDashboard();
        }

        // Clear form
        fullNameField.clear();
        userField.clear();
        passField.clear();
    }

    private void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg);
        a.setTitle(title);
        a.setHeaderText(null);
        a.showAndWait();
    }
}