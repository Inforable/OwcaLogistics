package com.owca.logistics.controller;

import com.owca.logistics.model.Courier;
import com.owca.logistics.service.ICourierService;
import com.owca.logistics.config.ServiceRegistry;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.util.List;
import java.util.stream.Collectors;

public class CourierTablePreviewController {

    @FXML private TableView<Courier> courierTable;
    @FXML private TableColumn<Courier, String> courierIdColumn;
    @FXML private TableColumn<Courier, String> nameColumn;
    @FXML private TableColumn<Courier, String> genderColumn;
    @FXML private TableColumn<Courier, String> dobColumn;
    @FXML private TableColumn<Courier, String> statusColumn;

    private final ICourierService courierService = ServiceRegistry.getCourierService();

    @FXML
    public void initialize() {
        courierIdColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getUserId()));
        nameColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFullname()));
        genderColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getGender().toString()));
        dobColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getBirthDate().toString()));
        statusColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().isActive() ? "Active" : "Inactive"));
        statusColumn.setCellFactory(column -> new TableCell<Courier, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label statusLabel = new Label(status);
                    if ("Active".equals(status)) {
                        statusLabel.getStyleClass().add("status-active");
                    } else {
                        statusLabel.getStyleClass().add("status-inactive");
                    }
                    setGraphic(statusLabel);
                    setText(null);
                }
            }
        });
    }

    public void loadRecentCouriers() {
        try {
            List<Courier> all = courierService.getAllCouriers();
            List<Courier> active = all.stream()
                .filter(Courier::isActive)
                .limit(5)
                .collect(Collectors.toList());
            courierTable.setItems(FXCollections.observableArrayList(active));
        } catch (Exception e) {
            System.err.println("Failed to load couriers: " + e.getMessage());
        }
    }

    @FXML
    private void handleRefresh() {
        try {
            System.out.println("Refreshing courier table...");
            courierTable.getItems().clear();
            loadRecentCouriers();
            System.out.println("Courier table refreshed successfully");
        } catch (Exception e) {
            System.err.println("Failed to refresh courier table: " + e.getMessage());
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Refresh Error");
            alert.setHeaderText("Failed to refresh courier data");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    public void refresh() {
        handleRefresh();
    }

    public TableView<Courier> getCourierTable() {
        return courierTable;
    }
}