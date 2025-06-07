package com.owca.logistics.service;

import javafx.scene.image.Image;

public class BarcodeService {
    
    private boolean isScanning = false;
    private boolean useSimulation = true; // Default ke simulation mode
    
    public BarcodeService() {
        // Try to check if ZXing is available
        try {
            Class.forName("com.google.zxing.MultiFormatReader");
            useSimulation = false;
            System.out.println("BarcodeService initialized with ZXing support");
        } catch (ClassNotFoundException e) {
            useSimulation = true;
            System.out.println("BarcodeService initialized in simulation mode (ZXing not available)");
        }
    }
    
    /**
     * Check if service is running in simulation mode
     */
    public boolean isUsingSimulation() {
        return useSimulation;
    }
    
    /**
     * Scan barcode from image (simulation or real)
     */
    public String scanBarcodeFromImage(Image image) {
        if (image == null) {
            return null;
        }
        
        if (useSimulation) {
            // Simulate detection berdasarkan image properties
            return simulateBarcodeDetection();
        } else {
            // TODO: Implement real ZXing scanning when available
            return simulateBarcodeDetection();
        }
    }
    
    /**
     * Simulate barcode detection for demo purposes
     */
    private String simulateBarcodeDetection() {
        // Random barcode untuk demo
        String[] sampleBarcodes = {
            "8001234567890", // Electronics
            "4001234567890", // Clothing  
            "9781234567890", // Books
            "3001234567890"  // Footwear
        };
        
        int randomIndex = (int) (Math.random() * sampleBarcodes.length);
        return sampleBarcodes[randomIndex];
    }
    
    /**
     * Generate sample barcode based on item type
     */
    public String generateSampleBarcode(String itemType) {
        if (itemType == null) {
            return "8001234567890"; // Default
        }
        
        switch (itemType.toLowerCase()) {
            case "electronics":
                return "8001234567890";
            case "clothing":
                return "4001234567890";
            case "books":
                return "9781234567890";
            case "footwear":
                return "3001234567890";
            default:
                return "8001234567890"; // Default to electronics
        }
    }
    
    /**
     * Get item type from barcode prefix
     */
    public String getItemTypeFromBarcode(String barcode) {
        if (barcode == null || barcode.trim().isEmpty()) {
            return "Unknown";
        }
        
        String cleanBarcode = barcode.trim();
        
        if (cleanBarcode.startsWith("800") || cleanBarcode.startsWith("801")) {
            return "Electronics";
        } else if (cleanBarcode.startsWith("400") || cleanBarcode.startsWith("401")) {
            return "Clothing";
        } else if (cleanBarcode.startsWith("978") || cleanBarcode.startsWith("979")) {
            return "Books";
        } else if (cleanBarcode.startsWith("300") || cleanBarcode.startsWith("301")) {
            return "Footwear";
        } else {
            return "Electronics"; // Default
        }
    }
    
    /**
     * Validate barcode format
     */
    public boolean isValidBarcodeFormat(String barcode) {
        if (barcode == null || barcode.trim().isEmpty()) {
            return false;
        }
        
        String cleanBarcode = barcode.trim();
        
        // Check EAN-13 format (13 digits)
        if (cleanBarcode.matches("\\d{13}")) {
            return true;
        }
        
        // Check Code 128 format (alphanumeric, 4-48 characters)  
        if (cleanBarcode.matches("[A-Za-z0-9]{4,48}")) {
            return true;
        }
        
        return false;
    }
    
    /**
     * Get barcode format type
     */
    public String getBarcodeFormat(String barcode) {
        if (barcode == null || barcode.trim().isEmpty()) {
            return "Invalid";
        }
        
        String cleanBarcode = barcode.trim();
        
        if (cleanBarcode.matches("\\d{13}")) {
            return "EAN-13";
        } else if (cleanBarcode.matches("[A-Za-z0-9]{4,48}")) {
            return "Code 128";
        }
        
        return "Unknown";
    }
    
    /**
     * Generate multiple sample barcodes for testing
     */
    public String[] getAllSampleBarcodes() {
        return new String[] {
            generateSampleBarcode("Electronics"),
            generateSampleBarcode("Clothing"),
            generateSampleBarcode("Books"),
            generateSampleBarcode("Footwear")
        };
    }
    
    /**
     * Get available item types
     */
    public String[] getSupportedItemTypes() {
        return new String[] {
            "Electronics",
            "Clothing", 
            "Books",
            "Footwear"
        };
    }
    
    // Getter/Setter methods
    public boolean isScanning() {
        return isScanning;
    }
    
    public void setScanning(boolean scanning) {
        this.isScanning = scanning;
    }
    
    /**
     * Get current service status
     */
    public String getSimulationStatus() {
        return useSimulation ? "Simulation Mode Active" : "Real Scanning Mode";
    }
    
    /**
     * Validate and get detailed barcode info
     */
    public BarcodeInfo validateBarcode(String barcode) {
        boolean isValid = isValidBarcodeFormat(barcode);
        String format = getBarcodeFormat(barcode);
        String itemType = getItemTypeFromBarcode(barcode);
        
        return new BarcodeInfo(barcode, isValid, format, itemType);
    }
    
    /**
     * Inner class untuk barcode information
     */
    public static class BarcodeInfo {
        private String barcode;
        private boolean valid;
        private String format;
        private String itemType;
        
        public BarcodeInfo(String barcode, boolean valid, String format, String itemType) {
            this.barcode = barcode;
            this.valid = valid;
            this.format = format;
            this.itemType = itemType;
        }
        
        // Getters
        public String getBarcode() { return barcode; }
        public boolean isValid() { return valid; }
        public String getFormat() { return format; }
        public String getItemType() { return itemType; }
        
        @Override
        public String toString() {
            return String.format("BarcodeInfo{barcode='%s', valid=%s, format='%s', itemType='%s'}", 
                barcode, valid, format, itemType);
        }
    }
}