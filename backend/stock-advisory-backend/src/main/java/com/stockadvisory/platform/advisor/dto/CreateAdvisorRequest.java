package com.stockadvisory.platform.advisor.dto;


import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateAdvisorRequest {
    private String stockName;
    private String stockSymbol;
    private String recommendation;
    private Double targetPrice;
    private String reason;
}
