package com.owca.logistics.controller;

import com.owca.logistics.service.BarcodeService;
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
        
        useResultButton.setDisable(true);
        scanButton.setDisable(true);
        
        // Setup sample type combo box dengan semua item types
        sampleTypeComboBox.getItems().addAll("Electronics", "Clothing", "Books", "Footwear", "Food", "Health & Beauty");
        sampleTypeComboBox.setValue("Electronics");
        
        // Set initial state
        barcodeResultLabel.setText("Barcode: Not detected");
        itemTypeLabel.setText("Item Type: Choose scanning method above");
        
        // Show simulation mode info if applicable
        if (barcodeService.isUsingSimulation()) {
            showAlert(Alert.AlertType.INFORMATION, "Simulation Mode", 
                "Running in simulation mode. Generate samples or enter barcodes manually for testing.");
        }
    }
    
    public void setResultHandler(BarcodeResultHandler handler) {
        this.resultHandler = handler;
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
                
                showAlert(Alert.AlertType.INFORMATION, "Image Loaded", 
                    "Image loaded successfully. Click 'Scan Barcode' to detect barcode from the image.");
                
            } catch (Exception e) {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to load image: " + e.getMessage());
            }
        }
    }
    
    @FXML
    private void scanBarcode() {
        if (currentImage == null) {
            showAlert(Alert.AlertType.WARNING, "No Image", "Please load an image first.");
            return;
        }
        
        String barcode = barcodeService.scanBarcodeFromImage(currentImage);
        
        if (barcode != null) {
            lastValidBarcode = barcode;
            lastItemType = barcodeService.getItemTypeFromBarcode(barcode);
            
            barcodeResultLabel.setText("Barcode: " + barcode);
            itemTypeLabel.setText("Item Type: " + lastItemType);
            useResultButton.setDisable(false);
            
            barcodeInputField.setText(barcode);
            
            showAlert(Alert.AlertType.INFORMATION, "Barcode Detected", 
                String.format("Successfully scanned barcode from image!\n\nBarcode: %s\nItem Type: %s", 
                    barcode, lastItemType));
            
        } else {
            showAlert(Alert.AlertType.WARNING, "No Barcode Found", 
                "No barcode detected in the image. Please try with a clearer image or enter barcode manually below.");
        }
    }
    
    @FXML
    private void validateManualBarcode() {
        String barcode = barcodeInputField.getText().trim();
        
        if (barcodeService.isValidBarcodeFormat(barcode)) {
            lastValidBarcode = barcode;
            lastItemType = barcodeService.getItemTypeFromBarcode(barcode);
            
            barcodeResultLabel.setText("Barcode: " + barcode);
            itemTypeLabel.setText("Item Type: " + lastItemType);
            useResultButton.setDisable(false);
            
            showAlert(Alert.AlertType.INFORMATION, "Barcode Valid", 
                String.format("Barcode validated successfully!\n\nBarcode: %s\nFormat: %s\nItem Type: %s",
                    barcode, getBarcodeFormat(barcode), lastItemType));
            
        } else {
            barcodeResultLabel.setText("Barcode: Invalid format");
            itemTypeLabel.setText("Item Type: Invalid barcode");
            useResultButton.setDisable(true);
            
            showAlert(Alert.AlertType.ERROR, "Invalid Barcode", 
                "Invalid barcode format.\n\nSupported formats:\n• EAN-13: 13 digits (e.g., 8001234567890)\n• Code 128: 4-48 alphanumeric characters");
        }
    }
    
    private String getBarcodeFormat(String barcode) {
        return barcodeService.getBarcodeFormat(barcode);
    }
    
    @FXML
    private void useResult() {
        if (lastValidBarcode != null && resultHandler != null) {
            resultHandler.onBarcodeScanned(lastValidBarcode, lastItemType);
            
            Stage stage = (Stage) useResultButton.getScene().getWindow();
            stage.close();
        }
    }
    
    @FXML
    private void cancel() {
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }
    
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void useSampleBarcode(javafx.event.ActionEvent event) {
        Button source = (Button) event.getSource();
        String sampleBarcode = (String) source.getUserData();
        
        if (sampleBarcode != null) {
            barcodeInputField.setText(sampleBarcode);
            validateManualBarcode();
        }
    }
}