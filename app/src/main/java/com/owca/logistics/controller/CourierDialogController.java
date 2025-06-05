package com.owca.logistics.controller;

import java.time.LocalDate;
import java.util.function.Function;

import com.owca.logistics.enums.Gender;
import com.owca.logistics.model.Courier;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

public class CourierDialogController {

    @FXML private Label dialogTitle;
    @FXML private Label dialogSubtitle;
    @FXML private TextField courierIdField;
    @FXML private TextField nameField;
    @FXML private ComboBox<Gender> genderComboBox;
    @FXML private DatePicker dobPicker;
    @FXML private TextField photoUrlField;
    @FXML private ImageView courierPhoto;
    @FXML private Button actionButton;

    private Stage dialogStage;
    private Courier courier;
    private boolean isAddMode = false;
    private Function<Courier, Boolean> courierSaveHandler;

    @FXML
    private void initialize() {
        // Initialize gender dropdown
        genderComboBox.getItems().addAll(Gender.values());
        
        // Add listener to photo URL field to update preview
        photoUrlField.textProperty().addListener((observable, oldValue, newValue) -> updatePhotoPreview(newValue));
        
        // Set default image
        setDefaultImage();
        
        System.out.println("✅ CourierDialogController initialized");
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
            System.err.println("⚠️ Failed to load default avatar image");
        }
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setCourier(Courier courier) {
        this.courier = courier;
        
        // Populate form fields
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

    public void setAddMode(boolean isAddMode) {
        this.isAddMode = isAddMode;
        
        if (isAddMode) {
            dialogTitle.setText("Add New Courier");
            dialogSubtitle.setText("Enter new courier information. Click add when you're done.");
            actionButton.setText("Add Courier");
            
            // Generate new courier ID
            String newId = generateCourierId();
            courierIdField.setText(newId);
        } else {
            dialogTitle.setText("Edit Courier");
            dialogSubtitle.setText("Update the courier's information. Click update when you're done.");
            actionButton.setText("Update Courier");
        }
    }
    
    private String generateCourierId() {
        // Generate a simple courier ID (in real app, this should be more sophisticated)
        return "C" + String.format("%04d", (int)(Math.random() * 10000));
    }

    public void setCourierSaveHandler(Function<Courier, Boolean> handler) {
        this.courierSaveHandler = handler;
    }

    @FXML
    private void handleClose() {
        dialogStage.close();
    }

    @FXML
    private void handleSave() {
        if (validateInput()) {
            Courier courierToSave;
            
            if (isAddMode) {
                // Create new courier
                courierToSave = new Courier(
                    courierIdField.getText(),
                    nameField.getText(),
                    genderComboBox.getValue(),
                    dobPicker.getValue()
                );
                
                // Set profile picture if provided
                String photoUrl = photoUrlField.getText();
                if (photoUrl != null && !photoUrl.trim().isEmpty()) {
                    courierToSave.setProfilPicPath(photoUrl);
                }
            } else {
                // Update existing courier
                courierToSave = new Courier(
                    courier.getUserId(),
                    nameField.getText(),
                    genderComboBox.getValue(),
                    dobPicker.getValue()
                );
                
                // Set profile picture
                String photoUrl = photoUrlField.getText();
                courierToSave.setProfilPicPath(photoUrl != null ? photoUrl : "");
                
                // Preserve other properties
                courierToSave.setActive(courier.isActive());
                courierToSave.setLastLogin(courier.getLastLogin());
            }
            
            // Call the save handler
            if (courierSaveHandler != null && courierSaveHandler.apply(courierToSave)) {
                dialogStage.close();
            }
        }
    }

    private boolean validateInput() {
        StringBuilder errorMessage = new StringBuilder();

        // Validate name
        if (nameField.getText() == null || nameField.getText().trim().isEmpty()) {
            errorMessage.append("• Full Name is required\n");
        } else if (nameField.getText().trim().length() < 3) {
            errorMessage.append("• Full Name must be at least 3 characters\n");
        }
        
        // Validate gender
        if (genderComboBox.getValue() == null) {
            errorMessage.append("• Gender is required\n");
        }
        
        // Validate date of birth
        if (dobPicker.getValue() == null) {
            errorMessage.append("• Date of Birth is required\n");
        } else if (dobPicker.getValue().isAfter(LocalDate.now().minusYears(18))) {
            errorMessage.append("• Courier must be at least 18 years old\n");
        }

        if (errorMessage.length() == 0) {
            return true;
        } else {
            // Show validation error
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Validation Error");
            alert.setHeaderText("Please correct the following errors:");
            alert.setContentText(errorMessage.toString());
            alert.showAndWait();
            return false;
        }
    }
}