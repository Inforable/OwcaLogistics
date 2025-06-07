package com.owca.logistics.plugin.types.reportgenerator;

import com.owca.logistics.service.ServiceFacade;
import com.owca.logistics.model.Courier;
import java.io.File;
import java.util.List;

public class CourierReportStrategy implements ReportStrategy {
    @Override
    public void generate(ServiceFacade serviceFacade, File outputFile, String... params) {
        List<Courier> couriers = serviceFacade.getCourierService().getAllCouriers();
        // Implementasi PDF: nama, gender, date of birth
        new PdfReportService().generateCourierReport(couriers, outputFile);
    }
}