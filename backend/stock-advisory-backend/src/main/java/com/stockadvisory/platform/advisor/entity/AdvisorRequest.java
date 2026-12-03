package com.stockadvisory.platform.advisor.entity;

import jakarta.persistence.*;

import lombok.*;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdvisorRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long requestId;

    private String stockName;
    private String stockSymbol;
    private String recommendation; // BUY, SELL, HOLD
    private Double targetPrice;
    private String reason;

    @ManyToOne
    @JoinColumn(name = "advisor_id")
    private Advisor advisor;

    private LocalDateTime createdAt;
}