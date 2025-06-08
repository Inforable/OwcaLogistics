package com.owca.analytics;

import java.util.Map;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Button;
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
    private VBox mainContainer;

    public PieChartGenerator(ShipmentAnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    /**
     * Membuat widget dashboard analytics dengan pie chart
     */
    public Node createAnalyticsDashboardWidget() {
        mainContainer = new VBox(15);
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
        
        // Refresh button and info
        HBox refreshContainer = createRefreshContainer();
        
        mainContainer.getChildren().addAll(titleLabel, statsContainer, pieChartNode, refreshContainer);
        VBox.setVgrow(pieChartNode, Priority.ALWAYS);
        
        return mainContainer;
    }

    private Label createTitleLabel() {
        Label titleLabel = new Label("Shipment Analytics Dashboard");
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        titleLabel.setStyle("-fx-text-fill: #2c3e50;");
        titleLabel.setAlignment(Pos.CENTER);
        return titleLabel;
    }

    private HBox createStatsContainer() {
        Map<String, Integer> stats = analyticsService.getShipmentStatusStats();
        int total = analyticsService.getTotalShipments();
        double successRate = analyticsService.getSuccessRate();
        
        HBox statsContainer = new HBox(20);
        statsContainer.setAlignment(Pos.CENTER);
        
        VBox totalBox = createStatBox("Total Shipments", String.valueOf(total), "#3498db");
        VBox deliveredBox = createStatBox("Delivered", String.valueOf(stats.get("DELIVERED")), "#27ae60");
        VBox pendingBox = createStatBox("Pending", String.valueOf(stats.get("PENDING")), "#f39c12");
        VBox successRateBox = createStatBox("Success Rate", String.format("%.1f%%", successRate), "#9b59b6");
        
        statsContainer.getChildren().addAll(totalBox, deliveredBox, pendingBox, successRateBox);
        return statsContainer;
    }

    private VBox createStatBox(String label, String value, String color) {
        VBox statBox = new VBox(5);
        statBox.setAlignment(Pos.CENTER);
        statBox.setStyle("-fx-padding: 10; -fx-border-color: " + color + "; " +
                        "-fx-border-radius: 5; -fx-background-radius: 5; " +
                        "-fx-background-color: rgba(255,255,255,0.8);");
        
        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        valueLabel.setStyle("-fx-text-fill: " + color + ";");
        
        Label labelText = new Label(label);
        labelText.setFont(Font.font("System", 12));
        labelText.setStyle("-fx-text-fill: #7f8c8d;");
        
        statBox.getChildren().addAll(valueLabel, labelText);
        return statBox;
    }

    private Node createJavaFXPieChart() {
        Map<String, Integer> stats = analyticsService.getShipmentStatusStats();
        
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();
        
        // Add data only if value > 0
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
        pieChart.setLabelLineLength(10);
        pieChart.setLegendSide(javafx.geometry.Side.BOTTOM);
        pieChart.setPrefSize(350, 300);
        
        // Apply custom colors
        applyPieChartColors(pieChart);
        
        return pieChart;
    }
    
    private void applyPieChartColors(PieChart chart) {
        String[] colors = {"#27ae60", "#3498db", "#f39c12", "#e74c3c"};
        
        // Apply colors after chart is rendered
        chart.applyCss();
        chart.layout();
        
        int colorIndex = 0;
        for (PieChart.Data data : chart.getData()) {
            if (colorIndex < colors.length) {
                data.getNode().setStyle("-fx-pie-color: " + colors[colorIndex] + ";");
                colorIndex++;
            }
        }
    }

    private HBox createRefreshContainer() {
        HBox refreshContainer = new HBox(10);
        refreshContainer.setAlignment(Pos.CENTER);
        
        Button refreshButton = new Button("Refresh Data");
        refreshButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; " +
                              "-fx-font-weight: bold; -fx-padding: 8 16; " +
                              "-fx-background-radius: 5; -fx-cursor: hand;");
        
        refreshButton.setOnAction(e -> {
            refreshData();
        });
        
        Label refreshInfo = new Label("Click to refresh analytics data");
        refreshInfo.setFont(Font.font("System", 10));
        refreshInfo.setStyle("-fx-text-fill: #95a5a6; -fx-font-style: italic;");
        
        refreshContainer.getChildren().addAll(refreshButton, refreshInfo);
        return refreshContainer;
    }
    
    private void refreshData() {
        // Refresh analytics data
        analyticsService.refreshData();
        
        // Clear existing children and rebuild
        mainContainer.getChildren().clear();
        
        // Header
        Label titleLabel = createTitleLabel();
        
        // Statistics summary
        HBox statsContainer = createStatsContainer();
        
        // Pie chart
        Node pieChartNode = createJavaFXPieChart();
        
        // Refresh button and info
        HBox refreshContainer = createRefreshContainer();
        
        mainContainer.getChildren().addAll(titleLabel, statsContainer, pieChartNode, refreshContainer);
        VBox.setVgrow(pieChartNode, Priority.ALWAYS);
    }
    
    /**
     * Method untuk refresh chart (bisa dipanggil dari luar)
     */
    public Node refreshChart() {
        // Refresh analytics data first
        analyticsService.refreshData();
        
        // Return new dashboard widget with updated data
        return createAnalyticsDashboardWidget();
    }
}