package com.owca.logistics.plugin.types.reportgenerator;

import com.owca.logistics.model.Shipment;
import com.owca.logistics.model.Courier;
import java.io.File;
import java.util.List;

public class PdfReportService {
    public void generateShipmentReport(List<Shipment> shipments, File outputFile) {
        // TODO: Implementasi PDF pengiriman
        System.out.println("generateShipmentReport called, output: " + outputFile.getAbsolutePath());
    }

    public void generateCourierReport(List<Courier> couriers, File outputFile) {
        // TODO: Implementasi PDF kurir
        System.out.println("generateCourierReport called, output: " + outputFile.getAbsolutePath());
    }
}