package com.stockadvisory.platform.advisor.dto;


import lombok.*;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdvisorRequestResponse {
    private Long requestId;
    private String stockName;
    private String stockSymbol;
    private String recommendation;
    private Double targetPrice;
    private String reason;
    private LocalDateTime createdAt;
}