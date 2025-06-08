package com.owca.logistics.service;

import com.owca.logistics.enums.ParcelSystemStatus;
import com.owca.logistics.model.Dimension;
import com.owca.logistics.model.Parcel;
import com.owca.logistics.repository.IParcelRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ParcelServiceTest {
    private ParcelService parcelService;
    private IParcelRepository parcelRepository;

    @BeforeEach
    void setUp() {
        parcelRepository = mock(IParcelRepository.class);
        parcelService = new ParcelService(parcelRepository);
    }

    @Test
    void testRegisterNewParcel_success() {
        Parcel dummy = mock(Parcel.class);
        when(parcelRepository.existsById("P001")).thenReturn(false);
        when(parcelRepository.save(any(Parcel.class))).thenReturn(dummy);

        Parcel result = parcelService.registerNewParcel("P001", 10, 10, 10, "cm", 1, "books", "desc");
        assertNotNull(result);
        verify(parcelRepository).save(any(Parcel.class));
    }

    @Test
    void testRegisterNewParcel_duplicateId() {
        when(parcelRepository.existsById("P001")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () ->
                parcelService.registerNewParcel("P001", 10, 10, 10, "cm", 1, "books", "desc"));
    }

    @Test
    void testGetParcelById_found() {
        Parcel dummy = mock(Parcel.class);
        when(parcelRepository.findById("P001")).thenReturn(Optional.of(dummy));
        Optional<Parcel> result = parcelService.getParcelById("P001");
        assertTrue(result.isPresent());
    }

    @Test
    void testGetParcelById_notFound() {
        when(parcelRepository.findById("P404")).thenReturn(Optional.empty());
        Optional<Parcel> result = parcelService.getParcelById("P404");
        assertFalse(result.isPresent());
    }

    @Test
    void testGetAllParcels() {
        when(parcelRepository.findAll()).thenReturn(Collections.emptyList());
        assertNotNull(parcelService.getAllParcels());
    }

    @Test
    void testUpdateParcelDetails_success() {
        Parcel dummy = mock(Parcel.class);
        when(parcelRepository.findById("P001")).thenReturn(Optional.of(dummy));
        when(dummy.getStatus()).thenReturn(ParcelSystemStatus.REGISTERED);
        when(parcelRepository.save(any(Parcel.class))).thenReturn(dummy);

        Dimension dim = mock(Dimension.class);
        when(dim.getP()).thenReturn(10f);
        when(dim.getL()).thenReturn(10f);
        when(dim.getT()).thenReturn(10f);

        Optional<Parcel> result = parcelService.updateParcelDetails("P001", dim, 2f, "electronics", "desc");
        assertTrue(result.isPresent());
        verify(parcelRepository).save(dummy);
    }

    @Test
    void testUpdateParcelDetails_notRegistered() {
        Parcel dummy = mock(Parcel.class);
        when(parcelRepository.findById("P001")).thenReturn(Optional.of(dummy));
        when(dummy.getStatus()).thenReturn(ParcelSystemStatus.UNREGISTERED);

        Dimension dim = mock(Dimension.class);
        when(dim.getP()).thenReturn(10f);
        when(dim.getL()).thenReturn(10f);
        when(dim.getT()).thenReturn(10f);

        assertThrows(IllegalStateException.class, () ->
                parcelService.updateParcelDetails("P001", dim, 2f, "electronics", "desc"));
    }

    @Test
    void testDeleteParcel_success() {
        Parcel dummy = mock(Parcel.class);
        when(parcelRepository.findById("P001")).thenReturn(Optional.of(dummy));
        when(dummy.getStatus()).thenReturn(ParcelSystemStatus.REGISTERED);

        boolean result = parcelService.deleteParcel("P001");
        assertTrue(result);
        verify(parcelRepository).deleteById("P001");
    }

    @Test
    void testDeleteParcel_notRegistered() {
        Parcel dummy = mock(Parcel.class);
        when(parcelRepository.findById("P001")).thenReturn(Optional.of(dummy));
        when(dummy.getStatus()).thenReturn(ParcelSystemStatus.UNREGISTERED);

        assertThrows(IllegalStateException.class, () ->
                parcelService.deleteParcel("P001"));
    }

    @Test
    void testDeleteParcel_notFound() {
        when(parcelRepository.findById("P404")).thenReturn(Optional.empty());
        boolean result = parcelService.deleteParcel("P404");
        assertFalse(result);
    }

    @Test
    void testGetUnassignedParcels() {
        when(parcelRepository.findUnassignedParcels()).thenReturn(Collections.emptyList());
        assertNotNull(parcelService.getUnassignedParcels());
    }

    @Test
    void testUpdateParcelStatus_success() {
        Parcel dummy = mock(Parcel.class);
        when(parcelRepository.findById("P001")).thenReturn(Optional.of(dummy));
        when(parcelRepository.save(any(Parcel.class))).thenReturn(dummy);

        Optional<Parcel> result = parcelService.updateParcelStatus("P001", ParcelSystemStatus.REGISTERED);
        assertTrue(result.isPresent());
        verify(parcelRepository).save(dummy);
    }

    @Test
    void testUpdateParcelStatus_notFound() {
        when(parcelRepository.findById("P404")).thenReturn(Optional.empty());
        Optional<Parcel> result = parcelService.updateParcelStatus("P404", ParcelSystemStatus.REGISTERED);
        assertFalse(result.isPresent());
    }

    @Test
    void testGenerateNextParcelId() {
        Parcel dummy = mock(Parcel.class);
        when(dummy.getID()).thenReturn("PCL0001");
        when(parcelRepository.findAll()).thenReturn(List.of(dummy));
        String nextId = parcelService.generateNextParcelId();
        assertEquals("PCL0002", nextId);
    }
}