package com.owca.logistics.controller;

import java.time.LocalDate;
import java.util.function.Consumer;

import com.owca.logistics.enums.Gender;
import com.owca.logistics.model.Courier;
import com.owca.logistics.service.ICourierService;
import com.owca.logistics.config.ServiceRegistry;
import com.owca.logistics.util.AlertUtil;
import com.owca.logistics.util.ValidationUtil;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

public class AddEditCourierController {

    @FXML private Label dialogTitle;
    @FXML private TextField courierIdField;
    @FXML private TextField nameField;
    @FXML private ComboBox<Gender> genderComboBox;
    @FXML private DatePicker dobPicker;
    @FXML private TextField photoUrlField;
    @FXML private ImageView courierPhoto;

    private ICourierService courierService;
    private Stage dialogStage;
    private Courier editingCourier;
    private boolean editMode = false;
    
    // Callbacks
    private Consumer<Courier> courierAddedCallback;
    private Consumer<Courier> courierUpdatedCallback;

    @FXML
    private void initialize() {
        // Initialize service
        courierService = ServiceRegistry.getCourierService();
        
        // Initialize gender dropdown
        genderComboBox.getItems().addAll(Gender.values());
        
        // Add listener to photo URL field to update preview
        photoUrlField.textProperty().addListener((observable, oldValue, newValue) -> 
            updatePhotoPreview(newValue));
        
        // Set default image
        setDefaultImage();
        
        // Field validation
        ValidationUtil.addTextLengthValidation(nameField, 3, 50);
        
        System.out.println("AddEditCourierController initialized");
    }
    
    public void setCourierAddedCallback(Consumer<Courier> callback) {
        this.courierAddedCallback = callback;
    }
    
    public void setCourierUpdatedCallback(Consumer<Courier> callback) {
        this.courierUpdatedCallback = callback;
    }
    
    // Set edit mode for updating existing courier
    public void setEditMode(Courier courier) {
        this.editingCourier = courier;
        this.editMode = true;
        
        dialogTitle.setText("Edit Courier");
        
        // Populate fields with existing data
        courierIdField.setText(courier.getUserId());
        nameField.setText(courier.getFullname());
        genderComboBox.setValue(courier.getGender());
        dobPicker.setValue(courier.getBirthDate());
        
        String photoUrl = courier.getProfilPicPath();
        if (photoUrl != null && !photoUrl.isEmpty()) {
            photoUrlField.setText(photoUrl);
            updatePhotoPreview(photoUrl);
        }
    }
    
    private void updatePhotoPreview(String photoUrl) {
        if (photoUrl == null || photoUrl.trim().isEmpty()) {
            setDefaultImage();
            return;
        }
        
        try {
            Image image = new Image(photoUrl, true); // Load in background
            courierPhoto.setImage(image);
        } catch (Exception e) {
            System.err.println("⚠️ Failed to load image: " + photoUrl);
            setDefaultImage();
        }
    }
    
    private void setDefaultImage() {
        try {
            Image defaultImage = new Image(getClass().getResourceAsStream("/images/default-avatar.png"));
            courierPhoto.setImage(defaultImage);
        } catch (Exception e) {
            System.err.println("⚠️ Failed to load default avatar image - using placeholder");
            // Create a simple placeholder or leave empty
        }
    }
    
    private String generateCourierId() {
        // Generate a simple courier ID (in real app, this should be more sophisticated)
        return "CR" + String.format("%04d", (int)(Math.random() * 10000));
    }

    @FXML
    private void handleCancel() {
        closeDialog();
    }

    @FXML
    private void handleSave() {
        if (!validateFields()) {
            return;
        }
        
        try {
            if (editMode) {
                updateCourier();
            } else {
                createNewCourier();
            }
            
            closeDialog();
        } catch (Exception e) {
            System.err.println("Error saving courier: " + e.getMessage());
            AlertUtil.showError("Error", "Failed to save courier", e.getMessage());
        }
    }
    
    private boolean validateFields() {
        // Check required fields
        if (nameField.getText().trim().isEmpty() ||
            genderComboBox.getValue() == null ||
            dobPicker.getValue() == null) {
            
            AlertUtil.showWarning("Validation Error", "All fields are required", 
                "Please fill in all required fields before saving.");
            return false;
        }
        
        // Check name length
        if (nameField.getText().trim().length() < 3) {
            AlertUtil.showWarning("Validation Error", "Invalid name", 
                "Full name must be at least 3 characters long.");
            return false;
        }
        
        // Check age (must be at least 18)
        if (dobPicker.getValue().isAfter(LocalDate.now().minusYears(18))) {
            AlertUtil.showWarning("Validation Error", "Invalid age", 
                "Courier must be at least 18 years old.");
            return false;
        }
        
        return true;
    }
    
    private void createNewCourier() {
        String courierId = editMode ? editingCourier.getUserId() : generateCourierId();
        String name = nameField.getText().trim();
        Gender gender = genderComboBox.getValue();
        LocalDate birthDate = dobPicker.getValue();
        String photoUrl = photoUrlField.getText().trim();
        
        Courier newCourier = new Courier(courierId, name, gender, birthDate);
        
        // Set profile picture if provided
        if (!photoUrl.isEmpty()) {
            newCourier.setProfilPicPath(photoUrl);
        }
        
        // Save through service
        courierService.addNewCourier(
            newCourier.getUserId(), 
            newCourier.getFullname(), 
            newCourier.getGender(), 
            newCourier.getProfilPicPath(), 
            newCourier.getBirthDate()
        );
        
        AlertUtil.showInformation("Success", "Courier created successfully", null);
        
        if (courierAddedCallback != null) {
            courierAddedCallback.accept(newCourier);
        }
    }
    
    private void updateCourier() {
        String name = nameField.getText().trim();
        Gender gender = genderComboBox.getValue();
        LocalDate birthDate = dobPicker.getValue();
        String photoUrl = photoUrlField.getText().trim();
        
        // Create updated courier object
        Courier updatedCourier = new Courier(
            editingCourier.getUserId(), 
            name, 
            gender, 
            birthDate
        );
        
        // Set profile picture
        updatedCourier.setProfilPicPath(photoUrl);
        
        // Preserve other properties
        updatedCourier.setActive(editingCourier.isActive());
        updatedCourier.setLastLogin(editingCourier.getLastLogin());
        
        // Update through service
        courierService.updateCourier(
            updatedCourier.getUserId(), 
            updatedCourier.getFullname(), 
            updatedCourier.getGender(), 
            updatedCourier.getProfilPicPath(), 
            updatedCourier.getBirthDate(), 
            updatedCourier.isActive()
        );

        AlertUtil.showInformation("Success", "Courier updated successfully", null);
        
        if (courierUpdatedCallback != null) {
            courierUpdatedCallback.accept(updatedCourier);
        }
    }
    
    private void closeDialog() {
        dialogStage = (Stage) dialogTitle.getScene().getWindow();
        if (dialogStage != null) {
            dialogStage.close();
        } else System.err.println("Dialog stage is null, cannot close dialog");
    }
}
