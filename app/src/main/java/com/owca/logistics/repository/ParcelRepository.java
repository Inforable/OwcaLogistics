package com.owca.logistics.repository;

import com.owca.logistics.datastore.IDataStoreAdapter;
import com.owca.logistics.model.Parcel; // Pastikan import ini benar

/**
 * Repository implementation for Parcel entities.
 * Extends AbstractFileRepository to handle file-based persistence.
 */
public class ParcelRepository extends AbstractFileRepository<Parcel, String> {

    // Path default untuk file data parsel.
    private static final String DEFAULT_PARCEL_DATA_FILE = "data/parcels.json"; // atau .xml

    /**
     * Constructor for ParcelRepository.
     *
     * @param dataStoreAdapter The data store adapter (e.g., JsonDataStoreAdapter or XmlDataStoreAdapter)
     * to be used for reading and writing parcel data.
     */
    public ParcelRepository(IDataStoreAdapter<Parcel> dataStoreAdapter) {
        super(DEFAULT_PARCEL_DATA_FILE, dataStoreAdapter);
    }

    /**
     * Constructor for ParcelRepository allowing a custom data file path.
     *
     * @param dataFilePath     The custom path to the parcel data file.
     * @param dataStoreAdapter The data store adapter to be used.
     */
    public ParcelRepository(String dataFilePath, IDataStoreAdapter<Parcel> dataStoreAdapter) {
        super(dataFilePath, dataStoreAdapter);
    }

    /**
     * Mengambil ID dari objek Parcel.
     *
     * @param parcel Objek Parcel.
     * @return String yang merupakan ID dari Parcel.
     */
    @Override
    protected String getEntityId(Parcel parcel) {
        if (parcel == null) {
            throw new IllegalArgumentException("Objek Parcel tidak boleh null untuk mendapatkan ID.");
        }
        return parcel.getID(); // Menggunakan getID() dari kelas Parcel
    }

    // Metode spesifik untuk ParcelRepository bisa ditambahkan di sini jika diperlukan di masa mendatang.
    // Misalnya, findByStatus(ParcelSystemStatus status), findByItemType(String itemType), dll.
}