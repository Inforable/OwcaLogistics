package com.owca.reportgenerator;

import com.owca.logistics.service.ServiceFacade;
import com.owca.logistics.model.Courier;
import java.io.File;
import java.util.List;

public class CourierReportStrategy implements ReportStrategy {
    @Override
    public void generate(ServiceFacade serviceFacade, File outputFile, String... params) {
    List<Courier> couriers = serviceFacade.getCourierService().getAllCouriers();
    try {
        new PdfReportService().generateCourierReport(couriers, outputFile);
    } catch (Exception e) {
        System.err.println("Gagal generate courier report: " + e.getMessage());
        e.printStackTrace();
    }
}
}