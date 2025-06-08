package com.owca.logistics.service;

import com.owca.logistics.enums.ShipmentType;
import com.owca.logistics.model.CustomsData;
import com.owca.logistics.model.Shipment;
import com.owca.logistics.repository.IShipmentRepository;
import com.owca.logistics.repository.IUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ShipmentServiceTest {
    private ShipmentService shipmentService;
    private IShipmentRepository shipmentRepository;
    private IParcelService parcelService;
    private IUserRepository userRepository;
    private IAuthenticationService authenticationService;
    private ICourierService courierService;

    @BeforeEach
    void setUp() {
        shipmentRepository = mock(IShipmentRepository.class);
        parcelService = mock(IParcelService.class);
        userRepository = mock(IUserRepository.class);
        authenticationService = mock(IAuthenticationService.class);
        courierService = mock(ICourierService.class);
        shipmentService = new ShipmentService(
                shipmentRepository,
                parcelService,
                userRepository,
                authenticationService,
                courierService
        );
    }

    @Test
    void testGetAllShipments() {
        when(shipmentRepository.findAll()).thenReturn(Collections.emptyList());
        assertNotNull(shipmentService.getAllShipments());
        verify(shipmentRepository).findAll();
    }

    @Test
    void testGetShipmentById_found() {
        Shipment dummy = mock(Shipment.class);
        when(shipmentRepository.findById("SHP001")).thenReturn(Optional.of(dummy));
        Optional<Shipment> result = shipmentService.getShipmentById("SHP001");
        assertTrue(result.isPresent());
        verify(shipmentRepository).findById("SHP001");
    }

    @Test
    void testGetShipmentById_notFound() {
        when(shipmentRepository.findById("SHP404")).thenReturn(Optional.empty());
        Optional<Shipment> result = shipmentService.getShipmentById("SHP404");
        assertFalse(result.isPresent());
        verify(shipmentRepository).findById("SHP404");
    }
}