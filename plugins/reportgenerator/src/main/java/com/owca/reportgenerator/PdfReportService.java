package com.owca.reportgenerator;

import com.owca.logistics.model.Courier;
import com.owca.logistics.model.Shipment;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class PdfReportService {

    public void generateCourierReport(List<Courier> couriers, File outputFile) throws IOException {
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            PDPageContentStream content = new PDPageContentStream(doc, page);
            content.setFont(PDType1Font.HELVETICA_BOLD, 14);
            content.beginText();
            content.newLineAtOffset(50, 800);
            content.showText("Courier Report");
            content.endText();

            float y = 770;
            content.setFont(PDType1Font.HELVETICA_BOLD, 10);
            content.beginText();
            content.newLineAtOffset(50, y);
            content.showText("Name");
            content.newLineAtOffset(150, 0);
            content.showText("Gender");
            content.newLineAtOffset(100, 0);
            content.showText("Date of Birth");
            content.endText();

            content.setFont(PDType1Font.HELVETICA, 10);
            for (Courier c : couriers) {
                y -= 18;
                content.beginText();
                content.newLineAtOffset(50, y);
                content.showText(c.getFullname());
                content.newLineAtOffset(150, 0);
                content.showText(String.valueOf(c.getGender()));
                content.newLineAtOffset(100, 0);
                content.showText(String.valueOf(c.getBirthDate()));
                content.endText();
            }

            content.close();
            doc.save(outputFile);
        }
    }

    public void generateShipmentReport(List<Shipment> shipments, File outputFile) throws IOException {
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            PDPageContentStream content = new PDPageContentStream(doc, page);
            content.setFont(PDType1Font.HELVETICA_BOLD, 14);
            content.beginText();
            content.newLineAtOffset(50, 800);
            content.showText("Shipment Report");
            content.endText();

            float y = 770;
            content.setFont(PDType1Font.HELVETICA_BOLD, 8);
            content.beginText();
            content.newLineAtOffset(50, y);
            content.showText("ID");
            content.newLineAtOffset(60, 0);
            content.showText("Sender");
            content.newLineAtOffset(100, 0);
            content.showText("Receiver");
            content.newLineAtOffset(100, 0);
            content.showText("Status");
            content.newLineAtOffset(100, 0);
            content.showText("Created");
            content.endText();

            content.setFont(PDType1Font.HELVETICA, 8);
            for (Shipment s : shipments) {
                y -= 15;
                content.beginText();
                content.newLineAtOffset(50, y);
                content.showText(s.getShipmentID());
                content.newLineAtOffset(60, 0);
                content.showText(s.getSender());
                content.newLineAtOffset(100, 0);
                content.showText(s.getReceiver());
                content.newLineAtOffset(100, 0);
                content.showText(s.getStatus().toString());
                content.newLineAtOffset(100, 0);
                content.showText(String.valueOf(s.getCreatedDate()));
                content.endText();
            }

            content.close();
            doc.save(outputFile);
        }
    }
}