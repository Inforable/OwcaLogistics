package com.owca.logistics.config;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;

/**
 * Manager for handling JavaFX scene transitions
 */
public class FXMLSceneManager {
    private final Stage primaryStage;

    public FXMLSceneManager(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    public void showLoginView() {
        loadScene("/fxml/LoginView.fxml", "Login - OWCA Logistics", "/css/login.css");
    }

    public void showAdminDashboard() {
        loadScene("/fxml/AdminDashboardView.fxml", "Admin Dashboard - OWCA Logistics", "");
    }

    public void showCourierDashboard() {
        loadScene("/fxml/CourierDashboardView.fxml", "Courier Dashboard - OWCA Logistics", "");
    }

    private void loadScene(String fxmlPath, String title, String cssPath) {
        try {
            FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource(fxmlPath));
            Scene scene = new Scene(fxmlLoader.load());
            
            // Add CSS if provided
            if (cssPath != null && !cssPath.isEmpty()) {
                scene.getStylesheets().add(getClass().getResource(cssPath).toExternalForm());
            }
            
            primaryStage.setTitle(title);
            primaryStage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
