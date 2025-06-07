package com.owca.logistics.plugin.types.analytics;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Service untuk analytics data pengiriman
 */
public class ShipmentAnalyticsService {
    private boolean isRunning = false;
    private Map<String, Integer> shipmentStats;
    private ObjectMapper objectMapper;
    
    public ShipmentAnalyticsService() {
        this.shipmentStats = new HashMap<>();
        this.objectMapper = new ObjectMapper();
        initializeStats();
    }
    
    public void startAnalytics() {
        isRunning = true;
        loadShipmentData();
        System.out.println("Shipment Analytics Service started");
    }
    
    public void stopAnalytics() {
        isRunning = false;
        System.out.println("Shipment Analytics Service stopped");
    }
    
    private void initializeStats() {
        shipmentStats.put("DELIVERED", 0);
        shipmentStats.put("PENDING", 0);
        shipmentStats.put("IN_TRANSIT", 0);
        shipmentStats.put("FAILED", 0);
    }
    
    private void loadShipmentData() {
        try {
            File shipmentsFile = new File("data/shipments.json");
            if (shipmentsFile.exists()) {
                JsonNode rootNode = objectMapper.readTree(shipmentsFile);
                
                // Reset stats
                initializeStats();
                
                // Process shipment data
                if (rootNode.isArray()) {
                    for (JsonNode shipmentNode : rootNode) {
                        String status = shipmentNode.path("status").asText();
                        updateStatsFromStatus(status);
                    }
                } else if (rootNode.has("shipments")) {
                    JsonNode shipmentsArray = rootNode.get("shipments");
                    for (JsonNode shipmentNode : shipmentsArray) {
                        String status = shipmentNode.path("status").asText();
                        updateStatsFromStatus(status);
                    }
                }
            } else {
                System.out.println("Shipments file not found, using default data");
                setDefaultData();
            }
        } catch (IOException e) {
            System.err.println("Error loading shipment data: " + e.getMessage());
            setDefaultData(); // default data
        }
    }
    
    private void updateStatsFromStatus(String status) {
        switch (status.toUpperCase()) {
            case "DELIVERED", "SHIPMENT_ARRIVED", "COMPLETED" -> 
                shipmentStats.merge("DELIVERED", 1, Integer::sum);
            case "IN_TRANSIT", "SHIPPING", "ON_DELIVERY" -> 
                shipmentStats.merge("IN_TRANSIT", 1, Integer::sum);
            case "PENDING", "PROCESSING", "AWAITING" -> 
                shipmentStats.merge("PENDING", 1, Integer::sum);
            case "FAILED", "CANCELLED", "ERROR" -> 
                shipmentStats.merge("FAILED", 1, Integer::sum);
            default -> {
                // Unknown status, default to pending
                shipmentStats.merge("PENDING", 1, Integer::sum);
            }
        }
    }
    
    private void setDefaultData() {
        shipmentStats.put("DELIVERED", 45);
        shipmentStats.put("PENDING", 12);
        shipmentStats.put("IN_TRANSIT", 18);
        shipmentStats.put("FAILED", 5);
    }
    
    public Map<String, Integer> getShipmentStatusStats() {
        return new HashMap<>(shipmentStats);
    }
    
    public int getTotalShipments() {
        return shipmentStats.values().stream().mapToInt(Integer::intValue).sum();
    }
    
    public double getSuccessRate() {
        int total = getTotalShipments();
        if (total == 0) return 0.0;
        return (double) shipmentStats.get("DELIVERED") / total * 100;
    }
    
    public void refreshData() {
        if (isRunning) {
            loadShipmentData();
            System.out.println("Analytics data refreshed");
        }
    }
    
    public boolean isRunning() {
        return isRunning;
    }
}