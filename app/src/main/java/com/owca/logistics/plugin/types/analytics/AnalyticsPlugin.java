package com.owca.logistics.plugin.types.analytics;

import com.owca.logistics.plugin.core.IAdminDashboardPlugin;
import com.owca.logistics.plugin.core.PluginContext;
import com.owca.logistics.plugin.core.PluginDescriptor;

import javafx.scene.Node;

/**
 * Analytics plugin yang implements IAdminDashboardPlugin
 * Menyediakan analytics dashboard widget untuk admin
 */
public class AnalyticsPlugin implements IAdminDashboardPlugin {
    private boolean isActive = false;
    private PluginContext context;
    private ShipmentAnalyticsService analyticsService;
    private PieChartGenerator chartGenerator;
    
    @Override
    public void initialize(PluginContext context) {
        this.context = context;
        this.analyticsService = new ShipmentAnalyticsService();
        this.chartGenerator = new PieChartGenerator(analyticsService);
        System.out.println("Analytics Plugin initialized successfully");
    }
    
    @Override
    public void start() {
        if (!isActive) {
            isActive = true;
            analyticsService.startAnalytics();
            System.out.println("Analytics Plugin started - Dashboard widget ready");
        }
    }
    
    @Override
    public void stop() {
        if (isActive) {
            isActive = false;
            analyticsService.stopAnalytics();
            System.out.println("⏹Analytics Plugin stopped");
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
    
    /**
     * Check if plugin is active
     * @return true if plugin is running
     */
    public boolean isActive() {
        return isActive;
    }
    
    /**
     * Get analytics service untuk akses dari luar plugin
     */
    public ShipmentAnalyticsService getAnalyticsService() {
        return analyticsService;
    }
    
    /**
     * Refresh dashboard data
     */
    public void refreshDashboardData() {
        if (isActive && analyticsService != null) {
            analyticsService.refreshData();
            System.out.println("Analytics dashboard data refreshed");
        }
    }
}