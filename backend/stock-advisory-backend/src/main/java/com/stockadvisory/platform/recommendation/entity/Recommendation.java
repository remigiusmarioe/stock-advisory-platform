package com.stockadvisory.platform.recommendation.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "recommendations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Recommendation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String stockSymbol;
    private String recommendation; // BUY, SELL, HOLD

    private Double targetPrice;
    private Double stopLoss;

    @Column(length = 500)
    private String reason;

    private LocalDateTime createdAt;
}
