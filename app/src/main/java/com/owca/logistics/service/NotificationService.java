package com.owca.logistics.service;

import com.owca.logistics.enums.NotificationType;
import com.owca.logistics.enums.UserRole;
import com.owca.logistics.model.Notification;
import com.owca.logistics.model.Shipment;
import com.owca.logistics.model.User;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class NotificationService implements INotificationService {

    private static volatile NotificationService instance;
    private final IShipmentService shipmentService;
    private final IAuthenticationService authService;

    private final ObjectProperty<Notification> latestNotification = new SimpleObjectProperty<>(null);
    private final Set<String> notifiedShipmentIds = new HashSet<>();
    private Thread checkingThread;
    private volatile boolean isRunning = false;

    private NotificationService(IShipmentService shipmentService, IAuthenticationService authService) {
        this.shipmentService = shipmentService;
        this.authService = authService;
    }

    public static synchronized NotificationService getInstance(IShipmentService shipmentService, IAuthenticationService authService) {
        if (instance == null) {
            instance = new NotificationService(shipmentService, authService);
        }
        return instance;
    }

    @Override
    public void startChecking() {
        if (isRunning) return;
        isRunning = true;
        System.out.println("Memulai Notification Service untuk Kurir...");

        checkingThread = new Thread(() -> {
            while (isRunning) {
                try {
                    if (authService.isAuthenticated() && authService.getCurrentUserRole() == UserRole.COURIER) {
                        User courier = authService.getCurrentUser();
                        LocalDateTime lastLogin = courier.getLastLogin();
                        List<Shipment> assignedShipments = shipmentService.getShipmentsForCourierDashboard(courier.getUserId());

                        List<Shipment> newAssignments = assignedShipments.stream()
                            .filter(s -> s.getLatestUpdatedDate().isAfter(lastLogin) && !notifiedShipmentIds.contains(s.getShipmentID()))
                            .sorted(Comparator.comparing(Shipment::getLatestUpdatedDate))
                            .collect(Collectors.toList());

                        for (Shipment shipment : newAssignments) {
                            Notification newAssignmentNotif = new Notification(
                                NotificationType.PARCEL_ASSIGNMENT,
                                "Tugas Baru Diterima",
                                "Anda mendapatkan tugas pengiriman baru untuk resi: " + shipment.getNoResi()
                            );

                            Platform.runLater(() -> {
                                latestNotification.set(null);
                                latestNotification.set(newAssignmentNotif);
                            });

                            notifiedShipmentIds.add(shipment.getShipmentID());
                        }
                    }
                    Thread.sleep(20000); // Cek setiap 20 detik
                } catch (InterruptedException e) {
                    isRunning = false;
                }
            }
            System.out.println("Notification Service untuk Kurir berhenti.");
        });

        checkingThread.setDaemon(true);
        checkingThread.start();
    }

    @Override
    public void stopChecking() {
        isRunning = false;
        if (checkingThread != null) {
            checkingThread.interrupt();
        }
        notifiedShipmentIds.clear();
    }

    @Override
    public ObjectProperty<Notification> latestNotificationProperty() {
        return this.latestNotification;
    }
}