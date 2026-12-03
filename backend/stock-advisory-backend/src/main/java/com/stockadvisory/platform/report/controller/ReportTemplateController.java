package com.stockadvisory.platform.report.controller;

import lombok.extern.slf4j.Slf4j;
import com.stockadvisory.platform.report.dto.CustomizedReportResponse;
import com.stockadvisory.platform.report.dto.TemplateCreateRequest;
import com.stockadvisory.platform.report.dto.TemplateResponse;
import com.stockadvisory.platform.report.service.ReportTemplateService;
import com.stockadvisory.platform.report.service.ReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/report-templates")
@RequiredArgsConstructor
@Slf4j
public class ReportTemplateController {

    private final ReportTemplateService templateService;
    private final ReportService reportService;

    @PostMapping
    public ResponseEntity<TemplateResponse> createTemplate(
            @RequestBody TemplateCreateRequest request) {

        log.info("Create report template request received");
        return ResponseEntity.ok(
                templateService.createTemplate(request)
        );
    }

    @GetMapping("/{templateId}")
    public ResponseEntity<TemplateResponse> getTemplateById(
            @PathVariable Long templateId) {

        log.info("Get report template request received for id={}", templateId);
        return ResponseEntity.ok(
                templateService.getTemplateById(templateId)
        );
    }


    @GetMapping("/{templateId}/reports/{reportId}/download")
    public ResponseEntity<byte[]> downloadCustomizedReport(
            @PathVariable Long templateId, @PathVariable Long reportId) {
        byte[] pdf = reportService.generateCustomizedPdf(reportId, templateService.getTemplateEntity(templateId));
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=customized-research-report-" + reportId + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @GetMapping("/{templateId}/reports/{reportId}")
    public ResponseEntity<CustomizedReportResponse> customizeReport(
            @PathVariable Long templateId,
            @PathVariable Long reportId) {

        log.info("Customize report request received for templateId={} reportId={}", templateId, reportId);
        return ResponseEntity.ok(
                templateService.customizeReport(reportId, templateId)
        );
    }
}