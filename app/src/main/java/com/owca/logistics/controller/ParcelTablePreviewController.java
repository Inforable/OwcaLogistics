package com.owca.logistics.controller;

import com.owca.logistics.model.Parcel;
import com.owca.logistics.service.IParcelService;
import com.owca.logistics.config.ServiceRegistry;
import javafx.scene.control.cell.PropertyValueFactory;
import com.owca.logistics.enums.ParcelSystemStatus;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class ParcelTablePreviewController {

    @FXML private TableView<Parcel> parcelTable;
    @FXML private TableColumn<Parcel, String> parcelIdColumn;
    @FXML private TableColumn<Parcel, String> typeColumn;
    @FXML private TableColumn<Parcel, String> weightColumn;
    @FXML private TableColumn<Parcel, String> descriptionColumn;
    @FXML private TableColumn<Parcel, ParcelSystemStatus> statusColumn;

    private final IParcelService parcelService = ServiceRegistry.getParcelService();

    @FXML
    public void initialize() {
        parcelIdColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getID()));
        typeColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getItemType()));
        weightColumn.setCellValueFactory(data -> new SimpleStringProperty(String.valueOf(data.getValue().getWeight())));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusColumn.setCellFactory(column -> new TableCell<Parcel, ParcelSystemStatus>() {
            @Override
            protected void updateItem(ParcelSystemStatus item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    Label statusLabel = new Label(item.toString());
                    switch (item) {
                        case UNREGISTERED:
                            statusLabel.getStyleClass().add("parcel-status-unregistered");
                            break;
                        case REGISTERED:
                            statusLabel.getStyleClass().add("parcel-status-registered");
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

    public void loadRecentParcels() {
        try {
            List<Parcel> all = parcelService.getAllParcels();
            List<Parcel> latest = all.stream()
                .limit(6)
                .collect(Collectors.toList());
            parcelTable.setItems(FXCollections.observableArrayList(latest));
        } catch (Exception e) {
            System.err.println("Failed to load parcels: " + e.getMessage());
        }
    }

    @FXML
    private void handleRefresh() {
        try {
            System.out.println("Refreshing parcel table...");
            parcelTable.getItems().clear();
            loadRecentParcels();
            System.out.println("Parcel table refreshed successfully");
        } catch (Exception e) {
            System.err.println("Failed to refresh parcel table: " + e.getMessage());
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Refresh Error");
            alert.setHeaderText("Failed to refresh parcel data");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    public void refresh() {
        handleRefresh();
    }

    public TableView<Parcel> getParcelTable() {
        return parcelTable;
    }
}