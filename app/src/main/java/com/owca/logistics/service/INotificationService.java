package com.owca.logistics.service;

import com.owca.logistics.model.Notification;
import javafx.beans.property.ObjectProperty;

/**
 * Service untuk menangani notifikasi spesifik untuk kurir.
 * Menjalankan tugas background untuk mengecek tugas baru dan menyediakan
 * sebuah property yang bisa didengarkan oleh UI untuk notifikasi baru.
 */
public interface INotificationService {

    /**
     * Memulai proses pengecekan di background untuk tugas baru kurir.
     */
    void startChecking();

    /**
     * Menghentikan proses pengecekan di background.
     */
    void stopChecking();

    /**
     * Menyediakan notifikasi terbaru sebagai JavaFX Property.
     * UI bisa memantau property ini untuk menampilkan popup notifikasi.
     * @return ObjectProperty berisi Notifikasi terbaru.
     */
    ObjectProperty<Notification> latestNotificationProperty();
}