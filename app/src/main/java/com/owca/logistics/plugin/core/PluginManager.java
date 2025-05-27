package com.owca.logistics.plugin.core;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Manager for loading and managing plugins
 */
public class PluginManager {
    private final Map<String, IPlugin> loadedPlugins = new HashMap<>();
    private final String pluginsDirectory = "plugins/";
    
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
    
    private void loadPlugin(File jarFile) {
        try {
            URL jarUrl = jarFile.toURI().toURL();
            URLClassLoader classLoader = new URLClassLoader(new URL[]{jarUrl});
            
            // Try to find plugin main class
            // This is a simplified implementation
            // In real implementation, you'd read manifest or configuration
            
            System.out.println("Loaded plugin from: " + jarFile.getName());
        } catch (Exception e) {
            System.err.println("Failed to load plugin: " + jarFile.getName());
            e.printStackTrace();
        }
    }
    
    public void unloadAllPlugins() {
        for (IPlugin plugin : loadedPlugins.values()) {
            try {
                plugin.stop();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        loadedPlugins.clear();
    }
    
    public List<IPlugin> getActivePlugins() {
        return new ArrayList<>(loadedPlugins.values());
    }
}
