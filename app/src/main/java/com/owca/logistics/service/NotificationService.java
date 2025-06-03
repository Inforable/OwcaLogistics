package com.owca.logistics.service;

import com.owca.logistics.model.Notification;

import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Service for managing and displaying in-app notifications.
 * Implemented as a Singleton.
 * Uses JavaFX properties to allow UI components to observe notifications.
 */
public class NotificationService implements INotificationService {

    private static volatile NotificationService instance;

    private final ObjectProperty<Notification> latestNotification;
    private final ObservableList<Notification> notificationHistory;

    private static final int MAX_HISTORY_SIZE = 10;

    // Konstruktor privat untuk Singleton
    private NotificationService() {
        this.latestNotification = new SimpleObjectProperty<>(null);
        this.notificationHistory = FXCollections.observableArrayList();
    }

    /**
     * Gets the single instance of NotificationService.
     * Uses double-checked locking for thread-safe lazy initialization.
     *
     * @return The singleton instance of NotificationService.
     */
    public static NotificationService getInstance() {
        if (instance == null) {
            synchronized (NotificationService.class) {
                if (instance == null) {
                    instance = new NotificationService();
                }
            }
        }
        return instance;
    }

    @Override
    public void showNotification(Notification notification) {
        if (notification == null) {
            return;
        }
        if (Platform.isFxApplicationThread()) {
            this.latestNotification.set(null);
            this.latestNotification.set(notification);
            addNotificationToHistory(notification);
        } else {
            Platform.runLater(() -> {
                this.latestNotification.set(null);
                this.latestNotification.set(notification);
                addNotificationToHistory(notification);
            });
        }
        System.out.println("Notifikasi: [" + notification.getType() + "] " +
                           (notification.getTitle() != null ? notification.getTitle() + " - " : "") +
                           notification.getMessage());
    }

    private void addNotificationToHistory(Notification notification) {
        if (notificationHistory.size() >= MAX_HISTORY_SIZE) {
            notificationHistory.remove(0);
        }
        notificationHistory.add(notification);
    }

    @Override
    public ObjectProperty<Notification> latestNotificationProperty() {
        return this.latestNotification;
    }

    @Override
    public ObservableList<Notification> getNotificationHistory() {
        return FXCollections.unmodifiableObservableList(this.notificationHistory);
    }

    @Override
    public void clearNotificationHistory() {
         if (Platform.isFxApplicationThread()) {
            this.notificationHistory.clear();
        } else {
            Platform.runLater(this.notificationHistory::clear);
        }
    }
}
