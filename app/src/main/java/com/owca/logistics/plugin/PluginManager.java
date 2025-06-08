package com.owca.logistics.plugin;

import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.stream.Collectors;

import com.owca.logistics.model.AppSettings;
import com.owca.logistics.service.ServiceFacade;

public class PluginManager {

    private static volatile PluginManager instance;
    private static ServiceFacade serviceFacade; // Injected once at startup
    private static AppSettings appSettings;


    /** Map of loaded plugins by their name */
    private final Map<String, IPlugin> loadedPlugins = new HashMap<>();

    /** Directory where plugin JARs are located */
    private final String pluginsDirectory = "plugins/";

    private PluginManager(ServiceFacade facade, AppSettings appSettings) {
        this.serviceFacade = facade;
        this.appSettings = appSettings;
    }

    // Singleton accessor
    public static PluginManager getInstance(ServiceFacade facade, AppSettings appSettings) {
        if (instance == null) {
            synchronized (PluginManager.class) {
                if (instance == null) {
                    instance = new PluginManager(facade, appSettings);
                }
            }
        }
        return instance;
    }

    // Overload for getInstance() after inisialisasi pertama
    public static PluginManager getInstance() {
        if (instance == null) {
            throw new IllegalStateException("PluginManager belum diinisialisasi. Panggil getInstance(ServiceFacade) terlebih dahulu.");
        }
        return instance;
    }

    public void loadPlugins() {
        unloadAllPlugins(); // Bersihkan plugin lama sebelum load ulang

        List<String> pluginPaths = appSettings.getActivePluginJarPaths();
        if (pluginPaths == null || pluginPaths.isEmpty()) {
            System.out.println("No active plugins configured in settings.");
            return;
        }

        for (String pluginPath : pluginPaths) {
            File jarFile = new File(pluginPath);
            if (!jarFile.exists() || !jarFile.isFile()) {
                System.err.println("Plugin file not found: " + pluginPath);
                continue;
            }
            loadPlugin(jarFile);
        }
    }

    private void loadPlugin(File jarFile) {
        try {
            URL jarUrl = jarFile.toURI().toURL();
            URLClassLoader classLoader = new URLClassLoader(new URL[]{jarUrl}, this.getClass().getClassLoader());

            // Look for plugin.properties inside the JAR
            InputStream in = classLoader.getResourceAsStream("plugin.properties");
            if (in == null) {
                throw new RuntimeException("plugin.properties not found in " + jarFile.getName());
            }

            // Load the plugin class name from properties
            Properties props = new Properties();
            props.load(in);
            String className = props.getProperty("plugin-class");

            if (className == null) {
                throw new IllegalArgumentException("plugin-class not defined in plugin.properties");
            }

            // Load the class and instantiate it
            Class<?> clazz = classLoader.loadClass(className);
            Object instance = clazz.getDeclaredConstructor().newInstance();

            if (instance instanceof IPlugin) {
                IPlugin plugin = (IPlugin) instance;
                plugin.initialize(serviceFacade);
                plugin.start();
                loadedPlugins.put(plugin.getDescriptor().getId(), plugin);
                System.out.println("✅ Plugin loaded: " + plugin.getDescriptor().getName());
            } else {
                System.err.println("Class does not implement IPlugin: " + className);
            }
        } catch (Exception e) {
            System.err.println("Failed to load plugin: " + jarFile.getName());
            e.printStackTrace();
        }
    }

    public void unloadAllPlugins() {
        for (IPlugin plugin : loadedPlugins.values()) {
            try {
                plugin.stop();
                System.out.println("Plugin stopped: " + plugin.getDescriptor().getName());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        loadedPlugins.clear();
    }

    public List<IPlugin> getActivePlugins() {
        return new ArrayList<>(loadedPlugins.values());
    }

    public List<IAdminDashboardPlugin> getAdminDashboardPlugins() {
        System.out.println("[PLUGIN LOAD] get " + loadedPlugins.size());
        return loadedPlugins.values().stream()
        .filter(p -> p instanceof IAdminDashboardPlugin)
        .map(p -> (IAdminDashboardPlugin) p)
        .collect(Collectors.toList());
    }

    public boolean loadPluginFromPath(String pluginPath) {
    File jarFile = new File(pluginPath);
    if (!jarFile.exists() || !jarFile.isFile()) {
        System.err.println("[PLUGIN ERROR] Invalid plugin file: " + pluginPath);
        return false;
    }

    try {
        loadPlugin(jarFile);
        return true;
    } catch (Exception e) {
        System.err.println("[PLUGIN ERROR] Error loading plugin dynamically: " + e.getMessage());
        e.printStackTrace();
        return false;
    }
}


}