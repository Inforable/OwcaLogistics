package com.owca.reportgenerator;

import com.owca.logistics.service.ServiceFacade;
import com.owca.logistics.model.Shipment;
import java.io.File;
import java.util.List;
import java.util.stream.Collectors;

public class ShipmentReportStrategy implements ReportStrategy {
    @Override
    public void generate(ServiceFacade serviceFacade, File outputFile, String... params) {
        List<Shipment> shipments = serviceFacade.getShipmentService().getAllShipments();
        // Filter jika ada courierId
        if (params.length > 0 && params[0] != null && !params[0].isEmpty()) {
            String courierId = params[0];
            shipments = shipments.stream()
                .filter(s -> courierId.equals(s.getAssignedCourierId()))
                .collect(Collectors.toList());
        }
        try {
            new PdfReportService().generateShipmentReport(shipments, outputFile);
        } catch (Exception e) {
            System.err.println("Gagal generate shipment report: " + e.getMessage());
            e.printStackTrace();
        }
    }
}