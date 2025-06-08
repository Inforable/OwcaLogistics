package com.owca.logistics.repository;

import com.owca.logistics.datastore.IDataStoreAdapter;
import com.owca.logistics.enums.ParcelSystemStatus;
import com.owca.logistics.model.Parcel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ParcelRepositoryTest {
    private ParcelRepository parcelRepository;
    private IDataStoreAdapter<Parcel> dataStoreAdapter;

    private Parcel parcel1;
    private Parcel parcel2;
    private Parcel parcel3;

    @BeforeEach
    void setUp() {
        dataStoreAdapter = mock(IDataStoreAdapter.class);
        parcelRepository = new ParcelRepository("dummy_path.json", dataStoreAdapter);

        // Dummy parcels
        parcel1 = mock(Parcel.class);
        when(parcel1.getID()).thenReturn("PCL001");
        when(parcel1.getStatus()).thenReturn(ParcelSystemStatus.REGISTERED);
        when(parcel1.getItemType()).thenReturn("Book");

        parcel2 = mock(Parcel.class);
        when(parcel2.getID()).thenReturn("PCL002");
        when(parcel2.getStatus()).thenReturn(ParcelSystemStatus.UNREGISTERED);
        when(parcel2.getItemType()).thenReturn("Electronics");

        parcel3 = mock(Parcel.class);
        when(parcel3.getID()).thenReturn("PCL003");
        when(parcel3.getStatus()).thenReturn(ParcelSystemStatus.REGISTERED);
        when(parcel3.getItemType()).thenReturn("Book");

        // Inject dummy data ke entitiesCache (menggunakan refleksi)
        List<Parcel> dummyList = List.of(parcel1, parcel2, parcel3);
        try {
            var field = parcelRepository.getClass().getSuperclass().getDeclaredField("entitiesCache");
            field.setAccessible(true);
            field.set(parcelRepository, dummyList);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testGetEntityId() {
        assertEquals("PCL001", parcelRepository.getEntityId(parcel1));
    }

    @Test
    void testFindByStatus_registered() {
        List<Parcel> result = parcelRepository.findByStatus(ParcelSystemStatus.REGISTERED);
        assertEquals(2, result.size());
        assertTrue(result.contains(parcel1));
        assertTrue(result.contains(parcel3));
    }

    @Test
    void testFindByStatus_unregistered() {
        List<Parcel> result = parcelRepository.findByStatus(ParcelSystemStatus.UNREGISTERED);
        assertEquals(1, result.size());
        assertTrue(result.contains(parcel2));
    }

    @Test
    void testFindByStatus_null() {
        List<Parcel> result = parcelRepository.findByStatus(null);
        assertTrue(result.isEmpty());
    }

    @Test
    void testFindUnassignedParcels() {
        List<Parcel> result = parcelRepository.findUnassignedParcels();
        assertEquals(2, result.size());
        assertTrue(result.contains(parcel1));
        assertTrue(result.contains(parcel3));
    }

    @Test
    void testFindByItemType_found() {
        List<Parcel> result = parcelRepository.findByItemType("Book");
        assertEquals(2, result.size());
        assertTrue(result.contains(parcel1));
        assertTrue(result.contains(parcel3));
    }

    @Test
    void testFindByItemType_caseInsensitive() {
        List<Parcel> result = parcelRepository.findByItemType("book");
        assertEquals(2, result.size());
    }

    @Test
    void testFindByItemType_notFound() {
        List<Parcel> result = parcelRepository.findByItemType("Food");
        assertTrue(result.isEmpty());
    }

    @Test
    void testFindByItemType_nullOrEmpty() {
        assertTrue(parcelRepository.findByItemType(null).isEmpty());
        assertTrue(parcelRepository.findByItemType("").isEmpty());
        assertTrue(parcelRepository.findByItemType("   ").isEmpty());
    }
}