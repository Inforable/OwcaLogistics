package com.owca.logistics.repository;

import java.util.List;

import com.owca.logistics.model.Shipment;

public interface IShipmentRepository extends IRepository<Shipment, String> {
    // Currently no additional methods beyond IRepository

    /**
     * Find all shipments assigned to a specific courier
     */
    List<Shipment> findByCourierId(String courierId);
}
