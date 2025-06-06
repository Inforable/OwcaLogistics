package com.owca.logistics.controller;

import com.owca.logistics.config.ServiceRegistry;
import com.owca.logistics.model.Dimension;
import com.owca.logistics.model.Parcel;
import com.owca.logistics.service.IParcelService;

import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleFloatProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.stage.Stage;

import java.util.List;
import java.util.stream.Collectors;

public class ParcelSelectionDialogController {

    @FXML private TextField searchField;
    @FXML private TableView<ParcelWrapper> availableParcelsTable;
    @FXML private TableColumn<ParcelWrapper, Boolean> selectColumn;
    @FXML private TableColumn<ParcelWrapper, String> idColumn;
    @FXML private TableColumn<ParcelWrapper, String> dimensionsColumn;
    @FXML private TableColumn<ParcelWrapper, Float> weightColumn;
    @FXML private TableColumn<ParcelWrapper, String> itemTypeColumn;
    @FXML private TableColumn<ParcelWrapper, String> descriptionColumn;
    @FXML private Label selectionCountLabel;
    
    private IParcelService parcelService;
    private ObservableList<ParcelWrapper> allParcels;
    private FilteredList<ParcelWrapper> filteredParcels;
    
    // Callback for selected parcels
    private ParcelSelectionCallback selectionCallback;
    
    public interface ParcelSelectionCallback {
        void onParcelsSelected(List<Parcel> selectedParcels);
    }
    
    @FXML
    private void initialize() {
        parcelService = ServiceRegistry.getParcelService();
        
        // Setup columns
        selectColumn.setCellFactory(CheckBoxTableCell.forTableColumn(selectColumn));
        selectColumn.setCellValueFactory(cellData -> cellData.getValue().selectedProperty());
        
        idColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getParcel().getID()));
            
        dimensionsColumn.setCellValueFactory(cellData -> {
            Dimension dim = cellData.getValue().getParcel().getDimension();
            return new SimpleStringProperty(
                String.format("%.2f x %.2f x %.2f %s", 
                dim.getP(), dim.getL(), dim.getT(), dim.getUnit())
            );
        });
        
        weightColumn.setCellValueFactory(cellData -> 
            new SimpleFloatProperty(cellData.getValue().getParcel().getWeight()).asObject());
            
        itemTypeColumn.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getParcel().getItemType()));
        
        descriptionColumn.setCellValueFactory(cellData ->
            new SimpleStringProperty(cellData.getValue().getParcel().getDescription()));
        
        // Make checkbox column editable
        selectColumn.setEditable(true);
        availableParcelsTable.setEditable(true);
        
        // Initialize data
        allParcels = FXCollections.observableArrayList();
        filteredParcels = new FilteredList<>(allParcels);
        availableParcelsTable.setItems(filteredParcels);
        
        // Setup selection listener for count label
        allParcels.forEach(pw -> pw.selectedProperty().addListener((obs, oldVal, newVal) -> updateSelectionCount()));
        
        // Load data
        loadParcels();
        
        System.out.println("Parcel Selection dialog initialized");
    }
    
    private void loadParcels() {
        try {
            List<Parcel> unassignedParcels = parcelService.getUnassignedParcels();
            
            allParcels.clear();
            unassignedParcels.forEach(parcel -> {
                ParcelWrapper wrapper = new ParcelWrapper(parcel);
                allParcels.add(wrapper);
                
                // Add listener for this new wrapper
                wrapper.selectedProperty().addListener((obs, oldVal, newVal) -> updateSelectionCount());
            });
            
            updateSelectionCount();
            
            System.out.println("Loaded " + unassignedParcels.size() + " unassigned parcels");
        } catch (Exception e) {
            System.err.println("Error loading unassigned parcels: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void updateSelectionCount() {
        int count = (int) allParcels.stream()
            .filter(pw -> pw.isSelected())
            .count();
        
        selectionCountLabel.setText(count + " parcels selected");
    }
    
    @FXML
    private void handleSearch() {
        String searchText = searchField.getText().toLowerCase();
        
        filteredParcels.setPredicate(wrapper -> {
            if (searchText == null || searchText.isEmpty()) {
                return true;
            }
            
            Parcel parcel = wrapper.getParcel();
            return parcel.getID().toLowerCase().contains(searchText) ||
                   parcel.getItemType().toLowerCase().contains(searchText);
        });
    }
    
    @FXML
    private void handleCancel() {
        closeDialog();
    }
    
    @FXML
    private void handleAddSelected() {
        List<Parcel> selectedParcels = allParcels.stream()
            .filter(ParcelWrapper::isSelected)
            .map(ParcelWrapper::getParcel)
            .collect(Collectors.toList());
        
        if (selectedParcels.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("No Selection");
            alert.setHeaderText("No parcels selected");
            alert.setContentText("Please select at least one parcel to add.");
            alert.showAndWait();
            return;
        }
        
        if (selectionCallback != null) {
            selectionCallback.onParcelsSelected(selectedParcels);
        }
        
        closeDialog();
    }
    
    private void closeDialog() {
        Stage stage = (Stage) searchField.getScene().getWindow();
        stage.close();
    }
    
    public void setSelectionCallback(ParcelSelectionCallback callback) {
        this.selectionCallback = callback;
    }
    
    // Helper class to wrap Parcel with a selected property
    public static class ParcelWrapper {
        private final Parcel parcel;
        private final SimpleBooleanProperty selected = new SimpleBooleanProperty(false);
        
        public ParcelWrapper(Parcel parcel) {
            this.parcel = parcel;
        }
        
        public Parcel getParcel() {
            return parcel;
        }
        
        public boolean isSelected() {
            return selected.get();
        }
        
        public void setSelected(boolean selected) {
            this.selected.set(selected);
        }
        
        public SimpleBooleanProperty selectedProperty() {
            return selected;
        }
    }
}
