package com.owca.logistics.repository;

import com.owca.logistics.datastore.IDataStoreAdapter;
import com.owca.logistics.model.Shipment;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ShipmentRepositoryTest {
    private ShipmentRepository shipmentRepository;
    private IDataStoreAdapter<Shipment> dataStoreAdapter;

    private Shipment shipment1;
    private Shipment shipment2;

    @BeforeEach
    void setUp() {
        dataStoreAdapter = mock(IDataStoreAdapter.class);
        shipmentRepository = new ShipmentRepository(dataStoreAdapter);

        // Dummy shipment
        shipment1 = mock(Shipment.class);
        when(shipment1.getShipmentID()).thenReturn("SHP001");
        when(shipment1.getAssignedCourierId()).thenReturn("CR001");

        shipment2 = mock(Shipment.class);
        when(shipment2.getShipmentID()).thenReturn("SHP002");
        when(shipment2.getAssignedCourierId()).thenReturn("CR002");

        // Inject dummy data ke entitiesCache (menggunakan refleksi)
        List<Shipment> dummyList = List.of(shipment1, shipment2);
        try {
            var field = shipmentRepository.getClass().getSuperclass().getDeclaredField("entitiesCache");
            field.setAccessible(true);
            field.set(shipmentRepository, dummyList);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testGetEntityId() {
        assertEquals("SHP001", shipmentRepository.getEntityId(shipment1));
    }

    @Test
    void testFindByCourierId_found() {
        List<Shipment> result = shipmentRepository.findByCourierId("CR001");
        assertEquals(1, result.size());
        assertEquals(shipment1, result.get(0));
    }

    @Test
    void testFindByCourierId_notFound() {
        List<Shipment> result = shipmentRepository.findByCourierId("CR404");
        assertTrue(result.isEmpty());
    }

    @Test
    void testFindAll() {
        // findAll() di AbstractFileRepository biasanya return entitiesCache
        List<Shipment> result = shipmentRepository.findAll();
        assertEquals(2, result.size());
        assertTrue(result.contains(shipment1));
        assertTrue(result.contains(shipment2));
    }
}