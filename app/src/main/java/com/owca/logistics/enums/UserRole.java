package com.owca.logistics.enums;

/**
 * Enumeration for user roles in the system
 */
public enum UserRole {
    ADMIN("Administrator"),
    COURIER("Courier");

    private final String displayName;

    UserRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
