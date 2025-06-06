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
    public Node getAdminDashboardUI();
}