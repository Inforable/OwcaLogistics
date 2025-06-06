package com.owca.logistics.controller;

import com.owca.logistics.config.ServiceRegistry;
import com.owca.logistics.enums.ParcelSystemStatus;
import com.owca.logistics.model.Dimension;
import com.owca.logistics.model.Parcel;
import com.owca.logistics.service.IParcelService;
import com.owca.logistics.util.AlertUtil;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Callback;
import javafx.util.Duration;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class ParcelManagementController {

    @FXML private TableView<Parcel> parcelsTable;
    @FXML private TableColumn<Parcel, String> idColumn;
    @FXML private TableColumn<Parcel, String> dimensionsColumn;
    @FXML private TableColumn<Parcel, Float> weightColumn;
    @FXML private TableColumn<Parcel, String> itemTypeColumn;
    @FXML private TableColumn<Parcel, String> descriptionColumn;
    @FXML private TableColumn<Parcel, ParcelSystemStatus> statusColumn;
    @FXML private TableColumn<Parcel, Void> actionsColumn;
    
    @FXML private TextField searchField;
    @FXML private ComboBox<ParcelStatusFilter> statusFilter;
    
    @FXML private Label totalParcelsLabel;
    @FXML private Label unassignedParcelsLabel;
    @FXML private Label assignedParcelsLabel;
    
    private IParcelService parcelService;
    private ObservableList<Parcel> allParcels;
    private FilteredList<Parcel> filteredParcels;
    
    private enum ParcelStatusFilter {
        ALL("All Parcels"),
        REGISTERED("Registered"),
        ASSIGNED("Assigned"),
        IN_TRANSIT("In Transit"),
        DELIVERED("Delivered");
        
        private final String displayName;
        
        ParcelStatusFilter(String displayName) {
            this.displayName = displayName;
        }
        
        @Override
        public String toString() {
            return displayName;
        }
    }
    
    // Use a timeline for debouncing searches
    private Timeline searchDebouncer = new Timeline();

    @FXML
    private void initialize() {
        // Initialize service
        parcelService = ServiceRegistry.getParcelService();
        
        // Setup table columns
        parcelsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        idColumn.setCellValueFactory(new PropertyValueFactory<>("ID"));
        
        dimensionsColumn.setCellValueFactory(cellData -> {
            Dimension dim = cellData.getValue().getDimension();
            return new SimpleStringProperty(
                String.format("%.2f x %.2f x %.2f %s", 
                dim.getP(), dim.getL(), dim.getT(), dim.getUnit())
            );
        });
        
        weightColumn.setCellValueFactory(new PropertyValueFactory<>("weight"));
        itemTypeColumn.setCellValueFactory(new PropertyValueFactory<>("itemType"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        
        setupActionsColumn();
        
        // Initialize data
        allParcels = FXCollections.observableArrayList();
        filteredParcels = new FilteredList<>(allParcels);
        parcelsTable.setItems(filteredParcels);
        
        // Setup status filter
        statusFilter.getItems().addAll(ParcelStatusFilter.values());
        statusFilter.setValue(ParcelStatusFilter.ALL);
        
        // Load initial data
        loadParcels();
        parcelsTable.setPlaceholder(new Label("No parcels available"));
        
        // Setup CSS after scene is fully initialized
        Platform.runLater(this::loadCSS);
        
        // Setup search debouncer
        searchDebouncer.getKeyFrames().add(
            new KeyFrame(Duration.millis(300), e -> searchParcels())
        );
        searchDebouncer.setCycleCount(1);
        
        // Add listener with debouncing
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            searchDebouncer.stop();
            searchDebouncer.playFromStart();
        });
        
        System.out.println("Parcel Management view initialized");
    }
    
    private void setupActionsColumn() {
        Callback<TableColumn<Parcel, Void>, TableCell<Parcel, Void>> cellFactory = new Callback<>() {
            @Override
            public TableCell<Parcel, Void> call(final TableColumn<Parcel, Void> param) {
                return new TableCell<>() {
                    // Create buttons with ImageView icons instead of text
                    private final Button viewBtn = createIconButton("/images/eye.png");
                    private final Button editBtn = createIconButton("/images/edit-button.png");
                    private final Button deleteBtn = createIconButton("/images/delete-button.png");
                    
                    {
                        viewBtn.setOnAction(e -> showParcelDetails(getTableView().getItems().get(getIndex())));
                        editBtn.setOnAction(e -> showEditParcelDialog(getTableView().getItems().get(getIndex())));
                        deleteBtn.setOnAction(e -> confirmDelete(getTableView().getItems().get(getIndex())));
                        
                        // Add tooltips for accessibility
                        viewBtn.setTooltip(new Tooltip("View Details"));
                        editBtn.setTooltip(new Tooltip("Edit Parcel"));
                        deleteBtn.setTooltip(new Tooltip("Delete Parcel"));
                    }
                    
                    @Override
                    public void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            HBox buttons = new HBox(5);
                            
                            // Add all buttons
                            buttons.getChildren().addAll(viewBtn, editBtn, deleteBtn);
                            
                            // Disable edit/delete based on status
                            Parcel parcel = getTableView().getItems().get(getIndex());
                            boolean canModify = parcel.getStatus() == ParcelSystemStatus.REGISTERED;
                            editBtn.setDisable(!canModify);
                            deleteBtn.setDisable(!canModify);
                            
                            // Make disabled buttons appear grayed out
                            editBtn.setOpacity(canModify ? 1.0 : 0.4);
                            deleteBtn.setOpacity(canModify ? 1.0 : 0.4);
                            
                            setGraphic(buttons);
                        }
                    }
                };
            }
        };
        actionsColumn.setCellFactory(cellFactory);
    }
    
    /**
     * Helper method to create button with icon
     */
    private Button createIconButton(String iconPath) {
        Button button = new Button();
        try {
            ImageView icon = new ImageView(new Image(getClass().getResourceAsStream(iconPath)));
            icon.setFitWidth(16);  // Default size - adjust if needed
            icon.setFitHeight(16);
            icon.setPreserveRatio(true);
            button.setGraphic(icon);
        } catch (Exception e) {
            System.err.println("Failed to load icon: " + iconPath);
            // Fallback to text if icon fails to load
            switch (iconPath) {
                case "/images/eye.png":
                    button.setText("View");
                    break;
                case "/images/edit-button.png":
                    button.setText("Edit");
                    break;
                case "/images/delete-button.png":
                    button.setText("Delete");
                    break;
            }
        }
        
        // Remove default button styling
        button.setStyle(
            "-fx-background-color: transparent; " +
            "-fx-border-color: transparent; " +
            "-fx-padding: 4px; " +
            "-fx-cursor: hand;"
        );
        
        return button;
    }
    
    private void loadParcels() {
        try {
            List<Parcel> parcels = parcelService.getAllParcels();
            allParcels.clear();
            allParcels.addAll(parcels);
            
            // Update stats
            updateStats(parcels);
            
            System.out.println("Loaded " + parcels.size() + " parcels");
        } catch (Exception e) {
            System.err.println("Error loading parcels: " + e.getMessage());
            AlertUtil.showError("Error", "Failed to load parcels", e.getMessage());
        }
    }
    
    private void updateStats(List<Parcel> parcels) {
        int total = parcels.size();
        int unassigned = (int) parcels.stream()
            .filter(p -> p.getStatus() == ParcelSystemStatus.REGISTERED)
            .count();
        int assigned = total - unassigned;
        
        totalParcelsLabel.setText(String.valueOf(total));
        unassignedParcelsLabel.setText(String.valueOf(unassigned));
        assignedParcelsLabel.setText(String.valueOf(assigned));
    }
    
    @FXML
    private void searchParcels() {
        String searchText = searchField.getText().toLowerCase();
        
        filteredParcels.setPredicate(parcel -> {
            if (searchText == null || searchText.isEmpty()) {
                return applyStatusFilter(parcel);
            }
            
            boolean matches = parcel.getID().toLowerCase().contains(searchText) ||
                              parcel.getItemType().toLowerCase().contains(searchText) ||
                              parcel.getDescription().toLowerCase().contains(searchText);
            
            return matches && applyStatusFilter(parcel);
        });
    }
    
    @FXML
    private void filterByStatus() {
        searchParcels(); // Re-apply search with new filter
    }
    
    private boolean applyStatusFilter(Parcel parcel) {
        ParcelStatusFilter filter = statusFilter.getValue();
        if (filter == ParcelStatusFilter.ALL) {
            return true;
        }
        
        ParcelSystemStatus status = parcel.getStatus();
        switch (filter) {
            case REGISTERED:
                return status == ParcelSystemStatus.REGISTERED;
            case ASSIGNED:
                // All statuses where parcel is assigned to a shipment but not shipped yet
                return status == ParcelSystemStatus.SHIPMENT_PENDING ||
                    status == ParcelSystemStatus.SHIPMENT_PROCESSING ||
                    status == ParcelSystemStatus.SHIPMENT_AWAITING_COURIER;
            case IN_TRANSIT:
                return status == ParcelSystemStatus.SHIPMENT_SHIPPED;
            case DELIVERED:
                return status == ParcelSystemStatus.SHIPMENT_ARRIVED;
            default:
                return true;
        }
    }
    
    @FXML
    private void refreshParcels() {
        loadParcels();
        searchParcels(); // Reapply filters after refresh
    }
    
    @FXML
    private void showAddParcelDialog() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/AddEditParcelView.fxml"));
            Parent root = loader.load();
            
            AddEditParcelController controller = loader.getController();
            controller.setParcelAddedCallback(this::onParcelAdded);
            
            Stage dialogStage = new Stage();
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setTitle("Add New Parcel");
            
            Scene scene = new Scene(root);
            dialogStage.setScene(scene);
            
            // Apply CSS
            scene.getStylesheets().add(getClass().getResource("/css/dashboard.css").toExternalForm());
            
            dialogStage.showAndWait();
        } catch (IOException e) {
            System.err.println("Error showing add parcel dialog: " + e.getMessage());
            AlertUtil.showError("Error", "Could not open add parcel dialog", e.getMessage());
        }
    }
    
    private void showEditParcelDialog(Parcel parcel) {
        if (parcel.getStatus() != ParcelSystemStatus.REGISTERED) {
            AlertUtil.showWarning("Cannot Edit", 
                "Only parcels with REGISTERED status can be edited.", 
                "This parcel is already assigned to a shipment.");
            return;
        }
        
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/AddEditParcelView.fxml"));
            Parent root = loader.load();
            
            AddEditParcelController controller = loader.getController();
            controller.setEditMode(parcel);
            controller.setParcelUpdatedCallback(this::onParcelUpdated);
            
            Stage dialogStage = new Stage();
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setTitle("Edit Parcel");
            
            Scene scene = new Scene(root);
            dialogStage.setScene(scene);
            
            // Apply CSS
            scene.getStylesheets().add(getClass().getResource("/css/dashboard.css").toExternalForm());
            
            dialogStage.showAndWait();
        } catch (IOException e) {
            System.err.println("Error showing edit parcel dialog: " + e.getMessage());
            AlertUtil.showError("Error", "Could not open edit parcel dialog", e.getMessage());
        }
    }
    
    private void showParcelDetails(Parcel parcel) {
        // Create an info dialog with parcel details
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Parcel Details");
        alert.setHeaderText("Parcel ID: " + parcel.getID());
        
        Dimension dim = parcel.getDimension();
        String details = String.format(
            "Dimensions: %.2f x %.2f x %.2f %s\n" +
            "Weight: %.2f kg\n" +
            "Item Type: %s\n" +
            "Description: %s\n" +
            "Status: %s",
            dim.getP(), dim.getL(), dim.getT(), dim.getUnit(),
            parcel.getWeight(),
            parcel.getItemType(),
            parcel.getDescription() != null ? parcel.getDescription() : "N/A",
            parcel.getStatus()
        );
        
        alert.setContentText(details);
        alert.showAndWait();
    }
    
    private void confirmDelete(Parcel parcel) {
        if (parcel.getStatus() != ParcelSystemStatus.REGISTERED) {
            AlertUtil.showWarning("Cannot Delete", 
                "Only parcels with REGISTERED status can be deleted.", 
                "This parcel is already assigned to a shipment.");
            return;
        }
        
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Deletion");
        alert.setHeaderText("Delete Parcel: " + parcel.getID());
        alert.setContentText("Are you sure you want to delete this parcel? This action cannot be undone.");
        
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            try {
                boolean deleted = parcelService.deleteParcel(parcel.getID());
                if (deleted) {
                    refreshParcels();
                    AlertUtil.showInformation("Success", "Parcel deleted successfully", null);
                } else {
                    AlertUtil.showWarning("Warning", "Failed to delete parcel", "The parcel may be in use or already deleted.");
                }
            } catch (Exception e) {
                System.err.println("Error deleting parcel: " + e.getMessage());
                AlertUtil.showError("Error", "Failed to delete parcel", e.getMessage());
            }
        }
    }
    
    // Callbacks from AddEditParcelController
    public void onParcelAdded(Parcel newParcel) {
        refreshParcels();
    }
    
    public void onParcelUpdated(Parcel updatedParcel) {
        refreshParcels();
    }
    
    private void loadCSS() {
        try {
            Scene scene = parcelsTable.getScene();
            if (scene != null && !scene.getStylesheets().contains(getClass().getResource("/css/dashboard.css").toExternalForm())) {
                scene.getStylesheets().add(getClass().getResource("/css/dashboard.css").toExternalForm());
            }
        } catch (Exception e) {
            System.err.println("Error loading CSS: " + e.getMessage());
        }
    }
}
