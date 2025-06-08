package com.owca.logistics.service;

import com.owca.logistics.enums.UserRole;
import com.owca.logistics.model.Admin;
import com.owca.logistics.model.Courier;
import com.owca.logistics.model.User;
import com.owca.logistics.repository.IUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class AuthenticationServiceTest {
    private AuthenticationService authenticationService;
    private IUserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository = mock(IUserRepository.class);
        // Reset singleton instance for test isolation
        var instanceField = AuthenticationService.class.getDeclaredFields()[0];
        instanceField.setAccessible(true);
        try { instanceField.set(null, null); } catch (Exception ignored) {}
        authenticationService = AuthenticationService.getInstance(userRepository);
    }

    @Test
    void testLoginAdminFail() {
        when(userRepository.findByUsername("admin")).thenReturn(Optional.empty());
        assertFalse(authenticationService.loginAdmin("admin", "wrongpass"));
    }

    @Test
    void testLoginAdminSuccess() {
        Admin admin = mock(Admin.class);
        when(admin.getRole()).thenReturn(UserRole.ADMIN);
        when(admin.getPassword()).thenReturn("pass");
        when(admin.isActive()).thenReturn(true);
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(userRepository.save(any(Admin.class))).thenReturn(admin);

        assertTrue(authenticationService.loginAdmin("admin", "pass"));
        assertEquals(admin, authenticationService.getCurrentUser());
    }

    @Test
    void testLoginAdminWrongPassword() {
        Admin admin = mock(Admin.class);
        when(admin.getRole()).thenReturn(UserRole.ADMIN);
        when(admin.getPassword()).thenReturn("pass");
        when(admin.isActive()).thenReturn(true);
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));

        assertFalse(authenticationService.loginAdmin("admin", "wrongpass"));
    }

    @Test
    void testLoginCourierSuccess() {
        Courier courier = mock(Courier.class);
        when(courier.getFullname()).thenReturn("John Doe");
        when(courier.isActive()).thenReturn(true);
        when(userRepository.findByFullname("John Doe")).thenReturn(Optional.of(courier));

        assertTrue(authenticationService.loginCourier("John Doe"));
        assertEquals(courier, authenticationService.getCurrentUser());
    }

    @Test
    void testLoginCourierNotActive() {
        Courier courier = mock(Courier.class);
        when(courier.getFullname()).thenReturn("Jane Doe");
        when(courier.isActive()).thenReturn(false);
        when(userRepository.findByFullname("Jane Doe")).thenReturn(Optional.of(courier));

        assertFalse(authenticationService.loginCourier("Jane Doe"));
    }

    @Test
    void testLoginCourierNotFound() {
        when(userRepository.findByFullname("Ghost")).thenReturn(Optional.empty());
        assertFalse(authenticationService.loginCourier("Ghost"));
    }

    @Test
    void testLogout() {
        Admin admin = mock(Admin.class);
        when(admin.getRole()).thenReturn(UserRole.ADMIN);
        when(admin.getPassword()).thenReturn("pass");
        when(admin.isActive()).thenReturn(true);
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(userRepository.save(any(Admin.class))).thenReturn(admin);

        authenticationService.loginAdmin("admin", "pass");
        assertTrue(authenticationService.logout());
        assertNull(authenticationService.getCurrentUser());
    }

    @Test
    void testGetCurrentUserRole() {
        Admin admin = mock(Admin.class);
        when(admin.getRole()).thenReturn(UserRole.ADMIN);
        when(admin.getPassword()).thenReturn("pass");
        when(admin.isActive()).thenReturn(true);
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(userRepository.save(any(Admin.class))).thenReturn(admin);

        authenticationService.loginAdmin("admin", "pass");
        assertEquals(UserRole.ADMIN, authenticationService.getCurrentUserRole());
    }

    @Test
    void testIsAuthenticated() {
        assertFalse(authenticationService.isAuthenticated());
        Admin admin = mock(Admin.class);
        when(admin.getRole()).thenReturn(UserRole.ADMIN);
        when(admin.getPassword()).thenReturn("pass");
        when(admin.isActive()).thenReturn(true);
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(admin));
        when(userRepository.save(any(Admin.class))).thenReturn(admin);

        authenticationService.loginAdmin("admin", "pass");
        assertTrue(authenticationService.isAuthenticated());
    }
}