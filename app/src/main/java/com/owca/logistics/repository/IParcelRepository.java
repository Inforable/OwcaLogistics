package com.owca.logistics.repository;

import java.util.List;

import com.owca.logistics.enums.ParcelSystemStatus; // Diperlukan jika ada metode findByStatus
import com.owca.logistics.model.Parcel;

/**
 * Interface for ParcelRepository, extending the generic IRepository.
 * Defines specific data access operations for Parcel entities.
 */
public interface IParcelRepository extends IRepository<Parcel, String> {

  // Metode generik dari IRepository<Parcel, String> sudah diwarisi:
  // Parcel save(Parcel entity);
  // Optional<Parcel> findById(String id);
  // List<Parcel> findAll();
  // void deleteById(String id);
  // boolean existsById(String id);

  /**
   * Finds all parcels with a specific status.
   *
   * @param status The ParcelSystemStatus to filter by.
   * @return A list of parcels matching the given status.
   */
  List<Parcel> findByStatus(ParcelSystemStatus status);

  /**
   * Finds all parcels that are currently not assigned to any shipment.
   * Typically, these are parcels with status REGISTERED.
   *
   * @return A list of unassigned Parcel objects.
   */
  List<Parcel> findUnassignedParcels();

  /**
   * Finds all parcels of a specific item type.
   *
   * @param itemType The type of item to search for (case-insensitive).
   * @return A list of parcels matching the item type.
   */
  List<Parcel> findByItemType(String itemType);
}
