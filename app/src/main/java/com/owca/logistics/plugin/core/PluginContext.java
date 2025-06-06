package com.owca.logistics.plugin.core;
import java.util.HashMap;
import java.util.Map;

/*
 * Context yang diberikan ke plugin saat diinisialisasi.
 * Ini berisi informasi yang diperlukan plugin untuk berfungsi dengan baik
 */
public class PluginContext {
    private final Map<String, Object> properties; // Properti yang dapat diakses oleh plugin
    private Object applicationContext; // Akses ke konteks aplikasi, jika diperlukan

    public PluginContext() {
        this.properties = new HashMap<>();
    }

    public void setProperty(String key, Object value) {
        properties.put(key, value);
    }

    public Object getProperty(String key) {
        return properties.get(key);
    }

    public void setApplicationContext(Object applicationContext) {
        this.applicationContext = applicationContext;
    }

    public Object getApplicationContext() {
        return applicationContext;
    }

    // Cek apakah properti tertentu ada
    public boolean hasProperty(String key) {
        return properties.containsKey(key);
    }

    // Hapus properti tertentu  
    public Map<String, Object> getAllProperties() {
        return new HashMap<>(properties);
    }
}
