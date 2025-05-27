package com.owca.logistics.enums;

/**
 * Enumeration for shipment status
 */
public enum ShipmentStatus {
    PENDING("Pending"),
    IN_TRANSIT("In Transit"),
    DELIVERED("Delivered"),
    CANCELLED("Cancelled"),
    RETURNED("Returned");

    private final String displayName;

    ShipmentStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
