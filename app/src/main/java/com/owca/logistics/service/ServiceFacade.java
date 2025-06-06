package com.owca.logistics.service;


public class ServiceFacade {

    // ================== Service ==================

    /**
     * Service otentikasi pengguna.
     * 
     * Plugin dapat menggunakan service ini untuk:
     * - Mendapatkan informasi pengguna yang sedang login (misalnya nama, role, ID)
     * - Memeriksa apakah pengguna sudah login (via isAuthenticated())
     * - Menyesuaikan perilaku plugin berdasarkan peran pengguna (Admin, Kurir, dsb)
     *
     * Contoh penggunaan:
     * <pre>{@code
     *   User current = context.getAuthenticationService().getCurrentUser();
     *   if (current != null) {
     *       String role = current.getRole().name();
     *   }
     * }</pre>
     */
    private final IAuthenticationService authenticationService;

    /**
     * Service manajemen data kurir.
     * 
     * Plugin dapat menggunakan service ini untuk:
     * - Mengambil daftar semua kurir aktif atau seluruh kurir
     * - Mencari kurir berdasarkan ID atau nama lengkap
     * - Menambahkan kurir baru (jika plugin memiliki hak administratif)
     * - Mengubah informasi kurir atau menonaktifkannya (soft delete)
     *
     * Contoh penggunaan:
     * <pre>{@code
     *   List<Courier> activeCouriers = context.getCourierService().getAllActiveCouriers();
     * }</pre>
     */
    private final ICourierService courierService;

    
    private final SettingsService settingsService;

      /**
     * Service pengelolaan parsel (paket).
     * Digunakan untuk:
     * - Mendaftarkan parsel baru
     * - Mengubah detail parsel seperti dimensi dan berat
     * - Mengubah status atau menghapus parsel
     * - Mendapatkan daftar parsel berdasarkan kondisi tertentu (misal: belum dialokasikan)
     * 
     * Cocok digunakan pada plugin yang perlu mengelola atau memfilter barang yang dikirim.
     *
     * Contoh:
     * <pre>{@code
     *   List<Parcel> freeParcels = context.getParcelService().getUnassignedParcels();
     *   freeParcels.forEach(p -> System.out.println(p.getParcelId()));
     * }</pre>
     */
    private final IParcelService parcelService;

    /**
     * Service pengelolaan pengiriman (shipment).
     * Digunakan untuk membuat pengiriman baru, memperbarui statusnya, menambahkan atau menghapus parsel,
     * serta pencarian dan penghapusan pengiriman.
     * 
     * Plugin dapat menggunakan ini untuk fitur seperti: tracking pengiriman, dashboard kurir,
     * statistik logistik, atau integrasi layanan pengiriman pihak ketiga.
     */
    private final IShipmentService shipmentService;

    // ================== Constructor ==================

    public ServiceFacade(IAuthenticationService authenticationService,
                         ICourierService courierService,
                         SettingsService settingsService,
                         IParcelService parcelService,
                         IShipmentService shipmentService) {
        this.authenticationService = authenticationService;
        this.courierService = courierService;
        this.settingsService = settingsService;
        this.parcelService = parcelService;
        this.shipmentService = shipmentService;
    }
    
    // ================== Getter ==================

    public IAuthenticationService getAuthenticationService() {
        return authenticationService;
    }

    public ICourierService getCourierService() {
        return courierService;
    }

    public SettingsService getSettingsService() {
        return settingsService;
    }

    public IParcelService getParcelService() {
        return parcelService;
    }

    
    public IShipmentService getShipmentService() {
        return shipmentService;
    }
}
