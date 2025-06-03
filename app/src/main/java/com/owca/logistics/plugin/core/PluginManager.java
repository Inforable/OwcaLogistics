package com.owca.logistics.plugin.core;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.*;

/**
 * PluginManager bertanggung jawab untuk memuat, menginisialisasi,
 * dan mengelola siklus hidup plugin dalam aplikasi LMS.
 *
 * Plugin dimuat dari direktori `plugins/` dan harus berupa file .jar
 * yang memiliki file konfigurasi `plugin.properties` di dalamnya.
 */
public class PluginManager {

    /** Folder tempat menyimpan file plugin .jar */
    private final String pluginsDirectory = "plugins/";

    /** Daftar plugin yang berhasil dimuat, key-nya adalah nama plugin */
    private final Map<String, IPlugin> loadedPlugins = new HashMap<>();

    /** Konteks yang diberikan ke semua plugin yang dimuat */
    private final PluginContext context;

    /**
     * Konstruktor PluginManager.
     *
     * @param context konteks utama yang akan diberikan ke setiap plugin saat inisialisasi
     */
    public PluginManager(PluginContext context) {
        this.context = context;
    }

    /**
     * Melakukan pemuatan semua plugin dari folder plugin.
     * File JAR harus berisi file plugin.properties dengan key: main-class
     */
    public void loadPlugins() {
        File dir = new File(pluginsDirectory);
        if (!dir.exists() || !dir.isDirectory()) {
            System.out.println("[PluginManager] Folder plugin tidak ditemukan: " + pluginsDirectory);
            return;
        }

        File[] jarFiles = dir.listFiles((file, name) -> name.toLowerCase().endsWith(".jar"));
        if (jarFiles == null || jarFiles.length == 0) {
            System.out.println("[PluginManager] Tidak ada plugin yang ditemukan di direktori.");
            return;
        }

        for (File jarFile : jarFiles) {
            loadPluginFromJar(jarFile);
        }
    }

    /**
     * Memuat satu plugin dari file .jar.
     *
     * @param jarFile file plugin .jar yang akan dimuat
     */
    private void loadPluginFromJar(File jarFile) {
        try {
            URL jarUrl = jarFile.toURI().toURL();
            URLClassLoader classLoader = new URLClassLoader(new URL[]{jarUrl}, this.getClass().getClassLoader());

            // Membaca file plugin.properties di dalam jar
            Properties props = new Properties();
            try (InputStream is = classLoader.getResourceAsStream("plugin.properties")) {
                if (is == null) {
                    System.err.println("[PluginManager] plugin.properties tidak ditemukan dalam: " + jarFile.getName());
                    return;
                }
                props.load(is);
            }

            String mainClassName = props.getProperty("main-class");
            if (mainClassName == null) {
                System.err.println("[PluginManager] 'main-class' tidak didefinisikan dalam plugin.properties pada " + jarFile.getName());
                return;
            }

            Class<?> clazz = classLoader.loadClass(mainClassName);
            Object instance = clazz.getDeclaredConstructor().newInstance();

            if (!(instance instanceof IPlugin plugin)) {
                System.err.println("[PluginManager] " + mainClassName + " bukan turunan dari IPlugin.");
                return;
            }

            // Inisialisasi dan jalankan plugin
            plugin.initialize(context);
            plugin.start();

            PluginDescriptor descriptor = plugin.getDescriptor();
            loadedPlugins.put(descriptor.getName(), plugin);

            System.out.println("[PluginManager] Plugin dimuat: " + descriptor);
        } catch (Exception e) {
            System.err.println("[PluginManager] Gagal memuat plugin dari: " + jarFile.getName());
            e.printStackTrace();
        }
    }

    /**
     * Menghentikan dan menghapus semua plugin dari memori.
     * Harus dipanggil saat aplikasi ditutup.
     */
    public void unloadAllPlugins() {
        for (IPlugin plugin : loadedPlugins.values()) {
            try {
                plugin.stop();
            } catch (Exception e) {
                System.err.println("[PluginManager] Gagal menghentikan plugin: " + plugin.getDescriptor().getName());
                e.printStackTrace();
            }
        }
        loadedPlugins.clear();
    }

    /**
     * Mengembalikan semua plugin aktif yang sedang berjalan.
     *
     * @return daftar plugin aktif
     */
    public List<IPlugin> getActivePlugins() {
        return new ArrayList<>(loadedPlugins.values());
    }

    /**
     * Mencari plugin berdasarkan nama.
     *
     * @param name nama plugin
     * @return plugin yang dimaksud, atau null jika tidak ditemukan
     */
    public IPlugin getPluginByName(String name) {
        return loadedPlugins.get(name);
    }
}
