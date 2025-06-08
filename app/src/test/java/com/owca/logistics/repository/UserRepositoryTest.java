package com.owca.logistics.repository;

import com.owca.logistics.datastore.IDataStoreAdapter;
import com.owca.logistics.model.Admin;
import com.owca.logistics.model.Courier;
import com.owca.logistics.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UserRepositoryTest {
    private UserRepository userRepository;
    private IDataStoreAdapter<User> dataStoreAdapter;

    private Admin admin1;
    private Admin admin2;
    private Courier courier1;
    private Courier courier2;

    @BeforeEach
    void setUp() {
        dataStoreAdapter = mock(IDataStoreAdapter.class);
        userRepository = new UserRepository(dataStoreAdapter);

        // Dummy data
        admin1 = mock(Admin.class);
        when(admin1.getUserId()).thenReturn("ADM001");
        when(admin1.getFullname()).thenReturn("Alice Admin");
        when(admin1.getUsername()).thenReturn("alice");

        admin2 = mock(Admin.class);
        when(admin2.getUserId()).thenReturn("ADM002");
        when(admin2.getFullname()).thenReturn("Bob Admin");
        when(admin2.getUsername()).thenReturn("bob");

        courier1 = mock(Courier.class);
        when(courier1.getUserId()).thenReturn("CR001");
        when(courier1.getFullname()).thenReturn("Charlie Courier");

        courier2 = mock(Courier.class);
        when(courier2.getUserId()).thenReturn("CR002");
        when(courier2.getFullname()).thenReturn("Dina Courier");

        // Inject dummy data ke entitiesCache (gunakan refleksi karena protected)
        List<User> dummyList = List.of(admin1, admin2, courier1, courier2);
        try {
            var field = userRepository.getClass().getSuperclass().getDeclaredField("entitiesCache");
            field.setAccessible(true);
            field.set(userRepository, dummyList);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testFindByFullname_found() {
        Optional<User> result = userRepository.findByFullname("Alice Admin");
        assertTrue(result.isPresent());
        assertEquals(admin1, result.get());
    }

    @Test
    void testFindByFullname_notFound() {
        Optional<User> result = userRepository.findByFullname("Not Exist");
        assertFalse(result.isPresent());
    }

    @Test
    void testFindCourierByFullname_found() {
        Optional<Courier> result = userRepository.findCourierByFullname("Charlie Courier");
        assertTrue(result.isPresent());
        assertEquals(courier1, result.get());
    }

    @Test
    void testFindCourierByFullname_notFound() {
        Optional<Courier> result = userRepository.findCourierByFullname("Ghost Courier");
        assertFalse(result.isPresent());
    }

    @Test
    void testFindAllCouriers() {
        List<Courier> couriers = userRepository.findAllCouriers();
        assertEquals(2, couriers.size());
        assertTrue(couriers.contains(courier1));
        assertTrue(couriers.contains(courier2));
    }

    @Test
    void testFindAllAdmins() {
        List<Admin> admins = userRepository.findAllAdmins();
        assertEquals(2, admins.size());
        assertTrue(admins.contains(admin1));
        assertTrue(admins.contains(admin2));
    }

    @Test
    void testFindCourierById_found() {
        Optional<Courier> result = userRepository.findCourierById("CR001");
        assertTrue(result.isPresent());
        assertEquals(courier1, result.get());
    }

    @Test
    void testFindCourierById_notFound() {
        Optional<Courier> result = userRepository.findCourierById("CR404");
        assertFalse(result.isPresent());
    }

    @Test
    void testFindAdminById_found() {
        Optional<Admin> result = userRepository.findAdminById("ADM002");
        assertTrue(result.isPresent());
        assertEquals(admin2, result.get());
    }

    @Test
    void testFindAdminById_notFound() {
        Optional<Admin> result = userRepository.findAdminById("ADM404");
        assertFalse(result.isPresent());
    }

    @Test
    void testFindByUsername_found() {
        Optional<Admin> result = userRepository.findByUsername("alice");
        assertTrue(result.isPresent());
        assertEquals(admin1, result.get());
    }

    @Test
    void testFindByUsername_notFound() {
        Optional<Admin> result = userRepository.findByUsername("ghost");
        assertFalse(result.isPresent());
    }
}