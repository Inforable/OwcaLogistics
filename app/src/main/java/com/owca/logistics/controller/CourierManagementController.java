package com.owca.logistics.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.BorderPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.scene.Scene;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Optional;
import java.util.List;

import com.owca.logistics.model.Courier;
import com.owca.logistics.datastore.IDataStoreAdapter;
import com.owca.logistics.datastore.JsonDataStoreAdapter;
import com.owca.logistics.model.User;
import com.owca.logistics.repository.UserRepository;
import com.owca.logistics.service.CourierService;
import com.owca.logistics.service.ICourierService;
import com.owca.logistics.repository.IUserRepository;
import com.owca.logistics.enums.Gender;

public class CourierManagementController {
    
    @FXML private TableView<Courier> courierTable;
    @FXML private TableColumn<Courier, ImageView> photoColumn;
    @FXML private TableColumn<Courier, String> nameColumn;
    @FXML private TableColumn<Courier, String> genderColumn;
    @FXML private TableColumn<Courier, LocalDate> dobColumn;
    @FXML private TableColumn<Courier, Void> actionsColumn;

    private ICourierService courierService;
    private IUserRepository userRepository;
    
    private ObservableList<Courier> courierList = FXCollections.observableArrayList();
    
    @FXML
    private void initialize() {
        // Initialize services first!
        initializeServices();
        
        // Use a custom cell factory for photo column instead of PropertyValueFactory
        photoColumn.setCellFactory(col -> new TableCell<Courier, ImageView>() {
            private final ImageView imageView = new ImageView();
            
            {
                imageView.setFitHeight(30);
                imageView.setFitWidth(30);
                imageView.setPreserveRatio(true);
            }
            
            @Override
            protected void updateItem(ImageView item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                    setGraphic(null);
                } else {
                    Courier courier = (Courier) getTableRow().getItem();
                    try {
                        imageView.setImage(new Image(courier.getProfilPicPath()));
                    } catch (Exception e) {
                        // Use a default image or placeholder
                        imageView.setImage(null);
                    }
                    setGraphic(imageView);
                }
            }
        });
        
