package com.owca.logistics.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import com.owca.logistics.component.HeaderController;
import com.owca.logistics.datastore.IDataStoreAdapter;
import com.owca.logistics.datastore.JsonDataStoreAdapter;
import com.owca.logistics.model.*;
import com.owca.logistics.repository.*;
import com.owca.logistics.service.*;
import com.owca.logistics.enums.ParcelSystemStatus;
import com.owca.logistics.enums.ShipmentType;

import java.util.stream.Collectors;
import java.util.List;
import java.util.ArrayList;

public class NewShipmentContentController {
    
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

    // parcel selection fields
    @FXML private TextField parcelSearchField;
    @FXML private TableView<Parcel> availableParcelsTable;
    @FXML private TableColumn<Parcel, Boolean> selectParcelColumn;
    @FXML private TableColumn<Parcel, String> parcelIdColumn;
    @FXML private TableColumn<Parcel, String> parcelDescriptionColumn;
    @FXML private TableColumn<Parcel, String> parcelWeightColumn;
    @FXML private TableColumn<Parcel, String> parcelTypeColumn;
    @FXML private TableColumn<Parcel, String> parcelStatusColumn;
    @FXML private ListView<String> selectedParcelsList;

    // Data for parcel selection
    private ObservableList<Parcel> availableParcels;
    private ObservableList<String> selectedParcels;
    private IParcelService parcelService;
    
    // Services
    private IShipmentService shipmentService;
    private NavigationController navigationController;
    
    @FXML
    private void initialize() {
        // Set header title
        if (headerController != null) {
            headerController.setDashboardTitle("Create New Shipment");
        }
        
        initializeServices();
        setupForm();
        setupParcelSelection();    // ✅ This creates availableParcels
        setupRealTimeValidation();
        
        // ✅ Move loadAvailableParcels() to AFTER setupParcelSelection()
        loadAvailableParcels();
        
        System.out.println("✅ NewShipmentContentController initialized");
    }

