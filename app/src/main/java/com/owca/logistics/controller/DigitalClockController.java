package com.owca.logistics.controller;

import com.owca.logistics.config.ServiceRegistry;
import com.owca.logistics.service.DigitalClockService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DigitalClockController {
    @FXML private Label hoursLabel;
    @FXML private Label minutesLabel;
    @FXML private Label secondsLabel;
    @FXML private Label dateLabel;
    
    private DigitalClockService clockService;
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy");
    
    @FXML
    private void initialize() {
        // Get the clock service
        clockService = ServiceRegistry.getDigitalClockService();
        
        // Start background update thread
        if (!clockService.isRunning()) {
            clockService.startClock();
        }
        
        // Bind to the time property from the service
        clockService.currentTimeProperty().addListener((observable, oldValue, newValue) -> {
            updateTimeDisplay(newValue);
            updateDateDisplay(); // Update date along with time
        });
        
        // Initial update
        updateTimeDisplay(clockService.currentTimeProperty().get());
        updateDateDisplay();
    }
    
    private void updateTimeDisplay(String formattedTime) {
        String[] timeParts = formattedTime.split(":");
        if (timeParts.length == 3) {
            hoursLabel.setText(timeParts[0]);
            minutesLabel.setText(timeParts[1]);
            secondsLabel.setText(timeParts[2]);
        }
    }

    private void updateDateDisplay() {
        Platform.runLater(() -> {
            dateLabel.setText(LocalDateTime.now().format(dateFormatter));
        });
    }

    public void onClose() {}
}
