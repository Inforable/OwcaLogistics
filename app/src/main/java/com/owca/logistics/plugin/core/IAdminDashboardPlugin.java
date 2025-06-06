package com.owca.logistics.plugin.core;

import javafx.scene.Node;

/**
 * Interface khusus untuk plugin yang memiliki UI dashboard admin
 * Extends IPlugin dan menambahkan method untuk dashboard UI
 */
public interface IAdminDashboardPlugin extends IPlugin {
    
    /**
     * Mendapatkan UI component untuk admin dashboard
     * @return Node JavaFX yang akan ditampilkan di dashboard
     */
    Node getAdminDashboardUI();
    
    /**
     * Get judul untuk widget dashboard
     * @return String judul widget
     */
    String getDashboardWidgetTitle();
    
    /**
     * Check apakah plugin mendukung dashboard UI
     * @return true jika plugin memiliki dashboard UI
     */
    default boolean hasDashboardUI() {
        return true;
    }
    
    /**
     * Refresh dashboard UI (optional)
     * Dipanggil ketika dashboard perlu di-refresh
     */
    default void refreshDashboardUI() {
        // Default implementation - do nothing
        // Plugin dapat override method ini jika perlu refresh logic
    }
}