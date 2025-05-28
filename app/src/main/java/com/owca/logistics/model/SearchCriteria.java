package com.owca.logistics.model;

import com.owca.logistics.enums.ShipmentStatus;
import com.owca.logistics.enums.ShipmentType;

import jakarta.xml.bind.annotation.XmlRootElement;
/**
 * Class to hold search criteria for filtering shipments.
 * Based on specification: text search (ID, destination, other notes), type filter, and status filter.
 */
@XmlRootElement
public class SearchCriteria {
    private String keyword;          // Untuk pencarian teks berdasarkan ID, alamat tujuan, atau catatan lain
    private ShipmentType type;       // Untuk filter tipe: All, Domestik, Internasional. Null berarti "All"
    private ShipmentStatus status;   // Untuk filter status. Null berarti "All"

    /**
     * Constructor to create a SearchCriteria object.
     *
     * @param keyword The text keyword to search for (can be null or empty if not used).
     * @param type    The ShipmentType to filter by (can be null for all types).
     * @param status  The ShipmentStatus to filter by (can be null for all statuses).
     */
    public SearchCriteria(String keyword, ShipmentType type, ShipmentStatus status) {
        this.keyword = keyword;
        this.type = type;
        this.status = status;
    }

    /**
     * Default constructor creating criteria that matches all shipments.
     */
    public SearchCriteria() {
        this(null, null, null);
    }

    // Getters
    public String getKeyword() {
        return keyword;
    }

    public ShipmentType getType() {
        return type;
    }

    public ShipmentStatus getStatus() {
        return status;
    }

    // Setters (opsional, jika ingin memodifikasi kriteria setelah objek dibuat)
    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public void setType(ShipmentType type) {
        this.type = type;
    }

    public void setStatus(ShipmentStatus status) {
        this.status = status;
    }

    // --- Helper methods untuk pengecekan kriteria ---
    public boolean hasKeyword() {
        return keyword != null && !keyword.trim().isEmpty();
    }

    public boolean hasTypeFilter() {
        return type != null;
    }

    public boolean hasStatusFilter() {
        return status != null;
    }
}