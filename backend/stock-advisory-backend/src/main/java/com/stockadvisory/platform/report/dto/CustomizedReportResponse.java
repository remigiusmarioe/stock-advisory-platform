package com.stockadvisory.platform.report.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomizedReportResponse {
    private Long reportId;
    private String companyName;
    private String stockSymbol;
    private String recommendation;
    private Double targetPrice;
    private Double stopLoss;
    private String reason;
    private String overview;
    private Double currentPrice;
    private Long volume;
    private String forecastDetails;
    private String aboutCompany;
}
