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

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;

public class SidebarController {

    @FXML private VBox sidebarRoot;
    @FXML private Label sidebarTitle;
    @FXML private Label usernameLabel;
    @FXML private Label fullnameLabel;
    @FXML private ImageView profileImage;
    @FXML private Button logoutButton;

    @FXML private Button dashboardButton;
    @FXML private Button couriersButton;
    @FXML private Button deliveriesButton;
    @FXML private Button routesButton;
    @FXML private Button vehiclesButton;
    @FXML private Button parcelsButton;
    @FXML private Button notificationsButton;
    @FXML private Button settingsButton;
    
    private UserRole role;
    private boolean isCourier = true; //failsafe so can't access admin
    private IAuthenticationService authService;
    // List to keep track of navigation buttons for selection management
    private List<Button> navButtons = new ArrayList<>();

    // Optional: a callback to notify the parent controller about navigation changes
    private Consumer<String> onNavigationSelected;

    @FXML
    public void initialize() {

        Platform.runLater(this::loadSidebarCSS);
        // Collect all navigation buttons
        // You might need to adjust this if your button structure is different (e.g., nested VBoxes)
        sidebarRoot.getChildren().forEach(node -> {
            if (node instanceof ScrollPane) {
                ScrollPane scrollPane = (ScrollPane) node;
                VBox content = (VBox) scrollPane.getContent();
                content.getChildren().forEach(child -> {
                    if (child instanceof Button && child.getStyleClass().contains("sidebar-nav-button")) {
                        navButtons.add((Button) child);
                    }
                });
            }
        });

        // Initially select the Dashboard button
        if (!navButtons.isEmpty()) {
            selectButton(navButtons.get(0));
            // Trigger initial selection if there's an immediate need to load content
            // handleNavigationClick(new ActionEvent(navButtons.get(0), null));
        }
        authService = ServiceRegistry.getAuthService();
        updateUserInfo();
        applyAccess();
    }

