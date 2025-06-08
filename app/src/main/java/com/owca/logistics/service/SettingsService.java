package com.owca.logistics.service;

import java.util.List;

import com.owca.logistics.enums.DataStoreFormat;
import com.owca.logistics.enums.UserRole;
import com.owca.logistics.exception.OperationNotAllowedException;
import com.owca.logistics.model.AppSettings;
import com.owca.logistics.repository.ISettingsRepository;

public class SettingsService {
    private static volatile SettingsService instance; // volatile untuk thread-safety ganda
    private final ISettingsRepository settingsRepository;
    private final IAuthenticationService authenticationService; // Dependensi untuk cek peran
    private AppSettings currentAppSettings; // Cache untuk settings

    // Konstruktor privat untuk Singleton
    private SettingsService(ISettingsRepository settingsRepository, IAuthenticationService authenticationService) {
        if (settingsRepository == null) {
            throw new IllegalArgumentException("SettingsRepository tidak boleh null.");
        }
        if (authenticationService == null) {
            throw new IllegalArgumentException("AuthenticationService tidak boleh null.");
        }
        this.settingsRepository = settingsRepository;
        this.authenticationService = authenticationService;
        // Muat pengaturan saat service pertama kali dibuat
        this.currentAppSettings = this.settingsRepository.getSettings();
        if (this.currentAppSettings == null) {
            // Jika repository mengembalikan null (misalnya file tidak ada & tidak ada default di repo)
            // Inisialisasi dengan AppSettings default
            System.out.println("Tidak ada settings yang tersimpan, menggunakan settings default.");
            this.currentAppSettings = new AppSettings();
            // Simpan settings default ini agar file konfigurasi dibuat
            this.settingsRepository.saveSettings(this.currentAppSettings);
        }
    }

    // Metode publik statis untuk mendapatkan instance (Singleton dengan double-checked locking)
    public static SettingsService getInstance(ISettingsRepository settingsRepository, IAuthenticationService authenticationService) {
        if (instance == null) {
            synchronized (SettingsService.class) {
                if (instance == null) {
                    instance = new SettingsService(settingsRepository, authenticationService);
                }
            }
        }
        return instance;
    }

    /**
    * Mengambil objek AppSettings saat ini.
    * @return Objek AppSettings yang di-cache.
    */
    public AppSettings getAppSettings() {
        return this.currentAppSettings;
    }

    /**
    * Menyimpan keseluruhan objek AppSettings.
    * Operasi ini hanya diizinkan untuk Admin.
    * @param newSettings Objek AppSettings baru yang akan disimpan.
    * @throws OperationNotAllowedException jika pengguna saat ini bukan Admin.
    * @throws IllegalArgumentException jika newSettings null.
    */
    public void saveAppSettings(AppSettings newSettings) {
        ensureAdminPrivileges("menyimpan seluruh pengaturan aplikasi");
        if (newSettings == null) {
            throw new IllegalArgumentException("Objek AppSettings yang baru tidak boleh null.");
        }
        settingsRepository.saveSettings(newSettings);
        this.currentAppSettings = newSettings; // Perbarui cache
        System.out.println("Pengaturan aplikasi berhasil disimpan.");
    }

    /**
    * Memperbarui path data store. Hanya Admin yang bisa melakukan ini.
    * @param newDataStorePath Path baru untuk data store.
    * @throws OperationNotAllowedException jika bukan Admin.
    * @throws IllegalArgumentException jika path null atau kosong.
    */
    public void updateDataStorePath(String newDataStorePath) {
        ensureAdminPrivileges("mengubah path data store");
        if (newDataStorePath == null || newDataStorePath.trim().isEmpty()) {
            throw new IllegalArgumentException("Path data store baru tidak boleh kosong.");
        }
        // Dapatkan salinan atau instance saat ini untuk dimodifikasi
        AppSettings settingsToUpdate = getAppSettings(); // Ambil dari cache
        settingsToUpdate.setDataStorePath(newDataStorePath);
        settingsRepository.saveSettings(settingsToUpdate); // Simpan objek yang sudah dimodifikasi
        this.currentAppSettings = settingsToUpdate; // Update cache
        RepositoryRefreshService refreshService = new RepositoryRefreshService();
        refreshService.refreshRepositoriesWithNewPath(newDataStorePath);
        System.out.println("Path data store berhasil diubah ke: " + newDataStorePath);
    }

    /**
    * Memperbarui format data store. Hanya Admin yang bisa melakukan ini.
    * @param newDataStoreFormat Format baru untuk data store.
    * @throws OperationNotAllowedException jika bukan Admin.
    * @throws IllegalArgumentException jika format null.
    */
    public void updateDataStoreFormat(DataStoreFormat newDataStoreFormat) {
        ensureAdminPrivileges("mengubah format data store");
        if (newDataStoreFormat == null) {
            throw new IllegalArgumentException("Format data store baru tidak boleh null.");
        }
        AppSettings settingsToUpdate = getAppSettings();
        settingsToUpdate.setDataStoreFormat(newDataStoreFormat);
        settingsRepository.saveSettings(settingsToUpdate);
        this.currentAppSettings = settingsToUpdate;
        System.out.println("Format data store berhasil diubah ke: " + newDataStoreFormat);
        new RepositoryRefreshService().refreshRepositoriesWithNewFormat(newDataStoreFormat);
    }

