package com.stockadvisory.platform.report.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ForecastChartResponse {
    private String stockSymbol;
    private String forecastDetails;
}