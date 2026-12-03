package com.stockadvisory.platform.report.dto;


import lombok.Data;

@Data
public class TemplateCreateRequest {

    private String templateName;

    private boolean showOverview;
    private boolean showForecastDetails;
    private boolean showPrice;
    private boolean showVolume;
    private boolean showAboutCompany;
    private boolean showTargetPrice;
    private boolean showStopLoss;
}