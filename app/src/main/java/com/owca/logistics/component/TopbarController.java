package com.owca.logistics.component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import com.owca.logistics.App;
import com.owca.logistics.config.FXMLSceneManager;
import com.owca.logistics.enums.UserRole;
import com.owca.logistics.model.Admin;
import com.owca.logistics.model.Courier;
import com.owca.logistics.model.User;
import com.owca.logistics.service.IAuthenticationService;
import com.owca.logistics.config.ServiceRegistry;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

public class TopbarController {

    @FXML public VBox topbarRoot;
    @FXML private Label topbarTitle;
    @FXML private Label usernameLabel;
    @FXML private Label fullnameLabel;
    @FXML private ImageView topbarProfileImage;
    @FXML private ImageView mobileUserProfileImage;

    // Mobile menu elements
    @FXML private Button hamburgerButton;
    @FXML private VBox mobileMenuContainer;
    @FXML private StackPane overlayBackground;

    // Navigation buttons
    @FXML private Button dashboardButton;
    @FXML private Button couriersButton;
    @FXML private Button deliveriesButton;
    @FXML private Button parcelsButton;
    @FXML private Button notificationsButton;
    @FXML private Button settingsButton;
    
    private UserRole role;
    private boolean isCourier = true; // failsafe so can't access admin
    private IAuthenticationService authService;
    private List<Button> navButtons = new ArrayList<>();
    
    // Mobile menu state
    private boolean isMobileMenuOpen = false;

    // Optional: a callback to notify the parent controller about navigation changes
    private Consumer<String> onNavigationSelected;

    @FXML
    public void initialize() {
        Platform.runLater(this::loadTopbarCSS);
        
        // Collect all navigation buttons
        collectNavigationButtons();

        // Initially select the Dashboard button
        if (!navButtons.isEmpty()) {
            selectButton(navButtons.get(0));
        }
        
        authService = ServiceRegistry.getAuthService();
        updateUserInfo();
        applyAccess();
    }

    // ✅ Collect navigation buttons for selection management
    private void collectNavigationButtons() {
        navButtons.clear();
        if (dashboardButton != null) navButtons.add(dashboardButton);
        if (couriersButton != null) navButtons.add(couriersButton);
        if (deliveriesButton != null) navButtons.add(deliveriesButton);
        if (parcelsButton != null) navButtons.add(parcelsButton);
        if (notificationsButton != null) navButtons.add(notificationsButton);
        if (settingsButton != null) navButtons.add(settingsButton);
    }

    // ✅ Apply access control based on user role
    private void applyAccess() {
        isCourier = role == UserRole.COURIER;

        setButtonVisibility(couriersButton, !isCourier);
        setButtonVisibility(deliveriesButton, !isCourier);
        setButtonVisibility(parcelsButton, !isCourier);
        setButtonVisibility(notificationsButton, !isCourier);
        setButtonVisibility(settingsButton, !isCourier);
    }

    private void setButtonVisibility(Button button, boolean visible) {
        if (button != null) {
            button.setVisible(visible);
            button.setManaged(visible);
        }
    }

    // ✅ Set topbar title
    public void setTopbarTitle(String title) {
        Platform.runLater(() -> {
            try {
                if (topbarTitle != null) {
                    topbarTitle.setText(title);
                }
            } catch (Exception e) {
                System.err.println("Error setting topbar title: " + e.getMessage());
            }
        });
    }
    
    // ✅ Toggle mobile menu
    @FXML
    private void toggleMobileMenu() {
        if (isMobileMenuOpen) {
            closeMobileMenu();
        } else {
            openMobileMenu();
        }
    }

    // ✅ Open mobile menu with animation
    private void openMobileMenu() {
        isMobileMenuOpen = true;
        
        // Show overlay background
        overlayBackground.setVisible(true);
        overlayBackground.setManaged(true);
        
        // Show mobile menu
        mobileMenuContainer.setVisible(true);
        mobileMenuContainer.setManaged(true);
        
        // Animate menu appearance
        FadeTransition fadeIn = new FadeTransition(Duration.millis(200), mobileMenuContainer);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        
        ScaleTransition scaleIn = new ScaleTransition(Duration.millis(200), mobileMenuContainer);
        scaleIn.setFromX(0.9);
        scaleIn.setFromY(0.9);
        scaleIn.setToX(1.0);
        scaleIn.setToY(1.0);
        
        fadeIn.play();
        scaleIn.play();
        
        System.out.println("📱 Mobile menu opened");
    }

