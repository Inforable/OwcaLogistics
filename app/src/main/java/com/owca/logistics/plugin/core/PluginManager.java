package com.owca.logistics.plugin.core;

import java.io.File;
import java.io.InputStream;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.*;
import com.owca.logistics.service.ServiceFacade;

/**
 * PluginManager is responsible for discovering, loading, and managing plugins from the 'plugins/' directory.
 * It reads plugin metadata from a 'plugin.properties' file inside each JAR,
 * instantiates classes implementing IPlugin, and manages their lifecycle.
 *
 * Expected structure inside each plugin JAR:
 * - plugin.properties with key: plugin-class=com.example.MyPlugin
 * - Compiled plugin class that implements IPlugin
 */
public class PluginManager {

    /** Map of loaded plugins by their name */
    private final Map<String, IPlugin> loadedPlugins = new HashMap<>();

    /** Directory where plugin JARs are located */
    private final String pluginsDirectory = "plugins/";

    private final ServiceFacade serviceFacade;

    
    public PluginManager(ServiceFacade serviceFacade) {
        this.serviceFacade = serviceFacade;
    }

    /**
     * Load all plugin JARs in the plugin directory and initialize them.
     */
    public void loadPlugins() {
        File pluginDir = new File(pluginsDirectory);
        if (!pluginDir.exists() || !pluginDir.isDirectory()) {
            System.out.println("Plugins directory not found: " + pluginsDirectory);
            return;
        }

        File[] jarFiles = pluginDir.listFiles((dir, name) -> name.endsWith(".jar"));
        if (jarFiles != null) {
            for (File jarFile : jarFiles) {
                loadPlugin(jarFile);
            }
        }
    }

    /**
     * Loads a single plugin from the specified JAR file.
     *
     * @param jarFile the plugin JAR file
     */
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

            if (instance instanceof IPlugin plugin) {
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

    /**
     * Unloads all currently loaded plugins by calling their stop() method and clearing the registry.
     */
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

    /**
     * Returns a list of currently loaded and active plugins.
     *
     * @return list of active IPlugin instances
     */
    public List<IPlugin> getActivePlugins() {
        return new ArrayList<>(loadedPlugins.values());
    }
}
