package com.owca.logistics.controller;

import javafx.fxml.FXML;
import com.owca.logistics.component.HeaderController;
import com.owca.logistics.component.SidebarController;

public class CourierDashboardController {
    
    @FXML private HeaderController headerController;
    @FXML private SidebarController sidebarController;
    
    @FXML
    private void initialize() {
        // Set dashboard-specific title
        // if (headerController != null) {
        //     headerController.setDashboardTitle("Courier Dashboard");
        // }
        if (sidebarController != null) {
            // Set sidebar title
            sidebarController.setSidebarTitle("Courier Panel");
        }
    }
}