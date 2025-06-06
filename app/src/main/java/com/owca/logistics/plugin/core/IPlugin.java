package com.owca.logistics.plugin.core;


import com.owca.logistics.service.ServiceFacade;

/**
 * Interface for all plugins in the system
 */
public interface IPlugin {
    
    /**
     * Initialize the plugin
     */
    void initialize(ServiceFacade serviceFacade);
    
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
    
}
