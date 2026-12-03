package com.stockadvisory.platform.report.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "report_templates")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long templateId;

    private String templateName;

    private boolean showOverview;
    private boolean showForecastDetails;
    private boolean showPrice;
    private boolean showVolume;
    private boolean showAboutCompany;
    private boolean showTargetPrice;
    private boolean showStopLoss;
}