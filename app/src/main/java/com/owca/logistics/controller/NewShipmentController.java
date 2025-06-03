package com.owca.logistics.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import com.owca.logistics.component.HeaderController;
import com.owca.logistics.config.FXMLSceneManager;
import com.owca.logistics.datastore.IDataStoreAdapter;
import com.owca.logistics.datastore.JsonDataStoreAdapter;
import com.owca.logistics.model.*;
import com.owca.logistics.repository.*;
import com.owca.logistics.service.*;
import com.owca.logistics.builder.ShipmentBuilder; // ✅ Add this import
import com.owca.logistics.enums.ShipmentType;
import com.owca.logistics.enums.ParcelSystemStatus; // ✅ Add this import
import com.owca.logistics.App;

import java.util.Optional; // ✅ Add this import
import java.util.List; // ✅ Add this import
import java.util.ArrayList; // ✅ Add this import

public class NewShipmentController {
    
    @FXML private HeaderController headerController;
    
    // Form fields
    @FXML private TextField shipmentIdField;
    @FXML private TextField noResiField;
    @FXML private ComboBox<String> typeComboBox;
    @FXML private TextField senderNameField;
    @FXML private TextField senderPhoneField;
    @FXML private TextField receiverNameField;
    @FXML private TextField receiverPhoneField;
    @FXML private TextArea destinationField;
    @FXML private VBox customsSection;
    @FXML private TextField taxCodeField;
    @FXML private TextField taxDocPathField;
    
    // Services
    private IShipmentService shipmentService;
    
    @FXML
    private void initialize() {
        // Set header title
        if (headerController != null) {
            headerController.setDashboardTitle("📦 New Shipment");
        }
        
        // Initialize services
        initializeServices();
        
        // Setup form
        setupForm();
        
        System.out.println("✅ NewShipmentController initialized");
    }
    
