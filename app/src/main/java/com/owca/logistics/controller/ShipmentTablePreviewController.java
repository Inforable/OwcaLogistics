package com.owca.logistics.controller;

import com.owca.logistics.model.Shipment;
import com.owca.logistics.service.IShipmentService;
import com.owca.logistics.config.ServiceRegistry;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class ShipmentTablePreviewController {

    @FXML private TableView<Shipment> shipmentTable;
    @FXML private TableColumn<Shipment, String> shipmentIdColumn;
    @FXML private TableColumn<Shipment, String> senderColumn;
    @FXML private TableColumn<Shipment, String> receiverColumn;
    @FXML private TableColumn<Shipment, String> statusColumn;
    @FXML private TableColumn<Shipment, String> createdDateColumn;

    private final IShipmentService shipmentService = ServiceRegistry.getShipmentService();

    @FXML
    public void initialize() {
        shipmentIdColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getShipmentID()));
        senderColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSender()));
        receiverColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getReceiver()));
        statusColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus().getDisplayName()));
        createdDateColumn.setCellValueFactory(data -> {
            if (data.getValue().getCreatedDate() != null) {
                return new SimpleStringProperty(data.getValue().getCreatedDate().toString());
            } else {
                return new SimpleStringProperty("-");
            }
        });
    }

    public void loadRecentShipments() {
        try {
            List<Shipment> all = shipmentService.getAllShipments();
            List<Shipment> latest = all.stream()
                .sorted(Comparator.comparing(Shipment::getCreatedDate).reversed())
                .limit(5)
                .collect(Collectors.toList());
            shipmentTable.setItems(FXCollections.observableArrayList(latest));
        } catch (Exception e) {
            System.err.println("Failed to load shipments: " + e.getMessage());
        }
    }

    public TableView<Shipment> getShipmentTable() {
        return shipmentTable;
    }
}