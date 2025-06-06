package com.owca.logistics.controller;

import com.owca.logistics.model.Shipment;

public interface NavigationController {
    void showShipmentDetails(Shipment shipment);
    void showShipmentManagement();
    void showNewShipment();
    void showEditShipment(Shipment shipment);
}