package com.owca.logistics.service;

import javafx.scene.image.Image;

public class BarcodeService {
    
    private boolean isScanning = false;
    private boolean useSimulation = true;
    
    public BarcodeService() {
        System.out.println("BarcodeService initialized - EAN-13 format only");
        useSimulation = true;
    }
    
    public boolean isUsingSimulation() {
        return useSimulation;
    }
    
    public String scanBarcodeFromImage(Image image) {
        if (image == null) {
            return null;
        }
        
        if (useSimulation) {
            return simulateBarcodeDetection();
        }
        
        return null;
    }
    
    private String simulateBarcodeDetection() {
        String[] sampleBarcodes = {
            "8001234567890",
            "4001234567890", 
            "9781234567890",
            "3001234567890",
            "2001234567890",
            "1001234567890"
        };
        
        int randomIndex = (int) (Math.random() * sampleBarcodes.length);
        return sampleBarcodes[randomIndex];
    }
    
    public String generateSampleBarcode(String itemType) {
        if (itemType == null) {
            return "8001234567890";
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
            case "food":
                return "2001234567890";
            case "health & beauty":
                return "1001234567890";
            default:
                return "8001234567890";
        }
    }
    
    // Method untuk type detection dari EAN-13 barcode
    public String getItemTypeFromBarcode(String barcode) {
        if (!isValidEAN13(barcode)) {
            return "Unknown";
        }
        
        String prefix = barcode.substring(0, 3);
        
        switch (prefix) {
            case "800":
            case "801":
                return "Electronics";
            case "400":
            case "401":
                return "Clothing";
            case "978":
            case "979":
                return "Books";
            case "300":
            case "301":
                return "Footwear";
            case "200":
            case "201":
                return "Food";
            case "100":
            case "101":
                return "Health & Beauty";
            default:
                return "Electronics"; // Default fallback
        }
    }
    
    // Validasi EAN-13 format (13 digit)
    public boolean isValidEAN13(String barcode) {
        if (barcode == null || barcode.trim().isEmpty()) {
            return false;
        }
        
        String cleanBarcode = barcode.trim();
        
        // Harus 13 digit angka
        if (!cleanBarcode.matches("\\d{13}")) {
            return false;
        }
        
        // Optional: Bisa ditambah checksum validation
        return true;
    }
    
    // Validasi dengan checksum EAN-13 (optional, lebih strict)
    public boolean isValidEAN13WithChecksum(String barcode) {
        if (!isValidEAN13(barcode)) {
            return false;
        }
        
        try {
            int sum = 0;
            for (int i = 0; i < 12; i++) {
                int digit = Character.getNumericValue(barcode.charAt(i));
                sum += (i % 2 == 0) ? digit : digit * 3;
            }
            
            int checkDigit = (10 - (sum % 10)) % 10;
            int lastDigit = Character.getNumericValue(barcode.charAt(12));
            
            return checkDigit == lastDigit;
        } catch (Exception e) {
            return false;
        }
    }
    
    public String[] getAllSampleBarcodes() {
        return new String[] {
            "8001234567890", // Electronics
            "4001234567890", // Clothing
            "9781234567890", // Books
            "3001234567890", // Footwear
            "2001234567890", // Food
            "1001234567890"  // Health & Beauty
        };
    }
    
    public String[] getSupportedItemTypes() {
        return new String[] {
            "Electronics",
            "Clothing", 
            "Books",
            "Footwear",
            "Food",
            "Health & Beauty"
        };
    }
    
    public BarcodeInfo validateBarcode(String barcode) {
        boolean isValid = isValidEAN13(barcode);
        String itemType = getItemTypeFromBarcode(barcode);
        
        return new BarcodeInfo(barcode, isValid, "EAN-13", itemType);
    }
    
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