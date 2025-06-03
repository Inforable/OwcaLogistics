package com.owca.logistics.model;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.owca.logistics.enums.ShipmentStatus;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement
public class ShipmentLog {
    @JsonProperty("timestamp")
    private LocalDateTime timestamp;
    
    @JsonProperty("status")
    private ShipmentStatus status;
    
    @JsonProperty("message")
    private String message;

    // ✅ Default constructor for Jackson/JAXB deserialization
    public ShipmentLog() {
    }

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

    // ✅ Getters with @JsonProperty annotations
    @JsonProperty("timestamp")
    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @JsonProperty("status")
    public ShipmentStatus getStatus() {
        return status;
    }

    @JsonProperty("message")
    public String getMessage() {
        return message;
    }

    // ✅ Setters with @JsonProperty annotations
    @JsonProperty("timestamp")
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    @JsonProperty("status")
    public void setStatus(ShipmentStatus status) {
        this.status = status;
    }

    @JsonProperty("message")
    public void setMessage(String message) {
        this.message = message;
    }

    // Optional: Override toString() for easy debugging or simple display
    @Override
    public String toString() {
        return String.format("%s - %s - %s",
                timestamp != null ? timestamp.toString() : "No timestamp",
                status != null ? status.toString() : "No status",
                (message != null && !message.isEmpty()) ? message : "Status Updated");
    }
}