    private void applyAccess() {
        isCourier = role == UserRole.COURIER;

        couriersButton.setVisible(!isCourier);
        couriersButton.setManaged(!isCourier);
        
        deliveriesButton.setVisible(!isCourier);
        deliveriesButton.setManaged(!isCourier);
        
        routesButton.setVisible(!isCourier);
        routesButton.setManaged(!isCourier);
        
        vehiclesButton.setVisible(!isCourier);
        vehiclesButton.setManaged(!isCourier);
        
        parcelsButton.setVisible(!isCourier);
        parcelsButton.setManaged(!isCourier);
        
        notificationsButton.setVisible(!isCourier);
        notificationsButton.setManaged(!isCourier);
        
        settingsButton.setVisible(!isCourier);
        settingsButton.setManaged(!isCourier);
    }
    public void setSidebarTitle(String title) {
        // Add defensive programming
        Platform.runLater(() -> {
            try {
                if (sidebarTitle != null) {
                    sidebarTitle.setText(title);
                } else {
                    System.err.println("sidebarTitle is null in setSidebarTitle");
                    // Find the label by traversing the scene graph
                    for (javafx.scene.Node child : sidebarRoot.getChildren()) {
                        if (child instanceof VBox) {
                            VBox VBox = (VBox) child;
                            for (javafx.scene.Node VBoxChild : VBox.getChildren()) {
                                if (VBoxChild instanceof Label) {
                                    Label label = (Label) VBoxChild;
                                    if ("sidebarTitle".equals(label.getId())) {
                                        label.setText(title);
                                        System.out.println("Found and set sidebarTitle manually");
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }
            } catch (Exception e) {
                System.err.println("Error setting sidebar title: " + e.getMessage());
            }
        });
    }
    
    @FXML
    private void handleNavigationClick(ActionEvent event) {
        Button clickedButton = (Button) event.getSource();
        String navItem = (String) clickedButton.getUserData(); // Get the userData value

        System.out.println("Sidebar: " + navItem + " clicked!");

        // Update button selection style
        selectButton(clickedButton);

        // Notify parent controller if a callback is set
        if (onNavigationSelected != null) {
            onNavigationSelected.accept(navItem);
        }
    }

    // Method to manage button selection styling
    private void selectButton(Button selectedButton) {
        for (Button button : navButtons) {
            button.pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("selected"), false);
        }
        selectedButton.pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("selected"), true);
    }

    @FXML
    private void handleUserInfoClick(MouseEvent event) {
        // Create a context menu for user options
        ContextMenu userMenu = new ContextMenu();
        userMenu.getStyleClass().add("user-context-menu");
        
        MenuItem logoutMenuItem = new MenuItem("Logout");
        logoutMenuItem.setGraphic(createMenuIcon("/images/log-out.png"));
        logoutMenuItem.setOnAction(e -> confirmLogout());
        
        userMenu.getItems().addAll(logoutMenuItem);
        
        // Get the HBox user info panel
        HBox userInfoPanel = (HBox) event.getSource();
        
        // Force layout calculation to ensure we get accurate bounds
        userInfoPanel.applyCss();
        userInfoPanel.layout();
        
        // Get the actual rendered width of the user info panel
        double panelWidth = userInfoPanel.getWidth();
        
        // If width is 0 (not yet laid out), use the preferred width
        if (panelWidth <= 0) {
            panelWidth = userInfoPanel.getPrefWidth();
            if (panelWidth <= 0) {
                panelWidth = 250.0; // Fallback to sidebar width
            }
        }
        
        //System.out.println("User panel width: " + panelWidth); // Debug output
        
        // Set the menu width to exactly match the panel width
        userMenu.setMinWidth(panelWidth * 2);
        userMenu.setPrefWidth(panelWidth * 2);
        userMenu.setMaxWidth(panelWidth * 2);
        
        // Calculate position relative to the user info panel
        javafx.geometry.Bounds bounds = userInfoPanel.localToScreen(userInfoPanel.getBoundsInLocal());
        
        // Position: same X as panel, above the panel
        double menuX = bounds.getMinX();
        double menuY = bounds.getMinY() - 80; // Adjust this offset as needed
        
        //System.out.println("Menu position: X=" + menuX + ", Y=" + menuY + ", Width=" + panelWidth); // Debug output
        
        // Show at calculated position
        userMenu.show(userInfoPanel.getScene().getWindow(), menuX, menuY);
    }

    private ImageView createMenuIcon(String path) {
        ImageView icon = new ImageView(new Image(getClass().getResourceAsStream(path)));
        icon.setFitHeight(16);
        icon.setFitWidth(16);
        icon.setPreserveRatio(true);
        icon.setSmooth(true);
        return icon;
    }

    private void confirmLogout() {
        // Create confirmation dialog
        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Logout Confirmation");
        confirmDialog.setHeaderText("Are you sure you want to logout?");
        confirmDialog.setContentText("You will need to login again to access the system.");
        
        // Add styling to the dialog
        DialogPane dialogPane = confirmDialog.getDialogPane();
        dialogPane.getStylesheets().add(getClass().getResource("/css/dialogs.css").toExternalForm());
        dialogPane.getStyleClass().add("confirmation-dialog");
        
        // Show dialog and wait for response
        confirmDialog.showAndWait()
            .filter(response -> response == ButtonType.OK)
            .ifPresent(response -> handleLogout());
    }

    // Public method to allow parent controller to set a callback
    public void setOnNavigationSelected(Consumer<String> onNavigationSelected) {
        this.onNavigationSelected = onNavigationSelected;
    }

    // Public method to programmatically select a button (e.g., from parent controller)
    public void selectNavigationItem(String itemText) {
        for (Button button : navButtons) {
            if (itemText.equals(button.getUserData())) {
                selectButton(button);
                return;
            }
        }
    }

    private void updateUserInfo() {
        User currentUser = authService.getCurrentUser();
        if (currentUser != null) {
            if (currentUser instanceof Admin) {
                Admin admin = (Admin) currentUser;
                usernameLabel.setText(admin.getUsername());
                role = admin.getRole();
                fullnameLabel.setText(admin.getFullname());
                
                loadProfileImage("/images/admin_pfp.png");
                
            } else if (currentUser instanceof Courier) {
                Courier courier = (Courier) currentUser;
                fullnameLabel.setText(courier.getFullname());
                usernameLabel.setText(courier.getUserId());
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
    
    private void loadProfileImage(String imagePath) {
        try {
            Image image;
            
            // Check if it's a resource path or external URL
            if (imagePath.startsWith("/")) {
                // Resource path
                image = new Image(getClass().getResourceAsStream(imagePath), 36, 36, true, true);
            } else {
                // External URL or file path
                image = new Image(imagePath, 36, 36, true, true);
            }
            
            // Set the image and apply circular clipping
            profileImage.setImage(image);
            applyCircularClip();
            
        } catch (Exception e) {
            System.err.println("Failed to load profile image: " + imagePath);
            // Load default image as fallback
            try {
                Image defaultImg = new Image(getClass().getResourceAsStream("/images/default-avatar.png"), 36, 36, true, true);
                profileImage.setImage(defaultImg);
                applyCircularClip();
            } catch (Exception ex) {
                System.err.println("Failed to load default image: " + ex.getMessage());
            }
        }
    }

    private void applyCircularClip() {
        Platform.runLater(() -> {
            try {
                // Create a circular clip
                javafx.scene.shape.Circle clip = new javafx.scene.shape.Circle();
                clip.setRadius(18); // Half of 36px
                clip.setCenterX(18);
                clip.setCenterY(18);
                
                // Apply the clip to the ImageView
                profileImage.setClip(clip);
                
            } catch (Exception e) {
                System.err.println("Failed to apply circular clip: " + e.getMessage());
            }
        });
    }
    
    @FXML
    private void handleLogout() {
        // Logout user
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

    private void loadSidebarCSS() {
        try {
            if (sidebarRoot != null && sidebarRoot.getScene() != null) {
                String sidebarCss = getClass().getResource("/css/sidebar.css").toExternalForm();
                sidebarRoot.getScene().getStylesheets().add(sidebarCss);
                System.out.println("Sidebar CSS loaded successfully");
            } else {
                Platform.runLater(this::loadSidebarCSS);
            }
        } catch (Exception e) {
            System.err.println("Failed to load sidebar CSS: " + e.getMessage());
        }
    }
}