package com.owca.logistics.controller;

import java.io.File;
import java.util.List;
import java.util.Optional;

import com.owca.logistics.config.ServiceRegistry;
import com.owca.logistics.enums.DataStoreFormat;
import com.owca.logistics.enums.UserRole;
import com.owca.logistics.exception.OperationNotAllowedException;
import com.owca.logistics.model.AppSettings;
import com.owca.logistics.model.User;
import com.owca.logistics.service.AuthenticationService;
import com.owca.logistics.service.SettingsService;
import com.owca.logistics.plugin.PluginManager;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.FileChooser.ExtensionFilter;
import javafx.stage.Stage;

public class SettingsController {

    @FXML private BorderPane root;
    
    // UI Components
    @FXML private TextField dataStorePathField;
    @FXML private ComboBox<DataStoreFormat> dataFormatComboBox;
    @FXML private TextField pluginPathField;
    @FXML private ListView<String> pluginsListView;
    @FXML private Button pathUpdateButton;
    @FXML private Button formatUpdateButton;
    @FXML private Button addPluginButton;
    @FXML private Button removePluginButton;
    
    // System info labels
    @FXML private Label javaVersionLabel;
    @FXML private Label userDirLabel;
    @FXML private Label currentUserLabel;
    @FXML private Label userRoleLabel;
    
    // Services
    private SettingsService settingsService;
    private AuthenticationService authService;
    private AppSettings currentSettings;
    private UserRole currentUserRole;
    
    @FXML
    private void initialize() {
        // Get services
        initializeServices();
        
        // Setup UI components
        setupDataFormatComboBox();
        
        // Load initial settings
        loadSettings();
        
        // Load system info
        loadSystemInfo();
        
        // Apply role-based access restrictions
        applyRoleBasedAccess();
        
        // Load CSS after scene is fully initialized
        Platform.runLater(this::loadSettingsCSS);
        
        System.out.println("Settings controller initialized");
    }
    
    private void initializeServices() {
        try {
            // Get authentication service
            authService = ServiceRegistry.getAuthService();
            
            // Get settings service - we need to check if it's available in the registry
            // If not available (which is likely since it's not in ServiceRegistry), create one
            settingsService = ServiceRegistry.getSettingsService();
            
        } catch (Exception e) {
            System.err.println("Failed to initialize services: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to initialize services: " + e.getMessage());
        }
    }
    
    private void setupDataFormatComboBox() {
        dataFormatComboBox.getItems().setAll(DataStoreFormat.values());
    }
    
    private void loadSettings() {
        try {
            // Get current settings
            currentSettings = settingsService.getAppSettings();
            
            // Apply to UI
            dataStorePathField.setText(currentSettings.getDataStorePath());
            dataFormatComboBox.setValue(currentSettings.getDataStoreFormat());
            
            // Load plugins
            loadPluginsList();
            
        } catch (Exception e) {
            System.err.println("Failed to load settings: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Failed to load settings: " + e.getMessage());
        }
    }
    
    private void loadPluginsList() {
        try {
            List<String> plugins = settingsService.getActivePluginPaths();
            ObservableList<String> observablePlugins = FXCollections.observableArrayList(plugins);
            pluginsListView.setItems(observablePlugins);
        } catch (Exception e) {
            System.err.println("Failed to load plugins list: " + e.getMessage());
        }
    }
    
    private void loadSystemInfo() {
        try {
            javaVersionLabel.setText(System.getProperty("java.version"));
            userDirLabel.setText(System.getProperty("user.dir"));
            
            // Get current user info
            if (authService != null && authService.isAuthenticated()) {
                User currentUser = authService.getCurrentUser();
                currentUserLabel.setText(currentUser.getFullname());
                
                currentUserRole = authService.getCurrentUserRole();
                userRoleLabel.setText(currentUserRole.toString());
            } else {
                currentUserLabel.setText("Not authenticated");
                userRoleLabel.setText("N/A");
                currentUserRole = null;
            }
        } catch (Exception e) {
            System.err.println("Failed to load system info: " + e.getMessage());
        }
    }
    
    private void applyRoleBasedAccess() {
        boolean isAdmin = currentUserRole == UserRole.ADMIN;
        
        // Only admin can update data store settings
        pathUpdateButton.setDisable(!isAdmin);
        formatUpdateButton.setDisable(!isAdmin);
        dataStorePathField.setDisable(!isAdmin);
        dataFormatComboBox.setDisable(!isAdmin);
        
        // Only admin can manage plugins
        pluginPathField.setDisable(!isAdmin);
        addPluginButton.setDisable(!isAdmin);
        removePluginButton.setDisable(!isAdmin);
        
        if (!isAdmin) {
            pluginsListView.setDisable(true);
            pluginsListView.setOpacity(0.7);
        }
    }
    
