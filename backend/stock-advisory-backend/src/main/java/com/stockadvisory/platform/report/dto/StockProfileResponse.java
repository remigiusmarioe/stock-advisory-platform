package com.stockadvisory.platform.report.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StockProfileResponse {
    private String companyName;
    private String overview;
    private Double currentPrice;
    private Long volume;
    private String aboutCompany;
}
