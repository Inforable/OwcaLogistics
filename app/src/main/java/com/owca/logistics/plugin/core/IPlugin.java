package com.owca.logistics.plugin.core;

import javafx.scene.Node;

/**
 * Interface untuk semua plugin di sistem Logistic Management System (LMS).
 * 
 * Interface ini mendefinisikan siklus hidup dasar dari sebuah plugin serta 
 * menyediakan kontrak untuk menyertakan komponen UI agar plugin dapat 
 * ditampilkan pada aplikasi utama. 
 * 
 * Semua plugin dalam sistem ini diharapkan:
 * - Memiliki lifecycle yang terstruktur (initialize → start → stop).
 * - Dapat memberikan informasi metadata plugin melalui descriptor.
 * - Memiliki status aktif atau tidak.
 * - Menyediakan komponen UI (Node) yang bisa ditampilkan pada aplikasi utama.
 */
public interface IPlugin {

    /**
     * Inisialisasi awal plugin.
     * 
     * Dipanggil sekali setelah plugin di-load dari file .jar,
     * sebelum dipanggil `start()`.
     * 
     * Di sinilah plugin menerima `PluginContext` yang bisa digunakan untuk:
     * - Mengakses repository data seperti pengiriman, kurir, atau parsel.
     * - Mengambil konfigurasi sistem.
     * - Berinteraksi dengan data store.
     * 
     * @param context objek konteks yang diberikan oleh host aplikasi untuk akses data.
     */
    void initialize(PluginContext context);

    /**
     * Memulai eksekusi plugin.
     * 
     * Dipanggil setelah inisialisasi berhasil. 
     * Di sinilah plugin dapat memulai task, timer, atau inisialisasi visual yang lebih berat.
     * 
     * Contoh: Memulai thread simulasi, menghitung statistik awal, dll.
     */
    void start();

    /**
     * Menghentikan sementara eksekusi plugin.
     * 
     * Biasanya digunakan saat aplikasi ditutup atau plugin ingin dinonaktifkan secara sementara.
     * 
     * Tidak menghapus plugin dari sistem. Jika plugin menggunakan thread atau timer, 
     * harus dihentikan atau dibersihkan di sini.
     */
    void stop();

    /**
     * Mengembalikan informasi metadata plugin.
     * 
     * PluginDescriptor berisi:
     * - Nama plugin
     * - Versi plugin
     * - Author / Pembuat plugin
     * - (Opsional) Kategori plugin seperti ANALYTICS, SIMULATOR, REPORT
     * 
     * Digunakan untuk menampilkan informasi plugin di UI atau log sistem.
     *
     * @return descriptor berisi metadata plugin.
     */
    PluginDescriptor getDescriptor();

    /**
     * Menunjukkan apakah plugin sedang aktif.
     * 
     * Digunakan oleh sistem untuk menentukan apakah plugin sedang berjalan atau tidak.
     * Dapat bergantung pada internal state plugin.
     *
     * @return true jika plugin sedang aktif dan siap digunakan, false jika sedang tidak aktif.
     */
    boolean isActive();

    /**
     * Mengembalikan komponen UI utama dari plugin.
     * 
     * Komponen ini akan ditampilkan pada aplikasi utama, baik dalam bentuk tab, panel,
     * atau jendela terpisah. Plugin dapat mengembalikan layout apapun 
     * (VBox, HBox, AnchorPane, Chart, dsb) selama turunan dari javafx.scene.Node.
     *
     * Host aplikasi bertanggung jawab meletakkan Node ini pada container utama UI.
     *
     * @return Node JavaFX yang merepresentasikan tampilan plugin.
     */
    Node getUI();
}