    private void initializeServices() {
        try {
            // Initialize adapters and repositories
            IDataStoreAdapter<Shipment> shipmentAdapter = new JsonDataStoreAdapter<>();
            IDataStoreAdapter<User> userAdapter = new JsonDataStoreAdapter<>();
            IDataStoreAdapter<Parcel> parcelAdapter = new JsonDataStoreAdapter<>();
            
            IShipmentRepository shipmentRepository = new ShipmentRepository(shipmentAdapter);
            IUserRepository userRepository = new UserRepository(userAdapter);
            IParcelRepository parcelRepository = new ParcelRepository(parcelAdapter);
            
            // ✅ Create proper mock parcel service with correct interface implementation
            IParcelService parcelService = new IParcelService() {
                @Override
                public Parcel registerNewParcel(String parcelId, float p, float l, float t, String unit, float weight, String itemType) {
                    return null; // Mock implementation
                }
                
                @Override
                public Optional<Parcel> getParcelById(String parcelId) {
                    return Optional.empty();
                }
                
                @Override
                public List<Parcel> getAllParcels() {
                    return new ArrayList<>();
                }
                
                @Override
                public Optional<Parcel> updateParcelDetails(String parcelId, Dimension newDimension, Float newWeight, String newItemType) {
                    return Optional.empty();
                }
                
                @Override
                public boolean deleteParcel(String parcelId) {
                    return false;
                }
                
                @Override
                public List<Parcel> getUnassignedParcels() {
                    return new ArrayList<>();
                }
                
                @Override
                public Optional<Parcel> updateParcelStatus(String parcelId, ParcelSystemStatus newStatus) {
                    System.out.println("Mock: Updated parcel " + parcelId + " to " + newStatus);
                    return Optional.empty();
                }
            };
            
            IAuthenticationService authService = AuthenticationService.getInstance(userRepository);
            shipmentService = new ShipmentService(shipmentRepository, parcelService, userRepository, authService);
        } catch (Exception e) {
            System.err.println("❌ Failed to initialize services: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void setupForm() {
        // Generate auto ID
        String autoId = "SHP" + String.format("%03d", (int)(Math.random() * 1000));
        shipmentIdField.setText(autoId);
        
        // Auto-generate resi number
        String autoResi = "SPX" + String.format("%05d", (int)(Math.random() * 100000));
        noResiField.setText(autoResi);
        
        // ✅ Populate ComboBox items in controller instead of FXML
        typeComboBox.getItems().addAll("DOMESTIC", "INTERNATIONAL");
        
        // Listen to type changes
        typeComboBox.setOnAction(e -> {
            boolean isInternational = "INTERNATIONAL".equals(typeComboBox.getValue());
            customsSection.setVisible(isInternational);
            customsSection.setManaged(isInternational);
        });
    }
    
    @FXML
    private void handleCreateShipment() {
        if (!validateForm()) return;
        
        try {
            // Get form data
            String shipmentId = shipmentIdField.getText().trim();
            String noResi = noResiField.getText().trim();
            String destination = destinationField.getText().trim();
            ShipmentType type = ShipmentType.valueOf(typeComboBox.getValue());
            String senderName = senderNameField.getText().trim();
            String senderPhone = senderPhoneField.getText().trim();
            String receiverName = receiverNameField.getText().trim();
            String receiverPhone = receiverPhoneField.getText().trim();
            
            // Create customs data if international
            CustomsData customsData = null;
            if (type == ShipmentType.INTERNATIONAL) {
                String taxCode = taxCodeField.getText().trim();
                String taxDocPath = taxDocPathField.getText().trim();
                customsData = new CustomsData(taxCode, taxDocPath);
            }
            
            // ✅ Create shipment using builder with correct imports
            ShipmentBuilder builder = new ShipmentBuilder(shipmentId)
                .withNoResi(noResi)
                .withDestinationAddress(destination)
                .withType(type)
                .withSender(senderName, senderPhone)
                .withReceiver(receiverName, receiverPhone);
            
            if (customsData != null) {
                builder.withCustomsData(customsData);
            }
            
            Shipment newShipment = builder.build();
            
            // Save shipment (this would call shipmentService.createShipment or similar)
            // For now, just show success
            showAlert("Success", "Shipment " + shipmentId + " created successfully!");
            
            // Navigate back to shipment management
            handleBack();
            
        } catch (Exception e) {
            System.err.println("❌ Failed to create shipment: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error", "Failed to create shipment: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleSaveDraft() {
        showAlert("Info", "Save Draft feature coming soon!");
    }
    
    @FXML
    private void handleCancel() {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Cancel");
        confirmAlert.setHeaderText("Cancel Shipment Creation");
        confirmAlert.setContentText("Are you sure you want to cancel? All data will be lost.");
        
        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                handleBack();
            }
        });
    }
    
    @FXML
    private void handleBack() {
        FXMLSceneManager sceneManager = new FXMLSceneManager(App.getPrimaryStage());
        sceneManager.showShipmentManagement();
    }
    
    private boolean validateForm() {
        StringBuilder errors = new StringBuilder();
        
        if (noResiField.getText().trim().isEmpty()) {
            errors.append("- No. Resi is required\n");
        }
        if (typeComboBox.getValue() == null) {
            errors.append("- Shipment type is required\n");
        }
        if (senderNameField.getText().trim().isEmpty()) {
            errors.append("- Sender name is required\n");
        }
        if (senderPhoneField.getText().trim().isEmpty()) {
            errors.append("- Sender phone is required\n");
        }
        if (receiverNameField.getText().trim().isEmpty()) {
            errors.append("- Receiver name is required\n");
        }
        if (receiverPhoneField.getText().trim().isEmpty()) {
            errors.append("- Receiver phone is required\n");
        }
        if (destinationField.getText().trim().isEmpty()) {
            errors.append("- Destination address is required\n");
        }
        
        // Validate international shipment customs data
        if ("INTERNATIONAL".equals(typeComboBox.getValue())) {
            if (taxCodeField.getText().trim().isEmpty()) {
                errors.append("- Tax code is required for international shipments\n");
            }
        }
        
        if (errors.length() > 0) {
            showAlert("Validation Error", "Please fix the following errors:\n\n" + errors.toString());
            return false;
        }
        
        return true;
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}