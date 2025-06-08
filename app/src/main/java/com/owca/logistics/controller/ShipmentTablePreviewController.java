package com.owca.logistics.controller;

import com.owca.logistics.model.Shipment;
import com.owca.logistics.service.IShipmentService;
import com.owca.logistics.config.ServiceRegistry;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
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
        statusColumn.setCellFactory(column -> new TableCell<Shipment, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label statusLabel = new Label(status);
                    switch (status) {
                        case "PENDING":
                            statusLabel.getStyleClass().add("status-pending");
                            break;
                        case "PROCESSING":
                            statusLabel.getStyleClass().add("status-processing");
                            break;
                        case "AWAITING COURIER":
                            statusLabel.getStyleClass().add("status-awaiting-courier");
                            break;
                        case "SHIPPED":
                            statusLabel.getStyleClass().add("status-shipped");
                            break;
                        case "ARRIVED":
                            statusLabel.getStyleClass().add("status-arrived");
                            break;
                        case "FAILED":
                            statusLabel.getStyleClass().add("status-failed");
                            break;
                        default:
                            break;
                    }
                    setGraphic(statusLabel);
                    setText(null);
                }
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

    @FXML
    private void handleRefresh() {
        try {
            System.out.println("Refreshing shipment table...");
            shipmentTable.getItems().clear();
            loadRecentShipments();
            System.out.println("Shipment table refreshed successfully");
        } catch (Exception e) {
            System.err.println("Failed to refresh shipment table: " + e.getMessage());
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Refresh Error");
            alert.setHeaderText("Failed to refresh shipment data");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    public void refresh() {
        handleRefresh();
    }

    public TableView<Shipment> getShipmentTable() {
        return shipmentTable;
    }
}