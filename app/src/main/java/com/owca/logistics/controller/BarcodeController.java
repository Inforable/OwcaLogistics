package com.owca.logistics.controller;

import com.owca.logistics.service.BarcodeService;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.*;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;

public class BarcodeController {
    
    @FXML private VBox root;
    @FXML private ImageView imageView;
    @FXML private Button loadImageButton;
    @FXML private Button scanButton;
    @FXML private TextField barcodeInputField;
    @FXML private Button validateButton;
    @FXML private Button generateSampleButton;
    @FXML private ComboBox<String> sampleTypeComboBox;
    @FXML private Label barcodeResultLabel;
    @FXML private Label itemTypeLabel;
    @FXML private Button useResultButton;
    @FXML private Button cancelButton;


    @FXML private Button startCameraButton;
    @FXML private Button stopCameraButton;
    @FXML private Label cameraStatusLabel;
    
    private BarcodeService barcodeService;
    private String lastValidBarcode;
    private String lastItemType;
    private Image currentImage;
    
    public interface BarcodeResultHandler {
        void onBarcodeScanned(String barcode, String itemType);
    }
    
    private BarcodeResultHandler resultHandler;
    
    @FXML
    private void initialize() {
        barcodeService = new BarcodeService();
        
        if (useResultButton != null) {
            useResultButton.setDisable(true);
            useResultButton.setVisible(true);
        }
        scanButton.setDisable(true);
        
        // Setup camera buttons
        if (stopCameraButton != null) {
            stopCameraButton.setDisable(true);
        }
        
        // Setup sample type combo box dengan semua item types
        sampleTypeComboBox.getItems().addAll("Electronics", "Clothing", "Books", "Footwear", "Food", "Health & Beauty");
        sampleTypeComboBox.setValue("Electronics");
        
        // Set initial state
        barcodeResultLabel.setText("Barcode: Not detected");
        itemTypeLabel.setText("Item Type: Choose scanning method above");
        
        // Set camera status if available
        if (cameraStatusLabel != null) {
            try {
                if (barcodeService.isCameraAvailable()) {
                    cameraStatusLabel.setText("Camera: Ready");
                    System.out.println("Camera available and ready");
                } else {
                    cameraStatusLabel.setText("Camera: Not available");
                    System.out.println("Camera not available - possible causes:");
                    System.out.println("  1. No webcam connected");
                    System.out.println("  2. Webcam being used by another app");
                    System.out.println("  3. Permission denied");
                    System.out.println("  4. Driver issues");
                    
                    if (startCameraButton != null) {
                        startCameraButton.setDisable(true);
                    }
                }
            } catch (Exception e) {
                cameraStatusLabel.setText("Camera: Error - " + e.getMessage());
                System.err.println("Camera initialization error: " + e.getMessage());
                e.printStackTrace();
            }
        }
        
        // Show simulation mode info if applicable
        if (barcodeService.isUsingSimulation()) {
            showAlert(Alert.AlertType.INFORMATION, "Simulation Mode", 
                "Running in simulation mode. Generate samples or enter barcodes manually for testing.");
        }
    }
    
    public void setResultHandler(BarcodeResultHandler handler) {
        this.resultHandler = handler;
    }
    
    // Camera methods
    @FXML
    private void startCamera() {
        if (!barcodeService.isCameraAvailable()) {
            showAlert(Alert.AlertType.ERROR, "Camera Not Available", 
                "No camera detected on this system. Please connect a camera or use image file scanning instead.");
            return;
        }
        
        boolean started = barcodeService.startCameraCapture(imageView, this::onCameraDetectedBarcode);
        
        if (started) {
            if (startCameraButton != null) startCameraButton.setDisable(true);
            if (stopCameraButton != null) stopCameraButton.setDisable(false);
            loadImageButton.setDisable(true);
            scanButton.setDisable(true);
            if (cameraStatusLabel != null) cameraStatusLabel.setText("Camera: Running - Position barcode in view");
            
            showAlert(Alert.AlertType.INFORMATION, "Camera Started", 
                "Camera started successfully. Position barcode in front of camera for automatic detection.");
        } else {
            showAlert(Alert.AlertType.ERROR, "Camera Error", 
                "Failed to start camera. Please check if camera is available and not used by other applications.");
        }
    }
    
