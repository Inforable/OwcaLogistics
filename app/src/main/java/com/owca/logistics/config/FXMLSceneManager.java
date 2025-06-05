package com.owca.logistics.config;

import com.owca.logistics.util.CSSLoader;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

public class FXMLSceneManager {
    private Stage stage;
    
    public FXMLSceneManager(Stage stage) {
        this.stage = stage;
    }
    
    public void showLoginView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/LoginView.fxml"));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            
            // Add login CSS stylesheet
            String loginCssPath = getClass().getResource("/css/login.css").toExternalForm();
            scene.getStylesheets().add(loginCssPath);
            
            // Make sure we add any global styles if needed
            String baseStylesPath = getClass().getResource("/css/styles.css").toExternalForm();
            scene.getStylesheets().add(baseStylesPath);
            
            stage.setScene(scene);
            System.out.println("✅ Showing Login View with styles applied");
        } catch (Exception e) {
            System.err.println("❌ Failed to load scene: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void showAdminDashboard() {
        loadScene(AppProperties.FXML_ADMIN_DASHBOARD, 
                 AppProperties.ADMIN_DASHBOARD_TITLE, 
                 AppProperties.CSS_PATH_ADMIN);
    }

    public void showCourierDashboard() {
        loadScene(AppProperties.FXML_COURIER_DASHBOARD, 
                 AppProperties.COURIER_DASHBOARD_TITLE, 
                 AppProperties.CSS_PATH_COURIER);
    }

    public void showShipmentManagement() {
        loadScene(AppProperties.FXML_SHIPMENT_MANAGEMENT, 
                 "OWCA Logistics - Shipment Management", 
                 AppProperties.CSS_PATH_ADMIN);
    }

    public void showNewShipment() {
        loadScene(AppProperties.FXML_NEW_SHIPMENT, 
                 "OWCA Logistics - New Shipment", 
                 AppProperties.CSS_PATH_ADMIN);
    }

    private void loadScene(String fxmlPath, String title, String cssPath) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(fxmlPath));
            Scene scene = new Scene(fxmlLoader.load());

            // Apply global stylesheets first
            String stylesCss = CSSLoader.getCSS("/css/styles.css");
            if (stylesCss != null) {
                scene.getStylesheets().add(stylesCss);
            }
            
            String themeCss = CSSLoader.getCSS("/css/theme.css");
            if (themeCss != null) {
                scene.getStylesheets().add(themeCss);
            }

            // Apply scene-specific CSS
            String sceneCss = CSSLoader.getCSS(cssPath);
            if (sceneCss != null) {
                scene.getStylesheets().add(sceneCss);
            }

            stage.setTitle(title);
            stage.setScene(scene);

        } catch (IOException e) {
            System.err.println("Failed to load scene: " + fxmlPath);
            e.printStackTrace();
        }
    }
}