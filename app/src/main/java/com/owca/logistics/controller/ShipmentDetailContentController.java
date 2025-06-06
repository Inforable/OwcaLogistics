package com.owca.logistics.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import com.owca.logistics.model.Shipment;
import com.owca.logistics.model.ShipmentLog;
import com.owca.logistics.model.Parcel;
import com.owca.logistics.model.CustomsData;
import com.owca.logistics.model.InternationalShipment;
import com.owca.logistics.enums.ShipmentType;

import java.time.format.DateTimeFormatter;

public class ShipmentDetailContentController {
    
    // Basic info labels
    @FXML private Label shipmentTitleLabel;
    @FXML private Label shipmentIdLabel;
    @FXML private Label noResiLabel;
    @FXML private Label typeLabel;
    @FXML private Label statusLabel;
    @FXML private Label createdDateLabel;
    @FXML private Label latestUpdatedDateLabel;
    
    // Sender & Receiver info
    @FXML private Label senderNameLabel;
    @FXML private Label senderPhoneLabel;
    @FXML private Label receiverNameLabel;
    @FXML private Label receiverPhoneLabel;
    @FXML private Label destinationAddressLabel;
    
    // Courier info
    @FXML private Label courierNameLabel;
    
    // Parcels table
    @FXML private TableView<Parcel> parcelsTable;
    @FXML private TableColumn<Parcel, String> parcelIdColumn;
    @FXML private TableColumn<Parcel, String> parcelDescriptionColumn;
    @FXML private TableColumn<Parcel, String> parcelWeightColumn;
    @FXML private TableColumn<Parcel, String> parcelStatusColumn;
    
    // Customs info
    @FXML private VBox customsCard;
    @FXML private Label taxCodeLabel;
    @FXML private Label taxDocPathLabel;
    
    // Shipping log
    @FXML private ListView<String> shipmentLogList;
    
    private Shipment currentShipment;
    private NavigationController navigationController;
    
    @FXML
    private void initialize() {
        setupTable();
        System.out.println("✅ ShipmentDetailContentController initialized");
    }
    
    private void setupTable() {
        // Setup parcel table columns
        parcelIdColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getID()));
        parcelDescriptionColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getDescription()));
        parcelWeightColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getWeight() + "g"));
        parcelStatusColumn.setCellValueFactory(cellData -> 
            new javafx.beans.property.SimpleStringProperty(cellData.getValue().getStatus().toString()));
    }
    
    public void setShipment(Shipment shipment) {
        this.currentShipment = shipment;
        populateShipmentDetails();
    }
    
    private void populateShipmentDetails() {
        if (currentShipment == null) return;
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        
        // Basic information
        shipmentTitleLabel.setText("Shipment Details - " + currentShipment.getShipmentID());
        shipmentIdLabel.setText(currentShipment.getShipmentID());
        noResiLabel.setText(currentShipment.getNoResi());
        typeLabel.setText(currentShipment.getType().toString());
        statusLabel.setText(formatStatus(currentShipment.getStatus()));
        createdDateLabel.setText(currentShipment.getCreatedDate().format(formatter));
        latestUpdatedDateLabel.setText(currentShipment.getLatestUpdatedDate().format(formatter));
        
        // Sender & Receiver
        senderNameLabel.setText(currentShipment.getSender());
        senderPhoneLabel.setText(currentShipment.getSenderTelephone());
        receiverNameLabel.setText(currentShipment.getReceiver());
        receiverPhoneLabel.setText(currentShipment.getReceiverTelephone());
        destinationAddressLabel.setText(currentShipment.getDestAddress());
        
        // Courier
        String courierId = currentShipment.getAssignedCourierId();
        courierNameLabel.setText(courierId != null ? courierId : "Unassigned");
        
        // ✅ FIX: Parcels - Actually populate with the shipment's parcels
        if (currentShipment.getItemList() != null && !currentShipment.getItemList().isEmpty()) {
            // ✅ Add the actual parcels from the shipment
            ObservableList<Parcel> parcels = FXCollections.observableArrayList(currentShipment.getItemList());
            parcelsTable.setItems(parcels);
            System.out.println("✅ Loaded " + parcels.size() + " parcels for shipment: " + currentShipment.getShipmentID());
        } else {
            // ✅ Show empty state with placeholder
            parcelsTable.setItems(FXCollections.observableArrayList());
            parcelsTable.setPlaceholder(new Label("No parcels assigned to this shipment"));
            System.out.println("⚠️ No parcels found for shipment: " + currentShipment.getShipmentID());
        }
        
        // ✅ Customs data (keep your existing logic - no separate method needed)
        if (currentShipment.getType() == ShipmentType.INTERNATIONAL) {
            customsCard.setVisible(true);
            customsCard.setManaged(true);
            
            // ✅ Cast to InternationalShipment to access getCustomsData()
            if (currentShipment instanceof InternationalShipment) {
                InternationalShipment intlShipment = (InternationalShipment) currentShipment;
                CustomsData customs = intlShipment.getCustomsData();
                
                if (customs != null) {
                    taxCodeLabel.setText(customs.getTaxCode());
                    taxDocPathLabel.setText(customs.getTaxDocPath());
                } else {
                    taxCodeLabel.setText("No customs data");
                    taxDocPathLabel.setText("No document");
                }
            } else {
                // Fallback if somehow type is INTERNATIONAL but not InternationalShipment instance
                taxCodeLabel.setText("Error: Invalid shipment type");
                taxDocPathLabel.setText("Error: Invalid shipment type");
            }
        } else {
            customsCard.setVisible(false);
            customsCard.setManaged(false);
        }
        
        // Shipping log
        populateShippingLog();
    }
    
    private void populateShippingLog() {
        if (currentShipment.getLog() == null) return;
        
        ObservableList<String> logItems = FXCollections.observableArrayList();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        
        for (ShipmentLog log : currentShipment.getLog()) {
            String logEntry = String.format("[%s] %s - %s", 
                log.getTimestamp().format(formatter),
                formatStatus(log.getStatus()),
                log.getMessage());
            logItems.add(logEntry);
        }
        
        shipmentLogList.setItems(logItems);
    }
    
    private String formatStatus(com.owca.logistics.enums.ShipmentStatus status) {
        return status.toString().replace("SHIPMENT_", "").replace("_", " ");
    }

    /**
     * Set navigation controller reference
     */
    public void setNavigationController(NavigationController navigationController) {
        this.navigationController = navigationController;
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
    
    @FXML
    private void handleEditShipment() {
        // TODO: Open edit shipment form
        System.out.println("✏️ Opening edit form for shipment: " + currentShipment.getShipmentID());
    }
    
    @FXML
    private void handleAssignCourier() {
        // TODO: Open courier assignment dialog
        System.out.println("👤 Opening courier assignment for: " + currentShipment.getShipmentID());
    }
    
    @FXML
    private void handleChangeCourier() {
        // TODO: Open courier change dialog
        System.out.println("🔄 Changing courier for: " + currentShipment.getShipmentID());
    }
}