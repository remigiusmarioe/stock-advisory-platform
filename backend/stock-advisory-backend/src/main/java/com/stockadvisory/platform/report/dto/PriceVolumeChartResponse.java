package com.stockadvisory.platform.report.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PriceVolumeChartResponse {

    private String stockSymbol;
    private Double currentPrice;
    private Long volume;
}