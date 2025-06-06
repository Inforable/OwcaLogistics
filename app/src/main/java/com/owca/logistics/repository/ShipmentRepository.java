package com.owca.logistics.repository;

import java.util.ArrayList;
import java.util.List; // Pastikan import ini benar
import java.util.stream.Collectors;

import com.owca.logistics.datastore.IDataStoreAdapter;
import com.owca.logistics.model.Shipment;

/**
 * Repository implementation for Shipment entities.
 * Extends AbstractFileRepository to handle file-based persistence.
 * This repository will store instances of Shipment's concrete subclasses
 * (e.g., DomesticShipment, InternationalShipment). The IDataStoreAdapter
 * implementation (e.g., JsonDataStoreAdapter with Jackson) must be
 * configured to handle polymorphism if different subclasses need to be
 * deserialized correctly.
 */
public class ShipmentRepository extends AbstractFileRepository<Shipment, String> implements IShipmentRepository {

    // Path default untuk file data pengiriman.
    private static final String DEFAULT_SHIPMENT_DATA_FILE = "data/shipments.json"; // atau .xml

    /**
     * Constructor for ShipmentRepository.
     *
     * @param dataStoreAdapter The data store adapter (e.g., JsonDataStoreAdapter or XmlDataStoreAdapter)
     * to be used for reading and writing shipment data.
     */
    public ShipmentRepository(IDataStoreAdapter<Shipment> dataStoreAdapter) {
        super(DEFAULT_SHIPMENT_DATA_FILE, dataStoreAdapter);
    }

    /**
     * Constructor for ShipmentRepository allowing a custom data file path.
     *
     * @param dataFilePath     The custom path to the shipment data file.
     * @param dataStoreAdapter The data store adapter to be used.
     */
    public ShipmentRepository(String dataFilePath, IDataStoreAdapter<Shipment> dataStoreAdapter) {
        super(dataFilePath, dataStoreAdapter);
    }

    /**
     * Mengambil ID dari objek Shipment.
     *
     * @param shipment Objek Shipment (atau turunannya).
     * @return String yang merupakan ID dari Shipment.
     */
    @Override
    protected String getEntityId(Shipment shipment) {
        if (shipment == null) {
            throw new IllegalArgumentException("Objek Shipment tidak boleh null untuk mendapatkan ID.");
        }
        return shipment.getShipmentID(); // Menggunakan getShipmentID() dari kelas Shipment
    }

    @Override
    public List<Shipment> findByCourierId(String courierId) {
        try {
            return findAll().stream()
                .filter(shipment -> courierId.equals(shipment.getAssignedCourierId()))
                .collect(Collectors.toList());
        } catch (Exception e) {
            System.err.println("❌ Failed to find shipments by courier ID: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // Catatan Penting untuk Serialisasi/Deserialisasi Polymorphic:
    // Jika digunakan Jackson untuk JsonDataStoreAdapter, mungkin perlu
    // menambahkan anotasi seperti @JsonTypeInfo dan @JsonSubTypes pada kelas abstrak Shipment
    // agar Jackson tahu cara membuat instance dari kelas konkret yang benar (DomesticShipment
    // atau InternationalShipment) saat deserialisasi.
    //
    // Contoh Anotasi di Shipment.java (jika menggunakan Jackson):
    // @JsonTypeInfo(
    //   use = JsonTypeInfo.Id.NAME,
    //   include = JsonTypeInfo.As.PROPERTY,
    //   property = "shipmentConcreteType") // nama field untuk menyimpan info tipe
    // @JsonSubTypes({
    //   @JsonSubTypes.Type(value = DomesticShipment.class, name = "domestic"),
    //   @JsonSubTypes.Type(value = InternationalShipment.class, name = "international")
    // })
    // public abstract class Shipment { ... }
    //
    // Atau, jika tidak menyimpan tipe konkretnya secara eksplisit dan hanya
    // mengandalkan field yang ada untuk membedakannya saat load, logika tersebut
    // perlu ada di service layer setelah load (meskipun kurang ideal).
    // Menyimpan informasi tipe adalah pendekatan yang lebih robust.

    // Metode spesifik untuk ShipmentRepository bisa ditambahkan di sini jika diperlukan.
    // Misalnya: findByStatus(ShipmentStatus status), findByDateRange(LocalDateTime start, LocalDateTime end), dll.
}