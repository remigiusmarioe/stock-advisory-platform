package com.stockadvisory.platform.advisor.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdvisorResponse {
    private Long advisorId;
    private  String fullName;
    private  String email;
    private String licenseNo;
    private String firmName;
    private String status;
    private LocalDateTime createdAt;
}
