package com.stockadvisory.platform.report.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TemplateResponse {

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