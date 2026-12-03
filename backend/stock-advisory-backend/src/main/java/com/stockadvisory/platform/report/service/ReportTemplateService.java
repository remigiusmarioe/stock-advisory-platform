package com.stockadvisory.platform.report.service;

import lombok.extern.slf4j.Slf4j;
import com.stockadvisory.platform.report.dto.CustomizedReportResponse;
import com.stockadvisory.platform.report.dto.TemplateCreateRequest;
import com.stockadvisory.platform.report.dto.TemplateResponse;
import com.stockadvisory.platform.report.entity.Report;
import com.stockadvisory.platform.report.entity.ReportTemplate;
import com.stockadvisory.platform.report.mapper.ReportTemplateMapper;
import com.stockadvisory.platform.report.repository.ReportRepository;
import com.stockadvisory.platform.report.repository.ReportTemplateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportTemplateService {

    private final ReportTemplateRepository templateRepository;
    private final ReportTemplateMapper templateMapper;
    private final ReportRepository reportRepository;

    public TemplateResponse createTemplate(TemplateCreateRequest request) {
        log.info("Creating report template");

        ReportTemplate template = templateMapper.toEntity(request);

        ReportTemplate savedTemplate = templateRepository.save(template);

        log.info("Report template created with id={}", savedTemplate.getTemplateId());
        return templateMapper.toResponse(savedTemplate);
    }

    public TemplateResponse getTemplateById(Long templateId) {
        log.info("Fetching report template id={}", templateId);

        ReportTemplate template = templateRepository.findById(templateId)
                .orElseThrow(() ->
                        new RuntimeException("Template not found"));

        return templateMapper.toResponse(template);
    }

    public ReportTemplate getTemplateEntity(Long templateId) {
        return templateRepository.findById(templateId)
                .orElseThrow(() -> new RuntimeException("Template not found"));
    }

    public CustomizedReportResponse customizeReport(Long reportId, Long templateId) {
        log.info("Customizing report id={} with template id={}", reportId, templateId);

        Report report = reportRepository.findById(reportId)
                .orElseThrow(() -> new RuntimeException("Report not found"));

        ReportTemplate template = templateRepository.findById(templateId)
                .orElseThrow(() -> new RuntimeException("Template not found"));

        CustomizedReportResponse response = new CustomizedReportResponse();

        response.setReportId(report.getReportId());
        response.setCompanyName(report.getCompanyName());
        response.setStockSymbol(report.getStockSymbol());

        response.setRecommendation(report.getRecommendation());
        response.setReason(report.getReason());
        if (template.isShowTargetPrice()) {
            response.setTargetPrice(report.getTargetPrice());
        }
        if (template.isShowStopLoss()) {
            response.setStopLoss(report.getStopLoss());
        }
        if (template.isShowOverview()) {
            response.setOverview(report.getOverview());
        }

        if (template.isShowPrice()) {
            response.setCurrentPrice(report.getCurrentPrice());
        }

        if (template.isShowVolume()) {
            response.setVolume(report.getVolume());
        }

        if (template.isShowForecastDetails()) {
            response.setForecastDetails(report.getForecastDetails());
        }

        if (template.isShowAboutCompany()) {
            response.setAboutCompany(report.getAboutCompany());
        }

        return response;
    }
}