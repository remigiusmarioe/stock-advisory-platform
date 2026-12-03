package com.stockadvisory.platform.report.repository;

import com.stockadvisory.platform.report.dto.ForecastChartResponse;
import com.stockadvisory.platform.report.dto.StockChartResponse;
import com.stockadvisory.platform.report.entity.Report;
import com.stockadvisory.platform.report.entity.ReportStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long> {
    List<Report> findByAdvisorEmail(String email);
    Page<Report> findByStockSymbolContainingIgnoreCase(
            String stockSymbol,
            Pageable pageable
    );
    long countByStatus(ReportStatus status);

    @Query("""
SELECT new com.stockadvisory.platform.report.dto.StockChartResponse(
    r.stockSymbol,
    r.currentPrice
)
FROM Report r
WHERE r.currentPrice IS NOT NULL
""")
    List<StockChartResponse> getStockChartData();

    @Query("""
SELECT new com.stockadvisory.platform.report.dto.ForecastChartResponse(
    r.stockSymbol,
    r.forecastDetails
)
FROM Report r
WHERE r.forecastDetails IS NOT NULL
""")
    List<ForecastChartResponse> getForecastChartData();

}