    @FXML
    private void stopCamera() {
        barcodeService.stopCameraCapture();
        
        if (startCameraButton != null) startCameraButton.setDisable(false);
        if (stopCameraButton != null) stopCameraButton.setDisable(true);
        loadImageButton.setDisable(false);
        scanButton.setDisable(false);
        if (cameraStatusLabel != null) cameraStatusLabel.setText("Camera: Stopped");
        
        imageView.setImage(null);
        currentImage = null;
    }
    
    private void onCameraDetectedBarcode(String barcode) {
        Platform.runLater(() -> {
            if (barcodeService.isValidEAN13(barcode)) {
                lastValidBarcode = barcode;
                lastItemType = barcodeService.getItemTypeFromBarcode(barcode);
                
                barcodeResultLabel.setText("Barcode: " + barcode);
                itemTypeLabel.setText("Item Type: " + lastItemType);
                if (useResultButton != null) {
                    useResultButton.setDisable(false);
                    useResultButton.setVisible(true);
                }
                barcodeInputField.setText(barcode);
                
                // Auto stop camera after detection
                stopCamera();
                
                showAlert(Alert.AlertType.INFORMATION, "Barcode Detected", 
                    String.format("Successfully detected from camera!\n\nBarcode: %s\nItem Type: %s", 
                        barcode, lastItemType));
            }
        });
    }
    
    @FXML
    private void generateSample() {
        String selectedType = sampleTypeComboBox.getValue();
        String sampleBarcode = barcodeService.generateSampleBarcode(selectedType);
        
        barcodeInputField.setText(sampleBarcode);
        validateManualBarcode();
        
        showAlert(Alert.AlertType.INFORMATION, "Sample Generated", 
            String.format("Generated %s barcode: %s\n\nThis demonstrates how barcode scanning would work with real barcodes.", 
                selectedType, sampleBarcode));
    }
    
