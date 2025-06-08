package com.owca.logistics;

import com.owca.logistics.config.AppProperties;
import com.owca.logistics.config.FXMLSceneManager;
import com.owca.logistics.config.ServiceRegistry;
import com.owca.logistics.datastore.IDataStoreAdapter;
import com.owca.logistics.datastore.JsonDataStoreAdapter;
import com.owca.logistics.datastore.XmlDataStoreAdapter;
import com.owca.logistics.enums.DataStoreFormat;
import com.owca.logistics.model.AppSettings;
import com.owca.logistics.model.Parcel;
import com.owca.logistics.model.Shipment;
import com.owca.logistics.model.User;
import com.owca.logistics.plugin.PluginManager;
import com.owca.logistics.repository.AbstractFileRepository;
import com.owca.logistics.repository.IParcelRepository;
import com.owca.logistics.repository.ISettingsRepository;
import com.owca.logistics.repository.IShipmentRepository;
import com.owca.logistics.repository.IUserRepository;
import com.owca.logistics.repository.ParcelRepository;
import com.owca.logistics.repository.SettingsRepository;
import com.owca.logistics.repository.ShipmentRepository;
import com.owca.logistics.repository.UserRepository;
import com.owca.logistics.service.AuthenticationService;
import com.owca.logistics.service.ServiceFacade;
import com.owca.logistics.service.CourierService;
import com.owca.logistics.service.DigitalClockService;
import com.owca.logistics.service.ICourierService;
import com.owca.logistics.service.IParcelService;
import com.owca.logistics.service.IShipmentService;
import com.owca.logistics.service.NotificationService;
import com.owca.logistics.service.ParcelService;
import com.owca.logistics.service.SettingsService;
import com.owca.logistics.service.ShipmentService;
import com.owca.logistics.util.CSSLoader;

import javafx.application.Application;
import javafx.stage.Stage;

/**
 * JavaFX App main class
 */
public class App extends Application {
    
    private static Stage primaryStage;
    private ServiceFacade serviceFacade;
    private AppSettings appSettings;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;

        // Set global window size using AppProperties
        stage.setWidth(AppProperties.WINDOW_WIDTH);
        stage.setHeight(AppProperties.WINDOW_HEIGHT);
        stage.setMinWidth(AppProperties.MIN_WINDOW_WIDTH);
        stage.setMinHeight(AppProperties.MIN_WINDOW_HEIGHT);
        stage.setResizable(AppProperties.WINDOW_RESIZABLE);
        stage.centerOnScreen();
        
        // Initialize services before anything else
        initializeServices();
            
        // Initialize plugin manager
        PluginManager.getInstance(serviceFacade, appSettings).loadPlugins();

        CSSLoader.printCacheStatus();
        
        // Initialize scene manager and show login
        FXMLSceneManager sceneManager = new FXMLSceneManager(stage);
        sceneManager.showLoginView();
        
        stage.setTitle("OWCA Logistics Management System");
        stage.show();
    }
    
    /**
     * Initialize all application services centrally
     */
    private void initializeServices() {
        try {
            System.out.println("Initializing application services...");
            
            // Create settings components
            IDataStoreAdapter<AppSettings> settingsAdapter = new JsonDataStoreAdapter<>();
            ISettingsRepository settingsRepository = new SettingsRepository(settingsAdapter);

            // Direct repository access ONLY for bootstrapping
            AppSettings settings  = settingsRepository.getSettings();
            this.appSettings = settings;
            DataStoreFormat dataFormat = settings.getDataStoreFormat();
            String dataStorePath = settings.getDataStorePath();
            if (dataStorePath == null || dataStorePath.isEmpty()) {
                dataStorePath = "data/"; // Default path if not set
            }

            // Adapt data path to each file name and extension
            String userDataPath = dataStorePath + "users." + dataFormat.getFileExtension();
            String shipmentDataPath = dataStorePath + "shipments." + dataFormat.getFileExtension();
            String parcelDataPath = dataStorePath + "parcels." + dataFormat.getFileExtension();

            // Register repository after using it for bootstrapping
            ServiceRegistry.setSettingsRepository(settingsRepository);

            // Create data adapters
            IDataStoreAdapter<User> userAdapter;
            IDataStoreAdapter<Shipment> shipmentAdapter;
            IDataStoreAdapter<Parcel> parcelAdapter;
            
            if (dataFormat == DataStoreFormat.XML) {
                userAdapter = new XmlDataStoreAdapter<>();
                shipmentAdapter = new XmlDataStoreAdapter<>();
                parcelAdapter = new XmlDataStoreAdapter<>();
            } else {
                userAdapter = new JsonDataStoreAdapter<>();
                shipmentAdapter = new JsonDataStoreAdapter<>();
                parcelAdapter = new JsonDataStoreAdapter<>();
            }
            
            // Initialize repositories
            IUserRepository userRepository = new UserRepository(userDataPath, userAdapter);
            IShipmentRepository shipmentRepository = new ShipmentRepository(shipmentDataPath, shipmentAdapter);
            IParcelRepository parcelRepository = new ParcelRepository(parcelDataPath, parcelAdapter);
            
            // Set repositories in registry
            ServiceRegistry.setUserRepository(userRepository);
            ServiceRegistry.setShipmentRepository(shipmentRepository);
            ServiceRegistry.setParcelRepository(parcelRepository);
            
            // Initialize services
            AuthenticationService authService = AuthenticationService.getInstance(userRepository);
            IParcelService parcelService = new ParcelService(parcelRepository);
            ICourierService courierService = new CourierService(userRepository);
            IShipmentService shipmentService = new ShipmentService(
                shipmentRepository, parcelService, userRepository, authService, courierService);
            SettingsService settingsService = SettingsService.getInstance(settingsRepository, authService);
            DigitalClockService digitalClockService = DigitalClockService.getInstance();
            NotificationService notificationService = NotificationService.getInstance(shipmentService, authService);
            
            // Set services in registry
            ServiceRegistry.setAuthService(authService);
            ServiceRegistry.setParcelService(parcelService);
            ServiceRegistry.setShipmentService(shipmentService);
            ServiceRegistry.setCourierService(courierService);
            ServiceRegistry.setSettingsService(settingsService);
            ServiceRegistry.setDigitalClockService(digitalClockService);
            ServiceRegistry.setNotificationService(notificationService);

            serviceFacade = new ServiceFacade(
                authService, courierService, settingsService, parcelService, shipmentService);
            
            System.out.println("All application services initialized successfully");
        } catch (Exception e) {
            System.err.println("Failed to initialize services: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void main(String[] args) {
        launch();
    }

    @Override
    public void stop() throws Exception {
        PluginManager.getInstance().unloadAllPlugins();

        flushAllRepositories();
        super.stop();
    }

    private void flushAllRepositories() {
    try {
        Object[] repositories = {
            ServiceRegistry.getUserRepository(),
            ServiceRegistry.getShipmentRepository(),
            ServiceRegistry.getParcelRepository(),
            ServiceRegistry.getSettingsRepository()
        };

        for (Object repo : repositories) {
            if (repo instanceof AbstractFileRepository) {
                ((AbstractFileRepository<?, ?>) repo).flushToFile();
            }
        }
        
        System.out.println("All data successfully saved to files");
    } catch (Exception e) {
        System.err.println("Error flushing repositories: " + e.getMessage());
        e.printStackTrace();
    }
}
}
