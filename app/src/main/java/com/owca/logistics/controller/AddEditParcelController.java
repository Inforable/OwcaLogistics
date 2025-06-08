package com.owca.logistics.controller;

import com.owca.logistics.config.ServiceRegistry;
import com.owca.logistics.model.Dimension;
import com.owca.logistics.model.Parcel;
import com.owca.logistics.service.IParcelService;
import com.owca.logistics.util.AlertUtil;
import com.owca.logistics.util.ValidationUtil;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.net.URL;
import java.util.function.Consumer;

public class AddEditParcelController {

    @FXML private Label dialogTitle;
    @FXML private TextField parcelIdField;
    @FXML private TextField lengthField;
    @FXML private TextField widthField;
    @FXML private TextField heightField;
    @FXML private ComboBox<String> unitComboBox;
    @FXML private TextField weightField;
    @FXML private TextField itemTypeField;
    @FXML private TextArea descriptionField;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;
    @FXML private Button scanBarcodeButton;
    
    private IParcelService parcelService;
    private Parcel editingParcel;
    private boolean editMode = false;
    
    // Callbacks
    private Consumer<Parcel> parcelAddedCallback;
    private Consumer<Parcel> parcelUpdatedCallback;
    
    @FXML
    private void initialize() {
        // Initialize service
        parcelService = ServiceRegistry.getParcelService();
        
        // Setup dimension unit options
        unitComboBox.setItems(FXCollections.observableArrayList("cm", "in"));
        unitComboBox.setValue("cm");

        setupForm();
        
        // Field validation
        ValidationUtil.addNumberValidation(lengthField);
        ValidationUtil.addNumberValidation(widthField);
        ValidationUtil.addNumberValidation(heightField);
        ValidationUtil.addNumberValidation(weightField);
        parcelIdField.setDisable(true);
        
        System.out.println("Add/Edit Parcel dialog initialized");
    }
    
    private void setupForm() {
        String parcelId = editMode ? editingParcel.getID() :parcelService.generateNextParcelId();
        parcelIdField.setText(parcelId);
        dialogTitle.setText(editMode ? "Edit Parcel" : "Add New Parcel");
    }

    // Set edit mode for updating existing parcel
    public void setEditMode(Parcel parcel) {
        this.editingParcel = parcel;
        this.editMode = true;
        
        // Populate fields with existing data
        parcelIdField.setText(parcel.getID()); // Can't change ID in edit mode
        
        Dimension dim = parcel.getDimension();
        lengthField.setText(String.valueOf(dim.getP()));
        widthField.setText(String.valueOf(dim.getL()));
        heightField.setText(String.valueOf(dim.getT()));
        unitComboBox.setValue(dim.getUnit());
        
        weightField.setText(String.valueOf(parcel.getWeight()));
        itemTypeField.setText(parcel.getItemType());
        descriptionField.setText(parcel.getDescription());
        
        saveButton.setText("Update");
    }
    
    @FXML
    private void handleSave() {
        if (!validateFields()) {
            return;
        }
        
        try {
            if (editMode) {
                updateParcel();
            } else {
                createNewParcel();
            }
            
            closeDialog();
        } catch (Exception e) {
            System.err.println("Error saving parcel: " + e.getMessage());
            AlertUtil.showError("Error", "Failed to save parcel", e.getMessage());
        }
    }
    
    private boolean validateFields() {
        // Check required fields
        if (parcelIdField.getText().trim().isEmpty() ||
            lengthField.getText().trim().isEmpty() ||
            widthField.getText().trim().isEmpty() ||
            heightField.getText().trim().isEmpty() ||
            weightField.getText().trim().isEmpty() ||
            itemTypeField.getText().trim().isEmpty()) {
            
            AlertUtil.showWarning("Validation Error", "All fields are required", 
                "Please fill in all fields before saving.");
            return false;
        }
        
        // Check numeric values
        try {
            float length = Float.parseFloat(lengthField.getText());
            float width = Float.parseFloat(widthField.getText());
            float height = Float.parseFloat(heightField.getText());
            float weight = Float.parseFloat(weightField.getText());
            
            if (length <= 0 || width <= 0 || height <= 0 || weight <= 0) {
                AlertUtil.showWarning("Validation Error", "Invalid dimensions or weight", 
                    "Dimensions and weight must be positive numbers.");
                return false;
            }
        } catch (NumberFormatException e) {
            AlertUtil.showWarning("Validation Error", "Invalid numeric values", 
                "Dimensions and weight must be valid numbers.");
            return false;
        }
        
        return true;
    }
    
