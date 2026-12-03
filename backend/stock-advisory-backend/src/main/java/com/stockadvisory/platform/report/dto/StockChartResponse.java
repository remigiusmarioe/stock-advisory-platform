package com.stockadvisory.platform.report.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StockChartResponse {
    private String stockSymbol;
    private Double currentPrice;
}
