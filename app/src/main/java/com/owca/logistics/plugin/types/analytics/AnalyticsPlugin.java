// ✅ PERBAIKAN AnalyticsPlugin.java
package com.owca.logistics.plugin.types.analytics;

import com.owca.logistics.plugin.core.IAdminDashboardPlugin;
import com.owca.logistics.plugin.core.PluginDescriptor;
import com.owca.logistics.service.ServiceFacade;

import javafx.scene.Node;

public class AnalyticsPlugin implements IAdminDashboardPlugin {
    private boolean isActive = false;
    private ServiceFacade serviceFacade;
    private ShipmentAnalyticsService analyticsService;
    private PieChartGenerator chartGenerator;
    
    @Override
    public void initialize(ServiceFacade serviceFacade) {
        this.serviceFacade = serviceFacade;
        this.analyticsService = new ShipmentAnalyticsService();
        this.chartGenerator = new PieChartGenerator(analyticsService);
        System.out.println("Analytics Plugin initialized successfully"); // debugging
    }
    
    @Override
    public void start() {
        if (!isActive) {
            isActive = true;
            analyticsService.startAnalytics();
            System.out.println("Analytics Plugin started - Dashboard widget ready"); // debugging
        }
    }
    
    @Override
    public void stop() {
        if (isActive) {
            isActive = false;
            analyticsService.stopAnalytics();
            System.out.println("⏹Analytics Plugin stopped"); // debugging
        }
    }
    
    @Override
    public PluginDescriptor getDescriptor() {
        return new PluginDescriptor(
            "analytics-plugin",
            "Shipment Analytics Plugin",
            "1.0.0",
            "Advanced analytics plugin with interactive pie charts and shipment statistics for logistics dashboard",
            "OWCA Development Team"
        );
    }
    
    @Override
    public Node getAdminDashboardUI() {
        if (!isActive) {
            start(); // Auto-start plugin jika belum aktif
        }
        return chartGenerator.createAnalyticsDashboardWidget();
    }
    
    // Additional utility methods
    public boolean isActive() {
        return isActive;
    }
    
    public ShipmentAnalyticsService getAnalyticsService() {
        return analyticsService;
    }
    
    public void refreshDashboardData() {
        if (isActive && analyticsService != null) {
            analyticsService.refreshData();
            System.out.println("Analytics dashboard data refreshed"); // debugging
        }
    }
}