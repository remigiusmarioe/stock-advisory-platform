package com.stockadvisory.platform.advisor.dto;


import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateAdvisorRequestDto {
    private String recommendation;
    private Double targetPrice;
    private String reason;
}