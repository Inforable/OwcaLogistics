package com.owca.logistics.service;

import com.owca.logistics.config.ServiceRegistry;
import com.owca.logistics.datastore.*;
import com.owca.logistics.model.*;
import com.owca.logistics.enums.DataStoreFormat;
import com.owca.logistics.repository.IParcelRepository;
import com.owca.logistics.repository.ISettingsRepository;
import com.owca.logistics.repository.IShipmentRepository;
import com.owca.logistics.repository.IUserRepository;
import com.owca.logistics.repository.ParcelRepository;
import com.owca.logistics.repository.ShipmentRepository;
import com.owca.logistics.repository.UserRepository;

import java.util.List;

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
}
