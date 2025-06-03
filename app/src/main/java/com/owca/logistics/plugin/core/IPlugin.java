package com.owca.logistics.plugin.core;

/**
 * Interface for all plugins in the system
 */
public interface IPlugin {
    
    /**
     * Initialize the plugin
     */
    void initialize(PluginContext context);
    
    /**
     * Start the plugin
     */
    void start();
    
    /**
     * Stop the plugin
     */
    void stop();
    
    /**
     * Get plugin descriptor
     */
    PluginDescriptor getDescriptor();
    
    /**
     * Check if plugin is active
     */
    boolean isActive();
}
