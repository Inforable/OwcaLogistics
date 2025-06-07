package com.owca.logistics.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import com.owca.logistics.component.HeaderController;
import com.owca.logistics.config.ServiceRegistry;
import com.owca.logistics.datastore.IDataStoreAdapter;
import com.owca.logistics.datastore.JsonDataStoreAdapter;
import com.owca.logistics.model.*;
import com.owca.logistics.repository.IParcelRepository;
import com.owca.logistics.repository.ParcelRepository;
import com.owca.logistics.service.*;
import com.owca.logistics.enums.ParcelSystemStatus;
import com.owca.logistics.enums.ShipmentType;

import java.util.stream.Collectors;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
import java.util.Set;
import java.util.HashSet;

public class EditShipmentContentController {
    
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

    // Parcel selection fields
    @FXML private TextField parcelSearchField;
    @FXML private TableView<Parcel> availableParcelsTable;
    @FXML private TableColumn<Parcel, Boolean> selectParcelColumn;
    @FXML private TableColumn<Parcel, String> parcelIdColumn;
    @FXML private TableColumn<Parcel, String> parcelDescriptionColumn;
    @FXML private TableColumn<Parcel, String> parcelWeightColumn;
    @FXML private TableColumn<Parcel, String> parcelTypeColumn;
    @FXML private TableColumn<Parcel, String> parcelStatusColumn;
    @FXML private ListView<String> selectedParcelsList;

    // ✅ NEW: Courier selection fields
    @FXML private TextField courierSearchField;
    @FXML private ComboBox<String> courierGenderFilter;
    @FXML private TableView<Courier> availableCouriersTable;
    @FXML private TableColumn<Courier, Boolean> selectCourierColumn;
    @FXML private TableColumn<Courier, String> courierIdColumn;
    @FXML private TableColumn<Courier, String> courierNameColumn;
    @FXML private TableColumn<Courier, String> courierGenderColumn;
    @FXML private TableColumn<Courier, String> courierStatusColumn;
    @FXML private TextField selectedCourierDisplay;

    // Data for parcel selection
    private ObservableList<Parcel> availableParcels;
    private Set<String> selectedParcelIds;
    private ObservableList<String> selectedParcelsDisplay;
    
    // ✅ NEW: Courier data
    private ObservableList<Courier> availableCouriers;
    private String selectedCourierId = null;
    
    // Services
    private IShipmentService shipmentService;
    private IParcelService parcelService;
    private ICourierService courierService; // ✅ Add this
    private NavigationController navigationController;
    private Shipment currentShipment;
    
    @FXML
    private void initialize() {
        // Set header title
        if (headerController != null) {
            headerController.setDashboardTitle("Edit Shipment");
        }
        
        initializeServices();
        setupForm();
        setupParcelSelection();
        setupCourierSelection();
        setupRealTimeValidation();
        
        loadAvailableParcels();
        loadAvailableCouriers();
        
        System.out.println("✅ EditShipmentContentController initialized");
    }

