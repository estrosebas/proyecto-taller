package com.programa.AutoGuest.controller;

import com.programa.AutoGuest.dto.ReportSummaryResponse;
import com.programa.AutoGuest.service.PdfReportService;
import com.programa.AutoGuest.service.ReportService;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;
    private final PdfReportService pdfReportService;

    public ReportController(ReportService reportService, PdfReportService pdfReportService) {
        this.reportService = reportService;
        this.pdfReportService = pdfReportService;
    }

    @GetMapping("/summary")
    public ResponseEntity<ReportSummaryResponse> summary(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        return ResponseEntity.ok(reportService.build(from, to));
    }

    @GetMapping("/weekly")
    public ResponseEntity<ReportSummaryResponse> weekly() {
        return ResponseEntity.ok(reportService.weekly());
    }

    @GetMapping("/monthly")
    public ResponseEntity<ReportSummaryResponse> monthly() {
        return ResponseEntity.ok(reportService.monthly());
    }

    @GetMapping(value = "/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> pdf(
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to
    ) {
        ReportSummaryResponse report = reportService.build(from, to);
        return pdfResponse(pdfReportService.generate(report), "autogest-report.pdf");
    }

    @GetMapping(value = "/weekly/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> weeklyPdf() {
        return pdfResponse(pdfReportService.generate(reportService.weekly()), "autogest-weekly-report.pdf");
    }

    @GetMapping(value = "/monthly/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> monthlyPdf() {
        return pdfResponse(pdfReportService.generate(reportService.monthly()), "autogest-monthly-report.pdf");
    }

    private ResponseEntity<byte[]> pdfResponse(byte[] content, String filename) {
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
            .contentType(MediaType.APPLICATION_PDF)
            .body(content);
    }
}
