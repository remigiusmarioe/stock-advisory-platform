package com.stockadvisory.platform.report.controller;


import lombok.extern.slf4j.Slf4j;
import com.fasterxml.jackson.databind.JsonNode;
import com.stockadvisory.platform.client.AlphaVantageClient;
import com.stockadvisory.platform.report.dto.*;
import com.stockadvisory.platform.report.entity.Report;
import com.stockadvisory.platform.report.mapper.ReportMapper;
import com.stockadvisory.platform.report.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;


@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Slf4j
public class ReportController {

    private final ReportService reportService;
    private final AlphaVantageClient alphaVantageClient;
    private final ReportMapper reportMapper;

    @PostMapping
    public ResponseEntity<ReportResponse> createReport(
            @RequestBody ReportCreateRequest request,
            Authentication authentication) throws  Exception{

        log.info("Create report request received for email={} symbol={}", authentication.getName(), request.getStockSymbol());
        Report report = reportService.createReport(request, authentication.getName());
        return ResponseEntity.ok(reportMapper.toResponse(report));
    }
    @PutMapping("/{reportId}")
    public ResponseEntity<ReportResponse> updateReport(
            @PathVariable Long reportId,
            @RequestBody ReportCreateRequest request) throws Exception {

        log.info("Update report request received for id={} symbol={}", reportId, request.getStockSymbol());
        return ResponseEntity.ok(
                reportService.updateReport(reportId, request)
        );
    }

    @GetMapping("/{reportId}")
    public ResponseEntity<ReportResponse> getReportById(
            @PathVariable Long reportId) {

        log.info("Get report request received for id={}", reportId);
        return ResponseEntity.ok(reportService.getReportById(reportId));
    }

    @GetMapping("/{reportId}/download")
    public ResponseEntity<byte[]> downloadReport(@PathVariable Long reportId) {
        byte[] pdf = reportService.generatePdf(reportId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=research-report-" + reportId + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @PostMapping("/{reportId}/publish")
    public ResponseEntity<ReportResponse> publishReport(
            @PathVariable Long reportId) {

        log.info("Publish report request received for id={}", reportId);
        return ResponseEntity.ok(
                reportService.publishReport(reportId)
        );
    }

    @GetMapping
    public ResponseEntity<Page<ReportResponse>> searchReports(
            @RequestParam(defaultValue = "") String stockSymbol,
            Pageable pageable) {

        log.info("Search reports request received for stockSymbol={}", stockSymbol);
        return ResponseEntity.ok(
                reportService.searchReports(stockSymbol, pageable)
        );
    }

    @GetMapping("/dashboard/summary")
    public ResponseEntity<DashboardSummaryResponse> getDashboardSummary() {
        log.info("Dashboard summary request received");
        return ResponseEntity.ok(reportService.getDashboardSummary());
    }

    @GetMapping("/dashboard/price-volume")
    public ResponseEntity<List<PriceVolumeChartResponse>> getPriceVolumeChart() {
        log.info("Price-volume chart request received");
        return ResponseEntity.ok(reportService.getPriceVolumeChart());
    }

    @GetMapping("/dashboard/chart")
    public ResponseEntity<List<StockChartResponse>> getChartData() {
        log.info("Stock chart request received");
        return ResponseEntity.ok(reportService.getStockChartData());
    }

    @GetMapping("/dashboard/forecast")
    public ResponseEntity<List<ForecastChartResponse>> getForecastData() {
        log.info("Forecast chart request received");
        return ResponseEntity.ok(reportService.getForecastChartData());
    }

    @GetMapping("/live-price/{symbol}")
    public ResponseEntity<String> getLivePrice(@PathVariable String symbol)  throws  Exception {
        log.info("Live price request received for symbol={}", symbol);
        return ResponseEntity.ok(alphaVantageClient.getPrice(symbol).toPrettyString());
    }

}