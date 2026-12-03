package com.stockadvisory.platform.report.entity;

import com.stockadvisory.platform.advisor.entity.Advisor;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "report")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Report {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reportId;

    private String companyName;
    private String stockSymbol;
    private String overview;

    private Double currentPrice;
    private Long volume;

    private String forecastDetails;
    private String aboutCompany;

    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "advisor_id")
    private Advisor advisor;

    @Enumerated(EnumType.STRING)
    private ReportStatus status;
    private LocalDateTime publishedAt;

    @Column(length = 20)
    private String recommendation;

    private Double targetPrice;

    private Double stopLoss;

    @Column(length = 500)
    private String reason;
}