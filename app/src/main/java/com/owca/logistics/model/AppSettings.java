package com.owca.logistics.model; // Atau com.owca.logistics.config jika lebih sesuai

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import com.owca.logistics.enums.DataStoreFormat;

import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Represents the application's configurable settings.
 * These settings are managed via the "Halaman Setting" and are persisted.
 */

@XmlRootElement
public class AppSettings {
    private String dataStorePath;
    private DataStoreFormat dataStoreFormat;

    // "Apabila program di restart, program harus bisa membaca plugin yang sebelumnya di load."
    // Menyimpan path ke file JAR plugin yang aktif.
    private List<String> activePluginJarPaths;

    /**
     * Default constructor.
     * Initializes settings with sensible default values.
     * Path data store default adalah "data/" relatif terhadap lokasi aplikasi.
     * Format data store default adalah JSON.
     * Daftar plugin aktif default adalah kosong.
     */
    public AppSettings() {
        this.dataStorePath = "data/"; // Path default, bisa dikonfigurasi
        this.dataStoreFormat = DataStoreFormat.JSON; // Format default
        this.activePluginJarPaths = new ArrayList<>();
    }

    /**
     * Constructor to create AppSettings with specific values.
     * Typically used when loading settings from a persisted file.
     *
     * @param dataStorePath        The path to the data store directory.
     * @param dataStoreFormat      The format for data storage (JSON or XML).
     * @param activePluginJarPaths A list of paths to active plugin JAR files.
     */
    public AppSettings(String dataStorePath, DataStoreFormat dataStoreFormat, List<String> activePluginJarPaths) {
        this.dataStorePath = (dataStorePath != null && !dataStorePath.trim().isEmpty()) ? dataStorePath : "data/";
        this.dataStoreFormat = (dataStoreFormat != null) ? dataStoreFormat : DataStoreFormat.JSON;
        this.activePluginJarPaths = (activePluginJarPaths != null) ? new ArrayList<>(activePluginJarPaths) : new ArrayList<>();
    }

    // Getters
    public String getDataStorePath() {
        return dataStorePath;
    }

    public DataStoreFormat getDataStoreFormat() {
        return dataStoreFormat;
    }

    public List<String> getActivePluginJarPaths() {
        return new ArrayList<>(activePluginJarPaths);
    }

    // Setters
    public void setDataStorePath(String dataStorePath) {
        if (dataStorePath != null && !dataStorePath.trim().isEmpty()) {
            if (!dataStorePath.endsWith("/") && !dataStorePath.endsWith("\\")) {
                dataStorePath = dataStorePath + File.separator;
            }
            this.dataStorePath = dataStorePath;
        } else {
            // Atau throw exception, atau set ke default jika path kosong tidak valid
            this.dataStorePath = "data/";
            System.err.println("Peringatan: Path data store tidak valid, menggunakan path default: " + this.dataStorePath);
        }
    }

    public void setDataStoreFormat(DataStoreFormat dataStoreFormat) {
        if (dataStoreFormat != null) {
            this.dataStoreFormat = dataStoreFormat;
        } else {
            this.dataStoreFormat = DataStoreFormat.JSON; // Default jika null
            System.err.println("Peringatan: Format data store null, menggunakan format default: " + this.dataStoreFormat);
        }
    }

    public void setActivePluginJarPaths(List<String> activePluginJarPaths) {
        this.activePluginJarPaths = (activePluginJarPaths != null) ? new ArrayList<>(activePluginJarPaths) : new ArrayList<>();
    }

    // Metode utilitas untuk mengelola daftar plugin aktif
    /**
     * Adds a plugin JAR path to the list of active plugins if it's not already present.
     * Sesuai spesifikasi: "Untuk menghapus/mencopot plugin, bisa dilakukan pada halaman settings."
     * Ini adalah bagian dari mekanisme pengelolaan plugin.
     *
     * @param jarPath The absolute path to the plugin JAR file.
     */
    public void addActivePluginJarPath(String jarPath) {
        if (jarPath != null && !jarPath.trim().isEmpty() && !this.activePluginJarPaths.contains(jarPath)) {
            this.activePluginJarPaths.add(jarPath);
        }
    }

    /**
     * Removes a plugin JAR path from the list of active plugins.
     * Sesuai spesifikasi: "Untuk menghapus/mencopot plugin, bisa dilakukan pada halaman settings."
     *
     * @param jarPath The absolute path to the plugin JAR file to remove.
     */
    public void removeActivePluginJarPath(String jarPath) {
        if (jarPath != null) {
            this.activePluginJarPaths.remove(jarPath);
        }
    }

    /**
     * Clears all active plugin JAR paths.
     * Mungkin berguna untuk opsi "reset plugin".
     */
    public void clearActivePluginJarPaths() {
        this.activePluginJarPaths.clear();
    }

    @Override
    public String toString() {
        return "AppSettings{" +
                "dataStorePath='" + dataStorePath + '\'' +
                ", dataStoreFormat=" + dataStoreFormat +
                ", activePluginJarPaths=" + activePluginJarPaths +
                '}';
    }
}
