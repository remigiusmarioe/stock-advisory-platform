package com.stockadvisory.platform.report.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DashboardSummaryResponse {

    private Long totalReports;
    private Long publishedReports;
    private Long draftReports;
}