    @FXML
    private void updateDataStorePath() {
        try {
            // Show directory chooser
            DirectoryChooser dirChooser = new DirectoryChooser();
            dirChooser.setTitle("Select Data Store Directory");
            
            // Set initial directory to current data store path if possible
            String currentPath = dataStorePathField.getText();
            if (currentPath != null && !currentPath.isEmpty()) {
                File initialDir = new File(currentPath);
                if (initialDir.exists() && initialDir.isDirectory()) {
                    dirChooser.setInitialDirectory(initialDir);
                }
            }
            
            // Show dialog
            Stage stage = (Stage) root.getScene().getWindow();
            File selectedDir = dirChooser.showDialog(stage);
            
            if (selectedDir != null) {
                String newPath = selectedDir.getAbsolutePath() + File.separator;
                
                // Update path in service
                settingsService.updateDataStorePath(newPath);
                
                // Update UI
                dataStorePathField.setText(newPath);
                
                showAlert(Alert.AlertType.INFORMATION, "Success", 
                    "Data store path updated successfully. Changes will take effect after restart.");
            }
        } catch (OperationNotAllowedException e) {
            showAlert(Alert.AlertType.ERROR, "Access Denied", 
                "Only administrators can update data store path.");
        } catch (Exception e) {
            System.err.println("Failed to update data store path: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", 
                "Failed to update data store path: " + e.getMessage());
        }
    }
    
