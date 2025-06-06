package com.owca.logistics.plugin.types.analytics;

import java.util.Map;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * Generator untuk membuat pie chart analytics menggunakan JavaFX native
 */
public class PieChartGenerator {
    private ShipmentAnalyticsService analyticsService;

    public PieChartGenerator(ShipmentAnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    /**
     * Membuat widget dashboard analytics dengan pie chart
     */
    public Node createAnalyticsDashboardWidget() {
        VBox mainContainer = new VBox(15);
        mainContainer.setStyle("-fx-padding: 20; -fx-border-color: #e0e0e0; " +
                              "-fx-border-radius: 10; -fx-background-color: #fafafa; " +
                              "-fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 5, 0, 0, 2);");
        mainContainer.setPrefWidth(480);
        mainContainer.setPrefHeight(450);
        mainContainer.setAlignment(Pos.TOP_CENTER);
        
        // Header
        Label titleLabel = createTitleLabel();
        
        // Statistics summary
        HBox statsContainer = createStatsContainer();
        
        // Pie chart
        Node pieChartNode = createJavaFXPieChart();
        
        // Refresh info
        Label refreshInfo = createRefreshInfoLabel();
        
        mainContainer.getChildren().addAll(titleLabel, statsContainer, pieChartNode, refreshInfo);
        VBox.setVgrow(pieChartNode, Priority.ALWAYS);
        
        return mainContainer;
    }

    private Label createTitleLabel() {
        Label titleLabel = new Label("Shipment Analytics Dashboard");
        titleLabel.setFont(javafx.scene.text.Font.font("System", FontWeight.BOLD, 18));
        titleLabel.setStyle("-fx-text-fill: #2c3e50;");
        titleLabel.setAlignment(Pos.CENTER);
        return titleLabel;
    }

    private HBox createStatsContainer() {
        HBox statsContainer = new HBox(15);
        statsContainer.setStyle("-fx-padding: 15; -fx-background-color: white; " +
                               "-fx-background-radius: 8; -fx-border-color: #ddd; " +
                               "-fx-border-radius: 8; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.05), 3, 0, 0, 1);");
        statsContainer.setAlignment(Pos.CENTER);
        
        Map<String, Integer> stats = analyticsService.getShipmentStatusStats();
        int total = analyticsService.getTotalShipments();
        double successRate = analyticsService.getSuccessRate();

        // Total shipments
        VBox totalBox = createStatBox("Total", String.valueOf(total), "#3498db");
        
        // Success rate
        VBox successBox = createStatBox("Success Rate", String.format("%.1f%%", successRate), "#27ae60");
        
        // Delivered count
        VBox deliveredBox = createStatBox("Delivered", String.valueOf(stats.get("DELIVERED")), "#2ecc71");
        
        // Pending count
        VBox pendingBox = createStatBox("Pending", String.valueOf(stats.get("PENDING")), "#f39c12");
        
        statsContainer.getChildren().addAll(totalBox, successBox, deliveredBox, pendingBox);
        return statsContainer;
    }

    private VBox createStatBox(String label, String value, String color) {
        VBox box = new VBox(5);
        box.setAlignment(Pos.CENTER);
        box.setStyle("-fx-alignment: center;");
        
        Label valueLabel = new Label(value);
        valueLabel.setFont(javafx.scene.text.Font.font("System", FontWeight.BOLD, 20));
        valueLabel.setStyle("-fx-text-fill: " + color + ";");
        
        Label labelText = new Label(label);
        labelText.setFont(javafx.scene.text.Font.font("System", FontWeight.NORMAL, 11));
        labelText.setStyle("-fx-text-fill: #7f8c8d;");
        
        box.getChildren().addAll(valueLabel, labelText);
        return box;
    }

    // ✅ GANTI METHOD INI - Pure JavaFX PieChart
    private Node createJavaFXPieChart() {
        Map<String, Integer> stats = analyticsService.getShipmentStatusStats();
        
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
        
        // Add data dengan emoji untuk visual yang menarik
        if (stats.get("DELIVERED") > 0) {
            pieChartData.add(new PieChart.Data("Delivered (" + stats.get("DELIVERED") + ")", stats.get("DELIVERED")));
        }
        if (stats.get("IN_TRANSIT") > 0) {
            pieChartData.add(new PieChart.Data("In Transit (" + stats.get("IN_TRANSIT") + ")", stats.get("IN_TRANSIT")));
        }
        if (stats.get("PENDING") > 0) {
            pieChartData.add(new PieChart.Data("Pending (" + stats.get("PENDING") + ")", stats.get("PENDING")));
        }
        if (stats.get("FAILED") > 0) {
            pieChartData.add(new PieChart.Data("Failed (" + stats.get("FAILED") + ")", stats.get("FAILED")));
        }
        
        PieChart pieChart = new PieChart(pieChartData);
        pieChart.setTitle("Shipment Status Distribution");
        pieChart.setPrefSize(350, 250);
        pieChart.setLegendVisible(true);
        pieChart.setLabelsVisible(true);
        pieChart.setStartAngle(90);
        
        // Styling untuk pie chart
        pieChart.setStyle("-fx-background-color: transparent;");
        
        // Custom CSS untuk colors (akan diterapkan via CSS)
        pieChart.applyCss();
        
        // Apply custom colors untuk setiap slice
        applyPieChartColors(pieChart);
        
        return pieChart;
    }
    
    private void applyPieChartColors(PieChart chart) {
        // Apply colors untuk setiap slice
        int colorIndex = 0;
        String[] colors = {
            "#2ecc71",  // Green untuk Delivered
            "#3498db",  // Blue untuk In Transit  
            "#f39c12",  // Orange untuk Pending
            "#e74c3c"   // Red untuk Failed
        };
        
        for (PieChart.Data data : chart.getData()) {
            if (colorIndex < colors.length) {
                data.getNode().setStyle("-fx-pie-color: " + colors[colorIndex] + ";");
                colorIndex++;
            }
        }
    }

    private Label createRefreshInfoLabel() {
        Label refreshInfo = new Label("Data refreshes automatically when plugin restarts");
        refreshInfo.setFont(Font.font("System", FontWeight.NORMAL, 10));
        refreshInfo.setStyle("-fx-text-fill: #95a5a6;");
        refreshInfo.setAlignment(Pos.CENTER);
        return refreshInfo;
    }
    
    /**
     * Method untuk refresh chart (bisa dipanggil dari luar)
     */
    public Node refreshChart() {
        analyticsService.refreshData();
        return createAnalyticsDashboardWidget();
    }
}