package com.owca.reportgenerator;

import com.owca.logistics.plugin.IAdminDashboardPlugin;
import com.owca.logistics.plugin.PluginDescriptor;
import com.owca.logistics.service.ServiceFacade;

import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.File;
import java.util.HashMap;
import java.util.Map;


public class ReportGeneratorPlugin implements IAdminDashboardPlugin {
    private ServiceFacade serviceFacade;
    private PluginDescriptor descriptor;
    private final Map<String, ReportStrategy> strategies = new HashMap<>();

    @Override
    public void initialize(ServiceFacade serviceFacade) {
        this.serviceFacade = serviceFacade;
        this.descriptor = new PluginDescriptor(
            "report-generator",
            "Report Generator",
            "1.0.0",
            "Plugin untuk membuat laporan pengiriman.",
            "OWCA Team"
        );
        strategies.put("courier", new CourierReportStrategy());
        strategies.put("shipment", new ShipmentReportStrategy());
    }

    @Override
    public void start() {
        System.out.println("ReportGeneratorPlugin started.");
    }

    @Override
    public void stop() {
        System.out.println("ReportGeneratorPlugin stopped.");
    }

    @Override
    public PluginDescriptor getDescriptor() {
        return descriptor;
    }

    @Override
    public Parent getAdminDashboardUI() {
        VBox root = new VBox(12);
        root.setStyle("-fx-padding: 20;");

        Label title = new Label("Report Generator");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Tombol generate courier report
        Button courierBtn = new Button("Generate Courier Report (PDF)");
        courierBtn.getStyleClass().add("action-button, btn-medium");
        courierBtn.setStyle(
            "-fx-background-color: #2196f3; " +
            "-fx-text-fill: white; " + 
            "-fx-background-radius: 6px; " +
            "-fx-padding: 6px 12px; " + 
            "-fx-font-size: 14px; " +
            "-fx-min-width: 80px; " +
            "-fx-min-height: 32px; " +
            "-fx-cursor: hand;"
        );

        // Add hover effects
        courierBtn.setOnMouseEntered(e -> courierBtn.setStyle(
            "-fx-background-color: #1976d2; " + // Darker blue on hover
            "-fx-text-fill: white; " + 
            "-fx-background-radius: 6px; " +
            "-fx-padding: 6px 12px; " + 
            "-fx-font-size: 14px; " +
            "-fx-min-width: 80px; " +
            "-fx-min-height: 32px; " +
            "-fx-cursor: hand;"
        ));

        courierBtn.setOnMouseExited(e -> courierBtn.setStyle(
            "-fx-background-color: #2196f3; " + // Back to normal blue
            "-fx-text-fill: white; " + 
            "-fx-background-radius: 6px; " +
            "-fx-padding: 6px 12px; " + 
            "-fx-font-size: 14px; " +
            "-fx-min-width: 80px; " +
            "-fx-min-height: 32px; " +
            "-fx-cursor: hand;"
        ));

        // Tombol generate shipment report (dengan filter courierId)
        TextField courierIdField = new TextField();
        courierIdField.setPromptText("Courier ID (leave blank for all)");
        courierIdField.setStyle("-fx-pref-width: 250px;");
        Button shipmentBtn = new Button("Generate Shipment Report (PDF)");
        shipmentBtn.getStyleClass().add("action-button, btn-medium");
        shipmentBtn.setStyle(
            "-fx-background-color: #2196f3; " +
            "-fx-text-fill: white; " + 
            "-fx-background-radius: 6px; " +
            "-fx-padding: 6px 12px; " + 
            "-fx-font-size: 14px; " +
            "-fx-min-width: 80px; " +
            "-fx-min-height: 32px; " +
            "-fx-cursor: hand;"
        );

        // Add hover effects
        shipmentBtn.setOnMouseEntered(e -> shipmentBtn.setStyle(
            "-fx-background-color: #1976d2; " + // Darker blue on hover
            "-fx-text-fill: white; " + 
            "-fx-background-radius: 6px; " +
            "-fx-padding: 6px 12px; " + 
            "-fx-font-size: 14px; " +
            "-fx-min-width: 80px; " +
            "-fx-min-height: 32px; " +
            "-fx-cursor: hand;"
        ));

        shipmentBtn.setOnMouseExited(e -> shipmentBtn.setStyle(
            "-fx-background-color: #2196f3; " + // Back to normal blue
            "-fx-text-fill: white; " + 
            "-fx-background-radius: 6px; " +
            "-fx-padding: 6px 12px; " + 
            "-fx-font-size: 14px; " +
            "-fx-min-width: 80px; " +
            "-fx-min-height: 32px; " +
            "-fx-cursor: hand;"
        ));
        courierBtn.setOnAction(e -> generateCourierReportAsync());
        shipmentBtn.setOnAction(e -> generateShipmentReportAsync(courierIdField.getText()));

        HBox shipmentBox = new HBox(8, courierIdField, shipmentBtn);

        root.getChildren().addAll(title, courierBtn, shipmentBox);
        return root;
    }

    public void generateCourierReportAsync() {
        generateAsync("courier", "output/courier_report.pdf");
    }

    public void generateShipmentReportAsync(String courierId) {
        generateAsync("shipment", "output/shipment_report.pdf", courierId);
    }

    private void generateAsync(String type, String outputPath, String... params) {
        ReportStrategy strategy = strategies.get(type);
        if (strategy == null) {
            System.err.println("Unknown report type: " + type);
            return;
        }
        new Thread(() -> {
            try {
                File outputFile = new File(outputPath);
                File outputDir = outputFile.getParentFile();
                if (outputDir != null && !outputDir.exists()) outputDir.mkdirs();
                strategy.generate(serviceFacade, outputFile, params);
                System.out.println("Report generated: " + outputFile.getAbsolutePath());
            } catch (Exception e) {
                System.err.println("Failed to generate report: " + e.getMessage());
            }
        }).start();
    }
}