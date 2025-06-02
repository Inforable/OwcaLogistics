package com.owca.logistics.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/**
 * Service to provide a digital clock functionality that updates in real-time.
 * This service runs a separate thread to update the time.
 * Implemented as a Singleton.
 */
public class DigitalClockService {

    private static volatile DigitalClockService instance; // volatile for thread-safe double-checked locking

    private final StringProperty currentTimeProperty;
    private final DateTimeFormatter timeFormatter;
    private Thread clockThread;
    private volatile boolean running = false;

    /**
     * Private constructor for Singleton pattern.
     * Initializes the time formatter and the StringProperty for the current time.
     */
    private DigitalClockService() {
        this.currentTimeProperty = new SimpleStringProperty("00:00:00");
        this.timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
    }

    /**
     * Gets the single instance of DigitalClockService.
     * Uses double-checked locking for thread-safe lazy initialization.
     *
     * @return The singleton instance of DigitalClockService.
     */
    public static DigitalClockService getInstance() {
        if (instance == null) {
            synchronized (DigitalClockService.class) {
                if (instance == null) {
                    instance = new DigitalClockService();
                }
            }
        }
        return instance;
    }

    /**
     * Starts the clock thread if it's not already running.
     * The clock will update every second.
     */
    public void startClock() {
        if (running) {
            System.out.println("Jam digital sudah berjalan.");
            return;
        }

        running = true;
        clockThread = new Thread(() -> {
            while (running) {
                try {
                    LocalDateTime now = LocalDateTime.now();
                    String formattedTime = now.format(timeFormatter);

                    // Update the JavaFX property on the JavaFX Application Thread
                    Platform.runLater(() -> currentTimeProperty.set(formattedTime));

                    Thread.sleep(1000); // Update setiap 1 detik
                } catch (InterruptedException e) {
                    // Thread diinterupsi, kemungkinan untuk berhenti
                    System.out.println("Thread jam digital diinterupsi.");
                    Thread.currentThread().interrupt(); // Set kembali status interupsi
                    running = false; // Pastikan loop berhenti
                } catch (Exception e) {
                    System.err.println("Error pada thread jam digital: " + e.getMessage());
                    e.printStackTrace();
                    running = false;
                }
            }
            System.out.println("Thread jam digital berhenti.");
        });

        clockThread.setDaemon(true); // Atur sebagai daemon thread agar tidak mencegah aplikasi keluar
        clockThread.setName("DigitalClockService-Thread");
        clockThread.start();
        System.out.println("Jam digital dimulai.");
    }

    /**
     * Stops the clock thread.
     * It interrupts the thread and waits for it to join (finish).
     */
    public void stopClock() {
        running = false;
        if (clockThread != null && clockThread.isAlive()) {
            clockThread.interrupt(); // Kirim sinyal interupsi
            try {
                clockThread.join(1500); // Tunggu thread selesai, dengan timeout
            } catch (InterruptedException e) {
                System.err.println("Gagal menunggu thread jam selesai: " + e.getMessage());
                Thread.currentThread().interrupt();
            }
        }
        System.out.println("Permintaan untuk menghentikan jam digital.");
    }

    /**
     * Returns the StringProperty that holds the current formatted time.
     * UI components can bind to this property to display the live clock.
     *
     * @return The StringProperty for the current time.
     */
    public StringProperty currentTimeProperty() {
        return currentTimeProperty;
    }

    /**
     * Gets the current status of the clock thread.
     * @return true if the clock thread is running, false otherwise.
     */
    public boolean isRunning() {
        return running && clockThread != null && clockThread.isAlive();
    }
}