    @FXML
    private void loadImage() {
        // Stop camera if running
        if (barcodeService.isCameraActive()) {
            stopCamera();
        }
        
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Image with Barcode");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp")
        );
        
        Stage stage = (Stage) root.getScene().getWindow();
        File selectedFile = fileChooser.showOpenDialog(stage);
        
        if (selectedFile != null) {
            try {
                currentImage = new Image(selectedFile.toURI().toString());
                imageView.setImage(currentImage);
                scanButton.setDisable(false);
                
                barcodeResultLabel.setText("Barcode: Image loaded, click Scan to detect");
                itemTypeLabel.setText("Item Type: Pending scan");
                
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to load image: " + e.getMessage());
            }
        }
    }
    
    @FXML
    private void scanBarcode() {
        if (currentImage == null) {
            showAlert(Alert.AlertType.WARNING, "No Image", "Please load an image first or use camera capture.");
            return;
        }
        
        // Show scanning indicator
        barcodeResultLabel.setText("Barcode: Scanning...");
        itemTypeLabel.setText("Item Type: Processing...");
        
        try {
            String barcode = barcodeService.scanBarcodeFromImage(currentImage);
            
            if (barcode != null && !barcode.isEmpty()) {
                lastValidBarcode = barcode;
                lastItemType = barcodeService.getItemTypeFromBarcode(barcode);
                
                barcodeResultLabel.setText("Barcode: " + barcode);
                itemTypeLabel.setText("Item Type: " + lastItemType);
                if (useResultButton != null) {
                    useResultButton.setDisable(false);
                    useResultButton.setVisible(true);
                }
                barcodeInputField.setText(barcode);
                
                showAlert(Alert.AlertType.INFORMATION, "Barcode Detected", 
                    String.format("Successfully detected EAN-13 barcode!\n\nBarcode: %s\nItem Type: %s\n\nClick 'Apply to Parcel Form' to use this result.", 
                        barcode, lastItemType));
                
            } else {
                // No barcode found
                barcodeResultLabel.setText("Barcode: No barcode detected");
                itemTypeLabel.setText("Item Type: No valid barcode found");
                if (useResultButton != null) {
                    useResultButton.setDisable(true);
                }
                
                showAlert(Alert.AlertType.WARNING, "No Barcode Found", 
                    "No valid EAN-13 barcode detected in this image.\n\n" +
                    "Please try with:\n" +
                    "• A clearer image\n" +
                    "• An image that actually contains a barcode\n" +
                    "• Or enter the barcode manually below");
            }
            
        } catch (Exception e) {
            barcodeResultLabel.setText("Barcode: Scan failed");
            itemTypeLabel.setText("Item Type: Error occurred");
            if (useResultButton != null) {
                useResultButton.setDisable(true);
            }
            
            showAlert(Alert.AlertType.ERROR, "Scan Error", 
                "Error occurred while scanning: " + e.getMessage());
        }
    }
    
    @FXML
    private void validateManualBarcode() {
        String barcode = barcodeInputField.getText().trim();
        
        BarcodeService.BarcodeInfo info = barcodeService.validateBarcode(barcode);
        
        if (info.isValid()) {
            lastValidBarcode = barcode;
            lastItemType = info.getItemType();
            
            barcodeResultLabel.setText("Barcode: " + barcode);
            itemTypeLabel.setText("Item Type: " + lastItemType);
            if (useResultButton != null) {
                useResultButton.setDisable(false);
                useResultButton.setVisible(true);
            }
            
            showAlert(Alert.AlertType.INFORMATION, "EAN-13 Valid", 
                String.format("Valid EAN-13 barcode!\n\nBarcode: %s\nItem Type: %s\n\nClick 'Apply to Parcel Form' to use this result.",
                    barcode, lastItemType));
            
        } else {
            barcodeResultLabel.setText("Barcode: Invalid EAN-13 format");
            itemTypeLabel.setText("Item Type: Invalid barcode");
            if (useResultButton != null) {
                useResultButton.setDisable(true);
            }
            
            showAlert(Alert.AlertType.ERROR, "Invalid EAN-13", 
                info.getErrorMessage() != null ? info.getErrorMessage() : 
                "Invalid EAN-13 barcode format.\n\nRequired: 13 digits (e.g., 8001234567890)");
        }
    }
    
    @FXML
    private void useResult() {
        if (lastValidBarcode != null && resultHandler != null) {
            resultHandler.onBarcodeScanned(lastValidBarcode, lastItemType);
            closeDialog();
        }
    }
    
    @FXML
    private void cancel() {
        // Stop camera if running
        if (barcodeService.isCameraActive()) {
            stopCamera();
        }
        closeDialog();
    }
    
    private void closeDialog() {
        Stage stage = (Stage) root.getScene().getWindow();
        stage.close();
    }
    
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.show();
    }

    @FXML
    private void useSampleBarcode(javafx.event.ActionEvent event) {
        Button source = (Button) event.getSource();
        String sampleBarcode = (String) source.getUserData();
        
        if (sampleBarcode != null) {
            lastValidBarcode = sampleBarcode;
            lastItemType = barcodeService.getItemTypeFromBarcode(sampleBarcode);
            
            barcodeInputField.setText(sampleBarcode);
            barcodeResultLabel.setText("Barcode: " + sampleBarcode + " (Sample)");
            itemTypeLabel.setText("Item Type: " + lastItemType);
            if (useResultButton != null) {
                useResultButton.setDisable(false);
                useResultButton.setVisible(true);
            }
            
            showAlert(Alert.AlertType.INFORMATION, "Sample Selected", 
                String.format("Sample barcode selected!\n\nBarcode: %s\nItem Type: %s\n\nClick 'Apply to Parcel Form' to use this result.",
                    sampleBarcode, lastItemType));
        }
    }
}