package com.stockadvisory.platform.report.service;

import lombok.extern.slf4j.Slf4j;
import com.stockadvisory.platform.advisor.entity.Advisor;
import com.stockadvisory.platform.advisor.repository.AdvisorRepository;
import com.stockadvisory.platform.recommendation.entity.Recommendation;
import com.stockadvisory.platform.recommendation.repository.RecommendationRepository;
import com.stockadvisory.platform.report.dto.*;
import com.stockadvisory.platform.report.entity.Report;
import com.stockadvisory.platform.report.entity.ReportStatus;
import com.stockadvisory.platform.report.entity.ReportTemplate;
import com.stockadvisory.platform.report.mapper.ReportMapper;
import com.stockadvisory.platform.report.repository.ReportRepository;
import com.stockadvisory.platform.stock.service.StockService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.*;


import java.time.LocalDateTime;
import java.io.ByteArrayOutputStream;
import com.lowagie.text.Document;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.pdf.PdfWriter;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportService {

    private final ReportRepository reportRepository;
    private  final AdvisorRepository advisorRepository;
    private final ReportMapper reportMapper;
    private final RecommendationRepository recommendationRepository;
    private  final StockService stockService;

    @Transactional
    public Report createReport(ReportCreateRequest request, String email) throws Exception {
        log.info("Creating report for email={} symbol={}", email, request.getStockSymbol());

        Advisor advisor = advisorRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Advisor not found"));

        Report report = reportMapper.toEntity(request);
        report.setAdvisor(advisor);
        report.setCreatedAt(LocalDateTime.now());
        report.setStatus(ReportStatus.DRAFT);
        Recommendation recommendation =
                recommendationRepository.findTopByStockSymbolOrderByCreatedAtDesc(request.getStockSymbol())
                        .orElseThrow(() ->
                                new RuntimeException("Recommendation not found"));

        report.setRecommendation(recommendation.getRecommendation());
        report.setTargetPrice(recommendation.getTargetPrice());
        report.setStopLoss(recommendation.getStopLoss());
        report.setReason(recommendation.getReason());

        StockProfileResponse stock = stockService.getProfile(request.getStockSymbol());

        report.setCompanyName(stock.getCompanyName());
        report.setOverview(stock.getOverview());
        report.setCurrentPrice(stock.getCurrentPrice());
        report.setVolume(stock.getVolume());
        report.setAboutCompany(stock.getAboutCompany());

        log.info("Saving report for symbol={}", report.getStockSymbol());
        return reportRepository.save(report);
    }

    @Transactional
    public ReportResponse updateReport(Long reportId, ReportCreateRequest request) throws Exception {
        log.info("Updating report id={} symbol={}", reportId, request.getStockSymbol());

        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Report not found"));

        report.setCompanyName(request.getCompanyName());
        report.setStockSymbol(request.getStockSymbol());
        report.setOverview(request.getOverview());
        report.setAboutCompany(request.getAboutCompany());
        report.setForecastDetails(request.getForecastDetails());

        // Get latest recommendation for this stock
        Recommendation recommendation = recommendationRepository
                .findTopByStockSymbolOrderByCreatedAtDesc(request.getStockSymbol())
                .orElseThrow(() -> new RuntimeException("Recommendation not found"));

        report.setRecommendation(recommendation.getRecommendation());
        report.setTargetPrice(recommendation.getTargetPrice());
        report.setStopLoss(recommendation.getStopLoss());
        report.setReason(recommendation.getReason());

        StockProfileResponse stock =
                stockService.getProfile(request.getStockSymbol());

        report.setCurrentPrice(stock.getCurrentPrice());
        report.setVolume(stock.getVolume());

        reportRepository.save(report);

        log.info("Report updated successfully id={} symbol={}", report.getReportId(), report.getStockSymbol());
        return reportMapper.toResponse(report);
    }


    public ReportResponse getReportById(Long reportId) {
        log.info("Fetching report id={}", reportId);

        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Report not found"));

        return reportMapper.toResponse(report);
    }

    @Transactional
    public ReportResponse publishReport(Long reportId) {
        log.info("Publishing report id={}", reportId);

        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Report not found"));

        report.setStatus(ReportStatus.PUBLISHED);
        report.setPublishedAt(LocalDateTime.now());

        reportRepository.save(report);
        log.info("Report published successfully id={}", report.getReportId());

        return reportMapper.toResponse(report);
    }

    public Page<ReportResponse> searchReports(String stockSymbol, Pageable pageable) {
        log.info("Searching reports for stockSymbol={}", stockSymbol);

        return reportRepository
                .findByStockSymbolContainingIgnoreCase(stockSymbol, pageable)
                .map(reportMapper::toResponse);
    }
    public byte[] generatePdf(Long reportId) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Report not found"));
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Document document = new Document();
            PdfWriter.getInstance(document, output);
            document.open();
            Font title = new Font(Font.HELVETICA, 18, Font.BOLD);
            Font heading = new Font(Font.HELVETICA, 13, Font.BOLD);
            document.add(new Paragraph("STOCK ADVISORY", title));
            document.add(new Paragraph("Equity Research Report", heading));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Company: " + safe(report.getCompanyName())));
            document.add(new Paragraph("Stock Symbol: " + safe(report.getStockSymbol())));
            document.add(new Paragraph("Report Date: " + (report.getCreatedAt() == null ? "—" : report.getCreatedAt().toString())));
            document.add(new Paragraph("Status: " + (report.getStatus() == null ? "—" : report.getStatus().toString())));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Recommendation: " + safe(report.getRecommendation()), heading));
            document.add(new Paragraph("Current Price: " + (report.getCurrentPrice() == null ? "—" : report.getCurrentPrice())));
            document.add(new Paragraph("Target Price: " + (report.getTargetPrice() == null ? "—" : report.getTargetPrice())));
            document.add(new Paragraph("Stop Loss: " + (report.getStopLoss() == null ? "—" : report.getStopLoss())));
            document.add(new Paragraph("Trading Volume: " + (report.getVolume() == null ? "—" : report.getVolume())));
            document.add(new Paragraph("Rationale: " + safe(report.getReason())));
            addSection(document, "Company Overview", report.getOverview());
            addSection(document, "Forecast Details", report.getForecastDetails());
            addSection(document, "About Company", report.getAboutCompany());
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Prepared by Stock Advisory Platform"));
            document.close();
            return output.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Unable to generate report PDF", e);
        }
    }
    public byte[] generateCustomizedPdf(Long reportId, ReportTemplate template) {
        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Report not found"));
        try (ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Document document = new Document();
            PdfWriter.getInstance(document, output);
            document.open();
            Font title = new Font(Font.HELVETICA, 18, Font.BOLD);
            Font heading = new Font(Font.HELVETICA, 13, Font.BOLD);
            document.add(new Paragraph("STOCK ADVISORY", title));
            document.add(new Paragraph("Equity Research Report", heading));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Company: " + safe(report.getCompanyName())));
            document.add(new Paragraph("Stock Symbol: " + safe(report.getStockSymbol())));
            document.add(new Paragraph("Report Date: " + (report.getCreatedAt() == null ? "—" : report.getCreatedAt().toString())));
            document.add(new Paragraph("Status: " + (report.getStatus() == null ? "—" : report.getStatus().toString())));
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Recommendation: " + safe(report.getRecommendation()), heading));
            if (template.isShowPrice()) document.add(new Paragraph("Current Price: " + (report.getCurrentPrice() == null ? "—" : report.getCurrentPrice())));
            if (template.isShowTargetPrice()) document.add(new Paragraph("Target Price: " + (report.getTargetPrice() == null ? "—" : report.getTargetPrice())));
            if (template.isShowStopLoss()) document.add(new Paragraph("Stop Loss: " + (report.getStopLoss() == null ? "—" : report.getStopLoss())));
            if (template.isShowVolume()) document.add(new Paragraph("Trading Volume: " + (report.getVolume() == null ? "—" : report.getVolume())));
            document.add(new Paragraph("Rationale: " + safe(report.getReason())));
            if (template.isShowOverview()) addSection(document, "Company Overview", report.getOverview());
            if (template.isShowForecastDetails()) addSection(document, "Forecast Details", report.getForecastDetails());
            if (template.isShowAboutCompany()) addSection(document, "About Company", report.getAboutCompany());
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Prepared by Stock Advisory Platform"));
            document.close();
            return output.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Unable to generate customized report PDF", e);
        }
    }

    private void addSection(Document document, String title, String content) throws Exception {
        document.add(new Paragraph(" "));
        document.add(new Paragraph(title, new Font(Font.HELVETICA, 13, Font.BOLD)));
        document.add(new Paragraph(safe(content)));
    }
    private String safe(String value) { return value == null || value.isBlank() ? "—" : value; }

    public DashboardSummaryResponse getDashboardSummary() {
        log.info("Fetching report dashboard summary");

        long total = reportRepository.count();
        long published = reportRepository.countByStatus(ReportStatus.PUBLISHED);
        long draft = reportRepository.countByStatus(ReportStatus.DRAFT);

        return new DashboardSummaryResponse(total, published, draft);
    }
    public List<PriceVolumeChartResponse> getPriceVolumeChart() {
        log.info("Fetching price-volume chart data");
        return reportRepository.findAll().stream()
                .filter(r -> r.getCurrentPrice() != null)
                .map(r -> new PriceVolumeChartResponse(
                        r.getStockSymbol(),
                        r.getCurrentPrice(),
                        r.getVolume()
                ))
                .toList();
    }

    public List<StockChartResponse> getStockChartData() {
        log.info("Fetching stock chart data");
        return reportRepository.getStockChartData();
    }

    public List<ForecastChartResponse> getForecastChartData() {
        log.info("Fetching forecast chart data");
        return reportRepository.getForecastChartData();
    }
}