    private void createNewParcel() {
        String parcelId = parcelIdField.getText().trim();
        float length = Float.parseFloat(lengthField.getText());
        float width = Float.parseFloat(widthField.getText());
        float height = Float.parseFloat(heightField.getText());
        String unit = unitComboBox.getValue();
        float weight = Float.parseFloat(weightField.getText());
        String itemType = itemTypeField.getText().trim();
        String description = descriptionField.getText().trim();
        
        Parcel newParcel = parcelService.registerNewParcel(
            parcelId, length, width, height, unit, weight, itemType, description
        );
        
        AlertUtil.showInformation("Success", "Parcel created successfully", null);
        
        if (parcelAddedCallback != null) {
            parcelAddedCallback.accept(newParcel);
        }
    }
    
    private void updateParcel() {
        float length = Float.parseFloat(lengthField.getText());
        float width = Float.parseFloat(widthField.getText());
        float height = Float.parseFloat(heightField.getText());
        String unit = unitComboBox.getValue();
        float weight = Float.parseFloat(weightField.getText());
        String itemType = itemTypeField.getText().trim();
        String description = descriptionField.getText().trim();
        
        // Create new dimension object
        Dimension newDimension = new Dimension() {
            @Override
            public float getP() { return length; }
            
            @Override
            public float getL() { return width; }
            
            @Override
            public float getT() { return height; }
            
            @Override
            public String getUnit() { return unit; }
        };
        
        parcelService.updateParcelDetails(
            editingParcel.getID(), newDimension, weight, itemType, description
        );
        
        AlertUtil.showInformation("Success", "Parcel updated successfully", null);
        
        if (parcelUpdatedCallback != null) {
            // Refresh the updated parcel and pass it back
            parcelService.getParcelById(editingParcel.getID())
                .ifPresent(parcelUpdatedCallback);
        }
    }
    
    @FXML
    private void handleCancel() {
        closeDialog();
    }
    
    private void closeDialog() {
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }
    
    // Callback setters
    public void setParcelAddedCallback(Consumer<Parcel> callback) {
        this.parcelAddedCallback = callback;
    }
    
    public void setParcelUpdatedCallback(Consumer<Parcel> callback) {
        this.parcelUpdatedCallback = callback;
    }

    @FXML
    private void openBarcodeScanner() {
        try {
            FXMLLoader loader = new FXMLLoader();
            URL fxmlLocation = getClass().getResource("/fxml/BarcodeScanner.fxml");
            
            if (fxmlLocation == null) {
                fxmlLocation = getClass().getResource("/BarcodeScanner.fxml");
            }
            
            if (fxmlLocation == null) {
                fxmlLocation = getClass().getResource("BarcodeScanner.fxml");
            }
            
            if (fxmlLocation == null) {
                throw new RuntimeException("FXML file not found");
            }
            
            loader.setLocation(fxmlLocation);
            Parent root = loader.load();
            
            BarcodeController controller = loader.getController();
            
            // Handler cuma nerima barcode dan item type
            controller.setResultHandler((barcode, itemType) -> {
                Platform.runLater(() -> {
                    handleBarcodeTypeResult(barcode, itemType);
                });
            });
            
            Stage stage = new Stage();
            stage.setTitle("Barcode Scanner - Type Detection");
            Scene scene = new Scene(root, 1200, 650);
            stage.setScene(scene);
            stage.setMinWidth(1150);
            stage.setMinHeight(600);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.show();
            
        } catch (Exception e) {
            System.err.println("Failed to open barcode scanner: " + e.getMessage());
            e.printStackTrace();
            
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Failed to open barcode scanner");
            alert.setContentText("Error: " + e.getMessage());
            alert.show();
        }
    }

    // Method yang sudah diupdate - CUMA isi item type
    private void handleBarcodeTypeResult(String barcode, String itemType) {
        // Cuma set item type field
        if (itemTypeField != null) {
            itemTypeField.setText(itemType);
        }
        
        // Show simple confirmation
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Barcode Applied");
        alert.setHeaderText("Item Type Set");
        alert.setContentText(String.format(
            "Barcode: %s\n" +
            "Item Type: %s\n\n" +
            "Please fill other parcel details manually.", 
            barcode, itemType));
        alert.show();
    }
}