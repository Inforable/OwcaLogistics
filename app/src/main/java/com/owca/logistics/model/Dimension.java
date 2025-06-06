package com.owca.logistics.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "dimension")
public class Dimension {
    @JsonProperty("p")
    private final float p; // length
    
    @JsonProperty("l")
    private final float l; // width
    
    @JsonProperty("t")
    private final float t; // height
    
    @JsonProperty("unit")
    private final String unit;

    // Default constructor for Jackson/JAXB deserialization
    public Dimension() {
        this.p = 0.0f;
        this.l = 0.0f;
        this.t = 0.0f;
        this.unit = "cm";
    }

    public Dimension(float p, float l, float t, String unit) {
        this.p = p;
        this.l = l;
        this.t = t;
        this.unit = unit;
    }

    public Dimension(float p, float l, float t) {
        this(p, l, t, "cm");
    }

    // Getters with @JsonProperty annotations
    @JsonProperty("p")
    public float getP() {
        return p;
    }

    @JsonProperty("l")
    public float getL() {
        return l;
    }

    @JsonProperty("t")
    public float getT() {
        return t;
    }

    @JsonProperty("unit")
    public String getUnit() {
        return unit;
    }

    // Add the missing getVolume() method
    public float getVolume() {
        return p * l * t;
    }

    /**
     * Get volume in cubic centimeters (normalized)
     */
    public float getVolumeInCm3() {
        switch (unit.toLowerCase()) {
            case "mm":
                return getVolume() / 1000.0f; // mm³ to cm³
            case "m":
                return getVolume() * 1000000.0f; // m³ to cm³
            case "cm":
            default:
                return getVolume(); // already in cm³
        }
    }

    /**
     * Check if dimension is valid (all values > 0)
     */
    public boolean isValid() {
        return p > 0 && l > 0 && t > 0 && unit != null && !unit.isEmpty();
    }

    @Override
    public String toString() {
        return String.format("%.1f×%.1f×%.1f %s (%.2f %s³)", 
                           p, l, t, unit, getVolume(), unit);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        Dimension dimension = (Dimension) obj;
        return Float.compare(dimension.p, p) == 0 &&
               Float.compare(dimension.l, l) == 0 &&
               Float.compare(dimension.t, t) == 0 &&
               unit.equals(dimension.unit);
    }

    @Override
    public int hashCode() {
        int result = Float.hashCode(p);
        result = 31 * result + Float.hashCode(l);
        result = 31 * result + Float.hashCode(t);
        result = 31 * result + unit.hashCode();
        return result;
    }
}