    @FXML
    private void updateDataStoreFormat() {
        try {
            DataStoreFormat selectedFormat = dataFormatComboBox.getValue();
            DataStoreFormat currentFormat = settingsService.getAppSettings().getDataStoreFormat();

            if (selectedFormat == currentFormat) return;

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle("Data Format Change");

            // Buat tombol kustom
            ButtonType overwriteButtonType = new ButtonType("Overwrite", ButtonBar.ButtonData.APPLY);
            ButtonType loadButtonType = new ButtonType("Load", ButtonBar.ButtonData.APPLY);
            ButtonType cancelButtonType = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);
            
            dialog.getDialogPane().getButtonTypes().addAll(overwriteButtonType, loadButtonType, cancelButtonType);

            VBox content = new VBox(10);
            content.getChildren().add(new Label("Change data storage format from " + currentFormat + " to " + selectedFormat));
            content.getChildren().add(new Label("Choose how to handle existing data:"));
            
            VBox options = new VBox(5);
            options.setStyle("-fx-padding: 10 0 0 20;"); // Indentasi untuk opsi
            options.getChildren().addAll(
                new Label("• OVERWRITE: Save current app data to " + selectedFormat + " files"),
                new Label("• LOAD: Load existing " + selectedFormat + " files into app"),
                new Label("• CANCEL: Keep current format")
            );
            content.getChildren().add(options);
            
            dialog.getDialogPane().setContent(content);

            // Tampilkan dialog dan tunggu respons user
            Optional<ButtonType> result = dialog.showAndWait();
            if (result.get() == overwriteButtonType) {
                // Update format in service
                settingsService.reconfigureRepositoriesForNewFormat(selectedFormat);
                showAlert(Alert.AlertType.INFORMATION, "Success", 
                    "Format changed to " + selectedFormat + ".");

            } else if (result.get() == loadButtonType) {
                // Panggil service untuk hot-reload (yang sudah kita buat)
                settingsService.updateDataStoreFormat(selectedFormat); // Method ini sudah memanggil hot-reload
                showAlert(Alert.AlertType.INFORMATION, "Success", "Data from " + selectedFormat + " files has been loaded.");
            }
        } catch (OperationNotAllowedException e) {
            showAlert(Alert.AlertType.ERROR, "Access Denied", 
                "Only administrators can update data store format.");
        } catch (Exception e) {
            System.err.println("Failed to update data store format: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", 
                "Failed to update data store format: " + e.getMessage());
        }
    }
    
    @FXML
    private void addPluginPath() {
        try {
            String pluginPath = pluginPathField.getText().trim();

            // If text field is empty, show file chooser
            if (pluginPath.isEmpty()) {
                FileChooser fileChooser = new FileChooser();
                fileChooser.setTitle("Select Plugin JAR File");
                fileChooser.getExtensionFilters().add(
                    new ExtensionFilter("JAR Files", "*.jar")
                );

                Stage stage = (Stage) root.getScene().getWindow();
                File selectedFile = fileChooser.showOpenDialog(stage);

                if (selectedFile != null) {
                    pluginPath = selectedFile.getAbsolutePath();
                    pluginPathField.setText(pluginPath);
                } else {
                    // User cancelled the file chooser
                    return;
                }
            }

            // Validasi: cek apakah file plugin benar-benar ada
            File pluginFile = new File(pluginPath);
            System.out.println("Plugin path: " + pluginPath); // debugging
            System.out.println("File exists: " + pluginFile.exists()); // debugging
            System.out.println("Is file: " + pluginFile.isFile()); //debugging
            if (!pluginFile.exists() || !pluginFile.isFile()) {
                showAlert(Alert.AlertType.ERROR, "File Tidak Ditemukan", 
                    "File plugin tidak ditemukan di path tersebut.");
                return;
            }

                        // Add plugin path ke AppSettings
            settingsService.addActivePluginPath(pluginPath);

            // Load plugin langsung dari path
            boolean loaded = PluginManager.getInstance().loadPluginFromPath(pluginPath);

            // Refresh daftar plugin
            loadPluginsList();

            // Clear input
            pluginPathField.clear();

            // Beri notifikasi
            if (loaded) {
                showAlert(Alert.AlertType.INFORMATION, "Plugin Loaded",
                    "Plugin added and loaded successfully!");
            } else {
                showAlert(Alert.AlertType.WARNING, "Plugin Registered",
                    "Plugin path saved, but failed to load dynamically. Restart may be required.");
            }

        } catch (OperationNotAllowedException e) {
            showAlert(Alert.AlertType.ERROR, "Access Denied", 
                "Only administrators can add plugins.");
        } catch (Exception e) {
            System.err.println("Failed to add plugin: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", 
                "Failed to add plugin: " + e.getMessage());
        }
    }
    
    @FXML
    private void removePluginPath() {
        try {
            String selectedPlugin = pluginsListView.getSelectionModel().getSelectedItem();
            
            if (selectedPlugin != null) {
                // Show confirmation dialog
                Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
                confirmation.setTitle("Confirm Removal");
                confirmation.setHeaderText("Remove Plugin");
                confirmation.setContentText("Are you sure you want to remove the selected plugin?\n" + selectedPlugin);
                
                ButtonType result = confirmation.showAndWait().orElse(ButtonType.CANCEL);
                
                if (result == ButtonType.OK) {
                    // Remove plugin
                    settingsService.removeActivePluginPath(selectedPlugin);
                    
                    // Refresh plugins list
                    loadPluginsList();
                    
                    showAlert(Alert.AlertType.INFORMATION, "Success", 
                        "Plugin removed successfully.");
                }
            } else {
                showAlert(Alert.AlertType.WARNING, "Warning", 
                    "Please select a plugin to remove.");
            }
        } catch (OperationNotAllowedException e) {
            showAlert(Alert.AlertType.ERROR, "Access Denied", 
                "Only administrators can remove plugins.");
        } catch (Exception e) {
            System.err.println("Failed to remove plugin: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", 
                "Failed to remove plugin: " + e.getMessage());
        }
    }
    
    @FXML
    private void refreshSettings() {
        try {
            // Refresh settings from repository
            settingsService.refreshSettings();
            
            // Reload settings to UI
            loadSettings();
            
            showAlert(Alert.AlertType.INFORMATION, "Success", 
                "Settings refreshed successfully.");
        } catch (Exception e) {
            System.err.println("Failed to refresh settings: " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", 
                "Failed to refresh settings: " + e.getMessage());
        }
    }
    
    private void loadSettingsCSS() {
        try {
            Scene scene = root.getScene();
            if (scene != null) {
                // Add dashboard CSS for consistent styling
                String dashboardCssPath = getClass().getResource("/css/dashboard.css").toExternalForm();
                if (!scene.getStylesheets().contains(dashboardCssPath)) {
                    scene.getStylesheets().add(dashboardCssPath);
                    System.out.println("Dashboard CSS loaded successfully!!!");
                }
                
                // Add settings-specific CSS if available
                try {
                    String settingsCssPath = getClass().getResource("/css/settings.css").toExternalForm();
                    if (!scene.getStylesheets().contains(settingsCssPath)) {
                        scene.getStylesheets().add(settingsCssPath);
                        System.out.println("Settings CSS loaded successfully");
                    }
                } catch (Exception e) {
                    // Settings CSS not mandatory
                    System.out.println("No settings-specific CSS found, using dashboard CSS only");
                }
            }
        } catch (Exception e) {
            System.err.println("Failed to load CSS: " + e.getMessage());
        }
    }
    
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