        // Rest of your initialization code
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("fullname"));
        genderColumn.setCellValueFactory(new PropertyValueFactory<>("gender"));
        dobColumn.setCellValueFactory(new PropertyValueFactory<>("birthDate"));
        
        // Setup action buttons column
        setupActionsColumn();
        
        // Load data from repository instead of sample data
        loadCouriersFromRepository();
        
        // Set table items
        courierTable.setItems(courierList);
        
        System.out.println("✅ CourierManagementController initialized successfully");
    }
    
    private void initializeServices() {
        try {
            // Initialize data adapters
            IDataStoreAdapter<Courier> courierAdapter = new JsonDataStoreAdapter<>();
            IDataStoreAdapter<User> userAdapter = new JsonDataStoreAdapter<>();
            
            // Initialize repositories
            userRepository = new UserRepository(userAdapter);
            
            // Initialize courier service with necessary dependencies
            courierService = new CourierService(userRepository);
            
            System.out.println("✅ Services initialized successfully");
        } catch (Exception e) {
            System.err.println("❌ Failed to initialize services: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error", "Failed to initialize services: " + e.getMessage());
        }
    }
    
    private void setupActionsColumn() {
        actionsColumn.setCellFactory(param -> new TableCell<>() {
            private final Button editButton = new Button();
            
            {
                editButton.getStyleClass().add("edit-button");
                try {
                    Image icon = new Image(getClass().getResourceAsStream("/images/edit.png"));
                    editButton.setGraphic(new ImageView(icon));
                } catch (Exception e) {
                    // Fallback to text if image can't be loaded
                    editButton.setText("Edit");
                }
                
                editButton.setOnAction(event -> {
                    Courier courier = getTableView().getItems().get(getIndex());
                    showEditCourierDialog(courier);
                });
            }
            
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(editButton);
                }
            }
        });
    }
    
    private void loadCouriersFromRepository() {
        try {
            // Clear existing items
            courierList.clear();
            
            // Add all couriers from service
            List<Courier> couriers = courierService.getAllCouriers();
            courierList.addAll(couriers);
            
            System.out.println("✅ Loaded " + couriers.size() + " couriers from repository");
        } catch (Exception e) {
            System.err.println("❌ Failed to load couriers: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error", "Failed to load couriers: " + e.getMessage());
        }
    }
    
    @FXML
    private void showAddCourierDialog() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dialogs/CourierDialog.fxml"));
            BorderPane dialogPane = loader.load();
            
            Stage dialogStage = new Stage();
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initStyle(StageStyle.UNDECORATED);
            dialogStage.setScene(new Scene(dialogPane));
            
            CourierDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setAddMode(true);
            controller.setCourierSaveHandler(courier -> {
                try {
                    // Use service to add courier
                    Courier addedCourier = courierService.addNewCourier(
                        courier.getUserId(),
                        courier.getFullname(),
                        courier.getGender(), 
                        courier.getProfilPicPath(),
                        courier.getBirthDate()
                    );
                    
                    // Add to observable list
                    courierList.add(addedCourier);
                    System.out.println("✅ Added new courier: " + addedCourier.getFullname());
                    return true;
                } catch (Exception e) {
                    System.err.println("❌ Failed to add courier: " + e.getMessage());
                    e.printStackTrace();
                    showAlert("Error", "Failed to add courier: " + e.getMessage());
                    return false;
                }
            });
            
            dialogStage.showAndWait();
            
        } catch (IOException e) {
            System.err.println("❌ Failed to open dialog: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error", "Failed to open dialog: " + e.getMessage());
        }
    }
    
    private void showEditCourierDialog(Courier courier) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dialogs/CourierDialog.fxml"));
            BorderPane dialogPane = loader.load();
            
            Stage dialogStage = new Stage();
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initStyle(StageStyle.UNDECORATED);
            dialogStage.setScene(new Scene(dialogPane));
            
            CourierDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setCourier(courier);
            controller.setCourierSaveHandler(updatedCourier -> {
                try {
                    // Use service to update courier
                    Optional<Courier> result = courierService.updateCourier(
                        courier.getUserId(),
                        updatedCourier.getFullname(),
                        updatedCourier.getGender(),
                        updatedCourier.getProfilPicPath(),
                        updatedCourier.getBirthDate(),
                        courier.isActive()
                    );
                    
                    if (result.isPresent()) {
                        // Update succeeded, update in list
                        Courier updated = result.get();
                        int index = courierList.indexOf(courier);
                        courierList.set(index, updated);
                        courierTable.refresh();
                        System.out.println("✅ Updated courier: " + updated.getFullname());
                        return true;
                    } else {
                        System.err.println("❌ Failed to update courier: Courier not found");
                        showAlert("Error", "Failed to update courier: Courier not found");
                        return false;
                    }
                } catch (Exception e) {
                    System.err.println("❌ Failed to update courier: " + e.getMessage());
                    e.printStackTrace();
                    showAlert("Error", "Failed to update courier: " + e.getMessage());
                    return false;
                }
            });
            
            dialogStage.showAndWait();
            
        } catch (IOException e) {
            System.err.println("❌ Failed to open dialog: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error", "Failed to open dialog: " + e.getMessage());
        }
    }
    
    private void showDeleteConfirmationDialog(Courier courier) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dialogs/DeleteConfirmationDialog.fxml"));
            VBox dialogPane = loader.load();
            
            Stage dialogStage = new Stage();
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.initStyle(StageStyle.UNDECORATED);
            dialogStage.setScene(new Scene(dialogPane));
            
            Button cancelButton = (Button) dialogPane.lookup("#cancelButton");
            Button deleteButton = (Button) dialogPane.lookup("#deleteButton");
            
            cancelButton.setOnAction(e -> dialogStage.close());
            deleteButton.setOnAction(e -> {
                try {
                    // Use service to delete courier
                    boolean success = courierService.softDeleteCourier(courier.getUserId());
                    if (success) {
                        courierList.remove(courier);
                        dialogStage.close();
                        System.out.println("✅ Deleted courier: " + courier.getFullname());
                    } else {
                        System.err.println("❌ Failed to delete courier: Operation failed");
                        showAlert("Error", "Failed to delete courier");
                    }
                } catch (Exception ex) {
                    System.err.println("❌ Failed to delete courier: " + ex.getMessage());
                    ex.printStackTrace();
                    showAlert("Error", "Failed to delete courier: " + ex.getMessage());
                }
            });
            
            dialogStage.showAndWait();
            
        } catch (IOException e) {
            System.err.println("❌ Failed to open dialog: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error", "Failed to open dialog: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleRefresh() {
        loadCouriersFromRepository();
        System.out.println("✅ Refreshed courier list");
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
