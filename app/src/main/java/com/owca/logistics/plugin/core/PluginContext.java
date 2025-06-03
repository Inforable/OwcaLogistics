package com.owca.logistics.plugin.core;

import com.owca.logistics.repository.IParcelRepository;
import com.owca.logistics.repository.IShipmentRepository;
import com.owca.logistics.repository.IUserRepository;
import com.owca.logistics.repository.ISettingsRepository;
import com.owca.logistics.service.IParcelService;
import com.owca.logistics.service.IShipmentService;
import com.owca.logistics.service.INotificationService;
import com.owca.logistics.service.IAuthenticationService;
import com.owca.logistics.service.ICourierService;
import com.owca.logistics.settings.ApplicationSettings;

/**
 * PluginContext adalah objek perantara antara sistem utama dan plugin,
 * yang disediakan kepada plugin ketika proses inisialisasi dijalankan.
 * 
 * Tujuan utama kelas ini adalah:
 * <ul>
 *   <li>Memberikan akses terbatas dan aman ke layer repository dan service utama</li>
 *   <li>Membantu plugin membaca atau memodifikasi data dalam konteks sistem</li>
 *   <li>Memastikan plugin tidak bergantung langsung ke implementasi inti (loose coupling)</li>
 * </ul>
 * 
 * Dengan konteks ini, plugin tetap dapat bekerja efektif — seperti membaca daftar pengiriman,
 * menambahkan parsel, menampilkan statistik, atau mengirim notifikasi — tanpa melanggar batas arsitektur.
 */
public class PluginContext {

    // ========== Repository Layer ==========

    /** Repository yang menangani data parsel — misalnya untuk menambah, mengubah, atau mengambil daftar parsel */
    private final IParcelRepository parcelRepository;

    /** Repository yang menangani data pengiriman — termasuk filtering, pencarian, dan update status */
    private final IShipmentRepository shipmentRepository;

    /** Repository untuk data user — digunakan jika plugin perlu membaca informasi kurir atau admin */
    private final IUserRepository userRepository;

    /** Repository yang mengatur data konfigurasi — bisa dipakai untuk membaca/menyimpan setting custom */
    private final ISettingsRepository settingsRepository;

    // ========== Service Layer ==========

    /** Service bisnis untuk parsel — berisi logika seperti register, assign, validasi status, dsb */
    private final IParcelService parcelService;

    /** Service bisnis untuk pengiriman — bisa dipakai untuk otomatisasi proses pengiriman */
    private final IShipmentService shipmentService;

    /** Service kurir — digunakan untuk membaca kurir yang tersedia atau assign pengiriman */
    private final ICourierService courierService;

    /** Service notifikasi — bisa dipakai plugin untuk mengirimkan notifikasi ke user tertentu */
    private final INotificationService notificationService;

    /** Service autentikasi — berguna jika plugin perlu validasi user aktif atau login session */
    private final IAuthenticationService authenticationService;

    // ========== Settings ==========

    /** Objek konfigurasi utama aplikasi — menyimpan setting aktif seperti format penyimpanan, path plugin, dll */
    private final ApplicationSettings applicationSettings;

    /**
     * Membuat konteks plugin dengan semua dependensi yang diperlukan.
     * Konstruktor ini hanya dipanggil oleh sistem utama (PluginManager) saat plugin akan diinisialisasi.
     * 
     * @param parcelRepository repository untuk akses data parsel
     * @param shipmentRepository repository untuk akses data pengiriman
     * @param userRepository repository untuk data user (kurir/admin)
     * @param settingsRepository repository untuk konfigurasi internal
     * @param parcelService service bisnis untuk operasi parsel
     * @param shipmentService service bisnis untuk pengiriman
     * @param courierService service untuk pengelolaan kurir
     * @param notificationService service untuk kirim notifikasi
     * @param authenticationService service untuk autentikasi pengguna
     * @param applicationSettings konfigurasi sistem aktif (format, path, dll)
     */
    public PluginContext(
            IParcelRepository parcelRepository,
            IShipmentRepository shipmentRepository,
            IUserRepository userRepository,
            ISettingsRepository settingsRepository,
            IParcelService parcelService,
            IShipmentService shipmentService,
            ICourierService courierService,
            INotificationService notificationService,
            IAuthenticationService authenticationService,
            ApplicationSettings applicationSettings
    ) {
        this.parcelRepository = parcelRepository;
        this.shipmentRepository = shipmentRepository;
        this.userRepository = userRepository;
        this.settingsRepository = settingsRepository;
        this.parcelService = parcelService;
        this.shipmentService = shipmentService;
        this.courierService = courierService;
        this.notificationService = notificationService;
        this.authenticationService = authenticationService;
        this.applicationSettings = applicationSettings;
    }

    // ========== Repository Getters ==========

    /**
     * @return Repository untuk data parsel
     */
    public IParcelRepository getParcelRepository() {
        return parcelRepository;
    }

    /**
     * @return Repository untuk data pengiriman
     */
    public IShipmentRepository getShipmentRepository() {
        return shipmentRepository;
    }

    /**
     * @return Repository untuk user (kurir/admin)
     */
    public IUserRepository getUserRepository() {
        return userRepository;
    }

    /**
     * @return Repository untuk konfigurasi dan setting
     */
    public ISettingsRepository getSettingsRepository() {
        return settingsRepository;
    }

    // ========== Service Getters ==========

    /**
     * @return Layanan bisnis untuk pengelolaan parsel
     */
    public IParcelService getParcelService() {
        return parcelService;
    }

    /**
     * @return Layanan bisnis untuk proses pengiriman
     */
    public IShipmentService getShipmentService() {
        return shipmentService;
    }

    /**
     * @return Layanan kurir — misalnya untuk melihat kurir aktif, assign, dll
     */
    public ICourierService getCourierService() {
        return courierService;
    }

    /**
     * @return Layanan untuk mengirimkan notifikasi in-app
     */
    public INotificationService getNotificationService() {
        return notificationService;
    }

    /**
     * @return Layanan autentikasi pengguna
     */
    public IAuthenticationService getAuthenticationService() {
        return authenticationService;
    }

    // ========== Setting Getter ==========

    /**
     * @return Objek konfigurasi aplikasi aktif
     */
    public ApplicationSettings getApplicationSettings() {
        return applicationSettings;
    }
}