    public void setNavigationController(NavigationController navigationController) {
        this.navigationController = navigationController;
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
            
            // ✅ Use real ParcelService instead of mock
            IParcelService parcelService = new ParcelService(parcelRepository);
            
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
            String noResi = noResiField.getText().trim(); // ✅ Add this
            String destination = destinationField.getText().trim();
            ShipmentType type = ShipmentType.valueOf(typeComboBox.getValue());
            String senderName = senderNameField.getText().trim();
            String senderPhone = senderPhoneField.getText().trim();
            String receiverName = receiverNameField.getText().trim();
            String receiverPhone = receiverPhoneField.getText().trim();
            
            // Get selected parcels (we'll implement this)
            List<String> selectedParcelIds = getSelectedParcelIds(); // ✅ Add this
            
            // Create customs data if international
            CustomsData customsData = null;
            if (type == ShipmentType.INTERNATIONAL) {
                String taxCode = taxCodeField.getText().trim();
                String taxDocPath = taxDocPathField.getText().trim();
                customsData = new CustomsData(taxCode, taxDocPath);
            }
            
            // ✅ Fix the service call with correct parameters
            Shipment newShipment = shipmentService.createNewShipment(
                shipmentId,           // shipmentID
                noResi,              // noResi - ✅ Add this parameter
                destination,          // destAddress
                type,                // type
                senderName,          // senderName
                senderPhone,         // senderPhone
                receiverName,        // receiverName
                receiverPhone,       // receiverPhone
                selectedParcelIds,   // parcelIds - ✅ Real parcel selection
                customsData          // customsData
            );
            
            System.out.println("✅ Created shipment: " + newShipment.getShipmentID());
            showAlert("Success", "Shipment " + shipmentId + " created successfully!\n\nStatus: " + 
                     newShipment.getStatus().getDisplayName());
            
            // Navigate back to shipment management
            handleBackToShipments();
            
        } catch (IllegalArgumentException e) {
            System.err.println("❌ Validation error: " + e.getMessage());
            showAlert("Validation Error", e.getMessage());
            
        } catch (Exception e) {
            System.err.println("❌ Failed to create shipment: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error", "Failed to create shipment: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleCancel() {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Cancel");
        confirmAlert.setHeaderText("Cancel Shipment Creation");
        confirmAlert.setContentText("Are you sure you want to cancel? All data will be lost.");
        
        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                handleBackToShipments(); // ✅ Use navigation controller
            }
        });
    }
    
    @FXML
    private void handleBackToShipments() {
        try {
            System.out.println("🔙 Navigating back to shipment management");
            
            if (navigationController != null) {
                navigationController.showShipmentManagement();
            } else {
                System.err.println("❌ NavigationController not set!");
            }
            
        } catch (Exception e) {
            System.err.println("❌ Failed to navigate back: " + e.getMessage());
        }
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void setupParcelSelection() {
        // Initialize collections
        availableParcels = FXCollections.observableArrayList();
        selectedParcels = FXCollections.observableArrayList();
        
        // Setup table columns
        parcelIdColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getID()));
        parcelDescriptionColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getDescription()));
        parcelWeightColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(String.valueOf(cellData.getValue().getWeight())));
        parcelTypeColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getItemType()));
        parcelStatusColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getStatus().toString()));
        
        // Setup selection column with checkboxes
        selectParcelColumn.setCellFactory(column -> new TableCell<Parcel, Boolean>() {
            private final CheckBox checkBox = new CheckBox();
            
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Parcel parcel = getTableView().getItems().get(getIndex());
                    checkBox.setSelected(selectedParcels.contains(parcel.getID()));
                    checkBox.setOnAction(e -> {
                        if (checkBox.isSelected()) {
                            if (!selectedParcels.contains(parcel.getID())) {
                                selectedParcels.add(parcel.getID());
                            }
                        } else {
                            selectedParcels.remove(parcel.getID());
                        }
                        updateSelectedParcelsList();
                    });
                    setGraphic(checkBox);
                }
            }
        });
        
        // Bind table to data
        availableParcelsTable.setItems(availableParcels);
        selectedParcelsList.setItems(selectedParcels);
        
        // Setup search
        parcelSearchField.textProperty().addListener((obs, oldVal, newVal) -> filterParcels());
    }
    
    private void loadAvailableParcels() {
        try {
            System.out.println("🔍 Loading available parcels...");
            
            // ✅ Let's try the direct repository approach first
            IDataStoreAdapter<Parcel> parcelAdapter = new JsonDataStoreAdapter<>();
            IParcelRepository parcelRepository = new ParcelRepository(parcelAdapter);
            
            // Debug: Test direct repository access
            List<Parcel> allParcelsFromRepo = parcelRepository.findAll();
            System.out.println("📦 Direct from repository - Total parcels: " + allParcelsFromRepo.size());
            
            for (Parcel parcel : allParcelsFromRepo) {
                System.out.println("  " + parcel.getID() + " - Status: " + parcel.getStatus());
            }
            
            // Filter REGISTERED parcels manually (like we do in ShipmentDetail)
            List<Parcel> registeredParcels = allParcelsFromRepo.stream()
                .filter(parcel -> parcel.getStatus() == ParcelSystemStatus.REGISTERED)
                .collect(Collectors.toList());
            
            System.out.println("✅ REGISTERED parcels found: " + registeredParcels.size());
            
            // Add to table (same pattern as ShipmentDetail)
            availableParcels.clear();
            availableParcels.addAll(registeredParcels);
            
            System.out.println("✅ Added to table: " + availableParcels.size() + " parcels");
            
        } catch (Exception e) {
            System.err.println("❌ Failed to load parcels: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void filterParcels() {
        String searchText = parcelSearchField.getText();
        if (searchText == null || searchText.trim().isEmpty()) {
            loadAvailableParcels();
            return;
        }
        
        try {
            List<Parcel> allParcels = parcelService.getUnassignedParcels();
            List<Parcel> filtered = allParcels.stream()
                .filter(parcel -> 
                    parcel.getID().toLowerCase().contains(searchText.toLowerCase()) ||
                    parcel.getItemType().toLowerCase().contains(searchText.toLowerCase()) ||
                    (parcel.getDescription() != null && 
                     parcel.getDescription().toLowerCase().contains(searchText.toLowerCase())))
                .collect(Collectors.toList());
            
            availableParcels.clear();
            availableParcels.addAll(filtered);
        } catch (Exception e) {
            System.err.println("❌ Failed to filter parcels: " + e.getMessage());
        }
    }
    
    private void updateSelectedParcelsList() {
        // Update the ListView to show selected parcel details
        selectedParcelsList.getItems().clear();
        for (String parcelId : selectedParcels) {
            availableParcels.stream()
                .filter(p -> p.getID().equals(parcelId))
                .findFirst()
                .ifPresent(parcel -> {
                    String displayText = String.format("%s - %s (%.0fg)", 
                        parcel.getID(), 
                        parcel.getItemType(), 
                        parcel.getWeight());
                    selectedParcelsList.getItems().add(displayText);
                });
        }
    }
    
    private List<String> getSelectedParcelIds() {
        return new ArrayList<>(selectedParcels);
    }
    
    @FXML
    private void handleRefreshParcels() {
        loadAvailableParcels();
        selectedParcels.clear();
        updateSelectedParcelsList();
        showAlert("Success", "Parcels refreshed successfully!");
    }

    private boolean validateForm() {
        StringBuilder errors = new StringBuilder();
        
        // ✅ Basic required field validation
        String shipmentId = shipmentIdField.getText().trim();
        if (shipmentId.isEmpty()) {
            errors.append("• Shipment ID is required\n");
        }
        
        String noResi = noResiField.getText().trim();
        if (noResi.isEmpty()) {
            errors.append("• No. Resi is required\n");
        }
        
        if (typeComboBox.getValue() == null) {
            errors.append("• Shipment type is required\n");
        }
        
        String senderName = senderNameField.getText().trim();
        if (senderName.isEmpty()) {
            errors.append("• Sender name is required\n");
        }
        
        String senderPhone = senderPhoneField.getText().trim();
        if (senderPhone.isEmpty()) {
            errors.append("• Sender phone is required\n");
        } else if (!isValidPhoneNumber(senderPhone)) {
            errors.append("• Sender phone must be a valid phone number\n");
        }
        
        String receiverName = receiverNameField.getText().trim();
        if (receiverName.isEmpty()) {
            errors.append("• Receiver name is required\n");
        }
        
        String receiverPhone = receiverPhoneField.getText().trim();
        if (receiverPhone.isEmpty()) {
            errors.append("• Receiver phone is required\n");
        } else if (!isValidPhoneNumber(receiverPhone)) {
            errors.append("• Receiver phone must be a valid phone number\n");
        }
        
        String destination = destinationField.getText().trim();
        if (destination.isEmpty()) {
            errors.append("• Destination address is required\n");
        }
        
        // ✅ International shipment customs validation (simple)
        if ("INTERNATIONAL".equals(typeComboBox.getValue())) {
            String taxCode = taxCodeField.getText().trim();
            if (taxCode.isEmpty()) {
                errors.append("• Tax code is required for international shipments\n");
            }
        }
        
        if (errors.length() > 0) {
            showAlert("Validation Error", "Please fix the following errors:\n\n" + errors.toString());
            return false;
        }
        
        return true;
    }
    
    /**
     * ✅ Simple phone number validation
     * Just check if it contains digits and reasonable length
     */
    private boolean isValidPhoneNumber(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return false;
        }
        
        // Remove spaces, hyphens, parentheses
        String cleanPhone = phone.replaceAll("[\\s\\-\\(\\)]", "");
        
        // Check if it has digits and reasonable length (8-15 digits)
        return cleanPhone.matches("^[+]?\\d{8,15}$");
    }
    
    /**
     * ✅ Simple real-time validation feedback
     */
    private void setupRealTimeValidation() {
        // Show/hide customs section based on type
        typeComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            if ("INTERNATIONAL".equals(newVal)) {
                customsSection.setVisible(true);
                customsSection.setManaged(true);
            } else {
                customsSection.setVisible(false);
                customsSection.setManaged(false);
                // Clear customs fields
                taxCodeField.clear();
                taxDocPathField.clear();
            }
        });
        
        // Simple phone validation feedback
        senderPhoneField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) { // When field loses focus
                String phone = senderPhoneField.getText().trim();
                if (!phone.isEmpty() && !isValidPhoneNumber(phone)) {
                    senderPhoneField.setStyle("-fx-border-color: red;");
                } else {
                    senderPhoneField.setStyle("");
                }
            }
        });
        
        receiverPhoneField.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) { // When field loses focus
                String phone = receiverPhoneField.getText().trim();
                if (!phone.isEmpty() && !isValidPhoneNumber(phone)) {
                    receiverPhoneField.setStyle("-fx-border-color: red;");
                } else {
                    receiverPhoneField.setStyle("");
                }
            }
        });
    }

}