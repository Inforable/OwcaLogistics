package com.owca.logistics;

import com.owca.logistics.config.AppProperties;
import com.owca.logistics.config.FXMLSceneManager;
import com.owca.logistics.plugin.core.PluginManager;
import com.owca.logistics.util.CSSLoader;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * JavaFX App main class
 */
public class App extends Application {
    
    private static Stage primaryStage;
    private PluginManager pluginManager;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;

        // Set global window size using AppProperties
        stage.setWidth(AppProperties.WINDOW_WIDTH);
        stage.setHeight(AppProperties.WINDOW_HEIGHT);
        stage.setMinWidth(AppProperties.MIN_WINDOW_WIDTH);
        stage.setMinHeight(AppProperties.MIN_WINDOW_HEIGHT);
        stage.setResizable(AppProperties.WINDOW_RESIZABLE);
        stage.centerOnScreen();
            
        // Initialize plugin manager
        pluginManager = new PluginManager();
        pluginManager.loadPlugins();

        CSSLoader.printCacheStatus();
        
        // Initialize scene manager and show login
        FXMLSceneManager sceneManager = new FXMLSceneManager(stage);
        sceneManager.showLoginView();
        
        stage.setTitle("OWCA Logistics Management System");
        stage.show();
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch();
    }

    @Override
    public void stop() throws Exception {
        if (pluginManager != null) {
            pluginManager.unloadAllPlugins();
        }
        super.stop();
    }
}
