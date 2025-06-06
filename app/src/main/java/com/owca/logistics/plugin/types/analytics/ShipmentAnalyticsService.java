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
    
    @SuppressWarnings("deprecation")
    private void loadShipmentData() {
        try {
            File shipmentsFile = new File("data/shipments.json");
            if (shipmentsFile.exists()) {
                JsonNode rootNode = objectMapper.readTree(shipmentsFile);
                
                // Reset stats
                initializeStats();
                
                if (rootNode.isArray()) {
                    for (JsonNode shipment : rootNode) {
                        String status = shipment.get("status").asText("PENDING");
                        
                        // Map status dari JSON ke stats categories
                        switch (status) {
                            case "SHIPMENT_ARRIVED" -> shipmentStats.merge("DELIVERED", 1, Integer::sum);
                            case "SHIPMENT_SHIPPED", "SHIPMENT_PROCESSING" -> shipmentStats.merge("IN_TRANSIT", 1, Integer::sum);
                            case "SHIPMENT_PENDING", "SHIPMENT_AWAITING_COURIER" -> shipmentStats.merge("PENDING", 1, Integer::sum);
                            default -> shipmentStats.merge("FAILED", 1, Integer::sum);
                        }
                    }
                }
                System.out.println("Loaded shipment data from file");
            } else {
                // Set default
                setDefaultData();
                System.out.println("Using demo data for analytics");
            }
        } catch (IOException e) {
            System.err.println("Error loading shipment data: " + e.getMessage());
            setDefaultData(); // default data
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