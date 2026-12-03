package com.stockadvisory.platform.report.dto;

import lombok.*;

import java.time.LocalDateTime;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportResponse {

    private Long reportId;
    private String companyName;
    private String stockSymbol;
    private String overview;
    private Double currentPrice;
    private Long volume;
    private String forecastDetails;
    private String aboutCompany;
    private LocalDateTime createdAt;
    private String recommendation;
    private Double targetPrice;
    private Double stopLoss;
    private String reason;
}