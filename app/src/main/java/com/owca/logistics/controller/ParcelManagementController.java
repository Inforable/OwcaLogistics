package com.owca.logistics.controller;

import com.owca.logistics.config.ServiceRegistry;
import com.owca.logistics.enums.ParcelSystemStatus;
import com.owca.logistics.model.Dimension;
import com.owca.logistics.model.Parcel;
import com.owca.logistics.service.IParcelService;
import com.owca.logistics.util.AlertUtil;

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
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.IOException;
import java.util.ArrayList;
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
    
    // Pagination controls
    @FXML private Button firstPageBtn;
    @FXML private Button prevPageBtn;
    @FXML private Button nextPageBtn;
    @FXML private Button lastPageBtn;
    @FXML private HBox pageNumbersContainer;
    @FXML private Label pageInfoLabel;
    @FXML private ComboBox<String> itemsPerPageCombo;
    
    private IParcelService parcelService;
    private ObservableList<Parcel> allParcels;
    private FilteredList<Parcel> filteredParcels;
    
    // Pagination variables
    private int currentPage = 1;
    private int itemsPerPage = 15;
    private int totalPages = 1;
    private int maxVisiblePageButtons = 5;
    
    private enum ParcelStatusFilter {
        ALL("All Parcels"),
        REGISTERED("Registered"),
        UNREGISTERED("Unregistered");
        
        private final String displayName;
        
        ParcelStatusFilter(String displayName) {
            this.displayName = displayName;
        }
        
        @Override
        public String toString() {
            return displayName;
        }
    }

    @FXML
    private void initialize() {
        // Initialize service
        parcelService = ServiceRegistry.getParcelService();
        
        // Setup table columns
        setupTable();
        
        // Setup pagination
        setupPagination();
        
        // Initialize data
        allParcels = FXCollections.observableArrayList();
        filteredParcels = new FilteredList<>(allParcels);
        
        // Setup status filter
        statusFilter.getItems().addAll(ParcelStatusFilter.values());
        statusFilter.setValue(ParcelStatusFilter.ALL);
        statusFilter.setOnAction(e -> applyFilters());
        
        // Load initial data
        loadParcels();
        parcelsTable.setPlaceholder(new Label("No parcels available"));
        
        // Setup CSS after scene is fully initialized
        Platform.runLater(this::loadCSS);
        
        // Setup search with pagination
        searchField.textProperty().addListener((observable, oldValue, newValue) -> applyFilters());
        
        System.out.println("Parcel Management view initialized");
    }
    
    private void setupTable() {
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
                            statusLabel.getStyleClass().add("parcel-status-unregistered"); // Amber
                            break;
                        case REGISTERED:
                            statusLabel.getStyleClass().add("parcel-status-registered");; // Blue
                            break;
                        default:
                            break;
                    }
                    setGraphic(statusLabel);
                    setText(null);
                }
            }
        });
        
        setupActionsColumn();
    }
    
    private void setupPagination() {
        // Setup items per page options
        itemsPerPageCombo.setItems(FXCollections.observableArrayList("5", "10", "15", "25", "50"));
        itemsPerPageCombo.setValue(String.valueOf(itemsPerPage));
        itemsPerPageCombo.setOnAction(e -> {
            try {
                int newItemsPerPage = Integer.parseInt(itemsPerPageCombo.getValue());
                if (newItemsPerPage != itemsPerPage) {
                    itemsPerPage = newItemsPerPage;
                    currentPage = 1; // Reset to first page
                    updateTableWithPagination();
                }
            } catch (NumberFormatException ex) {
                System.err.println("Invalid items per page value");
            }
        });
        
        // Initial pagination state
        updatePaginationControls();
    }
    
    private void setupActionsColumn() {
        Callback<TableColumn<Parcel, Void>, TableCell<Parcel, Void>> cellFactory = new Callback<TableColumn<Parcel, Void>, TableCell<Parcel, Void>>() {
            @Override
            public TableCell<Parcel, Void> call(final TableColumn<Parcel, Void> param) {
                return new TableCell<Parcel, Void>() {
                    private final Button viewBtn = createIconButton("/images/eye.png");
                    private final Button editBtn = createIconButton("/images/edit-button.png");
                    private final Button deleteBtn = createIconButton("/images/delete-button.png");
                    private final HBox buttonsContainer = new HBox(5);
                    
                    {
                        buttonsContainer.getChildren().addAll(viewBtn, editBtn, deleteBtn);
                        buttonsContainer.setAlignment(javafx.geometry.Pos.CENTER);
                        
                        // Add tooltips for accessibility
                        viewBtn.setTooltip(new Tooltip("View Details"));
                        editBtn.setTooltip(new Tooltip("Edit Parcel"));
                        deleteBtn.setTooltip(new Tooltip("Delete Parcel"));
                    }
                    
                    @Override
                    public void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        
                        if (empty || getIndex() < 0 || getTableView() == null || 
                            getTableView().getItems() == null || 
                            getIndex() >= getTableView().getItems().size()) {
                            setGraphic(null);
                            viewBtn.setOnAction(null);
                            editBtn.setOnAction(null);
                            deleteBtn.setOnAction(null);
                        } else {
                            // Get the actual parcel from current table items
                            ObservableList<Parcel> items = getTableView().getItems();
                            int currentIndex = getIndex();
                            
                            if (currentIndex >= 0 && currentIndex < items.size()) {
                                Parcel parcel = items.get(currentIndex);
                                
                                // Set up event handlers with the correct parcel
                                viewBtn.setOnAction(e -> {
                                    if (parcel != null) {
                                        showParcelDetails(parcel);
                                    }
                                });
                                
                                editBtn.setOnAction(e -> {
                                    if (parcel != null) {
                                        showEditParcelDialog(parcel);
                                    }
                                });
                                
                                deleteBtn.setOnAction(e -> {
                                    if (parcel != null) {
                                        confirmDelete(parcel);
                                    }
                                });
                                
                                // Disable edit/delete based on status
                                boolean canModify = parcel.getStatus() == ParcelSystemStatus.UNREGISTERED;
                                editBtn.setDisable(!canModify);
                                deleteBtn.setDisable(!canModify);
                                
                                // Make disabled buttons appear grayed out
                                editBtn.setOpacity(canModify ? 1.0 : 0.4);
                                deleteBtn.setOpacity(canModify ? 1.0 : 0.4);
                                
                                setGraphic(buttonsContainer);
                            } else {
                                setGraphic(null);
                            }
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
            
            // Setup filtered list
            filteredParcels = new FilteredList<>(allParcels, p -> true);
            
            // Update pagination after loading data
            currentPage = 1;
            updateTableWithPagination();
            
            // Update stats
            updateStats(parcels);
            
            System.out.println("Loaded " + parcels.size() + " parcels");
        } catch (Exception e) {
            System.err.println("Error loading parcels: " + e.getMessage());
            AlertUtil.showError("Error", "Failed to load parcels", e.getMessage());
        }
    }
    
    private void updateTableWithPagination() {
        if (filteredParcels == null || filteredParcels.isEmpty()) {
            parcelsTable.setItems(FXCollections.observableArrayList());
            updatePaginationControls();
            return;
        }
        
        // Calculate total pages
        int totalItems = filteredParcels.size();
        totalPages = (int) Math.ceil((double) totalItems / itemsPerPage);
        
        // Ensure current page is valid
        if (currentPage > totalPages) {
            currentPage = Math.max(1, totalPages);
        }
        
        // Calculate start and end index for current page
        int startIndex = (currentPage - 1) * itemsPerPage;
        int endIndex = Math.min(startIndex + itemsPerPage, totalItems);
        
        // Create sublist for current page
        List<Parcel> pageItems = new ArrayList<>();
        for (int i = startIndex; i < endIndex; i++) {
            pageItems.add(filteredParcels.get(i));
        }
        
        // Update table with new data
        ObservableList<Parcel> pageData = FXCollections.observableArrayList(pageItems);
        parcelsTable.setItems(pageData);
        
        // Force refresh the table to properly update cell factories
        parcelsTable.refresh();
        
        // Update pagination controls
        updatePaginationControls();
    }
    
    private void updatePaginationControls() {
        // Update page info label
        if (totalPages == 0) {
            pageInfoLabel.setText("No items");
        } else {
            int totalItems = filteredParcels != null ? filteredParcels.size() : 0;
            int startItem = ((currentPage - 1) * itemsPerPage) + 1;
            int endItem = Math.min(currentPage * itemsPerPage, totalItems);
            pageInfoLabel.setText(String.format("Showing %d-%d of %d items (Page %d of %d)", 
                startItem, endItem, totalItems, currentPage, totalPages));
        }
        
        // Update navigation buttons
        firstPageBtn.setDisable(currentPage <= 1);
        prevPageBtn.setDisable(currentPage <= 1);
        nextPageBtn.setDisable(currentPage >= totalPages);
        lastPageBtn.setDisable(currentPage >= totalPages);
        
        // Update page number buttons
        updatePageNumberButtons();
    }
    
    private void updatePageNumberButtons() {
        pageNumbersContainer.getChildren().clear();
        
        if (totalPages <= 1) {
            return;
        }
        
        // Calculate visible page range
        int startPage = Math.max(1, currentPage - maxVisiblePageButtons / 2);
        int endPage = Math.min(totalPages, startPage + maxVisiblePageButtons - 1);
        
        // Adjust start if we're near the end
        if (endPage - startPage + 1 < maxVisiblePageButtons) {
            startPage = Math.max(1, endPage - maxVisiblePageButtons + 1);
        }
        
        // Add ellipsis if needed at start
        if (startPage > 1) {
            Button pageBtn = createPageButton(1);
            pageNumbersContainer.getChildren().add(pageBtn);
            
            if (startPage > 2) {
                Label ellipsis = new Label("...");
                ellipsis.getStyleClass().add("pagination-ellipsis");
                pageNumbersContainer.getChildren().add(ellipsis);
            }
        }
        
        // Add page number buttons
        for (int i = startPage; i <= endPage; i++) {
            Button pageBtn = createPageButton(i);
            pageNumbersContainer.getChildren().add(pageBtn);
        }
        
        // Add ellipsis if needed at end
        if (endPage < totalPages) {
            if (endPage < totalPages - 1) {
                Label ellipsis = new Label("...");
                ellipsis.getStyleClass().add("pagination-ellipsis");
                pageNumbersContainer.getChildren().add(ellipsis);
            }
            
            Button pageBtn = createPageButton(totalPages);
            pageNumbersContainer.getChildren().add(pageBtn);
        }
    }
    
    private Button createPageButton(int pageNumber) {
        Button button = new Button(String.valueOf(pageNumber));
        button.getStyleClass().add("pagination-page-button");
        
        if (pageNumber == currentPage) {
            button.getStyleClass().add("pagination-page-button-active");
        }
        
        button.setOnAction(e -> {
            currentPage = pageNumber;
            updateTableWithPagination();
        });
        
        return button;
    }
    
    @FXML
    private void goToFirstPage() {
        if (currentPage > 1) {
            currentPage = 1;
            updateTableWithPagination();
        }
    }
    
    @FXML
    private void goToPreviousPage() {
        if (currentPage > 1) {
            currentPage--;
            updateTableWithPagination();
        }
    }
    
    @FXML
    private void goToNextPage() {
        if (currentPage < totalPages) {
            currentPage++;
            updateTableWithPagination();
        }
    }
    
    @FXML
    private void goToLastPage() {
        if (currentPage < totalPages) {
            currentPage = totalPages;
            updateTableWithPagination();
        }
    }
    
    private void updateStats(List<Parcel> parcels) {
        int total = parcels.size();
        int unassigned = (int) parcels.stream()
            .filter(p -> p.getStatus() == ParcelSystemStatus.UNREGISTERED)
            .count();
        int assigned = total - unassigned;
        
        totalParcelsLabel.setText(String.valueOf(total));
        unassignedParcelsLabel.setText(String.valueOf(unassigned));
        assignedParcelsLabel.setText(String.valueOf(assigned));
    }
    
    private void applyFilters() {
        filteredParcels.setPredicate(parcel -> {
            // Search filter
            String searchText = searchField.getText();
            boolean matchesSearch = true;
            
            if (searchText != null && !searchText.isEmpty()) {
                String lowerCaseFilter = searchText.toLowerCase();
                matchesSearch = parcel.getID().toLowerCase().contains(lowerCaseFilter) ||
                               parcel.getItemType().toLowerCase().contains(lowerCaseFilter) ||
                               parcel.getDescription().toLowerCase().contains(lowerCaseFilter);
            }
            
            // Status filter
            boolean matchesStatus = applyStatusFilter(parcel);
            
            return matchesSearch && matchesStatus;
        });
        
        // Reset to first page and update pagination after filtering
        currentPage = 1;
        updateTableWithPagination();
    }
    
    @FXML
    private void searchParcels() {
        applyFilters();
    }
    
    @FXML
    private void filterByStatus() {
        applyFilters();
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
            case UNREGISTERED:
                return status == ParcelSystemStatus.UNREGISTERED;
            default:
                return true;
        }
    }
    
    @FXML
    private void refreshParcels() {
        loadParcels();
        applyFilters(); // Reapply filters after refresh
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
        if (parcel.getStatus() != ParcelSystemStatus.UNREGISTERED) {
            AlertUtil.showWarning("Cannot Edit", 
                "Only parcels with UNREGISTERED status can be edited.", 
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
        if (parcel.getStatus() != ParcelSystemStatus.UNREGISTERED) {
            AlertUtil.showWarning("Cannot Delete", 
                "Only parcels with UNREGISTERED status can be deleted.", 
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
