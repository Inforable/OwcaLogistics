package com.owca.logistics.model;

import java.time.LocalDateTime;

import com.owca.logistics.enums.ShipmentStatus;

import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement
public class ShipmentLog {
    private LocalDateTime timestamp;
    private ShipmentStatus status;
    private String message;

    /**
     * Constructor for creating a new ShipmentLog entry.
     *
     * @param timestamp The exact time this log entry was created.
     * @param status    The shipment status at the time of this log entry.
     * @param message   An optional descriptive message for this log entry.
     */
    public ShipmentLog(LocalDateTime timestamp, ShipmentStatus status, String message) {
        this.timestamp = timestamp;
        this.status = status;
        this.message = message;
    }

    /**
     * Constructor for creating a new ShipmentLog entry without a message.
     * The timestamp will be set to the current time.
     *
     * @param status The shipment status.
     */
    public ShipmentLog(ShipmentStatus status) {
        this.timestamp = LocalDateTime.now();
        this.status = status;
        this.message = ""; // Default to empty string if no message
    }

    /**
     * Constructor for creating a new ShipmentLog entry with a message.
     * The timestamp will be set to the current time.
     *
     * @param status  The shipment status.
     * @param message An optional descriptive message.
     */
    public ShipmentLog(ShipmentStatus status, String message) {
        this.timestamp = LocalDateTime.now();
        this.status = status;
        this.message = message;
    }

    // Getters
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public ShipmentStatus getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }

    // Setters
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public void setStatus(ShipmentStatus status) {
        this.status = status;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    // Optional: Override toString() for easy debugging or simple display
    @Override
    public String toString() {
        return String.format("%s - %s - %s",
                timestamp.toString(),
                status.getDisplayName(),
                (message != null && !message.isEmpty()) ? message : "Status Updated");
    }
}