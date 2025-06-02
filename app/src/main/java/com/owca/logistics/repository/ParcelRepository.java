package com.owca.logistics.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.owca.logistics.datastore.IDataStoreAdapter;
import com.owca.logistics.enums.ParcelSystemStatus;
import com.owca.logistics.model.Parcel;

/**
 * Repository implementation for Parcel entities.
 * Extends AbstractFileRepository to handle file-based persistence.
 */
public class ParcelRepository extends AbstractFileRepository<Parcel, String> implements IParcelRepository {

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
        return parcel.getID();
    }

    @Override
    public List<Parcel> findByStatus(ParcelSystemStatus status) {
        if (status == null) {
            return new ArrayList<>();
        }
        lock.readLock().lock();
        try {
            return entitiesCache.stream()
                    .filter(parcel -> status.equals(parcel.getStatus()))
                    .collect(Collectors.toList());
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public List<Parcel> findUnassignedParcels() {
        lock.readLock().lock();
        try {
            return entitiesCache.stream()
                    .filter(parcel -> ParcelSystemStatus.REGISTERED.equals(parcel.getStatus()))
                    .collect(Collectors.toList());
        } finally {
            lock.readLock().unlock();
        }
    }

    @Override
    public List<Parcel> findByItemType(String itemType) {
        if (itemType == null || itemType.trim().isEmpty()) {
            return new ArrayList<>();
        }
        lock.readLock().lock();
        try {
            return entitiesCache.stream()
                    .filter(parcel -> itemType.equalsIgnoreCase(parcel.getItemType()))
                    .collect(Collectors.toList());
        } finally {
            lock.readLock().unlock();
        }
    }
}