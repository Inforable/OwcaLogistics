package com.owca.logistics.controller;

import com.owca.logistics.App;
import com.owca.logistics.config.FXMLSceneManager;
import com.owca.logistics.config.ServiceRegistry;
import com.owca.logistics.model.Admin;
import com.owca.logistics.model.Courier;
import com.owca.logistics.model.User;
import com.owca.logistics.service.AuthenticationService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;

public class LoginController {
    @FXML private ScrollPane mainScrollPane;
    @FXML private VBox selectionPane;
    @FXML private VBox courierPane, adminPane;
    @FXML private TextField fullNameField, userField;
    @FXML private PasswordField passField;
    @FXML private VBox headerSection;
    @FXML private HBox cardsContainer;
    @FXML private VBox cardsContainerWrapper;

    private AuthenticationService authService;
    private String currentLayout = "";
    private List<Node> cardNodes;

    private static final double TABLET_BREAKPOINT = 900;
    private static final double MOBILE_BREAKPOINT = 600;

    @FXML
    private void initialize() {
        authService = ServiceRegistry.getAuthService();
        
        if (cardsContainer != null) {
            cardNodes = new ArrayList<>(cardsContainer.getChildren());
        }
        
        setupResponsiveLayout();
        
        // Safe window listener setup
        Platform.runLater(this::setupWindowListeners);
    }

    private void setupResponsiveLayout() {
        if (mainScrollPane != null) {
            mainScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            mainScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            mainScrollPane.setFitToWidth(true);
        }
    }
    
    // Safe window listener setup with retry
    private void setupWindowListeners() {
        try {
            if (selectionPane.getScene() != null && selectionPane.getScene().getWindow() != null) {
                Stage stage = (Stage) selectionPane.getScene().getWindow();
                
                stage.widthProperty().addListener((obs, oldVal, newVal) -> {
                    handleResize(newVal.doubleValue(), stage.getHeight());
                });
                stage.heightProperty().addListener((obs, oldVal, newVal) -> {
                    handleResize(stage.getWidth(), newVal.doubleValue());
                });
                
                handleResize(stage.getWidth(), stage.getHeight());
                
            } else {
                // Retry after 50ms if scene not ready
                Platform.runLater(() -> {
                    try {
                        Thread.sleep(50);
                        setupWindowListeners();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            }
        } catch (Exception e) {
            // Silently fail - responsive layout isn't critical
        }
    }
    
    private void handleResize(double width, double height) {
        Platform.runLater(() -> {
            updateLayoutForWidth(width);
            updateLayoutForHeight(height);
        });
    }
    
    private void updateLayoutForWidth(double width) {
        if (cardsContainerWrapper == null || cardNodes == null) return;
        
        String newLayout = width <= MOBILE_BREAKPOINT ? "mobile" : 
                          width <= TABLET_BREAKPOINT ? "compact" : "desktop";
        
        if (!newLayout.equals(currentLayout)) {
            currentLayout = newLayout;
            
            cardsContainerWrapper.getChildren().clear();
            
            if (newLayout.equals("mobile")) {
                System.out.println("📱 Switching to VERTICAL mobile layout");
                
                VBox vbox = new VBox(24);
                vbox.setAlignment(javafx.geometry.Pos.CENTER);
                vbox.getStyleClass().addAll("cards-container", "mobile");
                vbox.setId("cardsContainer");
                vbox.getChildren().addAll(cardNodes);
                
                applyResponsiveClasses("mobile");
                cardsContainerWrapper.getChildren().add(vbox);
                
            } else {
                System.out.println("🖥️ Switching to HORIZONTAL layout");
                
                HBox hbox = new HBox(newLayout.equals("compact") ? 28 : 32);
                hbox.setAlignment(javafx.geometry.Pos.CENTER);
                hbox.getStyleClass().add("cards-container");
                if (newLayout.equals("compact")) {
                    hbox.getStyleClass().add("compact");
                }
                hbox.setId("cardsContainer");
                hbox.getChildren().addAll(cardNodes);
                
                applyResponsiveClasses(newLayout);
                cardsContainerWrapper.getChildren().add(hbox);
            }
        }
    }
    
    private void applyResponsiveClasses(String layout) {
        if (selectionPane != null) {
            selectionPane.getStyleClass().removeAll("compact", "mobile");
            if (!layout.equals("desktop")) {
                selectionPane.getStyleClass().add(layout);
            }
        }
        
        if (headerSection != null) {
            headerSection.getStyleClass().removeAll("compact", "mobile");
            if (!layout.equals("desktop")) {
                headerSection.getStyleClass().add(layout);
            }
        }
        
        if (cardNodes != null) {
            cardNodes.forEach(node -> {
                node.getStyleClass().removeAll("compact", "mobile");
                if (!layout.equals("desktop")) {
                    node.getStyleClass().add(layout);
                }
            });
        }
    }
    
    private void updateLayoutForHeight(double height) {
        if (mainScrollPane == null) return;
        
        if (height < 700) {
            mainScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        } else {
            mainScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        }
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
        courierPane.setVisible(false);
        adminPane.setVisible(false);
        selectionPane.setVisible(true);
        
        if (fullNameField != null) fullNameField.clear();
        if (userField != null) userField.clear();
        if (passField != null) passField.clear();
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
            ServiceRegistry.getNotificationService().startChecking();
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
        System.out.println("  Last Login      : " + user.getLastLogin());
        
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
        if (fullNameField != null) fullNameField.clear();
        if (userField != null) userField.clear();
        if (passField != null) passField.clear();
    }
    
    private void showAlert(String title, String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg);
        a.setTitle(title);
        a.setHeaderText(null);
        a.showAndWait();
    }
}