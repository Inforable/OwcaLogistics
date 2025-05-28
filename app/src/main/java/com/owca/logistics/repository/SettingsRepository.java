package com.owca.logistics.repository;

import java.util.Collections;
import java.util.List; // Pastikan import ini benar

import com.owca.logistics.datastore.IDataStoreAdapter; // Atau tangani exception dari adapter secara lebih spesifik
import com.owca.logistics.model.AppSettings; // Untuk membuat list tunggal saat save

/**
 * Repository for managing application settings.
 * This repository handles saving and loading a single AppSettings object.
 */
public class SettingsRepository {

    private final String settingsFilePath;
    private final IDataStoreAdapter<AppSettings> dataStoreAdapter;
    private AppSettings currentSettings; // Cache untuk settings saat ini

    // Path default untuk file konfigurasi aplikasi.
    private static final String DEFAULT_SETTINGS_FILE = "data/settings/app_config.json"; // atau .xml

    /**
     * Constructor for SettingsRepository.
     *
     * @param dataStoreAdapter The data store adapter (e.g., JsonDataStoreAdapter or XmlDataStoreAdapter)
     * to be used for reading and writing AppSettings.
     */
    public SettingsRepository(IDataStoreAdapter<AppSettings> dataStoreAdapter) {
        this(DEFAULT_SETTINGS_FILE, dataStoreAdapter);
    }

    /**
     * Constructor for SettingsRepository allowing a custom settings file path.
     *
     * @param settingsFilePath The custom path to the settings file.
     * @param dataStoreAdapter The data store adapter to be used.
     */
    public SettingsRepository(String settingsFilePath, IDataStoreAdapter<AppSettings> dataStoreAdapter) {
        if (settingsFilePath == null || settingsFilePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Settings file path tidak boleh null atau kosong.");
        }
        if (dataStoreAdapter == null) {
            throw new IllegalArgumentException("Data store adapter tidak boleh null.");
        }
        this.settingsFilePath = settingsFilePath;
        this.dataStoreAdapter = dataStoreAdapter;
        this.currentSettings = loadSettings(); // Muat settings saat repository dibuat
    }

    /**
     * Loads the application settings from the file.
     * If the file does not exist or an error occurs, returns a new AppSettings object with default values.
     *
     * @return The loaded AppSettings object.
     */
    private AppSettings loadSettings() {
        try {
            // Adapter.load() mengembalikan List<AppSettings>, tapi kita hanya mengharapkan satu atau nol.
            List<AppSettings> settingsList = dataStoreAdapter.load(settingsFilePath, AppSettings.class);
            if (settingsList != null && !settingsList.isEmpty()) {
                return settingsList.get(0); // Ambil elemen pertama jika ada
            }
        } catch (Exception e) { // Tangkap Exception umum dari adapter jika ada
            System.err.println("Gagal memuat settings dari file: " + settingsFilePath +
                               ". Menggunakan settings default. Error: " + e.getMessage());
        }
        // Jika file tidak ada, kosong, atau terjadi error saat memuat, kembalikan AppSettings baru (default)
        return new AppSettings();
    }

    /**
     * Saves the current application settings to the file.
     *
     * @param settings The AppSettings object to save.
     */
    public void saveSettings(AppSettings settings) {
        if (settings == null) {
            throw new IllegalArgumentException("Objek AppSettings yang disimpan tidak boleh null.");
        }
        try {
            // Adapter.save() menerima List<AppSettings>, jadi kita bungkus objek tunggal kita dalam list.
            dataStoreAdapter.save(Collections.singletonList(settings), settingsFilePath);
            this.currentSettings = settings; // Update cache lokal
        } catch (Exception e) { // Tangkap Exception umum dari adapter jika ada
            System.err.println("Gagal menyimpan settings ke file: " + settingsFilePath + ". Error: " + e.getMessage());
            // Pertimbangkan strategi error handling yang lebih baik
        }
    }

    /**
     * Retrieves the current application settings.
     * Returns the cached settings. If settings haven't been loaded successfully,
     * it will return an AppSettings object with default values.
     *
     * @return The current AppSettings object.
     */
    public AppSettings getSettings() {
        // Selalu kembalikan instance yang sama dari cache (atau default jika load gagal)
        // Jika ingin selalu membaca dari file, panggil loadSettings() di sini,
        // tapi itu kurang efisien. Cache lebih baik.
        if (this.currentSettings == null) {
            // Ini seharusnya tidak terjadi jika loadSettings() dipanggil di konstruktor
            // dan mengembalikan instance baru jika gagal.
            this.currentSettings = new AppSettings();
        }
        return this.currentSettings;
    }

    /**
     * Refreshes the settings from the file.
     */
    public void refreshSettings() {
        this.currentSettings = loadSettings();
    }
}