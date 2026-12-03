package com.stockadvisory.platform.advisor.entity;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name= "advisors")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder

public class Advisor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long advisorId;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    private String licenseNo;

    private String firmName;

    private String status;

    private LocalDateTime createdAt;





}
