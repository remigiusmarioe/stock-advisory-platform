package com.stockadvisory.platform.report.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportCreateRequest {

    private String companyName;
    private String stockSymbol;
    private String overview;
    private Double currentPrice;
    private Long volume;
    private String forecastDetails;
    private String aboutCompany;
}