package com.owca.logistics.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.owca.logistics.datastore.DimensionAdapter;
import com.owca.logistics.enums.ParcelSystemStatus;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlTransient;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

@XmlRootElement
public class Parcel {
    @JsonProperty("ID")
    private String parcelID;
    
    @JsonProperty("dimension")
    @XmlJavaTypeAdapter(DimensionAdapter.class)
    private Dimension dimension;
    
    @JsonProperty("weight")
    private float weight; // gram
    
    @JsonProperty("itemType")
    private String itemType;
    
    @JsonProperty("status")
    private ParcelSystemStatus status;
    
    @JsonProperty("description")
    private String description; // Add this field to match JSON

    // Default constructor for Jackson/JAXB deserialization
    public Parcel() {
    }

    // Konstruktor untuk parcel baru:
    public Parcel(String ID, Dimension dimension, float weight, String itemType) {
        this(ID, dimension, weight, itemType, ParcelSystemStatus.UNREGISTERED);
    }

    public Parcel(String ID, Dimension dimension, float weight, String itemType, ParcelSystemStatus status) {
        this.parcelID = ID;
        this.dimension = dimension;
        this.weight = weight;
        this.itemType = itemType;
        this.status = status;
    }

    // Constructor with description (for JSON compatibility)
    public Parcel(String ID, String description, float weight, String itemType, ParcelSystemStatus status) {
        this.parcelID = ID;
        this.description = description;
        this.weight = weight;
        this.itemType = itemType;
        this.status = status;
    }

    // Getters with @JsonProperty annotations
    @JsonProperty("ID")
    public String getID() {
        return parcelID;
    }

    @JsonProperty("dimension")
    @XmlTransient 
    public Dimension getDimension() {
        return dimension;
    }

    @JsonProperty("weight")
    public float getWeight() {
        return weight;
    }

    @JsonProperty("itemType")
    public String getItemType() {
        return itemType;
    }

    @JsonProperty("status")
    public ParcelSystemStatus getStatus() {
        return status;
    }

    @JsonProperty("description")
    public String getDescription() {
        return description;
    }

    // Setters with @JsonProperty annotations
    @JsonProperty("ID")
    public void setID(String ID) {
        this.parcelID = ID;
    }

    @JsonProperty("dimension")
    public void setDimension(Dimension dimension) {
        this.dimension = dimension;
    }

    @JsonProperty("weight")
    public void setWeight(float weight) {
        this.weight = weight;
    }

    @JsonProperty("itemType")
    public void setItemType(String itemType) {
        this.itemType = itemType;
    }

    @JsonProperty("status")
    public void setStatus(ParcelSystemStatus status) {
        this.status = status;
    }

    @JsonProperty("description")
    public void setDescription(String description) {
        this.description = description;
    }

    // Utility methods
    /**
     * Calculate volume if dimension is available
     */
    public float getVolume() {
        return dimension != null ? dimension.getVolume() : 0.0f;
    }

    /**
     * Get display name for the parcel
     */
    public String getDisplayName() {
        if (description != null && !description.isEmpty()) {
            return description;
        }
        return "Parcel " + parcelID;
    }

    @Override
    public String toString() {
        return String.format("Parcel{ID='%s', description='%s', weight=%.2fg, status=%s}", 
                           parcelID, description, weight, status);
    }
}