    // ✅ UPDATED: Use ServiceRegistry
    private void initializeServices() {
        try {
            shipmentService = ServiceRegistry.getShipmentService();
            parcelService = ServiceRegistry.getParcelService();
            courierService = ServiceRegistry.getCourierService();
            
        } catch (Exception e) {
            System.err.println("❌ Failed to initialize services: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ✅ NEW: Setup courier selection
    private void setupCourierSelection() {
        // Add Constraint
        availableCouriersTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Initialize collections
        availableCouriers = FXCollections.observableArrayList();
        
        // Setup courier filter
        courierGenderFilter.getItems().addAll("All Genders", "MALE", "FEMALE");
        courierGenderFilter.setValue("All Genders");
        
        // Setup table columns
        courierIdColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getUserId()));
        courierNameColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getFullname()));
        courierGenderColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getGender().toString()));
        courierStatusColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().isActive() ? "Active" : "Inactive"));
        
        // ✅ Setup selection column with radio buttons (single selection)
        selectCourierColumn.setCellFactory(column -> new TableCell<Courier, Boolean>() {
            private final RadioButton radioButton = new RadioButton();
            
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    Courier courier = getTableRow().getItem();
                    
                    // ✅ IMPORTANT: Check if this courier is the selected one
                    radioButton.setSelected(courier.getUserId().equals(selectedCourierId));
                    
                    radioButton.setOnAction(e -> {
                        if (radioButton.isSelected()) {
                            selectedCourierId = courier.getUserId();
                            updateSelectedCourierDisplay();
                            
                            System.out.println("✅ Selected courier: " + courier.getUserId() + " - " + courier.getFullname());
                            
                            // Clear other radio buttons
                            availableCouriersTable.refresh();
                        }
                    });
                    
                    setGraphic(radioButton);
                }
            }
        });
        
        // Bind table to data
        availableCouriersTable.setItems(availableCouriers);
        
        // Setup search and filter
        courierSearchField.textProperty().addListener((obs, oldVal, newVal) -> filterCouriers());
        courierGenderFilter.setOnAction(e -> filterCouriers());
        
        System.out.println("✅ Courier selection setup completed");
    }
    
    // ✅ NEW: Load available couriers
    private void loadAvailableCouriers() {
        try {
            System.out.println("🔍 Loading available couriers...");
            
            List<Courier> allCouriers = courierService.getAllActiveCouriers();
            System.out.println("👤 Found " + allCouriers.size() + " active couriers");
            
            availableCouriers.clear();
            availableCouriers.addAll(allCouriers);
            
            System.out.println("✅ Added to table: " + availableCouriers.size() + " couriers");
            
        } catch (Exception e) {
            System.err.println("❌ Failed to load couriers: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // ✅ NEW: Filter couriers
    private void filterCouriers() {
        String searchText = courierSearchField.getText();
        String selectedGender = courierGenderFilter.getValue();
        
        try {
            List<Courier> allCouriers = courierService.getAllActiveCouriers();
            List<Courier> filtered = allCouriers.stream()
                .filter(courier -> {
                    // Text search
                    boolean matchesSearch = searchText == null || searchText.trim().isEmpty() ||
                        courier.getUserId().toLowerCase().contains(searchText.toLowerCase()) ||
                        courier.getFullname().toLowerCase().contains(searchText.toLowerCase());
                    
                    // Gender filter
                    boolean matchesGender = selectedGender == null || "All Genders".equals(selectedGender) ||
                        courier.getGender().toString().equals(selectedGender);
                    
                    return matchesSearch && matchesGender;
                })
                .collect(Collectors.toList());
            
            availableCouriers.clear();
            availableCouriers.addAll(filtered);
            
        } catch (Exception e) {
            System.err.println("❌ Failed to filter couriers: " + e.getMessage());
        }
    }
    
    // ✅ Update selected courier display
    private void updateSelectedCourierDisplay() {
        if (selectedCourierId != null) {
            // First try to find in current table
            Optional<Courier> courier = availableCouriers.stream()
                .filter(c -> c.getUserId().equals(selectedCourierId))
                .findFirst();
            
            if (courier.isPresent()) {
                selectedCourierDisplay.setText(
                    courier.get().getUserId() + " - " + courier.get().getFullname());
            } else {
                // Try to get from service if not in current table
                try {
                    Optional<Courier> courierFromService = courierService.getCourierById(selectedCourierId);
                    if (courierFromService.isPresent()) {
                        selectedCourierDisplay.setText(
                            courierFromService.get().getUserId() + " - " + courierFromService.get().getFullname());
                    } else {
                        selectedCourierDisplay.setText("Courier not found: " + selectedCourierId);
                    }
                } catch (Exception e) {
                    selectedCourierDisplay.setText("Error loading courier: " + selectedCourierId);
                    System.err.println("❌ Failed to load courier: " + e.getMessage());
                }
            }
        } else {
            selectedCourierDisplay.setText("No courier selected");
        }
    }
    
    // ✅ NEW: Handle actions
    @FXML
    private void handleRefreshCouriers() {
        loadAvailableCouriers();
        showAlert("Success", "Couriers refreshed successfully!");
    }
    
    @FXML
    private void handleClearCourierSelection() {
        selectedCourierId = null;
        updateSelectedCourierDisplay();
        availableCouriersTable.refresh();
        System.out.println("🔄 Cleared courier selection");
    }
    
    // ✅ NEW: Get selected courier ID
    private String getSelectedCourierId() {
        System.out.println("🔍 getSelectedCourierId() called");
        System.out.println("🔍 selectedCourierId: " + selectedCourierId);
        return selectedCourierId;
    }

    public void setShipment(Shipment shipment) {
        this.currentShipment = shipment;
        
        // ✅ IMPORTANT: Load data first, then prefill
        loadAvailableParcels();
        loadAvailableCouriers(); // ✅ Make sure couriers are loaded before prefill
        
        // ✅ Then prefill the form
        prefillFormData();
    }

    // ✅ UPDATED: Prefill courier in prefillFormData()
    private void prefillFormData() {
        if (currentShipment == null) return;
        
        System.out.println("🔍 Prefilling form with shipment: " + currentShipment.getShipmentID());
        
        // ✅ Basic information prefill (existing code)
        shipmentIdField.setText(currentShipment.getShipmentID());
        shipmentIdField.setDisable(true); // Can't change ID when editing
        
        noResiField.setText(currentShipment.getNoResi());
        destinationField.setText(currentShipment.getDestAddress());
        
        // Type
        typeComboBox.setValue(currentShipment.getType().toString());
        
        // Sender & Receiver
        senderNameField.setText(currentShipment.getSender());
        senderPhoneField.setText(currentShipment.getSenderTelephone());
        receiverNameField.setText(currentShipment.getReceiver());
        receiverPhoneField.setText(currentShipment.getReceiverTelephone());
        
        // Customs data for international shipments
        if (currentShipment.getType() == ShipmentType.INTERNATIONAL && 
            currentShipment instanceof InternationalShipment) {
            
            InternationalShipment intlShipment = (InternationalShipment) currentShipment;
            CustomsData customs = intlShipment.getCustomsData();
            
            if (customs != null) {
                taxCodeField.setText(customs.getTaxCode());
                taxDocPathField.setText(customs.getTaxDocPath());
            }
        }

        // ✅ Prefill selected parcels
        prefillSelectedParcels();
        
        // ✅ NEW: Prefill selected courier (THIS IS KEY!)
        if (currentShipment.hasAssignedCourier()) {
            selectedCourierId = currentShipment.getAssignedCourierId();
            updateSelectedCourierDisplay();
            
            // ✅ IMPORTANT: Refresh the table to show radio button selection
            if (availableCouriersTable != null) {
                availableCouriersTable.refresh();
            }
            
            System.out.println("✅ Pre-selected courier: " + selectedCourierId);
        } else {
            selectedCourierId = null;
            updateSelectedCourierDisplay();
            System.out.println("🔍 No courier assigned to this shipment");
        }
        
        System.out.println("✅ Form prefilled successfully");
    }

    private void prefillSelectedParcels() {
        if (currentShipment.getItemList() != null && !currentShipment.getItemList().isEmpty()) {
            selectedParcelIds.clear();
            
            for (Parcel parcel : currentShipment.getItemList()) {
                selectedParcelIds.add(parcel.getID());
                System.out.println("✅ Pre-selected parcel: " + parcel.getID());
            }
            
            updateSelectedParcelsDisplay();
            System.out.println("✅ Pre-selected " + selectedParcelIds.size() + " parcels");
        }
    }

    public void setNavigationController(NavigationController navigationController) {
        this.navigationController = navigationController;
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
    private void handleUpdateShipment() {
        if (!validateForm()) return;
        
        try {
            // Get form data
            String shipmentId = currentShipment.getShipmentID();
            String noResi = noResiField.getText().trim();
            String destination = destinationField.getText().trim();
            ShipmentType type = ShipmentType.valueOf(typeComboBox.getValue());
            String senderName = senderNameField.getText().trim();
            String senderPhone = senderPhoneField.getText().trim();
            String receiverName = receiverNameField.getText().trim();
            String receiverPhone = receiverPhoneField.getText().trim();
            
            List<String> selectedParcelIds = getSelectedParcelIds();
            String selectedCourierId = getSelectedCourierId(); // ✅ Get selected courier
            
            System.out.println("🔍 Updating shipment with " + selectedParcelIds.size() + " parcels");
            System.out.println("🔍 Selected courier: " + (selectedCourierId != null ? selectedCourierId : "None"));
            System.out.println("🔍 Current courier: " + (currentShipment.hasAssignedCourier() ? currentShipment.getAssignedCourierId() : "None"));
            
            // Create customs data if international
            CustomsData customsData = null;
            if (type == ShipmentType.INTERNATIONAL) {
                String taxCode = taxCodeField.getText().trim();
                String taxDocPath = taxDocPathField.getText().trim();
                customsData = new CustomsData(taxCode, taxDocPath);
            }
            
            // ✅ Use updated method with courier assignment
            Optional<Shipment> updatedShipmentOpt = shipmentService.updateShipment(
                shipmentId,
                noResi,
                destination,
                type,
                senderName,
                senderPhone,
                receiverName,
                receiverPhone,
                selectedParcelIds,
                customsData,
                selectedCourierId  // ✅ Pass courier ID
            );
            
            // ✅ Check if update was successful
            if (updatedShipmentOpt.isPresent()) {
                Shipment updatedShipment = updatedShipmentOpt.get();
                System.out.println("✅ Updated shipment: " + updatedShipment.getShipmentID());
                
                String courierInfo = updatedShipment.hasAssignedCourier() ? 
                                "\nCourier: " + updatedShipment.getAssignedCourierId() + " (Assigned)" : 
                                "\nCourier: Unassigned";
                
                showAlert("Success", "Shipment " + shipmentId + " updated successfully!" +
                        "\nParcels: " + updatedShipment.getItemList().size() + 
                        courierInfo);
                
                // Navigate back to shipment management
                handleBackToShipments();
            } else {
                System.err.println("❌ Shipment not found or could not be updated");
                showAlert("Error", "Shipment not found or could not be updated");
            }
            
        } catch (Exception e) {
            System.err.println("❌ Failed to update shipment: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error", "Failed to update shipment: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleCancel() {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Cancel");
        confirmAlert.setHeaderText("Cancel Shipment Update");
        confirmAlert.setContentText("Are you sure you want to cancel? All update will be lost.");
        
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
        // Add Constraint 
        availableParcelsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        
        // Initialize collections
        availableParcels = FXCollections.observableArrayList();
        selectedParcelIds = new HashSet<>(); // ✅ Use HashSet
        selectedParcelsDisplay = FXCollections.observableArrayList(); // ✅ For display only
        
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
        
        // ✅ FIXED: Setup selection column with checkboxes
        selectParcelColumn.setCellFactory(column -> new TableCell<Parcel, Boolean>() {
            private final CheckBox checkBox = new CheckBox();
            
            @Override
            protected void updateItem(Boolean item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    Parcel parcel = getTableRow().getItem();
                    
                    // ✅ Set initial state based on current selection
                    checkBox.setSelected(selectedParcelIds.contains(parcel.getID()));
                    
                    // ✅ Clear previous listeners to avoid duplicates
                    checkBox.setOnAction(null);
                    
                    // ✅ FIXED: Simple add/remove logic
                    checkBox.setOnAction(e -> {
                        String parcelId = parcel.getID();
                        
                        if (checkBox.isSelected()) {
                            selectedParcelIds.add(parcelId);
                            System.out.println("✅ Added parcel to selection: " + parcelId);
                        } else {
                            selectedParcelIds.remove(parcelId);
                            System.out.println("❌ Removed parcel from selection: " + parcelId);
                        }
                        
                        // ✅ Update display
                        updateSelectedParcelsDisplay();
                        
                        // ✅ Debug final state
                        System.out.println("🔍 Final selection count: " + selectedParcelIds.size());
                        System.out.println("🔍 Selected parcels: " + selectedParcelIds);
                    });
                    
                    setGraphic(checkBox);
                }
            }
        });
        
        // Bind table to data
        availableParcelsTable.setItems(availableParcels);
        selectedParcelsList.setItems(selectedParcelsDisplay); // ✅ Use display list
        
        // Setup search
        parcelSearchField.textProperty().addListener((obs, oldVal, newVal) -> filterParcels());
        
        System.out.println("✅ Parcel selection setup completed");
    }

    private void updateSelectedParcelsDisplay() {
        System.out.println("🔍 updateSelectedParcelsDisplay() called");
        System.out.println("🔍 selectedParcelIds size: " + selectedParcelIds.size());
        System.out.println("🔍 selectedParcelIds contents: " + selectedParcelIds);
        
        // Clear display list
        selectedParcelsDisplay.clear();
        
        // Add display items
        for (String parcelId : selectedParcelIds) {
            Optional<Parcel> foundParcel = availableParcels.stream()
                .filter(p -> p.getID().equals(parcelId))
                .findFirst();
                
            if (foundParcel.isPresent()) {
                Parcel parcel = foundParcel.get();
                String displayText = String.format("%s - %s (%.0fg)", 
                    parcel.getID(), 
                    parcel.getItemType(), 
                    parcel.getWeight());
                selectedParcelsDisplay.add(displayText);
                System.out.println("✅ Added to display: " + displayText);
            }
        }
        
        System.out.println("🔍 Display list size: " + selectedParcelsDisplay.size());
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
            
            // Filter UNREGISTERED parcels manually (like we do in ShipmentDetail)
            List<Parcel> registeredParcels = allParcelsFromRepo.stream()
                .filter(parcel -> parcel.getStatus() == ParcelSystemStatus.UNREGISTERED)
                .collect(Collectors.toList());
            
            System.out.println("✅ UNREGISTERED parcels found: " + registeredParcels.size());
            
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

    private List<String> getSelectedParcelIds() {
        List<String> result = new ArrayList<>(selectedParcelIds);
        
        System.out.println("🔍 getSelectedParcelIds() called");
        System.out.println("🔍 selectedParcelIds size: " + selectedParcelIds.size());
        System.out.println("🔍 selectedParcelIds contents: " + selectedParcelIds);
        System.out.println("🔍 Returning list size: " + result.size());
        
        return result;
    }
    
    @FXML
    private void handleRefreshParcels() {
        loadAvailableParcels();
        selectedParcelIds.clear(); // ✅ Fixed variable name
        updateSelectedParcelsDisplay(); // ✅ Fixed method name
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