package com.owca.logistics.service;

import com.owca.logistics.enums.DataStoreFormat;
import com.owca.logistics.enums.UserRole;
import com.owca.logistics.exception.OperationNotAllowedException;
import com.owca.logistics.model.AppSettings;
import com.owca.logistics.repository.ISettingsRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class SettingsServiceTest {
    private SettingsService settingsService;
    private ISettingsRepository settingsRepository;
    private IAuthenticationService authenticationService;

    @BeforeEach
    void setUp() {
        settingsRepository = mock(ISettingsRepository.class);
        authenticationService = mock(IAuthenticationService.class);
        when(settingsRepository.getSettings()).thenReturn(new AppSettings());
        // Reset singleton instance for test isolation
        var instanceField = SettingsService.class.getDeclaredFields()[0];
        instanceField.setAccessible(true);
        try { instanceField.set(null, null); } catch (Exception ignored) {}
        settingsService = SettingsService.getInstance(settingsRepository, authenticationService);
    }

    @Test
    void testGetAppSettings() {
        assertNotNull(settingsService.getAppSettings());
    }

    @Test
    void testSaveAppSettings_asAdmin() {
        when(authenticationService.isAuthenticated()).thenReturn(true);
        when(authenticationService.getCurrentUserRole()).thenReturn(UserRole.ADMIN);
        AppSettings newSettings = new AppSettings();
        assertDoesNotThrow(() -> settingsService.saveAppSettings(newSettings));
        verify(settingsRepository).saveSettings(newSettings);
    }

    @Test
    void testSaveAppSettings_notAdmin() {
        when(authenticationService.isAuthenticated()).thenReturn(true);
        when(authenticationService.getCurrentUserRole()).thenReturn(UserRole.COURIER);
        AppSettings newSettings = new AppSettings();
        assertThrows(OperationNotAllowedException.class, () -> settingsService.saveAppSettings(newSettings));
    }

    @Test
    void testUpdateDataStorePath_asAdmin() {
        when(authenticationService.isAuthenticated()).thenReturn(true);
        when(authenticationService.getCurrentUserRole()).thenReturn(UserRole.ADMIN);
        assertDoesNotThrow(() -> settingsService.updateDataStorePath("/new/path"));
        verify(settingsRepository).saveSettings(any(AppSettings.class));
    }

    @Test
    void testUpdateDataStorePath_invalidPath() {
        when(authenticationService.isAuthenticated()).thenReturn(true);
        when(authenticationService.getCurrentUserRole()).thenReturn(UserRole.ADMIN);
        assertThrows(IllegalArgumentException.class, () -> settingsService.updateDataStorePath(""));
    }

    @Test
    void testUpdateDataStorePath_notAdmin() {
        when(authenticationService.isAuthenticated()).thenReturn(true);
        when(authenticationService.getCurrentUserRole()).thenReturn(UserRole.COURIER);
        assertThrows(OperationNotAllowedException.class, () -> settingsService.updateDataStorePath("/new/path"));
    }

    @Test
    void testUpdateDataStoreFormat_asAdmin() {
        when(authenticationService.isAuthenticated()).thenReturn(true);
        when(authenticationService.getCurrentUserRole()).thenReturn(UserRole.ADMIN);
        assertDoesNotThrow(() -> settingsService.updateDataStoreFormat(DataStoreFormat.JSON));
        verify(settingsRepository).saveSettings(any(AppSettings.class));
    }

    @Test
    void testUpdateDataStoreFormat_null() {
        when(authenticationService.isAuthenticated()).thenReturn(true);
        when(authenticationService.getCurrentUserRole()).thenReturn(UserRole.ADMIN);
        assertThrows(IllegalArgumentException.class, () -> settingsService.updateDataStoreFormat(null));
    }

    @Test
    void testAddActivePluginPath_asAdmin() {
        when(authenticationService.isAuthenticated()).thenReturn(true);
        when(authenticationService.getCurrentUserRole()).thenReturn(UserRole.ADMIN);
        assertDoesNotThrow(() -> settingsService.addActivePluginPath("/plugin.jar"));
        verify(settingsRepository).saveSettings(any(AppSettings.class));
    }

    @Test
    void testAddActivePluginPath_invalid() {
        when(authenticationService.isAuthenticated()).thenReturn(true);
        when(authenticationService.getCurrentUserRole()).thenReturn(UserRole.ADMIN);
        assertThrows(IllegalArgumentException.class, () -> settingsService.addActivePluginPath(""));
    }

    @Test
    void testAddActivePluginPath_notAdmin() {
        when(authenticationService.isAuthenticated()).thenReturn(true);
        when(authenticationService.getCurrentUserRole()).thenReturn(UserRole.COURIER);
        assertThrows(OperationNotAllowedException.class, () -> settingsService.addActivePluginPath("/plugin.jar"));
    }

    @Test
    void testRemoveActivePluginPath_asAdmin() {
        when(authenticationService.isAuthenticated()).thenReturn(true);
        when(authenticationService.getCurrentUserRole()).thenReturn(UserRole.ADMIN);
        assertDoesNotThrow(() -> settingsService.removeActivePluginPath("/plugin.jar"));
        verify(settingsRepository).saveSettings(any(AppSettings.class));
    }

    @Test
    void testRemoveActivePluginPath_invalid() {
        when(authenticationService.isAuthenticated()).thenReturn(true);
        when(authenticationService.getCurrentUserRole()).thenReturn(UserRole.ADMIN);
        assertThrows(IllegalArgumentException.class, () -> settingsService.removeActivePluginPath(""));
    }

    @Test
    void testRemoveActivePluginPath_notAdmin() {
        when(authenticationService.isAuthenticated()).thenReturn(true);
        when(authenticationService.getCurrentUserRole()).thenReturn(UserRole.COURIER);
        assertThrows(OperationNotAllowedException.class, () -> settingsService.removeActivePluginPath("/plugin.jar"));
    }
}