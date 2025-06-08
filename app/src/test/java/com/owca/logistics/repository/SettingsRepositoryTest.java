package com.owca.logistics.repository;

import com.owca.logistics.datastore.IDataStoreAdapter;
import com.owca.logistics.model.AppSettings;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class SettingsRepositoryTest {
    private SettingsRepository settingsRepository;
    private IDataStoreAdapter<AppSettings> dataStoreAdapter;
    private AppSettings dummySettings;

    @BeforeEach
    void setUp() {
        dataStoreAdapter = mock(IDataStoreAdapter.class);
        dummySettings = new AppSettings();
        when(dataStoreAdapter.load(anyString(), eq(AppSettings.class)))
                .thenReturn(Collections.singletonList(dummySettings));
        settingsRepository = new SettingsRepository("dummy_path.json", dataStoreAdapter);
    }

    @Test
    void testConstructorWithNullPath() {
        assertThrows(IllegalArgumentException.class, () ->
                new SettingsRepository(null, dataStoreAdapter));
    }

    @Test
    void testConstructorWithEmptyPath() {
        assertThrows(IllegalArgumentException.class, () ->
                new SettingsRepository("   ", dataStoreAdapter));
    }

    @Test
    void testConstructorWithNullAdapter() {
        assertThrows(IllegalArgumentException.class, () ->
                new SettingsRepository("dummy_path.json", null));
    }

    @Test
    void testGetSettings_returnsCachedSettings() {
        AppSettings settings = settingsRepository.getSettings();
        assertNotNull(settings);
        assertEquals(dummySettings, settings);
    }

    @Test
    void testSaveSettings_success() {
        AppSettings newSettings = new AppSettings();
        settingsRepository.saveSettings(newSettings);
        verify(dataStoreAdapter).save(Collections.singletonList(newSettings), "dummy_path.json");
        assertEquals(newSettings, settingsRepository.getSettings());
    }

    @Test
    void testSaveSettings_null() {
        assertThrows(IllegalArgumentException.class, () ->
                settingsRepository.saveSettings(null));
    }

    @Test
    void testRefreshSettings_loadsFromAdapter() {
        AppSettings refreshed = new AppSettings();
        when(dataStoreAdapter.load(anyString(), eq(AppSettings.class)))
                .thenReturn(Collections.singletonList(refreshed));
        settingsRepository.refreshSettings();
        assertEquals(refreshed, settingsRepository.getSettings());
    }

    @Test
    void testLoadSettings_returnsDefaultIfAdapterFails() {
        // Simulasikan adapter gagal load
        when(dataStoreAdapter.load(anyString(), eq(AppSettings.class)))
                .thenThrow(new RuntimeException("IO error"));
        SettingsRepository repo = new SettingsRepository("dummy_path.json", dataStoreAdapter);
        assertNotNull(repo.getSettings());
    }
}