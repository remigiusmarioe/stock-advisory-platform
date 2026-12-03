package com.stockadvisory.platform.report.repository;

import com.stockadvisory.platform.report.entity.ReportTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportTemplateRepository
        extends JpaRepository<ReportTemplate, Long> {
}