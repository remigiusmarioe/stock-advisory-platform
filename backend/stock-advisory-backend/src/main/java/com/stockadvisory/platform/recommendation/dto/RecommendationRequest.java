package com.stockadvisory.platform.recommendation.dto;

import lombok.Data;

@Data
public class RecommendationRequest {

    private String stockSymbol;
    private String recommendation;
    private Double targetPrice;
    private Double stopLoss;
    private String reason;
}