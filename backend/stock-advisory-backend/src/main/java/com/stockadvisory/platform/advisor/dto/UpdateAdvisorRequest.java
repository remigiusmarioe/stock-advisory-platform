package com.stockadvisory.platform.advisor.dto;


import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAdvisorRequest {
    private String fullName;
    private String licenseNo;
    private String firmName;
}