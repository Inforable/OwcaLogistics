package com.owca.logistics.config;

import com.owca.logistics.service.*;
import com.owca.logistics.repository.*;

/**
 * Central registry for all application services
 */
public class ServiceRegistry {
    // Services
    private static IShipmentService shipmentService;
    private static ICourierService courierService;
    private static IParcelService parcelService;
    private static AuthenticationService authService;
    private static SettingsService settingsService;
    private static DigitalClockService digitalClockService;
    
    // Repositories
    private static IShipmentRepository shipmentRepository;
    private static IUserRepository userRepository;
    private static IParcelRepository parcelRepository;
    private static ISettingsRepository settingsRepository;
    private static INotificationService notificationService;
    
    // Getters
    public static IShipmentService getShipmentService() {
        return shipmentService;
    }
    
    public static ICourierService getCourierService() {
        return courierService;
    }
    
    public static IParcelService getParcelService() {
        return parcelService;
    }
    
    public static AuthenticationService getAuthService() {
        return authService;
    }

    public static SettingsService getSettingsService() {
        return settingsService;
    }

    public static DigitalClockService getDigitalClockService() {
        return digitalClockService;
    }

    public static IShipmentRepository getShipmentRepository() {
        return shipmentRepository;
    }
    
    public static IUserRepository getUserRepository() {
        return userRepository;
    }
    
    public static IParcelRepository getParcelRepository() {
        return parcelRepository;
    }
    
    public static ISettingsRepository getSettingsRepository() {
        return settingsRepository;
    }

    public static INotificationService getNotificationService() {
        return notificationService;
    }
    
    // Setters
    public static void setShipmentService(IShipmentService service) {
        shipmentService = service;
    }
    
    public static void setCourierService(ICourierService service) {
        courierService = service;
    }
    
    public static void setParcelService(IParcelService service) {
        parcelService = service;
    }
    
    public static void setAuthService(AuthenticationService service) {
        authService = service;
    }

    public static void setSettingsService(SettingsService service) {
        settingsService = service;
    }

    public static void setDigitalClockService(DigitalClockService service) {
        digitalClockService = service;
    }
    
    public static void setShipmentRepository(IShipmentRepository repository) {
        shipmentRepository = repository;
    }
    
    public static void setUserRepository(IUserRepository repository) {
        userRepository = repository;
    }
    
    public static void setParcelRepository(IParcelRepository repository) {
        parcelRepository = repository;
    }
    
    public static void setSettingsRepository(ISettingsRepository repository) {
        settingsRepository = repository;
    }

    public static void setNotificationService(INotificationService service) {
        notificationService = service;
    }

    public static void registerUserRepository(UserRepository newRepository) {
        userRepository = newRepository;
    }

    public static void registerParcelRepository(ParcelRepository newRepository) {
        parcelRepository = newRepository;
    }

    public static void registerShipmentRepository(ShipmentRepository newRepository) {
        shipmentRepository = newRepository;
    }
}