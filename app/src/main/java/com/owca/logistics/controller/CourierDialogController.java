package com.owca.logistics.controller;

import com.owca.logistics.model.Courier;
import com.owca.logistics.enums.Gender;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.UUID;
import java.util.function.Function;

public class CourierDialogController {

    @FXML private Label dialogTitle;
    @FXML private Label dialogSubtitle;
    @FXML private TextField photoUrlField;
    @FXML private ImageView courierPhoto;
    @FXML private TextField nameField;
    @FXML private ComboBox<Gender> genderComboBox;
    @FXML private DatePicker dobPicker;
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
        photoUrlField.textProperty().addListener((observable, oldValue, newValue) -> {
            try {
                Image image = new Image(newValue);
                courierPhoto.setImage(image);
            } catch (Exception e) {
                // If image can't be loaded, use default
                courierPhoto.setImage(new Image(getClass().getResourceAsStream("/images/default-avatar.png")));
            }
        });
        
        // Set default image
        courierPhoto.setImage(new Image(getClass().getResourceAsStream("/images/default-avatar.png")));
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setCourier(Courier courier) {
        this.courier = courier;
        
        // Set form values from courier
        nameField.setText(courier.getFullname());
        genderComboBox.setValue(courier.getGender());
        dobPicker.setValue(courier.getBirthDate());
        
        // Set photo if available
        String photoUrl = courier.getProfilPicPath();
        if (photoUrl != null && !photoUrl.isEmpty()) {
            photoUrlField.setText(photoUrl);
            try {
                courierPhoto.setImage(new Image(photoUrl));
            } catch (Exception e) {
                // If image can't be loaded, use default
                courierPhoto.setImage(new Image(getClass().getResourceAsStream("/images/default-avatar.png")));
            }
        }
    }

    public void setAddMode(boolean isAddMode) {
        this.isAddMode = isAddMode;
        
        if (isAddMode) {
            dialogTitle.setText("Add Courier");
            dialogSubtitle.setText("Enter new courier information. Click save when you're done.");
            actionButton.setText("Add Courier");
        } else {
            dialogTitle.setText("Edit Courier");
            dialogSubtitle.setText("Update the courier's information. Click save when you're done.");
            actionButton.setText("Update Courier");
        }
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
            Courier updatedCourier;
            
            if (isAddMode) {
                // Create new courier with generated ID
                String newId = "C" + String.format("%03d", (int)(Math.random() * 1000));
                updatedCourier = new Courier(
                    newId,
                    nameField.getText(),
                    genderComboBox.getValue(),
                    photoUrlField.getText(),
                    dobPicker.getValue()
                );
            } else {
                // Update existing courier
                updatedCourier = new Courier(
                    courier.getUserId(),
                    nameField.getText(),
                    genderComboBox.getValue(),
                    photoUrlField.getText(),
                    dobPicker.getValue()
                );
            }
            
            if (courierSaveHandler != null && courierSaveHandler.apply(updatedCourier)) {
                dialogStage.close();
            }
        }
    }

    private boolean validateInput() {
        String errorMessage = "";

        if (nameField.getText() == null || nameField.getText().isEmpty()) {
            errorMessage += "Full Name is required\n";
        }
        
        if (genderComboBox.getValue() == null) {
            errorMessage += "Gender is required\n";
        }
        
        if (dobPicker.getValue() == null) {
            errorMessage += "Date of Birth is required\n";
        }

        if (errorMessage.isEmpty()) {
            return true;
        } else {
            // Show validation error
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Invalid Fields");
            alert.setHeaderText("Please correct the invalid fields");
            alert.setContentText(errorMessage);
            alert.showAndWait();
            return false;
        }
    }
}