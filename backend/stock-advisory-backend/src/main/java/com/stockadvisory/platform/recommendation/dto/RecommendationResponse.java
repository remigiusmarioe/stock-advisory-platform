package com.stockadvisory.platform.recommendation.dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RecommendationResponse {

    private Long id;
    private String stockSymbol;
    private String recommendation;
    private Double targetPrice;
    private Double stopLoss;
    private String reason;
    private LocalDateTime createdAt;
}