    // ✅ Close mobile menu with animation
    @FXML
    private void closeMobileMenu() {
        if (!isMobileMenuOpen) return;
        
        isMobileMenuOpen = false;
        
        // Animate menu disappearance
        FadeTransition fadeOut = new FadeTransition(Duration.millis(150), mobileMenuContainer);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);
        
        ScaleTransition scaleOut = new ScaleTransition(Duration.millis(150), mobileMenuContainer);
        scaleOut.setFromX(1.0);
        scaleOut.setFromY(1.0);
        scaleOut.setToX(0.9);
        scaleOut.setToY(0.9);
        
        fadeOut.setOnFinished(e -> {
            mobileMenuContainer.setVisible(false);
            mobileMenuContainer.setManaged(false);
            overlayBackground.setVisible(false);
            overlayBackground.setManaged(false);
        });
        
        fadeOut.play();
        scaleOut.play();
        
        System.out.println("📱 Mobile menu closed");
    }
    
    // ✅ Handle navigation click
    @FXML
    private void handleNavigationClick(ActionEvent event) {
        Button clickedButton = (Button) event.getSource();
        String navItem = (String) clickedButton.getUserData();

        System.out.println("Topbar: " + navItem + " clicked!");

        // Update button selection style
        selectButton(clickedButton);

        // Close mobile menu after navigation
        closeMobileMenu();

        // Notify parent controller if a callback is set
        if (onNavigationSelected != null) {
            onNavigationSelected.accept(navItem);
        }
    }

    // ✅ Method to manage button selection styling
    private void selectButton(Button selectedButton) {
        for (Button button : navButtons) {
            button.pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("selected"), false);
        }
        selectedButton.pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("selected"), true);
    }

    // ✅ Handle user info click
    @FXML
    private void handleUserInfoClick(MouseEvent event) {
        // Create a context menu for user options
        ContextMenu userMenu = new ContextMenu();
        userMenu.getStyleClass().add("user-context-menu");
        
        MenuItem logoutMenuItem = new MenuItem("Logout");
        logoutMenuItem.setGraphic(createMenuIcon("/images/log-out.png"));
        logoutMenuItem.setOnAction(e -> confirmLogout());
        
        userMenu.getItems().addAll(logoutMenuItem);
        
        // Get the clicked element
        HBox userInfoPanel = (HBox) event.getSource();
        
        // Force layout calculation
        userInfoPanel.applyCss();
        userInfoPanel.layout();
        
        // Calculate position relative to the user info panel
        javafx.geometry.Bounds bounds = userInfoPanel.localToScreen(userInfoPanel.getBoundsInLocal());
        
        // Position menu below the topbar
        double menuX = bounds.getMinX();
        double menuY = bounds.getMaxY() + 5; // Below the topbar
        
        // Show at calculated position
        userMenu.show(userInfoPanel.getScene().getWindow(), menuX, menuY);
    }

    private ImageView createMenuIcon(String path) {
        try {
            ImageView icon = new ImageView(new Image(getClass().getResourceAsStream(path)));
            icon.setFitHeight(16);
            icon.setFitWidth(16);
            icon.setPreserveRatio(true);
            icon.setSmooth(true);
            return icon;
        } catch (Exception e) {
            System.err.println("Failed to load icon: " + path);
            return new ImageView(); // Return empty ImageView as fallback
        }
    }

    private void confirmLogout() {
        // Create confirmation dialog
        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Logout Confirmation");
        confirmDialog.setHeaderText("Are you sure you want to logout?");
        confirmDialog.setContentText("You will need to login again to access the system.");
        
        // Add styling to the dialog
        try {
            DialogPane dialogPane = confirmDialog.getDialogPane();
            dialogPane.getStylesheets().add(getClass().getResource("/css/dialogs.css").toExternalForm());
            dialogPane.getStyleClass().add("confirmation-dialog");
        } catch (Exception e) {
            System.err.println("Failed to load dialog CSS: " + e.getMessage());
        }
        
        // Show dialog and wait for response
        confirmDialog.showAndWait()
            .filter(response -> response == ButtonType.OK)
            .ifPresent(response -> handleLogout());
    }

    // ✅ Public method to allow parent controller to set a callback
    public void setOnNavigationSelected(Consumer<String> onNavigationSelected) {
        this.onNavigationSelected = onNavigationSelected;
    }

    // ✅ Public method to programmatically select a button
    public void selectNavigationItem(String itemText) {
        for (Button button : navButtons) {
            if (itemText.equals(button.getUserData())) {
                selectButton(button);
                return;
            }
        }
    }

    // ✅ Update user info from authentication service
    private void updateUserInfo() {
        User currentUser = authService.getCurrentUser();
        if (currentUser != null) {
            if (currentUser instanceof Admin) {
                Admin admin = (Admin) currentUser;
                if (usernameLabel != null) usernameLabel.setText(admin.getUsername());
                if (fullnameLabel != null) fullnameLabel.setText(admin.getFullname());
                if (topbarTitle != null) topbarTitle.setText("Admin Panel");
                role = admin.getRole();
                
                loadProfileImage("/images/admin_pfp.png");
                
            } else if (currentUser instanceof Courier) {
                Courier courier = (Courier) currentUser;
                if (fullnameLabel != null) fullnameLabel.setText(courier.getFullname());
                if (usernameLabel != null) usernameLabel.setText(courier.getUserId());
                if (topbarTitle != null) topbarTitle.setText("Courier Dashboard");
                role = courier.getRole();
                
                String profilePath = courier.getProfilPicPath();
                if (profilePath != null && !profilePath.isEmpty()) {
                    loadProfileImage(profilePath);
                } else {
                    loadProfileImage("/images/default-avatar.png");
                }
            }
        }
    }
    
    // ✅ Load profile image for both profile ImageViews
    private void loadProfileImage(String imagePath) {
        try {
            Image image;
            
            if (imagePath.startsWith("/")) {
                image = new Image(getClass().getResourceAsStream(imagePath), 32, 32, true, true);
            } else {
                image = new Image(imagePath, 32, 32, true, true);
            }
            
            // Set image for both profile views
            if (topbarProfileImage != null) {
                topbarProfileImage.setImage(image);
                applyCircularClip(topbarProfileImage);
            }
            
            if (mobileUserProfileImage != null) {
                Image largerImage = new Image(getClass().getResourceAsStream(imagePath), 36, 36, true, true);
                mobileUserProfileImage.setImage(largerImage);
                applyCircularClip(mobileUserProfileImage);
            }
            
        } catch (Exception e) {
            System.err.println("Failed to load profile image: " + imagePath);
            loadDefaultProfileImage();
        }
    }

    private void loadDefaultProfileImage() {
        try {
            Image defaultImg = new Image(getClass().getResourceAsStream("/images/default-avatar.png"), 32, 32, true, true);
            if (topbarProfileImage != null) {
                topbarProfileImage.setImage(defaultImg);
                applyCircularClip(topbarProfileImage);
            }
            if (mobileUserProfileImage != null) {
                mobileUserProfileImage.setImage(defaultImg);
                applyCircularClip(mobileUserProfileImage);
            }
        } catch (Exception ex) {
            System.err.println("Failed to load default image: " + ex.getMessage());
        }
    }

    private void applyCircularClip(ImageView imageView) {
        Platform.runLater(() -> {
            try {
                double radius = imageView.getFitWidth() / 2;
                javafx.scene.shape.Circle clip = new javafx.scene.shape.Circle();
                clip.setRadius(radius);
                clip.setCenterX(radius);
                clip.setCenterY(radius);
                imageView.setClip(clip);
            } catch (Exception e) {
                System.err.println("Failed to apply circular clip: " + e.getMessage());
            }
        });
    }
    
    // ✅ Handle logout
    @FXML
    private void handleLogout() {
        // Stop notification service if running
        if (ServiceRegistry.getNotificationService() != null) {
            ServiceRegistry.getNotificationService().stopChecking();
        }
        
        boolean success = authService.logout();
        if (success) {
            // Navigate back to login
            FXMLSceneManager sceneManager = new FXMLSceneManager(App.getPrimaryStage());
            sceneManager.showLoginView();
        }
    }

    // ✅ Load topbar CSS
    private void loadTopbarCSS() {
        try {
            if (topbarRoot != null && topbarRoot.getScene() != null) {
                String topbarCss = getClass().getResource("/css/topbar.css").toExternalForm();
                topbarRoot.getScene().getStylesheets().add(topbarCss);
                System.out.println("Topbar CSS loaded successfully");
            } else {
                Platform.runLater(this::loadTopbarCSS);
            }
        } catch (Exception e) {
            System.err.println("Failed to load topbar CSS: " + e.getMessage());
        }
    }
}