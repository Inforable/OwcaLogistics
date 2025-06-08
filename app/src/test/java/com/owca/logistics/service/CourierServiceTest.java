package com.owca.logistics.service;

import com.owca.logistics.enums.Gender;
import com.owca.logistics.model.Courier;
import com.owca.logistics.repository.IUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class CourierServiceTest {
    private CourierService courierService;
    private IUserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository = mock(IUserRepository.class);
        courierService = new CourierService(userRepository);
    }

    @Test
    void testAddNewCourier_success() {
        when(userRepository.existsById("CR001")).thenReturn(false);
        when(userRepository.findCourierByFullname("John Doe")).thenReturn(Optional.empty());
        Courier dummy = mock(Courier.class);
        when(userRepository.save(any(Courier.class))).thenReturn(dummy);

        Courier result = courierService.addNewCourier("CR001", "John Doe", Gender.MALE, null, LocalDate.now());
        assertNotNull(result);
        verify(userRepository).save(any(Courier.class));
    }

    @Test
    void testAddNewCourier_duplicateId() {
        when(userRepository.existsById("CR001")).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () ->
                courierService.addNewCourier("CR001", "John Doe", Gender.MALE, null, LocalDate.now()));
    }

    @Test
    void testAddNewCourier_duplicateFullName() {
        when(userRepository.existsById("CR002")).thenReturn(false);
        Courier dummy = mock(Courier.class);
        when(userRepository.findCourierByFullname("Jane Doe")).thenReturn(Optional.of(dummy));
        assertThrows(IllegalArgumentException.class, () ->
                courierService.addNewCourier("CR002", "Jane Doe", Gender.FEMALE, null, LocalDate.now()));
    }

    @Test
    void testUpdateCourier_success() {
        Courier dummy = mock(Courier.class);
        when(userRepository.findCourierById("CR001")).thenReturn(Optional.of(dummy));
        when(dummy.getFullname()).thenReturn("Old Name");
        when(userRepository.findCourierByFullname("New Name")).thenReturn(Optional.empty());
        when(userRepository.save(any(Courier.class))).thenReturn(dummy);

        Optional<Courier> result = courierService.updateCourier("CR001", "New Name", Gender.FEMALE, "pic.png", LocalDate.now(), true);
        assertTrue(result.isPresent());
        verify(userRepository).save(dummy);
    }

    @Test
    void testUpdateCourier_notFound() {
        when(userRepository.findCourierById("CR404")).thenReturn(Optional.empty());
        Optional<Courier> result = courierService.updateCourier("CR404", "Name", Gender.MALE, null, LocalDate.now(), true);
        assertFalse(result.isPresent());
    }

    @Test
    void testSoftDeleteCourier_success() {
        Courier dummy = mock(Courier.class);
        when(userRepository.findCourierById("CR001")).thenReturn(Optional.of(dummy));
        when(dummy.isActive()).thenReturn(true);
        when(userRepository.save(any(Courier.class))).thenReturn(dummy);

        boolean result = courierService.softDeleteCourier("CR001");
        assertTrue(result);
        verify(userRepository).save(dummy);
    }

    @Test
    void testSoftDeleteCourier_alreadyInactive() {
        Courier dummy = mock(Courier.class);
        when(userRepository.findCourierById("CR001")).thenReturn(Optional.of(dummy));
        when(dummy.isActive()).thenReturn(false);

        boolean result = courierService.softDeleteCourier("CR001");
        assertFalse(result);
    }

    @Test
    void testSoftDeleteCourier_notFound() {
        when(userRepository.findCourierById("CR404")).thenReturn(Optional.empty());
        boolean result = courierService.softDeleteCourier("CR404");
        assertFalse(result);
    }

    @Test
    void testGetCourierById_found() {
        Courier dummy = mock(Courier.class);
        when(userRepository.findCourierById("CR001")).thenReturn(Optional.of(dummy));
        Optional<Courier> result = courierService.getCourierById("CR001");
        assertTrue(result.isPresent());
    }

    @Test
    void testGetCourierById_notFound() {
        when(userRepository.findCourierById("CR404")).thenReturn(Optional.empty());
        Optional<Courier> result = courierService.getCourierById("CR404");
        assertFalse(result.isPresent());
    }

    @Test
    void testGetAllActiveCouriers() {
        Courier active = mock(Courier.class);
        Courier inactive = mock(Courier.class);
        when(active.isActive()).thenReturn(true);
        when(inactive.isActive()).thenReturn(false);
        when(userRepository.findAllCouriers()).thenReturn(List.of(active, inactive));
        List<Courier> result = courierService.getAllActiveCouriers();
        assertEquals(1, result.size());
    }

    @Test
    void testGetAllCouriers() {
        when(userRepository.findAllCouriers()).thenReturn(Collections.emptyList());
        assertNotNull(courierService.getAllCouriers());
    }

    @Test
    void testFindCourierByFullname_found() {
        Courier dummy = mock(Courier.class);
        when(userRepository.findCourierByFullname("John Doe")).thenReturn(Optional.of(dummy));
        Optional<Courier> result = courierService.findCourierByFullname("John Doe");
        assertTrue(result.isPresent());
    }

    @Test
    void testFindCourierByFullname_notFound() {
        when(userRepository.findCourierByFullname("Jane Doe")).thenReturn(Optional.empty());
        Optional<Courier> result = courierService.findCourierByFullname("Jane Doe");
        assertFalse(result.isPresent());
    }

    @Test
    void testGenerateNextCourierId() {
        Courier c1 = mock(Courier.class);
        Courier c2 = mock(Courier.class);
        when(c1.getUserId()).thenReturn("CR0001");
        when(c2.getUserId()).thenReturn("CR0002");
        when(userRepository.findAllCouriers()).thenReturn(List.of(c1, c2));
        String nextId = courierService.generateNextCourierId();
        assertEquals("CR0003", nextId);
    }
}