    /**
    * Menambahkan path JAR plugin yang aktif. Hanya Admin.
    * @param pluginJarPath Path ke JAR plugin.
    * @throws OperationNotAllowedException jika bukan Admin.
    */
    public void addActivePluginPath(String pluginJarPath) {
        ensureAdminPrivileges("menambah path plugin aktif");
        if (pluginJarPath == null || pluginJarPath.trim().isEmpty()) {
            throw new IllegalArgumentException("Path plugin JAR tidak boleh kosong.");
        }
        AppSettings settingsToUpdate = getAppSettings();
        settingsToUpdate.addActivePluginJarPath(pluginJarPath);
        settingsRepository.saveSettings(settingsToUpdate);
        this.currentAppSettings = settingsToUpdate;
        System.out.println("Path plugin aktif ditambahkan: " + pluginJarPath);
    }

    /**
    * Menghapus path JAR plugin yang aktif. Hanya Admin.
    * @param pluginJarPath Path ke JAR plugin yang akan dihapus.
    * @throws OperationNotAllowedException jika bukan Admin.
    */
    public void removeActivePluginPath(String pluginJarPath) {
        ensureAdminPrivileges("menghapus path plugin aktif");
        if (pluginJarPath == null || pluginJarPath.trim().isEmpty()) {
            // Sebenarnya, jika path null atau kosong, remove tidak akan melakukan apa-apa
            // Tapi konsisten untuk validasi.
            throw new IllegalArgumentException("Path plugin JAR tidak boleh kosong.");
        }
        AppSettings settingsToUpdate = getAppSettings();
        settingsToUpdate.removeActivePluginJarPath(pluginJarPath);
        settingsRepository.saveSettings(settingsToUpdate);
        this.currentAppSettings = settingsToUpdate;
        System.out.println("Path plugin aktif dihapus: " + pluginJarPath);
    }

    /**
    * Mendapatkan daftar path plugin yang aktif saat ini.
    * @return List path plugin aktif.
    */
    public List<String> getActivePluginPaths() {
        return getAppSettings().getActivePluginJarPaths();
    }
    
    /**
    * Mendapatkan path data store saat ini.
    * @return Path data store.
    */
    public String getDataStorePath() {
        return getAppSettings().getDataStorePath();
    }

    /**
    * Mendapatkan format data store saat ini.
    * @return Format data store.
    */
    public DataStoreFormat getDataStoreFormat() {
        return getAppSettings().getDataStoreFormat();
    }

    /**
    * Memuat ulang pengaturan dari repository.
    * Berguna jika file konfigurasi mungkin diubah dari luar aplikasi.
    */
    public void refreshSettings() {
        // Pertimbangkan untuk menambahkan pengecekan admin di sini jika ini adalah operasi sensitif
        // ensureAdminPrivileges("memuat ulang pengaturan");
        this.currentAppSettings = this.settingsRepository.getSettings();
        if (this.currentAppSettings == null) {
            this.currentAppSettings = new AppSettings();
            this.settingsRepository.saveSettings(this.currentAppSettings);
        }
        System.out.println("Pengaturan aplikasi berhasil dimuat ulang.");
    }

    /**
     * Updates the data store format setting and reconfigures the repositories
     * to use the new format for future save operations, while keeping the
     * current in-memory data.
     *
     * @param newFormat The target DataStoreFormat.
     * @throws OperationNotAllowedException if the current user is not an Admin.
     */
    public void reconfigureRepositoriesForNewFormat(DataStoreFormat newFormat) {
        ensureAdminPrivileges("reconfigure repositories for a new format");
        if (newFormat == null) {
            throw new IllegalArgumentException("New data store format cannot be null.");
        }
        
        // Update dan simpan file konfigurasi
        AppSettings settingsToUpdate = getAppSettings();
        settingsToUpdate.setDataStoreFormat(newFormat);
        settingsRepository.saveSettings(settingsToUpdate);
        this.currentAppSettings = settingsToUpdate;
        
        // Panggil service untuk rekonfigurasi repository di memori
        new RepositoryRefreshService().reconfigureRepositories(newFormat);
    }


    /**
    * Metode helper untuk memastikan pengguna saat ini adalah Admin.
    * Melempar OperationNotAllowedException jika bukan Admin.
    * @param actionDescription Deskripsi aksi yang coba dilakukan.
    */
    private void ensureAdminPrivileges(String actionDescription) {
        if (!authenticationService.isAuthenticated() || 
            authenticationService.getCurrentUserRole() != UserRole.ADMIN) {
            throw new OperationNotAllowedException("Hanya Admin yang dapat " + actionDescription);
        }
    }
}
