package com.owca.logistics.repository;

import com.owca.logistics.datastore.IDataStoreAdapter;
import com.owca.logistics.model.Courier; // Pastikan import ini benar

/**
 * Repository implementation for Courier entities.
 * Extends AbstractFileRepository to handle file-based persistence.
 */
public class CourierRepository extends AbstractFileRepository<Courier, String> {

    // Path default untuk file data kurir. Bisa juga di-pass dari luar atau konfigurasi.
    private static final String DEFAULT_COURIER_DATA_FILE = "data/couriers.json"; // atau .xml

    /**
     * Constructor for CourierRepository.
     *
     * @param dataStoreAdapter The data store adapter (e.g., JsonDataStoreAdapter or XmlDataStoreAdapter)
     * to be used for reading and writing courier data.
     */
    public CourierRepository(IDataStoreAdapter<Courier> dataStoreAdapter) {
        // Memanggil konstruktor superclass dengan path file spesifik untuk kurir
        // dan adapter yang diberikan.
        super(DEFAULT_COURIER_DATA_FILE, dataStoreAdapter);
    }

    /**
     * Constructor for CourierRepository allowing a custom data file path.
     *
     * @param dataFilePath     The custom path to the courier data file.
     * @param dataStoreAdapter The data store adapter to be used.
     */
    public CourierRepository(String dataFilePath, IDataStoreAdapter<Courier> dataStoreAdapter) {
        super(dataFilePath, dataStoreAdapter);
    }

    /**
     * Mengambil ID dari objek Courier.
     * Dalam kasus ini, kita asumsikan ID kurir didapatkan dari getUserId() yang ada di kelas User (superclass Courier).
     *
     * @param courier Objek Courier.
     * @return String yang merupakan ID dari Courier.
     */
    @Override
    protected String getEntityId(Courier courier) {
        if (courier == null) {
            throw new IllegalArgumentException("Objek Courier tidak boleh null untuk mendapatkan ID.");
        }
        return courier.getUserId(); // Menggunakan getUserId() dari superclass User
    }

    // Bisa ditambahkan metode spesifik untuk CourierRepository di sini jika diperlukan.
    // Misalnya, findByFullName(String name), findByGender(Gender gender), dll.
    // Tetapi untuk saat ini, metode dari IRepository yang diimplementasikan di AbstractFileRepository sudah cukup.
}