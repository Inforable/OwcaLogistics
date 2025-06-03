package com.owca.logistics.controller;

import javafx.fxml.FXML;
import com.owca.logistics.component.HeaderController;

public class CourierDashboardController {
    
    @FXML private HeaderController headerController;
    
    @FXML
    private void initialize() {
        // Set dashboard-specific title
        if (headerController != null) {
            headerController.setDashboardTitle("Courier Dashboard");
        }
    }
}