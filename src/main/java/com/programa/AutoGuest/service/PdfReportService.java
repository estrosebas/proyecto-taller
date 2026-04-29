package com.programa.AutoGuest.service;

import com.programa.AutoGuest.dto.HistoryItemResponse;
import com.programa.AutoGuest.dto.ReportSummaryResponse;
import com.programa.AutoGuest.dto.ServiceFrequencyResponse;
import com.programa.AutoGuest.dto.CustomerServiceCountResponse;
import com.programa.AutoGuest.dto.VehicleMaintenanceCountResponse;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.stereotype.Service;

@Service
public class PdfReportService {

    public byte[] generate(ReportSummaryResponse report) {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            PdfTextWriter writer = new PdfTextWriter(document);
            writer.writeTitle("Reporte AutoGest");
            writer.writeLine("Rango: " + report.startDate() + " al " + report.endDate());
            writer.writeLine("Servicios completados: " + report.completedServices());
            writer.writeLine("Servicios pendientes: " + report.pendingServices());
            writer.writeLine("Ingresos generados: " + report.totalIncome());
            writer.writeLine("Total de clientes: " + report.totalCustomers());
            writer.writeLine("Vehiculos activos: " + report.activeVehicles());
            writer.writeBlankLine();

            writeSection(writer, "Servicios realizados", report.performedServices(), this::formatPerformedService);
            writeSection(writer, "Clientes atendidos", report.attendedCustomers(), value -> "- " + value);
            writeSection(writer, "Vehiculos atendidos", report.attendedVehicles(), value -> "- " + value);
            writeSection(writer, "Servicios mas comunes", report.commonServices(), this::formatCommonService);
            writeSection(writer, "Clientes con mas servicios", report.topCustomers(), this::formatTopCustomer);
            writeSection(writer, "Vehiculos con mas mantenimientos", report.topVehicles(), this::formatTopVehicle);

            writer.writeSubtitle("Observaciones");
            writer.writeLine(report.observations());
            writer.close();

            document.save(output);
            return output.toByteArray();
        } catch (IOException exception) {
            throw new IllegalStateException("No se pudo generar el PDF del reporte.", exception);
        }
    }

    private <T> void writeSection(PdfTextWriter writer, String title, List<T> items, Function<T, String> formatter)
        throws IOException {
        writer.writeSubtitle(title);
        if (items == null || items.isEmpty()) {
            writer.writeLine("- Sin datos registrados en el rango.");
        } else {
            for (T item : items) {
                writer.writeLine(formatter.apply(item));
            }
        }
        writer.writeBlankLine();
    }

    private String formatPerformedService(HistoryItemResponse item) {
        return item.date() + " | " + item.plate() + " | " + item.customer()
            + " | " + item.serviceDescription() + " | " + item.finalCost();
    }

    private String formatCommonService(ServiceFrequencyResponse service) {
        return "- " + service.serviceName() + ": " + service.total();
    }

    private String formatTopCustomer(CustomerServiceCountResponse customer) {
        return "- " + customer.customer() + ": " + customer.total();
    }

    private String formatTopVehicle(VehicleMaintenanceCountResponse vehicle) {
        return "- " + vehicle.plate() + " | " + vehicle.vehicle() + ": " + vehicle.total();
    }

    private static class PdfTextWriter {

        private static final float MARGIN = 48;
        private static final float LINE_HEIGHT = 15;

        private final PDDocument document;
        private PDPage page;
        private PDPageContentStream contentStream;
        private float y;

        PdfTextWriter(PDDocument document) throws IOException {
            this.document = document;
            newPage();
        }

        void writeTitle(String text) throws IOException {
            write(text, 16, true);
            writeBlankLine();
        }

        void writeSubtitle(String text) throws IOException {
            write(text, 12, true);
        }

        void writeLine(String text) throws IOException {
            for (String line : wrap(sanitize(text), 95)) {
                write(line, 10, false);
            }
        }

        void writeBlankLine() {
            y -= LINE_HEIGHT;
        }

        void close() throws IOException {
            if (contentStream != null) {
                contentStream.close();
            }
        }

        private void write(String text, int fontSize, boolean bold) throws IOException {
            if (y < MARGIN) {
                newPage();
            }

            contentStream.beginText();
            contentStream.setFont(bold ? PDType1Font.HELVETICA_BOLD : PDType1Font.HELVETICA, fontSize);
            contentStream.newLineAtOffset(MARGIN, y);
            contentStream.showText(sanitize(text));
            contentStream.endText();
            y -= LINE_HEIGHT;
        }

        private void newPage() throws IOException {
            if (contentStream != null) {
                contentStream.close();
            }

            page = new PDPage(PDRectangle.LETTER);
            document.addPage(page);
            contentStream = new PDPageContentStream(document, page);
            y = page.getMediaBox().getHeight() - MARGIN;
        }

        private List<String> wrap(String text, int maxLength) {
            List<String> lines = new ArrayList<>();
            if (text == null || text.length() <= maxLength) {
                lines.add(text != null ? text : "");
                return lines;
            }

            String remaining = text;
            while (remaining.length() > maxLength) {
                int breakPoint = remaining.lastIndexOf(' ', maxLength);
                if (breakPoint <= 0) {
                    breakPoint = maxLength;
                }
                lines.add(remaining.substring(0, breakPoint).trim());
                remaining = remaining.substring(breakPoint).trim();
            }
            lines.add(remaining);
            return lines;
        }

        private String sanitize(String text) {
            if (text == null) {
                return "";
            }
            return text
                .replace('\u2013', '-')
                .replace('\u2014', '-')
                .replace('\u201c', '"')
                .replace('\u201d', '"')
                .replace('\u2018', '\'')
                .replace('\u2019', '\'');
        }
    }
}
