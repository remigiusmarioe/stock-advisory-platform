package com.stockadvisory.platform.recommendation.repository;

import com.stockadvisory.platform.recommendation.entity.Recommendation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RecommendationRepository extends JpaRepository<Recommendation, Long> {


    Optional<Recommendation> findTopByStockSymbolOrderByCreatedAtDesc(String stockSymbol);
}