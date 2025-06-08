package com.owca.logistics.service;

import java.util.List;

import com.owca.logistics.config.ServiceRegistry;
import com.owca.logistics.datastore.IDataStoreAdapter;
import com.owca.logistics.datastore.JsonDataStoreAdapter;
import com.owca.logistics.datastore.XmlDataStoreAdapter;
import com.owca.logistics.enums.DataStoreFormat;
import com.owca.logistics.model.Parcel;
import com.owca.logistics.model.Shipment;
import com.owca.logistics.model.User;
import com.owca.logistics.repository.IParcelRepository;
import com.owca.logistics.repository.ISettingsRepository;
import com.owca.logistics.repository.IShipmentRepository;
import com.owca.logistics.repository.IUserRepository;
import com.owca.logistics.repository.ParcelRepository;
import com.owca.logistics.repository.ShipmentRepository;
import com.owca.logistics.repository.UserRepository;

public class RepositoryRefreshService {
    public void refreshRepositoriesWithNewPath(String newPath) {
        System.out.println("Migrating repositories to new path: " + newPath);
        
        
        try {
            // 1. Get all current repositories and their data
            IUserRepository oldUserRepo = ServiceRegistry.getUserRepository();
            List<User> userData = oldUserRepo.findAll();
            
            IParcelRepository oldParcelRepo = ServiceRegistry.getParcelRepository();
            List<Parcel> parcelData = oldParcelRepo.findAll();

            ISettingsRepository oldSettingsRepo = ServiceRegistry.getSettingsRepository();

            IShipmentRepository oldShipmentRepo = ServiceRegistry.getShipmentRepository();
            List<Shipment> shipmentData = oldShipmentRepo.findAll();

            IAuthenticationService authService = ServiceRegistry.getAuthService();
            // Get current data format from settings
            SettingsService settingsService = SettingsService.getInstance(oldSettingsRepo, authService);
            DataStoreFormat dataFormat = settingsService.getAppSettings().getDataStoreFormat();

            // Adapt data path to each file name and extension
            String userDataPath = newPath + "users." + dataFormat.getFileExtension();
            String shipmentDataPath = newPath + "shipments." + dataFormat.getFileExtension();
            String parcelDataPath = newPath + "parcels." + dataFormat.getFileExtension();
            
            // Create appropriate data adapter based on format
            IDataStoreAdapter<User> userAdapter;
            IDataStoreAdapter<Parcel> parcelAdapter;
            IDataStoreAdapter<Shipment> shipmentAdapter;
            
            if (DataStoreFormat.XML == dataFormat) {
                userAdapter = new XmlDataStoreAdapter<>();
                parcelAdapter = new XmlDataStoreAdapter<>();
                shipmentAdapter = new XmlDataStoreAdapter<>();

            } else {
                // Default to JSON
                userAdapter = new JsonDataStoreAdapter<>();
                parcelAdapter = new JsonDataStoreAdapter<>();
                shipmentAdapter = new JsonDataStoreAdapter<>();
            }


            
            // 2. Create new repositories with new path and adapters
            UserRepository newUserRepo = new UserRepository(userDataPath, userAdapter);
            ParcelRepository newParcelRepo = new ParcelRepository(parcelDataPath, parcelAdapter);
            ShipmentRepository newShipmentRepo = new ShipmentRepository(shipmentDataPath, shipmentAdapter);
            
            
            // 3. Copy all data to new repositories
            for (User user : userData) {
                newUserRepo.save(user);
            }
            
            for (Parcel parcel : parcelData) {
                newParcelRepo.save(parcel);
            }

            for (Shipment shipment : shipmentData) {
                newShipmentRepo.save(shipment);
            }
            
            // 4. Register new repositories
            ServiceRegistry.registerUserRepository(newUserRepo);
            ServiceRegistry.registerParcelRepository(newParcelRepo);
            ServiceRegistry.registerShipmentRepository(newShipmentRepo);
            
            System.out.println("All data migrated to new path successfully");
        } catch (Exception e) {
            System.err.println("Failed to migrate repositories: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Re-initializes all repositories based on a new data store format.
     * This method discards the current in-memory data and loads fresh data
     * from the files corresponding to the new format.
     *
     * @param newFormat The new DataStoreFormat (JSON or XML) to use.
     */
    public void refreshRepositoriesWithNewFormat(DataStoreFormat newFormat) {
        System.out.println("Hot-reloading repositories with new format: " + newFormat);

        try {
            // 1. Dapatkan path data store saat ini dari settings
            ISettingsRepository settingsRepo = ServiceRegistry.getSettingsRepository();
            String dataStorePath = settingsRepo.getSettings().getDataStorePath();
            if (dataStorePath == null || dataStorePath.isEmpty()) {
                dataStorePath = "data/"; // Fallback ke default
            }

            // 2. Buat adapter yang sesuai dengan format baru
            IDataStoreAdapter<User> userAdapter;
            IDataStoreAdapter<Shipment> shipmentAdapter;
            IDataStoreAdapter<Parcel> parcelAdapter;

            if (newFormat == DataStoreFormat.XML) {
                userAdapter = new XmlDataStoreAdapter<>();
                shipmentAdapter = new XmlDataStoreAdapter<>();
                parcelAdapter = new XmlDataStoreAdapter<>();
                System.out.println("   Using XmlDataStoreAdapter.");
            } else {
                userAdapter = new JsonDataStoreAdapter<>();
                shipmentAdapter = new JsonDataStoreAdapter<>();
                parcelAdapter = new JsonDataStoreAdapter<>();
                System.out.println("   Using JsonDataStoreAdapter.");
            }

            // 3. Tentukan path file yang baru berdasarkan format
            String userPath = dataStorePath + "users." + newFormat.getFileExtension();
            String shipmentPath = dataStorePath + "shipments." + newFormat.getFileExtension();
            String parcelPath = dataStorePath + "parcels." + newFormat.getFileExtension();
            System.out.println("   New user data path: " + userPath);

            // 4. Buat instance repository BARU.
            // Konstruktor dari repository ini akan otomatis memuat data dari file baru.
            IUserRepository newUserRepo = new UserRepository(userPath, userAdapter);
            IShipmentRepository newShipmentRepo = new ShipmentRepository(shipmentPath, shipmentAdapter);
            IParcelRepository newParcelRepo = new ParcelRepository(parcelPath, parcelAdapter);

            // 5. Gantikan repository lama di ServiceRegistry dengan yang baru
            ServiceRegistry.setUserRepository(newUserRepo);
            ServiceRegistry.setShipmentRepository(newShipmentRepo);
            ServiceRegistry.setParcelRepository(newParcelRepo);
            
            // 6. Perbarui service yang bergantung pada repository (jika perlu)
            // Dalam kasus ini, AuthenticationService menggunakan UserRepository.
            // Kita harus membuat instance baru atau memperbarui repository-nya.
            // Cara termudah adalah membuat ulang instance-nya.
            AuthenticationService newAuthService = AuthenticationService.getInstance(newUserRepo);
            ServiceRegistry.setAuthService(newAuthService);
            
            // Lakukan hal yang sama untuk service lain jika mereka memegang referensi lama
            ICourierService newCourierService = new CourierService(newUserRepo);
            ServiceRegistry.setCourierService(newCourierService);
            
            IParcelService newParcelService = new ParcelService(newParcelRepo);
            ServiceRegistry.setParcelService(newParcelService);
            
            IShipmentService newShipmentService = new ShipmentService(newShipmentRepo, newParcelService, newUserRepo, newAuthService, newCourierService);
            ServiceRegistry.setShipmentService(newShipmentService);


            System.out.println("✅ Repositories and dependent services have been successfully reloaded.");
            System.out.println("   Total users loaded: " + newUserRepo.findAll().size());


        } catch (Exception e) {
            System.err.println("❌ Failed to hot-reload repositories: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void reconfigureRepositories(DataStoreFormat newFormat) {
        System.out.println("🚀 Reconfiguring repositories for new format: " + newFormat + ". Deferring file write.");

        try {
            // 1. Dapatkan data saat ini dari repository lama (dari memori)
            List<User> currentUserData = ServiceRegistry.getUserRepository().findAll();
            List<Shipment> currentShipmentData = ServiceRegistry.getShipmentRepository().findAll();
            List<Parcel> currentParcelData = ServiceRegistry.getParcelRepository().findAll();
            System.out.println("   Current data in memory: " + currentUserData.size() + " users, " + currentShipmentData.size() + " shipments.");

            // 2. Dapatkan path data store
            String dataStorePath = ServiceRegistry.getSettingsRepository().getSettings().getDataStorePath();

            // 3. Buat adapter dan path file BARU
            IDataStoreAdapter<User> userAdapter;
            IDataStoreAdapter<Shipment> shipmentAdapter;
            IDataStoreAdapter<Parcel> parcelAdapter;

            if (newFormat == DataStoreFormat.XML) {
                userAdapter = new XmlDataStoreAdapter<>();
                shipmentAdapter = new XmlDataStoreAdapter<>();
                parcelAdapter = new XmlDataStoreAdapter<>();
            } else {
                userAdapter = new JsonDataStoreAdapter<>();
                shipmentAdapter = new JsonDataStoreAdapter<>();
                parcelAdapter = new JsonDataStoreAdapter<>();
            }
            
            String userPath = dataStorePath + "users." + newFormat.getFileExtension();
            String shipmentPath = dataStorePath + "shipments." + newFormat.getFileExtension();
            String parcelPath = dataStorePath + "parcels." + newFormat.getFileExtension();
            
            // 4. Buat instance repository BARU. Konstruktornya akan mencoba load dari file baru (jika ada).
            IUserRepository newUserRepo = new UserRepository(userPath, userAdapter);
            IShipmentRepository newShipmentRepo = new ShipmentRepository(shipmentPath, shipmentAdapter);
            IParcelRepository newParcelRepo = new ParcelRepository(parcelPath, parcelAdapter);

            // 5. TIMPA cache repository baru dengan data dari memori.
            // Method save() akan menangani penambahan ke cache dan menandai adanya perubahan.
            currentUserData.forEach(newUserRepo::save);
            currentShipmentData.forEach(newShipmentRepo::save);
            currentParcelData.forEach(newParcelRepo::save);
            System.out.println("   New repository cache populated with current in-memory data.");
            
            // 6. Gantikan repository di ServiceRegistry
            ServiceRegistry.setUserRepository(newUserRepo);
            ServiceRegistry.setShipmentRepository(newShipmentRepo);
            ServiceRegistry.setParcelRepository(newParcelRepo);
            
            // 7. Perbarui service yang bergantung
            AuthenticationService newAuthService = AuthenticationService.getInstance(newUserRepo);
            ServiceRegistry.setAuthService(newAuthService);
            ICourierService newCourierService = new CourierService(newUserRepo);
            ServiceRegistry.setCourierService(newCourierService);
            IParcelService newParcelService = new ParcelService(newParcelRepo);
            ServiceRegistry.setParcelService(newParcelService);
            IShipmentService newShipmentService = new ShipmentService(newShipmentRepo, newParcelService, newUserRepo, newAuthService, newCourierService);
            ServiceRegistry.setShipmentService(newShipmentService);

            System.out.println("✅ Repository reconfiguration complete. App is now set to save to " + newFormat + " format.");

        } catch (Exception e) {
            System.err.println("❌ Failed to reconfigure repositories for new format: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
