package com.stockadvisory.platform.advisor.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterAdvisorRequest {

    @NotBlank
    private  String fullName;

    @Email
    private String email;

    @NotBlank
    private String password;

    private  String licenseNo;

    private  String firmName;
}
